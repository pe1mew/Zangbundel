# Release checks 0.5.3 – 2026-11-29

Test plan section 6 for version 0.5.3 (versionCode 2026112901), on the working tree of `main` at `bc6fc75`, before the version change is committed. That commit's tree is the same as `main`'s (`3063609`, the merge of pull request 14). Compared with 0.5.2 (tag `v0.5.2`, `f2d1dd4`; its tag build in `C:\Users\drasv\build\zangbundel-0.5.2`).

**What changed in the app since 0.5.2:**
- **the fix:** a campfire started or joined within a minute of ending the last one keeps its radio. `LeaderSession.end` lets go of the radio when it is cancelled in its linger, and the app finishes the ended campfire's tail before leading, resuming or joining (`EndTail`, `Gathering`; ble-protocol v0.53 10.10). Found in 0.5.2 on the S9 (`2026-11-29-ios-singer.md`);
- **the multiplatform core:** `core/model`, `core/songformat` and `core/protocol` are Kotlin Multiplatform (architecture A-27 and A-28, assessment SP-44). The JVM code Android runs is the code that was there, moved behind `Platform.kt`, or written out in common Kotlin and held against Java by `DifferentialTest`. This is the first release with it;
- not in the APK: `core/framework`, `platform/apple` and `ios/`, the iOS app's code (Apple targets only).

In the app module only `EndTail.kt` (new) and `Gathering.kt` changed. Nothing changed in `platform/ble`, `platform/crypto`, `platform/net` or `platform/storage`, in any manifest, or in the backup and data-extraction rules (`git diff v0.5.2 --stat`).

| Check | How | Result |
|---|---|---|
| **G-01** Permissions | `aapt2 dump permissions` and `dump xmltree AndroidManifest.xml` (build-tools 36.0.0) of the 0.5.2 tag build and the 0.5.3 release APK, compared | **Pass.** The same permissions. The manifests differ only in `versionCode` and `versionName`. Not debuggable. |
| **G-02** Backup | `git diff v0.5.2` on the backup and data-extraction rules, the manifests and `platform/storage` | **Pass.** No change; the database schema is still version 6. |
| **G-03** Network during a campfire | `git diff v0.5.2 --stat` on `platform/ble`, `platform/crypto`, `platform/net` and the gathering code | **Pass by code.** The radio and network modules are unchanged. `EndTail` and `LeaderSession.end` only decide when the radio is let go. The core's conversion adds no network code. |
| **G-04** Network during import | Packet capture | **Not run:** no capture app on the phones. `platform/net` and the import's network code are unchanged since 0.4.0. Open with D-10's capture. |
| **G-05** Logs | `git diff v0.5.2` on every Kotlin source file outside the tests and the Apple-only code, for added or removed `Log.`, `println` or `FieldLog` calls | **Pass:** none in the 849 added lines. Not rerun with `adb logcat` on a release build. |
| **G-06** Dependencies | `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` in the 0.5.2 tag build and here, the artefact coordinates compared | **Pass.** The same 306 coordinates, no difference. New in the build only: the Kotlin multiplatform plugin and `multiplatform-crypto-libsodium-bindings` 0.9.6 for the Apple targets (architecture section 8, `verification-metadata.xml`), neither in the APK. `app/build.gradle.kts` changed in `versionCode` and `versionName` only. |
| **G-07** Reproducibility | A fresh clone of the tagged commit, built without `keystore.properties`, compared with CI's unsigned APK | **After the tag.** For reference, the release APK built here is signed with the upload key; with its 4 096-byte signing block taken out it is 5 891 686 bytes, SHA-256 `803f65213dc161cbac314b11b11e942be5df1782753e50ae40c381a856e308c4`. The same code without the version change (`edef046`) gave the same APK on CI, the Mac, this PC and in the F-Droid container (`a35d1f6a…`, `2026-11-29-ios-singer.md`). |
| **G-08** Signature | `apksigner verify --print-certs` on the APK of the GitHub release, and on the Play install | **After the tag.** |
| **G-09** Fuzzing | `scripts/fuzz.sh 3600` on every target whose code changed since 0.5.2 | **Pass, 16 of 16** (2026-11-30): the run ended at 03:39, exit 0, `findings: 0`, no `crash-*` file and nothing new under `src/fuzz/resources/`, as the Mac's session reported; its record, `design/test-results/2026-11-30-fuzz-release-budget.md`, was staged on the Mac and not yet committed when this was written. The conversion touched the code of all sixteen targets, so all sixteen are due; SP-44 requires it before this release. At CI's budget (60 s each) all sixteen found nothing (`2026-11-29-multiplatform-protocol.md`). On the Mac, `scripts/fuzz.sh 3600` started 2026-11-29 11:37 at `52c8936`, as its session reported at 20:03 from the git-ignored `android/build/fuzz-2026-11-29.log`: the eight `core/songformat` targets **pass**, 0 findings, 3 605 to 3 610 s each (`songParser`, `setlistParser`, `libraryFile`, `releaseIndex`, `archiveManifest`, `archive`, `packageManifest`, `libraryOpen`), no new `crash-*` file; `core/songformat` and `core/model` are the same as `main`'s. The eight `core/protocol` targets (`cbor`, `payloads`, `deflate`, `beacon`, `joinLink`, `reassembly`, `erasure`, `gattWrites`) ran one after another after them, an hour each. Each compiles at its start. The first, `cbor` (from about 19:38), compiled `main`'s `core/protocol` plus one uncommitted file of the iOS work (`engine/Admission.kt`, called by nothing the targets reach); the Mac's session removed it at 20:04, so the other seven (`payloads`, `deflate`, `beacon`, `joinLink`, `reassembly`, `erasure`, `gattWrites`) compile `main`'s code exactly. The owner accepts `cbor`'s run as it is for this gate (2026-11-29). |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.42 | **Pass** (2026-11-30). SP-44's last open item for Android, the release-budget fuzz run, is done (G-09); what it leaves open concerns iOS only. The leader fix changes no data flow, permission or peer. SP-45 to SP-48 concern the iOS app, which is not in this release. No data to the developer; the Data safety declaration stays "no data collected". |

