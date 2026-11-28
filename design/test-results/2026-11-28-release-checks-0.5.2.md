# Release checks 0.5.2 – 2026-11-28

Test plan section 6 for version 0.5.2 (versionCode 2026112801), on the working tree of `main` at `38912b2` plus the version change, before it is committed. Compared with 0.5.1 (tag `v0.5.1`, `435c0de`; its tag build in `C:\Users\drasv\build\zangbundel-0.5.1`).

**What changed in the app since 0.5.1** (the user report of 2026-11-28 on joining with a code, `design/test-results/2026-11-28-join-code.md`):
- a singer of a campfire with a join code shows nothing received until the leader accepts the code (`Admission`, `Gathering.sing`; assessment SP-43, guiDesign v0.70 D-26);
- the GATT client waits 2 s for the MTU answer and 2.5 s for service discovery instead of 5 s each (`AndroidGatt`), so a connection whose answers Android drops gives way to a new one within the leave's 10 s;
- a package reports S013 as SNG-19 (`PackageImport.sngCode`, `ReportText`), with the same report text;
- a comment in `SingerEngine.sendLeave`.

No manifest, permission, backup rule, dependency or database schema changed (`git diff v0.5.1 --stat` on those paths shows only `app/build.gradle.kts`, the version).

| Check | How | Result |
|---|---|---|
| **G-01** Permissions | `aapt2 dump permissions` and `dump xmltree AndroidManifest.xml` (build-tools 36.0.0) of the 0.5.1 tag build and the 0.5.2 release APK, compared | **Pass.** The same 14 permissions. The manifests differ only in `versionCode` and `versionName`. Not debuggable. |
| **G-02** Backup | `git diff v0.5.1` on the backup and data-extraction rules and the manifest | **Pass.** No change; the database schema is still version 6. |
| **G-03** Network during a campfire | `git diff v0.5.1 --stat` on `core/protocol`, `platform/ble`, `platform/crypto` and the gathering code | **Pass by code.** `AndroidGatt` changed two waits and `SingerEngine` a comment; nothing reaches the network. The singer's gate only holds back what was already received. |
| **G-04** Network during import | Packet capture | **Not run:** no capture app on the phones. `platform/net` and the import's network code are unchanged since 0.4.0. Open with D-10's capture. |
| **G-05** Logs | `git diff v0.5.1` on every Kotlin source file, for new `Log.`, `println` or `FieldLog.` calls | **Pass:** none added; the two `Log.d` lines in the diff moved from `sing` into `show` unchanged. Not rerun with `adb logcat` on a release build. |
| **G-06** Dependencies | `git diff v0.5.1` on `libs.versions.toml`, `verification-metadata.xml` and every `build.gradle.kts` | **Pass.** No artefact or version changed; `app/build.gradle.kts` changed in `versionCode` and `versionName` only. |
| **G-07** Reproducibility | A fresh clone of `f2d1dd4`, the commit tag `v0.5.2` points at, with `core.autocrlf=false` in `C:\Users\drasv\build\zangbundel-0.5.2`; `assembleRelease` with `--no-daemon --no-build-cache --no-configuration-cache` and no `keystore.properties`. Compared with CI's unsigned APK (run 46170548816, which passed) | **Pass** (2026-11-28). Both are 5 891 682 bytes with SHA-256 `efdb7ecb52c39b5f9e22ffdc0da8b3f746fb89a505f549b968c9aeee4beb677e`; `cmp` finds no difference. **A third machine, macOS** (2026-11-28): a fresh clone of tag `v0.5.2` (`f2d1dd4`, `core.autocrlf=false`) on an Apple silicon Mac (macOS 27.2.1, arm64, Temurin JDK 17.0.21.1, build-tools 36.0.0), the same three flags and no `keystore.properties`, gives 5 891 682 bytes with the same SHA-256 `efdb7ecb…4beb677e`. Compared by size and hash, not with `cmp`: the other two files are not on the Mac. |
| **G-08** Signature | `apksigner verify --print-certs` (build-tools 34.0.0) on the APK downloaded from the GitHub release | **GitHub APK: pass** (2026-11-28). The owner signed the build of G-07 with apksigner 34.0.0 and the app signing key, `--v1-signing-enabled false` (from Command Prompt; the PowerShell form failed in Git Bash and in `cmd`): v2 and v3 verified, one signer, `CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `57867b3f…a2c89b10`; versionCode 2026112801, versionName 0.5.2. Release https://github.com/pe1mew/Zangbundel/releases/tag/v0.5.2, published 2026-11-28 17:38 UTC (not a draft or pre-release, marked Latest), with `zangbundel-0.5.2.apk`, 5 902 730 bytes, SHA-256 `49204dbe86cd37e7cad652a814b9ca81c0ec69bc25216fa12d8c2a19179c598e`, the same as the file signed. **Play install: pass** on the S9 and the Huawei, the same certificate plus Google Play's source stamp (`2026-11-28-internal-test-0.5.2.md`). The bundle is signed with the upload key `C0:A3:C6:…:95:17:2A`, as it should be. |
| **G-09** Fuzzing | `scripts/fuzz.sh 3600` on every target whose code changed since 0.5.1: `libraryOpen`, which reaches `PackageImport.sngCode` | **Pass.** 2026-11-28 16:54 to 17:54, `libraryOpen` 3 608 s, 0 findings, no `crash-*` file left. No other target reaches changed code: the singer's gate and `AndroidGatt` are app and platform code, which the fuzz targets do not cover; every target replays its saved inputs in `check`. |
| **G-10** Assessment | `design/security-privacy-assessment.md` v0.34 | **Pass.** SP-43 is built as resolved (Low). The shorter waits change no data flow, permission or peer. No data to the developer; the Data safety declaration stays "no data collected". |

**Build.**
- `./gradlew check assembleRelease bundleRelease` passes (2026-11-28, `BUILD SUCCESSFUL in 1m 34s`): every unit test, `AdmissionTest` and the 60 package cases included, and lint with missing and extra translations as errors.
- `check-design.sh` (187 requirements, FRD v0.26), `check-translation.py all` (one warning on an Italian review-build label, as before; no error) and `store-metadata.sh --check` pass.

**On the phones** (`design/test-results/2026-11-28-join-code.md`): the gate was checked on the S9 and the Huawei with a debug build of `f12594e`'s tree, and the shorter waits with one of `38912b2`'s: 15 leave rounds, 12 through (4 of them after a failed connection), 3 still lost. Not checked on the release build itself; D-01 to D-08 follow from the Play install.

**The bundle.**
- File: `C:\Users\drasv\build\zangbundel-0.5.2-2026112801.aab`, 7 694 515 bytes, SHA-256 `a7e9bd4621b1d02d827ccd89cf0132e974beb9dea345485cae539e02ef63484d`, signed with the upload key (`CN=Remko Welling, O=PE1MEW, C=NL`, SHA-256 `C0:A3:C6:52:…:95:17:2A`).
- Version: versionName `0.5.2`, no `-review`.
- Languages: the app's own texts are in English, Dutch and German (`aapt2 dump resources`, for example `home_songbook`: *Songbook*, *Zangbundel*, *Liederbuch*).

**Known and not fixed in 0.5.2:** a leave notice can still be lost when every retry goes to the same stale leader address (3 of 15 rounds on the Huawei), leaving the leader counting one singer too many until the campfire ends.

**After the tag (2026-11-28).** Tag `v0.5.2` on `f2d1dd4`, G-07 passes, and the GitHub release carries the APK signed with the app signing key (RUNBOOK Step 9.7).

**From Play.** The owner uploaded the bundle to internal testing and the closed test on 2026-11-28 (reported by the owner).

**Open, the owner's:**
- none of D-01 to D-08 beyond the known lost leave (`2026-11-28-internal-test-0.5.2.md`: D-01 to D-06 and D-08 pass, D-07 fails only on the count after a lost leave, G-08 on the Play install passes);
- commit and push the wiki clone (the manuals now say 0.5.2), if not done yet;
- the German reviewer's check of the German release note;
- G-04 and D-10's packet capture, as for 0.4.0.
