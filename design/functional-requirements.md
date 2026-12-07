# Zangbundel – Functional Requirements

| Field | Value |
|---|---|
| Document | Functional Requirements Document (FRD) |
| Project | Zangbundel – campfire songbook app |
| Version | 0.32 (draft) |
| Date | 2026-12-07 |
| Author | Remko Welling |
| Status | Draft for review |

| Version | Date | Change |
|---|---|---|
| 0.1 | 2026-10-18 | First draft. |
| 0.2 | 2026-10-18 | Added: only one gathering within BLE range (FR-GATH-16, 17); delegate role (section 8.4, FR-LEAD-40 to 46). |
| 0.3 | 2026-10-18 | Added: leader-to-singer information by repeated broadcast, connections only for upstream traffic and recovery of missed data (FR-BLE-15, 16). |
| 0.4 | 2026-10-18 | Added: getting the app to participants, QR code with store link and offline sharing of the app (section 8.5, FR-DIST-01 to 09); Appendix A with the distribution options investigated; constraints 11–13; Q11, Q12. |
| 0.5 | 2026-10-18 | Added FR-BLE-17: personal data on the air is end-to-end encrypted to its recipient; broadcasts carry none. Driven by Google Play's Data safety definitions (docs/RUNBOOK.md Step 4). |
| 0.6 | 2026-10-18 | Design principles secure by design and privacy by design, users under 18 (section 2.6). From `design/security-privacy-assessment.md` v0.1: FR-GATH-01, FR-SING-01, FR-DATA-03 amended; FR-GEN-08, FR-GATH-18, FR-DATA-08, NFR-PRIV-02, NFR-SEC-03 to 05 added; Q6 closed. |
| 0.7 | 2026-10-18 | Joining by QR code, unforgeable because it carries the leader's key (FR-GATH-19 to 23); FR-GATH-18 amended; Q13. Assessment SP-04 resolution extended. |
| 0.8 | 2026-10-18 | Q13 resolved: the join link is hosted on GitHub Pages from this repository; App Links verification prepared. No requirement changed. |
| 0.9 | 2026-10-19 | No library download instruction in phase 1 (`design/guiDesign.md` D-66, Q21): FR-LEAD-30 and FR-LEAD-31 withdrawn, FR-LEAD-32 reworded (lyrics always go over BLE to singers that lack them), FR-LIB-12, FR-BLE-06 and FR-LEAD-44 no longer mention the instruction; section 20 updated. Same day: FR-LEAD-40 amended (delegates appointed with a helper code, no singer list; note on FR-GATH-12), Q5 closed (no hand-over in P1; FR-GATH-14 stays a MAY). |
| 0.11 | 2026-10-22 | `design/architecture.md` decided by the owner (v0.2): Q7 resolved (minimum SDK 26, tablets use the phone layouts in P1, A-01, A-02); Q11 resolved for the package (every install is one APK with bundle splits disabled, A-18), its store-update part stays open as architecture Q1. Section 19 marks the architecture document and the assessment's current version as existing. No requirement changed. |
| 0.12 | 2026-10-25 | Open question Q14 on NFR-PERF-01 and FR-BLE-03, from the first two-phone measurements (`design/test-results/2026-10-25-D-05.md`) and the erasure-coding proposal (`design/proposals/2026-10-25-erasure-coding.md`). No requirement changed. |
| 0.13 | 2026-10-25 | FR-SING-05 added at the owner's request: a singer can switch on a bar that shows the reception of the current song and the setlist block by block (green received, white still to come, orange missed); off at every app start, switched on only in the settings, hidden by a tap. |
| 0.14 | 2026-10-26 | Q3 resolved by the owner: the default library of FR-LIB-02 is `github.com/pe1mew/Zangbundel-bibliotheek`, offered on an empty library screen and added only on a tap. No requirement changed. |
| 0.15 | 2026-10-26 | FR-NET-01 and FR-NET-03 widened by the owner: besides libraries, the app may fetch a setlist from an address the user enters (`design/guiDesign.md` D-59, assessment SP-25); the servers it may contact are the ones the user enters or chooses for libraries or setlists, the default library included, with their download servers. Privacy policy and store listing updated to match. |
| 0.16 | 2026-10-26 | Approved by the owner (`design/proposals/2026-10-26-songs-ahead.md`): FR-BLE-18 added, the leader broadcasts the setlist's songs ahead from the start of the gathering and *Nu* only switches; a singer never shows a song before it is pushed. FR-SING-05 amended: the reception view covers every song of the setlist, its switch is kept across starts, and while on it shows itself only while the current song is incomplete or when the singer asks; a tap hides it without switching it off. |
| 0.17 | 2026-10-26 | FR-SING-05 amended at the owner's request: the reception view becomes a hidden feature with no setting; it opens only on a long press on the singer's header strip and never shows by itself. |
| 0.18 | 2026-10-26 | At the owner's decision, requests (with the likes of `design/guiDesign.md` D-32, which are requests), the leader's request list and the delegate role move from phase 1 to phase 2, out of phase 1's mandatory list: FR-REQ-01 to FR-REQ-07, FR-LEAD-10 to FR-LEAD-13 and FR-LEAD-40 to FR-LEAD-46 are re-tagged P2; their key words are unchanged. Section 2.5 updated. |
| 0.19 | 2026-10-27 | FR-DATA-09 added (MAY, P1): opt-in, anonymous campfire statistics on the leader's device, leaving it only as a file the leader shares by hand after seeing its content; the requirement `design/security-privacy-assessment.md` SP-16 asked for when the feature was designed in (`design/guiDesign.md` D-60 to D-62). No other requirement changed. |
| 0.20 | 2026-10-28 | Open questions answered by the design and the build recorded: Q2 closed (singers see only what has been sent, `design/guiDesign.md` D-47), Q4 closed (the ChordPro profile of `design/song-format.md`), Q11 further resolved (one APK from Play, a shared copy installs as an update; Play updating a shared copy still open). FR-LIB-03's note says the format is a ChordPro profile instead of naming it a candidate. No requirement changed in substance. |
| 0.21 | 2026-10-28 | The owner's decisions on open questions: Q9 closed (no override of FR-GATH-16 for an abandoned campfire), Q10 and Q12 deferred to phase 2. Section 19 names `design/guiDesign.md` instead of the planned `design/ui-flows.md` (guiDesign Q5). No requirement changed. |
| 0.22 | 2026-10-28 | FR-LANG-08 added (MAY, P1): further UI languages, each only after review by a fluent speaker; German is the first, under review. Q8 amended accordingly. The owner also confirmed the selection of FR-LANG-03 as `design/guiDesign.md` D-76 designs it and English as the fallback. No other requirement changed. |
| 0.23 | 2026-10-28 | FR-LANG-08 amended by the owner: a language under review MAY also be in a review release on Google Play's internal-testing track, which reaches only the testers named there, so that a reviewer abroad gets it through Play. It is never on another track, on GitHub Releases or on F-Droid. No other requirement changed. On 2026-11-03 the owner recorded the reviewer's approval of German, so German is in every build from the next release. |
| 0.24 | 2026-11-04 | Library packages from the library manager, approved by the owner (`design/proposals/2026-11-04-library-package-id-and-file-type.md`; the manager's FDS draft 0.4, D-29 to D-33). Added: FR-LIB-08 (import the package format, told apart by content), FR-LIB-09 (the package's `libraryId` is its library id; the UUID form is reserved for packages), FR-LIB-18 (SHOULD: a library handed over by another app, installed only after the user confirms). Amended: FR-LIB-05 (for a package the maintainer contact is optional and the format version serves as the minimum app version), FR-LIB-07 (reporting bad songs applies to release archives and snapshots; a package is accepted whole or not at all), FR-LIB-17 (a package records its library id and version). |
| 0.25 | 2026-11-06 | The app update check, decided by the owner on issue #6. Added: FR-GEN-09 (SHOULD: on a tap on About, the app reads its latest release from GitHub, the single source of truth, says which version it has and which was released, and offers the place it was installed from). Amended: FR-NET-01 (network also for that check) and FR-NET-03 (GitHub's API for that check only). Assessment SP-38. |
| 0.26 | 2026-11-06 | Library packages that format 1.1 apps can read, the owner's decision (`design/proposals/2026-11-06-backward-compatible-packages.md`, section 8; the library manager's FDS draft 0.5, D-34 to D-40). Amended: FR-LIB-05 (the maintainer contact is required for a package too), FR-LIB-08 (a package carries a format 1.1 view, read only by older apps and checked against the manifest by new ones; every unsigned library imports with one warning that it is not signed), FR-LIB-09 (the reservation of the UUID form is withdrawn). |
| 0.27 | 2026-12-01 | The owner's decision of 2026-12-01 (architecture A-34): the iOS app only sings; an iPhone does not lead until iOS lets an app broadcast as Android does, and the iOS app has no libraries or anything else a singer does not need. 1.2 and 2.4 say so; **FR-BLE-08 amended**: an Android device in either role, an iOS device as a singer; **FR-GEN-01 amended** to match (every Android installation is leader or singer); 2.2 likewise; 2.4 says which requirements hold on iOS. No requirement added or withdrawn. The other texts proposed for iOS on 2026-11-29 (`design/proposals/2026-11-29-ios-specification.md` section 4: the Bluetooth question, the screen kept on, receiving the broadcast, a constraint) are not in this version and still wait for the owner. |
| 0.28 | 2026-12-02 | Three requirements for the iOS singer, proposed on 2026-11-29 (`design/proposals/2026-11-29-ios-specification.md` section 4) and held until the radio probe and the owner's decision that the iOS app only sings; taken up by the owner on 2026-12-02: **FR-GEN-10** (the Bluetooth permission only, explained first), **FR-GATH-24** (the screen stays on; the singer is told that lyrics stop when the app is left; it catches up on return) and **FR-BLE-19** (an iOS singer receives an Android leader's broadcast). Constraint 14 added. Three differences from the proposed texts. FR-GATH-24 says "tell, before a gathering is joined", not "tell once": telling once would have the app remember that it did, and the iOS app keeps nothing but the singer's name; and it says that FR-DISP-07's switch is not offered on iOS. FR-GEN-10 says "first searches for a gathering" where the proposal had "first joins or starts", since the iOS app starts none and iOS asks at the search; and it rules out the in-app scanner of FR-GATH-23 on iOS. FR-BLE-19's open pass criterion is replaced by what was measured and where it is to be confirmed. Not taken over from the proposal: the requirement for an iPhone that leads, which the decision of 2026-12-01 removed. Section 20 is recomputed from the requirements: it gains the three, and it had missed FR-GEN-09, FR-BLE-18, FR-LANG-08, FR-LIB-08, 09 and 18 and FR-SING-05, and still showed the requests and the delegate requirements in phase 1, which v0.18 moved to phase 2. |
| 0.29 | 2026-12-02 | **FR-BLE-19 amended** (the owner, after device test D-11): the words "without connecting for each song" are dropped. In the test an iPhone made a short repair connection for each song after the first, as an Android singer on the legacy carrier does (ble-protocol 7.6); the requirement is that an iOS singer receives the broadcast as an Android singer does. |
| 0.30 | 2026-12-04 | **FR-DATA-01 amended** (the owner: "lyrics stay readable until leave"): what a gathering sent is deleted when the singer leaves; after the leader ends the gathering, or it is treated as ended, the lyrics on the screen may stay readable until then. FR-DATA-06 follows for a singer's device. guiDesign D-37 and the Android app already did this; the iPhone does since 2026-12-04 (`design/test-results/2026-12-04-ios-phone-run.md`). The privacy policy says so in the same change. |
| 0.31 | 2026-12-04 | **FR-GATH-09 amended** (the owner: "bring FR-GATH-09 in line with what is built"): at the leader's end a singer device stops taking part, shows that the gathering has ended and lets the singer leave with one action, the lyrics readable until then; it no longer says the device leaves by itself. The scenario of section 3 says the same. As built in both apps (guiDesign D-34); the beacon stops once the end has been announced (ble-protocol 10.10). |
| 0.32 | 2026-12-07 | **Section 2.4 amended** (the owner: the iPhone gets the language choice and the update check, as Android; guiDesign D-95, architecture A-38, assessment SP-54): FR-LANG-03 and FR-GEN-09 hold on iOS, and so do FR-NET-01 and FR-NET-03 for the update check, the iPhone's only use of the network. **FR-GEN-09 amended**: the place an update comes from includes the App Store. |
| 0.10 | 2026-10-20 | Q8 closed: no UI languages beyond Dutch and English for now, no right-to-left support; Dutch is primary and English the fallback (`design/guiDesign.md` D-76, D-80). FR-LEAD-40 names the helper code *assistentcode* (guiDesign Q15). No requirement changed in substance. |

