# Zangbundel

Zangbundel ("songbook" in Dutch) is a mobile songbook app for singing together around a campfire, for example at scouting events. One phone is the **leader** (*kampvuurleider*): it starts a campfire, advertises a Bluetooth Low Energy beacon and broadcasts the lyrics of the current song to every **singer** (*zanger*) phone around the fire. No internet, Wi-Fi, hotspot or pairing is involved. Lyrics come from external, git-hosted song libraries, so copyright and licences are managed outside the app.

<p>
<a href="https://apps.apple.com/app/zangbundel/id6843350688"><img alt="Download on the App Store" src="https://developer.apple.com/assets/elements/badges/download-on-the-app-store.svg" width="162" align="middle"></a>
<a href="https://play.google.com/store/apps/details?id=nl.pe1mew.zangbundel.app"><img alt="Get it on Google Play" src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" width="208" align="middle"></a>
<a href="https://f-droid.org/packages/nl.pe1mew.zangbundel.app/"><img alt="Get it on F-Droid" src="https://f-droid.org/badge/get-it-on.png" width="208" align="middle"></a>
</p>

Free, without ads, accounts or tracking. A campfire needs one Android phone to lead it; singers can use Android phones or iPhones. The signed Android APK is also on [GitHub Releases](https://github.com/pe1mew/Zangbundel/releases/latest).

## Status (24 December 2026)

**Phase 1 is on Google Play and F-Droid for Android and on the App Store for the iPhone, which can only sing.** New versions are tested first: see [Test new versions](#test-new-versions).

- **A campfire needs an Android phone.** Only the Android app can lead: start a campfire and broadcast the lyrics. The iPhone app can only join a campfire as a singer, because iOS lets an app advertise only a name and service identifiers, not the data a leader broadcasts. A computer cannot lead either: a browser cannot advertise at all, and a Mac has the iPhone's limit ([architecture](design/architecture.md) A-34, A-37). So every campfire needs one Android phone (Android 8 or later) as its leader; the singers can use Android phones or iPhones.
- **Android:** version 0.7.0 (11 December 2026) is on [Google Play](https://play.google.com/store/apps/details?id=nl.pe1mew.zangbundel.app) for everyone, in all countries, since 13 December 2026, after a closed test of more than 14 days with at least 12 testers. Adults can keep testing new versions before they reach production: see [Test new versions](#test-new-versions).
- The release checks G-01 to G-10 cover permissions, backups, network use, logs, dependencies, reproducible builds, signing, fuzzing and the security and privacy assessment. For 0.7.0 they pass, except G-04, the packet capture during an import, which is not yet run ([release checks](design/test-results/2026-12-11-release-checks-0.7.0.md)). Fuzzing for 0.5.0 and 0.5.1 found two ways a crafted song or library file could close the app; 0.5.1 fixes both, and every parser whose code changed has since been fuzzed for an hour without a finding. 0.5.2 fixes a singer seeing the lyrics after a wrong join code; a singer who leaves can still stay counted by the leader now and then ([test record](design/test-results/2026-11-28-join-code.md)). 0.5.3 fixes a campfire started within a minute of the last one, which lost its broadcast, and is the first release whose core is shared with the iOS app; all sixteen fuzz targets ran an hour each without a finding. 0.5.4 fixes singers after a mistyped join code and after Bluetooth is switched off and on. 0.5.5 is the same app under a new version number, because testers could not update to 0.5.4 from Play. 0.5.6 brings a leader back on the air by itself after Bluetooth is switched off and on, takes an ended campfire off the list within a second, and lets a campfire end for the singers only on the leader's signed message. 0.5.7 tells a leader in plain words, in a dialog, when a campfire cannot start because the phone's Bluetooth advertising is taken by another app or the phone itself. 0.5.8 centres the line at the top of a singer's lyrics. 0.5.9 changes nothing in the Android app; it gives the Android and iPhone apps the same version number. 0.6.0 draws the lock beside a campfire that asks for a code in the app's own colour. 0.7.0 keeps a campfire's name to 15 letters so singers see all of it, gives most screens a back button, says why a campfire cannot start yet, and says in the notification when a campfire has ended.
- The signed APK of 0.7.0 (11 December 2026) is on [GitHub Releases](https://github.com/pe1mew/Zangbundel/releases/tag/v0.7.0), built byte for byte as CI builds it. [F-Droid](https://f-droid.org/packages/nl.pe1mew.zangbundel.app/) has it since 23 December 2026: F-Droid builds the app from this source, finds the same bytes, and serves this same signed APK. New versions reach F-Droid later than Google Play, because F-Droid builds in batches.
- Still to do: field tests on real phones around a real fire (range, group size, battery, recovery).
- **iPhone:** version 0.7.0 of the iPhone app, built on the same core as the Android app, is on the [App Store](https://apps.apple.com/app/zangbundel/id6843350688) since 12 December 2026 (the first version since 6 December), free (not in France or mainland China). Since a campfire needs an Android phone to lead, the iPhone app is of use only together with the Android app. It is a singer only: it finds an Android leader's campfire nearby, joins it from the list, with a join code or by the leader's QR code through the camera, and shows the lyrics in night or day theme, at five text sizes, following the leader. It looks and works as the Android app, lets the singer choose its language in Settings (*Instellingen*), and has a check for a new version on About (*Over*). That check is its one connection to the internet, made only when tapped, to GitHub. It has no song libraries, songbook or setlists, and keeps nothing but the singer's name, the lyric page's look and the chosen language. The iPhone's release checks for 0.7.0 are in the same [record](design/test-results/2026-12-11-release-checks-0.7.0.md) as Android's; those for 0.6.0, among them the network check on a phone (the App Privacy Report lists only `api.github.com`), in [their own](design/test-results/2026-12-07-release-checks-0.6.0.md).

The [changelog](changelog.md) lists what changed and when.

## Test new versions

Every new version goes to testers before it reaches the stores. Adults (18+) can help, on Android, on an iPhone, or both.

**Android** (Android 8 or later), through Google Play's closed test:

1. Join the Google group [Zangbundel testers](https://groups.google.com/g/zangbundel-testers) with your phone's Google account. The group's manager sees your e-mail address and uses it only for the test.
2. With the same account, open the test link <https://play.google.com/apps/testing/nl.pe1mew.zangbundel.app> and tap **Become a tester**.
3. Install or update Zangbundel from the Play Store. From then on, Play gives you each test version before everyone else gets it. To stop, use the same test link and leave the test.

**iPhone**, through Apple's TestFlight:

1. Install Apple's [TestFlight](https://apps.apple.com/app/testflight/id899247664) app.
2. On the iPhone, open the public link <https://testflight.apple.com/join/4rVz3E5Y> and accept the invitation; TestFlight shows what the test is about and what it keeps before you install.
3. TestFlight installs the test version over the App Store version and offers each next one. The link has room for 30 testers; when it is full, TestFlight says so.

The wiki page [Testing](https://github.com/pe1mew/Zangbundel/wiki/Testing) ([Testen](https://github.com/pe1mew/Zangbundel/wiki/Testen) in Dutch) explains what to test and how to report what you find. A campfire needs a second phone, your own or another tester's, and always one Android phone to lead it.

## What the app does

Phase 1, the songbook over BLE:

- **Libraries.** Install song libraries from their release archives when online, update them by hand or with a daily check on Wi-Fi, and browse and search them offline, swiping from song to song. A library file received in a chat or downloaded opens with Share → Zangbundel. Libraries made with the library manager can be signed, and the app shows who signed them; their tags appear in the songbook under the library's own names, in your language. The default library is [Zangbundel-bibliotheek](https://github.com/pe1mew/Zangbundel-bibliotheek).
- **Setlists.** Prepare a setlist from the songbook or import one; change it during the campfire.
- **Leading.** Start a campfire that is open to everyone nearby, needs a four-digit join code, or can only be joined through its QR code. Push a song and every singer sees it; the songs of the setlist are broadcast ahead, so a push usually only switches the song.
- **Singing.** Join from the list of campfires nearby, with a join code, or by scanning the leader's QR code with the camera app. Read in night or day theme, at five text sizes, fitted to the screen width if wanted, and follow the leader from song to song.
- **Trust.** Every campfire shows two words made from its key; leader and singers compare them aloud.
- **Afterwards.** Received lyrics are deleted when the campfire ends; the list of titles sung stays as a memory. A leader can opt in to anonymous campfire statistics that never leave the phone unless shared by hand.
- **Around it.** Resume after a crash, the app shared to a nearby phone without internet, a check for a new version of the app on the About screen, Dutch, English and German.

All of the above is the Android app. The iPhone app only sings: it joins from the list, with a join code or by the QR code, shows the lyrics and follows the leader, and has the language choice and the check for a new version. A campfire always needs an Android phone to lead it.

Phase 2 adds song requests, likes, delegates and karaoke (timed lyric highlighting). Phase 3 adds chords and notation for instrument players.

The user manual is on the wiki, in [Dutch](https://github.com/pe1mew/Zangbundel/wiki/Handleiding) and [English](https://github.com/pe1mew/Zangbundel/wiki/Manual). The privacy policy is at [pe1mew.github.io/Zangbundel/privacy](https://pe1mew.github.io/Zangbundel/privacy/).

## Checking a copy of the app

Copies of the Android app on Google Play, F-Droid and GitHub Releases are all signed with one key. A copy shared from phone to phone is too. The app's About screen shows the short fingerprint of that key; a genuine copy shows:

`57:86:7B:…:9B:10`

The full SHA-256 is `57:86:7B:3F:C1:4D:1F:35:F6:38:40:A8:41:BB:05:F6:DD:FD:A9:C3:6D:C0:58:29:5F:87:F5:46:A2:C8:9B:10`. If a copy shows anything else, uninstall it and install from a store.

The iPhone app comes only from the App Store (or TestFlight while testing), which Apple signs; there is no copy to check.

## Repository structure

```
design/                       the specification: requirements, protocol, song format, GUI, architecture, tests
  test-results/               one file per test run
  proposals/                  dated change proposals for the owner's approval
android/                      the Android app: Gradle project with core, platform and app modules; the shared core for the iPhone too
ios/                          the iPhone app: Xcode project in Swift on the shared Kotlin core (a singer only)
docs/                         Play, App Store and F-Droid runbooks, privacy policy, store listings, the GitHub Pages join page
fastlane/metadata/android/    store texts and graphics for F-Droid, generated from docs/store-listing/
wiki/                         sources of the GitHub wiki (the user manual)
scripts/                      design consistency check, translation check, fuzzing, store metadata, F-Droid container build
memory/                       working memory for AI coding agents (index, gotcha log, session records)
CLAUDE.md                     orientation file for AI coding agents
```

## The documents

| Document | Read it when |
|---|---|
| [design/functional-requirements.md](design/functional-requirements.md) | You want to know what is required, in which phase, and what is still open. Requirements are numbered (`FR-AREA-nn`) and never renumbered. |
| [design/ble-protocol.md](design/ble-protocol.md) | You work on anything that goes over the air: beacon, broadcast carousel, GATT service, payloads, security. |
| [design/song-format.md](design/song-format.md) | You write or maintain a song library or a setlist, or touch the content hash the protocol matches songs by. |
| [design/guiDesign.md](design/guiDesign.md) | You change a screen, a control, a theme or what a leader or singer sees. Decisions are numbered `D-nn`. |
| [design/architecture.md](design/architecture.md) | You write app code: toolkit, modules, storage, dependencies, build and tests. |
| [design/test-plan.md](design/test-plan.md) | You write tests, prepare a release, or want to help with a field test: what is tested, how, and what counts as a pass. |
| [design/security-privacy-assessment.md](design/security-privacy-assessment.md) | You touch personal data, a permission, the network or bytes received over the air. The users are under 18. |
| [docs/RUNBOOK.md](docs/RUNBOOK.md), [docs/FDROID-RUNBOOK.md](docs/FDROID-RUNBOOK.md) | You release the app on Google Play or F-Droid. |

Dependency order: requirements → protocol → song format → GUI design. Change upstream first.

## Getting started

To build the app you need JDK 17 and an Android SDK with platform 36; the app runs on Android 8.0 (API 26) and later. From `android/`:

```bash
./gradlew check
```

runs the unit tests of every module and lint, and `./gradlew assembleDebug` builds a debug APK; `android/README.md` has the rest. Other checks, from the repository root:

```bash
bash scripts/check-design.sh
```

verifies the design documents: requirement IDs unique, every cited ID defined, section references resolved, dependency versions in step. `bash scripts/fuzz.sh` fuzzes the parsers, and `bash scripts/fdroid-container-test.sh` builds the app as F-Droid does (Docker needed).

The iPhone app is built on a Mac with Xcode and the same JDK and Android SDK, since Xcode has Gradle build the shared core first; `ios/README.md` says how, and `docs/IOS-RUNBOOK.md` covers signing and the App Store.

If you use an AI coding agent, `CLAUDE.md` is its entry point; it follows the [agent-ready-projects](https://github.com/ducroq/agent-ready-projects) layout.

## Song libraries

This repository contains no lyrics and will not accept any. Songs live in separate library repositories in the format defined by `design/song-format.md`, each with its own licence metadata, which the app shows to users. If you want to contribute songs, contribute to a library, such as [Zangbundel-bibliotheek](https://github.com/pe1mew/Zangbundel-bibliotheek), not here.

## Contributing

See [contributing.md](contributing.md) and the [Code of Conduct](code_of_conduct.md). Translators and reviewers of the Dutch, English and German texts start with [docs/TRANSLATING.md](docs/TRANSLATING.md). The most useful help right now is testing: adults with an Android phone or an iPhone who [test new versions](#test-new-versions) or join a field test, and reports of problems through [GitHub issues](https://github.com/pe1mew/Zangbundel/issues) or zangbundel@rfsee.nl.

## License

See [license.md](license.md) for details.

The code in this repository is licensed under the Apache License 2.0 (see [LICENSE](LICENSE) and [NOTICE](NOTICE)), and the app's graphics (icon, store graphics, background photograph) under CC BY-SA 4.0, so the app can be distributed as free software, including through F-Droid. The documentation and other non-code content are licensed under a Creative Commons Attribution-NonCommercial 4.0 International License (http://creativecommons.org/licenses/by-nc/4.0/) by Remko Welling, PE1MEW (https://github.com/pe1mew).

<a rel="license" href="http://creativecommons.org/licenses/by-nc/4.0/"><img alt="Creative Commons License" style="border-width:0" src="https://i.creativecommons.org/l/by-nc/4.0/88x31.png" /></a><br />This work is licensed under a <a rel="license" href="http://creativecommons.org/licenses/by-nc/4.0/">Creative Commons Attribution-NonCommercial 4.0 International License</a>.

Google Play and the Google Play logo are trademarks of Google LLC. Apple, the Apple logo and iPhone are trademarks of Apple Inc., registered in the U.S. and other countries; App Store is a service mark of Apple Inc.

## Disclaimer

This project is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
