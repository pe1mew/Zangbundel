# This machine: the Windows PC

<!-- Facts that hold on the Windows PC only (architecture A-27, the owner's decision of 2026-11-28 on two machines).
     Read it when the session runs on Windows; a session on the Mac reads memory/machine-mac.md instead.
     First written on the Mac on 2026-11-28 from what memory/ already recorded: correct it on the PC where it is wrong.
     Shared facts (versions, decisions, state) stay in memory/MEMORY.md. -->

## What is done here

**Since 2026-11-30 (the owner's decision): only signing, publishing and F-Droid.** All other work, Android included, is done on the Mac (`memory/machine-mac.md`).

- **Signing and publishing, and only here:** the signed bundle (`keystore.properties`, the upload key) and the app-key APK (`zangbundel-appsigning.jks`, apksigner 34; RUNBOOK Step 6, FDROID-RUNBOOK Step 6), the Play upload, the GitHub release. The keys stay on this PC.
- **The F-Droid container test:** `bash scripts/fdroid-container-test.sh` with Docker Desktop (start it first: `Start-Process "C:\Program Files\Docker\Docker\Docker Desktop.exe"`); the Mac has no Docker.
- **Not here any more:** development, `./gradlew check`, fuzzing, the release checks other than signing, device tests, test records. A session here pulls `main` first and pushes (through the owner) before the Mac continues.
- Before 2026-11-30 everything Android was done here: the paths and phones below are kept for reference.

## Paths

| Path | What |
|---|---|
| `C:\Users\drasv\build\` | Fresh clones for G-07 and the release files: `zangbundel-<version>` (the tag's build), `zangbundel-<version>-<versionCode>.aab` (the signed bundle) |
| `C:\Users\drasv\github\Zangbundel-bibliotheek` | Clone of the library repository (`github.com/pe1mew/Zangbundel-bibliotheek`) |
| `C:\Users\drasv\github\Zangbundel.wiki` | Clone of the wiki; the owner copies `wiki/` into it and pushes |
| `C:\Apps\plantuml\plantuml.exe` | PlantUML 1.2026.6, native, no Java needed; used for `design/ble/seq-06` on 2026-12-03 (`plantuml.exe -charset UTF-8 -tsvg <file>`, then again with `-tpng`). The Mac has no PlantUML. |
| `C:\Users\drasv\github\greenhouse-Controller\design\plantuml.jar` | PlantUML jar, the older way to the diagrams (`memory/tooling.md`) |
| `C:/Users/drasv/AppData/Local/Temp/zbble` | Python venv with bleak, for counting BLE advertising from the PC |

A `C:\…` path anywhere else in `memory/` or in a test record is a path on this machine.

## Shells

Git Bash, PowerShell and Command Prompt are all in use, and a command for the owner must say which one it is for: `memory/gotcha-log.md` has the entries (Git Bash path rewriting for adb, `MSYS_NO_PATHCONV`, PowerShell pasted into the wrong shell, `ANDROID_HOME` missing in a new window).

## Test phones

Moved verbatim from `memory/MEMORY.md` on 2026-11-28:

- **Test phones (ADB serials):** Samsung A52 `R58T11XBG5F` (Android 14; its extended set is not heard by other phones, D-05 runs 12–16), Samsung S23 `R5CW61V6TJJ` (Android 16, extended both ways, locks itself), Huawei Mate 20 Lite `HYFDU19311003605` (Android 10, legacy only, one advertising set), Samsung S9 `23dc74ce14047ece` (Android 10, no extended support), HTC One M7 (Android 5, too old). Radio check results in `design/test-results/2026-10-25-F-01.md`, two-phone results in `2026-10-25-D-05.md`. PC BLE counting: bleak in the venv `C:/Users/drasv/AppData/Local/Temp/zbble`.
