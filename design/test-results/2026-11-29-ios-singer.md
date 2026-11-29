# iOS singer: first run against an Android leader – 2026-11-29

Architecture A-30 and A-31 (v0.35), assessment SP-46 and SP-48 (v0.42). The working tree of `main` at `cf55995` plus the singer, before it is committed. Built in a copy of the tree on the Mac (Apple M1, macOS 27.2.1, Xcode 27.2, Kotlin 2.4.21), because the release-budget fuzz run was using the checkout. Phones: the owner's iPhone XR (iOS 18.7.7) with the debug build, started from the Mac with `-singer auto`; a Samsung S9 (SM-G960F, Android 10) with Zangbundel 0.5.2 from Google Play, driven over adb. On one desk, a hand's width apart. One run. CI ran afterwards (the row *CI on Linux*). Nothing here ran on Windows or in the F-Droid container.

| Check | How | Result |
|---|---|---|
| The crypto binding against fixed values | `:platform:apple:macosArm64Test` and `:iosSimulatorArm64Test`, `AppleCryptoTest` | **Pass**, 7 tests on each: RFC 8032's test signature reproduced; a signature, a sealed box and a hash made by lazysodium on the JVM verify and open; changed and wrong-sized input refused. |
| The framework with the transport and the session | `:core:framework:linkDebugFrameworkIosArm64` and `…IosSimulatorArm64` | **Pass.** |
| The app builds | `xcodebuild` for a real iPhone, Debug (signed) and Release (unsigned) | **Pass**, both. The Release bundle has no conformance corpus and is 7.2 MB; the Debug bundle has it. |
| Finding the campfire | The S9 led an open campfire; the iPhone searched | **Pass.** Listed within seconds of Bluetooth coming on. |
| Joining | The iPhone joined the first open campfire it heard | **Pass.** Two documents arrived by broadcast, among them the leader's state, whose signature the iPhone verified with libsodium; then the status went to connected and the leader showed *1 zanger*: the sealed Join over GATT was accepted. |
| A pushed song | *Nu zingen* on the S9, twice, two different songs | **Pass.** Each arrived with its title and its parts (11 and 10 items) and was shown only after its file matched the hash in the signed state. One repair connection was made after each push, both successful. |
| The end | *Kampvuur beëindigen* on the S9 | **Pass.** The iPhone went to ended within eight seconds. In this run the lyrics stayed on the page; the session was changed afterwards to drop them at the end (FR-DATA-01), and that change was built but not run again. |
| CI on Linux | Pull request 13 of `pe1mew/Zangbundel`, runs 46262966115 (`08a1398`) and 46263053937 (`8661e6f`), `ubuntu-latest` | **Pass**, both; the second took 9 minutes. `check` passes with the module `platform/apple` in the project and the four new checksum entries accepted. **The unsigned release APK is identical to the one before the singer:** 5 908 066 bytes, SHA-256 `74e110b0536c884d71f28358275873c8caddc2b577593ffcbff9f77b8f00a2d1`. So the Android app is unchanged. |
| Dependency verification | Regenerated for the new module | 50 lines added, none removed: the four artefacts of `multiplatform-crypto-libsodium-bindings` 0.9.6 (common, `iosarm64`, `iossimulatorarm64`, `macosarm64`). |
| Design documents | `bash scripts/check-design.sh` | **Pass.** |

**Not measured or not done.**

- **The screen.** Everything above is read from the app's status lines over USB. Nobody looked at the lyric page; its layout is unchecked.
- **How long a song takes.** No timing was taken.
- **Leaving** from the iPhone, a campfire with a join code, a second singer, distance, a locked screen, the app in the background.
- **Android on the Mac and on Windows.** `./gradlew check` was not run on the Mac, because the fuzz run was using the checkout; CI answers for Android (above). Windows and the F-Droid container have not built this.
- **The transport has no test of its own**; it needs a radio.

**Found on the way.**

- `SingerEngine` looks only at manufacturer data for beacons (encoding A). An iPhone that leads sends encoding B in its local name, which the engine does not read; that is why Zangbundel 0.5.2 on Android showed the probe's test leader but never connected to it (`2026-11-29-ios-radio-probe.md`). To be built with the iOS leader.
- The Xcode build runs Gradle with dependency verification on, so a new dependency without its checksums stops the iOS build, as it should.
