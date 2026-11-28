# Proposal: preparing the repository for an iOS app

| Field | Value |
|---|---|
| Proposal | Prepare the repository for an iOS app developed on an Apple silicon Mac (M1), next to the Android app built on the Windows PC: decide the shared-code question (architecture Q5), make the core modules shareable, write down how two machines work on one repository, and fill the specification gaps an iOS app opens. |
| Date | 2026-11-28 |
| Status | **Decided by the owner on 2026-11-28** (section 9), after a spike on the Mac (section 8). Nothing is built or changed in the repository yet. |
| Asked by | The owner, 2026-11-28: "how can we prepare this repo for the creation of a ios app?", then "the ios app will developed on apple scilicon M1 not here". |
| Affects | `design/architecture.md` (A-04, A-05, Q5, section 4, section 8), `design/functional-requirements.md`, `design/test-plan.md`, `design/security-privacy-assessment.md`, a new iOS runbook, `CLAUDE.md`, `memory/`, CI, the core modules `core/model`, `core/songformat`, `core/protocol` |
| Requirements | FRD section 1 (iOS later, same functions, interoperable over BLE); FR-BLE-08; NFR-TEST-01; guiDesign D-75, D-76 |

## 1. Where things stand

- **The FRD** names Android as the first platform and requires that an iOS version can follow with the same functions and interoperate over BLE.
- **The protocol already covers iOS.** An iOS leader advertises the beacon in text form (ble-protocol 6.3, encoding B), cannot run the broadcast data channel and serves everything over GATT (6.x, 15.2); an iOS singer scans in the foreground and repairs over GATT after being in the background (15.2). Signatures and sealed boxes are libsodium on both platforms, so the bytes match (8.4, Q14, Q15).
- **The core is free of Android** (A-04): `core/model`, `core/songformat` and `core/protocol` are Kotlin/JVM modules; BLE, storage, network and UI are Android modules at the edges.
- **The choice is deferred** (A-05, Q5): at the start of the iOS phase the owner chooses between a shared Kotlin Multiplatform core with a SwiftUI front end and a native Swift implementation. Either way the conformance corpus (A-21, `android/core/testing/src/main/resources/conformance/`) proves that both apps read songs, setlists, archives and packages byte for byte alike.
- **The corpus is platform-neutral:** songs, setlists, archives, packages and libraries with expected results in JSON, not tied to the JVM.

## 2. Q5: a shared Kotlin core or native Swift

| | A. Kotlin Multiplatform core, SwiftUI app | B. Native Swift app |
|---|---|---|
| What is shared | `core/model`, `core/songformat`, `core/protocol` compiled for iOS (`iosArm64`, `iosSimulatorArm64`) as a framework the Swift app calls | Nothing but the specifications and the corpus |
| Byte-exact parts (canonical form, content hash, line list, CBOR, frames, signatures) | One implementation | Two implementations, kept equal by the corpus |
| Effort before the first iOS screen | Make the core multiplatform (section 3), set up the Kotlin/Native build on the Mac | Write the song parser, canonicaliser, CBOR, frame, erasure and protocol engines again in Swift |
| Effort after | A change to the format or protocol is made once | Every change twice, in two languages |
| Build | Gradle with Kotlin/Native and Xcode on the Mac; the Android build on Windows unchanged | Xcode only on the Mac; Gradle untouched |
| Risk | Kotlin/Native and Swift interop; a larger framework in the iOS app | The two parsers drift where the corpus has no case |

**Recommendation: A.** The parts that must be identical across phones (hashes the protocol matches songs by, signed states, the line list that positions point into) are exactly the parts a shared core keeps identical; the corpus then guards the platform edges instead of a second parser. The UI, BLE (CoreBluetooth), storage and crypto binding stay native Swift in both options.

## 3. The core is less portable than A-05 says

A-05 says the core uses the JVM only through a short named list (NFC normalisation, SHA-256, raw DEFLATE, ZIP reading, the secure random source, the crypto interface). The code as of `38912b2` uses more. Every Java import in the main source sets:

