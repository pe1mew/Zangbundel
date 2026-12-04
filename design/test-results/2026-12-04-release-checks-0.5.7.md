# Release checks 0.5.7 – 2026-12-04

Test plan section 6 for version 0.5.7 (versionCode 2026120401), on the Mac, on the working tree of `main` at `ffcb002` with the version change, before that change is committed. Compared with 0.5.6 (tag `v0.5.6`, `1003b26`; its unsigned release APK `342f2a83…4c086638`).

**What changed in the app since 0.5.6** (`git diff v0.5.6 -- android`, outside tests: 12 files):

| Change | Where |
|---|---|
| A start whose beacon finds no free advertiser is its own failure, and the start and resume screens say so in a dialog, with a new text in five languages (issue 11; A-35, D-24, D-67) | `Transport.kt` (`NoFreeAdvertiser`), `AndroidTransport.kt` (the set's start returns its status), `StartScreen.kt`, `ResumeScreen.kt`, `strings.xml` in `values`, `values-nl`, `values-de` and, under review, `values-fr` and `values-it` |
| The leader's debug log says whether another campfire is near, not its name | `Gathering.kt` |
| A comment on the singer count | `LeaderGattService.kt` |

| Check | How | Result |
|---|---|---|
| **G-01** Permissions | `aapt2 dump badging` of the 0.5.7 release APK; `git diff v0.5.6` on the manifests | **Pass.** No manifest changed; the APK reports 0.5.7 and 2026120401, with 14 permission lines; no manifest and no dependency changed. |
| **G-02** Backup | `git diff v0.5.6` on the manifests and `res/xml` | **Pass.** Nothing changed; nothing new is stored. |
| **G-03** Network during a campfire | `git diff v0.5.6 -- android` searched for network calls | **Pass by code.** None added. |
| **G-04** Network during import | Packet capture | **Not run**, as for every release since 0.4.0: no capture app on the phones. |
| **G-05** Logs | every added `Log` call in the diff | **Pass.** Two lines, in debug builds only (R8 removes `Log.d` from the release, `proguard-rules.pro`): `leader other gathering nearby: yes` or `none`, which before wrote the other campfire's name, and `resume failed: <exception class>`, which before wrote the exception's message. |
| **G-06** Dependencies | `git diff v0.5.6` on `android/gradle` and the build files | **Pass.** Unchanged but for the two version lines. |
| **G-07** Reproducibility | A fresh clone of the tagged commit against CI's unsigned APK | **Pass** (2026-12-04, on the Windows PC). A fresh clone of tag `v0.5.7` (`bc98fad`, `core.autocrlf=false`) in `C:\Users\drasv\build\zangbundel-0.5.7`, `assembleRelease --no-daemon --no-build-cache --no-configuration-cache`, no `keystore.properties` (`BUILD SUCCESSFUL in 2m 58s`, 220 tasks executed), against CI's unsigned APK of the same commit (run 47365610586, push to `main`, success): both 5 909 346 bytes, SHA-256 `b023d9489d1de907fb3425542678ea1e6c3ed40c8510582f178afc9ce03c932f`; `cmp` finds no difference. The same as the Mac's working-tree APK. |
| **G-08** Signature | `apksigner verify -v --print-certs` (build-tools 34.0.0) on the GitHub APK and a Play install | **GitHub APK: pass** (2026-12-04, on the Windows PC). The owner signed the build of G-07 with apksigner 34.0.0 and the app signing key, `--v1-signing-enabled false`, from Command Prompt: v2 and v3 verified, v1 not, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `57867b3f…a2c89b10`; versionCode 2026120401, versionName 0.5.7. Release https://github.com/pe1mew/Zangbundel/releases/tag/v0.5.7, published 2026-12-04 15:46 UTC (not a draft or pre-release, marked Latest), with `zangbundel-0.5.7.apk`, 5 919 114 bytes, SHA-256 `0361477a9691a4ee1f8798e30e7d0fe9ea7e496374d1b3d549fbdab6adfdfeba`, the same as the file signed. The bundle, `C:\Users\drasv\build\zangbundel-0.5.7-2026120401.aab`, 7 718 917 bytes, SHA-256 `694e4941811cea1768c46f284b2920fc281331a9fe1877f7bb8d89830049e850`, is signed with the upload key `C0:A3:C6:…:95:17:2A` (built in a checkout whose `android/` is the tag's). **Play install: pass** (2026-12-04, on the Mac, after the owner reported 0.5.7 accepted and deployed). Installed by Play (installer `com.android.vending`, versionCode 2026120401, versionName 0.5.7) on the S9 and the Huawei; `base.apk` pulled from each, the two byte-identical (SHA-256 `b3030cf5a09cf98a…`, 8 127 935 bytes). `apksigner verify -v --print-certs` (build-tools 36.0.0): v2 and v3 verified, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, certificate SHA-256 `57867b3f…a2c89b10`, the same as the GitHub APK; plus Google's source stamp, as on every Play install. The S23 was not checked (not on USB). |
| **G-09** Fuzzing | every target whose code changed | **Pass: no target is due.** The protocol fuzz target builds a `LeaderGattService` and a `Transport.ClientHandle`; in `LeaderGattService` only a comment changed, and `Transport` gained a new exception class that the target does not reach. Nothing changed in `core/songformat` or `core/model`. All targets replay their saved inputs in `check`. |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.49 | **Pass.** Unchanged since 0.5.6: no permission, storage, network or received bytes were touched. |

**Build.**
- `./gradlew check assembleRelease` with the native tests of `core/protocol` passes (2026-12-04, `BUILD SUCCESSFUL`, 578 tasks).
- `check-design.sh`, `check-translation.py all`, `ios-strings.py --check` and `store-metadata.sh --check` pass.
- The unsigned release APK of the working tree: 5 909 346 bytes, SHA-256 `b023d9489d1de907fb3425542678ea1e6c3ed40c8510582f178afc9ce03c932f`.

**Reviews.** The new failure and its text went through `/review-changes` with independent reviewers when built (issue 11, `c13b0d2`), when reworded (`b79000d`) and when made a dialog (`ffcb002`); the fixes of each last round were checked by building and on the phone, not reviewed again.

**On the phones, with debug builds of this code** (`2026-12-04-issue-11-huawei.md`): on the Huawei, whose one advertiser was taken, the start failed with the stack's "no free advertiser", and the start screen showed the new text, complete, in all five languages; as a dialog in German, after which the setlist choice was in view again.

**Not done:**
- The release build on a phone: after the upload, as for 0.5.6.
- The resume screen's dialog on a phone, and a large font size.
- A campfire run. Since 0.5.6, which ran its campfire on the release build on 2026-12-04 (`2026-12-03-release-checks-0.5.6.md`), the broadcast changed only in the failure path of the beacon's start in `AndroidTransport` (a set's start now returns the stack's status, and "too many advertisers" for the beacon is its own failure; a successful start takes the same path as before), the GATT service only in a comment, the singer not at all.

**Known and not fixed:**
- On the Huawei of issue 11 a campfire cannot start: its one advertiser is taken, the log pointing to Google Play services, and nothing a user switches off was found to free it. It can still sing along.
- The lost leave between the Huawei and a leading S9 (`2026-12-04-lost-leave-huawei.md`): below both apps; the count is an upper bound, *aangemeld*.
- A singer refused through more than 64 page items can lose the current song; during a long repair pause a newly pushed song that needs repair waits for it.
- The leader is not told on screen that Bluetooth is off or that its radio did not come back; no "limited capacity" note in degraded mode.
- From the 0.5.6 list, the pictures of `design/ble/seq-06-end-gathering` are no longer older than their source: rendered again on the Windows PC (`d501eaf`).

**For the Windows PC, after the owner's commit and tag `v0.5.7`:** the bundle with the upload key and the Play upload with the release notes of `docs/store-listing/`, G-07 on a fresh clone of the tag against CI, the APK signed with the app signing key for the GitHub release (G-08), the F-Droid entry and its container test; then `README.md`, which still names 0.5.6.

**After the tag (2026-12-04, the Windows PC).** All of the above done: tag `v0.5.7` on `bc98fad` (annotated, tag object `2dd4659`), G-07 passes, the GitHub release carries the APK signed with the app signing key (G-08 above), and F-Droid's build container builds the tag identically and accepts that APK's signature (`2026-12-04-fdroid-0.5.7.md`). The owner uploaded the bundle to Play and submitted it for review on the internal and closed-testing tracks on 2026-12-04; a second upload of the same file for the second track was refused (*Versiecode 2026120401 is al gebruikt*), as Play refuses any version code twice: the second track takes the bundle from the library. `README.md` names 0.5.7. G-08 on a Play install passed on the Mac the same evening (the row above).
