# Release checks 0.5.8 – 2026-12-05

Test plan section 6 for version 0.5.8 (versionCode 2026120501), on the Mac, on the working tree of `main` at `1ba9a93` with the version change, before that change is committed. Compared with 0.5.7 (tag `v0.5.7`, `bc98fad`; its unsigned release APK `b023d948…ce03c932f`).

**What changed in the app since 0.5.7** (`git diff v0.5.7 -- android`, outside tests: 2 files, one of them not in the Android app; plus the two version lines in `app/build.gradle.kts`, G-06):

| Change | Where |
|---|---|
| The singer's header strip is centred (guiDesign v0.81 D-20): a `Layout` that measures the words and the state first, gives the name what is left, and places both in the middle | `SingerScreen.kt` |
| The iOS singer's session (the setlist page, reception, the end kept readable): `appleMain`, compiled into the iOS framework only, not into the Android app | `core/framework/src/appleMain/…/SingerSession.kt` |

| Check | How | Result |
|---|---|---|
| **G-01** Permissions | `aapt2 dump badging` of the 0.5.8 release APK; `git diff v0.5.7` on the manifests | **Pass.** No manifest changed; the APK reports 0.5.8 and 2026120501, with 14 permission lines, as 0.5.7. |
| **G-02** Backup | `git diff v0.5.7` on the manifests and `res/xml` | **Pass.** Nothing changed; nothing new is stored by the Android app. |
| **G-03** Network during a campfire | `git diff v0.5.7 -- android/app/src/main/kotlin` searched for network calls and URLs | **Pass by code.** None added (0 lines). |
| **G-04** Network during import | Packet capture | **Not run**, as for every release since 0.4.0: no capture app on the phones. |
| **G-05** Logs | every added `Log` call in the diff | **Pass.** None added. |
| **G-06** Dependencies | `git diff v0.5.7` on `android/gradle` and the build files | **Pass.** Unchanged but for the two version lines in `app/build.gradle.kts`. |
| **G-07** Reproducibility | A fresh clone of the tagged commit against CI's unsigned APK | **Pass** (2026-12-05, on the Windows PC). A fresh clone of tag `v0.5.8` (`f721db1`, annotated, tag object `e08c603`, `core.autocrlf=false`) in `C:\Users\drasv\build\zangbundel-0.5.8`, `assembleRelease --no-daemon --no-build-cache --no-configuration-cache`, no `keystore.properties` (`BUILD SUCCESSFUL in 2m 31s`, 220 tasks executed), against CI's unsigned APK of the same commit (run 47508750539, push to `main`, success): both 5 909 346 bytes, SHA-256 `6df00d8bb0ee6a7c8e04328479f061f922998a68f7f773b89beb021a94ca0e26`; `cmp` finds no difference. The same as the Mac's working-tree APK. |
| **G-08** Signature | `apksigner verify -v --print-certs` (build-tools 34.0.0) on the GitHub APK and a Play install | **GitHub APK: pass** (2026-12-05, on the Windows PC). The owner signed the build of G-07 with apksigner 34.0.0 and the app signing key, `--v1-signing-enabled false`, from Command Prompt: v2 and v3 verified, v1 not, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `57867b3f…a2c89b10`; versionCode 2026120501, versionName 0.5.8. Release https://github.com/pe1mew/Zangbundel/releases/tag/v0.5.8, published 2026-12-05 11:26 UTC (not a draft or pre-release, marked Latest), with `zangbundel-0.5.8.apk`, 5 919 114 bytes, SHA-256 `15f54c32d143d2b11f2da8aea223febe2251ae91550dd7512b9390ec7a43dd99`, the same as the file signed. The bundle, `C:\Users\drasv\build\zangbundel-0.5.8-2026120501.aab`, 7 720 326 bytes, SHA-256 `0b44e09e5316a968f0bb879ef9dbf569530c08a276f184feb3e8851b0c661964`, is signed with the upload key `C0:A3:C6:…:95:17:2A` (built in a checkout whose `android/` is the tag's). **Play install: pass** (2026-12-05, on the Mac, after the owner reported 0.5.8 on the phones). Installed by Play (installer `com.android.vending`, versionCode 2026120501, versionName 0.5.8) on the S9 and the Huawei; `base.apk` pulled from each, the two byte-identical (8 127 935 bytes, SHA-256 `7a08c99b5d91a046…`). `apksigner verify -v --print-certs` (build-tools 36.0.0): v2 and v3 verified, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, certificate SHA-256 `57867b3f…a2c89b10`, the same as the GitHub APK; plus Google's source stamp `3257d599…733bbd6d`, as on every Play install. The S23, which the owner reported updated too, was not checked (not on USB). |
| **G-09** Fuzzing | every target whose code changed | **Pass: no target is due.** The fuzz targets are in `core/songformat` and `core/protocol`; neither changed, and none reaches `SingerScreen.kt` (`grep -rl SingerScreen` in both `src/fuzz` folders finds nothing). |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.51 | **Pass.** Since 0.5.7 the assessment gained SP-52 (the iPhone's lyric settings) and the amended FR-DATA-01 (FRD v0.30); for the Android app neither changes what is sent, kept or asked for. The privacy policy now says the lyrics go when the singer leaves, which the Android app already did. |

**Build.**
- `./gradlew check assembleRelease :core:protocol:macosArm64Test :core:protocol:iosSimulatorArm64Test` passes (2026-12-05, `BUILD SUCCESSFUL`, 578 tasks).
- `check-design.sh`, `check-translation.py all`, `ios-strings.py --check` and `store-metadata.sh --check` pass.
- The unsigned release APK of the working tree: 5 909 346 bytes, SHA-256 `6df00d8bb0ee6a7c8e04328479f061f922998a68f7f773b89beb021a94ca0e26`.

**On a phone.** The centred strip was seen on the S9 with the debug build of the same code on 2026-12-04 (the name 94 pixels from the left edge, the state ending 95 from the right). The release build itself was not run on a phone.

**For the Windows PC, after the owner's commit and tag `v0.5.8`:** the bundle with the upload key and the Play upload with the release notes of `docs/store-listing/`, G-07 on a fresh clone of the tag against CI, the APK signed with the app signing key for the GitHub release (G-08), the F-Droid entry and its container test; then `README.md`, which still names 0.5.7.

**After the tag (2026-12-05, the Windows PC).** All of the above done: tag `v0.5.8` on `f721db1` (annotated, tag object `e08c603`), G-07 passes, the GitHub release carries the APK signed with the app signing key (G-08 above), and F-Droid's build container builds the tag identically and accepts that APK's signature (`2026-12-05-fdroid-0.5.8.md`). The owner uploaded the bundle to Play for the testers on 2026-12-05. `README.md` names 0.5.8. G-08 on a Play install passed on the Mac the same day (the row above).