| File | Java APIs |
|---|---|
| `protocol/beacon/Beacon.kt` | `ByteBuffer`, `CodingErrorAction`, `ByteArrayOutputStream` |
| `protocol/beacon/JoinLink.kt` | `Base64` |
| `protocol/cbor/Cbor.kt` | `ByteArrayOutputStream`, `ByteBuffer`, `CharacterCodingException`, `CodingErrorAction` |
| `protocol/frame/Reassembler.kt` | `BitSet` |
| `protocol/payload/Deflate.kt` | `ByteArrayOutputStream`, `Deflater`, `Inflater`, `DataFormatException` |
| `protocol/gatt/TransferStream.kt` | `ByteArrayOutputStream` |
| `protocol/gatt/LeaderGattService.kt` | `synchronized` blocks (22 in the core, all here) |
| `songformat/ArchiveImport.kt` | `ByteBuffer`, `CharacterCodingException`, `MessageDigest`, `OffsetDateTime`, `DateTimeParseException` |
| `songformat/Canonical.kt` | `MessageDigest`, `Normalizer` |
| `songformat/PackageImport.kt` | `ByteBuffer`, `CharacterCodingException`, `MessageDigest`, `OffsetDateTime`, `DateTimeParseException`, `Base64`, `Normalizer` |
| `songformat/ReleaseIndex.kt` | `ByteBuffer`, `CharacterCodingException`, `OffsetDateTime`, `DateTimeParseException` |
| `songformat/Setlist.kt` | `ByteBuffer`, `CharacterCodingException`, `Normalizer`, `Locale` |
| `songformat/SongParser.kt` | `ByteBuffer`, `CharacterCodingException`, `CodingErrorAction`, `Normalizer` |
| `songformat/TagLabel.kt` | `Locale` |
| `songformat/LibraryFile.kt` | `ByteBuffer` (strict UTF-8 decoding) |
| `songformat/ZipReader.kt` | `ByteBuffer`, `CharacterCodingException`, `Locale`, `CRC32`, `Inflater`, `DataFormatException` |

Five `@Volatile` fields are JVM annotations as well. `core/testing` (`JvmSodiumCrypto`, `MessageDigest`, `SecureRandom`) is test-only and can stay JVM.

Grouped by what it would take:

