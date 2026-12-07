# Release checks 0.6.0 – 2026-12-07

Test plan section 6.1 for Android version 0.6.0 (versionCode 2026120701), on the Mac, on the working tree of `main` at `344bdc0` with this release's changes, before they are committed. Compared with 0.5.9 (tag `v0.5.9`, `16a8dd0`). The iPhone's version follows Android's (`docs/IOS-RUNBOOK.md` Decisions); its checks G-11 to G-20 are below.

**What changed in the Android app since 0.5.9:** the lock beside a campfire that asks for a code is the drawable `ic_lock.xml` in the app's orange-yellow instead of the 🔒 emoji (`HomeScreen.kt`, guiDesign D-94), and the two version lines in `app/build.gradle.kts` (`git diff v0.5.9 -- android`: three files). Nothing in `core/` or `platform/`.

| Check | How | Result |
|---|---|---|
| **G-01** Permissions | `git diff v0.5.9` on the manifests; `aapt2 dump badging` of the release APK | **Pass.** No manifest changed; the APK reports 0.6.0 and 2026120701, with 14 permission lines, as 0.5.9. |
| **G-02** Backup | `git diff v0.5.9` on the manifests and `res/xml` | **Pass.** Nothing changed. |
| **G-03** Network during a campfire | `git diff v0.5.9 -- android/app/src` | **Pass by code.** The one source change draws an icon; it opens no connection. |
| **G-04** Network during import | Packet capture | **Not run**, as for every release since 0.4.0: no capture app on the phones. |
| **G-05** Logs | The diff | **Pass.** No log call added. |
| **G-06** Dependencies | `git diff v0.5.9` on `android/gradle` and the build files | **Pass.** Unchanged but for the two version lines. |
| **G-07** Reproducibility | A fresh clone of the tag against CI's unsigned APK | **Pass** (2026-12-07, on the Windows PC). A fresh clone of tag `v0.6.0` (`c4b8ab6`, annotated, tag object `e29711a`, `core.autocrlf=false`) in `C:\Users\drasv\build\zangbundel-0.6.0`, `assembleRelease --no-daemon --no-build-cache --no-configuration-cache`, no `keystore.properties` (`BUILD SUCCESSFUL in 2m 29s`, 220 tasks executed), against CI's unsigned APK of the same commit (run 47891274432, push to `main`, success): both 5 909 990 bytes, SHA-256 `7dc58c559451cc46a4751b755444b68806a37015ef8e6a68884d1a127bceff8f`; `cmp` finds no difference. The same as the Mac's working-tree APK. |
| **G-08** Signature | `apksigner verify -v --print-certs` (build-tools 34.0.0) on the GitHub APK and a Play install | **GitHub APK: pass** (2026-12-07, on the Windows PC). The owner signed the build of G-07 with apksigner 34.0.0 and the app signing key, `--v1-signing-enabled false`: v2 and v3 verified, v1 not, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `57867b3f…a2c89b10`; versionCode 2026120701, versionName 0.6.0 (`aapt2 dump badging`, build-tools 36.0.0). Release https://github.com/pe1mew/Zangbundel/releases/tag/v0.6.0, published 2026-12-07 18:43 UTC (not a draft or pre-release, marked Latest), with `zangbundel-0.6.0.apk`, 5 919 170 bytes, SHA-256 `58405e0d06f231450a0a81f7aedd7ac80cc9d4479836afd50e9f655a092b095e`, the same as the file signed. The bundle, `C:\Users\drasv\build\zangbundel-0.6.0-2026120701.aab`, 7 721 055 bytes, SHA-256 `1eda0946a6509c08c36c45c79e88f1905f3be1f8d8451d4cb0a0417e4d0c5fb0`, is signed with the upload key `C0:A3:C6:…:95:17:2A` (built in a checkout whose `android/` is the tag's). **Play install: pass** (2026-12-07, on the Mac). Installed by Play on the S9 and the Huawei (installer `com.android.vending`, versionCode 2026120701, versionName 0.6.0); each `base.apk` pulled, 8 128 005 bytes, SHA-256 `0d6958c99359aec0249489b4d03b0310eb5317adca2af9d40e7216121c8fb355`, the two byte-identical (`cmp`). `apksigner verify -v --print-certs` (build-tools 36.0.0): v2 and v3 verified, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, certificate SHA-256 `57867b3f…a2c89b10`, the same as the GitHub APK; plus Google's source stamp `3257d599…733bbd6d`, verified. |
| **G-09** Fuzzing | Every target whose code changed | **Pass: no target is due.** No parser changed. |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.59 | **Pass.** Since 0.5.9 the assessment gained SP-54, about the iPhone's update check; nothing changes what the Android app sends, keeps or asks for. |

**Build.**
- `./gradlew check assembleRelease assembleDebug`, with the Apple tests of `core:protocol` and `platform:apple` on macOS and in the iOS simulator, passes (2026-12-07, exit 0).
- The unsigned release APK of the working tree: 5 909 990 bytes, SHA-256 `7dc58c559451cc46a4751b755444b68806a37015ef8e6a68884d1a127bceff8f`.
- `check-design.sh` (FRD v0.32), `check-translation.py all`, `test-check-translation.py`, `ios-strings.py --check`, `ios-assets.py --check` and `store-metadata.sh --check` pass (2026-12-07).

**For the Windows PC, after the owner's commit and tag `v0.6.0`:**
- the bundle with the upload key, and the Play upload with the release notes of `docs/store-listing/`;
- G-07 on a fresh clone of the tag against CI;
- the APK signed with the app signing key for the GitHub release (G-08);
- the F-Droid entry;
- `README.md`, which still names 0.5.9 and says the iPhone app keeps nothing but the name and the look and never goes online.

