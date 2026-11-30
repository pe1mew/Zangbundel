# Release checks 0.5.4 – 2026-11-30

Test plan section 6 for version 0.5.4 (versionCode 2026113001), on the Mac, on the working tree of `main` at `bca644e` with the version change, before that change is committed. Compared with 0.5.3 (tag `v0.5.3`, `a058b7a`; its unsigned release APK from CI's run 46443852036, `803f6521…56e308c4`). The first release prepared on the Mac; signing, the uploads and the F-Droid container test are the Windows PC's (`memory/machine-windows.md`).

**What changed in the app since 0.5.3**, all for a singer, all found in the phone tests of 2026-11-30 (`2026-11-30-phones-0.5.3.md`):
- **the join-code gate holds only what goes on the page** (`Admission` in `core/protocol`, which the app now uses instead of its own copy; `SingerEngine.Event.forThePage`): a singer accepted more than about half a minute after a wrong code saw an empty page;
- **a new code is sent whatever the state** and **a refused code is not sent again** (`SingerMachine`): after a wrong code and ten seconds without the leader the right code was never sent; a refused singer sent its wrong code again at every new state;
- **the scan comes back when Bluetooth does** (`AndroidTransport`; ble-protocol v0.54 15.1);
- **a failed repair is not taken for a failed registration**, and **repairs that keep failing wait longer**, to 30 s (`SingerMachine`, `SingerEngine`; ble-protocol v0.55 10.4);
- two lines in the debug log: the result code of a join's answer, and at acceptance how many items were held and how many songs are on the page;
- not in the APK: `core/framework`, `platform/apple` and `ios/` (the iOS app, which got its join code, name and leave since 0.5.3).

Changed files in what the APK is built from: `Gathering.kt` (and the app's `Admission.kt` removed), `AndroidTransport.kt`, and in `core/protocol` `Admission.kt` (new), `SingerEngine.kt`, `SingerMachine.kt` and a comment in `Platform.kt`; 173 lines added, 67 removed (`git diff v0.5.3 --shortstat`). No resource, manifest or text of the app changed.

| Check | How | Result |
|---|---|---|
| **G-01** Permissions | `aapt2 dump permissions` and `dump xmltree --file AndroidManifest.xml` (build-tools 36.0.0) of CI's 0.5.3 APK and the 0.5.4 release APK, compared | **Pass.** The same 14 permissions. The manifests differ only in `versionCode` and `versionName`. Not debuggable. The new broadcast receiver in `AndroidTransport` is registered at run time, not exported, and is not in the manifest. |
| **G-02** Backup | `git diff v0.5.3` on the backup and data-extraction rules, the manifests and `platform/storage` | **Pass.** No change. |
| **G-03** Network during a campfire | `git diff v0.5.3 --stat` on `platform/`, `core/model`, `core/songformat` and the gathering code | **Pass by code.** `platform/crypto`, `platform/net` and `platform/storage` are unchanged. `platform/ble` changed in `AndroidTransport.kt` only: it starts the scan again when the adapter reports on; no socket, no new peer. The changes in `SingerMachine` decide when a singer connects to its leader over GATT, not to whom. |
| **G-04** Network during import | Packet capture | **Not run:** no capture app on the phones. `platform/net` and the import's network code are unchanged since 0.4.0. Open with D-10's capture. |
| **G-05** Logs | `git diff v0.5.3` on the Kotlin sources the APK is built from, for added or removed `Log.`, `println` or `FieldLog` calls | **Pass:** two lines added, both codes and counts only (architecture A-20): `singer Joined result=<code>` and `singer admitted held=<n> songs=<n>`. Seen in `adb logcat` on the S9 with debug builds. Noted, older than this release and for the owner: the lines `singer hint <song id>` carry a song identifier. Not rerun with `adb logcat` on a release build. |
| **G-06** Dependencies | `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` in an export of tag `v0.5.3` and here, the artefact coordinates compared | **Pass.** The same 305 coordinates, no difference. `libs.versions.toml` and `verification-metadata.xml` are unchanged since the tag; the build files of `core/protocol` and `core/testing` changed for the tests: source folders (`src/engineTest`; `src/simulation`, which is in `core/testing`'s own main set, a module the app does not ship) and a test dependency of the Apple tests on `platform/apple`; none of it reaches the APK, `app/build.gradle.kts` in `versionCode` and `versionName` only. |
| **G-07** Reproducibility | A fresh clone of the tagged commit, built without `keystore.properties`, compared with CI's unsigned APK | **Pass** (2026-11-30, on the Windows PC). A fresh clone of tag `v0.5.4` (`bd677b8`, `core.autocrlf=false`) in `C:\Users\drasv\build\zangbundel-0.5.4`, `assembleRelease --no-daemon --no-build-cache --no-configuration-cache`, no `keystore.properties` (`BUILD SUCCESSFUL in 2m 31s`, 220 tasks executed), against CI's unsigned APK of the same commit (run 46499283300, push to `main`, success): both 5 908 070 bytes, SHA-256 `22534f2d0e1534c9695de39bbad1302876d7c9a86fed1c31a2a5da06e8435eb5`; `cmp` finds no difference. The same as the Mac's working-tree APK (below). |
| **G-08** Signature | `apksigner verify -v --print-certs` (build-tools 34.0.0) on the GitHub APK and a Play install | **GitHub APK: pass** (2026-11-30, on the Windows PC). The owner signed the build of G-07 with apksigner 34.0.0 and the app signing key, `--v1-signing-enabled false`, from Command Prompt: v2 and v3 verified, v1 not, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `57867b3f…a2c89b10`; versionCode 2026113001, versionName 0.5.4. Release https://github.com/pe1mew/Zangbundel/releases/tag/v0.5.4, published 2026-11-30 20:17 UTC (not a draft or pre-release, marked Latest), with `zangbundel-0.5.4.apk`, 5 919 114 bytes, SHA-256 `31c90a46319925ecca6abd0ec31a15d0237cb9a8a17376645606aac4102bfc70`, the same as the file signed. The bundle, `C:\Users\drasv\build\zangbundel-0.5.4-2026113001.aab`, 7 707 691 bytes, SHA-256 `59bac8a22c9f2c71c89b69edecc1eaf04d5a90d91eaecab8abe4bc42b239ba88`, is signed with the upload key `C0:A3:C6:…:95:17:2A` (built in a checkout whose `android/` is the tag's). **Play install: not yet**, on the Mac after the upload (apksigner 34 is there). |
| **G-09** Fuzzing | `scripts/fuzz.sh 3600` on every target whose code changed since 0.5.3 | **Pass: no target is due.** Nothing changed in `core/songformat` or `core/model` (`git diff v0.5.3 --stat`: empty). In `core/protocol` the changed classes are `Admission`, `SingerEngine`, `SingerMachine` and a comment in `Platform.kt`; the fuzz targets import none of them (`grep -rn "SingerEngine\|SingerMachine\|Admission" android/core/*/src/fuzz`: nothing; of `engine/` they use `ResumeRecord` only, unchanged). All sixteen ran an hour each for 0.5.3 (`2026-11-30-fuzz-release-budget.md`) and replay their saved inputs in `check`. The test plan's own words (3.4, G-09) are an hour per target before a release; running only the targets whose code changed is the practice of the records since 0.5.1, followed here. |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.45 | **Pass.** Since 0.5.3: SP-49 (iOS, not in this release); SP-50, the leader counts no wrong join codes, Medium, accepted with its reasons (unchanged by this release: 0.5.3 behaves the same); SP-43 has an as-built note for the gate, which shows nothing more before acceptance than before. The receiver for the adapter's state adds no permission and parses nothing received over the air. No data to the developer; the Data safety declaration stays "no data collected". |

**Build.**
- `./gradlew check assembleRelease` with the native tests of `core/protocol` passes (2026-11-30, `BUILD SUCCESSFUL`, 578 tasks); `core/protocol` runs 238 tests on the JVM and 177 on each of macOS and the iOS simulator.
- `check-design.sh` (187 requirements, FRD v0.26), `check-translation.py all` and `store-metadata.sh --check` pass.
- The unsigned release APK of the working tree: 5 908 070 bytes, SHA-256 `22534f2d0e1534c9695de39bbad1302876d7c9a86fed1c31a2a5da06e8435eb5`.
- `bundleRelease` is not run here: it needs the upload key, which is on the Windows PC only.

**On the phones** (2026-11-30, evening). Debug builds of `bca644e`, the code of this release without the version change; the S23 led with 0.5.3 from Play and a join code. Times are each phone's own.

| Time | Samsung S9 (Android 10), singer, operated over adb |
|---|---|
| 20:42:12 | Wrong code; the leader answers result 1; the code dialog is back |
| 20:42:37 | The owner switches Bluetooth off |
| 20:42:47 | RECONNECTING |
| 20:42:58.964 | Bluetooth on; the scan starts 22 ms later |
| 20:43:02 | LISTENING, after a repair; the dialog is still all that is shown |
| 20:43:17 | Right code entered, 65 s after the refusal |
| 20:43:22 | Accepted (result 0); `singer admitted held=7 songs=3`; the page shows the campfire, "verbonden" and the current song |

That is the gate fix, both join-code fixes and the scan fix in one run. The iPhone XR (iOS 18.7.7), started from the Mac as a singer with a wrong code and the right one 150 s later: `wrong_code` with an empty page and 0 documents counted for those 150 s, then `connected` with the current song's title, 21 items on the page and 5 documents delivered. Its console was read, its screen was not looked at.

Earlier the same day, with debug builds of the commits before: the runs of `2026-11-30-phones-0.5.3.md`, in which each of these faults was found and each fix first seen.

**Not done on a phone:** the release build of 0.5.4 itself (it is built on the Windows PC with the tag); a leader running this code (the leader's code did not change); the longer repair pause and the repair that fails during a registration (unit tests only); the Huawei; more than one run of each.

**Known and not fixed in 0.5.4:**
- a leave notice can still be lost when every retry goes to the same stale leader address (3 of 15 rounds on the Huawei in 0.5.2);
- a phone with one advertising instance, held by another service, is offered to lead and then cannot start (issue 11);
- a leader whose Bluetooth is switched off and on: its advertising and its service are not started again (not looked at);
- a singer refused through more than 64 page items can lose the current song; during a long repair pause a newly pushed song that needs repair waits for it.

**For the Windows PC, after the owner's commit and tag `v0.5.4`:** the bundle with the upload key, G-07 on a fresh clone of the tag against CI, the APK signed with the app signing key for the GitHub release (G-08), the Play upload with the release notes of `docs/store-listing/`, the F-Droid entry and its container test.

**After the tag (2026-11-30, the Windows PC).** All of the above done: tag `v0.5.4` on `bd677b8`, G-07 passes, the GitHub release carries the APK signed with the app signing key (G-08 above), and F-Droid's build container builds the tag identically and accepts that APK's signature (`2026-11-30-fdroid-0.5.4.md`). The owner uploaded the bundle to Play's internal and closed-testing tracks on 2026-11-30, with the store-listing release notes in nl-NL, de-DE and en-GB. G-08 on a Play install is still to do, on the Mac.