**Build.**
- `./gradlew check assembleRelease bundleRelease` passes (2026-11-29, `BUILD SUCCESSFUL in 1m 24s`, 534 tasks). `check` was up to date for most modules after the owner's run at `edef046` (`2026-11-29-ios-singer.md`, 3 m 17 s), whose code is this code without the version change.
- `check-design.sh` (187 requirements, FRD v0.26), `check-translation.py all` and `store-metadata.sh --check` pass.

**On the phones.** The fix was seen on the S9 with a debug build of `9d775c3`, the same code without the version change: a campfire started 42 s into the old minute kept its four advertisers and its service, and the iPhone XR joined it (`2026-11-29-ios-singer.md`, one run). The release build has not run on a phone. No Android singer has sung with the fixed leader.

**The bundle.**
- File: `C:\Users\drasv\build\zangbundel-0.5.3-2026112901.aab`, 7 703 178 bytes, SHA-256 `72790d838fbfa9925c239645d20fb2426bbdbc1a959be15dcb3ac75d3a40ce9b`, signed with the upload key (`CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `C0:A3:C6:52:…:95:17:2A`).
- Version: versionName `0.5.3`, no `-review`.
- Languages: the app's own texts are in English, Dutch and German (`aapt2 dump resources`, for example `home_songbook`: *Songbook*, *Zangbundel*, *Liederbuch*).

**Known and not fixed in 0.5.3:**
- a leave notice can still be lost when every retry goes to the same stale leader address (3 of 15 rounds on the Huawei in 0.5.2);
- a phone with one advertising instance, held by another service, is offered to lead and then cannot start (issue 11).
