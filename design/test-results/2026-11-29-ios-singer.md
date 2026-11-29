# iOS singer: first run against an Android leader – 2026-11-29

Architecture A-30 and A-31 (v0.35), assessment SP-46 and SP-48 (v0.42). The working tree of `main` at `cf55995` plus the singer, before it is committed. Built in a copy of the tree on the Mac (Apple M1, macOS 27.2.1, Xcode 27.2, Kotlin 2.4.21), because the release-budget fuzz run was using the checkout. Phones: the owner's iPhone XR (iOS 18.7.7) with the debug build, started from the Mac with `-singer auto`; a Samsung S9 (SM-G960F, Android 10) with Zangbundel 0.5.2 from Google Play, driven over adb. On one desk, a hand's width apart. One run. CI ran afterwards (the row *CI on Linux*), and the Windows PC and the F-Droid container after that (their rows, recorded on Windows).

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
| The Windows PC | `cd android && ./gradlew check` on the branch `ios-singer` at `a62cd90`, working tree clean, run by the owner | **Pass** (2026-11-29, from the owner's screenshots): `BUILD SUCCESSFUL in 2m 59s`, 403 actionable tasks: 321 executed, 75 from cache, 7 up to date. Dependency verification on. The Apple variants compile on Windows, the new `platform/apple` included (`compileKotlinMacosArm64`, `compileKotlinIosSimulatorArm64`); the native test tasks are disabled there (*cannot run on the current host*). Warnings only, the same as on `multiplatform-protocol` (`2026-11-29-multiplatform-protocol.md`); none from `platform/apple` or `core/framework`. |
| The F-Droid container | On the Windows PC, `bash scripts/fdroid-container-test.sh --commit HEAD --no-binaries` on the branch `ios-singer` (`a62cd90`), run by the owner; image `fdroidserver@sha256:1ea8bef1…0dac`, fdroidserver `fa7b54e`, fdroiddata `9a23e9c49` (2026-11-29) | **Pass.** `readmeta`, `lint`, `rewritemeta`, `checkupdates` exit 0; *Successfully built … from a62cd908* (Gradle 4 m 35 s), the fuzz inputs removed by `scandelete`; `fdroid scanner` 0 problems. **The APK is identical to CI's** (`cmp` against CI's APK of `c635dc0`, which the CI row gives for this branch too): 5 908 066 bytes, SHA-256 `74e110b0…8f00a2d1`. No Kotlin/Native compiler fetched (no `konan` or `prebuilt` in the log). |

**Not measured or not done.**

- **The screen.** Everything above is read from the app's status lines over USB. Nobody looked at the lyric page; its layout is unchecked.
- **How long a song takes.** No timing was taken.
- **Leaving** from the iPhone, a campfire with a join code, a second singer, distance, a locked screen, the app in the background.
- **Android on the Mac and on Windows.** `./gradlew check` was not run on the Mac, because the fuzz run was using the checkout; CI answers for Android (above). `./gradlew check` on the Windows PC and the F-Droid container passed (above), the container's APK identical to CI's.
- **The transport has no test of its own**; it needs a radio.

**Found on the way.**

- `SingerEngine` looks only at manufacturer data for beacons (encoding A). An iPhone that leads sends encoding B in its local name, which the engine does not read; that is why Zangbundel 0.5.2 on Android showed the probe's test leader but never connected to it (`2026-11-29-ios-radio-probe.md`). To be built with the iOS leader.
- The Xcode build runs Gradle with dependency verification on, so a new dependency without its checksums stops the iOS build, as it should.

## The owner's first hands-on run, the same afternoon

The owner used the phones by hand: the S9 leading, the iPhone XR, a Samsung S23 and the Huawei as singers. Reported: the XR joined and showed the first song and the second; the first song, selected again on the S9, did not come back on the XR. After that a campfire led by the S9 showed songs on no phone at all, "works once, not any more". Looked at over adb while it was happening; two separate causes.

**1. The iPhone did not turn back to a song it already had (iOS, fixed, not yet seen working).** A song is sent once; when the leader returns to it, the singer engine delivers the new state but not the song again. The Android app keeps the songs it received and turns its page on every state; `SingerSession` showed a song only when one arrived. It now keeps the campfire's songs by content hash (at most 64, gone when the campfire is left or ends), follows the state's current song, and shows the title and waits when it does not have the song yet. Built and installed on the XR; the owner has not repeated the run.

