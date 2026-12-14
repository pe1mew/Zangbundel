# This machine: the Mac

<!-- Facts that hold on the Mac only (architecture A-27, the owner's decision of 2026-11-28 on two machines).
     Read it when the session runs on the Mac; a session on the Windows PC reads memory/machine-windows.md instead.
     Paths are written with ~ on purpose. Shared facts (versions, decisions, state) stay in memory/MEMORY.md. -->

## What is done here

- **iOS:** the app, its builds and signing, TestFlight later. Minimum iOS 17. No Apple Developer Program enrolment yet (the owner's decision: before TestFlight); until then the app runs on the owner's iPhone with a free Apple ID in Xcode.
- **The shared core** (`core/model`, `core/songformat`, later `core/protocol`): edited and tested here, because only a Mac runs the native tests (`macosArm64Test`, `iosSimulatorArm64Test`, part of `./gradlew check`).
- **All Android work except signing, publishing and F-Droid, since 2026-11-30 (the owner's decision):** development, `./gradlew check`, debug builds, the unsigned release APK, the release checks G-01 to G-07 and G-09 to G-10, fuzzing, device tests over adb, test records, changelog and documents. **No signing and no release:** there is no `keystore.properties` and no key on this machine, and none should come here; the Windows PC signs the bundle and the app-key APK, uploads to Play, makes the GitHub release and runs the F-Droid container test (`memory/machine-windows.md`). G-08's verify needs apksigner 34 (`build-tools/34.0.0`), not installed here yet.
- **Android phones:** the S9 and the S23 (since 2026-11-30) and the Huawei Mate 20 Lite (since 2026-12-04; it carries the Mac's debug build, its Windows-signed one having been uninstalled with the owner's leave) have been authorised here; the other test phones of `memory/machine-windows.md` are not yet. With two phones on USB every `adb` command needs `-s <serial>` or `ANDROID_SERIAL`. Each needs its USB-debugging prompt accepted on the phone once.

## The machine (set up 2026-11-28)

| What | Where or which |
|---|---|
| Hardware, OS | Apple M1, 16 GB, macOS 27.2.1 (arm64) |
| Xcode | 27.2 in `/Applications/Xcode.app`; simulators iPhone 17, 17e, Air, 18 Pro, 18 Pro Max |
| JDK 17 | Eclipse Temurin 17.0.21.1 in `~/Library/Java/JavaVirtualMachines/` (found by `/usr/libexec/java_home -v 17`) |
| Android SDK | `~/Library/Android/sdk`: command-line tools 23.0, platform 36, build-tools 34.0.0, 35.0.0 and 36.0.0, platform-tools; `android/local.properties` points at it |
| Shell profile | `~/.zshrc` sets `JAVA_HOME`, `ANDROID_HOME` and the `PATH`; a shell started without it needs both set in the command |
| Kotlin/Native | Downloaded by Gradle on first use into `~/.konan` (about 1.7 GB) |
| Test iPhone | The owner's iPhone XR, iOS 18.7.7 (its last major version); `xcrun devicectl list devices` shows it when connected |
| GitHub CLI | `gh` 2.106.0 in `~/.local/bin` (on the `PATH` through `~/.zshrc`), installed 2026-11-28 from the official release; the owner signs in with `gh auth login` |
| Not installed | Homebrew, Docker (so no F-Droid container test here; the F-Droid image is for Intel Linux and would run emulated), a packet capture tool |
- **The wiki's clone** is `~/git/Zangbundel.wiki` (cloned 2026-11-30, branch `master`): copy `wiki/*.md` from the project into it, stage and commit there; the owner pushes. The Windows PC has its own clone.
- **Android build-tools 34.0.0** are installed beside 35.0.0 and 36.0.0 (2026-11-30, the owner's permission), for `~/Library/Android/sdk/build-tools/34.0.0/apksigner` (release check G-08; the records name that version). It runs `java` from the `PATH`, which on this Mac means setting `JAVA_HOME`.
- **The framework's global skills** (agent-ready-projects) are in `~/.claude/skills/`: `curate`, `audit-context`, `update-drift`, `review-changes`, reinstalled 2026-12-14 from tag v1.57.0, each `SKILL.md` copied from the tag's `.claude/skills/<name>/` and checked byte-identical with `cmp` (no `savepoint` this time); first installed 2026-11-30 from v1.56.0 with the framework's own `scripts/install-global-skills.sh`. The clones were in a scratch folder; there is no lasting clone of the framework on this Mac. To refresh or check: clone `github.com/ducroq/agent-ready-projects` at the wanted tag and run that script, with `--check` to compare only. That script also installs `savepoint`, which this project declined (changelog, 2026-11-30): remove `~/.claude/skills/savepoint` after each run; `--check` then reports it as missing, which is expected. Without a local clone the skills fetch their helper scripts from the framework's `master` branch with `curl`; read such a script before running it.

## Things that differ from the Windows PC

- **SDK packages:** Google's `sdkmanager` is deprecated; packages are installed with `~/Library/Android/sdk/cmdline-tools/latest/bin/android sdk install <package>` (for example `platforms/android-36`, `build-tools/36.0.0`).
- **bash is 3.2** (`/bin/bash`), zsh is the login shell. A script that works in Git Bash can fail here: `scripts/fuzz.sh` did (`${var//:/\/}` keeps the backslash in 3.2), fixed 2026-11-28.
- **`python3` is Xcode's 3.9**, with no extra packages.
- **Scratch work:** a clone or a copy of the tree in a scratch folder builds fine (the corpus and `.gitattributes` keep bytes exact); `core.autocrlf` is not an issue here.
- **`verification-metadata.xml`** regenerated here records the macOS variants (`aapt2 …-osx`, `kotlin-native-prebuilt …-macos-aarch64`); the Linux and Windows entries are kept by hand (`android/README.md`). When regenerating, add `:core:model:compileKotlinIosArm64 :core:songformat:compileKotlinIosArm64 :core:protocol:compileKotlinIosArm64` to the tasks.
- **iOS app (`ios/`, since 2026-11-29):** build and run commands are in `ios/README.md`. Simulators installed: iOS 27.2 only (iPhone 17, 17e, Air, 18 Pro, 18 Pro Max, Duo); none for iOS 17 or 18. `xcodebuild … -derivedDataPath build` writes to `ios/build/`, ignored by git. The signing team goes in `ios/Local.xcconfig` (ignored); never write the team identifier or the iPhone's identifier in a tracked file. The iPhone XR is paired (`xcrun devicectl list devices`).
- **Android phone on this Mac (2026-11-29):** the Samsung S9 (SM-G960F, Android 10, Zangbundel 0.5.2 from Play) was connected and authorised for adb here; `adb` is `~/Library/Android/sdk/platform-tools/adb`. It can lead a test campfire driven with `uiautomator dump` and `input tap`. macOS refuses Bluetooth to command-line tools started from a Claude session, so the Mac itself cannot scan.
- **Building iOS while a long Gradle job uses the checkout:** copy the tree to the scratchpad with `rsync` (excluding `.git`, `build/`, `.gradle/`, `.kotlin/`) and build there; copy finished files back, `settings.gradle.kts` last. Regenerating checksums for the Apple modules: `./gradlew --no-configuration-cache --refresh-dependencies --write-verification-metadata sha256 :platform:apple:compileKotlinIosArm64 :platform:apple:compileKotlinIosSimulatorArm64 :platform:apple:macosArm64Test :platform:apple:iosSimulatorArm64Test :core:framework:linkDebugFrameworkIosArm64 :core:framework:linkDebugFrameworkIosSimulatorArm64`. Driving the S9 over adb: find a control by its text with `uiautomator dump` before every tap; a blind tap once opened *Alle herinneringen verwijderen?*.
