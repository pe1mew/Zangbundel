# Release checks 0.5.6 – 2026-12-03

Test plan section 6 for version 0.5.6 (versionCode 2026120301), on the Mac, on the working tree of `main` at `8166456` with the version change, before that change is committed. Compared with 0.5.5 (tag `v0.5.5`, `23d1d00`; its unsigned release APK `0f368f91…160d86f11`).

**What changed in the app since 0.5.5** (`git diff v0.5.5 -- android`, outside tests: 12 files):

| Change | Where |
|---|---|
| The list of campfires and the leader's note of another gathering read encoding A only (ble-protocol v0.57) | `Gathering.kt`; a comment in `Transport.kt` |
| An ended campfire leaves the list after 1 s of "ended" beacons, the leader's note at the end of that listen (v0.60) | `GatheringList.kt` (new, shared), `NearbyList.kt` (new), `OtherCampfires.kt`, `Gathering.kt` |
| A leader's advertising sets and GATT server are opened again when Bluetooth comes back (v0.61); a stopped leader sends nothing more to the radio; a start that fails half way lets go of what it opened | `AndroidTransport.kt`, `AndroidGatt.kt`, `LeaderSession.kt` |
| A singer ends on the signed state, not on the beacon's flag (v0.62) | `SingerMachine.kt`, `SingerEngine.kt` |

`SingerSession.kt` changed too; it is the iOS app's and is not in the Android build.

| Check | How | Result |
|---|---|---|
| **G-01** Permissions | `aapt2 dump badging` of the 0.5.6 release APK; `git diff v0.5.5` on the manifests | **Pass.** No manifest changed; the APK reports 0.5.6 and 2026120301 and the permissions of 0.5.5: no camera, location only up to SDK 30, Bluetooth scan with `neverForLocation`. The receiver for the adapter's state is registered at run time and not exported, as it has been for the scan since 0.5.4; it is now also registered while leading. |
| **G-02** Backup | `git diff v0.5.5` on the manifests and `res/xml` | **Pass.** Nothing changed; nothing new is stored. |
| **G-03** Network during a campfire | `git diff v0.5.5 -- android` searched for network calls | **Pass by code.** None added; the changed code is Bluetooth and the state machines. |
| **G-04** Network during import | Packet capture | **Not run**, as for every release since 0.4.0: no capture app on the phones. |
| **G-05** Logs | every added `Log` call in the diff | **Pass.** Two new lines, in debug builds only (R8 removes `Log.d` from the release, `proguard-rules.pro`): `nearby ended, entry removed` (a constant) and `leader radio restored count=… failed=…` (a count and a yes or no). |
| **G-06** Dependencies | `git diff v0.5.5` on `android/gradle` and the build files | **Pass.** Unchanged but for the two version lines; `verification-metadata.xml` untouched. |
| **G-07** Reproducibility | A fresh clone of the tagged commit against CI's unsigned APK | **Pass** (2026-12-03, on the Windows PC). A fresh clone of tag `v0.5.6` (`1003b26`, `core.autocrlf=false`) in `C:\Users\drasv\build\zangbundel-0.5.6`, `assembleRelease --no-daemon --no-build-cache --no-configuration-cache`, no `keystore.properties` (`BUILD SUCCESSFUL in 2m 20s`, 220 tasks executed), against CI's unsigned APK of the same commit (run 47170841353, push to `main`, success): both 5 908 066 bytes, SHA-256 `342f2a83ba31039d29a9807dec8711d987321e4b96aadeb51931519d4c086638`; `cmp` finds no difference. The same as the Mac's working-tree APK. |
| **G-08** Signature | `apksigner verify -v --print-certs` (build-tools 34.0.0) on the GitHub APK and a Play install | **GitHub APK: pass** (2026-12-03, on the Windows PC). The owner signed the build of G-07 with apksigner 34.0.0 and the app signing key, `--v1-signing-enabled false`, from Command Prompt: v2 and v3 verified, v1 not, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `57867b3f…a2c89b10`; versionCode 2026120301, versionName 0.5.6. Release https://github.com/pe1mew/Zangbundel/releases/tag/v0.5.6, published 2026-12-03 18:32 UTC (not a draft or pre-release, marked Latest), with `zangbundel-0.5.6.apk`, 5 919 114 bytes, SHA-256 `92aeb9bf50c2c1f8db441c07d29954a2e44ea09498115ebe3bc29dbd7fd47a68`, the same as the file signed. The bundle, `C:\Users\drasv\build\zangbundel-0.5.6-2026120301.aab`, 7 716 608 bytes, SHA-256 `1fb71c9bcee86072ded8c72b0402f1aa6ddb301e9894f2e3ec9a968f43d5deb9`, is signed with the upload key `C0:A3:C6:…:95:17:2A` (built in a checkout whose `android/` is the tag's). **Play install: not yet**; on the Mac with the S9 and the S23 once Play offers 0.5.6. **Play installs: pass** (2026-12-04, on the Mac). The S9 and the S23 each had 0.5.6 (2026120301) installed by the Play Store (`installerPackageName=com.android.vending`; on the S9 since 2026-12-03 21:52). `base.apk` pulled from each, 8 127 935 bytes, apksigner 34.0.0: v2 and v3 verified, one signer, SHA-256 `57867b3f…a2c89b10`, the app signing certificate, and Play's source stamp `3257d599…733bbd6d`, as for 0.5.5. |
| **G-09** Fuzzing | every target whose code changed | **Pass: no target is due.** Nothing changed in `core/songformat` or `core/model`, nor in `Beacon.kt` with the beacon codec the protocol target reads. The changed classes of `core/protocol` are `GatheringList`, `LeaderSession`, `SingerEngine` and `SingerMachine`; the fuzz targets import none of them (a search of `android/core/*/src/fuzz` for the four names finds nothing; of `engine/` they use `ResumeRecord` only, unchanged). All targets replay their saved inputs in `check`. |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.49 | **Pass.** New since 0.5.5: SP-46 narrowed (v0.46), SP-51 found and resolved (v0.47 to v0.49): the unsigned beacon's "ended" flag no longer ends a gathering on a singer and no longer takes a campfire off a list at the first beacon. Accepted and written down there: a forged beacon can delay a repair and can hide the leader's note of another gathering until the next listen. The leader's restart after Bluetooth has no entry of its own: it uses no new permission, stores nothing and reads nothing from the air. |

