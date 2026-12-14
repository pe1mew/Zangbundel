# Release checks 0.7.0 – 2026-12-11

Test plan section 6.1 for Android version 0.7.0 (versionCode 2026121101), on the Mac, on the working tree of `main` at `b227ed4` with this release's changes, before they are committed. Compared with 0.6.0 (tag `v0.6.0`, `c4b8ab6`). The iPhone's version follows Android's (`docs/IOS-RUNBOOK.md` Decisions); its checks G-11 to G-20 are below.

**What changed in the Android app since 0.6.0:** issue pe1mew/Zangbundel#18 (guiDesign v0.95): the campfire name limited to the 15 bytes of the beacon (`CampfireName.kt`), bold names in explanatory texts (`BoldText.kt`, `<b>` in the string files), a ‹ back button (`BackButton.kt`, `ZangbundelApp.kt`, `ConfigurationScreen.kt`, `SongScreen.kt`), the reason under a greyed start, the start screen scrolling above *Starten*, the notification after the end (`GatheringService.kt`, `Gathering.kt`); the warranty line and licence link on *Over* (D-96); the version lines. In the shared core only `core/framework`'s `SingerSession.kt` (Apple source set), the iPhone's join-link entry point (`git diff --stat v0.6.0 -- android/core android/platform`: that one file).

| Check | How | Result |
|---|---|---|
| **G-01** Permissions | `git diff v0.6.0` on the manifests; `aapt2 dump badging` of the release APK | **Pass.** No manifest changed; the APK reports 0.7.0 and 2026121101, with 14 permission lines, as 0.6.0. |
| **G-02** Backup | `git diff v0.6.0` on the manifests and `res/xml` | **Pass.** Nothing changed. |
| **G-03** Network during a campfire | `git diff v0.6.0 -- android/app/src`, searched for `HttpsFetcher`, `URL(`, `openConnection` and `Socket` on added lines | **Pass by code.** Nothing found; the changes are screens, texts and the service's notification. |
| **G-04** Network during import | Packet capture | **Not run**, as for every release since 0.4.0: no capture app on the phones. |
| **G-05** Logs | The diff, searched for `Log.`, `println` | **Pass.** No log call added. |
| **G-06** Dependencies | `git diff v0.6.0` on `android/gradle` and the build files | **Pass.** Unchanged but for the two version lines. |
| **G-07** Reproducibility | A fresh clone of the tag against CI's unsigned APK | **Pass** (2026-12-11, on the Windows PC). A fresh clone of tag `v0.7.0` (`8fba9de`, annotated, tag object `8b1ea0f`, `core.autocrlf=false`) in `C:\Users\drasv\build\zangbundel-0.7.0`, `assembleRelease --no-daemon --no-build-cache --no-configuration-cache`, no `keystore.properties` (`BUILD SUCCESSFUL in 2m 28s`, 220 tasks executed), against CI's unsigned APK of the same commit (run 48823431514, push to `main`, success): both 5 916 898 bytes, SHA-256 `1a7da8ea7aa193f726e66beedafecee695296d55aa3b99fb501514e63534a332`; `cmp` finds no difference. The same as the Mac's working-tree APK. |
| **G-08** Signature | `apksigner verify -v --print-certs` (build-tools 34.0.0) on the GitHub APK and a Play install | **Pass.** *GitHub APK* (2026-12-11, on the Windows PC): the owner signed the build of G-07 with apksigner 34.0.0 and the app signing key, `--v1-signing-enabled false`: v2 and v3 verified, v1 not, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `57867b3f…a2c89b10`; versionCode 2026121101, versionName 0.7.0 (`aapt2 dump badging`, build-tools 36.0.0). Release https://github.com/pe1mew/Zangbundel/releases/tag/v0.7.0, published 2026-12-11 16:40 UTC (not a draft or pre-release, marked Latest), with `zangbundel-0.7.0.apk`, 5 927 362 bytes, SHA-256 `c93f3910fd1bf15b509637724007f279637ff281f3b653040f38d6425e7fb0b3`, the same as the file signed. The bundle, `C:\Users\drasv\build\zangbundel-0.7.0-2026121101.aab`, 7 727 851 bytes, SHA-256 `bbfbaae09d8dfbbbf9badf6f7a1aba53f69b26657f567fae582899bb39378253`, is signed with the upload key `C0:A3:C6:…:95:17:2A` (built in a checkout whose `android/` is the tag's). *Play install* (2026-12-11, on the Mac, reported to the Windows session): installed by Play on the S9 and the Huawei (installer `com.android.vending`, versionCode 2026121101, versionName 0.7.0); `base.apk` pulled from each, 8 136 197 bytes, byte-identical across the two phones (SHA-256 `7e47717223108596…`). `apksigner verify -v --print-certs` (34.0.0): v2 and v3 verified, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, certificate SHA-256 `57867b3f…a2c89b10`, the same as the GitHub APK; plus Google's source stamp `3257d599…7b733bbd6d`. |
| **G-09** Fuzzing | Every target whose code changed | **Pass: no target is due.** No parser changed: `core/protocol` is unchanged, and the iPhone's join-link entry calls the existing `JoinLink.parse`. |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.62 | **Pass.** Since 0.6.0: SP-55 (the iPhone's join link), SP-32 (the licence link), SP-17 (the second notification text, neutral). Nothing changes what the Android app sends, keeps or asks for. |