---

## 1. Introduction

### 1.1 Purpose

This document describes **what** the Zangbundel app must do. It is the reference for design, implementation and testing. It deliberately does not prescribe **how** the app is built; architecture, the BLE protocol and the song file format get their own design documents (see section 19).

### 1.2 Scope

Zangbundel is a mobile songbook app for singing together around a campfire, for example at scouting events. One device acts as the **leader** and distributes lyrics over Bluetooth Low Energy (BLE) to the devices of the **singers** sitting around the fire. The app works without internet access. Lyrics come from an external, version-controlled library (a git repository) so that copyrights and licences are managed outside the app.

The first target platform is Android. The design must allow an iOS version that takes part in a gathering as a singer, interoperable over BLE *(v0.27; was: an iOS version later with the same functionality)*. Leading a gathering, libraries and everything else a singer does not need stay on Android until iOS lets an app broadcast as Android does (architecture A-34).

### 1.3 Document conventions

- Each requirement has a unique ID of the form `FR-<AREA>-<nn>` (functional) or `NFR-<AREA>-<nn>` (non-functional). IDs are never reused; a withdrawn requirement is marked *Withdrawn* and kept.
- Priority uses the key words of RFC 2119: **MUST** (required for the phase), **SHOULD** (expected unless there is a good reason), **MAY** (optional).
- Each requirement carries a **phase** tag: **P1** (first release), **P2** (karaoke release), **P3** (instrument release). See section 2.5.
- Dutch terms used in the app UI are given in parentheses where helpful, e.g. leader (*kampvuurleider*).

### 1.4 Definitions

| Term | Meaning |
|---|---|
| **App** | The Zangbundel application installed on a device. Every installation can act as leader or singer. |
| **Leader** (*kampvuurleider*) | The person, and the device, that starts and controls a gathering. Exactly one per gathering. |
| **Singer** (*zanger*) | A participant who has joined a gathering to receive lyrics. |
| **Delegate** (*assistent-leider*) | A singer to whom the leader has given the right to handle song requests and push songs on the leader's behalf. Zero or more per gathering; the role ends with the gathering. |
| **Gathering** (*kampvuur*) | A session started by a leader and ended by that leader. Singers join and leave while it runs. |
| **Beacon** | The BLE advertisement the leader broadcasts for the duration of the gathering so singers can discover and join it. |
| **Library** (*bundel*) | A collection of songs stored in a git repository, imported into the app and updated from the repository. |
| **Song** | A single entry in the library: lyrics plus metadata (title, language, author, licence, …) and, in later phases, timing data and notation. |
| **Setlist** | An ordered list of songs the leader prepares or builds during a gathering. |
| **Current song** | The song the leader has pushed to the singers as the one being sung now. |
| **Request** (*verzoeknummer*) | A message from a singer to the leader asking for a song. |
| **Gathering memory** | The list of song titles sung during a past gathering that a device keeps after the gathering ends. |

---

## 2. Product overview

### 2.1 Vision

Everyone around the fire sees the same lyrics at the same moment on their own phone, in the dark, without anyone needing mobile data or Wi-Fi. The leader decides what is sung and when; singers can ask for songs. The lyrics themselves live in an open, version-controlled library that a community can maintain and license properly.

### 2.2 Actors

| Actor | Description |
|---|---|
| **Leader** | Runs the gathering: starts/ends it, chooses songs, pushes lyrics, handles requests, may instruct singers to download or update the library. Usually a scout leader or the person with the guitar. |
| **Singer** | Joins a gathering, reads lyrics, scrolls at their own pace, sends requests, leaves when they want. |
| **Delegate** | A singer appointed by the leader during the gathering. Handles requests and pushes songs as the leader would, so the leader can sing or play. Cannot end the gathering or appoint other delegates. |
| **Library maintainer** | A person (outside the app) who edits the git repository with songs, metadata and licence information. Not an app user role, but the app's import rules are written for them. |

A device is not permanently a leader or a singer. Any installation on Android can start a gathering (becoming leader) or join one (becoming singer); an installation on iOS can join one *(v0.27, FR-BLE-08)*. A device is never both at the same time.

### 2.3 Key scenario (happy path)

1. Before the trip, the leader opens Zangbundel with internet access and imports or updates the library from the configured repository.
2. At the fire, the leader starts a gathering and gives it a name ("Zomerkamp vrijdag"). The app first checks that no other gathering is running within range, then starts sending the beacon.
3. Singers open the app. It shows nearby gatherings; they tap the one for their fire and join. A scout who does not have the app yet scans the QR code on the leader's phone to install it from the store, or, without internet, receives it from the leader's phone over Quick Share.
4. The leader picks a song. The lyrics appear on all singers' devices within a few seconds. Singers scroll line by line as they sing; the display is white text on black.
5. A singer requests "Hoofd, schouders, knie en teen". The leader sees the request, accepts it and pushes that song next.
6. The leader picks up the guitar and makes another leader at the fire a delegate. From then on the delegate handles requests and pushes the next songs; the leader keeps control of the gathering itself.
7. A singer who has to leave early exits the gathering. Their device returns to the idle screen.
8. The leader ends the gathering. Every singer device shows that it has ended; its lyrics stay readable until the singer leaves with one tap, and are discarded then; the list of titles sung is kept as a memory of the evening.

### 2.4 Platforms

- **P1:** Android phones and tablets. The minimum Android version is fixed in the architecture document. BLE peripheral (advertising) mode is required on the leader's device and BLE central (scanning/connecting) mode on singer devices.
- **Later:** iOS (iPhone/iPad), as a singer only *(v0.27)*. The BLE protocol and the song format must not depend on Android-only features in what a singer needs, so that Android and iOS devices can take part in the same gathering.