**Build.**
- `./gradlew check assembleRelease` with the native tests of `core/protocol` passes (2026-12-03, `BUILD SUCCESSFUL`, 578 tasks).
- `check-design.sh`, `check-translation.py all`, `ios-strings.py --check` and `store-metadata.sh --check` pass.
- The unsigned release APK of the working tree: 5 908 066 bytes, SHA-256 `342f2a83ba31039d29a9807dec8711d987321e4b96aadeb51931519d4c086638`.

**Reviews.** Each change went through `/review-changes` with independent reviewers before its commit: the reading of encoding A only on 2026-12-02 (`eb75cc9`, as its commit says), the list rule two rounds (the second after the rework to the one-second wait), the leader's restart two rounds, the singer's end one round. The fixes that followed the last round of the restart and of the singer's end were tested and not reviewed again.

**On the phones, with debug builds of this code** (`2026-12-02-phones-no-text-beacon.md`, `2026-12-03-ended-by-signed-state.md`, `2026-12-03-ios-end-and-list.md`):
- Listing, joining with a code, songs and leaving, in both directions between the S9 on this code and the S23 on 0.5.5.
- An ended campfire left the S9's list with the "ended" beacons, under the rule as released. The S9 as leader named the S23's campfire from encoding A alone; that it dropped the note after the campfire's end was seen with the first build of that day, which acted on the first "ended" beacon.
- The leading S9 came back on the air after Bluetooth off and on, three runs, the last with the code as released: 26 s off, the S23 still counted, the next song shown, its leave received, no advertiser left after the end's 60 s.
- The S9 as singer was ended by the S23's final state 1.2 s after the beacon changed.
- The iPhone XR is not part of this release; the same shared code ran on it on 2026-12-03.

