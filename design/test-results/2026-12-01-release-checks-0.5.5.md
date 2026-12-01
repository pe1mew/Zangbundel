# Release checks 0.5.5 – 2026-12-01

Test plan section 6 for version 0.5.5 (versionCode 2026120101), on the Mac, on the working tree of `main` at `612eb00` with the version change, before that change is committed. Compared with 0.5.4 (tag `v0.5.4`, `bd677b8`; its unsigned release APK `22534f2d…e8435eb5`, the same from the Mac, CI and the Windows PC).

**Why this release.** Testers could not update to 0.5.4 from Play; the cause was not found and not looked into (the owner, 2026-12-01). A new submission is expected to clear it. **0.5.5 is the app of 0.5.4 under a new version number:** `git diff v0.5.4 -- android ios` is empty before the version change, and the change is `versionCode` and `versionName` in `android/app/build.gradle.kts`. What testers get with it is what 0.5.4 held (`2026-11-30-release-checks-0.5.4.md`): the five fixes for singers and ble-protocol v0.54 and v0.55.

| Check | How | Result |
|---|---|---|
| **G-01** Permissions | `aapt2 dump badging` of the 0.5.5 release APK; `git diff v0.5.4` on the manifests | **Pass.** No manifest changed; the APK reports 0.5.5 and 2026120101. |
| **G-02** Backup | `git diff v0.5.4 -- android` | **Pass.** Only `app/build.gradle.kts`, two lines. |
| **G-03** Network during a campfire | the same diff | **Pass by code.** No source file changed. |
| **G-04** Network during import | Packet capture | **Not run**, as for every release since 0.4.0: no capture app on the phones. |
| **G-05** Logs | the same diff | **Pass:** no source file changed. |
| **G-06** Dependencies | the same diff on `android/gradle` and the build files | **Pass.** Unchanged but for the two version lines. |
| **G-07** Reproducibility | A fresh clone of the tagged commit against CI's unsigned APK | **Pass** (2026-12-01, on the Windows PC). A fresh clone of tag `v0.5.5` (`23d1d00`, `core.autocrlf=false`) in `C:\Users\drasv\build\zangbundel-0.5.5`, `assembleRelease --no-daemon --no-build-cache --no-configuration-cache`, no `keystore.properties` (`BUILD SUCCESSFUL in 2m 15s`, 220 tasks executed), against CI's unsigned APK of the same commit (run 46718162243, push to `main`, success): both 5 908 070 bytes, SHA-256 `0f368f915562934cf4edad3bd62add8a3a06428f3a80915b9d5a562160d86f11`; `cmp` finds no difference. The same as the Mac's working-tree APK. |
| **G-08** Signature | `apksigner verify -v --print-certs` (build-tools 34.0.0) on the GitHub APK and a Play install | **GitHub APK: pass** (2026-12-01, on the Windows PC). The owner signed the build of G-07 with apksigner 34.0.0 and the app signing key, `--v1-signing-enabled false`, from Command Prompt: v2 and v3 verified, v1 not, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `57867b3f…a2c89b10`; versionCode 2026120101, versionName 0.5.5. Release https://github.com/pe1mew/Zangbundel/releases/tag/v0.5.5, published 2026-12-01 19:03 UTC (not a draft or pre-release, marked Latest), with `zangbundel-0.5.5.apk`, 5 919 114 bytes, SHA-256 `bc5fda626c3707b92fcd8bcc532c800ac01c52eb6f900e74243488eb1812165a`, the same as the file signed. The bundle, `C:\Users\drasv\build\zangbundel-0.5.5-2026120101.aab`, 7 707 689 bytes, SHA-256 `fecdca86e8b21e0347af391463fd200cac06e362757c4022671714dfb14c4246`, is signed with the upload key `C0:A3:C6:…:95:17:2A` (built in a checkout whose `android/` is the tag's). **Play install, S9: pass** (2026-12-01, on the Mac). Play offered 0.5.5 to the tester: the S9 (SM-G960F, Android 10) has versionName 0.5.5, versionCode 2026120101, installer `com.android.vending`, updated 22:00. Its installed `base.apk`, pulled over adb (8 111 551 bytes, SHA-256 `c1e79fa4976bdc1dcaf1b291bc78e4db13ba4f993ca51ab1e23401ad642ece6d`), verifies with apksigner 34.0.0: v2 and v3, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `57867b3fc14d1f35f63840a841bb05f6ddfda9c36dc058295f87f546a2c89b10`, plus Play's source stamp (`3257d599…733bbd6d`). **Play install, S23: pass** (2026-12-01, on the Mac): the S23 (SM-S911B, Android 17), versionName 0.5.5, installer `com.android.vending`, updated 22:03; its installed `base.apk` is byte for byte the S9's (`c1e79fa4…642ece6d`) and verifies the same way, the same signer and source stamp. **G-08 is complete for 0.5.5.** |
| **G-09** Fuzzing | every target whose code changed | **Pass: no code changed.** |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.45 | **Pass**, as for 0.5.4: nothing changed. |