**Which requirements hold on iOS** *(v0.27; the owner's decision of 2026-12-01, architecture A-34).* The iOS app only sings. Of this document, what a singer needs to take part holds for it: finding and joining a gathering, the singer's name, receiving and showing what the leader sends, leaving, and the security and privacy requirements. The requirements on leading (the leader's part of sections 6 and 7, FR-LEAD), on libraries and their distribution (FR-LIB, FR-NET), on setlists and on the campfire memory are requirements on the Android app. *(v0.32:)* The language choice (FR-LANG-03) and the update check (FR-GEN-09) hold on iOS as well, and with the check FR-NET-01 and FR-NET-03: the check is the iOS app's only use of the network, and `api.github.com` its only server. A song the leader marks display only [FR-LIB-22] cannot be shown on iOS, since there is no library; its title is shown.

### 2.5 Phases

| Phase | Theme | Summary |
|---|---|---|
| **P1** | Songbook over BLE | Library import/update, gatherings, lyric distribution, display, gathering memory, NL/EN UI. |
| **P2** | Karaoke, requests and delegates | Timed lyrics, current-line highlighting synchronised with the leader, singing aids; song requests and likes from singers, the leader's request list, and the delegate role (moved from P1 in v0.18). |
| **P3** | Instruments | Chords and musical notation for instrument players, transposition, musician view. |

### 2.6 Design principles: secure by design, privacy by design

Many users are **under 18**. The app must be safe to hand to a child without anyone reading a policy first, and nothing about the child may reach anyone, the developer included. Two architecture principles therefore bind every requirement, every design document and every implementation choice:

- **Secure by design.** Least privilege (only the permissions a function needs); minimal attack surface (no server, no accounts, no third-party components that talk to the internet, nothing executed from received data); secure defaults; everything received over the air or from a library is verified before it is shown or stored; failures are safe; several independent layers protect the same thing; the build and supply chain are trustworthy.
- **Privacy by design.** Privacy is the default and costs the user no function; personal data leaves the phone only through an action that obviously sends it, end-to-end encrypted to its recipient, and lives only as long as the gathering; defaults never identify a person; the app explains in plain language what goes where; every singer is treated as a possible minor: no public profiles, no singer-to-singer messaging, free text only to the adult leader, nothing to consent to because nothing is collected.

`design/security-privacy-assessment.md` makes the principles concrete, assesses the design against them and records accepted risks. It is repeated at every architecture change and before each release. A requirement or design element that conflicts with these principles is wrong until the conflict is resolved and recorded there.

---

## 3. General requirements

**FR-GEN-01** (MUST, P1) — Every installation of the app MUST be able to act as leader or as singer; the user chooses the role when starting or joining a gathering. No separate "leader app" is installed. *(Amended in v0.27: this holds for the Android app. The iOS app acts as a singer only, FR-BLE-08.)*

**FR-GEN-02** (MUST, P1) — A device MUST NOT be leader and singer at the same time.

**FR-GEN-03** (MUST, P1) — All core functions (starting a gathering, joining, receiving and showing lyrics, requests, browsing the local library) MUST work without any internet connection.

**FR-GEN-04** (MUST, P1) — The app MUST clearly show its current state at all times: idle, leading a gathering, joined to a gathering, searching for gatherings, or importing/updating the library.

**FR-GEN-05** (MUST, P1) — The app MUST request only the permissions needed for the current action (Bluetooth, location where the platform requires it for BLE scanning, network for library updates) and MUST explain in plain language why each permission is needed before asking.

**FR-GEN-06** (SHOULD, P1) — The app SHOULD offer a short first-use introduction explaining the leader/singer concept and how to join a gathering.

**FR-GEN-07** (MUST, P1) — The app MUST show the version of the app and the version (commit/tag) of each imported library in an "About" screen.

**FR-GEN-08** (MUST, P1) — The app MUST contain a privacy screen in plain language, in the UI language, readable by a 12-year-old, that says what the app sends (to nearby phones during a gathering: gathering state, lyrics, and, encrypted to the leader, the display name and requests), what it never sends (anything to the developer), what it keeps on the phone and how to delete it. It MUST be reachable from the first-use introduction (FR-GEN-06) before any permission is requested, and from the About screen. (Assessment SP-07.)

**FR-GEN-09** (SHOULD, P1) — The About screen SHOULD let the user check whether a newer version of the app has been released, with the note that this needs an internet connection. The check MUST run only when the user taps it: never automatically, never in the background, never while a gathering runs, with no retry. It MUST read the app's latest release from the project's GitHub releases, which are the single source of truth for versions, and MUST send nothing but that request. The app MUST say which version it has and which version was released. When a newer version exists, it MUST offer to open the place the app was installed from (Google Play, F-Droid, or the GitHub release page; on an iPhone the App Store), because that place decides when the update arrives there. (Added in v0.25, issue #6; assessment SP-38. v0.32: the App Store, assessment SP-54.)

**FR-GEN-10** (MUST, P1) — On iOS the app MUST ask for the Bluetooth permission only, at the moment the user first searches for a gathering, after explaining in plain language why. It MUST NOT ask for location, camera, contacts, notifications or tracking; so the in-app scanner that FR-GATH-23 allows is not offered on iOS, where the phone's own camera app opens a join code. *(Added in v0.28.)*

---

## 4. Language and localisation

**FR-LANG-01** (MUST, P1) — The user interface MUST be available in Dutch (primary) and English (secondary).

**FR-LANG-02** (MUST, P1) — All user-visible UI text MUST be held in locale resource files so that a new UI language can be added by adding one translation file, without code changes.

**FR-LANG-03** (MUST, P1) — The app MUST follow the device language by default and MUST let the user override the UI language in the settings.

**FR-LANG-04** (MUST, P1) — Song content language is independent of UI language. A Dutch UI MUST be able to show English, German or any other songs, and vice versa.

**FR-LANG-05** (MUST, P1) — Every song MUST carry a language code (BCP 47, e.g. `nl`, `en`, `de`) in its metadata. The app MUST be able to filter and sort the library by song language.

**FR-LANG-06** (SHOULD, P1) — The library format SHOULD allow a song to have translations or variants (e.g. a Dutch and an English version of the same melody) that are linked to each other, so the app can offer "show this song in …" where available.

**FR-LANG-07** (SHOULD, P1) — Dates, numbers and sorting (e.g. ignoring "De", "Het", "The" at the start of a title) SHOULD follow the selected UI locale.

**FR-LANG-08** (MAY, P1) — The app MAY offer further UI languages beyond Dutch and English. A further language MUST NOT appear in a published build before a fluent speaker has reviewed its translation, the privacy screen of FR-GEN-08 included; until then it MAY exist in development builds, and in a review release on Google Play's internal-testing track, which reaches only the testers named on that track and is never promoted to another track (`design/architecture.md` A-23). German is the first: under review from 2026-10-28, approved by a fluent speaker on 2026-11-03.

---

## 5. Lyrics library

### 5.1 Source and format

**FR-LIB-01** (MUST, P1) — Songs MUST be stored outside the app in one or more git repositories ("libraries"). The app contains no lyrics of its own.

**FR-LIB-02** (MUST, P1) — The app MUST ship with the URL of a default library pre-configured and MUST let the user add, remove, enable or disable further library repositories by URL.

**FR-LIB-03** (MUST, P1) — Songs in a library MUST be plain-text, human-editable files with a defined structure and metadata, so that maintainers can edit them with any text editor and review changes with normal git tooling. The exact format is specified in the song format design document (section 19). It is a profile of ChordPro, which already supports lyrics, chords and metadata directives (Q4).

**FR-LIB-04** (MUST, P1) — Each song MUST have at least the following metadata: a stable unique identifier, title, language, lyrics text. Each song SHOULD have: author(s)/composer, copyright holder, licence identifier (e.g. SPDX or "public domain"), source/attribution, tags (e.g. *kampvuur*, *welpen*, *kerst*), and an optional melody reference ("sung to the tune of …").

**FR-LIB-05** (MUST, P1) — A library MUST contain a library-level metadata file with at least: library name, description, maintainer contact, licence terms of the collection, format version and the minimum app version that can read it. For a library package (FR-LIB-08) the format version serves as the minimum app version. (Amended in v0.24, the owner's decision 2026-11-04, FDS D-32; v0.26: the maintainer contact is required for a package too, the owner's decision 2026-11-06, FDS D-36.)

**FR-LIB-06** (MUST, P1) — The library format MUST be extensible so that P2 (timing data) and P3 (chords, notation) can be added to a song file without breaking P1 apps. P1 apps MUST ignore song content they do not understand.

**FR-LIB-07** (MUST, P1) — The app MUST validate a library on import. For a release archive or a repository snapshot it MUST report songs it cannot parse (by file name and reason) without refusing the rest of the library. A library package (FR-LIB-08) is accepted whole or not at all: any error refuses it, with the reason. (Amended in v0.24, the owner's decision 2026-11-04, FDS D-33.)

**FR-LIB-08** (MUST, P1) — The app MUST import a library in the library package format of the library manager's specification (`Zangbundel-bibliotheek-manager/design/FDS.md`): a `.zbl` ZIP with `manifest.json`, an optional signature and one folder per song. It MUST tell a library package, a release archive and a repository snapshot apart by their content, not by the file name. A package also carries a format 1.1 view of itself (`zangbundel.json`, a licence file, its sets as setlist files), so that an app that reads only format 1.1 imports it as a repository snapshot, without the package's protections. The app MUST read a package from its manifest and MUST refuse one whose view does not agree with the manifest. A library without a signature (a release archive, a snapshot, a `zangbundel.json` library or an unsigned package) MUST import as before, with one library-level warning that it is not signed, which never blocks anything. (Added in v0.24; v0.26: the 1.1 view and the warning, the owner's decision 2026-11-06, `design/proposals/2026-11-06-backward-compatible-packages.md`.)

**FR-LIB-09** (MUST, P1) — A library package's `libraryId`, a lower-case version 4 UUID, MUST be its library id, unchanged, wherever the app uses one: setlists, the BLE song reference, the resume record and memories. Its 1.1 view carries the same id, so a package and its view are one library on every device. A package whose `libraryId` is already installed is the same library; the app MUST NOT refuse it for its id, and updates or replaces it as the library manager's specification decides. (Added in v0.24; v0.26: the reservation of the UUID form for packages is withdrawn, so a `zangbundel.json` id in that form is valid again, FDS D-35.)

### 5.2 Import and update

**FR-LIB-10** (MUST, P1) — When internet is available the app MUST be able to import a library from its repository (initial clone or equivalent download of a chosen branch or tag) and store it locally.

**FR-LIB-11** (MUST, P1) — The app MUST be able to update a locally stored library to the latest version of its configured branch/tag and MUST show what changed (songs added, changed, removed) after the update.

**FR-LIB-12** (MUST, P1) — Import and update MUST be user-initiated. The app MUST NOT download library data silently in the background without the user having enabled this. (Amended in v0.9: the leader-directed download of FR-LEAD-30 is withdrawn.)

**FR-LIB-13** (SHOULD, P1) — The user SHOULD be able to enable automatic update checks when on Wi-Fi.

**FR-LIB-14** (MUST, P1) — The app MUST support repositories served over HTTPS without authentication (public libraries). Support for private repositories with credentials MAY be added later.

**FR-LIB-15** (MUST, P1) — Import and update MUST be resumable or atomic: an interrupted download MUST never leave the app with a half-updated library. The previously imported version stays usable until the new one is complete.

**FR-LIB-16** (SHOULD, P1) — The app SHOULD support importing a library from a local file (e.g. a zip exported from the repository) for devices that never have internet.

**FR-LIB-17** (MUST, P1) — The app MUST record, per library, the repository URL, branch/tag and the exact revision (commit hash) that is installed, so that leader and singers can determine whether they have the same version of a song (see FR-BLE-12). For a library package (FR-LIB-08) it records the library id and the version instead. (Amended in v0.24.)

**FR-LIB-18** (SHOULD, P1) — The app SHOULD accept a library file that another app hands to it: through the share sheet, and through opening the file where the sending app makes that possible. A library that arrives this way MUST go through the same import steps as a file the user picks, and MUST NOT be installed without the user's confirmation. (Added in v0.24.)

### 5.3 Copyright and licensing

**FR-LIB-20** (MUST, P1) — The app MUST display the licence and attribution metadata of a song to the user on request (e.g. via an info button on the song screen).

**FR-LIB-21** (MUST, P1) — The app MUST display the library-level licence terms when a library is first imported and on request afterwards.

**FR-LIB-22** (SHOULD, P1) — The library format SHOULD allow a maintainer to mark a song as "display only / do not redistribute". The leader app SHOULD then push only the song identifier (not the lyrics text) over BLE, so singers must have that library installed to see it.

**FR-LIB-23** (MUST, P1) — The app itself MUST NOT alter lyrics or metadata of imported songs. Corrections are made in the repository.

### 5.4 Browsing the local library

**FR-LIB-30** (MUST, P1) — The user MUST be able to browse all locally imported libraries as one combined songbook, and MUST be able to filter by library, language and tag.

**FR-LIB-31** (MUST, P1) — The user MUST be able to search songs by title and by a fragment of the lyrics.

**FR-LIB-32** (SHOULD, P1) — The user SHOULD be able to mark songs as favourites.

**FR-LIB-33** (MUST, P1) — Browsing and reading songs from the local library MUST be possible at any time, also outside a gathering and also while joined to a gathering (without losing the current song view, see FR-SING-14).

---

## 6. Gathering lifecycle

**FR-GATH-01** (MUST, P1) — A leader MUST be able to start a gathering by giving it a name. The app MUST propose a neutral default name that identifies no person or device, e.g. "Kampvuur 18 okt", and MUST NOT derive it from the device name or any account. The name screen asks the leader not to put a person's name in it, because the name is broadcast in clear. (Amended in v0.6, assessment SP-01.)

**FR-GATH-02** (MUST, P1) — From the moment a gathering is started until it is ended, the leader's device MUST broadcast a BLE beacon that identifies the app, the gathering name and a unique gathering identifier, so singers can discover it.

**FR-GATH-03** (MUST, P1) — A singer MUST be able to see a list of all gatherings currently in range and join one of them by tapping it.

**FR-GATH-04** (MUST, P1) — When multiple gatherings are in range, the list MUST show their names and, where possible, an indication of signal strength or distance, so a singer can tell which fire is theirs.

**FR-GATH-05** (SHOULD, P1) — The leader SHOULD be able to protect a gathering with a short join code (e.g. 4 digits) that singers must enter. By default a gathering is open.

**FR-GATH-06** (MUST, P1) — After joining, a singer MUST immediately receive the current song (if any) and the state of the gathering, so late joiners are not left on an empty screen.

**FR-GATH-07** (MUST, P1) — A singer MUST be able to leave a gathering at any time with a single, confirmed action. Leaving MUST NOT affect other singers or the leader beyond updating the participant count.

**FR-GATH-08** (MUST, P1) — Only the leader MUST be able to end a gathering. Ending MUST require confirmation.

**FR-GATH-09** (MUST, P1) — When the leader ends the gathering, the beacon stops once the end has been announced (ble-protocol 10.10), and all joined singer devices MUST stop taking part, show that the gathering has ended, and let the singer leave with one action; until then the lyrics on the screen stay readable (FR-DATA-01). *(Amended in v0.31, the owner: "bring FR-GATH-09 in line with what is built"; was: "MUST leave automatically and show that the gathering has ended". Both apps show the ended bar of guiDesign D-34 and leave on a tap.)*

**FR-GATH-10** (MUST, P1) — If a singer device loses contact with the leader (out of range, leader's Bluetooth switched off) it MUST keep showing the current lyrics, indicate that the connection is lost, and automatically rejoin when the leader is in range again as long as the gathering is still running.

**FR-GATH-11** (MUST, P1) — If the singer device cannot find the gathering again within a configurable time (default: 5 minutes), it MUST treat the gathering as ended (FR-DATA-01 applies).

**FR-GATH-12** (MUST, P1) — The leader MUST see the number of joined singers at all times and SHOULD be able to see a list of them by a display name chosen by each singer. (Note, v0.9: the GUI design deliberately does not implement the list, since singers are anonymous to the leader and delegates are appointed with a helper code, FR-LEAD-40; `design/guiDesign.md` D-73.)

**FR-GATH-13** (SHOULD, P1) — If the leader's app is closed unexpectedly (crash, battery empty) and restarted within a configurable time, the app SHOULD offer to resume the same gathering with the same identifier, so singers reconnect automatically.

**FR-GATH-14** (MAY, P1) — The leader MAY hand over the leader role to a joined singer, after which the roles are swapped and the gathering continues. (Not in P1, Q5 closed in v0.9: stop and restart instead.)

**FR-GATH-15** (MUST, P1) — The gathering MUST keep running while the leader's screen is off or the app is in the background, within the limits the platform allows for BLE advertising. The app MUST warn the leader when the platform is likely to stop the beacon (e.g. battery saver mode).

**FR-GATH-16** (MUST, P1) — Only one gathering can run within BLE range. Before starting a gathering the app MUST listen for running gatherings for at least 5 seconds. If one is in range, the app MUST refuse to start a new gathering, MUST show the name of the gathering it found and MUST offer to join it instead. There is no override (see open question Q9).

**FR-GATH-17** (SHOULD, P1) — While leading, the app SHOULD keep detecting other running gatherings that come into range (started out of range and moved closer) and SHOULD warn the leader, naming the other gathering. The app cannot stop a gathering started elsewhere; both continue.

**FR-GATH-18** (SHOULD, P1) — The app SHOULD show a **gathering fingerprint**, two short words derived deterministically from the gathering identifier (e.g. "appel-vuur"), on the leader's screen while leading and on every singer's screen after joining, so that a leader can say aloud which gathering to join and a singer can see at once that they joined the right one. The gathering list SHOULD warn when two gatherings in range have the same or a very similar name. Together with the join code (FR-GATH-05) and one-tap leaving (FR-GATH-07) this limits the harm of a fake or mistaken gathering. Joining by QR code (FR-GATH-19 to 23) removes the risk altogether for singers who scan; the fingerprint remains for those who join from the list. (Assessment SP-04; amended in v0.7.)

**FR-GATH-19** (MUST, P1) — The leader MUST be able to show a **join QR code** for the running gathering. The code identifies the gathering and carries the leader's public key, so that a phone that scans it can verify everything it later receives over the air against that key. A forged or substituted gathering therefore cannot be joined through the code: the scanning phone accepts only a gathering whose state is signed by the key in the code. The QR screen follows the display rules of FR-DIST-02 (dark on light, bright, large).

**FR-GATH-20** (MUST, P1) — Scanning the join QR code with the phone's camera app MUST open Zangbundel and join the gathering without typing: the app finds the gathering by the identifier in the code, pins the leader's key from the code, verifies the gathering state with it, and registers, supplying the join code from the QR code when the gathering requires one. If the gathering is not in Bluetooth range the app says so and keeps looking for a short while. The scanned code MUST contain no personal data (the gathering name is optional in it).

**FR-GATH-21** (SHOULD, P1) — The leader SHOULD be able to make joining **QR-only**: the app then generates a random join code that is only ever inside the QR code (never shown as text unless the leader asks for it), so that nobody can join by picking the gathering from the list. This is the recommended setting for groups of young children.

**FR-GATH-22** (SHOULD, P1) — The join QR code SHOULD double as the install link of FR-DIST-01: a phone without the app lands on a page that explains how to install it, and the same code joins the gathering once the app is installed. The join data in the code MUST NOT be sent to any web server when the link is opened in a browser.

**FR-GATH-23** (MUST, P1) — Joining by QR code MUST work with the phone's own camera app, so the app itself needs no camera permission. The app MAY offer an in-app scanner for phones whose camera app does not open links; if it does, the camera permission is requested only at the moment the user chooses to scan, and the image never leaves the device.

**FR-GATH-24** (MUST, P1) — On an iPhone the app MUST keep the screen on while a gathering is shown, and MUST tell the singer, before a gathering is joined, that lyrics stop arriving when the app is left or the phone is locked. On return it MUST catch up by itself. The switch of FR-DISP-07 is not offered on iOS: with the screen off the app receives nothing. *(Added in v0.28; constraint 14.)*

---

## 7. Communication over BLE

These are functional requirements on the behaviour the user experiences. The protocol itself is specified in a separate BLE protocol design document.

**FR-BLE-01** (MUST, P1) — All communication between leader and singers during a gathering MUST take place over BLE. No Wi-Fi, hotspot, mobile data or internet is required for any gathering function.

**FR-BLE-02** (MUST, P1) — The beacon MUST be recognisable as a Zangbundel gathering by the singer app without pairing, and joining MUST NOT require the user to pair devices in the system Bluetooth settings.

**FR-BLE-03** (MUST, P1) — The leader MUST be able to push the current song to all joined singers. On a singer device the new song MUST be visible within 5 seconds of the leader pushing it under normal conditions (singers within 10 m, up to the supported number of singers, see NFR-PERF-01).

**FR-BLE-04** (MUST, P1) — Lyric distribution MUST be reliable: a singer either receives the complete song or is told that reception failed and can request a resend; partially received lyrics MUST never be shown as complete.

**FR-BLE-05** (MUST, P1) — Song data MUST be transferred in a compact form (text compression, chunking) suited to BLE throughput. A typical song (up to about 4 kB of text) MUST reach a singer within the time stated in FR-BLE-03.

**FR-BLE-06** (MUST, P1) — The protocol MUST support messages from singers to the leader (requests, section 11) and from the leader to singers (current song, setlist, gathering end, informational messages). (Amended in v0.9: the download instruction is withdrawn with FR-LEAD-30.)

**FR-BLE-07** (MUST, P1) — The protocol MUST be versioned. A singer with an older protocol version MUST get a clear message ("update the app to join this gathering") instead of failing silently.

**FR-BLE-08** (MUST, P1) — The protocol MUST be platform-neutral so that Android and iOS devices can take part in the same gathering: an Android device in either role, an iOS device as a singer. *(Amended in v0.27: was "in either role" for both. An iPhone can advertise only a name and service identifiers, so it cannot run the broadcast a leader needs; the owner's decision of 2026-12-01, architecture A-34.)*

**FR-BLE-10** (MUST, P1) — The app MUST support at least 25 simultaneously joined singers per gathering. The design SHOULD aim for 50. If the leader device cannot serve more singers, additional singers MUST get a clear message rather than an unexplained failure.

**FR-BLE-11** (SHOULD, P1) — Where the number of singers exceeds what the leader device can serve directly, the app SHOULD distribute lyrics via joined singer devices (relay) transparently, so the user experience stays the same.

**FR-BLE-12** (MUST, P1) — When the leader pushes a song, the app MUST first send the song identifier and library revision. A singer that already has that exact song version in its local library MUST use its local copy and MUST NOT download the lyrics over BLE. Only singers that lack the song receive the full text. This keeps distribution fast when most singers have the library installed.

**FR-BLE-13** (MUST, P1) — The leader MUST be able to send a short free-text message to all singers (e.g. "Pauze, over 10 minuten verder").

**FR-BLE-14** (MUST, P1) — Communication MUST be limited to data needed for the gathering. No personal data other than the self-chosen display name is exchanged.

**FR-BLE-15** (MUST, P1) — Information from the leader to the singers (current song, lyrics, setlist, messages, request outcomes, gathering state) MUST be sent primarily by broadcast, so that it reaches any number of singers at once without a connection per singer, and MUST be repeated more than once so that singers who miss part of it still receive it. A singer MUST need a connection to the leader only to register, to send a request, to act as delegate, or to recover information it missed. The objective is to keep the number of connections small so that the number of participants is not limited by the leader device's connection capacity (FR-BLE-10).

**FR-BLE-16** (MUST, P1) — A singer that has not received information completely within a reasonable time MUST be able to request exactly the missing part from the leader, and MUST get it without disturbing the broadcast to the other singers.

**FR-BLE-17** (MUST, P1) — Data that identifies a singer or that a singer writes (the display name, the text of a request, the singer's session credentials) MUST be end-to-end encrypted so that only the intended recipient device, normally the leader's, can read it. Information sent by broadcast MUST contain no personal data. This keeps anyone with a Bluetooth sniffer from learning who is at the fire, and it lets the app state truthfully in app-store privacy declarations that it collects no data (Google Play counts any unencrypted transmission off the device as collection).

**FR-BLE-18** (MUST, P1) — From the start of a gathering, the leader MUST broadcast the songs of the setlist continuously, in the time that the gathering state and the current song leave free, so that singers can hold a song before the leader pushes it and a push only switches the song. A singer MUST NOT show a song, or its title, before the leader pushes it; songs received ahead are discarded with the rest of the gathering's song content (FR-DATA-01). *(Added in v0.16 at the owner's request: the leader walks around before and during the campfire, so continuous broadcasting reaches singers at the edge of range.)*

**FR-BLE-19** (MUST, P1) — An iOS singer MUST receive the broadcast of an Android leader as an Android singer does. *(Added in v0.28. Amended in v0.29: was "without connecting for each song, as an Android singer does"; a singer of either platform repairs over a connection what the broadcast has not brought in time, FR-BLE-16. Measured on 2026-11-29 on one iPhone, on a desk: about nine in ten frames of the legacy carrier arrive; to be confirmed in the field, test plan.)*

---

## 8. Leader functions

Where sections 8.1 and 8.2 say "the leader", a delegate (section 8.4) can perform the same action unless the requirement says *leader only*.

### 8.1 Choosing and pushing songs

**FR-LEAD-01** (MUST, P1) — The leader MUST be able to select any song from the local library and push it as the current song with one action.

**FR-LEAD-02** (MUST, P1) — The leader MUST be able to prepare a setlist before the gathering (offline) and reuse setlists across gatherings.

**FR-LEAD-03** (MUST, P1) — During a gathering the leader MUST be able to see the setlist, push the next song, skip a song, and add songs to the setlist (e.g. accepted requests).

**FR-LEAD-04** (MUST, P1) — The leader MUST see the current song in the same lyric view as the singers, so the leader can sing along, and MUST be able to switch between the lyric view and the control view quickly.

**FR-LEAD-05** (SHOULD, P1) — The leader SHOULD be able to indicate the current position in the song (verse/line). Singers who have "follow the leader" switched on (FR-SING-12) scroll along automatically.

**FR-LEAD-06** (MUST, P1) — The leader MUST be able to clear the current song (nothing being sung) and to re-push the current song (e.g. for singers that report a failed transfer).

**FR-LEAD-07** (SHOULD, P1) — The leader SHOULD be able to push a song in a different language variant when one is available (FR-LANG-06).

### 8.2 Handling requests

**FR-LEAD-10** (MUST, P2) — The leader MUST see incoming requests in a list with the song title, the requester's display name and the time, with the newest or most-requested on top.

**FR-LEAD-11** (MUST, P2) — The leader MUST be able to accept a request (which adds it to the setlist), push it immediately, or decline it. The requester is informed of the outcome (FR-REQ-05).

**FR-LEAD-12** (SHOULD, P2) — Identical requests from several singers SHOULD be grouped and show the count.

**FR-LEAD-13** (SHOULD, P2) — The leader SHOULD be able to temporarily disable requests ("no more requests tonight").

### 8.3 Directing library downloads

**FR-LEAD-30** (*Withdrawn* 2026-10-19 in v0.9; was MUST, P1) — The leader MUST be able to send an instruction to all singers to download or update a given library (repository URL, branch/tag and revision). On the singer device this shows as a prompt; it is only carried out after the singer confirms and only if the singer device has internet access. *Withdrawn:* the owner decided that singers receive what the leader pushes over BLE and ask for what is missing (`design/guiDesign.md` D-66); a download instruction may return in a later phase as a new requirement.

**FR-LEAD-31** (*Withdrawn* 2026-10-19 in v0.9; was SHOULD, P1) — The leader SHOULD be able to see which singers have the library at the same revision as the leader, so the leader knows whether pushing songs will be fast (FR-BLE-12). *Withdrawn:* without the download instruction there is nothing for the leader to act on, and showing who has what invites comparing phones (`design/guiDesign.md` D-64, D-66).

**FR-LEAD-32** (MUST, P1) — Singers without internet MUST be able to take part fully: lyrics are sent over BLE to every singer that lacks them, and no singer needs a library or a network to sing along. (Amended in v0.9: the reference to the advisory download instruction removed.)

### 8.4 Delegates

**FR-LEAD-40** (MUST, P2, *leader only*) — The leader MUST be able to give one or more joined singers the delegate role and MUST be able to revoke it at any time. The leader does not pick from a list of singers: the leader's app shows a short **helper code** (*assistentcode*) that the intended helper enters on their own phone, so that only a person standing next to the leader can become a delegate and the leader never has to identify singers. The role ends automatically when the gathering ends or when the delegate leaves. (Amended in v0.9, `design/guiDesign.md` D-73: no singer list in the leader app.)

**FR-LEAD-41** (MUST, P2) — A delegate MUST see the same request list as the leader (FR-LEAD-10) and MUST be able to accept, decline and immediately push requests (FR-LEAD-11). The requester is informed of the outcome in the same way.

**FR-LEAD-42** (MUST, P2) — A delegate MUST be able to push a song from the local library as the current song, add songs to the setlist and push the next song in the setlist (FR-LEAD-01, FR-LEAD-03), provided the leader's device also has that song. Pushing a song the leader's device does not have SHOULD be possible by transferring the song from the delegate to the leader over BLE first.

**FR-LEAD-43** (MUST, P2) — Delegate actions take effect through the leader's device, which remains the single source of the gathering state. If the leader's device cannot be reached, the delegate's action MUST be refused with a clear message and MUST NOT be applied later without the delegate repeating it.

**FR-LEAD-44** (MUST, P2, *leader only*) — Ending the gathering, changing the join code, appointing or revoking delegates and handing over the leader role remain leader-only. The delegate UI MUST NOT offer these actions. (Amended in v0.9: library download instructions removed from the list with FR-LEAD-30.)

**FR-LEAD-45** (MUST, P2) — A singer MUST be told when the leader makes them a delegate and when the role is revoked, and the leader MUST see at all times who the delegates are. Songs pushed and requests handled by a delegate appear on the leader's device as they happen.

**FR-LEAD-46** (SHOULD, P2) — The delegate role SHOULD survive a temporary loss of contact between the delegate and the leader within the gathering (FR-GATH-10).

### 8.5 Getting the app to participants

Participants arrive with phones that may not have the app. The options for getting it onto their phones, with and without internet, are compared in Appendix A; these requirements follow from that comparison.

**FR-DIST-01** (MUST, P1) — The leader MUST be able to show a QR code that encodes the app's store listing (Google Play; the App Store once an iOS version exists), so that a participant can scan it with the phone's camera and install the app. The link MUST also be shown as text next to the code. The join QR code of a running gathering carries the same link (FR-GATH-22), so one code serves both purposes at the fire.

**FR-DIST-02** (MUST, P1) — The QR code MUST be displayed dark on light with the screen brightness raised, regardless of the night theme, and large enough to scan from arm's length. Camera apps read inverted (light-on-dark) codes unreliably.

**FR-DIST-03** (MUST, P1) — The QR screen MUST state that installing from the store needs internet on the participant's phone and MUST recommend installing the app before the trip.

**FR-DIST-04** (SHOULD, P1) — Any installation SHOULD be able to share the store link through the system share sheet (message, e-mail, group chat), so a leader can send it to participants before the trip. This is the recommended route; everything below is for participants who arrive without the app.

**FR-DIST-05** (SHOULD, P1) — On Android, the app SHOULD be able to hand its own installation package to a nearby Android phone without internet, through the platform's peer-to-peer file sharing (Quick Share; Bluetooth file transfer as fallback), with on-screen instructions for the receiver, including allowing installation from that source. The package handed over MUST be complete and installable on the receiving device (constraint 12) and MUST carry the same signature as the store version, so that later store updates apply to it.

**FR-DIST-06** (MUST, P1) — Offline sharing of the app MUST NOT depend on a store feature. The Play Store's own "share apps" feature is being withdrawn by Google (Appendix A), so FR-DIST-05 is implemented by the app itself.

**FR-DIST-07** (MAY, P2) — The leader MAY be able to open a temporary Wi-Fi hotspot without internet that serves an install page, with a second QR code carrying the Wi-Fi credentials, for groups where many phones lack the app at the fire.

**FR-DIST-08** (MUST, P1) — The app package MUST NOT be distributed over the gathering's BLE channel. A package of tens of megabytes cannot be moved over BLE in acceptable time, and the BLE protocol carries lyrics and gathering state only.

**FR-DIST-09** (MUST, P1) — A participant who has just installed the app MUST be able to join the running gathering like any other singer (FR-GATH-03) without any further action by the leader.

On iOS there is no way to install an app without internet; FR-DIST-01, 03 and 04 are the only routes there (constraint 11).

---

## 9. Singer functions

### 9.1 Joining and receiving

**FR-SING-01** (MUST, P1) — A singer MUST be able to choose a display name once (stored on the device) that is shown to the leader. The name is optional; a generic default (e.g. "Zanger 7") is used otherwise. The field MUST NOT be pre-filled from the device name, an account or contacts, MUST be limited to 24 characters, and the screen asks for a first name or nickname only. The name travels only encrypted to the leader (FR-BLE-17). (Amended in v0.6, assessment SP-03.)

**FR-SING-02** (MUST, P1) — When the leader pushes a new song, the singer device MUST switch to it automatically and MUST make the change noticeable (brief visual cue; optional vibration, configurable).

**FR-SING-03** (MUST, P1) — The singer MUST be able to see the setlist (songs already sung and, if the leader shares it, upcoming songs).

**FR-SING-04** (MUST, P1) — The singer MUST see the connection state with the leader (connected / reconnecting / gathering ended).

**FR-SING-05** (MUST, P1) — A singer MUST be able to see how the current song and the setlist are being received, as a bar of each document's blocks: **green** for a block received (or rebuilt from the other blocks, or fetched again from the leader), **white** for a block still to come, **orange** for a block that went by without arriving; with FR-BLE-18 this covers every song of the setlist, songs not yet pushed identified only by their position. The view MUST NOT show by itself and has no setting: it opens only when the singer presses and holds the header strip, a hidden feature, and MUST disappear when the singer taps it. *(Added in v0.13 at the owner's request; kept out of sight by default because the phone must not become the attraction, GUI design D-48. Amended in v0.16: from off-at-every-start to shown-only-when-needed. Amended in v0.17: no setting, a long press only.)*

### 9.2 Reading lyrics

**FR-SING-10** (MUST, P1) — Lyrics MUST be shown in full, in the order sung, with verses, choruses and repeats laid out so the structure is clear (e.g. chorus indented or labelled *Refrein*).

**FR-SING-11** (MUST, P1) — The singer MUST be able to scroll the lyrics line by line with a simple, reliable gesture usable in the dark and with cold fingers: tap on the lower/upper half of the screen for one line down/up, and swipe for continuous scrolling. The hardware volume keys SHOULD also scroll one line down/up when enabled in settings.

**FR-SING-12** (SHOULD, P1) — The singer SHOULD be able to switch "follow the leader" on or off. When on, the view follows the position the leader indicates (FR-LEAD-05); any manual scroll switches it off until the singer switches it on again or the next song is pushed.

**FR-SING-13** (MUST, P1) — The singer MUST be able to jump to the beginning of the song and to the next/previous verse or chorus.

**FR-SING-14** (MUST, P1) — The singer MUST be able to leave the current song view to browse the local library or the setlist and return to the current song with one action. When the leader pushes a new song while the singer is browsing, FR-SING-02 applies.

**FR-SING-15** (MUST, P1) — The singer MUST be able to open the current song's metadata (author, licence, source) from the song view.

---

## 10. Display

**FR-DISP-01** (MUST, P1) — The lyric view MUST offer at least two themes: **day** (black text on white) and **night** (white text on black, with no bright UI elements). The user MUST be able to switch with one action from the lyric view.

**FR-DISP-02** (SHOULD, P1) — The app SHOULD be able to switch between day and night theme automatically based on the device's dark-mode setting or the ambient light sensor, with manual override.

**FR-DISP-03** (MUST, P1) — The night theme MUST avoid large bright areas: dialogs, lists and buttons are dark as well, so the display does not dazzle at the fire.

**FR-DISP-04** (MUST, P1) — The lyric view MUST work in portrait and landscape orientation and MUST keep the current line in view when the device is rotated.

**FR-DISP-05** (MUST, P1) — The user MUST be able to change the text size of the lyrics in steps (at least 5 steps, including a very large size readable from arm's length). The setting is remembered.

**FR-DISP-06** (MUST, P1) — Long lines MUST wrap; horizontal scrolling MUST never be needed to read lyrics.

**FR-DISP-07** (MUST, P1) — The screen MUST stay on while the lyric view is shown during a gathering. The user MUST be able to switch this off.

**FR-DISP-08** (SHOULD, P1) — The lyric view SHOULD offer a screen brightness slider that does not require leaving the app.

**FR-DISP-09** (MUST, P1) — The current line (when following the leader or in karaoke mode) MUST be clearly distinguishable, e.g. by a highlight bar or a different weight, in both themes.

**FR-DISP-10** (MUST, P1) — The lyric view MUST use a highly legible font and sufficient contrast (WCAG AA or better) in both themes.

**FR-DISP-11** (SHOULD, P1) — The lyric view SHOULD show, in a small unobtrusive header or footer: song title, position in the setlist (e.g. 3/12), connection state and number of singers (leader only).

---

## 11. Song requests

**FR-REQ-01** (MUST, P2) — A singer MUST be able to request a song from the local library by selecting it. One action sends the request to the leader.

**FR-REQ-02** (MUST, P2) — A singer MUST be able to request a song that is not in their local library by typing a title (free text, max. 100 characters).

**FR-REQ-03** (MUST, P2) — A request MUST reach the leader within 5 seconds under normal conditions. If the singer is not connected, the request is queued and sent on reconnection, or discarded with a message when the gathering ends.

**FR-REQ-04** (SHOULD, P2) — A singer SHOULD be able to withdraw a pending request.

**FR-REQ-05** (MUST, P2) — The singer MUST see the status of each request: pending, accepted (and position in the setlist if known), declined, or sung.

**FR-REQ-06** (SHOULD, P2) — The app SHOULD limit the number of pending requests per singer (default: 3) to prevent flooding the leader.

**FR-REQ-07** (MAY, P2) — Singers MAY be able to see and "+1" other singers' pending requests when the leader has enabled this.

---

## 12. Connectivity and offline behaviour

**FR-NET-01** (MUST, P1) — The app MUST never block a gathering function on network availability. Network is used only for library import/update (section 5.2) and for importing a setlist from an address the user enters (FR-LEAD-02, `design/guiDesign.md` D-59), and for the app update check the user taps on the About screen (FR-GEN-09), and nothing else. *(Amended in v0.15; v0.25: the update check.)*

**FR-NET-02** (MUST, P1) — The app MUST indicate clearly when a library action requires internet and internet is not available, and MUST NOT retry in the background without the user's consent.

**FR-NET-03** (MUST, P1) — The app MUST NOT contact any server other than the ones the user enters or chooses for libraries or setlists (the default library of FR-LIB-02 included), and the download servers those hosts use, except GitHub's API at `api.github.com` for the app update check of FR-GEN-09. No analytics, telemetry or crash reporting is sent without explicit opt-in. *(Amended in v0.15: setlist addresses, assessment SP-25; v0.25: the update check, assessment SP-38.)*

**FR-NET-04** (SHOULD, P1) — Library downloads SHOULD be possible over mobile data only after a confirmation that shows the expected download size.

---

## 13. Data retention and the gathering memory

**FR-DATA-01** (MUST, P1) — Song content received over BLE during a gathering MUST be stored only for the duration of that gathering and MUST be deleted from the singer device when the singer leaves it. After the leader ends the gathering, or after it is treated as ended (FR-GATH-11), the lyrics already on the screen MAY stay readable until the singer leaves; nothing more is received, and everything is deleted then. *(Amended in v0.30, the owner, 2026-12-04: "lyrics stay readable until leave", as guiDesign D-37 already had it and both apps do; was: deleted when the singer leaves, when the leader ends the gathering, or when the gathering is treated as ended.)*

**FR-DATA-02** (MUST, P1) — Songs that are part of a library the user imported themselves are not affected by FR-DATA-01 and remain on the device.

**FR-DATA-03** (MUST, P1) — After a gathering ends, the device MUST keep a **gathering memory**: gathering name, date, participant count (leader side) and the ordered list of song titles sung, including the song identifier and library reference so the song can be found if the user later imports that library. The memory MUST contain no names of people and no identifiers of other devices. (Amended in v0.6, assessment SP-02.)

**FR-DATA-04** (MUST, P1) — The user MUST be able to view past gathering memories and delete any or all of them. The app MUST NOT share gathering memories with anyone.

**FR-DATA-05** (SHOULD, P1) — From a gathering memory the user SHOULD be able to open a song if it is in a local library, and SHOULD be able to export the list of titles as plain text (e.g. to share a "what we sang" list).

**FR-DATA-06** (MUST, P1) — Requests, setlists of the gathering and connection data MUST be discarded when the gathering ends, on a singer's device when the singer leaves it (FR-DATA-01), except for the song titles kept in the gathering memory. *(Amended in v0.30 with FR-DATA-01: the clause on a singer's device.)* Prepared setlists (FR-LEAD-02) are kept.

**FR-DATA-07** (MUST, P1) — Data stored on the device (libraries, settings, gathering memories) MUST be removable by the user from within the app ("remove all data").

**FR-DATA-08** (MUST, P1) — Data the leader's device persists so that a gathering can be resumed after an app restart (FR-GATH-13: key material, the singer table with display names and tokens) MUST be deleted when the gathering ends and, if the app was not restarted in time, when the resume window expires, at the latest at the next app start. It MUST be kept in app-private storage only. (Assessment SP-06.)

**FR-DATA-09** (MAY, P1) — The leader's device MAY keep **campfire statistics** (*statistieken*): one anonymous record per gathering it leads, for the leader's own overview and for sharing by hand. If it does: recording MUST be off by default and MUST be switched on only on a settings screen that lists in plain language what is kept and what never is, with no prompt or reminder elsewhere; while it is off nothing is recorded. A record MUST hold no more than the date; the song and library identifiers of the songs pushed, with times counted from the start of the gathering, and of setlist songs not sung; counts of joined singers; figures from the leader's own radio; and the app, format and protocol versions. It MUST NOT hold display names, the gathering name, identifiers or addresses of any device, anything hashed or pseudonymous, clock times finer than the day, location, or anything about one singer. Singers' devices MUST record nothing. The records MUST be kept in app-private storage, excluded from backup as in NFR-PRIV-02, and deletable on their own and with "remove all data" (FR-DATA-07). They MUST leave the device only when the leader exports them as a file through the platform's share sheet after the app has shown its full content; the app MUST NOT send them anywhere itself (FR-GEN-08, NFR-PRIV-01). (`design/guiDesign.md` D-60 to D-62; assessment SP-16.)

---

## 14. Phase 2 – Karaoke mode

**FR-KAR-01** (MUST, P2) — The song format MUST allow optional timing data per line (and optionally per syllable) relative to the start of the song, so a song can be sung in karaoke mode. Songs without timing data remain fully usable in P1 mode.

**FR-KAR-02** (MUST, P2) — The leader MUST be able to start, pause, resume and stop karaoke playback of the current song. All singers' displays MUST follow the same timeline.

**FR-KAR-03** (MUST, P2) — In karaoke mode the current line MUST be highlighted on all devices within 300 ms of each other, and the next line(s) MUST be visible, so singers can read ahead.

**FR-KAR-04** (MUST, P2) — Karaoke timing MUST be synchronised over BLE without internet or GPS, using a shared gathering clock established between leader and singers.

**FR-KAR-05** (SHOULD, P2) — The leader SHOULD be able to adjust the tempo (faster/slower) during playback; singers follow.

**FR-KAR-06** (SHOULD, P2) — The app SHOULD offer a count-in (visual, optionally audible on the leader device) before the first line.

**FR-KAR-07** (MAY, P2) — The app MAY offer a melody guide (pitch indication per line or syllable) when the song carries pitch data, and MAY play a simple reference melody on the leader device.

**FR-KAR-08** (MAY, P2) — The leader MAY be able to record line timings while singing a song once ("tap to time"), and export them as a proposed contribution to the library.

**FR-KAR-09** (MUST, P2) — A singer MUST be able to switch off karaoke highlighting locally and scroll manually, without affecting other singers.

---

## 15. Phase 3 – Instrument notation

**FR-INST-01** (MUST, P3) — The song format MUST allow chords inline with the lyrics (as ChordPro does) and MUST allow attaching musical notation (melody line, e.g. in ABC notation or MusicXML) to a song.

**FR-INST-02** (MUST, P3) — A user MUST be able to choose a **musician view** that shows chords above the lyrics and, when available, the notation, instead of the plain lyric view. The choice is per device and does not affect other participants.

**FR-INST-03** (MUST, P3) — The musician view MUST support transposition in semitone steps, with the chosen key shown, and SHOULD support a capo setting for guitar.

**FR-INST-04** (SHOULD, P3) — The app SHOULD show chord diagrams for guitar and ukulele for the chords in the current song.

**FR-INST-05** (SHOULD, P3) — The leader SHOULD be able to set the key for the gathering, so that all musician views transpose consistently.

**FR-INST-06** (MUST, P3) — Notation and chords MUST be optional content; singers in the plain lyric view are not affected.

**FR-INST-07** (MAY, P3) — The app MAY render notation in day and night theme and MAY offer a landscape "lead sheet" layout for tablets.

---

## 16. Non-functional requirements

**NFR-PERF-01** (MUST, P1) — With 25 singers within 10 m in open air, a pushed song of up to 4 kB that singers do not have locally MUST be visible on all singer devices within 5 seconds; a song that singers have locally (FR-BLE-12) within 2 seconds.

**NFR-PERF-02** (MUST, P1) — The leader device MUST be able to run a gathering for at least 4 hours on a full battery of a mid-range phone, with the screen mostly on in night theme at low brightness. The singer app MUST use less battery than the leader app.

**NFR-PERF-03** (MUST, P1) — Browsing and searching a library of 2,000 songs MUST feel instantaneous (results within 300 ms).

**NFR-REL-01** (MUST, P1) — A singer device moving out of range and back MUST recover automatically (FR-GATH-10) without user action in at least 95% of cases in field testing.

**NFR-SEC-01** (MUST, P1) — Library downloads MUST use HTTPS with certificate validation. The app MUST refuse an update whose repository data is corrupt or does not parse.

**NFR-SEC-02** (MUST, P1) — Data sent over BLE MUST NOT allow a third device to impersonate the leader of a running gathering (e.g. by using the gathering identifier and a session token established at join). Encryption of lyrics in transit is not required, as lyrics are not confidential.

**NFR-SEC-03** (MUST, P1) — No third-party component in the app may transmit data off the device, and release builds MUST NOT write display names, request text, tokens or keys to logs. Every dependency's network behaviour is reviewed before it is added, and a crash reporter, if ever added, is opt-in and documented in the privacy policy. (Assessment SP-08.)

**NFR-SEC-04** (MUST, P1) — Everything parsed from the air or from a library (song files, CBOR payloads, DEFLATE streams, ZIP archives) is untrusted input. Parsers MUST enforce explicit size and time bounds, MUST be fuzz-tested as part of the test plan, and a parse failure of a received song MUST be treated as a failed reception (FR-BLE-04), never crash the app. (Assessment SP-09.)

**NFR-SEC-05** (SHOULD, P1) — Dependencies SHOULD be pinned to exact versions with verified checksums and reviewed at each release; the release build SHOULD be reproducible enough that the uploaded bundle can be matched to a tagged revision. (Assessment SP-15.)

**NFR-PRIV-01** (MUST, P1) — The app MUST NOT collect or transmit personal data. The display name is the only user-entered identity and is only exchanged over BLE within the gathering.

**NFR-PRIV-02** (MUST, P1) — Gathering data (gathering memories, resume data, settings that include a display name) MUST be excluded from platform cloud backup (Android Auto Backup, device-to-device transfer of app data), or backup disabled for the app altogether, so that no gathering data is ever copied to a cloud account. (Assessment SP-05.)

**NFR-ACC-01** (SHOULD, P1) — The app SHOULD be usable with the platform screen reader for navigation, and all controls SHOULD have a minimum touch target of 48 dp for use in the dark.

**NFR-ACC-02** (MUST, P1) — The lyric view MUST honour the platform's system font scaling in addition to its own text size setting.

**NFR-PORT-01** (MUST, P1) — Business logic (library handling, song parsing, gathering state, protocol) MUST be separated from Android-specific UI and BLE code so that an iOS implementation can reuse the protocol and format specifications and, where the chosen technology allows, the code.

**NFR-MAINT-01** (MUST, P1) — The song format, library metadata format and BLE protocol MUST each have a written specification in `design/` and a version number; the app MUST state which versions it supports.

**NFR-TEST-01** (SHOULD, P1) — The gathering logic SHOULD be testable without physical BLE hardware (simulated transport), so that multi-singer scenarios can be tested automatically.

---

## 17. Constraints and assumptions

1. **BLE capability of the leader device.** Not every Android device supports BLE peripheral (advertising) mode; the app must detect this and tell the user that the device can join but not lead a gathering.
2. **BLE connection limits.** Android devices typically allow a limited number of simultaneous BLE connections. Meeting FR-BLE-10 may require connectionless distribution (extended advertising), relaying via singer devices (FR-BLE-11), or a combination. This is a design decision for the BLE protocol document, not for this FRD.
3. **Platform background limits.** Android and especially iOS restrict BLE activity when the app is in the background. The leader's device is expected to keep the app in the foreground; the app warns when this is not the case (FR-GATH-15).
4. **Permissions.** BLE scanning on Android requires location or "nearby devices" permissions depending on the Android version. The app must explain this (FR-GEN-05); the app never uses actual location data.
5. **Lyrics licensing is a library responsibility.** The app displays whatever the library provides along with its licence metadata; the maintainers of a library are responsible for having the right to distribute its contents.
6. **Library imported by singers persists.** It is assumed that FR-DATA-01 (discarding lyrics at the end of a gathering) applies only to lyrics received over BLE, and not to libraries the user imported themselves. If the intention is to discard **all** lyrics on singer devices, FR-DATA-02 must be changed.
7. **Song identity across libraries.** Song identifiers are unique within a library; the pair (library identifier, song identifier) is unique globally.
8. **No audio playback in P1.** Singing is acoustic; the app does not play music or record audio in P1.
9. **One gathering per area is enforced at start only.** FR-GATH-16 prevents a second gathering from being started within range of a running one. Two gatherings started out of each other's range that later overlap cannot be prevented; the app only warns (FR-GATH-17), and singers choose by name (FR-GATH-04).
10. **The leader's device is the only authority.** Delegates act through the leader's device (FR-LEAD-43). A delegate cannot keep a gathering going when the leader's device is gone; FR-GATH-14 (hand-over) covers that case.
11. **iOS cannot be installed offline.** iOS apps come only from the App Store (or TestFlight, which also needs internet). Offline sharing of the app (FR-DIST-05, 07) is Android-only; an iOS participant needs internet once, before or at the fire.
12. **An installed Android app is usually several files.** Apps published through Google Play as an app bundle are installed as a base APK plus device-specific split APKs (screen density, CPU architecture, language). Sharing only the base file yields a package that fails to install or crashes. FR-DIST-05 therefore needs either a bundled set of all installed splits with a receiver that installs them together, or a universal build of the app kept available for sharing. This is a build and release decision for the architecture document (Q11).
13. **Sideloading needs a user action.** Android asks the receiver to allow installation from the sharing app or file manager once. The app can explain it but cannot skip it.

14. **An iPhone takes part as a singer only, and only while the app is in front.** iOS lets an app advertise a name and service identifiers and nothing else, so an iPhone cannot run the broadcast a leader needs (FR-BLE-08). With the app in the background or the phone locked, iOS suspends it within seconds and it hears nothing (measured on 2026-11-29), so a singer receives nothing until the app is in front again (FR-GATH-24). *(Added in v0.28.)*

---

## 18. Open questions

| # | Question | Impact |
|---|---|---|
| Q1 | What is the realistic maximum number of singers per gathering (FR-BLE-10)? 25, 50, 100? This drives the BLE distribution design. | BLE protocol design |
| Q2 | *Closed 2026-10-28 (v0.20):* in P1 singers see only what the leader has sent, the current song and the ones before it, never an upcoming title, not even of a song already received ahead (FR-BLE-18; `design/guiDesign.md` D-47). FR-SING-03's optional sharing of upcoming songs is not used in P1; a later phase would share titles only, behind a leader-side switch (`design/guiDesign.md` Q17). | Resolved |
| Q3 | *Resolved 2026-10-26 (v0.14), by the owner:* the default library is the project's own separate repository `github.com/pe1mew/Zangbundel-bibliotheek`, maintained by the maintainer its `zangbundel.json` names (the owner), with its own validator and contribution rules. The app ships its URL, offers it on an empty library screen and in *Bibliotheek toevoegen* while it is not installed, adds it only on a tap (FR-LIB-12) and lists it first (`design/guiDesign.md` D-50). | Resolved |
| Q4 | *Closed 2026-10-28 (v0.20):* ChordPro, as the Zangbundel profile: the subset of ChordPro the app requires plus its own extensions, decided in `design/song-format.md` section 2 (v0.1, 2026-10-18) and built in `core/songformat`. ChordPro's chord syntax leaves room for FR-INST-01 in P3. | Resolved |
| Q5 | *Closed 2026-10-19 (v0.9):* not in P1. A leader who has to stop ends the gathering and another adult starts a new one from the same setlist (exported file or library setlist); singers rejoin. FR-GATH-14 stays a MAY for a later phase (`design/guiDesign.md` D-72). | Resolved |
| Q6 | *Closed 2026-10-18 (assessment SP-02):* the gathering memory holds no names on either side; titles, date and count only (FR-DATA-03 v0.6). | Resolved |
| Q7 | *Resolved 2026-10-22 (v0.11):* minimum SDK 26 (Android 8.0), as `docs/RUNBOOK.md` already fixed; tablets get the phone layouts with more room in P1, no tablet-only screens (`design/architecture.md` A-01, A-02). | Resolved |
| Q8 | *Closed 2026-10-20 (v0.10):* none beyond Dutch and English for now, and no right-to-left support. Dutch is primary, English the fallback for unsupported phone languages; layouts use start and end so either can be added later without layout work (`design/guiDesign.md` D-76, D-78, D-80). *Amended 2026-10-28 (v0.22), by the owner:* German becomes the third language once reviewed (FR-LANG-08); still no right-to-left. | Resolved |
| Q9 | *Closed 2026-10-28 (v0.21), by the owner:* no override. A leader who finds another campfire in range ends that phone or moves away, so two campfires never talk over each other. Revisit if the field tests show forgotten phones blocking starts. | Resolved |
| Q10 | *Deferred 2026-10-28 to phase 2, where requests and delegates are (v0.18):* Should singers see who pushed a song or handled their request (leader or which delegate), or is this detail only for the leader? | FR-LEAD-45, setlist display |
| Q11 | How is the shareable Android package produced: bundle the installed splits at share time, or ship a universal APK (larger install) so that what is on the phone is what gets shared? Does the Play signing setup allow a shared copy to receive store updates? *Partly resolved 2026-10-22 (v0.11):* the App Bundle disables splits, so every install is one APK signed with the owner's key and the app shares its own installed APK (`design/architecture.md` A-18). Whether Play updates a copy installed by sharing stays open as architecture Q1, to check on the first internal test. *Further resolved 2026-10-28 (v0.20):* the Play install of 0.1.0 is one file, `base.apk`, with no splits (`design/test-results/2026-10-27-internal-test-0.1.0.md`, G-08), and a copy shared over Quick Share installed on a second phone as an update (`design/test-results/2026-10-27-share-apk.md`). Still open: whether Play updates a copy that was installed by sharing; to check when a newer version reaches a phone that has such a copy. | FR-DIST-05, constraint 12, architecture Q1 |
| Q12 | *Deferred 2026-10-28 to phase 2, where FR-DIST-07 is:* Is the offline hotspot (FR-DIST-07) worth building, given that Quick Share already covers Android-to-Android and iOS cannot be served offline at all? | FR-DIST-07, scope P2 |
| Q13 | *Resolved 2026-10-18:* no domain or server outside git. The link is `https://pe1mew.github.io/Zangbundel/j`, served by GitHub Pages from `docs/` in this repository, with the page's "Open in Zangbundel" button covering the unverified case; App Links verification follows later through a `pe1mew.github.io` repository holding `assetlinks.json` (`docs/RUNBOOK.md` Steps 5b, 5c). | Resolved |
| Q14 | NFR-PERF-01 and FR-BLE-03 require a pushed song of up to 4 kB that singers do not have to be visible within 5 s. On two phones singers heard only 17–40 % of the advertising events (`design/test-results/2026-10-25-D-05.md`). With the erasure coding the owner chose on 2026-10-25 (`design/proposals/2026-10-25-erasure-coding.md`), a 2 kB compressed song is simulated to arrive in about 12 s (40 %) to 31 s (17 %) on the legacy carrier, and in about 2 to 6 s on the extended carrier; a singer holding the song needs only the beacon, which arrived within about 1 s. Options: (a) keep 5 s for singers who receive extended advertising or hold the library, and set a longer target for legacy-only singers without the song (for example 15 s); (b) keep 5 s for everyone and record legacy-only phones as not meeting it; (c) decide after the field tests F-01 to F-03, which measure the phones scouts actually own. | NFR-PERF-01, FR-BLE-03, ble-protocol 12.1 and Q21, test plan S-02 and F-02 |

---

## 19. Related documents (to be written)

| Document | Content |
|---|---|
| `design/architecture.md` | *Exists (v0.2).* App architecture, technology choices, module boundaries, Android/iOS strategy. |
| `design/ble-protocol.md` | Beacon format, join procedure, message types, chunking and compression, versioning, relay strategy. |
| `design/song-format.md` | Song file and library metadata format, metadata fields, timing (P2) and notation (P3) extensions. |
| `design/guiDesign.md` | GUI design: screen flows for leader and singer, themes, decisions D-nn (named so since v0.21, guiDesign Q5). |
| `design/test-plan.md` | Field test scenarios (range, number of singers, battery), automated test strategy, parser fuzzing (NFR-SEC-04). |
| `design/security-privacy-assessment.md` | *Exists (v0.3).* Principles made concrete, assessment of the design, findings and accepted risks; repeated at each architecture change and release. |

---

## 20. Requirement summary by phase

| Area | P1 (MUST) | P1 (SHOULD/MAY) | P2 | P3 |
|---|---|---|---|---|
| General (GEN) | 01–05, 07, 08, 10 | 06, 09 | | |
| Language (LANG) | 01–05 | 06–08 | | |
| Library (LIB) | 01–12, 14, 15, 17, 20, 21, 23, 30, 31, 33 | 13, 16, 18, 22, 32 | | |
| Gathering (GATH) | 01–04, 06–12, 15, 16, 19, 20, 23, 24 | 05, 13, 14, 17, 18, 21, 22 | | |
| BLE (BLE) | 01–08, 10, 12–19 | 11 | | |
| Leader (LEAD) | 01–04, 06, 32 | 05, 07 (30 and 31 withdrawn) | 10–13, 40–46 | |
| Distribution (DIST) | 01–03, 06, 08, 09 | 04, 05 | 07 | |
| Singer (SING) | 01–05, 10, 11, 13–15 | 12 | | |
| Display (DISP) | 01, 03–07, 09, 10 | 02, 08, 11 | | |
| Requests (REQ) | | | 01–07 | |
| Network (NET) | 01–03 | 04 | | |
| Data (DATA) | 01–04, 06–08 | 05, 09 | | |
| Karaoke (KAR) | | | 01–09 | |
| Instruments (INST) | | | | 01–07 |

---

## Appendix A – Getting the app onto participants' phones: options investigated

Investigated 2026-10-18 for section 8.5. The question: how can a participant who arrives at the fire without the app get it, preferably without internet?

| Option | Works without internet | Android | iOS | Verdict |
|---|---|---|---|---|
| **A1. QR code with the store link** shown by the leader | No: the participant's phone needs internet to reach the store | Yes | Yes | **Required** (FR-DIST-01 to 03). Simplest and the only route that works on both platforms. |
| **A2. Share the store link in advance** (message, e-mail, group chat) | Not at the fire, but the participant installs at home | Yes | Yes | **Recommended** (FR-DIST-04). Solves the problem before it exists. |
| **A3. Google Play "share apps"** (peer-to-peer via Nearby/Quick Share, Play-verified) | Yes | Yes today, but Google announced its removal in the Play Store 44.1 release notes | No | **Do not depend on it** (FR-DIST-06). |
| **A4. The app shares its own installation package** via Quick Share or Bluetooth file transfer | Yes | Yes. Receiver must allow installs from the source once. The installed app is usually base + split APKs, so the share must bundle all parts or use a universal build (constraint 12). Quick Share moves tens of MB in seconds to a minute; Bluetooth file transfer in minutes. | No | **Should** (FR-DIST-05). The only offline route under the app's own control. |
| **A5. Offline Wi-Fi hotspot** on the leader's phone with a local install page; QR code with the Wi-Fi credentials | Yes | Yes | Can open the page, cannot install | **May, P2** (FR-DIST-07). More to build than A4, serves many phones at once. |
| **A6. Over the gathering's BLE channel** | Yes | Far too slow: a 10–30 MB package at BLE throughput takes many minutes to hours and blocks the lyrics carousel | No | **Rejected** (FR-DIST-08). |
| **A7. Alternative stores, web installs, Instant Apps, TestFlight** | No | — | — | Rejected: all need internet; no gain over A1. |
| **A8. Manual file transfer** (USB cable, SD card) | Yes | Possible with a laptop | No | Not an app feature; a leader can always do this with the package from A4. |

Sources consulted (2026-10-18): Android Authority and PhoneArena on the removal of Play Store app sharing; Gizchina on sharing apps offline with Quick Share through Files by Google; Zebra developer blog on sideloading split APK sets. See `design/prompts.md` for the originating request.