**Not done:**
- **The release build on a phone**, when this was written; done on 2026-12-04, below.
- The leader's restart on a phone other than the S9, with an extended set, with a connection open at the moment Bluetooth goes off, or when a restore needs its second try.
- The singer's read of the final state over a connection, and a forged beacon: simulated only.
- The leader's note dropping an ended campfire under the rule as released: `OtherCampfiresTest` only.
- More than one singer; the Huawei.

**Known and not fixed:**
- The leader is not told on screen that Bluetooth is off or that its radio did not come back.
- As listed for 0.5.4: the lost leave on the Huawei; issue 11 (a phone with one advertising instance is offered to lead); a singer refused through more than 64 page items can lose the current song; during a long repair pause a newly pushed song that needs repair waits for it. The fourth item of that list, the leader after Bluetooth off and on, is fixed in this release.
- The pictures of `design/ble/seq-06-end-gathering` are older than their source.

**For the Windows PC, after the owner's commit and tag `v0.5.6`:** the bundle with the upload key and the Play upload with the release notes of `docs/store-listing/`, G-07 on a fresh clone of the tag against CI, the APK signed with the app signing key for the GitHub release (G-08), the F-Droid entry and its container test; then `README.md`, which still names 0.5.5.

**After the tag (2026-12-03, the Windows PC).** All of the above done: tag `v0.5.6` on `1003b26`, G-07 passes, the GitHub release carries the APK signed with the app signing key (G-08 above), and F-Droid's build container builds the tag identically and accepts that APK's signature (`2026-12-03-fdroid-0.5.6.md`). The owner uploaded the bundle to Play's internal and closed-testing tracks on 2026-12-03. `README.md` names 0.5.6. G-08 on a Play install: done on the Mac on 2026-12-04 (the G-08 row), with a campfire on the release build (below).

**On the phones, with 0.5.6 from Play** (2026-12-04, 09:02 to 09:08 on the S9's clock; the first run of this release build on a phone). The S9 operated over adb, the S23 by the owner. A release build writes no log, so this rests on the S9's screen and on the system's own list of advertisers (`dumpsys bluetooth_manager`).

*The S9 leads, the S23 sings: the leader after Bluetooth off and on.*

| Time | S9, Zangbundel 0.5.6 from Play |
|---|---|
| 09:02 | Leads an open campfire with one song pushed; four advertisers of the app in the system's list; the S23 joins (the owner), one singer counted |
| 09:02:38.4 | The owner switches Bluetooth off |
| 09:02:58.2 | Bluetooth on again, after 20 s |
| 09:02:58.29 to .33 | The app's four advertisers started again, by the system's list |
| 09:03 | Still one singer; a second song pushed, shown on the S23 (the owner); the owner leaves there and the count goes to 0 |
| 09:04:09 | The campfire ended on the S9 |
| 09:05:20 | No advertiser of the app in the system's list |

*The S23 leads, the S9 sings: joining, a song, the end.* The S23's campfire had a join code. On the S9 the list showed it with its name; the code dialog came up; with the code the page showed *verbonden* and *Wachten op het eerste lied…* within 12 s. The owner pushed a song and ended the campfire about ten seconds later. At 09:08:10 the S9 showed the orange bar that the campfire has ended, over the song that had been pushed; a tap returned to the list, which did not hold the campfire.

What this does not show: how the end reached the S9 (the release build says nothing of it; in the debug build of the same code it was the signed state, `2026-12-03-ended-by-signed-state.md`), and how long it took. Not run with the release build: a wrong join code, the list while a campfire ends (the S9 was in the campfire), the Huawei, the iPhone.

