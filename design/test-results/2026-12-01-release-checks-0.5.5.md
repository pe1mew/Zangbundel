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
| **G-07** Reproducibility | A fresh clone of the tagged commit against CI's unsigned APK | **Not yet:** after the tag. |
| **G-08** Signature | `apksigner verify -v --print-certs` (build-tools 34.0.0) on the GitHub APK and a Play install | **Not yet:** after signing on the Windows PC and the upload. The Play install is the test that 0.5.4 never got; it is done on the Mac with the S9 and the S23 once Play offers 0.5.5. |
| **G-09** Fuzzing | every target whose code changed | **Pass: no code changed.** |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.45 | **Pass**, as for 0.5.4: nothing changed. |

**Build.**
- `./gradlew check assembleRelease` passes (2026-12-01, `BUILD SUCCESSFUL`, 578 tasks).
- `check-design.sh`, `check-translation.py all` and `store-metadata.sh --check` pass.
- The unsigned release APK of the working tree: 5 908 070 bytes, SHA-256 `0f368f915562934cf4edad3bd62add8a3a06428f3a80915b9d5a562160d86f11`. It differs from 0.5.4's in the version only.

**On the phones.** Not run for 0.5.5. The code is that of 0.5.4, which the S9 and the iPhone XR ran as singers against the S23 on 2026-11-30 (`2026-11-30-release-checks-0.5.4.md`). The release build of neither version has run on a phone, since Play did not offer 0.5.4; that is the first thing to do with 0.5.5.

**Known and not fixed:** as listed for 0.5.4.

**For the Windows PC, after the owner's commit and tag `v0.5.5`:** the bundle with the upload key and the Play upload with the release notes of `docs/store-listing/`, G-07 on a fresh clone of the tag against CI, the APK signed with the app signing key for the GitHub release (G-08), the F-Droid entry and its container test.