**2. A campfire started within a minute of ending the last one loses its radio (Android app 0.5.2, not fixed).** Seen on the S9: a campfire ran from 14:14:00 with four advertisers (the beacon and three data sets); at 14:17:23 all four stopped and the gathering notification was removed; from 14:17:24 one advertiser ran, alone, while the screen showed a campfire leading with a song being sung, 0 singers, and no foreground service. The cause is in the code: *Afsluiten* puts the app back on the home screen at once and lets the old session linger for 60 s, sending the end, before it calls `transport.stopAdvertising()` and `transport.stopServer()` and stops `GatheringService` (`Gathering.end`, `LeaderSession.end`, `END_LINGER_MS`). A new campfire started inside those 60 s shares the transport, so the old session's stop takes away the new one's advertising sets, its GATT server and the service. The new session's next beacon update starts the beacon again and nothing else: no song is broadcast, nobody can register, and Android may stop the app in the background. Every singer is affected, whatever the phone. The automated runs earlier in the day did not meet it because they waited longer between campfires.

Until it is fixed: after *Afsluiten*, wait a full minute before starting the next campfire, or close the app in between.

This is the Android app that testers have.

**Fixed in the source the same day, by the owner's word ("Yes, fix it here"); not in a release, and not tried on a phone.**

- `LeaderSession.end` stops the radio when its linger is over, and at once when it is cancelled in the linger; before, a cancelled end left the advertising sets and the server running.
- The app keeps the tail of an ended campfire in one place (`EndTail`), and leading, resuming and joining each finish it first, waiting until the radio and the service are let go. So an ended campfire's end is sent for a minute, or until this phone starts or joins the next one; ble-protocol 10.10 says so from v0.53.
- What it costs: a singer of the old campfire who had not heard the end when the next one starts learns of it from the 5-minute timeout instead. The home screen listens 5 s before a campfire can be started (FR-GATH-16), so the end has been on the air at least that long.

| Check | How | Result |
|---|---|---|
| The defect, in a test | `EndLingerTest` in `core/protocol`, run before the fix: one simulated phone leads, ends, and leads again ten seconds later | **Failed as on the S9**: the cancelled end did not stop the radio (`[start]` where `[start, stopAdvertising, stopServer]` was expected). |
| The fix | The same three tests after it, and `EndTailTest` in the app (four tests) | **Pass**, 7 of 7: an end cut short lets go at once; the next campfire keeps its radio past the old minute and a singer registers with it; left alone the end still lingers its minute and stops once. |
| Everything else | `./gradlew check assembleRelease` in a copy of the tree, dependency verification on | **Pass**, 3 m 47 s. The unsigned release APK is 5 891 682 bytes, SHA-256 `a35d1f6a76d08559d0ae51cd4dce87c67460d04a05b5c195331465c119d74bdf`: it differs from 0.5.2's, as the app's code changed. |

| On the S9 | The debug build of `9d775c3` installed beside the Play app, the default library added by the owner, driven over adb with every control found by its text. An open campfire was led, ended at 17:18:30 (*Afsluiten*), and a second one started at 17:19:12, 42 s into the old minute | **Pass.** At 17:20:13, past the old minute, the second campfire still had four advertisers and `GatheringService` in the foreground; in 0.5.2 this sequence left one advertiser and no service. No singer was present at that moment. One run. |
| A singer with the second campfire | The iPhone XR, unlocked by the owner, started from the Mac with `-singer auto` at 17:44 while that second campfire was still leading | **Pass.** It found the campfire, registered (the S9 showed 1 singer) and was connected within 25 s. |
| Back to an earlier song | On the S9 *Nu zingen* for one song (17:44:55), a second (17:45:31) and the first again (17:45:58); the iPhone's own log read after each | **Pass.** The first two each arrived with title and 10 items after a repair connection; on the return the title and the 10 items of the first song were shown at once, from what the session had kept. One run, read from the log; nobody looked at the iPhone's screen. |
| The end, with the lyrics dropped | *Afsluiten* on the S9 at 17:46:55 | **Pass.** Within 12 s the iPhone was at ended with no title and no items: the change made after the first run (FR-DATA-01) is now seen working. |
| CI on Linux | The pull-request run on `9d775c3`, the commit with the code change (run 46272305596) | **Pass**, 9 m 16 s. Its unsigned release APK is byte for byte the Mac's: 5 891 682 bytes, SHA-256 `a35d1f6a…d74bdf`. The run on the later commit, which changes records only, had just started when this was written. |

Not done: the Windows PC and the F-Droid container. The release-budget fuzz run was going in the checkout while this was copied in: its targets from that moment on compile `core/protocol` with this change, which is in the leader's engine and not in the code the targets fuzz.
