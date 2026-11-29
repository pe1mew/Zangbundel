# Multiplatform core: `core/protocol` – 2026-11-29

Architecture A-28 (v0.31), assessment SP-44 (v0.36), test plan 3.1 (v0.25). The working tree of `main` at `13e5496` plus the conversion, before it is committed. On the Mac: Apple M1, macOS 27.2.1, Xcode 27.2, Temurin JDK 17.0.21.1, Kotlin 2.4.21, build-tools 36.0.0. Only the row *The Windows PC* ran there; nothing here ran on CI, in the F-Droid container or on a real iPhone.

| Check | How | Result |
|---|---|---|
| The whole project | `./gradlew check`, dependency verification on | **Pass.** |
| `core/protocol` on the JVM | `:core:protocol:jvmTest` | **Pass**, 222 tests: the 215 the module had before the conversion, 4 in `DifferentialTest`, 3 in `PlatformEqualityTest`. |
| `core/protocol` natively | `:core:protocol:macosArm64Test` and `:iosSimulatorArm64Test`: the twelve test classes moved to `src/commonTest`, with `PlatformEqualityTest` | **Pass**, 128 tests on each. |
| `core/songformat` and `core/model` after their helpers moved to `core/model` | `allTests` of both | **Pass:** 80 on the JVM and 6 natively on each platform for `core/songformat`, 2 on each for `core/model`. |
| Compiles for the iPhone | `compileKotlinIosArm64` of the three modules | **Pass.** Not run on a phone. |
| The written-out code against Java | `DifferentialTest` in `core/protocol`: the bit set against `BitSet` (20 000 sets), base64url decoding (300 000 strings) and encoding (100 000 arrays), hex against `format` (100 000 values), the byte buffer against `ByteArrayOutputStream` (20 000 sequences), the two text cuts against their Java versions (200 000 strings with lone surrogates) | **Pass:** no difference. |
| Inflating reads alike | `PlatformEqualityTest`: fifteen streams (exact, over the cap, lacking the last zero byte, lacking two bytes, one and two bytes after the end, empty, garbage, stored blocks, a reserved block type), the JVM's verdict and message expected on every platform | **Pass** on the JVM, macOS and the iOS simulator. |
| The lock | `PlatformEqualityTest`: taken again by its holder, gives the block's value, free after a non-local return | **Pass** on the three. Not tested under contention from several threads. |
| Saved fuzz inputs | `fuzzTest` of both modules in `check` | **Pass.** |
| Fuzzing, CI budget | `bash scripts/fuzz.sh 60`: all sixteen targets | **Pass:** 0 findings, 64 to 66 s each. **The release budget (an hour each, G-09) is not run.** |
| The release APK is reproducible | `clean assembleRelease` with `--no-daemon --no-build-cache --no-configuration-cache`, in the repository and in a copy of the tree in another folder | **Pass on one machine:** both 5 908 066 bytes, SHA-256 `74e110b0536c884d71f28358275873c8caddc2b577593ffcbff9f77b8f00a2d1`. |
| What changed in the APK | `unzip -lv` of this APK and of CI's for `main` at `13e5496` (run 46195175727, `436191ed…`), compared entry by entry | Three entries differ: `classes.dex` (4 302 140 to 4 303 240 bytes), the baseline profile (26 and 6 bytes more), and one service file R8 names differently. The file is 16 384 bytes larger, one alignment step. No entry added or removed. |
| Dependency verification | Regenerated with `--refresh-dependencies` and the three `compileKotlinIosArm64` tasks | 132 lines added, none removed: the Apple variants of kotlinx-coroutines (core and test) and of atomicfu, which coroutines brings, and `kotlin-stdlib-common`. The four entries added by hand are kept. |
| The Windows PC | `cd android && ./gradlew check` on the branch `multiplatform-protocol` at `c635dc0`, working tree clean, run by the owner | **Pass** (2026-11-29, as pasted by the owner): `BUILD SUCCESSFUL in 2m 40s`, 389 actionable tasks, 118 executed, 271 up to date. Again with `./gradlew check --rerun-tasks`, every task run and none taken from earlier results: `BUILD SUCCESSFUL in 1m 49s`, 389 of 389 executed. Dependency verification on, so what Windows fetched for this change was accepted. `~/.konan` on the PC holds `kotlin-native-prebuilt-windows-x86_64-2.4.21`, there since 2026-11-28 20:35: Windows does fetch the archive whose checksum was added by hand. The Apple targets are compiled on Windows too (`compileKotlinIosSimulatorArm64` and `compileKotlinMacosArm64` of `core/songformat` and `core/protocol`, seen in the owner's `--rerun-tasks` run); linking and running the native tests need the Mac. The release APK was not built here. Compiler warnings, no errors: in `core/songformat` an extension `toHex()` shadowed by a member of `ContentHash` (`ArchiveImport.kt:239:61`) and an unnecessary `!!` (`Setlist.kt:106:31`); in `core/protocol` the Beta notice for `expect`/`actual` classes (`Platform.kt:15:10`, `Platform.jvm.kt:4:10`, `Platform.apple.kt:6:10`), an unnecessary safe call (`SingerEngine.kt:215:90`) and an unnecessary `!!` (`SingerEngine.kt:399:84`, and `StateTest.kt:166:61` in the tests); in `platform/ble` an unnecessary safe call (`AndroidTransport.kt:196:35`); in the app an unnecessary `!!` (`Gathering.kt:879:44`, `engine!!.leave()` in `Gathering.leave`, older than this change). With `--rerun-tasks` the app and platform modules add warnings in code this change does not touch: the deprecated Compose `TabRow` and `tabIndicatorOffset` (`LeaderSheet.kt`, `RoundButtons.kt`), redundant calls (`LibraryRepository.kt:149`, `JoinQr.kt:102`, `SingerScreen.kt:353`) and a nullable `ClassLoader?` in three tests (`LibraryInstallerTest.kt` in `platform/storage`, `LibraryRepositoryTest.kt` and `PackageDecisionTest.kt` in the app). |

**Found on the way.**

- `java.util.zip.Inflater` is given one zero byte more than the stream has, so the JVM accepts a stream that lacks only a final zero byte. zlib called directly would refuse it; the Apple side therefore gives the same extra byte and applies the same rule to bytes after the stream.
- A coroutine `Mutex` could not replace `synchronized` in `LeaderGattService` without changing its callers: 19 of the 22 locked sections are in 14 functions that do not suspend. The module has an `expect class Lock` instead; the owner confirmed it on 2026-11-29.
- Kotlin/Native refuses a comma or parentheses in a test name; 30 names changed.
- `Map.toSortedMap` is JVM only; the state's document map is now sorted with `entries.sortedBy { it.key }`, the same order.

**Open.**

- CI on Linux for this change (run 46241764482 was running on 2026-11-29 08:23); the F-Droid container (architecture Q6). `./gradlew check` on the Windows PC passed (above).
- The release-budget fuzz run of the sixteen targets (G-09) before the next release.
- The engine, GATT service, payload and beacon tests run on the JVM only, because `core/testing` is a JVM module: the protocol engines have not run natively.
- The lock under contention on iOS, and anything at all on the iPhone XR.
