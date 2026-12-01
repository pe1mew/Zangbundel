# iOS runbook

Draft, 2026-11-29. How Zangbundel gets onto iPhones: the Apple account, signing, TestFlight and the App Store. It is the iOS counterpart of `docs/RUNBOOK.md`. Building and running on the Mac is in `ios/README.md`; how the app is put together is architecture A-27 to A-29.

Scope (the owner's decision of 2026-12-01, architecture A-34): the iOS app only sings; it does not lead and has no libraries. What goes to Apple is a singer's app.

Status: no Apple Developer Program enrolment. The app runs on the owner's iPhone XR from Xcode with a free Apple ID (the owner's decision 5 of `design/proposals/2026-11-28-ios-preparation.md`). Nothing has been uploaded to Apple. **Prices, review times and the exact wording of Apple's forms below are from memory and must be checked on Apple's pages at the time; they change.**

## Principles

- **What cannot be undone is decided here first.** The bundle identifier is permanent once an app record exists in App Store Connect; so is the choice between an individual and an organisation account for the name shown as seller.
- **Signing material never enters the repository.** Certificates and keys live in the Mac's keychain and in the Apple account; the team identifier is in `ios/Local.xcconfig`, which git ignores. Do not commit provisioning profiles, `.p12` files or App Store Connect API keys.
- **iOS builds and signing happen on the Mac** (architecture A-27); Android signing stays on the Windows PC.
- **The listing describes the app that exists, and says what the Play listing says.** The privacy answers must match the Play Data safety form and `docs/privacy-policy.md`: nothing collected.
- **Users are under 18.** Re-run `design/security-privacy-assessment.md` before each release, as for Android.

## Decisions

| Decision | Value | Status |
|---|---|---|
| Bundle identifier | `nl.pe1mew.zangbundel.app`; debug builds `nl.pe1mew.zangbundel.app.debug` | Set in the project (A-29). Permanent with the first app record: **the owner confirms before Step 3.** |
| Minimum iOS | 17 | Decided (A-27). |
| Devices | iPhone | Set in the project (A-29). iPad: not decided. |
| Account type | Individual or organisation | **Open.** An individual account shows the owner's name as seller; an organisation account shows the organisation's and needs a D-U-N-S number. |
| Price | Free, no in-app purchases, no ads | As on Play (RUNBOOK Decisions). |
| App name | Zangbundel | To be checked for availability when the record is made. |
| Primary language | Dutch, English as second | As on Play. |
| Category | Music | As on Play. |

## Step 1 – Running on your own iPhone (now)

Works with a free Apple ID; see `ios/README.md`. Limits: a build runs seven days, at most a few devices, no TestFlight, and no universal link from the camera (that needs a team identifier Apple vouches for).

## Step 2 – Apple Developer Program

**When (decided 2026-12-01, decision 6 of `design/proposals/2026-11-29-ios-specification.md`):** not yet. Enrol when the first of these is due: the app goes to a tester other than the owner (TestFlight), or the join link from the camera is built (it needs an associated domain, which the free team does not have). Until then: the free Apple ID, builds that last seven days, the owner's own iPhone.

Needed for TestFlight, the App Store and the join link from the camera. Not needed for the radio probe or the first singer.

1. Enrol at developer.apple.com with the Apple ID that is to own the app. A yearly fee applies (99 USD at the time of writing; check).
2. Choose individual or organisation (Decisions). Changing later is possible but slow.
3. After enrolment the team identifier changes from the personal team's to the paid team's: update `ios/Local.xcconfig`. The debug identifier claimed by the personal team is not affected.

## Step 3 – The app record

1. In the developer account, register the bundle identifier `nl.pe1mew.zangbundel.app` (Xcode can do it at the first signed release build).
2. In App Store Connect, create the app with that identifier. **From here the identifier is fixed.**
3. Before the first release build: take the conformance corpus out of the app bundle (architecture A-29) and check that the debug-only screens are not in it.

## Step 4 – What Apple asks about the app

| Form | Answer to prepare |
|---|---|
| Privacy labels | "Data not collected", if the app then still collects nothing; check against `docs/privacy-policy.md` and the Play Data safety form at that moment. |
| Privacy policy URL | The page under `docs/privacy/`, with an iOS paragraph added. |
| Age rating | Fill in the questionnaire from what the app shows: lyrics come from the leader's phone during a campfire, so the app itself contains none (the iOS app has no libraries, architecture A-34). The under-18 audience is a reason to be exact, not a reason to choose the Kids category, which brings extra rules. **Open: the owner decides with the questionnaire at hand.** |
| Encryption (export compliance) | The app signs and seals with libsodium-style cryptography (ble-protocol 8.4). Apple asks whether the app uses encryption beyond what the system provides; the answer and whether an exemption applies must be worked out from Apple's questions at the time. **Open.** |
| Bluetooth usage text | The sentence of `NSBluetoothAlwaysUsageDescription`, in Dutch and English, per assessment SP-46: what Bluetooth is for, that nothing is located or collected. |
| Review notes | The app needs two phones to show anything. Explain that, and give the reviewer a way to see lyrics alone (a video, or a demonstration mode that shows a sample page; the iOS app has no libraries to load); reviews fail on apps the reviewer cannot exercise. |

## Step 5 – TestFlight

1. Archive in Xcode with the release configuration and upload.
2. Internal testers (members of the team) get the build without review. External testers, such as the scouting group, need a first review by Apple and then install through the TestFlight app with a link. Testers need internet for this (FRD constraint 11).
3. The field-test consent text of `design/test-plan.md` applies to iOS testers too.

## Step 6 – The join link from the camera

The join QR code opens the app when `pe1mew.github.io` serves `/.well-known/apple-app-site-association` naming `<team identifier>.nl.pe1mew.zangbundel.app`, beside `assetlinks.json` (`docs/app-links/`), and the app has the Associated Domains capability. The file contains the team identifier, which is public by design once the app is published. The join data must still never reach a server (FR-GATH-22).

## Step 7 – Release

Not written yet: versions and build numbers in step with Android, the release checks of the test plan for iOS, the store texts from `docs/store-listing/`, screenshots from a real iPhone.

## Open

- Account type, age rating, export compliance (above).
- Whether the iOS version number follows the Android one.
- iPad.
- F-Droid has no iOS counterpart; the source and the free-software rule are the same.