**For the Mac, after the tag:**
- the iPhone archive from a clean checkout of `v0.6.0`, the binary checks below on it, and the export (G-11);
- the upload, by the owner from Xcode's Organizer, and a new version 0.6.0 on App Store Connect with the *What's New* text of `docs/store-listing/app-store.md`;
- G-19 (export compliance) once the build is processed; G-13's App Privacy Report on a phone with the TestFlight build.

**After the tag (2026-12-07, the Windows PC).** The Android steps are all done: tag `v0.6.0` on `c4b8ab6` (annotated, tag object `e29711a`), G-07 passes, the GitHub release carries the APK signed with the app signing key (G-08 above), and F-Droid's build container builds the tag identically and accepts that APK's signature (`2026-12-07-fdroid-0.6.0.md`). The owner uploaded the bundle to Play on 2026-12-07. `README.md` names 0.6.0. G-08 on a Play install passed the same evening, on the Mac (row above).

## The iPhone build

**A trial archive of the working tree (2026-12-07), before the commit.** `xcodebuild archive`, Release, generic iOS: *ARCHIVE SUCCEEDED*. Not for upload: the archive that is uploaded is made from a clean checkout of the tag, as for 0.5.9, and these checks are repeated on it.

| Check | Result on the trial archive |
|---|---|
| **G-13** (binary) | **Pass, as the rule stands from 0.6.0** (architecture A-38). `nm -u` shows `NSURLSession`, `NSURLSessionConfiguration` and the async-bytes API, and no socket, Network framework (`nw_`), `CFSocket`/`CFStream` or name-lookup symbol. A search of `ios/Zangbundel` for `URLSession`, `Data(contentsOf`, `NWConnection`, `import Network`, `WKWebView` and `AsyncImage` finds network code only in `UpdateCheck.swift`. Its request was measured on the Mac against a local server with the same session configuration: the headers are `User-Agent: Zangbundel/0.6.0`, `Accept: application/vnd.github+json`, `Accept-Language: en`, `Accept-Encoding: gzip, deflate` (iOS's) and `Connection`, and a 302 is returned as is, its target never requested. The App Privacy Report on a phone is still to do. |
| **G-14** (binary) | **Pass.** No `RadioProbe` or `ConformanceView` symbol; no `singer:`, `Testvuur`, *Conformance corpus*, *Radio probe* or `storeshots` string; no corpus or song file in the bundle. |
| **G-16** | **Pass.** `nl.pe1mew.zangbundel.app`, 0.6.0, 2026120701; one usage description (Bluetooth). |
| **G-18** | **Pass.** The privacy manifest is byte-identical to the repository's. The bundle carries `Roboto.ttf` and `Roboto-Italic.ttf` with `OFL.txt`, their SHA-256 those of architecture section 8 (`d7598e12…`, `9725a847…`). |

**Archived and uploaded 2026-12-07, from a clean checkout of `c4b8ab6`** (the commit the tag `v0.6.0` is on, tag object `e29711a`). A detached worktree of that commit with no change (`git status --porcelain` empty), with only the git-ignored `ios/Local.xcconfig` and `android/local.properties` copied in. `xcodebuild archive`, Release, generic iOS: *ARCHIVE SUCCEEDED*. On that archive G-13 (binary), G-14, G-16 and G-18 give the same results as on the trial archive above (the URL session's symbols and no socket, Network-framework or name-lookup symbol; no test symbol or string; 0.6.0, 2026120701; the privacy manifest identical). Uploaded at the owner's word ("upload from mac") with `xcodebuild -exportArchive`, method `app-store-connect`, destination `upload`, automatic signing, `manageAppVersionAndBuildNumber` false so the build number stays 2026120701: *Upload succeeded*, the package processing. G-11's entitlements check is not done for this build (the export uploaded directly and left no `.ipa` to read).

**App Store Connect (2026-12-07, at the owner's word "do it"):** version 0.6.0 created; *What's New* in Dutch and English from `docs/store-listing/app-store.md`; the description's privacy sentence in both languages and the review notes updated to the update check, as in that file; build 2026120701 attached. **G-19: pass.** The build showed *Missing Compliance*; answered as for 0.5.9: standard encryption algorithms, not distributed in France; *Missing Compliance* gone after a reload, the texts kept. Automatic release, all users at once, the rating kept, as for 0.5.9. Submitted for review 19:59 local: *1 Item Submitted*. **TestFlight (same evening, the owner: "submit to external group too"):** build 2026120701 added to the external group *Scouting* with a Dutch *What to Test* (new in 0.6.0, the language and the update check, join a campfire an Android phone leads, report via the wiki's *Testen*), testers notified automatically; status *Waiting for Review* (Beta App Review) after a reload. G-13's App Privacy Report on a phone is still to do.

The update check's parsing and comparison pass the unit harness on the Mac, which also fails as it should on a seeded wrong expectation. On the XR, before this round's review fixes, the check answered *You have the latest version, 0.5.9* and the language choice redrew every screen at once; the debug build with the fixes (headers fixed, no redirect, cancel on leaving), still numbered 0.5.9, was tried on the XR after the release the same evening: a tap on *Check for a new version* answered *Version 0.6.0 has been released. You have 0.5.9.* with *Open in the App Store* under it, against GitHub's real v0.6.0 release, so the newer-version path now holds on a phone as well.
