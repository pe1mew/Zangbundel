# iOS runbook

Draft, 2026-11-29; updated 2026-12-05 with the owner's decisions and the submission checklist. How Zangbundel gets onto iPhones: the Apple account, signing, TestFlight and the App Store. It is the iOS counterpart of `docs/RUNBOOK.md`. Building and running on the Mac is in `ios/README.md`; how the app is put together is architecture A-27 to A-29.

Scope (the owner's decision of 2026-12-01, architecture A-34): the iOS app only sings; it does not lead and has no libraries. What goes to Apple is a singer's app.

Status (2026-12-08): **iPhone 0.6.0 (2026120701) approved by App Review and on the App Store**, released automatically 2026-12-08 14:11 UTC (Apple's lookup API); Apple's mail: "Review of your submission has been completed. It is now eligible for distribution.", submitted 2026-12-07 10:59 PST. Uploaded from the Mac with `xcodebuild -exportArchive`, destination `upload`, `manageAppVersionAndBuildNumber` false (release checks `design/test-results/2026-12-07-release-checks-0.6.0.md`). The same build passed Beta App Review and is in *Testing* for the external TestFlight group *Scouting* and the internal group *Intern* (seen 2026-12-08). *Before (2026-12-06):* **iPhone 0.5.9 (2026120502) approved by App Review and on the App Store** (https://apps.apple.com/app/zangbundel/id6843350688; Apple's mail: "Review of your submission has been completed. It is now eligible for distribution.", submitted 02:25 PST). *Before:* submitted to App Review by the owner, *Waiting for Review*. Release: *Automatically release this version*, Apple's default, kept by the owner's choice of 2026-12-06 ("Keep automatic"), so an approved build goes live at once. Every item of the checklist below that the release gate needs is done; open are external TestFlight testers and their consent text, and the camera link (optional). *Before (2026-12-05):* the owner has a paid Apple Developer Program account ready; the app still runs on the owner's iPhone XR from Xcode with the free Apple ID's team until `ios/Local.xcconfig` names the paid team. Nothing has been uploaded to Apple. What is left before submission is the checklist below. **Prices, review times and the exact wording of Apple's forms below are from memory and must be checked on Apple's pages at the time; they change.**

## Principles

- **What cannot be undone is decided here first.** The bundle identifier is permanent once an app record exists in App Store Connect; so is the choice between an individual and an organisation account for the name shown as seller.
- **Signing material never enters the repository.** Certificates and keys live in the Mac's keychain and in the Apple account; the team identifier is in `ios/Local.xcconfig`, which git ignores. Do not commit provisioning profiles, `.p12` files or App Store Connect API keys.
- **iOS builds and signing happen on the Mac** (architecture A-27); Android signing stays on the Windows PC.
- **The listing describes the app that exists, and says what the Play listing says.** The privacy answers must match the Play Data safety form and `docs/privacy-policy.md`: nothing collected.
- **Users are under 18.** Re-run `design/security-privacy-assessment.md` before each release, as for Android.

## Decisions

| Decision | Value | Status |
|---|---|---|
| Bundle identifier | `nl.pe1mew.zangbundel.app`; debug builds `nl.pe1mew.zangbundel.app.debug` | Set in the project (A-29). **Accepted by the owner 2026-12-05**; permanent with the first app record. |
| Minimum iOS | 17 | Decided (A-27). |
| Devices | iPhone only | Set in the project (A-29). **Decided by the owner 2026-12-05:** no iPad. |
| Account type | Individual | **Enrolled, paid, 2026-12-05, as an individual** (developer.apple.com, Membership details: "Enrolled as Individual", read 2026-12-05). The seller on the App Store is the owner's own name, Remko Welling, as App Store Connect's Business page names the legal entity; an organisation account would need a D-U-N-S number and would show an organisation's name instead. Not a trader under the EU Digital Services Act (checklist). |
| Price | Free, no in-app purchases, no ads | As on Play (RUNBOOK Decisions). |
| App name | Zangbundel | To be checked for availability when the record is made. |
| Version | The Android app's: `MARKETING_VERSION` from `versionName`, the build number from `versionCode` | **Decided by the owner 2026-12-05.** `scripts/ios-assets.py` writes `ios/Version.xcconfig` from `android/app/build.gradle.kts`; its `--check` in CI fails when they differ. |
| Primary language | Dutch, English as second | As on Play. |
| Category | Music | As on Play. |
| App review | The reviewer needs an Android phone running the app as leader | **Decided by the owner 2026-12-05.** No demonstration mode in the iOS app: the review notes explain that an iPhone only sings and that a second phone with the Android app leads, installed from the APK of the latest GitHub release (Play is closed testing, so a reviewer cannot install from there). |

## Checklist before submission

Kept up to date as items are done: `[x]` done, with the date or the commit; `[ ]` open. **Apple's prices, forms and rules change; check each against Apple's pages when doing it.**

**Decisions**
- [x] Paid Apple Developer Program account (the owner, 2026-12-05).
- [x] Bundle identifier `nl.pe1mew.zangbundel.app` accepted (the owner, 2026-12-05).
- [x] iPhone only, no iPad (the owner, 2026-12-05).
- [x] App review with an Android phone as leader, no demonstration mode (the owner, 2026-12-05).
- [x] The iOS version follows Android's: 0.5.8, build 2026120501, generated into `ios/Version.xcconfig` (the owner, 2026-12-05). So an iPhone build Apple rejects is re-uploaded with a new build number only after an Android `versionCode` bump.
- [x] The account type recorded in Decisions (2026-12-05): individual, seller name Remko Welling.

**Signing**
- [x] `ios/Local.xcconfig` names the paid team (the owner, 2026-12-05; git-ignored, never in a tracked file). Xcode → Settings → Apple Accounts lists the account with one team under the owner's name, role Admin.
- [x] The bundle identifier registered in the developer account (with the app record, 2026-12-05).

**In the app**
- [x] App icon, launch screen and welcome screen (guiDesign D-90).
- [x] The Bluetooth question's text in Dutch, English and German (`InfoPlist.xcstrings`, SP-46).
- [x] *Over* with the version, and the privacy screen *Je gegevens* reachable before the Bluetooth question (FR-GEN-07, FR-GEN-08; guiDesign v0.88).
- [x] Debug-only parts (the *Test* menu, the radio probe, the test flags) inside `#if DEBUG`.
- [x] The conformance corpus not in the release bundle: an unsigned Release build (2026-12-05, 8.9 MB) holds no corpus file and no debug Swift view (0 symbols of `RadioProbe` or `ConformanceView`); the shared core's conformance classes are linked in, as code without data. Check once more in the first signed archive.
- [x] Privacy manifest `ios/Zangbundel/PrivacyInfo.xcprivacy` (2026-12-05): no tracking, no data collected; one required-reason category found with `nm -u` on the app binary, file metadata (`fstat`, and `FileManager.attributesOfItem` in a debug check), reason C617.1 (files inside the app's container). No boot time, disk space, user defaults or keyboard APIs. In the Release build's bundle. Check again when a dependency or the shared core changes.
- [x] Export compliance for build 2026120501 (2026-12-05, answers chosen by the owner): "Standard encryption algorithms instead of, or in addition to, using or accessing the encryption within Apple's operating system" (libsodium's X25519, XSalsa20-Poly1305 and Ed25519, the facts in Step 4; nothing proprietary), and **not distributed in France** (France needs a declaration to ANSSI first; the steps and a draft are in `docs/ANSSI-DECLARATION.md`). The build went from *Missing Compliance* to *Ready to Submit*. France is left out in Pricing and Availability (2026-12-05, checked after a reload: 174 countries or regions available, 1 not, and future countries automatically; China mainland left out too, below). `ITSAppUsesNonExemptEncryption` stays unset in `Info.plist` (the owner, 2026-12-08: "Leave it unset"), so every new build asks the same two questions in App Store Connect. Apple's key documentation (read 2026-12-08): NO means no encryption or only exempt encryption; YES goes with an `ITSEncryptionExportComplianceCode` Apple issues after approving documentation. The key is set to YES with that code once the France declaration is done (`docs/ANSSI-DECLARATION.md`, step 6).
- [x] A release archive (2026-12-05, `xcodebuild archive`, Release): `nl.pe1mew.zangbundel.app` 0.5.8 (2026120501), 5.5 MB, signed for the team in `Local.xcconfig` with the Apple Development identity and the team's wildcard profile; the privacy manifest in it; no corpus file, no `RadioProbe` or `ConformanceView` symbol. Not uploaded. For App Store Connect it is exported again with distribution signing (Xcode Organizer, *Distribute App*), which registers an explicit App ID and profile; check then that the Xcode and iOS SDK are the ones Apple requires for uploads.
- [x] The German texts: **shipped as they are, by the owner's decision of 2026-12-06** ("Ship as they are"). The iOS-only texts in `ios/strings/values-de/` were written by the session and seen in the simulator, not read by a German speaker; the texts shared with Android are those the German reviewer approved in full (guiDesign D-80, 2026-11-03). A reading by a German speaker stays welcome for a later version.

**App Store Connect**
- [x] The app record in App Store Connect (the owner, 2026-12-05). It was first made with the debug identifier `nl.pe1mew.zangbundel.app.debug`, so Xcode's upload tried to create a second record and failed on the name; App Information's Bundle ID was changed to `nl.pe1mew.zangbundel.app` the same day, which App Store Connect allows until the first build. Choose the identifier without `.debug` when making a record.
- [x] Privacy labels: "Data not collected" ("No, we do not collect data from this app"), published by the owner's word on 2026-12-05 and checked after a reload; it agrees with `docs/privacy-policy.md` and the privacy manifest. Update it when what the app sends changes.
- [x] Privacy policy URL `https://pe1mew.github.io/Zangbundel/privacy/` with the item *On an iPhone* in three languages, live (checked 2026-12-05), and entered on App Privacy for Dutch and English (2026-12-05).
- [x] Age rating questionnaire (2026-12-05, answers chosen by the owner, checked after a reload): 13+ in 172 countries or regions (12+ in Vietnam, Brazil and Korea; 12+ on iOS before 26). Capabilities and controls all No (no web, user-generated content, social media, chat, shared location, ads, parental controls, age assurance). Content from the songs in the Zangbundel bibliotheek (of 267 songs, about 12 mention alcohol, 2 tobacco, 8 weapons or war): alcohol, tobacco or drug references *Infrequent*, cartoon or fantasy violence *Infrequent*, guns or other weapons *Infrequent*; everything else None or No; no override. The owner kept 13+ knowing that Screen Time can then block the app for scouts under 13. Not the Kids category. Answer again when the default library changes much.
- [x] Store texts from `docs/store-listing/app-store.md` in App Store Connect (2026-12-05): name, subtitle, promotional text, description and keywords in Dutch and English (English (U.S.) added as a second localization), category Music; checked after a reload. German if wanted.
- [x] Screenshots: made 2026-12-05 on the XR with the debug build and `-storeshots` (no test button), from an open campfire on the S9 with two songs the Zangbundel bibliotheek marks public domain (A ram sam sam, Advocaatje), night look: the first screen, the campfire list, the lyric page, in Dutch and English. The first two of each language are in `docs/store-listing/graphics/ios/`; the lyric page shows lyrics, so by the owner's word (2026-12-05) it stays out of git and was left in the git-ignored `ios/build/store-screenshots/` of the Mac; make it again with the steps here when needed. App Store Connect asks for *iPhone with Dynamic Island (medium display)*, 1179 × 2556 or 1206 × 2622 (2026-12-05); the XR's 828 × 1792 was scaled to 1181 × 2556 and one pixel cut from each side. The simulator cannot be used: it has no Bluetooth. Uploaded by the owner the same day by dragging them from Finder onto the page (the browser pane cannot give the page a file, and App Store Connect blocks loading one from the Mac): three on the Dutch version page, three with English (U.S.) chosen, under *App Previews and Screenshots*; after a reload each shows 3 of 10 in the order first screen, campfire list, lyric page.
- [x] Review notes: drafted in `docs/store-listing/app-store.md` (the step-by-step with an Android leader from the GitHub release APK, no sign-in needed); entered in App Store Connect with *Sign-in required* unticked (2026-12-05); walked on the S9 and the XR the same day (`docs/store-listing/app-store.md` says what was not tried), step 5 corrected to name the "Close" button; App Review's contact details (name, phone, email) filled in 2026-12-05 from the owner's answers, the phone typed by the owner, checked after a reload; the values are kept in App Store Connect only, not here.
- [x] A support URL and the copyright line from `docs/store-listing/app-store.md` (the wiki manual, Dutch and English; "2026 Remko Welling"), in App Store Connect with version 0.5.8 (2026-12-05).
- [x] The content-rights question (2026-12-05, declared at the owner's word, checked after a reload): "Yes, this app has the necessary rights to its third-party content". The app shows lyrics that come from external libraries through the leader's phone and contains none itself, so "No" would be untrue. Apple may ask for proof in review: point to the libraries' own licences.
- [x] The price schedule: free (2026-12-05), $0.00 in every country or region, base United States; the confirmation listed 0.00 for all 175, and after a reload the schedule holds one price from the start with no end. Takes effect at *Ready for Sale*.
- [x] China mainland left out of availability (2026-12-05, the owner's choice; after a reload 173 countries or regions available, 2 not: France and China mainland). App Store Connect asks for a Security Assessment and an AIGC services declaration for distribution there (new apps now, existing apps by 31 January 2027); neither is planned.
- [x] EU trader status under the Digital Services Act: **not a trader** (2026-12-05, the owner's decision; set in Business → Digital Services Act). App Compliance reads "This developer has identified itself as a non-trader for this app" after a reload. No contact details appear on the EU store page; change it if Zangbundel is ever offered for business purposes.

**Testing and release**
- [x] TestFlight with internal testers (no review), then external testers (a first Apple review; testers install through the TestFlight app with internet). *2026-12-05:* the 0.5.8 (2026120501) archive uploaded from Xcode's Organizer by the owner, processed by Apple, and *Ready to Submit* after the encryption answers; no tester group yet. *2026-12-05, later:* the internal group *Intern* created in App Store Connect (automatic distribution on, Apple's default), with the owner as its one tester (*Invited*) and builds 0.5.8 and 0.5.9; 0.5.9 installed through the TestFlight app on the XR the same evening, and D-11 passed with it against an S9 leader, (a), (b) and (c); against an S9 on 0.5.8 (an exception to the gate's same-version leader); the phone's log held no name, campfire name or song title (G-14 in part: no join code in this run) and no network line by the app (G-13 in part: App Privacy Report not yet read); a second run against the S9 on 0.5.9 with a join code passed (a), (b), (c) and G-14 with the code; G-12 passed with a Finder backup of the XR, which held no file of the app, nor its app-switcher pictures (`design/test-results/2026-12-05-ios-d11-testflight-0.5.9.md`). *2026-12-06:* external group *Scouting* created; Test Information filled (a Dutch beta description, feedback email, privacy URL, the beta review contact and the review notes of `docs/store-listing/app-store.md`, no sign-in); build 0.5.9 added and submitted to Beta App Review by the owner (*Waiting for Review*); a public link, open to anyone, limited to 30 testers, joinable once the build is approved. *2026-12-07:* Beta App Review approved 0.5.9 for the group (the owner), so the public link takes testers now, up to 30. The link itself is kept out of this public repository; the owner shares it with the invitation text (Dutch, sent to the owner through the Windows session). *2026-12-08:* build 0.6.0 (2026120701) passed Beta App Review and is *Testing* for *Intern* and *Scouting* (`design/test-results/2026-12-07-release-checks-0.6.0.md`); done.
- [ ] The field-test consent text of `design/test-plan.md` given to iOS testers.
- [x] `design/security-privacy-assessment.md` re-run for the iPhone release (users under 18): v0.52, section 5.3, 2026-12-05, on the 0.5.8 archive and the App Store forms. No new finding. **Open before an external release:** none left: the binding's libsodium accepted as delivered by the owner (2026-12-06, SP-48, as on Android), and the backup checked by G-12 (2026-12-05). The transport's bounds and the Ed25519 edge cases got their tests the same day (v0.53, `AppleTransportBoundsTest`, `AppleCryptoTest`, macOS and the iOS simulator).
- [x] Release checks for iOS: written 2026-12-05 as G-11 to G-20 (`design/test-plan.md` v0.37, section 6.2, and the iPhone release gate in section 9); run the same day on the uploaded 0.5.8 build (`design/test-results/2026-12-05-ios-release-checks-0.5.8.md`): five pass in full, four in part (G-11, G-12, G-13, G-14), G-17 not met. *Since then, on 0.5.9:* G-12 and G-14 pass, G-17 passes, D-11 passes on TestFlight; G-11 passed on 2026-12-06 with the App Store export (`get-task-allow` false, `beta-reports-active`, no other entitlement); G-13 passed on 2026-12-06 with App Privacy Report (no network activity for Zangbundel), so G-11 to G-20 all pass for 0.5.9. *0.5.9 (2026120502), 2026-12-05:* archived from a clean checkout of tag `v0.5.9` and uploaded by the owner; G-13, G-14 (binary), G-16, G-17, G-18 and G-19 pass on it, it is *Ready to Submit* after the same encryption answers as 0.5.8, and the version page says 0.5.9 (`design/test-results/2026-12-05-release-checks-0.5.9.md`).
- [ ] Optional, after enrolment: the join link from the camera (Step 6).

## Step 1 – Running on your own iPhone (now)

Works with a free Apple ID; see `ios/README.md`. Limits: a build runs seven days, at most a few devices, no TestFlight, and no universal link from the camera (that needs a team identifier Apple vouches for).

## Step 2 – Apple Developer Program

**Done (2026-12-05):** the owner has a paid account ready. *Was (decided 2026-12-01, decision 6 of `design/proposals/2026-11-29-ios-specification.md`):* not yet. Enrol when the first of these is due: the app goes to a tester other than the owner (TestFlight), or the join link from the camera is built (it needs an associated domain, which the free team does not have). Until then: the free Apple ID, builds that last seven days, the owner's own iPhone.

Needed for TestFlight, the App Store and the join link from the camera. Not needed for the radio probe or the first singer.

1. ~~Enrol at developer.apple.com with the Apple ID that is to own the app.~~ Done by the owner (2026-12-05). A yearly fee applies.
2. ~~Choose individual or organisation.~~ Done with the enrolment; record the type in Decisions.
3. After enrolment the team identifier changes from the personal team's to the paid team's: update `ios/Local.xcconfig`. The debug identifier claimed by the personal team is not affected.

## Step 3 – The app record

1. In the developer account, register the bundle identifier `nl.pe1mew.zangbundel.app` (Xcode can do it at the first signed release build).
2. In App Store Connect, create the app with that identifier. **From here the identifier is fixed.**
3. Before the first release build: check in the archived app that the conformance corpus is not in it (the Release configuration excludes it with `EXCLUDED_SOURCE_FILE_NAMES = conformance`, architecture A-29) and that the debug-only screens are not.

## Step 4 – What Apple asks about the app

| Form | Answer to prepare |
|---|---|
| Privacy labels | "Data not collected", if the app then still collects nothing; check against `docs/privacy-policy.md` and the Play Data safety form at that moment. |
| Privacy policy URL | The page under `docs/privacy/`, with an iOS paragraph added. |
| Age rating | Fill in the questionnaire from what the app shows: lyrics come from the leader's phone during a campfire, so the app itself contains none (the iOS app has no libraries, architecture A-34). The under-18 audience is a reason to be exact, not a reason to choose the Kids category, which brings extra rules. **Open: the owner decides with the questionnaire at hand.** |
| Encryption (export compliance) | **Answered 2026-12-05** (checklist above): standard algorithms, not in France. **The facts, from the code (2026-12-05):** the iPhone uses libsodium, linked into the app, not Apple's own encryption. (1) It **verifies** the leader's Ed25519 signatures on the state and the documents (authentication and integrity; `AppleCrypto.verify`). (2) It **encrypts** the whole Join (the join code, the singer's name, a random singer id, a temporary X25519 public key of its own, the protocol version and radio capabilities) and the Leave command to the leader's X25519 key with a libsodium sealed box (X25519, XSalsa20-Poly1305; `AppleCrypto.seal`, ble-protocol 8.4), and it **decrypts** the leader's answer to the Join, sealed to that temporary key (`AppleCrypto.open`); key pairs and random numbers come from libsodium. That is encryption for confidentiality, not only for authentication. Ed25519 signing code is linked in too, though a singer never signs. (3) It hashes with SHA-256 (CommonCrypto). All are published standard algorithms; nothing proprietary. The lyrics are not encrypted. **Open, the owner's:** answer Apple's export questions from these facts, find whether an exemption applies or a yearly self-classification report is due, set `ITSAppUsesNonExemptEncryption` to match, and record the answer here. This is a legal question; check Apple's current questions and, if unsure, ask someone who knows export rules. |
| Bluetooth usage text | The sentence of `NSBluetoothAlwaysUsageDescription`, in Dutch, English and German, per assessment SP-46: what Bluetooth is for, that nothing is located or collected. |
| Review notes | The app needs two phones to show anything. **Decided by the owner 2026-12-05:** the reviewer uses an Android phone with the app as leader; the notes say so step by step (install the APK from the latest GitHub release, https://github.com/pe1mew/Zangbundel/releases/latest, Play being closed testing; start a campfire, push a song, then join from the iPhone). A short video of the two phones may be added; reviews fail on apps the reviewer cannot exercise, so the notes must be exact. |

## Step 5 – TestFlight

1. Archive in Xcode with the release configuration and upload.
2. Internal testers (members of the team) get the build without review. External testers, such as the scouting group, need a first review by Apple and then install through the TestFlight app with a link. Testers need internet for this (FRD constraint 11).
3. The field-test consent text of `design/test-plan.md` applies to iOS testers too.

## Step 6 – The join link from the camera

The join QR code opens the app when `pe1mew.github.io` serves `/.well-known/apple-app-site-association` naming `<team identifier>.nl.pe1mew.zangbundel.app`, beside `assetlinks.json` (`docs/app-links/`), and the app has the Associated Domains capability. The file contains the team identifier, which is public by design once the app is published. The join data must still never reach a server (FR-GATH-22).

## Step 7 – Release

*2026-12-06:* 0.5.9 (2026120502) went to App Review with the gate met: the automated tests, D-11 on TestFlight against a leader of the same version, G-11 to G-20 and G-09 (`design/test-results/2026-12-05-release-checks-0.5.9.md`, `design/test-results/2026-12-05-ios-d11-testflight-0.5.9.md`). In App Store Connect *Add for Review* only adds the version to a draft submission; *Submit for Review* in that draft sends it. When Apple answers: on approval it goes live at once while automatic release is set (with manual release, press *Release This Version*); on rejection, read the message in App Store Connect, fix, upload a new build and submit again.

The version and build number follow Android's (Decisions). Before App Store review or external TestFlight testers, the iPhone release gate of `design/test-plan.md` section 9: the automated tests with the Apple targets, D-11 with the TestFlight build, and the release checks G-11 to G-20 (section 6.2) on the archive of the release commit, recorded in `design/test-results/`.

## Open

- France: ANSSI declaration before the app may be offered there (export compliance, above); the steps and a draft in `docs/ANSSI-DECLARATION.md`.
- F-Droid has no iOS counterpart; the source and the free-software rule are the same.