**Build.**
- `./gradlew check assembleRelease` passes (2026-12-01, `BUILD SUCCESSFUL`, 578 tasks).
- `check-design.sh`, `check-translation.py all` and `store-metadata.sh --check` pass.
- The unsigned release APK of the working tree: 5 908 070 bytes, SHA-256 `0f368f915562934cf4edad3bd62add8a3a06428f3a80915b9d5a562160d86f11`. It differs from 0.5.4's in the version only.

**On the phones** *(written before the tag; the run with the release build is in the next paragraph)*. Not run for 0.5.5. The code is that of 0.5.4, which the S9 and the iPhone XR ran as singers against the S23 on 2026-11-30 (`2026-11-30-release-checks-0.5.4.md`). The release build of neither version has run on a phone, since Play did not offer 0.5.4; that is the first thing to do with 0.5.5.

**On the phones, with 0.5.5 from Play** (2026-12-01, 22:09 to 22:17; the first run of a release build from Play since 0.5.3, and the first of the fixes of 0.5.4 outside a debug build). The S23 led "Campfire 1 Dec" with a join code, operated by the owner; the S9 sang, operated over adb. A release build writes no log, so this rests on the text on the S9's screen; times are the S9's clock.

| Time | S9, Zangbundel 0.5.5 from Play |
|---|---|
| 22:09:48 | Wrong code entered; refused within 11 s, the code dialog is back |
| 22:11:27 | Still only the dialog |
| 22:11:35 | Right code, 96 s after the refusal; the page shows the campfire and "verbonden", and no song: none had been pushed |
| 22:13:38 | The owner pushes a song; it is on the page |
| 22:14 | Left with Back and *Verlaten*; the campfire is listed again; wrong code; refused at 22:14:32 |
| 22:15:12 | The owner pushes a second song while the S9 is refused |
| 22:16:22 | Still only the dialog: nothing of that song shown |
| 22:16:29 | Right code, 117 s after the refusal |
| 22:16:39 | The page shows "verbonden" and the second song as the current one |

That is the fault 0.5.4 was made for (a singer accepted more than half a minute after a wrong code saw an empty page), seen fixed in the release build: a song that arrived during the refusal was hidden while refused and shown within ten seconds of the right code. **A second singer, and a leave** (the same campfire, a few minutes later). The owner's Huawei joined the campfire; the owner pushed a third song and reports that it was received, and that when the Huawei left, the S23's singer count went down by one. At 22:21:38 the S9's page showed "verbonden" and that third song as the current one, so the release build served two singers at once. The Huawei was not connected to the Mac: its app version, how it joined and what its screen showed are the owner's report, not read. The leave is the one that was lost in 3 of 15 rounds on this phone with 0.5.2; one leave that arrived shows nothing about that rate.

**Not done:** Bluetooth switched off and on with the release build; the iPhone in this campfire; more than these runs; the leader's side, where 0.5.5 changed nothing.

**Known and not fixed:** as listed for 0.5.4.

**For the Windows PC, after the owner's commit and tag `v0.5.5`:** the bundle with the upload key and the Play upload with the release notes of `docs/store-listing/`, G-07 on a fresh clone of the tag against CI, the APK signed with the app signing key for the GitHub release (G-08), the F-Droid entry and its container test.

**After the tag (2026-12-01, the Windows PC).** All of the above done: tag `v0.5.5` on `23d1d00`, G-07 passes, the GitHub release carries the APK signed with the app signing key (G-08 above), and F-Droid's build container builds the tag identically and accepts that APK's signature (`2026-12-01-fdroid-0.5.5.md`). The owner uploaded the bundle to Play's internal and closed-testing tracks on 2026-12-01. G-08 on a Play install: done on the S9 and the S23 the same evening (the G-08 row), and a campfire on the release build was run (*On the phones*).