**Build.**
- `./gradlew check assembleRelease assembleDebug`, with the Apple tests of `core:protocol` and `platform:apple` on macOS and in the iOS simulator, passes (2026-12-11, exit 0).
- The unsigned release APK of the working tree: 5 916 898 bytes, SHA-256 `1a7da8ea7aa193f726e66beedafecee695296d55aa3b99fb501514e63534a332`.
- `check-design.sh` (FRD v0.32), `check-translation.py all`, `test-check-translation.py`, `ios-strings.py --check`, `ios-assets.py --check` and `store-metadata.sh --check` pass (2026-12-11).

**For the Windows PC, after the owner's commit and tag `v0.7.0`:**
- the bundle with the upload key, and the Play upload with the release notes of `docs/store-listing/` (Dutch, English, German);
- G-07 on a fresh clone of the tag against CI;
- the APK signed with the app signing key for the GitHub release (G-08);
- the F-Droid entry;
- `README.md`, which names 0.6.0.

**For the Mac, after the tag:**
- the iPhone archive from a clean checkout of `v0.7.0`, the binary checks below on it, and the App Store export (G-11, `get-task-allow` false there);
- the upload, by the owner from Xcode's Organizer, and a new version 0.7.0 on App Store Connect with the *What's New* text and the description's new bullet of `docs/store-listing/app-store.md`;
- G-19 (export compliance) once the build is processed;
- the wiki's *Manual* and *Handleiding* published, which now say the iPhone joins by the QR code from 0.7.0.

**After the tag (2026-12-11, the Windows PC).** The Android steps are all done: tag `v0.7.0` on `8fba9de` (annotated, tag object `8b1ea0f`), G-07 passes, the GitHub release carries the APK signed with the app signing key, and F-Droid's build container builds the tag identically and accepts that APK's signature (`2026-12-11-fdroid-0.7.0.md`). The owner uploaded the bundle to Play on 2026-12-11, and Play offers 0.7.0; G-08 passes on the GitHub APK and on the Mac's Play installs (above). `README.md` names 0.7.0 for Android.

## The iPhone build

**A trial archive of the working tree (2026-12-11), before the commit.** `xcodebuild archive`, Release, generic iOS. The first attempt failed: the release App ID's profile lacked the Associated Domains capability, which the join link of D-35 needs (SP-55). With `-allowProvisioningUpdates` Xcode added it, as it had for the debug App ID on 2026-12-10: *ARCHIVE SUCCEEDED*. Not for upload: the archive that is uploaded is made from a clean checkout of the tag, and these checks are repeated on it.

| Check | Result on the trial archive |
|---|---|
| **G-11** (archive) | **Pass so far.** One usage description, `NSBluetoothAlwaysUsageDescription`; no `UIBackgroundModes` or queried schemes; one URL type, `zangbundel`. The archive's signature carries the application and team identifiers and `com.apple.developer.associated-domains` with `applinks:pe1mew.github.io` only; `get-task-allow` is true in the archive's development signature, and is checked on the App Store export after the tag. |
| **G-13** (binary) | **Pass** (architecture A-38). `nm -u` shows the URL session's symbols (`NSURLSession`, `NSURLSessionConfiguration`, the async-bytes API) and no socket, Network framework (`nw_`), `CFSocket`/`CFStream` or name-lookup symbol. The source search finds network code only in `UpdateCheck.swift`; `SingerSettings.swift` matches only for `Data(contentsOf:)` on its own small files in Application Support, as in 0.6.0. A universal link is resolved by iOS, not by the app. |
| **G-14** (binary) | **Pass.** No `RadioProbe` or `ConformanceView` symbol; no `singer:`, `Testvuur`, *Conformance corpus*, *Radio probe* or `storeshots` string; no corpus or song file in the bundle. |
| **G-16** | **Pass.** `nl.pe1mew.zangbundel.app`, 0.7.0, 2026121101. |
| **G-18** | **Pass.** The privacy manifest is byte-identical to the repository's. The bundle carries `Roboto.ttf` and `Roboto-Italic.ttf` with `OFL.txt`, their SHA-256 those of architecture section 8 (`d7598e12…`, `9725a847…`). |

