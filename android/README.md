# Zangbundel – Android project

The Gradle project of the app, laid out as `design/architecture.md` section 4 prescribes. The
application module is `app/`; F-Droid builds it with `subdir: android/app`.

## Build

Requirements: JDK 17, Android SDK with platform 36 and build-tools 36.0.0 (`ANDROID_HOME` set or
`local.properties` with `sdk.dir`). The Gradle wrapper downloads Gradle itself. On a Mac with Xcode, `check` also
runs the tests of the multiplatform core modules natively on macOS and in the iOS simulator (architecture A-27); the
Kotlin/Native compiler is downloaded on first use (about 1.7 GB under `~/.konan`). Linux and Windows skip those targets.

```bash
cd android
./gradlew assembleDebug        # debug APK, pseudo-locales on, application id suffix .debug
./gradlew check                # unit tests of every module, lint (missing translations are errors), fuzz targets replayed
bash ../scripts/fuzz.sh 60      # fuzz each Jazzer target for 60 s (3600 before a release; test plan 3.4)
./gradlew assembleRelease      # unsigned when keystore.properties is absent
./gradlew bundleRelease        # refuses without keystore.properties (docs/RUNBOOK.md Step 6)
./gradlew -PreviewVersionCode=YYYYMMDD9n bundleRelease   # with the languages under review, internal track only (architecture A-23)
```

`keystore.properties` lives next to this file and is ignored by git:

```
storeFile=/absolute/path/zangbundel-appsigning.jks
storePassword=...
keyAlias=...
keyPassword=...
```

## Modules

| Module | Kind | Content |
|---|---|---|
| `core/model` | Kotlin Multiplatform | `Portable.kt` (what Java gave the core, written out: UTF-8, hex, base64, a byte buffer), ids, song references, setlist entries, gathering and role states |
| `core/songformat` | Kotlin Multiplatform | common code in `src/main/kotlin`, the platform's part behind `Platform.kt` (`src/jvmMain`, `src/appleMain`), `src/commonTest` on every target; canonical form, hash, limits, report codes; the song parser (`SongParser`, `Song`: metadata, sections, canonical line list, the 11.3 codes a single file can raise, the BLE licence summary), the library file (`LibraryFileParser`, `Library`) and the import check across a library's files (`LibraryImport`), release archives and snapshots (`ArchiveImport` on a bounded `ZipReader`), setlists (`SetlistParser`, `SetlistResolver`, `SetlistWriter`), the release index and the URLs a leader pastes (`ReleaseIndex`, `LibraryUrl`) |
| `core/protocol` | Kotlin Multiplatform | common code in `src/main/kotlin`, the platform's part in `Platform.kt` (a lock) and `payload/PlatformDeflate.kt`, twelve test classes in `src/commonTest` on every target; `Transport` and `Crypto` interfaces, protocol constants, bounded CBOR codec (`cbor/`), erasure code (`fec/`), coded frame codec, framer and reassembler (`frame/`), section 9 payloads, the signed state, DEFLATE and sealed payloads (`payload/`), `ProtocolError` with the 8.3 codes, the carousel scheduler (`carousel/`), singer, leader and slot state machines with `SingerEngine` and `LeaderSession` that run them against a `Transport` (`engine/`), the GATT service, client and Data stream (`gatt/`), beacon and join-link codecs (`beacon/`) |
| `core/testing` | Kotlin/JVM | fake clock, `JvmSodiumCrypto` (lazysodium-java), `SimulatedAir` and `SimulatedTransport` (advertising with loss, GATT with slots and latency, in virtual time), conformance corpus (test fixture, never ships) |
| `core/framework` | Kotlin Multiplatform, Apple targets only | packages `core/model`, `core/songformat` and `core/protocol` as `ZangbundelCore.framework` for the iOS app in `../ios` (architecture A-29), with `Conformance`, which runs the corpus check on the device, and `SingerSession`, the singer's side of a campfire for the iOS app; no Android module depends on it |
| `platform/ble` | Android | `AndroidTransport`: beacon, legacy and extended data sets, continuous scan, GATT server and client (`AndroidGatt.kt`); `AdvertisingProbe` for the radio check; Bluetooth permissions |
| `platform/crypto` | Android | `SodiumCrypto` on lazysodium-android |
| `platform/storage` | Android | Room database (libraries, songs with an FTS4 search table, setlists, the import report), the install pipeline (`InstallPlan`, `LibraryFiles`: staging and swap, `LibraryInstaller`, `RoomLibraryIndex`), `LibraryStorage` (the app's way in; Room stays inside), the combined songbook and its lyric search (`Songbook`, `FtsQuery`), prepared setlists (`Setlists`, `RoomSetlists`, `SetlistIds`), gathering memories (`Memories`, `RoomMemories`), `StartupSweep`; JVM tests for the pipeline, the DAO waits for instrumented tests |
| `platform/net` | Android | `HttpsFetcher`: HTTPS only, no http redirects, fixed user agent, size cap |
| `platform/apple` | Kotlin Multiplatform, Apple targets only | for the iOS app (architecture A-30, A-31): `AppleTransport`, the protocol's `Transport` over CoreBluetooth (so far scanning and the GATT client), and `AppleCrypto`, the `Crypto` interface over libsodium; `AppleCryptoTest` runs on macOS and in the iOS simulator; no Android module depends on it |
| `app` | Android | `ZangbundelApp`, `AppContainer`, `MainActivity`, Compose theme, `GatheringService`, the one gathering, leading or singing (`gathering/Gathering`, `gathering/BluetoothAccess`) with its start, leader and singer screens (`ui/gathering/`), the gathering memories (`ui/memories/`, guiDesign D-49), first use and privacy (`ui/firstuse/`), settings (`ui/settings/`) and About (`ui/about/`), adding and updating libraries (`library/LibraryRepository` over `HttpsDownloads`), the configuration-screen backdrop, the home screen, the songbook and reading a song, prepared setlists, and the library screen (`ui/ConfigurationScreen`, `ui/HomeScreen`, `ui/songbook/`, `ui/setlists/`, `ui/library/`, guiDesign D-21, D-50 to D-54, D-59; `library/SetlistBook`, `library/SetlistTransfer`), the reception bar island (`ui/singer/ReceptionIsland`, guiDesign D-81), manifest, resources; `src/radiocheck` (debug and fieldtest only) holds the radio check screen, `src/release` its empty stand-in (the two-phone test was removed on 2026-10-27) |

Versions are pinned in `gradle/libs.versions.toml`; a new dependency needs a row in architecture
section 8 in the same change. `gradle/verification-metadata.xml` is regenerated with
`./gradlew --no-configuration-cache --refresh-dependencies --write-verification-metadata sha256 assembleDebug check assembleRelease`
whenever a dependency changes; `--refresh-dependencies` matters, or poms already in the local cache are left out.
The `aapt2` entries for `-linux` and `-osx` are added by hand from Google Maven's `.sha256` sidecars (a Windows
machine records only `-windows`); a new AGP version needs them fetched again. The same holds for the Kotlin/Native
compiler `kotlin-native-prebuilt` (`-linux-x86_64`, `-macos-aarch64`, `-windows-x86_64`): Maven Central has no `.sha256`
sidecar for it, so the hash of another host's file is computed from the download after its SHA-1 matched the `.sha1`
sidecar; a new Kotlin version needs all three again. Native tasks to add when regenerating on a Mac:
`:core:model:compileKotlinIosArm64 :core:songformat:compileKotlinIosArm64 :core:protocol:compileKotlinIosArm64`.

Every source file starts with `SPDX-License-Identifier: Apache-2.0`.
