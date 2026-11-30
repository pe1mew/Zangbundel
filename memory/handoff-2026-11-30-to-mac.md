# Handoff: Windows PC to the Mac, 2026-11-30

<!-- Written on the Windows PC at the end of the 0.5.3 release. Read it on the Mac before the first pull after
     2026-11-30; delete it, and its line in memory/MEMORY.md, once every step below is done. -->

**The owner's decision of 2026-11-30:** all work moves to the Mac except signing, publishing (Play upload, GitHub release) and the F-Droid container test, which stay on the Windows PC with the keys and Docker. `memory/machine-mac.md` and `memory/machine-windows.md` say so.

## What `main` has that the Mac's checkout does not

The Mac's staged work (30 files: the iOS join code and name, A-32, SP-49, the engine tests in `src/engineTest`, `Admission` in `core/protocol`, the `SingerEngine.state` copy fix) sits on `3063609`. Since then the Windows PC committed, through the owner:

- `a058b7a` *Version 0.5.3* (tag `v0.5.3`): `android/app/build.gradle.kts` (versionCode 2026112901, versionName 0.5.3), `changelog.md` (a `[0.5.3] - 2026-11-29` section), the release notes in `docs/store-listing/*.md` and `fastlane/metadata/android/*/changelogs/2026112901.txt`, `wiki/Handleiding.md`, `wiki/Manual.md`, `design/test-results/2026-11-29-release-checks-0.5.3.md`, `memory/MEMORY.md`, `memory/gotcha-log.md`.
- `c4d3827` *Release checks 0.5.3: G-07 and G-08 pass*: the release record and `memory/MEMORY.md`.
- The commit after it (staged on Windows when this was written): the Play-upload note, the F-Droid entry for 0.5.3 and its container record `design/test-results/2026-11-30-fdroid-0.5.3.md`, the README status of 30 November, a changelog line, the machine split in `memory/MEMORY.md`, `memory/machine-mac.md`, `memory/machine-windows.md`, and this file.

## Sync on the Mac

1. The owner commits the Mac's staged work on a branch from `3063609` (not on `main`).
2. `git fetch` and merge `origin/main` into that branch. Expected conflicts, to be merged by hand keeping both sides:
   - `changelog.md`: the Mac's entries go under `## [Unreleased]`, above the Windows line *0.5.3 after the tag*; the `## [0.5.3] - 2026-11-29` section and everything under it stay as on `main`. The Mac's entries are not part of 0.5.3.
   - `memory/MEMORY.md`: keep both; the Windows side changed the *Two machines* paragraph and the first bullets of *Current State* (0.5.3 released, this handoff).
   - `memory/machine-mac.md`: the Windows side rewrote the *What is done here* bullets on Android work and phones; keep the Mac's other changes.
   - Any other file the Mac staged that appears in the lists above.
3. `bash scripts/check-design.sh`, `./gradlew check` with the native tests, then the pull request; CI on Linux must pass. The `SingerEngine.state` fix changes the unsigned APK (`3f9f9e51…` on the Mac before the merge), so the next release differs from 0.5.3.

## Open, now the Mac's

- **G-08 on a Play install of 0.5.3:** install from Play on a test phone and run `apksigner verify --print-certs` on the installed APK (`adb shell pm path nl.pe1mew.zangbundel.app`, then `adb pull`); expect `57867b3f…a2c89b10` plus Play's source stamp. apksigner 34 is not installed on the Mac yet (`build-tools/34.0.0`).
- **The release build of 0.5.3 has not run on a phone;** no Android singer has sung with the fixed leader.
- **Bug 2, the lost leave** (3 of 15 rounds on the Huawei): the next step, a fresh leader address before each retry, waits for the owner.
- **Issue 11**, the phone with one advertising instance offered to lead: waits for the owner (A-01, BLE 7.8, D-24).
- **The framework drift and audit** (agent-ready-projects v1.49.2, latest v1.56.0; verdict *defects*: an orphaned `memory/archive/index-2026-10.md`, `memory/MEMORY.md` at about 41k characters, `CLAUDE.md` at about 15.5k). Run on Windows on 2026-11-29 in a separate session. **Applied on `main` on 2026-11-30, at the owner's word, after the Mac merged 0.5.3 into `ios-name-code` (`ebb6fa5`) and before that branch reaches `main`**, without touching the lines `ios-name-code` changes: merging `ios-name-code` into this `main` was tried with `git merge-file` on every shared file and gives no conflict. `memory/MEMORY.md` lost its October and early-November history bullets to `memory/archive/index-2026-11.md` (verbatim; what is still in force is listed in a new Current State bullet), its Key File Paths table to `memory/key-paths.md`, which also holds the repository tree moved out of `CLAUDE.md`, and two Active Decisions that `CLAUDE.md`'s hard constraints carry (lyrics dropped, Google Play shortened); `CLAUDE.md` has a new status line and intro, a Before You Start row for `memory/key-paths.md` and no Key Paths section; the gotcha log's header says capture when found and archive into `memory/archive/`; `.gitignore` ignores `.claude/settings.local.json`. Still to do after the sync: split the long iOS bullet of Current State into now and next (it is the line `ios-name-code` edits). The framework stamp stays v1.49.2 until the global skills are reinstalled from v1.56.0; they are installed per machine, so the Mac's copies need their own check.
- **Test phones:** only the S9 has been authorised for adb on the Mac.

## What stays on Windows

Signing the bundle (`keystore.properties`, upload key) and the app-key APK (apksigner 34, `zangbundel-appsigning.jks`), the Play upload, the GitHub release, and the F-Droid container test. For a release the Mac prepares and pushes everything up to the tag; the Windows PC builds or downloads the tag's unsigned APK (G-07 makes CI's identical), signs it, publishes, and runs the container test with `Binaries`.
