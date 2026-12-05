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
| **G-07** Reproducibility | A fresh clone of the tag against CI's unsigned APK | **To do after the tag** (Windows PC, as for 0.5.8). |
| **G-08** Signature | `apksigner verify` on the GitHub APK and a Play install | **To do after the tag.** |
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

Still open for this build:
- the export's entitlements (G-11);
- a Finder backup (G-12);
- D-11 with the TestFlight build, with App Privacy Report and Console (G-13, G-14 on a phone).