G-12, G-15, G-17, G-19 and G-20 are run on the archive of the tag and the build in App Store Connect.

**Archived and exported 2026-12-11, from a clean checkout of `8fba9de`** (the commit the tag `v0.7.0` is on, tag object `8b1ea0f`). A detached worktree of the tag with no change (`git status --porcelain` empty, `git describe --tags` gives `v0.7.0`), with only the git-ignored `ios/Local.xcconfig` and `android/local.properties` copied in. `xcodebuild archive -allowProvisioningUpdates`, Release, generic iOS: *ARCHIVE SUCCEEDED*.

| Check | Result on the archive of the tag |
|---|---|
| **G-11** | **Pass.** One usage description (Bluetooth); no `UIBackgroundModes` or queried schemes; one URL type, `zangbundel`. The App Store export (`xcodebuild -exportArchive`, method `app-store-connect`, destination `export`: *EXPORT SUCCEEDED*) signs the app with the application and team identifiers, `com.apple.developer.associated-domains` with `applinks:pe1mew.github.io` only, `beta-reports-active` true and `get-task-allow` false. |
| **G-13** (binary) | **Pass.** As on the trial archive: the URL session's symbols and no socket, Network-framework or name-lookup symbol; network code only in `UpdateCheck.swift`. |
| **G-14** | **Pass.** No test symbol or string. |
| **G-16** | **Pass.** `nl.pe1mew.zangbundel.app`, 0.7.0, 2026121101. |
| **G-17** | **Pass so far.** Clean checkout of the tag; App Store Connect's build number to be read after the upload. |
| **G-18** | **Pass.** Privacy manifest byte-identical to the repository's; the Roboto files' SHA-256 those of architecture section 8. |

**Uploaded 2026-12-11 17:23** (the owner: "Upload it"), with `xcodebuild -exportArchive`, destination `upload`, of the same archive: *Upload succeeded*, the package processing at Apple. G-19 and the second half of G-17 follow once the build is processed. G-12, G-15 and G-20 are not yet run for 0.7.0.

