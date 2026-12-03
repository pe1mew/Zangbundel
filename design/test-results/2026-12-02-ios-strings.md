# The iOS app's texts from the Android string files – 2026-12-02

Architecture A-33 (v0.42), on the Mac. **Result: built; seen in the simulator in Dutch, German and English, and on the iPhone XR in Dutch (the lyric page and the dialog after a wrong join code).**

## What was built

- `scripts/ios-strings.py` writes `ios/Zangbundel/Localizable.xcstrings` (34 keys) and `InfoPlist.xcstrings` (the sentence of the system's Bluetooth question) in English, Dutch and German: 25 keys from `android/app/src/main/res/values*/strings.xml`, listed in `ios/strings/android-keys.txt`, and 9 iOS-only keys from `ios/strings/values*/strings.xml`, one of which, the Bluetooth sentence, is written to both catalogs so that the first screen and the system's question cannot drift apart. Android's `%1$s` and `%d` become `%1$@` and `%lld`; white space is collapsed as Android does.
- What the script refuses, so that nothing is converted wrongly in silence: markup inside a text, an unescaped quote, a `%` that is no placeholder, numbered and unnumbered placeholders in one text, a plural without `other` or a plural in one language only, a language folder with a region, a language the Xcode project does not know, and a base Bluetooth sentence in the project that differs from the English text.
- `ios/Zangbundel/Strings.swift` has `L("key", arguments…)`; `SingerView.swift` asks for every text of the singer's screens by key; the debug menu and the two debug screens keep their English.
- The Xcode project knows `nl` and `de`; the base sentence of the Bluetooth question is English.
- `scripts/check-translation.py` reads the iOS-only texts for a language that has its folder under `ios/strings/`.
- CI runs `python3 scripts/ios-strings.py --check`.

## Checked

| What | How | Result |
|---|---|---|
| The catalogs are in step | `python3 scripts/ios-strings.py --check` | PASS, `de, en, nl; 35 keys` |
| The check turns red | Eight seeded faults, each put back afterwards: a changed Dutch text; a key removed from the Dutch iOS file; a key in a Swift file that no string file has; mixed placeholders; markup; a bad `\u` escape; German taken out of the project's known regions; the project's base Bluetooth sentence changed | Exit 1 each time, naming what is wrong. A value broken over two lines is collapsed and passes, as on Android |
| The translations hold the rules | `python3 scripts/check-translation.py all`; `python3 scripts/test-check-translation.py` | PASS; every seeded mistake of that test still caught, with one added for a missing iOS-only text. French and Italian, under review for Android, are not asked for iOS texts |
| The app carries three languages | `xcodebuild` for a device; `plutil -p` on the built app's `nl.lproj`, `en.lproj`, `de.lproj` | `Localizable.strings` and `InfoPlist.strings` in each, with the texts of that language (for example `code_title`: "Meedoen met %1$@", "Join %1$@", "%1$@ beitreten") |
| On screen, Dutch | iPhone 17 simulator, started with `-AppleLanguages "(nl)"`: the first screen and *Je naam* | The texts of these two screens as they were before the change |
| On screen, German | The same with `(de)`: the first screen | German: *Dein Name*, the Bluetooth explanation, *Lagerfeuer suchen* |
| On screen, English | The same with `(en)`: the first screen's buttons and, after *Find campfires*, the text for a phone without Bluetooth (the simulator has none) | English: *Your name*, "This phone has no Bluetooth that Zangbundel can use." |

## On the iPhone XR, in Dutch (the same day, about 14:53)

The build of `288f6ed`, installed from the Mac and started with `-AppleLanguages "(nl)" -singer auto`; the S23 led an open campfire with 0.5.5 from Play. The console: Bluetooth on, the campfire found, joined without a code, `connected`, the song's title, 10 items on the page, 6 documents delivered, 0 repairs. **The owner looked at the lyric page and found it right** ("Looks right"): the campfire's name with *verbonden*, *Verlaten*, the song with its headings, in Dutch. The Mac cannot see the iPhone's screen, so what was on it is the owner's word.

A second campfire, with a join code: the app, started with a wrong code, was refused (`wrong_code`, nothing on the page). **The owner saw the dialog in Dutch, typed the right code into it by hand, and was in** ("Dialog right, I am in"). That is the first time a person has used that dialog; its title, sentence, field and buttons are the Android app's texts.

## Not done

- On the iPhone: the dialog that asks for a code before the first try (the app was started with a wrong code, so the refusal dialog was the one shown), and *Je naam*; German and English there; VoiceOver and a large text size. *Seen on 2026-12-03, except VoiceOver and a large text size: `design/test-results/2026-12-03-ios-end-and-list.md`.*
- A phone in a fourth language, which gets English, where it got Dutch before.
- **The German of the nine iOS-only texts is the session's own** and has not been read by a German speaker (guiDesign D-80 asks for that before a language ships; German itself is approved, these nine texts are not).
- **Four Dutch texts differ from what the screens said before**, all to match the Android app: the status of an ended campfire is *beëindigd* (was *het kampvuur is afgelopen*); the line on an empty page is *Het kampvuur is afgelopen* without its full stop; and *toestel* is *telefoon* in two places (no Bluetooth; removing the name).
- The iPhone's words for a refused singer differ from Android's in two places that were kept as they were: *deelnamecode nodig* and *de leider liet je niet toe* are iOS-only, where Android shows a dialog.
- `./gradlew check` was not run: nothing under `android/` changed.
- Reviewed with `/review-changes` (two independent readers): the converter was not refuted for the 34 texts in use and was refuted in general on white space, `%%` and mixed placeholders, which are handled or refused since; the plural form is as the string catalog format has it, to the reader's knowledge, and no plural is in use to prove it in a build.

## Later the same day: the sentence that the app must stay open (FR-GATH-24, guiDesign D-89)

With FRD v0.28 the iOS singer has three requirements of its own. FR-GEN-10 was met already (one permission, explained first). FR-BLE-19 is supported, not proven by its own test: in the run on the XR above 6 documents arrived with 0 repairs, and the probe of 2026-11-29 counted about nine in ten frames; test plan D-11 (a) is not run. For FR-GATH-24 the first screen got a second sentence, the iOS-only text `ios_stay_open`, in Dutch, English and German: keep the app open; when it is left or the phone is locked no lyrics come in; opened again it catches up by itself. The catalogs are regenerated (35 texts and the Bluetooth sentence for the system's question; 10 of them iOS-only), `python3 scripts/ios-strings.py --check` and `python3 scripts/check-translation.py all` pass, and the app builds for the simulator and for a device.

Seen in the simulator in Dutch: the first screen shows the Bluetooth sentence, then the new sentence, then *Kampvuren zoeken*, all within the screen.

**Not done:** the sentence on the iPhone itself and in German and English on a screen; and what the sentence promises: test plan D-11 (the app left and the phone locked during a campfire, and the song shown after the return) is defined and **not yet run**, so "it catches up by itself" rests on the engine's rules for a singer that was out of reach, not on a run with an iPhone. The German sentence is the session's own, like the other iOS-only German texts.

