# Release checks 0.5.9 – 2026-12-05

Test plan section 6.1 for Android version 0.5.9 (versionCode 2026120502), on the Mac, on the working tree of `main` at `82ae6df` with the version change, before that change is committed. Compared with 0.5.8 (tag `v0.5.8`, `f721db1`). 0.5.9 is made so that the iPhone's next build can carry a new build number, its version following Android's (`docs/IOS-RUNBOOK.md` Decisions); the iPhone's checks are G-11 to G-20, run separately.

**What changed in the Android app since 0.5.8:** nothing but the two version lines in `app/build.gradle.kts` (`git diff v0.5.8 -- android`, outside `platform/apple` and the framework's `appleMain`, which are compiled into the iOS app only).

| Check | How | Result |
|---|---|---|
| **G-01** Permissions | `aapt2 dump badging` of the 0.5.9 release APK; `git diff v0.5.8` on the manifests | **Pass.** No manifest changed; the APK reports 0.5.9 and 2026120502, with 14 permission lines, as 0.5.8. |
| **G-02** Backup | `git diff v0.5.8` on the manifests and `res/xml` | **Pass.** Nothing changed. |
| **G-03** Network during a campfire | `git diff v0.5.8 -- android/app/src` | **Pass by code.** No source changed. |
| **G-04** Network during import | Packet capture | **Not run**, as for every release since 0.4.0: no capture app on the phones. |
| **G-05** Logs | The diff | **Pass.** No source changed. |
| **G-06** Dependencies | `git diff v0.5.8` on `android/gradle` and the build files | **Pass.** Unchanged but for the two version lines. |
| **G-07** Reproducibility | A fresh clone of the tag against CI's unsigned APK | **Pass** (2026-12-05, on the Windows PC). A fresh clone of tag `v0.5.9` (`16a8dd0`, annotated, tag object `d85bead`, `core.autocrlf=false`) in `C:\Users\drasv\build\zangbundel-0.5.9`, `assembleRelease --no-daemon --no-build-cache --no-configuration-cache`, no `keystore.properties` (`BUILD SUCCESSFUL in 2m 22s`, 220 tasks executed), against CI's unsigned APK of the same commit (run 47545290874, push to `main`, success): both 5 909 346 bytes, SHA-256 `a27bd947cc47b5343f78f22b77799a9d72913c6909a53f327d1fe4e4ea536887`; `cmp` finds no difference. The same as the Mac's working-tree APK. |
| **G-08** Signature | `apksigner verify -v --print-certs` (build-tools 34.0.0) on the GitHub APK and a Play install | **GitHub APK: pass** (2026-12-05, on the Windows PC). The owner signed the build of G-07 with apksigner 34.0.0 and the app signing key, `--v1-signing-enabled false`, from Command Prompt: v2 and v3 verified, v1 not, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `57867b3f…a2c89b10`; versionCode 2026120502, versionName 0.5.9 (`aapt2 dump badging`, build-tools 36.0.0). Release https://github.com/pe1mew/Zangbundel/releases/tag/v0.5.9, published 2026-12-05 17:48 UTC (not a draft or pre-release, marked Latest), with `zangbundel-0.5.9.apk`, 5 919 114 bytes, SHA-256 `14a5376bd290a654bfd77f81b46b04a34403709c8c277236536653cad5254b88`, the same as the file signed. The bundle, `C:\Users\drasv\build\zangbundel-0.5.9-2026120502.aab`, 7 720 332 bytes, SHA-256 `758cbc7f5d4feef58387304da72ccf36622add871fa2ae56495a13f2584cd4a4`, is signed with the upload key `C0:A3:C6:…:95:17:2A` (built in a checkout whose `android/` is the tag's). **Play install: pass** (2026-12-06, on the Mac). Installed by Play on the S9 (installer `com.android.vending`, versionCode 2026120502, versionName 0.5.9); `base.apk` pulled, 8 127 935 bytes, SHA-256 `c9c4339aa65218ff…`. `apksigner verify -v --print-certs` (build-tools 36.0.0): v2 and v3 verified, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, certificate SHA-256 `57867b3f…a2c89b10`, the same as the GitHub APK; plus Google's source stamp `3257d599…733bbd6d`, as on every Play install. The Huawei, checked the same day once it was back on USB: installed by Play, 0.5.9 and 2026120502, its `base.apk` byte-identical to the S9's (`cmp`), the same signer and certificate. |
| **G-09** Fuzzing | Every target whose code changed | **Pass: no target is due.** No parser changed; the only code under `android/` changed since 0.5.8, `AppleTransport.kt` in `platform/apple`, is not in the Android app and no fuzz target reaches it. |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.55 | **Pass.** Since 0.5.8 the assessment gained the iPhone's re-run and SP-53, both about the iPhone app; nothing changes what the Android app sends, keeps or asks for. |

**Build.**
- `./gradlew check assembleRelease`, with the Apple tests of `core:protocol` and `platform:apple` on macOS and in the iOS simulator, passes (2026-12-05, exit 0).
- `check-design.sh`, `check-translation.py all`, `ios-strings.py --check`, `ios-assets.py --check` and `store-metadata.sh --check` pass.
- The unsigned release APK of the working tree: 5 909 346 bytes, SHA-256 `a27bd947cc47b5343f78f22b77799a9d72913c6909a53f327d1fe4e4ea536887`.

**For the Windows PC, after the owner's commit and tag `v0.5.9`:**
- the bundle with the upload key, and the Play upload with the release notes of `docs/store-listing/`;
- G-07 on a fresh clone of the tag against CI;
- the APK signed with the app signing key for the GitHub release (G-08);
- the F-Droid entry;
- `README.md`, which still names 0.5.8.

**For the Mac, after the tag:**
- the iPhone archive from a clean checkout of `v0.5.9`;
- the upload;
- the version on App Store Connect's version page changed from 0.5.8 to 0.5.9.

**After the tag (2026-12-05, the Windows PC).** The Android steps are all done: tag `v0.5.9` on `16a8dd0` (annotated, tag object `d85bead`), G-07 passes, the GitHub release carries the APK signed with the app signing key (G-08 above), and F-Droid's build container builds the tag identically and accepts that APK's signature (`2026-12-05-fdroid-0.5.9.md`). The owner uploaded the bundle to Play on 2026-12-05. `README.md` names 0.5.9. G-08 on a Play install is still to do, on the Mac, once Play offers 0.5.9.

## The iPhone build

**Archived 2026-12-05, from a clean checkout of tag `v0.5.9`.** A detached worktree of the tag at `16a8dd0`, with no change (`git status --porcelain` empty), with only the git-ignored `ios/Local.xcconfig` and `android/local.properties` copied in. `xcodebuild archive`, Release, generic iOS: *ARCHIVE SUCCEEDED*. The owner uploaded it from Xcode's Organizer. App Store Connect showed 0.5.9 (2026120502) as *Processing*, and the version page was set to 0.5.9 and checked after a reload.

The iPhone checks of test plan 6.2 that need only the archive, on that archive:

| Check | Result |
|---|---|
| **G-13** (binary) | **Pass.** No networking symbol imported. |
| **G-14** (binary) | **Pass.** No `RadioProbe` or `ConformanceView` symbol; no `singer:`, `Testvuur`, *Conformance corpus*, *Radio probe* or `storeshots` string; no corpus or song file in the bundle. `PrivacyCover.swift` (SP-53) is in the tag's tree and in the build log. |
| **G-16** | **Pass.** `nl.pe1mew.zangbundel.app`, 0.5.9, 2026120502; one usage description. |
| **G-17** | **Pass.** Clean checkout of the tag; App Store Connect shows build 2026120502. |
| **G-18** | **Pass.** The privacy manifest is byte-identical to the repository's. `fstat` is still the only required-reason C function. |

**G-19 (2026-12-05): pass.** Once processed, the build showed *Missing Compliance*. It was answered as for 0.5.8: *standard encryption algorithms*, not distributed in France. It then showed *Ready to Submit*, checked after a reload.

**G-11 (2026-12-06): pass.** The archive exported for the App Store with `xcodebuild -exportArchive` (method `app-store-connect`, automatic signing, the team of `ios/Local.xcconfig`); the app inside the `.ipa` carries the application and team identifiers, `beta-reports-active` = true and `get-task-allow` = false, nothing else (`codesign -d --entitlements -`). The export raised the build number to 2026120503 by itself (Xcode's default for this method); that copy was only read, not uploaded, and the build in App Store Connect stays 2026120502.

**G-13 (2026-12-06): pass.** App Privacy Report on the XR, read by the owner after the TestFlight runs: no network activity for Zangbundel. All of G-11 to G-20 pass for 0.5.9. D-11, G-12 and G-14 passed on the phone (`2026-12-05-ios-d11-testflight-0.5.9.md`).

