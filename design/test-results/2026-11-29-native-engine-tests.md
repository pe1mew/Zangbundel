# The engine tests run natively – 2026-11-29

Architecture v0.38 (A-28's open point closed), test plan v0.27 (3.1, 3.3). `main` at `3063609` plus the iOS join-code change and this one, before either is committed. Built and run in a copy of the tree on the Mac (Apple M1, Xcode 27.2, Kotlin 2.4.21), because the release-budget fuzz run was using the checkout. One run of each row.

Why: an iPhone stopped that evening on a fault in `SingerEngine` that the JVM does not show (`design/test-results/2026-11-29-ios-name-code.md`), and every test that runs the engines was a JVM test.

What changed: the seven test classes that run a leader and singers on the simulated radio (`EndLingerTest`, `JoinProtectionTest`, `LeaderPublicationTest`, `ResumeTest`, `SimulationScenariosTest`, `SingerEngineTest`, `SongsAheadTest`; 36 tests) moved from `core/protocol/src/test` to `src/engineTest`, which is compiled into the JVM tests and into the Apple tests. The simulated radio and the fake clock moved within `core/testing` to `src/simulation`, unchanged. Seventeen test names lost a comma or parentheses, which Kotlin/Native refuses. No test's body changed except where it takes its crypto and its song file from: `testCrypto()` and `testSongFile()`, one pair per platform.

| Check | How | Result |
|---|---|---|
| Do the native tests show the fault | The fix in `SingerEngine.state` taken out again, then `:core:protocol:macosArm64Test` | **They do.** 168 tests, 2 failed: *S-04 group size* ("every singer gets the push") and `EndLingerTest`'s second gathering ("the singer could register", expected 1, was 0). A singer engine that stops shows as a singer that misses what follows; the exception itself is not in the report. |
| The same with the fix | `:core:protocol:macosArm64Test` | **Pass**, 168 of 168: the 132 of before and the 36 that moved. |
| In the iOS simulator | `:core:protocol:iosSimulatorArm64Test` | **Pass**, 168 of 168. |
| On the JVM | `:core:protocol:jvmTest`, part of `check` | **Pass**, 229 of 229. |
| Everything else | `./gradlew check assembleRelease`, dependency verification on | **Pass**, 1 m 25 s on a warm build. No new artefact was needed. The unsigned release APK is `3f9f9e51…a82b55`, the same as before this change and after the engine fix: moving tests does not reach the app. |

## What this does and does not cover

- The engines now run natively against the simulated radio with the crypto the iPhone app uses (`AppleCrypto`, libsodium), so a signed state made and verified natively and a sealed Join are part of every scenario.
- Natively the three tests that carry a real song file carry one written in the test instead: a native test has no resources to read the conformance corpus from. The engines carry a song as bytes and do not read it.
- The CoreBluetooth transport is not in these tests; only a phone exercises that.
- On Linux and Windows the Apple targets are skipped, so CI and the Windows PC run these tests on the JVM only. The native run happens on a Mac.

## Not done

- The Windows PC, the F-Droid container, CI.
- `core/testing` as a multiplatform module; it stays a JVM module, with its simulation in a source folder the Apple tests compile.
