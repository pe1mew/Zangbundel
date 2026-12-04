# Zangbundel – Architecture

| Field | Value |
|---|---|
| Document | App architecture: technology choices, module boundaries, runtime structure, storage, build, testing, Android/iOS strategy |
| Project | Zangbundel – campfire songbook app |
| Document version | 0.52 (draft) |
| Date | 2026-12-04 |
| Author | Remko Welling |
| Status | Decisions taken; open questions Q1, Q3 and Q4 wait for builds and field tests |
| Depends on | `design/functional-requirements.md` v0.31; and, as they stand, `design/ble-protocol.md`, `design/song-format.md`, `design/guiDesign.md`, `design/security-privacy-assessment.md`, `docs/RUNBOOK.md` Decisions, `docs/FDROID-RUNBOOK.md` |

| Version | Date | Change |
|---|---|---|
| 0.1 | 2026-10-22 | First draft, before any code: decisions A-01 to A-22, module layout, runtime structure, storage model, dependency list, build and release, test layers, the security checks the assessment asks for, open questions. |
| 0.2 | 2026-10-22 | The owner decided every *Proposed* item as recommended: A-02 to A-08, A-11 to A-15 and A-17 to A-21 are now *Decided*. FRD Q7 and the package part of Q11, ble-protocol Q5, song-format Q11 and Q13 and guiDesign Q2 are marked resolved in those documents. The five inconsistencies of section 12 are fixed in the RUNBOOK and the BLE protocol. |
| 0.3 | 2026-10-22 | Resolutions of assessment v0.4 applied, as the owner asked. A-06 sets the notification text: fixed and neutral, also on the lock screen (SP-17). The notification permission is asked only from leaders (A-06, section 9; SP-18). The leader's resume record is encrypted with a Keystore key (5.4, section 6; SP-19). A-18 shares only the app's own install and shows the signing fingerprint on the About screen (SP-20). A-20 sets the conditions for the field-test build (SP-22). Section 10 adds fuzz targets for the join-link payload and the leader's GATT write handlers (SP-09). No decision superseded. |
| 0.4 | 2026-10-22 | `design/test-plan.md` v0.1 exists: sections 1.2 and 10 point at its scenarios instead of "still to write". No decision changed. |
| 0.5 | 2026-10-25 | Depends on FRD v0.12 (open question Q14 on NFR-PERF-01); nothing in this document changes. |
| 0.6 | 2026-10-25 | Depends on FRD v0.13 (FR-SING-05, the singer's reception bar); no other change. |
| 0.7 | 2026-10-26 | Section 6, found while building the install pipeline: an installed revision's directory is `<revision>-<8 random hex>`, new for every install, so reinstalling the revision that is in use never overwrites its files; the file names inside are the app's own (`library.json`, `license.txt`, `manifest.json`, `songs/<song id>.cho`, `setlists/<setlist id>.zbs`). |
| 0.8 | 2026-10-26 | Depends on FRD v0.14 (Q3 resolved: the default library is `github.com/pe1mew/Zangbundel-bibliotheek`). The app holds the default library's URL as a constant (`app/library/DefaultLibrary`); no decision changed. |
| 0.9 | 2026-10-26 | Depends on FRD v0.15 (FR-NET-01 and FR-NET-03 widened to setlist addresses); no other change. |
| 0.10 | 2026-10-26 | Depends on FRD v0.16 (FR-BLE-18: the setlist's songs are broadcast ahead; FR-SING-05 amended); no other change. |
| 0.11 | 2026-10-26 | Depends on FRD v0.17 (FR-SING-05: the reception view is a hidden feature, opened by a long press only); no other change. |
| 0.12 | 2026-10-26 | Depends on FRD v0.18 (requests, likes and the delegate role moved to phase 2); no other change. |
| 0.13 | 2026-10-27 | Section 5.4, with BLE protocol v0.39 and guiDesign D-67 built: the resume record also holds `ts`, the setlist as started, the positions pushed and the current position, and is rewritten on every push and every 30 s; the window counts from its last write; ending deletes it at once rather than after the 60 s end phase, so a leader that dies while ending is not offered an ended gathering. The record's code is `ResumeRecord` in `core/protocol` and `ResumeStore` in `platform/storage`. Assessment SP-27. No decision superseded. |
| 0.14 | 2026-10-27 | Section 5.4, with BLE protocol v0.40 (guiDesign D-58): the resume record holds the setlist as it stands, which may change during the gathering, and is rewritten on every setlist change too. No decision superseded. |
| 0.15 | 2026-10-27 | A-14 built: the Wi-Fi update check as `LibraryUpdateWorker` (once a day on an unmetered network, the first run as soon as it is switched on); section 9's manifest list gains `WAKE_LOCK` and `RECEIVE_BOOT_COMPLETED`, which WorkManager brings (assessment SP-29). No decision superseded. |
| 0.16 | 2026-10-27 | Depends on FRD v0.19 (FR-DATA-09). The statistics row of the data lifecycle table names its table and requirement; the statistics export is dropped from kotlinx-serialization-json's uses, since the built export writes its fixed JSON by hand (`CampfireRecord`). |
| 0.17 | 2026-10-27 | A-18 built (FR-DIST-05, guiDesign D-84): the copy, its name, and why it outlives the share sheet. |
| 0.18 | 2026-10-27 | A-20 built: the field-test log, its consent screen, its export, and the `fieldtest` build's debug-key fallback without a keystore. |
| 0.19 | 2026-10-27 | Section 8: the transitive artefacts named, and JUnit 5 under Jazzer with its licence (release checks G-06 and G-09). The fuzz targets of section 10 are built as a `fuzz` source set in `core/songformat` and `core/protocol` (test plan 3.4 as of v0.12). |
| 0.20 | 2026-10-27 | A-06: the leader's one notification question built. |
| 0.21 | 2026-10-27 | A-19: R8 9.1.57 pinned for Kotlin 2.4; the fieldtest build's signature follows `keystore.properties`. |
| 0.22 | 2026-10-27 | A-19 section 9, reproducibility: native libraries keep their debug symbols, since stripping depended on an installed NDK; VCS info is on and records no repository (it said off); the GitHub APK is signed with apksigner 34, v2 and v3 only. CI checks the F-Droid store metadata. |
| 0.23 | 2026-10-28 | Depends on FRD v0.20 (Q2 and Q4 closed, Q11 further resolved: open questions the design had already answered). Q1 partly answered from the internal tests: one APK from Play, a shared copy installs as an update; Play updating a shared copy is still open. |
| 0.24 | 2026-10-28 | Depends on FRD v0.21; no other change to the design. Q2 closed (fdroid scanner accepts the prebuilt native libraries), Q5 deferred to the iOS phase. |
| 0.25 | 2026-10-28 | Depends on FRD v0.22 (FR-LANG-08). A-16 amended: the language setting through AppCompat's per-app locale with `autoStoreLocales` for Android 8 to 12, the `app_languages` list, and a language under review in the debug source set only (guiDesign D-80). |
| 0.26 | 2026-10-28 | Depends on FRD v0.23. A-23 added: the review release with the languages under review, for Play's internal-testing track only. |
| 0.27 | 2026-11-04 | Depends on FRD v0.24 and song format v0.18. A-24 added: library packages read in `core/songformat`, their `libraryId` stored unchanged, the device memory in the database, and the Share and Open intent filters with strict dispatch in `MainActivity` (assessment SP-37). No new permission. |
| 0.28 | 2026-11-06 | Depends on FRD v0.25. A-25 added: the app update check reads GitHub's latest release through `HttpsFetcher` on a tap, compares the version and opens the installing store (FR-GEN-09, guiDesign D-86, assessment SP-38). No new permission. |
| 0.29 | 2026-11-06 | Depends on FRD v0.26 and song format v0.21. A-26 added: library packages carry a format 1.1 view, which the package reader checks against the manifest (VIEW-01 to VIEW-03); signatures with raw Ed25519 keys through an injected verifier; W013 for every unsigned library. A-26 supersedes A-24's refusal of UUID-form ids on the archive path. |
| 0.30 | 2026-11-28 | A-27 added, superseding A-05 and closing Q5: the core becomes Kotlin Multiplatform with a SwiftUI app on top (the owner's decisions in `design/proposals/2026-11-28-ios-preparation.md` section 9). `core/model` and `core/songformat` are converted; section 4 and section 8 say so. Q6 added: CI and the F-Droid container with the plugin applied. Assessment SP-44. |
| 0.31 | 2026-11-29 | A-28 added, extending A-27: `core/protocol` is converted; a lock of our own (`expect class Lock`) instead of the coroutine `Mutex`, confirmed by the owner; the shared helpers in `core/model`'s `Portable.kt`; twelve protocol test classes run on every platform. Section 4 and section 8 say so. Assessment v0.36 (SP-44). |
| 0.32 | 2026-11-29 | Q6 closed: with all three core modules converted, CI on Linux, `./gradlew check` on the Windows PC and F-Droid's build container build and verify unchanged, the container fetches no Kotlin/Native compiler, and its APK equals CI's and the Mac's (`design/test-results/2026-11-29-multiplatform-protocol.md`). No decision changes. |
| 0.33 | 2026-11-29 | A-29 proposed and built as the working assumption: the iOS app in `ios/`, linking the core as `ZangbundelCore.framework` from the new module `core/framework`; a development shell that runs the conformance corpus on the device. Section 4 shows both. Assessment v0.37 (SP-45). |
| 0.34 | 2026-11-29 | A-29 decided by the owner as proposed ("Accept A-29"), after the shell passed the corpus in the simulator, on the iPhone XR and on CI. No change to its content. |
| 0.35 | 2026-11-29 | A-30 and A-31 added, the owner's decisions of the same day: on an iPhone the transport is Kotlin in the new module `platform/apple`, crypto is libsodium through a binding from Maven Central, and an iPhone may lead in phase 1. The singer's half is built and runs on the iPhone XR against an Android leader. Section 4 and section 8 say so. Assessment v0.42 (SP-48). |
| 0.36 | 2026-11-29 | A-31: the binding accepted by the owner ("Accept the binding"). No change to its content. |
| 0.37 | 2026-11-29 | A-32, accepted by the owner the same day ("Accept A-32"): on an iPhone the singer's name is a file in the app's own folder that is kept out of backups, and the join code is stored nowhere (assessment SP-49). Section 6 gets the iOS row. A-10 to A-12 are unchanged. |
| 0.38 | 2026-11-29 | A-28's open point closed: the engine and simulation tests of `core/protocol` also run natively, from `src/engineTest`, with the simulated radio compiled from `core/testing`'s source and the crypto of `platform/apple`. `core/testing` stays a JVM module. No decision changed. |
| 0.39 | 2026-12-01 | A-33: the iOS app's texts are generated from the Android string files (decision 5 of `design/proposals/2026-11-29-ios-specification.md`, left by the owner to the session). Decided, not built. |
| 0.40 | 2026-12-01 | A-34 (owner): the iOS app only sings. An iPhone does not lead until it can broadcast as an Android phone does, and the iOS app has no libraries and nothing else a singer does not need. Supersedes decision 2 of 2026-11-29 ("an iPhone may lead in phase 1"), which A-30 quotes. |
| 0.41 | 2026-12-01 | Depends on FRD v0.27, which carries A-34 into the requirements (FR-BLE-08 amended); no other change. |
| 0.42 | 2026-12-02 | A-33 built: `scripts/ios-strings.py` writes the iOS string catalogs from the Android string files and `ios/strings/`, CI checks them, and the iOS screens take their texts by key. As-built note under A-33. |
| 0.43 | 2026-12-02 | Depends on FRD v0.28 (three requirements for the iOS singer); no decision changes. |
| 0.44 | 2026-12-02 | Depends on FRD v0.29 (FR-BLE-19 amended); no decision changes. |
| 0.45 | 2026-12-04 | A-35 added, the owner's decision on issue 11: a phone with one advertising instance leads, in degraded mode. It supersedes the clause of A-01 that such a phone can join but not lead. A-32's five bullets and its reason, which had come to stand after A-34, are back under A-32; none of their text changed. |
| 0.46 | 2026-12-04 | Section 7, the protocol implementation map, brought up to date against BLE protocol v0.64: it still said singers accept both beacon encodings, named DEFLATE alone under 7.3, said the set count is remembered per device, that `core/protocol` asks `LibraryRepository` for a local song and that `platform/ble` enforces the slots, none of which the code does, and had no row for the erasure code, the list rule, the restart after Bluetooth, the singer's and the leader's procedures, Transfer, or iOS. The module tree of section 4 follows for `core/protocol` and `platform/apple`. No decision changes. The header's "Depends on" line names a version for the FRD only: the versions it gave for the other documents (BLE protocol v0.13, song format v0.21, GUI design v0.12, assessment v0.4) had not been kept and nothing checks them (the owner, 2026-12-04). |
| 0.47 | 2026-12-04 | A-35 gets a note of what was seen on the phone of issue 11 the same day: the failure is recognised and shown, the advice to switch Quick Share off did not help, and the text no longer gives it (guiDesign v0.76). No decision changes. |
| 0.48 | 2026-12-04 | A-33 extended, the owner's answer to point 2 of the iOS look proposal: the iOS app's shared assets (icon, launch screen, backdrop, palette, fingerprint words) are generated from the Android and design files by `scripts/ios-assets.py`, as its texts are, with the icon's PNG committed beside its SVG. A-33's text on the strings is unchanged. |
| 0.49 | 2026-12-04 | A-33's note on the shared assets: the iOS icon and launch artwork are rendered from the Android launcher icon, at the owner's word, no longer from the master SVG. No decision changes. |
| 0.50 | 2026-12-04 | A-36: on an iPhone the lyric page's theme and text size are kept beside the name (FR-DISP-05), narrowing A-34's "nothing but the singer's name". |
| 0.51 | 2026-12-04 | Depends on FRD v0.30 (FR-DATA-01 amended): section 6's row for a running gathering says the received documents go when the singer leaves, the page staying readable after an end until then. No decision changes. |
| 0.52 | 2026-12-04 | Depends on FRD v0.31 (FR-GATH-09 amended); no decision changes. |

---

## 1. Introduction

### 1.1 Purpose

The FRD says what the app must do; the protocol, the song format and the GUI design say what goes over the air, what a library looks like and what the user sees. This document says **how the app is built**: the language and toolkit, how the code is split into modules, which component runs where at run time, where data lives and when it is deleted, which libraries the app may depend on, how it is built and released, and how it is tested. It answers what the other documents leave to "the architecture document": the minimum Android version and tablets (FRD Q7), the shareable package (FRD constraint 12, Q11), module boundaries and the Android/iOS strategy (FRD section 19, NFR-PORT-01), the on-device storage model and the fetch code (song-format sections 1.2 and 12.7), git or archives only (song-format Q13), the validator's home (song-format Q11) and the toolkit (guiDesign section 1.2).

### 1.2 Scope

In scope: the Android app of phase 1 (P1), with room left for karaoke (P2) and instruments (P3), and the structure that keeps an iOS app possible later. Out of scope: the wire format (`design/ble-protocol.md`), the file formats (`design/song-format.md`), screens and texts (`design/guiDesign.md`), Play and F-Droid operations (`docs/RUNBOOK.md`, `docs/FDROID-RUNBOOK.md`), and field-test scenarios (`design/test-plan.md`).

### 1.3 Decision status

Every decision is numbered **A-nn** and carries a status. **Fixed** means it was already decided elsewhere and is repeated here so the build follows it; the source is named. **Proposed** means this document recommends it and the owner decides; until then it is the working assumption, and changing it later costs what the *Why* line says. **Decided** means the owner accepted a proposal, on the date given. A decision is never renumbered; a replaced one is marked *Superseded* and kept.

---

## 2. Constraints that shape everything

| Constraint | Source | Consequence for the architecture |
|---|---|---|
| Users are under 18; secure and private by design | FRD 2.6, assessment S1–S7, P1–P8 | No server, no account, no component that talks to the internet on its own, everything received is untrusted and bounded, personal data lives only for a gathering. |
| Free software in every channel | CLAUDE.md, FDROID-RUNBOOK Step 2 | Every dependency FLOSS and from Maven Central or Google's Maven repository; no Google Play Services, Firebase, ML Kit, Play Core or Play Integrity; one build for Play and F-Droid. |
| Everything in a gathering works over BLE | FR-BLE-01, FR-BLE-02 | The gathering engine has no network path; the network module is used only for libraries (FR-NET-01). |
| Minimum SDK 26, target SDK 36, application ID `nl.pe1mew.zangbundel.app` | RUNBOOK Decisions | `startAdvertisingSet` (API 26) is available everywhere; the permission model differs below and above API 31. |
| Business logic separate from Android UI and BLE | NFR-PORT-01, NFR-TEST-01 | Library, parsing, gathering state and protocol live in modules without Android dependencies and run against a simulated transport. |
| Hostile input everywhere | NFR-SEC-04 | Every parser has explicit size, count, depth and time bounds and is fuzz-tested; a parse failure is a failed reception, never a crash. |
| Reproducible, pinned build | NFR-SEC-05, FDROID-RUNBOOK Step 7 | Pinned toolchain and dependencies with verified checksums; no timestamps or machine paths in the output. |
| Four hours of leading on one battery | NFR-PERF-02 | The radio duty cycle is set by the protocol; the app adds nothing that wakes the phone: no polling, no background work during a gathering besides the engine. |

---

## 3. Decisions

### 3.1 Platform and toolkit

**A-01 — Android first, API 26 to 36.** *Fixed (RUNBOOK Decisions).* Phase 1 is Android phones and tablets, minimum SDK 26 (Android 8.0), target SDK 36, application ID `nl.pe1mew.zangbundel.app`. A device without multiple advertising sets or without peripheral mode can join but not lead (FRD constraint 1, guiDesign D-24). This answers the first half of FRD Q7. *(v0.45: for a device without multiple advertising sets this is superseded by A-35.)*

**A-02 — Tablets use the phone layouts in phase 1.** *Decided 2026-10-22 (owner).* Compose layouts are written for width classes, so a tablet gets the phone screens with more room (larger margins, a wider lyric column, the songbook list and a song side by side where guiDesign already allows two panes). No tablet-only screens, no 2560 × 1600 backdrop export (guiDesign Q2), no lead-sheet layout before P3 (FR-INST-07). *Why:* the users are phones around a fire; tablet layouts double the screens to test. Revisit if field tests show leaders on tablets. Answers the second half of FRD Q7 and guiDesign Q2.

**A-03 — Kotlin, Jetpack Compose with Material 3, one activity.** *Decided 2026-10-22 (owner).* The app is written in Kotlin. The UI is Jetpack Compose with Material 3, themed with the palette of guiDesign section 9, in a single activity with Compose navigation. The system splash comes from `androidx.core:core-splashscreen` (guiDesign D-05), edge-to-edge from `enableEdgeToEdge()` (guiDesign section 7). *Why:* Compose is the platform's current toolkit, is Apache 2.0 from Google's Maven repository, handles the theme switch, text sizes, rotation (FR-DISP-04, guiDesign D-42) and font scaling (NFR-ACC-02) with little code, and its state model matches the engine's flows (A-06).

**A-04 — Pure-Kotlin core modules, Android only at the edges.** *Decided 2026-10-22 (owner).* The code is split into Gradle modules (section 4). Song format, protocol, gathering logic and their models are Kotlin/JVM modules with no Android dependency; Android BLE, storage, networking and UI are separate modules that implement the core's interfaces. *Why:* NFR-PORT-01 and NFR-TEST-01 ask for exactly this; it also makes the core testable at JVM speed and fuzzable (NFR-SEC-04).

**A-05 — iOS later, decided at the start of the iOS phase.** *Decided 2026-10-22 (owner).* Nothing is built for iOS in phase 1. The core modules are written so they can become Kotlin Multiplatform modules later: they use the JVM only through a short, named list of platform calls (Unicode NFC normalisation, SHA-256, raw DEFLATE, ZIP reading, the secure random source, the crypto interface of A-09), each behind a small interface or confined to one file. At the start of the iOS phase the owner chooses between a shared Kotlin Multiplatform core with a SwiftUI front end and a native Swift implementation; either way the conformance corpus (A-21) proves both apps agree byte for byte. The protocol and file formats are already platform-neutral (FR-BLE-08, guiDesign D-75: nothing language-dependent goes over BLE). Whether iOS shares the Android string source is decided then (guiDesign D-76). *Why:* committing to Multiplatform now adds build complexity to an Android-only phase; keeping the core free of Android makes the later choice cheap.

### 3.2 Runtime structure

**A-06 — One gathering engine, owned by a foreground service, run as a single-threaded actor.** *Decided 2026-10-22 (owner).* A `GatheringService` (foreground service, type `connectedDevice`) is started when the user starts or joins a gathering and stopped when it ends, for leader and singer alike. It owns the one `GatheringEngine` of the process: the leader or singer state machine from `core/protocol`, the transport, the timers and the ephemeral gathering store (A-12). All engine state is changed on one coroutine dispatcher confined to a single thread; BLE callbacks, timer expiries and UI commands are posted to it as events, so the protocol code never needs a lock. The engine publishes its state as `StateFlow`s; screens observe them through ViewModels and send commands back. The service's notification is silent and low-importance, opens the app and has no actions; it is the only notification the app shows (guiDesign D-68 rules out others). Its text is fixed and neutral in the app language, *Kampvuur actief* / *Campfire running*. It never shows the gathering name, a song title, a count or a display name, and its lock-screen (public) version is the same text (assessment SP-17). The app asks for `POST_NOTIFICATIONS` (Android 13+) only from a leader, once, at the first start of a gathering, after the plain-language explanation of FR-GEN-05. It never asks a singer. *(Built 2026-10-27, found missing by release check G-10:)* on Android 13 and later, while the permission is not granted, the first *Starten* (guiDesign D-25) shows the explanation, records that the question was asked (`AppSettings.notificationAsked`) and opens Android's question; the gathering starts after either answer, and the question never comes again. Without the permission the service runs unchanged: Android only hides the notification from the shade (assessment SP-18). *Why:* FR-GATH-15 needs the leader's beacon to survive the screen turning off, and Android allows that only from a foreground service. For singers the lyric view keeps the screen on (FR-DISP-07), but a singer who locks the phone should not lose the gathering; the same service covers both roles with one code path. Whether singers need it is field-test question Q3 of this document.

**A-07 — The transport is the protocol's four primitives.** *Decided 2026-10-22 (owner).* `core/protocol` talks to the radio only through a `Transport` interface with the primitives of ble-protocol section 15.3: advertise (set, bytes), scan results (bytes, RSSI), connect and disconnect, and read, write and notify (UUID, bytes), plus the capability queries the leader needs (number of advertising sets, extended advertising, maximum advertising data length). `platform/ble` implements it on Android; `core/testing` implements it as a simulated radio with loss, duty cycle, slot limits and latency for 50 virtual singers. The Android rules of the protocol (one scan started per gathering and never restarted, notifications serialised on `onNotificationSent`, status 133 expected, MTU requested first) live in `platform/ble` and nowhere else. *Why:* NFR-TEST-01, and it keeps Android's BLE quirks out of the protocol logic.

**A-08 — CBOR stays, encoded by a small bounded codec of our own.** *Decided 2026-10-22 (owner).* The protocol keeps CBOR (answering ble-protocol Q5: no switch to Protocol Buffers; the payload tables are written and the encoding is compact enough). `core/protocol` contains its own codec for the subset the protocol uses: unsigned and negative integers, byte and text strings, arrays, maps, booleans and null, definite lengths only, preferred serialization on encode. The decoder rejects indefinite lengths, tags, floats, duplicate map keys and nesting deeper than 8, and is given the payload's size limit before it starts (ble-protocol section 9.1 limits). Signatures are verified over the received body bytes, so no re-encoding is needed for verification. *Why:* the protocol names Jackson or cbor-java as options; a few hundred lines of our own give exact control over bounds (NFR-SEC-04), one dependency fewer (NFR-SEC-05), a codec the fuzzer can cover completely, and no JVM-only library in the core (A-05).

**A-09 — Cryptography through libsodium, behind an interface.** *Fixed (ble-protocol section 8.4 and Q15, FDROID-RUNBOOK Step 2).* Ed25519 signatures, X25519 key pairs and `crypto_box_seal` come from libsodium through `lazysodium-android` on the phone and `lazysodium-java` in JVM tests. The core sees only a `Crypto` interface (sign, verify, key pair generation, seal, open, SHA-256, random bytes from the platform's CSPRNG). *Why:* the protocol requires byte-identical libsodium behaviour, and libsodium is what an iOS app would use too. The F-Droid scanner check on the native library is open question Q2 of this document.

**A-10 — Own song-format parser in the core.** *Fixed (song-format section 2.2).* `core/songformat` holds the ChordPro-profile parser, the canonicaliser and content hash (section 8), the canonical line list (9.1), the library file (4), the validation report with its codes (11), the setlist parser and resolver (13) and the archive reader (12). It does not depend on any ChordPro library. JSON files are read with kotlinx-serialization into plain data classes with unknown fields ignored (section 10.1).

### 3.3 Libraries, storage and network

**A-11 — Libraries arrive as release archives or snapshots; no git client.** *Decided 2026-10-22 (owner).* The app imports a library from a release archive (`.zbl`) found through the library's `releases.json`, from a file the user picks (`.zbl` or a snapshot `.zip`, FR-LIB-16), or from a URL to either. It does not clone git repositories. FR-LIB-17 is met by the archive manifest's `revision` and `source`; FR-LIB-10 and FR-LIB-11 allow an "equivalent download of a chosen branch or tag" (song-format section 12.1). *Why:* a git client (JGit) is large, brings its own parsers of hostile input, and gives nothing an archive does not for a user who wants the latest release; maintainers who want instant updates cut a release, which the library repository's workflow already does. Answers song-format Q13.

**A-12 — Storage: one database, canonical files, and a separate ephemeral gathering store.** *Decided 2026-10-22 (owner).* Section 6 has the full model. In short: a Room (SQLite) database holds the library index, song metadata and an FTS4 search table, setlists, gathering memories, per-song usage (guiDesign D-52) and the opt-in statistics (D-60). Canonical song files of an installed library revision sit in app-private files; an import or update is written to a staging directory and swapped in one database transaction (FR-LIB-15). Everything that belongs to a running gathering (received documents and songs, the singer table, tokens, keys, requests, resume data) lives only in memory and in `noBackupFilesDir/gathering/`, and is deleted at the end of the gathering (on a singer's phone when the singer leaves, the page staying readable after an end until then; FRD v0.30) and, as a backstop, at every app start once the resume window has passed (FR-DATA-01, FR-DATA-06, FR-DATA-08). Settings are a DataStore preferences file.

**A-13 — No backup and no device transfer of app data.** *Decided 2026-10-22 (owner).* `android:allowBackup="false"`, `android:fullBackupContent="false"` and data-extraction rules that exclude every domain from cloud backup and device-to-device transfer. *Why:* NFR-PRIV-02 allows either exclusion or no backup; excluding selectively is easy to get wrong when a file is added later. The cost is that a new phone re-imports its libraries, which takes a minute and needs no account. Closes assessment SP-05 at the configuration level.

**A-14 — Network: the platform's HTTPS client, user-initiated, with a fixed user agent.** *Decided 2026-10-22 (owner).* `platform/net` downloads release indexes and archives with `HttpsURLConnection`: HTTPS only, certificate validation by the platform, no redirect to `http`, a conditional GET for the index (song-format 12.7), the size shown before the download (FR-NET-04), a hard size cap while streaming, SHA-256 verified before the archive is opened. The user agent is the fixed string `Zangbundel/<versionName>`, because the platform's default names the phone model. Downloads start only from a user action (FR-LIB-12, FR-NET-02); the opt-in automatic check on Wi-Fi (FR-LIB-13) is the one scheduled job, run by WorkManager with an unmetered-network constraint, and it only checks and notifies inside the app, never installs. *Why:* one download type does not justify OkHttp; fewer components that can open a socket make NFR-SEC-03 easy to review.

**A-15 — QR codes are generated, never scanned, in 1.0.** *Decided 2026-10-22 (owner).* The join QR code and the store QR code are generated with ZXing core (QR encoder only). Singers scan with the phone's camera app, which opens the join link (FR-GATH-23, RUNBOOK Step 5); the app has no camera permission. Pasting a library URL replaces scanning it (guiDesign D-50). An in-app scanner, if ever added, uses ZXing and asks for the camera permission only when tapped.

### 3.4 Language, sharing and dependencies

**A-16 — Android string resources, English default, Dutch in `values-nl`.** *Fixed (guiDesign D-76 to D-78).* Implemented with `values/strings.xml` (English, the fallback) and `values-nl/strings.xml` (Dutch, primary), `locales_config.xml`, and AppCompat's per-app locale API so the in-app language setting works from API 26 up (FR-LANG-03). Lint's `MissingTranslation` and `ExtraTranslation` are errors in every build, and the pseudo-locales are enabled in debug builds (D-78). Generated song labels come from the same resources (song-format section 7, guiDesign D-77). Sorting uses `java.text.Collator` for the app locale with the leading-article rule of FR-LANG-07. *(Amended 2026-10-28, v0.25:)* the choice in *Taal* (guiDesign D-76) is set with `AppCompatDelegate.setApplicationLocales`; the manifest declares AppCompat's `AppLocalesMetadataHolderService` with `autoStoreLocales`, so Android 8 to 12 keep the choice across starts (13 and later keep it in the platform). The languages a build offers are one list, the `app_languages` array, next to `locales_config.xml`. A language under review (FR-LANG-08, guiDesign D-80) has its strings, its `locales_config.xml` and its `app_languages` in `app/src/debug/res`, which override the main ones in debug builds only; lint's missing-translation check covers it there.

**A-17 — Few dependencies, all listed, manual dependency injection.** *Decided 2026-10-22 (owner).* Section 8 lists every allowed dependency with its purpose. Objects are wired by hand in one `AppContainer` created by the `Application` class; there is no Hilt or Dagger. Adding a dependency means adding a row to section 8 in the same change, with its licence and whether it can open a network connection (NFR-SEC-03). *Why:* every dependency is reviewed per release (NFR-SEC-05) and must pass the F-Droid rules; a short list keeps that review real.

**A-18 — Every install is one APK, so the app can share itself.** *Decided 2026-10-22 (owner).* The App Bundle disables splitting by language, density and ABI (`bundle { language { enableSplit = false } … }`) and has no dynamic feature modules. Play then installs a single base APK signed with the owner's app signing key, the same key as the GitHub and F-Droid APKs (RUNBOOK Decisions). *Share the app* (FR-DIST-05) copies the installed APK (`applicationInfo.sourceDir`) to the cache and hands it to the share sheet through a `FileProvider` with type `application/vnd.android.package-archive`, which offers Quick Share and Bluetooth; it is offered only when `splitSourceDirs` is empty, and otherwise falls back to the store link (FR-DIST-04). It never goes over the gathering's BLE (FR-DIST-08) and needs no install permission (RUNBOOK Step 5). The app shares only its own installed file, never an APK it received. The About screen shows the short fingerprint of the app signing certificate (`57:86:7B:…:9B:10`), so an adult can compare a shared copy with the one in the README (assessment SP-20). *Why:* FRD constraint 12: a set of split APKs cannot be installed by a receiver without an installer app. The price is a larger download, mostly the native crypto library for four ABIs; the app ships no other native code and few images. Answers FRD Q11's first part; the store-update part is Q1 of this document. *(As built, v0.17:)* `AppPackage` in the app module; *Delen zonder internet* on the install panel (guiDesign D-84). The copy is named `zangbundel-<versionName>.apk`, replaces any earlier `.apk` in the share directory and is not deleted when the share sheet closes, because Quick Share or Bluetooth may read it later; "remove all data" clears the cache with it. Measured on the A52: the copy is byte-identical to the installed `base.apk`, and it installs on a second phone. Q1 stays open until the first Play install.

### 3.5 Build, logging and testing

**A-19 — One pinned, reproducible build; three build types.** *Decided 2026-10-22 (owner), following FDROID-RUNBOOK Step 7.* Section 9 has the details: Gradle wrapper, Android Gradle Plugin, Kotlin, JDK major, build tools and every dependency pinned in a version catalog, with checksums in `gradle/verification-metadata.xml`; no product flavours (one build for Play and F-Droid); build types `debug`, `release` and `fieldtest`; no timestamps, machine paths or VCS information in the output; dependency metadata blocks disabled; `versionCode` and `versionName` literal in `android/app/build.gradle.kts`. *(Amended 2026-10-27, v0.21:)* R8 9.1.57 is pinned on the root build script's classpath (`libs.r8`) over the R8 8.13 that AGP 8.13.2 bundles: Kotlin 2.4 needs R8 9.1.29 or newer, and the older one could not read its metadata (`design/test-results/2026-10-27-r8-9-1.md`). Drop the pin when AGP's own R8 is new enough. With `keystore.properties` present, `fieldtest` is signed with the upload key, so it cannot update a copy signed with the debug key.

**A-20 — Logging never carries personal data; field logs only in the field-test build.** *Decided 2026-10-22 (owner).* All logging goes through one small wrapper. In `release`, verbose, debug and info calls are removed by R8, and warnings and errors may carry codes and counts but never a display name, request text, token, key, gathering name or song text (NFR-SEC-03). The `fieldtest` build type additionally writes radio figures (sets opened, frames repeated and repaired, connection attempts and failures, RSSI bands, battery level over time) to a local file the tester exports by hand through the share sheet, the logging test build of assessment SP-16 route 2. It has its own application ID suffix `.fieldtest`, so it never replaces or reads the store app's data. It is never uploaded to Play or F-Droid. Its file holds only the SP-16 data set plus the battery level, never a name, a gathering name, a token, a key, a song text or a device address. It is installed only on phones of consenting adult testers named in the test plan, never on a child's phone, and the test plan carries the consent text (assessment SP-22). No crash reporter exists in any build. *(As built, v0.18:)* `FieldLog` and `FieldConsentScreen` in `src/radiocheck`, with no-op stand-ins in `src/release`; the code is compiled into `debug` too but writes only in the `.fieldtest` app, and only after the tester tapped *Ik doe mee* on the consent screen of test plan 5.5, which comes before anything else (*Niet meedoen* closes the app). The file is `noBackupFilesDir/fieldtest/log.jsonl`, one JSON object per line, at most 4 MiB: per session a `start` line (role, date, Android major version and SDK level, the radio's capability flags, app and protocol versions; for a leader also whether it was resumed, the sets opened and the connection limit), a `sample` line every minute and an `end` line, each with the time from the session's start, the battery level and whether the phone charges; a leader's lines add the singer count, frames sent, repairs served and their bytes, the peak of connections and those refused; a singer's add its repairs and failed repairs, its carrier and its state. Signal-strength bands and connection attempts are not measured yet. *Log delen* on the radio check shows the file and then hands it to the share sheet; *Log wissen* deletes it. Without `keystore.properties` the `fieldtest` build is signed with the debug key, so a developer can install it; with it, with the owner's key.

**A-21 — Five test layers, with a conformance corpus shared across implementations.** *Decided 2026-10-22 (owner).* Section 10: JVM unit tests of the core; a conformance corpus of song, setlist, archive and protocol test vectors with expected canonical bytes, hashes, line lists and error codes, which the app's tests and the library repository's validator both run; protocol simulation over the simulated transport with 50 virtual singers; fuzzing of every parser of untrusted input; and instrumented and field tests on real phones.

**A-22 — The command-line validator and release tool live in the library repository.** *Fixed (existing).* `validate.py` and `release.py` in `github.com/pe1mew/Zangbundel-bibliotheek` implement song-format sections 11 to 13 for maintainers and CI. The app has its own Kotlin implementation of the same rules in `core/songformat`; the two are kept in step by the conformance corpus (A-21), not by sharing code (the library's scripts carry a different licence). Answers song-format Q11.

**A-23 — A review release with the languages under review, for Play's internal track only.** *Decided 2026-10-28 (owner).* The languages under review (FR-LANG-08) have a resource folder of their own, `app/src/review/res/`: the strings, the word lists, the language list and `locales_config.xml`. Debug builds always include it. The release build includes it only with `-PreviewVersionCode=YYYYMMDD9n`, which also sets that versionCode and appends `-review` to the version name (`app/build.gradle.kts`). That bundle is signed with the upload key and goes to the internal-testing track only: it is never tagged, never promoted to another track, and never put on GitHub or F-Droid. Without the property the release build is unchanged, byte for byte: on 2026-10-28 it was identical to the 0.2.0 build apart from the signature. A review versionCode ends in 90 to 99, so every regular release of a later day is higher; internal testers keep the review release until then. German texts of the radio check stay in `src/debug`, because the release build has no radio check. *Why:* the German reviewer lives in Switzerland. The CI review build needs a downloaded APK and is debuggable (assessment SP-35); the internal track reaches named testers through Play, with release settings.

**A-24 — Libraries also arrive as library packages, and from other apps.** *Decided 2026-11-04 (owner), approving `design/proposals/2026-11-04-library-package-id-and-file-type.md`.* Extends A-11, which stays in force; supersedes nothing.

- **Reader.** A library package (FR-LIB-08, `song-format.md` 12.11, the library manager's FDS) is read in `core/songformat` beside the archive reader. It uses the same ZIP reader and bounds (A-08, A-10) and adds parsers for `manifest.json` and `manifest.sig`. The format is told apart by content, and the package is validated whole: any error refuses it (FR-LIB-07).
- **Library id.** `libraryId` is stored unchanged as the library id. `LibraryId` and the database need no change, since a UUID fits `isValidId`. The archive and snapshot path refuses an id of the UUID form (L006). The library manager's device memory (key or "unsigned", and version, per `libraryId`) is a table in the Room database of A-12, kept when a library is removed. The data-extraction rules of A-13 exclude it like everything else.
- **Intent filters on `MainActivity`.** SEND for `application/vnd.zangbundel.library+zip`, `application/zip`, `application/x-zip-compressed` and `application/octet-stream`. VIEW for `content:` URIs of the library type. VIEW for `content:` URIs whose path ends in `.zbl`, with any of the generic ZIP types: `pathSuffix` from API 31, three `pathPattern`s for 26 to 30. The filter XML is in the approved proposal, section 3.2.
- **Not registered:** VIEW for every ZIP or `octet-stream` file, the `file:` scheme, or `SEND_MULTIPLE` (FR-LIB-18).
- **Dispatch.** `MainActivity` sorts what arrives by action and scheme: join links (`https` on the join path, `zangbundel://j`) go to the join; a `content:` library goes to the library screen's import flow; anything else is ignored. The checks of assessment SP-37 come first.
- **Reading.** The bytes come from `readPicked` with the cap of 12.7, so the picker and an intent share one path.
- **No new permission.**

*Why:* libraries are passed around by messaging apps and e-mail (FDS D-21). Share is the one route that does not depend on what the sending app tells Android about a `.zbl`, which Android itself does not know. A file picker stays the documented route until device test D-09 shows which channels open the app with a tap.

**A-25 — The app update check reads GitHub's latest release.** *Decided 2026-11-06 (owner), issue #6.* Extends A-14, which stays in force; supersedes nothing. FR-GEN-09, guiDesign D-86.

- **Request.** `AppUpdateCheck` in `platform/net` makes one GET to `https://api.github.com/repos/pe1mew/Zangbundel/releases/latest`, through `HttpsFetcher`: HTTPS only, fixed user agent, no cookies, no token, no other header. The call is started only from the button on *Over* and never retried. That endpoint never returns a draft or a pre-release, so a release being prepared, or a review release (A-23, Play's internal track only), never shows.
- **Answer.** The body is untrusted (assessment SP-09) and read with a cap of 256 KiB:
  - `tag_name` MUST match `v?<major>.<minor>.<patch>`;
  - `html_url` is used only when it starts with `https://github.com/pe1mew/Zangbundel/releases/`, and otherwise falls back to `https://github.com/pe1mew/Zangbundel/releases/latest`;
  - nothing else in the answer is used or shown.
- **Comparison.** The installed `versionName`, with any suffix such as `-review` cut off, against the tag, by the three numbers.
- **Where the app came from.** `PackageManager.getInstallSourceInfo` (API 30 and later) or `getInstallerPackageName` (earlier) names the installer. This is a question about the app itself and needs no permission or `<queries>` entry.
  - `com.android.vending` → `https://play.google.com/store/apps/details?id=<package>`;
  - the F-Droid client and its known alternatives (`org.fdroid.fdroid`, `org.fdroid.basic`, `com.looker.droidify`, `com.machiav3lli.fdroid`) → `https://f-droid.org/packages/<package>/`;
  - anything else, or none → the release page from the answer.

  The link opens with `ACTION_VIEW`, so the store app takes it when installed and the browser otherwise.
- **No new permission:** `INTERNET` is already declared (RUNBOOK Step 5).

*Why:* the GitHub release is the one source of truth the owner wanted. It is written by the release process already, so there is no second file to keep up to date. The documented API is preferred over reading the redirect of `releases/latest`, which relies on GitHub's web pages. Play's in-app update API is excluded: it belongs to Play Core (CLAUDE.md, free software).

**A-26 — Library packages carry a format 1.1 view; every unsigned library gets W013.** *Decided 2026-11-06 (owner), approving `design/proposals/2026-11-06-backward-compatible-packages.md` (section 8); FRD v0.26, song format v0.20, the library manager's FDS draft 0.5.* Supersedes the sentence of A-24 that the archive and snapshot path refuses a UUID-form id: the reservation is withdrawn, and L006 accepts such an id again. The rest of A-24 stays in force.

- **Telling the formats apart.** `manifest.json` in the single top-level folder decides first: the file is a package, even though its view also holds a `zangbundel.json` there (FDS APP-02). Only without a manifest does the archive and snapshot path of A-11 take the file.
- **Reader.** The package reader in `core/songformat` reads the songs from `songs/<id>/<id>.cho` (FDS PF-12, STR-11). It reads the library from the manifest, never from the view.
- **View check.** It checks the view against the manifest (VIEW-01 to VIEW-03):
  - it builds the expected `zangbundel.json`, `LICENSE` and `setlists/set-<n>.zbs` from the manifest, as FDS PF-41 to PF-43 define them;
  - it compares them as parsed values for `zangbundel.json` and as bytes for the other two;
  - it runs the existing `zangbundel.json` checks (L002 to L006) over the view.

  Any difference refuses the package whole (FR-LIB-07).
- **Signature.** Ed25519 over the exact bytes of `manifest.json`, with the raw 32-byte key of FDS SG-05; a wrapped key is refused. `core/songformat` takes the verifier as a function argument, so it stays free of crypto code. The app passes libsodium's verify from `platform/crypto` (A-08), the same one the gathering's state record uses. The fingerprint (SG-20) is SHA-256 over the raw 32 bytes.
- **W013.** Added once, as a library-level warning, to the import report of every release archive, snapshot, `zangbundel.json` library and package without `manifest.sig`. It never changes whether the import goes ahead.
- **Shared library id.** A package and its view share one library id. A device that first imported the view as a snapshot, then the package, sees the same library: the package replaces the snapshot through the FDS decision table (8.3), and the URL rule of song-format 4.3 does not apply between them. The other way round, a release archive or snapshot carrying the id of an installed or remembered package is an unsigned copy of it. The import asks M-71 when the package was signed, and M-72 when not (song-format 4.3, assessment SP-39, the owner's decision).

*Why:* the owner wants older apps to keep working with new libraries, without the new integrity features, and new apps to read old libraries with only a small warning. The view is the one way an older app can read a package without an update. Checking it in new apps keeps it from becoming a way around the signature.

**A-27 — The core becomes Kotlin Multiplatform; the iOS app is SwiftUI on top of it.** *Decided 2026-11-28 (owner), approving `design/proposals/2026-11-28-ios-preparation.md` section 9 after the spike of its section 8.* Supersedes A-05 (the choice it deferred is taken) and closes Q5; A-04 stays in force, with "Kotlin/JVM" read as "common Kotlin" for the modules converted.

- **Shared core.** `core/model`, `core/songformat` and `core/protocol` are Kotlin Multiplatform modules with the targets `jvm` (what the Android modules consume, unchanged for them), `iosArm64`, `iosSimulatorArm64` and `macosArm64` (the last so the tests run natively on the Mac without a simulator). The iOS app's UI, BLE (CoreBluetooth), storage and crypto binding are native Swift. `core/model` and `core/songformat` are converted (2026-11-28); `core/protocol` follows, and until then it stays Kotlin/JVM and consumes the two as JVM libraries.
- **The platform seam.** A converted module is common Kotlin. What the platform must supply sits behind a few `expect` functions in one file per module (`core/songformat`: `Platform.kt` with NFC, NFD, SHA-256, CRC-32 and raw inflate), given in `src/jvmMain` by the Java calls the module used before and in `src/appleMain` by Foundation, CommonCrypto and zlib. Ed25519 stays outside the module, passed in as a function (A-26).
- **No behaviour change on Android, and no new library.** Everything else Java gave is written out in common code so that it reads the same bytes the same way everywhere: strict UTF-8 decoding, UTF-8 encoding (a surrogate without its pair becomes `?`, as Java does; the platforms' own encoders disagree on it), base64 as `java.util.Base64` reads it (the standard library's decoder refuses non-zero unused bits, which Java accepts), and the date-time of the release index as `OffsetDateTime.parse` reads it. `kotlinx-datetime` and `atomicfu` are not added; locks become the coroutine `Mutex` when `core/protocol` is converted.
- **Layout.** A converted module keeps its paths: common code in `src/main/kotlin`, the JVM tests in `src/test/kotlin`, the fuzz targets in `src/fuzz` (a JVM compilation). New beside them: `src/jvmMain`, `src/appleMain`, `src/commonTest` (runs on every target) and `src/appleTest`.
- **Tests that hold it.** `CorpusTest` runs the song, library, archive, setlist and package vectors through common code on every target; `PlatformEqualityTest` holds each platform to what the JVM gave at the edges the corpus does not reach (normalisation, case folding, the regular expressions used, UTF-8, hashing, inflating); `DifferentialTest` (JVM) holds the written-out code against the Java calls it replaced, on generated input. `check` runs the native tests on a Mac; on Linux and Windows the Apple targets are skipped and the JVM tests run as before (test plan 3.1, 3.2).
- **Build.** The Kotlin Multiplatform Gradle plugin and the Kotlin/Native compiler (`kotlin-native-prebuilt`) are build tools, pinned to the Kotlin version and verified like every artefact; nothing of them ships in the Android app. The compiler is recorded for macOS (generated) and for Linux and Windows (computed from the Maven Central files, each checked against its SHA-1 sidecar).
- **Two machines.** Android signing and releases stay on the Windows PC; iOS builds and signing are on the Mac; the shared core is edited on either, one machine per task, pushed before the other starts. The minimum iOS version is 17.

*Why:* the parts that must be identical on every phone (the content hash songs are matched by, the line list positions point into, signed states) are the parts a shared core keeps identical, and the carousel is likely to change after the field tests, which a second implementation in Swift would have to follow each time. The spike showed the cost is small for the two modules tried: six platform functions, and the corpus gives the same results on the JVM, on macOS and in the iOS simulator. *Open:* whether CI and the F-Droid container build unchanged with the plugin applied is checked before this is released (Q6).

**A-28 — `core/protocol` is multiplatform too; a lock of our own instead of the coroutine `Mutex`; shared helpers in `core/model`.** *Decided 2026-11-29 (owner): "the lock is fine, keep it". The lock departs from decision 3 of `design/proposals/2026-11-28-ios-preparation.md` section 9 as A-27 records it, so it was put to the owner.* Extends A-27, which stays in force except for its sentence on locks and, for this module, its sentence on where the tests are.

- **Converted.** `core/protocol` is a Kotlin Multiplatform module with A-27's targets. Its platform seam is two small files: `Platform.kt` (a lock) and `payload/PlatformDeflate.kt` (raw DEFLATE both ways). On the JVM both are the code the module had before, moved unchanged.
- **The lock.** `LeaderGattService` guards its tables with 22 `synchronized` blocks, 19 of them in 14 functions that do not suspend (`singerCount`, `publish`, `registered`, `end` and others), which the leader's session and the app call from ordinary code. A coroutine `Mutex` can only be taken from a suspending function, so using it would turn those into suspending functions and change their callers in `core/protocol`, `platform/ble` and `app`: a behaviour change on Android for a module that is on the air. Instead the module has an `expect class Lock` with `withLock`: on the JVM a plain object used with `synchronized`, so the compiled code is what it was; on Apple platforms an `NSRecursiveLock`, re-entrant like the JVM's monitor. It is never held across a suspension point. No library is added, which is what decision 3 was after. `@Volatile` becomes `kotlin.concurrent.Volatile`, the same annotation on the JVM.
- **Inflating reads alike.** `java.util.zip.Inflater` is given one zero byte more than the stream has, because it may need it; so a stream that lacks only a final zero byte is accepted. The Apple side gives zlib the same extra byte and applies the same rule for bytes after the stream, so both accept and refuse the same input (`PlatformEqualityTest`). Deflated bytes may differ between platforms and zlib versions; every inflater reads them, and nothing hashes or signs the compressed form of a stream it did not make.
- **Shared helpers moved to `core/model`.** What Java gave both modules and common Kotlin does not is in `core/model`'s `Portable.kt`, public: strict UTF-8 decoding, UTF-8 encoding as Java's, hex, code point counts, base64 and base64url as Java reads and writes them, and a growing byte buffer (`ByteSink`, for `ByteArrayOutputStream`). `core/songformat` uses them from there. `core/protocol` also has a bit set of its own (`frame/Bits`, for `java.util.BitSet`).
- **Tests on every platform.** The twelve test classes of `core/protocol` that need nothing from the JVM moved from `src/test` to `src/commonTest` and now run on the JVM, on macOS and in the iOS simulator: constants, fingerprint, carousel, CBOR, the leader and singer machines, Reed-Solomon, frames, the reassembler, the transfer stream and DEFLATE. Kotlin/Native refuses a comma or parentheses in a test name, so 30 names changed (a comma became a dash). The engine, GATT service, payload and beacon tests stay on the JVM: they use `core/testing` (libsodium through lazysodium-java, the simulated air), which is a JVM module.

*Why:* the same as A-27; the lock is the one place where following the earlier decision to the letter would have changed how the Android app runs. *Open:* `core/testing` and with it the engine and simulation tests are not multiplatform, so the protocol engines have not run natively against a transport; that comes with the iOS BLE work. *(Closed 2026-11-29, v0.38:)* the seven test classes that run a leader and singers on the simulated radio are in `core/protocol/src/engineTest`, compiled into the JVM tests and into the Apple tests. `core/testing` stays a JVM module, because the Android modules and the fuzz targets use it as one; its simulated radio and fake clock are plain Kotlin in `core/testing/src/simulation`, which the Apple tests of `core/protocol` compile from source, the way the corpus check is shared (A-29). The Apple tests take their crypto from `platform/apple`, a test dependency only. What the tests need from the platform is two functions, `testCrypto()` and `testSongFile()`; natively the song file is one written in the test, as a native test has no resources to read the corpus from.

**A-29 — The iOS app lives in `ios/` and links the core as one framework, built by Gradle from `core/framework`.** *Decided 2026-11-29 (owner): "Accept A-29". Proposed the same day and built as the working assumption after the owner asked for the iOS shell.* Extends A-27 and A-04.

- **`ios/`.** An Xcode project beside `android/`: `ios/Zangbundel.xcodeproj` with one target, the SwiftUI app, its sources in `ios/Zangbundel/` (a folder Xcode follows, so a new file needs no project change). Swift, minimum iOS 17 (A-27), iPhone only, no third-party package. What is personal to a machine (the signing team of the Apple ID in Xcode) is in `ios/Local.xcconfig`, which git ignores; nothing of signing is in the repository.
- **One framework.** `android/core/framework` is a Kotlin Multiplatform module with the Apple targets `iosArm64` and `iosSimulatorArm64` only. It produces `ZangbundelCore.framework`, static, exporting `core/model`, `core/songformat` and `core/protocol`. It holds no logic of the core. A build phase of the Xcode target runs `./gradlew :core:framework:embedAndSignAppleFrameworkForXcode`, so Xcode always links the core as the repository has it. Nothing of this module is in the Android app: no Android module depends on it, and the release APK is byte for byte what it was.
- **Bundle identifier.** Debug builds are `nl.pe1mew.zangbundel.app.debug`, as the Android debug build is, so that running on a phone with a free Apple ID does not claim the identifier the App Store will use. Release is set to `nl.pe1mew.zangbundel.app`; that one becomes permanent with the first upload and is the owner's to confirm in the iOS runbook before then.
- **The shell runs the corpus.** The first app is a development shell: one screen that runs the conformance corpus (test plan 3.2) through the shared core on the device and shows vectors and differences per folder. The check itself (`CorpusCheck`, in `core/songformat/src/corpusCheck`) is one source folder compiled twice: into the tests of `core/songformat`, where it runs on the JVM, macOS and the iOS simulator as before, and into `core/framework`, so the phone runs the same code. The development build carries the corpus in its bundle; a release build must not, and the corpus is removed from the bundle when the first real screen replaces the shell.
- **Not yet.** No Bluetooth, storage, network, crypto binding or permission; each comes with its own decision and assessment entry (assessment SP-45).

*Why:* one framework and one build command keep the Swift side free of Gradle knowledge, and a static framework needs no embedding step. Sharing the corpus check as a source folder avoids a second copy that could drift, without putting test code in the Android app. *Cost of changing later:* small; the module and the project are packaging.

**A-30 — On an iPhone the transport is written in Kotlin, in `platform/apple`, and runs on the main thread.** *Decided 2026-11-29 (owner): "iphone may lead in phase 1, Kotlin transport and libsodium, start the iOS singer", decision 3 of `design/proposals/2026-11-29-ios-specification.md`.* Extends A-07 and A-29.

- **`platform/apple`.** A Kotlin Multiplatform module with the Apple targets (`iosArm64`, `iosSimulatorArm64`, and `macosArm64` so its tests run on the Mac). It holds `AppleTransport`, the protocol's `Transport` over CoreBluetooth called from Kotlin directly, and `AppleCrypto` (A-31). Nothing of it is in the Android app.
- **Built so far: the singer's half.** Scanning in the foreground with duplicates allowed, which is what delivers a leader's broadcast (measured: `design/test-results/2026-11-29-ios-radio-probe.md`), and a GATT client for registration and repair. Advertising and the GATT server throw until the leader is built. Every scan mode is the same scan; an iPhone has no extended scanning, so it collects the legacy carrier.
- **One thread.** CoreBluetooth calls back on the main queue and the engine's scope uses the main dispatcher, so the transport's tables need no lock. Decoding and the erasure code run there too; to be moved off the main thread if a measurement shows the screen stalling.
- **Bounds on what comes from the air (assessment SP-46, point 4).** Advertisements without the Zangbundel service or the protocol's manufacturer data are dropped unread; manufacturer data longer than an extended frame is refused; at most 32 connectable devices are remembered; a characteristic value over 512 bytes is refused; a connection whose notifications pile up past 4 096 is closed.
- **The app's side of a campfire is Kotlin too.** `SingerSession` in `core/framework` runs the shared `SingerEngine` on that transport and gives Swift plain properties and one change callback, so no flow or suspending function crosses into Swift. SwiftUI draws; it holds no protocol logic.
- **An iPhone may lead in phase 1** *(superseded 2026-12-01 by A-34: the iOS app only sings)* (the owner, the same message; decision 2 of the proposal). That needs the leader's half here and a change to encoding B, of which only 3 name bytes arrive (ble-protocol 6.3; the measurement above). Neither is built.

*Why:* the `Transport` interface is suspending functions and flows, which are native in Kotlin and awkward across the border to Swift; and with the transport in Kotlin the engine and the transport are one program that can be tested together. *Not covered by a test:* the transport itself, which needs a radio; it is exercised by the device runs in `design/test-results/`.

**A-31 — libsodium on the iPhone too, through a multiplatform binding from Maven Central.** *Decided 2026-11-29 (owner), decision 4 of the same proposal: libsodium, not CryptoKit with code of our own; and the binding below, accepted the same day: "Accept the binding".* Extends A-09.

- **The binding.** `com.ionspin.kotlin:multiplatform-crypto-libsodium-bindings` 0.9.6, Apache 2.0, from Maven Central, pinned and verified like every artefact (A-19, NFR-SEC-05). It carries libsodium (ISC licence) as a prebuilt static library inside its Kotlin/Native artefacts, as lazysodium carries it for Android (Q2). It has no dependencies of its own. Used by `platform/apple` only.
- **`AppleCrypto`** implements the core's `Crypto` with it: Ed25519, sealed boxes, random bytes. SHA-256 is CommonCrypto's, as in `core/songformat`.
- **Held to the Android side by tests** that run on macOS and in the iOS simulator: RFC 8032's test signature, and a signature, a sealed box and a hash made by lazysodium on the JVM, each of which must verify or open here; changed or wrong-sized input is refused without an exception reaching the caller.

*Why:* the same C library on both platforms means a signature or a sealed box is judged the same on both, also where it is malformed; CryptoKit has no sealed box, so that would have been cryptography written by hand. A binding from Maven Central keeps the dependency rule as it is, where a Swift package would have needed a second way of pinning. *Cost of changing later:* small; the binding is behind one class.

**A-32 — On an iPhone the singer's name is a file the app keeps out of backups; the join code is kept nowhere.** *Decided 2026-11-29 (owner): "Accept A-32", after the alternatives were set out (the preferences, the keychain, iCloud, no storage); written with the first code that stores anything on an iPhone (assessment SP-49).* Extends A-29; the storage of A-10 to A-12 stays Android's.

- **The name** (FR-SING-01) is one UTF-8 file, `Application Support/private/singer-name.txt` in the app's own container. The folder is marked as excluded from backups, so its contents go to neither iCloud nor a computer, and the file is written with data protection (readable once the phone has been unlocked after it was switched on). An empty name removes the file.
- **Not the preferences** (`UserDefaults`): iOS copies those into every backup and offers no way to leave one value out. **Not the keychain:** an entry there outlives the removal of the app. **Not iCloud.** On Android the same setting is in app-private storage with backups switched off (section 6), and this is the nearest iOS has to that.
- **The join code** is typed for each campfire, held by the singer's session in memory and gone with it. It is not remembered for the next time.
- **Where the code is.** Swift reads and writes the file (`SingerSettings`); what a name may be, one line, no control characters, 24 characters, is decided in the shared core (`SingerSession.cleanName`), so both platforms send the same.
- **When the iOS app gets more settings** they go in the same folder, and *Alle gegevens verwijderen* (FR-DATA-07) removes the folder.

*Why:* a first name of a child is the one piece of personal data the app keeps, and the usual iOS place for a setting would put it in backups that leave the phone. A file costs a few lines more than a preference and keeps the promise the Android app already makes.

**A-33 — The iOS app's texts are generated from the Android string files.** *Decided 2026-12-01 (the owner left the decision to the session that prepared it; the alternative was a catalog kept by hand).* The Android files `android/app/src/main/res/values*/strings.xml` stay the one source of every text both apps show, in every language of the build (guiDesign D-75 to D-80). A script in `scripts/` writes the iOS string catalog from them, the keys unchanged and the placeholders rewritten for iOS; like `scripts/store-metadata.sh` it has a `--check` that fails when the catalog is out of step, and CI runs it. So the rules that `scripts/check-translation.py` enforces hold for both apps without a second check, and a text is translated once. Texts only the iOS app has (the Bluetooth question's explanation, the notice to keep the app in front) go in a file of the same format beside the iOS project, read by the same script and held to the same rules; nothing is added to the Android app for them. The generated catalog is committed, so the iOS build needs no extra step. *Not built:* the iOS screens of 2026-11-29 still carry their Dutch texts in the code; the script comes with the first screen that takes its texts from the catalog, and plurals and the language setting on iOS are worked out then. *As built 2026-12-02:* `scripts/ios-strings.py` writes `ios/Zangbundel/Localizable.xcstrings` and `InfoPlist.xcstrings` (the sentence of the Bluetooth question) and has `--check`, which CI runs. It takes from the Android files only the keys listed in `ios/strings/android-keys.txt`, not every text, so the iOS app carries the texts it shows; the iOS-only texts are in `ios/strings/values*/strings.xml` and `scripts/check-translation.py` reads them. The Swift code asks by key through `L("key")`, and the script fails when a key asked for is not in the catalog. Dutch, English and German, by the phone's language; a plural is converted to a plural variation, and none is used yet; a language setting inside the iOS app is not built (iOS has its own per-app setting). Record: `design/test-results/2026-12-02-ios-strings.md`. *Extended 2026-12-04 to the shared assets* (`design/proposals/2026-12-04-ios-singer-look.md`, the owner's answers): `scripts/ios-assets.py` writes the iOS asset catalog (the app icon, the launch screen's artwork and colour), the two backdrop photographs, the palette as `Palette.swift` from the Android app's `Theme.kt`, and the fingerprint words as `FingerprintWords.swift` from `strings_words.xml`, with a `--check` that CI runs. The icon and the artwork are PNGs exported once and committed in `design/icon/`, each with a `.source` file holding the SHA-256 of every file it was rendered from; the script refuses a PNG whose source has changed since. *Changed the same day at the owner's word* ("change ios icon", so that it is Android's): they are rendered from the Android launcher icon (`drawable/ic_launcher_foreground.xml` on the colour `ic_launcher_background`), no longer from `design/icon/zangbundel-icon.svg`, so the iPhone shows what an Android phone shows.

**A-34 — The iOS app only sings.** *Decided 2026-12-01 (owner): "decision, iphone will not lead until broadcast is possible same as android. ios app can inly sing and only has feature required for particpating as a singer. not library support for example etcetera."* Asked after the proposal for an iPhone that leads (`design/proposals/2026-12-01-ios-leader.md`) had set out that an iPhone cannot broadcast: iOS lets an app advertise a name and service identifiers and nothing else, so an iPhone leader would have to hand every song to every singer over a connection. This supersedes the owner's decision of 2026-11-29 that an iPhone may lead in phase 1 (decision 2 of `design/proposals/2026-11-29-ios-specification.md`, quoted in A-30); A-30's transport, A-31's crypto, A-32's name and A-33's texts stand.

- **In the iOS app:** finding campfires, joining (from the list, with a join code), the singer's name, the lyric page with what the leader sends, leaving. That is built (A-30 to A-32).
- **Not in the iOS app, by this decision:** leading; the peripheral side of `AppleTransport` (advertising, the GATT server); libraries, their download and storage, the songbook; setlists; the campfire memory; the settings a singer does not need. So the iOS app opens no network connection and stores nothing but the singer's name (A-32).
- **What follows for a singer on an iPhone:** it shows what the leader broadcasts or serves. A song the leader marks *display only* (FR-LIB-22: the reference is sent, the text must come from the singer's own library) cannot be shown, since there is no library; the page shows its title.
- **Still open, singer features not yet on iOS:** joining by the QR code from the camera (the only way into a QR-only campfire, FR-GATH-21; it needs a link the phone opens in the app, which with Apple means the Developer Program, `docs/IOS-RUNBOOK.md` Step 2); behaviour when the app is not in front; requests and likes when phase 2 comes.
- **When this is looked at again:** when iOS lets an app broadcast data as Android's manufacturer data does. Until then encoding B (ble-protocol 6.3) and the iOS leader of 15.2 describe something that is not built.

**A-35 — A phone with one advertising instance leads, in degraded mode.** *Decided 2026-12-04 (owner, on issue 11: "Agree, write them in").* It supersedes one clause of A-01: only a device without peripheral mode can join but not lead; a device that has peripheral mode and no multiple advertising sets leads as ble-protocol 7.8 says, with the beacon as its one set and everything else over connections. That is what the app has done since it was built (`Gathering.canLead` asks for peripheral mode only) and what the first radio check found on such a phone (`design/test-results/2026-10-25-F-01.md`); A-01, ble-protocol 7.8 and guiDesign D-24 now say the same. Four points, as decided: (1) such a phone may lead; (2) its home screen shows the lead button, and the text of D-24 is for a phone without peripheral mode; (3) when the phone has no free advertiser at the moment of starting, because another app holds it, the start screen says so and what to do (`Transport.NoFreeAdvertiser`, the text `start_failed_taken`, D-24 as amended); (4) the app finds this out when *Starten* is tapped and not before: whether an advertiser is free changes from minute to minute and Android offers no way to ask without starting one. The same text is shown when a resumed campfire fails for that reason. *Not built:* the line "limited capacity on this device" that ble-protocol 7.8 promises a leader in degraded mode. *Not tried:* the advice itself. On the phone of issue 11 it was Google's Nearby that held the advertiser, which a user knows as Quick Share; that switching it off frees the advertiser is an assumption until that phone shows it. Nor is it known whether a campfire started again within the minute after its own end can meet its own beacon still on the air on such a phone, in which case "another app" would be wrong. *Seen on that phone on 2026-12-04 (`design/test-results/2026-12-04-issue-11-huawei.md`, v0.47):* the start screen showed the text and stayed; with Quick Share switched off, and after Bluetooth off and on, the start still failed, the log pointing to Google Play services as the holder. What frees it was not found, so the text no longer says to switch Quick Share off: it says the phone's advertising is in use, to try later or to start on another phone (guiDesign D-24, v0.76).

**A-36 — On an iPhone the lyric page's theme and text size are kept beside the name.** *Decided 2026-12-04 (the owner left it to the session: "elaborate on decisions and decide").* FR-DISP-05 (MUST) says the text size "is remembered", and FRD 2.4 makes it hold on iOS; A-34's "stores nothing but the singer's name" did not allow it, so the iPhone forgot the theme and the size when it was closed (guiDesign D-91, v0.78). The iOS app now keeps the theme (night or day) and the size step in a second small file, `lyric-look.txt`, in the same folder as the name, with the same protection: kept out of every backup, written with data protection, removed with the app (A-32). Neither says anything about who uses the phone, and Android keeps the same two per device (A-12). The alternative, an exception for iOS in the FRD, was not taken: a singer would set the size again at every campfire, for no gain in privacy. This narrows A-34's "nothing but the singer's name" to "the singer's name and these two settings"; the rest of A-34 stands, the join code is still kept nowhere (A-32), and the notice to keep the app open is still shown every time (guiDesign D-89). Assessment SP-52.

---

## 4. Module layout

```
android/
├── settings.gradle.kts, build.gradle.kts, gradle.properties
├── gradle/libs.versions.toml            ← every version, pinned (A-19)
├── gradle/verification-metadata.xml     ← SHA-256 of every artefact (NFR-SEC-05)
├── core/
│   ├── model/        Kotlin MP   ids, song references, setlist entries, gathering and role states
│   ├── songformat/   Kotlin MP   parser, canonical form, hash, line list, library file, report codes,
│   │                             setlists, archive and snapshot reader with bounds (song-format 4–13)
│   ├── protocol/     Kotlin MP   beacon, list rule, join link and fingerprint; CBOR codec, documents 1–9,
│   │                             frames, erasure code and reassembly, DEFLATE bound, carousel scheduler,
│   │                             GATT service and client, leader and singer machines and engines,
│   │                             sealed-payload framing, Transport and Crypto interfaces (ble-protocol)
│   ├── testing/      Kotlin/JVM  simulated transport, fake clock, conformance corpus runner (test only)
│   └── framework/    Kotlin MP   Apple targets only: packages the three modules above as
│                                 ZangbundelCore.framework for the iOS app (A-29), with the app's
│                                 side of a campfire (SingerSession, A-30); not in the Android app
├── platform/
│   ├── ble/          Android     Transport over BluetoothLeAdvertiser, scanner, GATT server and client
│   ├── crypto/       Android     Crypto over lazysodium-android
│   ├── storage/      Android     Room database and DAOs, canonical file store, staging and swap,
│   │                             ephemeral gathering store, DataStore settings, startup sweep
│   ├── net/          Android     HTTPS fetch, release index, conditional GET, download caps, WorkManager job
│   └── apple/        Kotlin MP   Apple targets only: the singer's half of Transport over CoreBluetooth
│                                 (A-34), Crypto over libsodium (A-30, A-31); not in the Android app
└── app/              Android     Application and AppContainer, MainActivity, Compose screens and navigation,
                                  ViewModels, GatheringService, QR rendering, share sheet, resources and locales
ios/
├── Zangbundel.xcodeproj                 ← one target; a build phase has Gradle build the framework (A-29)
├── Config.xcconfig                      ← shared build settings; includes the git-ignored Local.xcconfig
└── Zangbundel/       Swift       the SwiftUI app: the singer's screens, the radio probe, the conformance corpus
```

Dependency rules, enforced by the module graph:

| Module | May depend on | Must not depend on |
|---|---|---|
| `core/model` | Kotlin stdlib (it also holds `Portable.kt`, the helpers of A-28) | anything else |
| `core/songformat` | `core/model`, kotlinx-serialization-json | Android, network, storage |
| `core/protocol` | `core/model`, `core/songformat` (hash, line list), kotlinx-coroutines | Android, network, storage, any crypto library (only the `Crypto` interface) |
| `core/framework` | the three modules above, `platform/apple`, kotlinx-coroutines, kotlinx-serialization-json (for the corpus check) | Android; and nothing may depend on it |
| `platform/apple` | `core/protocol` (and through it the other two), kotlinx-coroutines, the libsodium binding | Android; only `core/framework` may depend on it |
| `platform/*` | the core modules, AndroidX, their one library each | `app`, each other (except `storage` used by `net` for staging) |
| `app` | everything | — |

`core/testing` is a test fixture for the other core modules and for `app`'s instrumented tests; it never ships. "Kotlin MP" is Kotlin Multiplatform with a JVM target for Android and Apple targets for iOS (A-27, A-28).

---

## 5. Runtime structure

### 5.1 Components

```
 ┌────────────────────────── app process ──────────────────────────┐
 │  MainActivity (Compose)                                          │
 │    screens ── ViewModels ──┐                                     │
 │                            │ StateFlow / commands                │
 │  GatheringService (FGS) ── GatheringEngine (single-thread actor) │
 │                            │   leader or singer state machine    │
 │                            │   carousel, timers, ephemeral store │
 │                            ├── Transport ── platform/ble ── radio│
 │                            └── Crypto ───── platform/crypto      │
 │  LibraryRepository ─── platform/storage (Room, files)            │
 │        └────────────── platform/net (HTTPS, user-initiated)      │
 └──────────────────────────────────────────────────────────────────┘
```

The engine and the library side meet in one place: when a song is pushed or followed, the engine asks the library repository for a local song with the referenced hash (ble-protocol 10.3, FR-BLE-12) and, on the leader, for the canonical bytes to broadcast. The network module is never called by the engine (FR-NET-01).

### 5.2 Leader at run time

Starting a gathering (ble-protocol 10.1): the service starts, the engine runs the pre-start scan for at least 5 s (FR-GATH-16), generates the gathering keys, persists the resume record (5.4), then opens the GATT server, the beacon set, up to three legacy data sets and the extended set, and starts the carousel. The carousel scheduler in `core/protocol` decides, every advertising interval, which frame each set carries next; `platform/ble` only replaces the set's data. The low-duty scan of FR-GATH-17 (2 s every 30 s) runs from the same engine. Push, next song, requests and delegate commands are engine events; each state change increments `seq`, re-signs the state and triggers the burst of ble-protocol 7.4.

### 5.3 Singer at run time

Joining (ble-protocol 10.2, 6.5): from the home screen's scan or from the join link (App Link or `zangbundel:` scheme, opened by the camera app), the service starts, the engine pins the leader's key, registers over a short GATT connection with the sealed Join, and then listens to the carousel with one continuous scan. Reassembly keeps a bitmap per document version and never hands an incomplete document to the screen (FR-BLE-04). Repairs, requests and delegate commands open short connections with the backoff of ble-protocol 10.4.

### 5.4 Resume, ending and the startup sweep

The leader persists a resume record in `noBackupFilesDir/gathering/resume.cbor` when the gathering starts, on every push and setlist change (v0.14), whenever the singer table changes, and at least every 30 s: the Ed25519 and X25519 secret keys, `gid`, name, join code, `seq`, `ts`, the singer table (`sid`, `tok`, `xk`) and the delegate list, and since v0.13 the setlist as it stands (per position `library-id/song-id` and title; since v0.14 it may change during the gathering), the positions pushed in order, the current position, the start time and the time of the write (BLE protocol 10.1 step 2, v0.39). The record is `ResumeRecord` in `core/protocol`, written and read by `ResumeStore` in `platform/storage`. It is written atomically (temporary file, then rename) and is never part of a backup (A-13). It is encrypted with AES-GCM under a key held in the Android Keystore. The key is non-exportable, created once per installation and needs no user authentication, so a copy of the file alone is useless (assessment SP-19). Uses the platform API, no new dependency. After a crash, a start within the resume window (10 minutes from the record's last write, ble-protocol 10.9) offers *Hervatten* (guiDesign D-67). Ending deletes the record at once (v0.13; before, after the 60 s end phase of ble-protocol 10.10, which would have offered to resume a gathering that was ending). At every app start, before anything else, the startup sweep deletes any resume record older than the resume window and every singer-side gathering file, so nothing outlives a crash for longer than the next start (FR-DATA-08). A singer persists nothing across its own restart except what the gathering memory keeps (FR-DATA-03); it rejoins as a new registration if the app was killed.

---

## 6. Data model and lifecycle

| Data | Where | Lives until | Backup |
|---|---|---|---|
| Installed library revisions: canonical `.cho` files, setlists, licence file, archive manifest, under names the app chooses | `filesDir/libraries/<library id>/<revision>-<random>/` (a new directory per install, v0.7) | replaced by an update or removed by the user | never (A-13) |
| Library index, song metadata, line-list text for search (FTS4, unicode61 tokenizer with diacritics removed), validation report | Room `zangbundel.db` | as above; the report until the next import (song-format 11) | never |
| Import or update in progress | `filesDir/libraries/<library id>/.staging-<random>/` | swapped in one transaction, or deleted at the next start | never |
| Prepared setlists (own and duplicated) | Room | removed by the user (FR-DATA-06, guiDesign D-55) | never |
| Gathering memories, per-song usage | Room | removed by the user (FR-DATA-04, guiDesign D-49, D-52) | never |
| Opt-in statistics records | Room, table `campfire_statistics` | *Wissen* or "remove all data" (FR-DATA-09; guiDesign D-60, D-62) | never |
| Settings: display name, theme, text size, language, keep-screen-on, vibration | DataStore `settings.preferences_pb` | "remove all data" (FR-DATA-07) | never |
| Per-device radio figures (`max_conn`, advertising sets that worked) | DataStore | "remove all data" | never |
| Running gathering: received documents and songs, setlist copy, requests, singer table, tokens, keys | memory, plus `noBackupFilesDir/gathering/` | leave (after an end or a timeout the page stays readable until the singer leaves, FRD v0.30), or the startup sweep (FR-DATA-01, FR-DATA-06, FR-DATA-08) | never |
| Leader resume record (AES-GCM, Keystore key) | `noBackupFilesDir/gathering/resume.cbor` | end of gathering or the resume window (5.4) | never |
| APK copy for sharing, exports for the share sheet | `cacheDir/share/` | deleted when the share sheet returns and at every start | never |

| **iOS** (A-32): the singer's display name | file `Application Support/private/singer-name.txt`, folder excluded from backups | emptying the field; removing the app. The iOS app has no "remove all data" yet | never |
| **iOS** (A-36): the lyric page's theme and text size step | file `Application Support/private/lyric-look.txt`, beside the name, with its protection | removing the app; emptying the name leaves it | never |

"Remove all data" (FR-DATA-07) deletes the database, the library files, the settings, the gathering directory and the cache, and returns the app to its first-use state.

The import pipeline follows song-format 12.7 step by step, inside `core/songformat` for the checks and `platform/storage` for the files: bound the archive from its central directory before inflating, read the manifest or fall back to snapshot handling, refuse on library errors before unpacking, verify every song's canonical form and hash against the manifest, validate, write to staging, swap in one transaction, record revision, version, source and archive SHA-256. Entries are never extracted to their own paths; files are written under names the app chooses.

---

## 7. Protocol implementation map

Where each part of `design/ble-protocol.md` is built. Brought up to date against protocol v0.64 on 2026-12-04 (v0.46); section numbers are the protocol's. The budgets of the protocol's sections 7.7 and 12 have no row: they are figures, not code. A row names where the code is, not what the protocol says: for that, read the protocol.

| Protocol part | Module | Notes |
|---|---|---|
| Beacon, encoding A, flags (6.1, 6.2, 6.4) | `core/protocol` `beacon` (bytes), `platform/ble` (AD structures), `platform/apple` (scanning) | Encoding A only is read (protocol v0.57). `BeaconCodec` still holds encoding B (6.3) with its tests and fuzz target; nothing sends or reads it but the iOS radio probe. |
| The list of gatherings and the leader's note of another one (6.4, 10.1) | `core/protocol` `GatheringList` (the rule), asked by `app` `NearbyList` and by `core/framework` `SingerSession` on iOS; `app` `OtherCampfires` for the leader's note | A beacon is not signed: an "ended" one removes a list entry only after 1 s with no running one between (assessment SP-51). The leader's note has its own, weaker rule with the same second. |
| Join QR code and link (6.5), fingerprint (6.6) | `core/protocol` `JoinLink`, `Fingerprint`; `app` (intent filters, QR rendering) | Intent filters from `docs/app-links/intent-filters.xml`. |
| Advertising sets: opening, replacing data (7.1, 15.1) | `platform/ble` `AndroidTransport` | Data sets are opened until the stack refuses. The sets and the server are opened again when Bluetooth comes back (protocol v0.61). No free advertiser for the beacon is its own failure, `Transport.NoFreeAdvertiser` (A-35). |
| Legacy and extended frames (7.2) | `core/protocol` `frame` | |
| Compression and the erasure code across a document's frames (7.3) | `core/protocol` `payload` (`Deflate`, with `inflateRaw` per platform, A-27) and `fec` (`ReedSolomon`) | Raw DEFLATE with an output cap equal to the document limit; `java.util.zip.Inflater` on the JVM, zlib on Apple targets. |
| Carousel scheduler, bursts, pass time `pt` (7.4) | `core/protocol` `carousel` | A pure function of the documents and the set count; tested in simulation. |
| Reassembly (7.5) | `core/protocol` `frame` `Reassembler` | At most two versions per document; songs ahead (document 9) by their own limits. |
| Repair: when to ask, backoff, the longer pause (7.6, 10.4) | `core/protocol` `SingerMachine` (the decision), `SingerEngine` (the connection) | Clock injected. |
| Degraded mode (7.8) | `core/protocol` `LeaderSession`, `SingerMachine` | A leader with no data set clears `BCAST`; the singer then fetches everything over a connection (A-35). |
| GATT service and characteristics (8.1, 8.2) | `platform/ble` `AndroidGatt` (server and client), `platform/apple` `AppleTransport` (client only), `core/protocol` `gatt` (`LeaderGattService`, `GattClient`) | UUIDs in one constants file. |
| Sealed payloads, signing, hashes (5, 8.4, 9.4) | `core/protocol` through `Crypto` (A-09); `platform/crypto` on Android, `platform/apple` on iOS (A-31) | `gid` binding checked on every sealed plaintext. |
| CBOR payloads (9) | `core/protocol` `cbor` and `payload` (A-08) | Required-key checks per document type. |
| The singer's procedures: register, follow, lose and regain contact, leave, the end (10.2, 10.3, 10.9, 10.11) | `core/protocol` `SingerMachine`, `SingerEngine`; `Admission`, which the apps put in front of the page | The machine is pure; the engine does the radio. `Admission` holds what a singer with a join code receives until the leader accepts the code (FR-GATH-05). A gathering ends on a verified state, not on the beacon's flag (protocol v0.62). |
| The leader's procedures: start, push, end, resume (10.1, 10.5, 10.9, 10.10) | `core/protocol` `LeaderMachine`, `LeaderSession`, `ResumeRecord`; `platform/storage` keeps the record; `app` `EndTail` | The pre-start scan ignores ended gatherings and relays. |
| Slots and `max_conn` (10.8) | `core/protocol` `SlotPolicy` (policy) and `LeaderGattService` (accepts or refuses a connection) | `platform/ble` only cancels the connection it is told to. |
| Song references and local match (10.3) | `core/protocol` `SingerEngine` asks through `hasSong`, which `app` `Gathering` answers from the songbook in `platform/storage` | Match by `hash` only. Not on iOS, which holds no library (A-34). |
| Transfer and repair over a connection (9.7), error codes (8.3) | `core/protocol` `gatt` (`TransferStream`), `payload` (the requests), `ProtocolError` and `ProtocolConstants` | |
| Leader position (10.6), protocol version (14) | `core/protocol`: `pos` in the beacon; the major version checked at Join | |
| Requests (10.7) and delegates (10.12) | — | Phase 2, not built: the leader answers such writes with an error code. |
| Relays (11), protocol 1.x | — | Not built. The `RELAY` flag is parsed; the lists and the pre-start scan ignore a relay's beacon. |
| Simulated transport (15.3), the radio check | `core/testing` (`SimulatedTransport`, `FakeClock`); `platform/ble` `AdvertisingProbe` | Test and diagnosis only. |
| iOS (15.2) | `platform/apple`, `core/framework` | A singer only (A-34): scanning and the GATT client, no advertising, no server. |

---

## 8. Dependencies

Every library the app may use. Licences are as published by each project and are confirmed at the dependency review before each release (NFR-SEC-05); "network" says whether the library can open a connection by itself.

| Library | Purpose | Licence | Network |
|---|---|---|---|
| Kotlin standard library, kotlinx-coroutines | Language, the engine's actor and flows | Apache 2.0 | no |
| kotlinx-serialization-json | `zangbundel.json`, archive manifest, `releases.json` | Apache 2.0 | no |
| AndroidX core, activity-compose, lifecycle (ViewModel, service), navigation-compose | App structure | Apache 2.0 | no |
| Jetpack Compose (BOM), Material 3 | UI (A-03) | Apache 2.0 | no |
| AndroidX core-splashscreen | System splash (guiDesign D-05) | Apache 2.0 | no |
| AndroidX appcompat | Per-app locale on API 26–32 (A-16) | Apache 2.0 | no |
| AndroidX Room (with KSP) | Database, FTS4 search (A-12) | Apache 2.0 | no |
| AndroidX DataStore preferences | Settings | Apache 2.0 | no |
| AndroidX WorkManager | Opt-in Wi-Fi update check only (A-14) | Apache 2.0 | no (schedules our own job) |
| lazysodium-android, with JNA | Ed25519, X25519, sealed box (A-09) | MPL 2.0; JNA Apache 2.0 or LGPL 2.1 | no |
| ZXing core | QR code generation (A-15) | Apache 2.0 | no |
| `multiplatform-crypto-libsodium-bindings` (ionspin), carrying libsodium; **iOS only**, in `platform/apple` | Ed25519, X25519, sealed box on Apple platforms (A-31) | Apache 2.0; libsodium ISC | no |
| *Transitive, brought in by the libraries above:* Guava `listenablefuture` (WorkManager, Room), okio (DataStore), kotlinx atomicfu (coroutines), JetBrains annotations, JSpecify (AndroidX); named here since check G-06 (2026-10-27) | — | Apache 2.0 | no |
| *Build tools only (A-27):* the Kotlin Multiplatform Gradle plugin and the Kotlin/Native compiler `kotlin-native-prebuilt`, with what the plugin brings to the build classpath (`swift-export-embeddable`, caffeine, OpenTelemetry API); the iOS and macOS variants of kotlinx-serialization, kotlinx-coroutines and (through coroutines) atomicfu for the Apple targets | Compiling the core for iOS and running its tests natively; nothing of it is in the Android app | Apache 2.0 | no |
| *Test only:* JUnit 4, kotlin-test, kotlinx-coroutines-test, lazysodium-java, Jazzer (`jazzer-junit`, with the JUnit 5 Jupiter engine and platform launcher it runs on, in the `fuzz` source sets only), Compose UI test, AndroidX test runner | Tests (A-21) | Apache 2.0, MPL 2.0 (lazysodium), EPL (JUnit 4 and 5) | no |

Not used, on purpose: Google Play Services, Firebase, ML Kit, Play Core, Play Integrity (CLAUDE.md); Hilt and Dagger (A-17); OkHttp and Retrofit (A-14); Jackson and other CBOR libraries (A-08); JGit (A-11); any analytics, crash-reporting or advertising SDK (FR-NET-03, NFR-SEC-03). The platform itself supplies SHA-256 (`MessageDigest`), NFC normalisation (`java.text.Normalizer`), DEFLATE and ZIP (`java.util.zip`), collation (`java.text.Collator`) and the secure random source (`SecureRandom`). In a multiplatform module these sit behind its platform seam, and on iOS Foundation, CommonCrypto and zlib supply them (A-27).

---

## 9. Build and release

- **Location.** The Gradle project is `android/`; the application module `android/app` is the F-Droid build `subdir` (FDROID-RUNBOOK).
- **Toolchain.** Gradle wrapper committed (`gradlew`, `gradle/wrapper/`), Android Gradle Plugin, Kotlin, KSP, JDK major version and build tools pinned; the versions are chosen when the project is created and recorded in `libs.versions.toml`.
- **Dependency verification.** `gradle/verification-metadata.xml` with SHA-256 for every artefact, regenerated only when a dependency changes, in the same commit as the change (NFR-SEC-05).
- **Versions.** `versionName` semantic, `versionCode` in the form `YYYYMMDDnn`, both literal in `android/app/build.gradle.kts` (RUNBOOK Decisions, FDROID-RUNBOOK).
- **Build types.** `debug` (pseudo-locales on, logging on), `release` (R8 minify and resource shrinking, logs stripped per A-20), `fieldtest` (release settings plus the field log, application ID suffix `.fieldtest`, never published).
- **Reproducibility.** No build time, user or path in `BuildConfig` or resources; VCS info on but finding no repository at `android/`, so every build records the same `NO_SUPPORTED_VCS_FOUND`; native libraries keep their debug symbols (`jniLibs.keepDebugSymbols`), so a build is the same with or without an NDK; the GitHub APK signed with apksigner 34, v2 and v3 only (FDROID-RUNBOOK Steps 6 and 7); `dependenciesInfo { includeInApk = false; includeInBundle = false }`; no baseline profile in 1.0; fixed resource ordering. Two builds of the same tag are compared with `diffoscope` before the first F-Droid submission.
- **Bundle.** Splits disabled and no dynamic features (A-18).
- **Signing.** Release signing reads `keystore.properties` outside git (RUNBOOK Step 6); the build fails with a clear message when it is absent. No signing key or password is available to CI.
- **Manifest.** Permissions exactly as RUNBOOK Step 5: `BLUETOOTH_SCAN` with `neverForLocation`, `BLUETOOTH_ADVERTISE`, `BLUETOOTH_CONNECT` (API 31+); `BLUETOOTH`, `BLUETOOTH_ADMIN`, `ACCESS_FINE_LOCATION` with `maxSdkVersion="30"`; `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_CONNECTED_DEVICE`; `INTERNET`, `ACCESS_NETWORK_STATE`; `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED` from WorkManager for the opt-in update check (A-14, SP-29); `POST_NOTIFICATIONS` (API 33+) for the service notification, requested only from leaders as A-06 says. Backup attributes per A-13. App Link and scheme intent filters from `docs/app-links/intent-filters.xml`.
- **CI.** A GitHub Actions workflow runs `bash scripts/check-design.sh`, `bash scripts/store-metadata.sh --check`, `./gradlew check` (unit tests, lint with the translation checks as errors, dependency verification), the conformance corpus and a short fuzzing run per target, and builds an unsigned release APK. It has no secrets.
- **Source headers.** `SPDX-License-Identifier: Apache-2.0` in every new source file (FDROID-RUNBOOK).

---

## 10. Testing

| Layer | What | Where | Answers |
|---|---|---|---|
| Unit tests | Parser, canonicaliser, hash, line list, setlist resolution, archive bounds, CBOR codec, frames, reassembly, carousel, state machines, timers with a fake clock | `core/*/src/test`, JVM | NFR-TEST-01 |
| Conformance corpus | Test vectors: song files with their canonical bytes, hash, line list and report codes; setlists; archives good and bad (each A-code); protocol documents and frames with their bytes; sealed payloads opened with known keys | `android/core/testing/src/main/resources/conformance/`, run by the app's tests; the library repository's validator runs the song and archive vectors | A-21, A-22, NFR-MAINT-01 |
| Protocol simulation | Leader and 50 singers over the simulated transport with loss, slot limits and latency: join, push, repair, request, delegate, leave, end, resume | `core/testing` and `core/protocol` tests | NFR-TEST-01; NFR-PERF-01 and FR-BLE-10 in simulation only |
| Fuzzing | Jazzer targets for the song parser, setlist parser, library and manifest JSON, ZIP reader, DEFLATE with cap, CBOR decoder, frame reassembly, the join-link payload (base64url text as the camera app delivers it, then CBOR, ble-protocol 6.5) and the leader's GATT write handlers (Join, Request, Control, Transfer with its ranges); each run with its size and time bound | `core/*/src/test`, short runs in CI, long runs before a release | NFR-SEC-04, assessment SP-09 |
| Device and field tests | Two-phone smoke tests (instrumented), then field tests with the `fieldtest` build and known groups: range, singer counts, battery, resume | `app/src/androidTest`; scenarios D-01 to D-08 and F-01 to F-11 in `design/test-plan.md` | NFR-PERF-01, NFR-PERF-02, NFR-REL-01, ble-protocol Q2, Q3, Q9 |

Field results are measurements, not this document's claims. Until the field scenarios of `design/test-plan.md` have run and their results are recorded, the protocol's capacity and battery figures remain open questions. The test plan sets the scenarios, pass criteria, budgets and release gate for every layer in this table.

---

## 11. Security and privacy checks

The assessment asks for SP-05, SP-08, SP-09 and SP-15 to be checked against the concrete choices once this document exists (assessment section 7, item 1). Where this draft stands:

| Finding | Concrete choice | Status in this draft |
|---|---|---|
| SP-05 Auto-backup | A-13: backup and device transfer disabled for all app data | Met by configuration; check the merged manifest of the first bundle (assessment 7, item 2). |
| SP-08 Components that phone home, logs that leak | A-14 one HTTPS path, user-initiated; A-17 and section 8 list every dependency with its network behaviour; A-20 logging policy; no crash reporter | Met by the dependency list and the logging rule; re-checked at each dependency review. |
| SP-09 Parsers on hostile input | A-08 own bounded CBOR codec; A-10 bounded song parser; archive bounds from song-format 12.2; DEFLATE output cap; fuzzing in A-21 | Designed; met only when the fuzz targets exist and run. |
| SP-15 Supply chain | A-19 pinned toolchain, verification metadata, no flavours, reproducible output | Designed; met when the first build passes verification and a reproducibility comparison. |

The decisions were taken on 2026-10-22, so the assessment's re-run for this document (assessment section 7, item 1) is now due; it is recorded in the assessment's own version table, not here.

---

## 12. Found while writing

Inconsistencies found in other documents while writing v0.1. All five were fixed on 2026-10-22 (`docs/RUNBOOK.md` Decisions and Step 9 item 7; `design/ble-protocol.md` v0.13); the list stays as the record:

1. **GitHub Release APK.** RUNBOOK Decisions ("Packaging") and Step 9 put the Play-signed universal APK from the App Bundle Explorer on GitHub Releases; FDROID-RUNBOOK Steps 3 and 6 put an owner-signed APK built from the tag there, which F-Droid's reproducible build is compared with. Both carry the same signature, but only the tag-built APK can be byte-identical to F-Droid's build. Recommendation: the tag-built APK (FDROID-RUNBOOK), and the RUNBOOK row follows.
2. **Resume record contents.** ble-protocol 10.1 and 10.9 list what the leader persists for resume but not the X25519 secret key or the delegate list, which a resumed gathering needs to open sealed writes and keep its delegates. Section 5.4 of this document includes both; the protocol should say so.
3. **Rate-limit reference.** ble-protocol 10.12 cites "10.8 rate limits", which are in section 13.
4. **State frame count.** ble-protocol 9.4 sizes the state record for its maximum, a 440-byte body in 30 legacy frames; the capacity table in 7.7 uses 15 frames without saying that this is a typical rather than a maximum record. The table should name the size it assumes, since the leader's burst timing (7.4) depends on it.
5. **Protocol Q7** (explicit leave) is still listed as open although Control op 10 (v0.11) answers it.

---

## 13. Open questions

| # | Question | Affects |
|---|---|---|
| Q1 | With splits disabled (A-18), confirm on the first internal-test install that a Play install has no split APKs, that the shared copy installs on a second phone, and whether Play later updates a copy that was installed by sharing (Android's update ownership may keep Play from updating an app it did not install). *Partly answered 2026-10-28 (v0.23):* the Play install of 0.1.0 is one `base.apk` (G-08, `design/test-results/2026-10-27-internal-test-0.1.0.md`), and a shared copy installed on the S23 as an update (`design/test-results/2026-10-27-share-apk.md`). Open: whether Play updates a copy installed by sharing. | A-18, FR-DIST-05, FRD Q11 |
| Q2 | *Closed 2026-10-28:* `fdroid scanner` in F-Droid's build container found 0 problems with the build that takes the prebuilt libsodium and JNA from Maven Central (`design/test-results/2026-10-28-fdroid-container.md`); no source build is needed unless F-Droid's reviewers ask for one (FDROID-RUNBOOK Step 9). | A-09, FDROID-RUNBOOK |
| Q3 | Do singers need the foreground service (A-06), or does the screen-on lyric view keep scanning reliable enough? Measure in the field tests. | A-06, NFR-PERF-02 |
| Q4 | FTS4 search with the unicode61 tokenizer on 2,000 songs on a low-end phone: within 300 ms? | A-12, NFR-PERF-03 |
| Q5 | *Closed 2026-11-28:* a Kotlin Multiplatform core with a SwiftUI app (A-27). | A-05, A-27 |
| Q6 | *Closed 2026-11-29:* with the Kotlin Multiplatform plugin applied to `core/model`, `core/songformat` and `core/protocol`, CI (Linux) and F-Droid's build container build and verify unchanged. CI's `check` fetches the compiler for Linux and compiles the Apple variants; `assembleRelease` runs no native task. F-Droid's container (`scripts/fdroid-container-test.sh` at `c635dc0`, on the Windows PC) builds, `fdroid scanner` finds 0 problems, and its log shows no Kotlin/Native compiler being fetched, at configuration time or later. The unsigned release APK is the same from the container, CI and the Mac (`74e110b0…8f00a2d1`). Records: `design/test-results/2026-11-28-multiplatform-core.md`, `design/test-results/2026-11-29-multiplatform-protocol.md`. | A-27, A-28, FDROID-RUNBOOK |

All decisions were taken by the owner on 2026-10-22. The ones that are costly to change once code exists are A-03 (toolkit), A-04 (module split), A-06 (engine in a service), A-08 (own CBOR codec), A-11 (no git client), A-13 (no backup) and A-18 (single APK); reopening one of them means a new decision that supersedes it (section 1.3).