| Group | Where | Way to common Kotlin (to be checked when built) |
|---|---|---|
| Strict UTF-8 decoding (`ByteBuffer` + `CharacterCodingException`/`CodingErrorAction`) | 9 files | The standard library's `ByteArray.decodeToString(throwOnInvalidSequence = true)` |
| A growing byte buffer (`ByteArrayOutputStream`) | 4 files | A small buffer class of our own in `core/model` |
| `Base64` (URL-safe without padding, and standard) | 2 files | The standard library's `kotlin.io.encoding.Base64`, if its status in Kotlin 2.4 suits; otherwise a short codec of our own |
| `BitSet` | 1 file | A small bit array of our own |
| `Locale` (case folding) | 3 files | `lowercase()` without a locale, which is already locale-independent in common Kotlin |
| RFC 3339 times (`OffsetDateTime`) | 3 files | A strict parser of our own for the one format the specs allow, or `kotlinx-datetime` (a new dependency: architecture section 8 and the free-software rule) |
| `synchronized`, `@Volatile` | `LeaderGattService` | Coroutine `Mutex`, which the core already uses elsewhere, or `atomicfu` (a new dependency) |
| NFC, SHA-256, DEFLATE/CRC-32 (A-05's list) | 6 files | Small `expect`/`actual` interfaces: Java on Android; on iOS `NSString` canonical mapping, CommonCrypto or libsodium, and zlib from Kotlin/Native's platform libraries |

**This step can be done now, on Windows, without deciding Q5.** It changes no behaviour: every conformance vector, unit test and fuzz input must give the same result before and after, and that is what `./gradlew check` and the corpus already test. It also helps option B, because a Swift port would follow the same small interfaces. It should be done module by module, starting with `core/model` and `core/songformat`.

## 4. Two machines, one repository

The Android app stays on the Windows PC; the iOS app is developed on the M1. Proposed rules:

- **What is built where.** Android builds, signing, Play and F-Droid releases: Windows (unchanged). iOS builds, signing, TestFlight and the App Store: the Mac. The shared core builds and tests on both; Kotlin/Native for iOS builds only on the Mac.
- **Who edits what.** One machine at a time per area: `android/` on Windows, `ios/` on the Mac, the shared core where the current task is. A task that spans both finishes and is pushed before the other machine starts on it.
- **Git stays manual and the owner's on both machines**, as `CLAUDE.md` says.
- **The repository already suits a Mac checkout.** `.gitattributes` pins scripts and `gradlew` to LF and keeps the corpus byte-exact; `CLAUDE.md`, `android/README.md`, the RUNBOOK, TRANSLATING, the test plan and the architecture contain no Windows paths. `docs/FDROID-RUNBOOK.md` has six PowerShell commands with `C:\` paths; they are for Android releases, which stay on Windows.
- **Memory is the part that does not travel.** `memory/` holds this PC's facts as if they were general: `C:\Users\drasv\build`, the JDK path, adb serials, the scratchpad. A Claude session on the Mac reads them as its own. Proposed: a short section in `memory/MEMORY.md` that says which facts belong to the Windows PC, and an iOS topic file (`memory/ios.md`) for the Mac's own facts (Xcode version, simulators, test iPhones, signing team); `CLAUDE.md` gets one row in *Before You Start* for iOS work.
- **Signing material stays out of the repository** on both machines. iOS signing lives in Xcode and App Store Connect, as the Android keys live in the password manager.

## 5. Specification gaps to fill before the first iOS screen

- **FRD:** what an iOS leader can and cannot do (foreground only, no broadcast channel, so slower song delivery for large groups); passing the app on without internet is not possible on iOS (the FRD already notes this for distribution); minimum iOS version.
- **Architecture:** the decision on Q5; an iOS section for modules, storage (the Room schema has no iOS counterpart: SQLite through GRDB, or a multiplatform database), the crypto binding (Swift-Sodium, or a multiplatform libsodium binding from Maven Central) and the allowed-dependency list for iOS, held to the free-software rule.
- **GUI design:** D-76, whether iOS shares the Android string files; which decisions change on iOS (system back gesture, no foreground service notification).
- **Protocol:** a field check of 6.3 and 15.2 on real iPhones; the iOS camera and the join link through a universal link (`apple-app-site-association` beside the existing `assetlinks.json` on `pe1mew.github.io`).
- **Security and privacy assessment:** an entry for the iOS app before it is designed in (permissions: Bluetooth, camera only through the system camera; App Store privacy labels matching the Play Data safety form).
- **Test plan:** device tests with mixed Android and iOS phones, and field tests with an iOS leader.
- **A new `docs/IOS-RUNBOOK.md`:** Apple Developer Program, bundle identifier (permanent like the Android application ID), signing, TestFlight for the testers, App Store review.

## 6. Order of work

1. The owner decides section 7.
2. Section 3, the portable core, on Windows: module by module, `./gradlew check` and the corpus unchanged after each.
3. Architecture and FRD amendments, assessment entry, the memory split of section 4.
4. On the Mac: the multiplatform build of the core (option A), `ios/` with a SwiftUI shell that parses the corpus and passes every vector, before any BLE work.
5. CoreBluetooth singer first (it is the larger group and needs no broadcast), then the iOS leader in degraded mode; mixed-phone device tests.

## 7. Decisions for the owner

1. **Q5:** option A (Kotlin Multiplatform core, SwiftUI) or B (native Swift). Recommended: A.
2. **Start section 3 now** on Windows, ahead of the iOS phase? It changes no behaviour and suits both options. Recommended: yes.
3. **New dependencies** for the portable core, if needed: `kotlinx-datetime`, `atomicfu`, or own small code instead. Recommended: own code where it is short (RFC 3339 parsing, bit array, byte buffer), coroutine `Mutex` instead of `atomicfu`.
4. **The two-machine rules and the memory split** of section 4.
5. **Minimum iOS version and the test iPhones** for the Mac.

## 8. Spike on the Mac (2026-11-28)

Asked by the owner on 2026-11-28 ("do the spike on this mac"), after saying that iOS work can start now, that the test iPhone is an iPhone XR (iOS 18.7.7) and that there is no Apple Developer Program enrolment yet. Done in a scratch clone of `057cc92` on the M1 (macOS 27.2.1, Xcode 27.2, Temurin JDK 17.0.21.1, Kotlin 2.4.21); nothing in this repository was changed. The patch is `design/proposals/2026-11-28-kmp-spike.patch` (applies to `057cc92` with `git apply`). It is a spike, not the conversion: its sources are marked `SPIKE`.

**What was converted.** `core/model` and `core/songformat` from Kotlin/JVM to Kotlin Multiplatform with the targets `jvm`, `iosArm64`, `iosSimulatorArm64` and `macosArm64`. The common code stays in `src/main/kotlin`; the JVM calls moved to `src/jvmMain`, the Apple ones to `src/appleMain`, behind six functions: `nfc`, `nfd`, `isNfc`, `sha256`, `crc32`, `inflateRaw`. The JVM tests moved to `src/jvmTest` unchanged; the fuzz targets stay a JVM compilation. 36 files, 826 lines added, 135 removed (131 of the added lines are `verification-metadata.xml`).

**Results.**

| Check | Result |
|---|---|
| The module's own JVM tests and the fuzz replay, on the converted code | Pass, unchanged. `./gradlew check` passes for the whole project. |
| The corpus through common code (`CorpusTest`), on the JVM, natively on macOS and in the iOS simulator | 17 song, 12 library, 24 archive and 13 setlist vectors: 0 differences on each of the three. |
| Package vectors, the three platforms compared line by line (verdict, codes, fingerprint, the SHA-256 of every installed file) | 59 of 60 identical. Run with a verifier that always says yes, because common code has no Ed25519 yet; the one vector that expects SIG-03 was skipped. |
| Compiles for the iPhone (`iosArm64`) | Yes, both modules. **Not run on the iPhone XR:** that needs code signing. |
| The Android release APK from the converted tree | Builds, 5 891 682 bytes as 0.5.2, SHA-256 `69c1081f…3441fce` (0.5.2: `efdb7ecb…`), different as expected when code changes. **Not built twice:** its reproducibility is not checked. |
| `verification-metadata.xml`, regenerated on the Mac without `--refresh-dependencies` | 640 to 653 components: the multiplatform plugin, `kotlin-native-prebuilt` and `swift-export-embeddable` 2.4.21, the iOS and macOS variants of kotlinx-serialization, caffeine and two opentelemetry artefacts. |

**Findings.**

1. **The standard library's Base64 is not a replacement for Java's** (corrects section 3). It refuses non-zero unused bits in the last character, which `java.util.Base64` accepts: 39 644 of 400 000 generated inputs differed. The spike has a decoder of its own that reads as Java does (0 differences on the same inputs).
2. **A date parser of our own needs a differential test.** The first version disagreed with `OffsetDateTime.parse` in two places the corpus has no case for: Java accepts an offset of hours only (`+02`), and refuses the year `-0000`. After both were fixed, 400 000 generated inputs show no difference in acceptance and none in ordering.
3. **A lone surrogate encodes differently.** `"\uD800".encodeToByteArray()` gives `?` (3F) on the JVM and U+FFFD (EF BF BD) natively. Strict UTF-8 input cannot hold one, but a JSON `\ud800` escape in a manifest can, so a hash over such text would differ between Android and iOS. To settle in the conversion: refuse lone surrogates where JSON text is read, or encode through a function of our own.
4. **No difference found** between the JVM and the native runs in NFC and NFD (also for four sequences of recent Unicode versions), `lowercase()` (final sigma, dotted İ, ẞ, Deseret), the regular expressions the parsers use (`\p{Mn}`, `\s`, case-insensitive matching), strict and lenient UTF-8 decoding, SHA-256, CRC-32 and raw inflate (declared size, truncated, garbage, empty). A probe list, not a proof.
5. **Three more JVM-only calls** than section 3 lists: `String.codePointCount`, `String.offsetByCodePoints` and `String.format` (`%02x`, `U+%04X`), each replaced by a few lines; `@JvmInline` needs its import in common code.
6. **The Kotlin/Native compiler is a verified dependency.** `kotlin-native-prebuilt` is recorded for `macos-aarch64` only, and takes 1.7 GB under `~/.konan`. **Not checked:** whether the Windows PC, CI (Linux) and the F-Droid container fetch their own variant when only Android tasks run; if they do, the entries are added by hand as for `aapt2` (`android/README.md`), and the F-Droid build must be tried in the container (`scripts/fdroid-container-test.sh`) before the conversion is merged.

**What this means for section 7.** Decision 1: option A is feasible for the two modules tried; `core/protocol` (coroutines, `synchronized`, `BitSet`, DEFLATE) is not tried. Decision 2: the conversion keeps `DifferentialTest` and `ProbeTest` of the patch next to the corpus, and finding 6 is settled first. Decision 3: own code for base64 and the date parser, as the spike has it; no new dependency was needed. Decision 5: the iPhone XR sets the minimum at iOS 18 or lower.

## 9. The owner's decisions (2026-11-28)

Taken on the Mac after the spike of section 8. The documents they change (architecture A-05 and Q5, FRD, `CLAUDE.md`, `memory/`) are not changed yet; each is amended when its step of section 6 is done.

| # | Decision | Taken |
|---|---|---|
| 1 | Q5, shared code | **Option A:** `core/model`, `core/songformat` and `core/protocol` become Kotlin Multiplatform, with a SwiftUI app on top. |
| 2 | The portable core | **Now, on the Mac** (not on Windows, as section 6 step 2 said): the Mac builds Android, passes `check` and runs the native tests. Module by module, with the differential tests of the spike and a release-budget fuzz run; the Windows PC pulls the result. First the Kotlin/Native compiler is checked on CI and in the F-Droid container (section 8, finding 6). |
| 3 | New dependencies | **None:** own code for base64 and the date parser, coroutine `Mutex` for locks. |
| 4 | Two machines, memory | **Per-machine memory files:** `memory/machine-windows.md` and `memory/machine-mac.md` for each machine's paths, tools and devices, `memory/MEMORY.md` for shared facts only (instead of the `memory/ios.md` of section 4). Android signing and releases stay on Windows; iOS builds and signing on the Mac; the shared core on either, one machine per task, pushed before the other starts. |
| 5 | Minimum iOS, test phones, account | **iOS 17.** The test phone is the owner's iPhone XR (iOS 18.7.7, its last major version); iOS 17 is tested in a simulator, if Xcode 27.2 offers that target (not checked). **Apple Developer Program: later, before TestFlight;** until then the app runs on the XR with a free Apple ID in Xcode. |
