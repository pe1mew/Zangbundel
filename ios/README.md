# Zangbundel for iOS

The iOS app (architecture A-27, A-29 to A-32). A singer can find campfires nearby, join one, with its join code when it has one, give the leader a name (*Je naam*, kept in a file that stays out of backups) and read the song the leader sends; the protocol, the Bluetooth transport and the cryptography are the shared Kotlin core. Not built yet: joining from a QR code, requests, libraries, leading. Debug builds also have a *Test* menu with the conformance corpus and the radio probe. The texts on screen come from the Android string files, in Dutch, English and German (*The texts* below).

## What is here

| Path | Content |
|---|---|
| `Zangbundel.xcodeproj` | One target, `Zangbundel`. Its first build phase runs Gradle in `../android` to build `ZangbundelCore.framework` from `core/framework`. |
| `Zangbundel/` | The Swift sources. Xcode follows the folder: a new file needs no change to the project. |
| `Config.xcconfig` | Build settings shared by every machine. It includes `Local.xcconfig` when that exists. |
| `Local.xcconfig` | Yours, ignored by git: the signing team. Never commit it. |

The corpus itself is not copied here: the project refers to `../android/core/testing/src/main/resources/conformance`.

## Build and run

Needs a Mac with Xcode, and what `android/README.md` asks for (JDK 17, the Android SDK in `android/local.properties`), because Gradle configures the whole project to build the framework.

In the simulator, from this folder:

```bash
xcodebuild -project Zangbundel.xcodeproj -scheme Zangbundel -configuration Debug -destination 'platform=iOS Simulator,name=iPhone 17' -derivedDataPath build build
xcrun simctl install booted build/Build/Products/Debug-iphonesimulator/Zangbundel.app
xcrun simctl launch --console-pty booted nl.pe1mew.zangbundel.app.debug
```

The simulator has no Bluetooth, so it shows the first screen and, under *Test*, the conformance corpus.

On an iPhone, with a free Apple ID in Xcode (Settings → Accounts):

1. Create `Local.xcconfig` with one line, `DEVELOPMENT_TEAM = <your team id>`, or pick the team in Xcode under *Signing & Capabilities* and move the line Xcode writes into `Local.xcconfig` before staging.
2. Choose the iPhone as destination and run. The first time, the phone asks to trust the developer under *Settings → General → VPN & Device Management*, and Developer Mode must be on.
3. A build signed with a free Apple ID runs for seven days.

## The version

The version and build number are the Android app's: `scripts/ios-assets.py` writes them into `ios/Version.xcconfig` from `android/app/build.gradle.kts`, and `Config.xcconfig` includes it. Do not set them in Xcode's General tab or in `Local.xcconfig`: either overrides the generated file without a word.

## The texts

The app's texts are not written in the Swift code. `L("key")` (`Zangbundel/Strings.swift`) looks a key up in `Zangbundel/Localizable.xcstrings`, and that catalog is generated (architecture A-33):

```bash
python3 scripts/ios-strings.py            # writes Localizable.xcstrings and InfoPlist.xcstrings
python3 scripts/ios-strings.py --check    # what CI runs: fails when a catalog is out of step
```

- The texts both apps show come from `android/app/src/main/res/values*/strings.xml`; `ios/strings/android-keys.txt` lists the keys the iOS app uses.
- Texts only the iOS app has are in `ios/strings/values*/strings.xml`, in the Android format, with keys that start with `ios_`.
- Never edit a `.xcstrings` file by hand or in Xcode: change the string file, run the script, commit both.
- A new language of the Android app needs its folder under `ios/strings/` and its code in the project's known regions; the script stops when the languages differ.

The language chosen under *Taal* on *Instellingen* decides which is shown (guiDesign D-95); with *Automatisch* the phone's language does, English when the phone's language is none of them. To see another language in the simulator: `xcrun simctl launch <device> nl.pe1mew.zangbundel.app.debug -AppleLanguages "(de)"`.

## The radio probe

Debug builds have a *Radio probe* screen behind the button at the top of the first screen (assessment SP-46, `design/proposals/2026-11-29-ios-specification.md` section 3). It asks for Bluetooth the first time. *Listening* counts what the iPhone hears of a leader nearby; *Sending* makes the iPhone advertise as a leader would, under the test name `Testvuur`, for an Android phone to observe. Release builds have neither the screen nor the Bluetooth question. From the Mac, `-singer auto` instead searches at once, joins the first open campfire heard and prints a status line for every change. `-storeshots` hides the test button, the only visible difference from the release build known, for screenshots for the App Store (`docs/IOS-RUNBOOK.md`, checklist). `xcrun devicectl device process launch --console --device <device> nl.pe1mew.zangbundel.app.debug -- -probe listen` runs 60 s of listening and prints the counts; `-probe send` and `-probe ruler` advertise until the app is stopped.

While a long Gradle job runs in this checkout (the fuzz run), build the iOS app from a copy of the tree, because Xcode's first build phase runs Gradle too.

Debug builds have the bundle identifier `nl.pe1mew.zangbundel.app.debug`; the identifier for the App Store is not claimed by them.