**App Store Connect (2026-12-11, at the owner's word "Set it up"):** version 0.7.0 created. *What's New* in Dutch and English and the description with the QR-code bullet set from `docs/store-listing/app-store.md`; the live descriptions before the change equalled the file's previous text, and after saving and a reload each field's SHA-1 equals that of the file's text. Build 2026121101 processed (TestFlight: *Expires in 90 days*) and attached. **G-17: pass** (App Store Connect shows build 2026121101). **G-19: pass.** The build showed *Missing Compliance*; answered as for 0.6.0: standard encryption algorithms, not distributed in France; *Missing Compliance* gone after a reload. **Submitted for review** (2026-12-11, the owner: "Submit for review"): *1 Item Submitted*; automatic release, all users at once, the rating kept, as for 0.6.0.

**TestFlight (2026-12-11, the owner: "also submit testflight"):** build 2026121101's *What to Test* set to the Dutch *What's New* text, the external group *Scouting* chosen with *Automatically notify testers*, and *Submit for Review* pressed. The build page then offers *Remove from Review*, so it is in Beta App Review. *Scouting* was then not listed among the build's groups, nor the build on the group's *Builds* tab; at the owner's word "Add it to Scouting" the build was added from the group's own page, which now lists 0.7.0 (2026121101) as *Waiting for Review* beside 0.6.0 and 0.5.9 *Testing*.

**App Review (2026-12-12): approved.** Apple's lookup API (`itunes.apple.com/lookup?id=6843350688&country=nl`) reports 0.7.0, released 2026-12-12 03:34 UTC, automatically after approval. **Beta App Review (seen 2026-12-12): passed.** The group *Scouting* lists 0.7.0 (2026121101) as *Testing*.

## The iPhone's remaining checks (2026-12-12, the owner: "Run them now")

| Check | Result |
|---|---|
| **G-15** Dependencies | **Pass.** `git diff --stat v0.6.0 v0.7.0` on `android/gradle` and every build file: only the two version lines; the Xcode project gains no package or framework. `./gradlew :core:framework:dependencies --configuration iosArm64CompileKlibraries`: kotlin-stdlib 2.4.21, kotlinx-coroutines 1.11.0, kotlinx-serialization 1.12.0, as for 0.5.8; the binding `multiplatform-crypto-libsodium-bindings` 0.9.6, its `iosArm64` klib's `libsodium.a` reporting 1.0.22 (`strings`). |
| **G-20** Assessment | **Pass.** What the iPhone gained since 0.6.0 (`git diff --stat v0.6.0 v0.7.0 -- ios`): the join link (SP-55, v0.60), the licence link on *Over* (SP-32, v0.61), bold names and the reworded privacy texts (v0.62), and the two words shown for a campfire joined by a link without a name (`Look.swift`, `LyricsView.swift`), which stores and sends nothing. |
| **G-12** Storage and backup | **Pass on the phone; the backup search not done.** The debug build of `main` at `2184749` (app code identical to `v0.7.0`: `git diff --stat v0.7.0 HEAD -- ios android/core android/platform` empty) on the XR. `xcrun devicectl device info files`, app data container: of the app's own, only `Library/Application Support/private/lyric-look.txt` (3 bytes) and `singer-name.txt` while a name is set; `Documents` and `Preferences` empty; the rest is iOS's own (SplashBoard snapshots, saved application state, Metal and dyld caches). Launched with `xcrun devicectl device process launch --console … -- -setname Tester -setlook day 3`: "name kept, 6 characters, … folder excluded from backup, file present, protection NSFileProtectionCompleteUntilFirstUserAuthentication"; with `-setname ""`: "file absent", and the container then holds `lyric-look.txt` only. No language was chosen, so `app-language.txt` was not seen. **Not done:** a Finder backup searched for the files and the snapshots (needs the owner). The debug app's earlier 6-byte name file was removed by this run. |

## G-08 on a Play production install (2026-12-14, the Mac; asked by the Windows session at the owner's word)

**Pass.** Phone: the Huawei Mate 20 Lite (SNE-LX1). How the install came from production: the Huawei held 0.7.0 from the closed test (installed 2026-12-11, single `base.apk`, 8 136 197 bytes, `7e477172…6073f35`, pulled first for comparison); the owner left the test on the phone through the test's opt-in page (Play's testing page for the app, opened with adb) — this works per Google account, so phones on the same account left too; the app was uninstalled with adb (its data on that phone deleted, by the owner's choice of phone); the owner installed it from the public Play Store page (`market://details?id=nl.pe1mew.zangbundel.app`). Installer `com.android.vending`, first install 2026-12-14 19:15:03.

| What | Result |
|---|---|
| Version | `versionName` 0.7.0, `versionCode` 2026121101 (`dumpsys package` and `aapt2 dump badging`, build-tools 36.0.0) |
| Signer | `apksigner verify -v --print-certs` (build-tools 34.0.0): v2 and v3 verify; signer #1 SHA-256 `57867b3f…a2c89b10`, the app signing key |
| Source stamp | Google's stamp signer SHA-256 `3257d599…7b733bbd6d`, as on the closed-test install |
| Delivery | One `base.apk` (no split APKs), as from the closed test |
| Against the closed-test install | Same size, 8 136 197 bytes, but a different SHA-256: `ab64bdc3…21e0ac3b3`. Every byte outside the APK Signing Block is identical (the 489 entries, their CRCs, the central directory). Inside the block, the v2 (`0x7109871a`) and v3 (`0xf05368c0`) signatures and the source stamp (`0x6dff800d`) are byte-identical; only two entries differ, `0x2146444e`, which Play adds to its deliveries and which the signatures do not cover, and the padding entry `0x42726577` (227 bytes differ in all). So production delivered the same signed app; the file hash differs per delivery and is not by itself a test of identity. |

Whether a phone that left the test gets a different delivery: no difference in what is signed; the one unsigned Play entry differs between the two deliveries, and the record cannot tell whether that is per track or per delivery.
