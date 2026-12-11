# Zangbundel – Test Plan

| Field | Value |
|---|---|
| Document | Test plan: automated tests, device tests, security and privacy checks, field tests, closed test, release gate |
| Project | Zangbundel – campfire songbook app |
| Document version | 0.42 (draft) |
| Date | 2026-12-11 |
| Author | Remko Welling |
| Status | Draft for review; no test has been run, because no code exists |
| Depends on | `design/functional-requirements.md` v0.32; and, as they stand, `design/architecture.md`, `design/ble-protocol.md`, `design/song-format.md`, `design/guiDesign.md`, `design/security-privacy-assessment.md`, `docs/RUNBOOK.md` Steps 5, 7 and 9 |

| Version | Date | Change |
|---|---|---|
| 0.1 | 2026-10-22 | First draft. It covers: the test layers with their pass criteria; protocol simulation scenarios S-01 to S-10; fuzz targets and budgets; device smoke tests; security and privacy checks per release; field scenarios F-01 to F-11, with the measuring method; participants and consent, including the field-test build's consent text (assessment SP-22); the Play closed test; the release gate; how results are recorded; and a traceability table. |
| 0.2 | 2026-10-25 | Depends on FRD v0.12 (open question Q14 on NFR-PERF-01); the pass criteria of S-02 and F-02 follow Q14 once it is decided; nothing else changes. |
| 0.3 | 2026-10-25 | Fuzz target for the erasure-code decoder (section 3.4), from the approved proposal (`design/proposals/2026-10-25-erasure-coding.md`, ble-protocol v0.21); the frame-reassembly target covers coded frames. |
| 0.4 | 2026-10-25 | Depends on FRD v0.13 (FR-SING-05, the singer's reception bar); no other change. |
| 0.5 | 2026-10-26 | Depends on FRD v0.14 (Q3 resolved: the default library is `github.com/pe1mew/Zangbundel-bibliotheek`); no other change. |
| 0.6 | 2026-10-26 | Depends on FRD v0.15 (FR-NET-01 and FR-NET-03 widened to setlist addresses); no other change. |
| 0.7 | 2026-10-26 | Depends on FRD v0.16 (FR-BLE-18: the setlist's songs are broadcast ahead; FR-SING-05 amended); no other change. |
| 0.8 | 2026-10-26 | Depends on FRD v0.17 (FR-SING-05: the reception view is a hidden feature, opened by a long press only); no other change. |
| 0.9 | 2026-10-26 | Depends on FRD v0.18 (requests, likes and the delegate role moved to phase 2); no other change. |
| 0.10 | 2026-10-27 | Depends on FRD v0.19: FR-DATA-09 gets its row in the requirement table (unit tests of the record and the season, and the phone test of 2026-10-27). |
| 0.11 | 2026-10-27 | 5.1 and 5.5 built in the `fieldtest` build (architecture A-20 as of v0.18): the consent screen on first start and the local log, shared from the radio check. |
| 0.12 | 2026-10-27 | 3.4 built: the Jazzer targets, `scripts/fuzz.sh`; release checks G-01, G-02, G-05, G-06 and G-09 at the CI budget run (`design/test-results/2026-10-27-release-checks.md`). |
| 0.13 | 2026-10-27 | Release checks G-03, G-04, G-07 and G-10 run (`design/test-results/2026-10-27-release-checks.md`); G-03 and G-04 measured with the app's own network counters and sockets instead of a packet-capture app. |
| 0.14 | 2026-10-28 | Depends on FRD v0.20 (Q2 and Q4 closed, Q11 further resolved: open questions the design had already answered); no other change. |
| 0.15 | 2026-10-28 | Depends on FRD v0.21; no other change from it. The owner's decisions: F-03 runs with as many phones as can be gathered, no fixed count, before and after the release (Q1; 5.4 and the release gate say so; FR-BLE-10's 25 is verified only from a run with 25 or more); screens are filmed (Q3). |
| 0.16 | 2026-10-28 | Depends on FRD v0.22 (FR-LANG-08); no other change. |
| 0.17 | 2026-10-28 | Depends on FRD v0.23 (FR-LANG-08); no other change. |
| 0.18 | 2026-11-04 | Depends on FRD v0.24 (FR-LIB-08, FR-LIB-09, FR-LIB-18), architecture v0.27 (A-24), song format v0.18 and assessment v0.28 (SP-37). D-02 extended with Share and a library package; D-09 added: opening a library from other apps, per channel. Traceability rows for the three new requirements. |
| 0.19 | 2026-11-06 | Depends on FRD v0.25 (FR-GEN-09), architecture v0.28 (A-25) and assessment v0.29 (SP-38). D-10 added: the update check on *Over*. Traceability row for FR-GEN-09. |
| 0.20 | 2026-11-06 | Depends on FRD v0.26 (FR-LIB-05, FR-LIB-08, FR-LIB-09 amended), architecture v0.29 (A-26), song format v0.21 and assessment v0.30 (SP-39). 3.2: the `libraries/` vectors, which existed already, and the new `packages/` vectors for the 1.1 view, VIEW-01 to VIEW-03, MAN-08, signatures with raw and wrapped keys, and W013. |
| 0.21 | 2026-11-06 | 3.2, `packages/`: the library manager's 56 shared test libraries (manager 0.1.0, FDS draft 0.7, O-04), copied byte for byte, and how a case where the app keeps its own reading is listed (`design/proposals/2026-11-06-shared-test-libraries.md`, approved by the owner). |
| 0.22 | 2026-11-15 | 3.4: where a finding's input lands. Jazzer saves it in the module's folder, not under `src/fuzz/resources/`; `scripts/fuzz.sh` now moves it there, where the replay reads it (the 0.5.1 findings had to be moved by hand). The target count is 16: `packageManifest` and `libraryOpen` (0.4.0) were not listed. |
| 0.23 | 2026-11-15 | 3.2, `packages/`: the folder holds 60 of the library manager's shared test libraries, with `song-chorus-repeat-bound` (manager `42a7bd3`, SNG-19); the count of 56 was from 2026-11-06. |
| 0.24 | 2026-11-28 | Depends on architecture v0.30 (A-27, the multiplatform core). 3.1: `src/commonTest` runs on every target, natively on a Mac; `PlatformEqualityTest` and `DifferentialTest`. 3.2: `CorpusTest` runs the corpus through common code on every target. |
| 0.25 | 2026-11-29 | Depends on architecture v0.31 (A-28). 3.1: twelve test classes of `core/protocol` run on every target from `src/commonTest`; the rule for test names there. |
| 0.26 | 2026-11-29 | Depends on architecture v0.33 (A-29). 3.2: the corpus check is one source folder that also runs in the iOS app, on the simulator and on a phone. |
| 0.27 | 2026-11-29 | Depends on architecture v0.38. 3.1 and 3.3: the engine and simulation tests of `core/protocol` are in `src/engineTest` and run on the JVM and natively, after an iPhone stopped on a fault the JVM does not show (`design/test-results/2026-11-29-ios-name-code.md`); the rule for test names covers that folder. |
| 0.28 | 2026-12-01 | Depends on FRD v0.27 and architecture v0.41 (A-33, A-34: the iOS app only sings). No test changes: FR-BLE-08's tests on iOS are those of an iOS singer against an Android leader. |
| 0.29 | 2026-12-02 | Depends on architecture v0.42 (A-33 built). The iOS string catalogs are checked in CI with `scripts/ios-strings.py --check`, beside the translation check; no other change. |
| 0.30 | 2026-12-02 | Depends on FRD v0.28 and architecture v0.43. D-11 added: an iPhone singer that leaves the app and returns. Traceability rows for FR-GEN-10, FR-GATH-24 and FR-BLE-19. |
| 0.31 | 2026-12-02 | Depends on FRD v0.29 and architecture v0.44. D-11 run once (`design/test-results/2026-12-02-ios-d11.md`); its criterion (a) no longer asks for the absence of a repair connection, which FR-BLE-19 as amended does not require. |
| 0.32 | 2026-12-04 | Depends on architecture v0.45 (A-35: a phone with one advertising instance leads in degraded mode). No device test added: a start with no free advertiser needs a phone whose only instance another app holds, which cannot be arranged at will. In the simulation `EndLingerTest` has the leader's side: the failure reaches the caller by its type and the server opened before it is closed. |
| 0.33 | 2026-12-04 | The header's "Depends on" line names a version for the FRD only, as the architecture's does since its v0.46: the versions it gave for the protocol, the song format, the GUI design and the assessment had not been kept, the architecture's was, by hand, and nothing checks any of them (the owner, 2026-12-04). No test changes. |
| 0.34 | 2026-12-04 | Depends on FRD v0.30 (FR-DATA-01 amended): S-10's criterion, the lyrics stay readable after the end until the singer leaves. |
| 0.35 | 2026-12-04 | Depends on FRD v0.31 (FR-GATH-09 amended); no test changes. |
| 0.36 | 2026-12-04 | The TalkBack check before each release withdrawn: screen readers are not pursued in either app until further notice (the owner; guiDesign v0.86 D-92). |
| 0.37 | 2026-12-05 | Section 6 split into 6.1 Android (G-01 to G-10, unchanged) and 6.2 iPhone: G-11 to G-20, the release checks of the iOS app, which only sings (architecture A-34); the release gate (section 9) gets the iOS line. Written from `docs/IOS-RUNBOOK.md` Step 7 and assessment v0.53 section 5.3. |
| 0.38 | 2026-12-05 | G-12 also searches the backup for the app-switcher pictures and records whether they are in it (assessment SP-53). |
| 0.39 | 2026-12-07 | G-13 from 0.6.0: the iPhone's update check is its one network connection (architecture A-38, assessment SP-54); the check now expects `URLSession` in `UpdateCheck.swift` only and one contact with `api.github.com` after a tap on *Over*, with what `nm -u` and the source search must show named. G-12: a third file, the app's language, when one is chosen. Depends on FRD v0.32. |
| 0.40 | 2026-12-10 | 5.6: the consent text for iPhone testers in TestFlight, Dutch and English. The iPhone build keeps no log, so 5.5's text does not fit; this one says what TestFlight itself passes to the developer, from Apple's help pages (read 2026-12-10), and asks for 18 or older, as 5.4 asks of every tester before scouts. |
| 0.41 | 2026-12-10 | G-11 for the join link on the iPhone (assessment SP-55): one URL type, the `zangbundel` scheme, and one more entitlement, Associated Domains with `applinks:pe1mew.github.io` only. |
| 0.42 | 2026-12-11 | G-11: the URL type and the Associated Domains entitlement are expected from 0.7.0, the version that follows 0.6.0 (the owner chose 0.7.0 over 0.6.1). |

---

## 1. Introduction

### 1.1 Purpose

The FRD names this document as the home of "field test scenarios (range, number of singers, battery), automated test strategy, parser fuzzing (NFR-SEC-04)". The architecture fixes the test layers (A-21, section 10). This plan says what is tested in each layer, how, with which pass criteria, and who may take part.

It is also where open questions are closed with measurements. Several questions need real phones at a real fire:
- ble-protocol Q2: advertising sets;
- ble-protocol Q3: battery;
- ble-protocol Q9: timers;
- ble-protocol Q11: the pre-start scan;
- ble-protocol Q13: scan-response load;
- architecture Q1: shared APK updates;
- architecture Q3: the singers' foreground service;
- architecture Q4: search speed;
- guiDesign Q10: fit-to-width.

### 1.2 Honesty rule

A result is a measurement with:
- a date;
- a build (`versionName`, `versionCode`, build type);
- the devices it ran on (Android major version and BLE capability flags);
- what was done.

A requirement is met when a recorded result says so. It is never met because the design says it should be (CLAUDE.md, "Honesty"). The simulation (S-scenarios) shows the logic is right, not that the radio delivers. Only field results (F-scenarios) close the performance requirements and the field questions.

### 1.3 Identifiers

Simulation scenarios are **S-nn**, field scenarios **F-nn**, device smoke tests **D-nn**, release-gate checks **G-nn**. They are never renumbered; a withdrawn one is marked *Withdrawn* and kept.

---

## 2. Test layers

| Layer | Runs | When | Blocks a release when |
|---|---|---|---|
| Unit tests (core) | JVM, `./gradlew check` | Every push (CI) | Any test fails |
| Conformance corpus | JVM, app tests and the library repository's validator | Every push; in the library repository on every push there | Any vector disagrees |
| Protocol simulation | JVM, `core/testing` | Every push (short set), before a release (full set) | An S-scenario's pass criterion fails |
| Fuzzing | JVM, Jazzer | Every push (short budget), before a release (long budget) | A crash, hang, out-of-memory or bound overrun is open |
| Lint and UI tests | Gradle lint, Compose UI tests | Every push | Lint error (translations are errors, A-16), UI test fails |
| Device smoke tests | Two phones, instrumented and by hand | Every internal-testing build | A D-test fails |
| Security and privacy checks | By hand with tools, section 6 | Before every release | Any G-check in section 6 fails |
| Field tests | Real groups, `fieldtest` build | Before the first production release, then when the protocol or radio code changes | A MUST requirement's F-criterion fails |
| Closed test on Play | 12+ testers, 14 days | Once, before production access (RUNBOOK Step 7) | Play's rule is not met |

---

## 3. Automated tests

### 3.1 Unit tests

Every core module has unit tests next to it (`core/*/src/test`). A multiplatform core module (architecture A-27) also has `src/commonTest`, which runs on the JVM and, on a Mac, natively on macOS and in the iOS simulator as part of `check`; on Linux and Windows the Apple targets are skipped. In `core/protocol` the test classes that need nothing from the JVM are in `src/commonTest` (constants, fingerprint, carousel, CBOR, the leader and singer machines, Reed-Solomon, frames, reassembler, transfer stream, DEFLATE); those that run a leader and singers on the simulated radio are in `src/engineTest`, compiled into the JVM tests and into the Apple tests (architecture v0.38), so the engines run natively as on an iPhone, with the crypto the iPhone app uses; the rest of what uses `core/testing` stays in `src/test`. **A test name in `src/commonTest` or `src/engineTest` carries no comma and no parentheses:** Kotlin/Native refuses them, as the JVM refuses `:`, `;` and `.`. Time-dependent logic (repair timers, backoff, loss of contact, resume window, helper-code validity) runs with the fake clock from `core/testing`; no test sleeps. Areas covered at minimum:

- **Song format:** parsing, canonicalisation and hash, the line list, library-file checks, and setlist parsing and resolution. Each S-, W-, L-, A- and SL-code of song-format section 11 has at least one test that triggers it.
- **Platform equality (multiplatform modules):** `PlatformEqualityTest` holds every platform to the values the JVM gave for normalisation, case folding, the regular expressions the parsers use, UTF-8 in both directions, SHA-256, CRC-32 and inflating; `DifferentialTest` (JVM) holds the code written out in common Kotlin (date-times, base64, UTF-8 encoding, code point counts) against the Java calls it replaced, on generated input. Pass: no difference. A new platform call or written-out replacement gets its lines in both.
- **Protocol:** CBOR encode and decode, including every rejection rule of architecture A-08; frames; fragmentation and reassembly; DEFLATE with its cap; the carousel order; the burst on change; and the leader and singer state machines for every transition in ble-protocol section 3.3.
- **Storage logic:**
  - staging and the atomic swap: an interrupted import leaves the old revision usable (FR-LIB-15);
  - the startup sweep (FR-DATA-08);
  - "remove all data" (FR-DATA-07);
  - encryption and decryption of the resume record, and refusal of a tampered record (assessment SP-19).

### 3.2 Conformance corpus

`android/core/testing/src/main/resources/conformance/` holds the test vectors, one folder per kind:

| Kind | Each vector holds | Checked by |
|---|---|---|
| `songs/` | A `.cho` file, its expected canonical bytes, 16-byte hash, line list and report codes | App; library validator |
| `setlists/` | A `.zbs` file, a library state, expected resolution and codes | App; library validator |
| `archives/` | A `.zbl` or `.zip`, expected verdict and A-codes, including bomb, traversal, symlink and case-duplicate cases | App; library validator |
| `libraries/` | A `zangbundel.json`, expected verdict and L-codes, including a UUID-form `id`, which is accepted (song-format 4.2, FRD v0.26 FR-LIB-09) | App; library validator |
| `packages/` | A library package `.zbl` with its 1.1 view (FDS draft 0.5), the keys used, and the expected verdict with FDS rule codes and song-format warnings. At least: a valid signed package and a valid unsigned one (W013); one bad case each for VIEW-01, VIEW-02 and VIEW-03, MAN-08 and SIG-03; the same public key raw (accepted, fingerprint `21FE-31DF-A154-A261`) and wrapped in SubjectPublicKeyInfo (refused, SG-05); a release archive and a snapshot, each with W013; a snapshot carrying the id of an installed signed package (M-71, no silent replacement; assessment SP-39). The valid package is also an `archives/` vector: the 1.1 rules accept it as a snapshot. Since 2026-11-06 the folder holds the library manager's shared test libraries, 60 on 2026-11-15 (`Zangbundel-bibliotheek-manager/test-libraries/`, FDS O-04), copied byte for byte and checked by SHA-256. `PackageTest` names each case whose `expected.json` the manager is still to change after an approved proposal, with that proposal's section; a listed case that starts to agree, or an unlisted one that stops, fails the test. | App (package side); library validator (the 1.1 side, through the view) |
| `protocol/` | A document or frame as bytes, its decoded form, and for signed or sealed vectors the keys used | App (and a future iOS app) |
| `joinlinks/` | A join URL or intent link, expected payload or error | App |

Vector contents are written for the spec or generated. **Never lyrics from a real song** (CLAUDE.md hard constraint): song vectors use public-domain text or text written for the test.

The library repository (`github.com/pe1mew/Zangbundel-bibliotheek`) runs the `songs/`, `setlists/` and `archives/` vectors against `validate.py` at a pinned commit of this repository, so the two implementations cannot drift apart unnoticed (architecture A-22).

The check of the `songs/`, `libraries/`, `archives/`, `setlists/` and `packages/` vectors through common code is `CorpusCheck` (`android/core/songformat/src/corpusCheck`). It is compiled into the tests of `core/songformat`, where `check` runs it on the JVM and, on a Mac, on macOS and in the iOS simulator, and into `ZangbundelCore.framework`, where the iOS app's development shell runs it on the device it is started on and prints one line per folder (architecture A-29). A real iPhone passes when the shell shows every vector passing with the same counts as the JVM.

A disagreement is a bug in one of them or in the spec, and is fixed before either side releases.

`CorpusTest` in `core/songformat/src/commonTest` runs the `songs/`, `libraries/`, `archives/`, `setlists/` and `packages/` vectors through common code on every target (architecture A-27), so an iPhone and an Android phone are shown to read the corpus alike. It reads the corpus from the classpath on the JVM and from the file system natively. Its package run uses a verifier that says yes, because common code has no Ed25519: the vectors that expect SIG-03, and the known differences `PackageTest` lists, are left to `PackageTest` on the JVM.

### 3.3 Protocol simulation

The simulated transport of ble-protocol section 15.3 runs a leader and many singers in one process with configurable loss, duty cycle, connection-slot limit and latency (architecture A-07, NFR-TEST-01). Times are simulated, not wall-clock. The scenarios run on the JVM everywhere and, on a Mac, natively too (3.1): the JVM forgives some things Kotlin/Native does not, and a singer engine that stops shows there as a singer that misses a push.

| ID | Scenario | Parameters | Pass |
|---|---|---|---|
| S-01 | Join and first song | 25 singers join over 30 s; a 4 kB song not held locally is pushed | Every singer shows the complete song; none shows a partial one (FR-BLE-04) |
| S-02 | Delivery time, legacy carrier | 25 singers, 3 data sets, no extended set, 10 % frame loss, 4 kB song not local | All complete within 5 s of the push in simulated time (NFR-PERF-01, FR-BLE-03) |
| S-03 | Delivery time, local copy | As S-02, song held locally by every singer | All show it within 2 s (NFR-PERF-01) |
| S-04 | Group size | 50 and 100 singers, 1 to 3 data sets, extended set on and off | 25 meets S-02 (FR-BLE-10 MUST); 50 recorded against the same 5 s aim; singers beyond the table limit get join result 2 and the "full" message |
| S-05 | Degraded mode | No data set (`BCAST` = 0), 25 singers | Everything still arrives over GATT; record the time (ble-protocol 7.8) |
| S-06 | Repair | 30 % loss on a third of the singers | Missing ranges fetched over GATT; only missing ranges requested (FR-BLE-16); connection slots never exceeded (ble-protocol 10.8) |
| S-07 | Requests and delegates | 10 singers send requests, a delegate is appointed with a helper code, accepts and pushes | Requests reach the leader within 5 s simulated (FR-REQ-03); more than 3 pending gets `0x82` (FR-REQ-06); helper code expires after 120 s and locks after 3 wrong tries |
| S-08 | Loss of contact | Singers silent for 15 s, 2 min, 6 min | Lost after 10 s, rejoin on return, ended after 5 min (FR-GATH-10, FR-GATH-11) |
| S-09 | Leader restart | Leader process killed, restarted after 3 min and after 11 min | Resume offered and works within the 10-minute window, with the same `gid`, tokens and delegates (FR-GATH-13); not offered after it; record gone after the sweep (FR-DATA-08) |
| S-10 | End and leave | Singer leaves with op 10; leader ends | Count drops at once (FR-GATH-07); after the end the lyrics stay readable; once a singer leaves it holds no lyrics and has a memory (FR-DATA-01, FRD v0.30) |

The short CI set runs S-01, S-02, S-07, S-08 and S-10 with 25 singers. The full set runs everything before a release.

### 3.4 Fuzzing

Jazzer runs one target per parser of untrusted input (NFR-SEC-04, assessment SP-09, architecture section 10):

| Target | Input | Bound checked |
|---|---|---|
| Song parser and canonicaliser | Bytes as from a library or BLE | 64 KiB, line and field limits (song-format 5.5) |
| Setlist parser | `.zbs` bytes | 64 KiB, 200 entries |
| Library file, archive manifest, `releases.json` | JSON bytes | Size cap, unknown fields ignored |
| ZIP reader | Archive bytes | Entry count, total size, ratio, path rules (song-format 12.2, 12.8) |
| DEFLATE | Raw stream | Output cap equal to the document limit |
| CBOR decoder | Payload bytes | Size given in advance, depth ≤ 8, no indefinite lengths |
| Frame reassembly | Sequences of legacy and extended frames, source and repair (ble-protocol 7.3) | Two versions per document, at most `k` frames held per group |
| Erasure-code decoder | Any set of frames with indices, `k` and `fs` | `n` ≤ 256, frame sizes checked, no exception for any subset |
| Join-link payload | URL or intent text as the camera app delivers it | base64url length, then the CBOR bound (ble-protocol 6.5) |
| Leader's GATT write handlers | Join, Request, Control and Transfer writes, sealed or plain | 512-byte values, ranges ≤ 32, rate limits |

*(Built 2026-10-27; the two package targets 2026-11-06:)* 16 targets in two classes, `SongFormatFuzz` (song parser, setlist parser, library file, release index, archive manifest, whole archive through the ZIP reader, package manifest, a file from another app through `LibraryOpen`) and `ProtocolFuzz` (CBOR, every payload decoder and the signed state, DEFLATE with its cap, both beacon encodings, the join link, frame reassembly with repair ranges, the erasure decoder, the leader's GATT writes), in a `fuzz` source set of `core/songformat` and `core/protocol` with its own Gradle task `fuzzTest` on the JUnit 5 platform. Without `JAZZER_FUZZ=1` the task replays each target's saved inputs and is part of `check`; `bash scripts/fuzz.sh [seconds] [target]` fuzzes each target in turn. Jazzer saves a finding's input as `crash-<sha1>` in the module's folder, the task's working directory; `fuzz.sh` moves it to `src/fuzz/resources/<package>/<Class>Inputs/<target>/`, where the replay reads it, and it is committed with its fix; the working corpus in `.cifuzz-corpus/` is not. Not yet done: seeds from the conformance vectors, and the 60 s per target in CI (CI replays only).

Budgets: 60 s per target on every push in CI, 1 hour per target before a release. Seed corpora come from the conformance vectors. Every finding becomes a regression test before it is fixed. Pass: no crash, no uncaught exception, no time-bound overrun and no allocation above the target's bound in the long run.

### 3.5 Lint, UI and accessibility

- Lint with `MissingTranslation` and `ExtraTranslation` as errors (architecture A-16, guiDesign D-78); release fails on any lint error.
- Compose UI tests for:
  - the first-use path to the privacy screen (FR-GEN-06, FR-GEN-08);
  - the permission explanation before every permission request (FR-GEN-05);
  - the leader's notification-permission request, which singers never see (assessment SP-18);
  - text sizes (FR-DISP-05);
  - rotation keeping the current line (FR-DISP-04).
- By hand before each release:
  - ~~TalkBack navigation through home, join and the lyric view (NFR-ACC-01)~~ *withdrawn in v0.36: screen readers are not pursued until further notice (the owner; guiDesign D-92)*;
  - system font scale at 200 % with the largest lyric size (NFR-ACC-02);
  - contrast of both themes and the scrim against WCAG AA (FR-DISP-10);
  - the pseudo-locales `en-XA` and `ar-XB` for truncation and start/end mistakes (guiDesign D-78).

### 3.6 Search speed

A synthetic library of 2,000 songs is generated by `core/testing` from text written for the test, never real lyrics. It is imported on the slowest phone in the device matrix (section 7.1). A title search and a lyric-fragment search, 20 queries each, must each return within 300 ms (NFR-PERF-03, architecture Q4).

---

## 4. Device smoke tests

Run by hand on two phones, one of them the oldest Android version in the matrix, for every build uploaded to internal testing (RUNBOOK Step 9). The instrumented parts live in `app/src/androidTest`.

| ID | Test | Pass |
|---|---|---|
| D-01 | Fresh install, first use | Welcome, introduction, privacy screen before any permission (FR-GEN-08) |
| D-02 | Import a library from its release URL, then from a `.zbl` file, then the same file through *Delen → Zangbundel* from the file manager; then a library package (`.zbl` with `manifest.json`), valid and with one damaged song | Songs listed; report shown for bad songs of the archive (FR-LIB-07); file import works (FR-LIB-16); the shared file gives the same report and installs only after the user confirms (FR-LIB-18); the package installs whole, the damaged one is refused whole with the reason (FR-LIB-07, FR-LIB-08) |
| D-03 | Start a gathering, join from the list | Pre-start scan of at least 5 s (FR-GATH-16); join within one dialog |
| D-04 | Join with the camera app from the QR code | App opens on the join screen (FR-GATH-20, FR-GATH-23) |
| D-05 | Push three songs, one not held by the singer | All arrive; the third over the air |
| D-06 | Leader screen off for 5 minutes | Beacon keeps running (FR-GATH-15); notification text is the neutral one, also on the lock screen (assessment SP-17) |
| D-07 | Leave, end | Count drops; singer holds a memory and no lyrics |
| D-08 | Share the app from the About screen | Share sheet offers Quick Share; About shows the fingerprint `57:86:7B:…:9B:10` (assessment SP-20) |
| D-09 | Open a library from other apps (architecture A-24). Send a release archive and a library package, the second with a dot in its name before `.zbl`, through WhatsApp, Signal, Telegram, Discord, Gmail, a GitHub release download and Quick Share, to two phones: one on API 30 or lower, one on 31 or higher. Per channel, record whether *Delen* offers Zangbundel, whether tapping the file opens it, the intent's type and URI authority (debug log only), and the import result. Also: a VIEW of a `file:` URI and of the app's own FileProvider URI sent with `adb`. | *Delen → Zangbundel* imports from every channel that offers Share; nothing installs without the user's tap; the `file:` and own-provider URIs are refused (assessment SP-37); every channel's result is in `design/test-results/` before any document or listing says a tap opens the app |
| D-10 | *Over → Zoeken naar een nieuwe versie* (guiDesign D-86), on a phone with a build older than, equal to and newer than the latest GitHub release, and once in flight mode; a packet capture as G-03 during the tap | The answer names both versions correctly in each case; with flight mode it says GitHub is not reachable, within 15 s; the store button appears only for an older build and opens Play, F-Droid or the GitHub release page as the installer says; the capture shows one connection, to `api.github.com`, and none before the tap (FR-GEN-09, assessment SP-38) |
| D-11 | An iPhone singer in a campfire led by an Android phone (FR-GATH-24, FR-BLE-19). (a) With the app in front, three songs pushed a minute apart. (b) The app left for the home screen for a minute while a song is pushed, then opened again. (c) The phone locked for a minute while a song is pushed, then unlocked. | (a) Each song is shown within the time NFR-PERF-01 gives; the count of repairs a debug build prints on the Mac's console is noted, not judged (v0.31). (b), (c) The screen did not switch itself off while the campfire was shown; after the return the current song is shown within 15 s without the singer doing anything (15 s is a first choice: the beacon must be heard again and a repair run; NFR-PERF-01's times are for a singer that was listening). Run once on 2026-12-02: (b) 1 s and (c) 4 s, pass; (a) shown each time, with a repair for each song after the first (`design/test-results/2026-12-02-ios-d11.md`) |

---

## 5. Field tests

### 5.1 Purpose and what is measured

Field tests answer what no simulation can: the radio, the battery, the phones the groups own and how people read at a fire. The leader runs the `fieldtest` build (architecture A-20). Its local file records only these items:
- the SP-16 data set: advertising sets opened, frames repeated and repaired, connection attempts and failures, signal-strength bands, singer counts over time, versions;
- the Android major version and the radio's capability flags;
- the battery level over time.

*(Built 2026-10-27:)* the log's lines are described in architecture A-20; signal-strength bands and connection attempts are not measured yet. A tester shares it from the radio check with *Log delen*, which shows the file first.

Delivery times are measured by video (5.3). Singers' phones record nothing beyond what the build type they run records. A singer phone runs the `fieldtest` build only when it belongs to an adult tester (5.4).

### 5.2 Scenarios

| ID | Scenario | Set-up and procedure | Measure | Pass, or what it decides |
|---|---|---|---|---|
| F-01 | Capability survey | At a group meeting, testers open the `fieldtest` build's radio check on their own phones | Android major version; multiple advertising support; number of advertising sets that open; extended advertising and its maximum data length | Answers ble-protocol Q2; sets the device matrix of 7.1 |
| F-02 | Range | Open air, one leader, singers at 2, 5, 10, 15 and 20 m; a 4 kB song not held locally is pushed 5 times at each distance | Delivery time per phone (video), repairs (leader log) | Every push complete within 5 s up to 10 m (FR-BLE-03, NFR-PERF-01); beyond 10 m recorded, not required |
| F-03 | Group size | Singers in a circle within 10 m, at 10 and 25 phones, and 50 if that many phones can be gathered; 10 pushes alternating local and not local | Delivery time per phone; slots, repairs and scan-response load on the leader | Not local within 5 s and local within 2 s on every phone at 25 (NFR-PERF-01, FR-BLE-10); the result at 50 is recorded against the aim; informs ble-protocol Q13 and FRD Q1 |
| F-04 | Leader battery | Leader on a mid-range phone at 100 %, screen mostly on, night theme, low brightness, a push every 4 minutes, at least 10 singers, for 4 hours | Battery curve (leader log) | Leader runs 4 hours (NFR-PERF-02); answers ble-protocol Q3 |
| F-05 | Singer battery and the foreground service | Two equal singer phones for 2 hours, one with the singers' foreground service, one in a test build without it; then each with the screen locked for 10 minutes | Battery used; songs missed while locked | Singers use less than the leader (NFR-PERF-02); decides architecture Q3 |
| F-06 | Loss and recovery | Singers walk out of range for 15 s, 2 min and 6 min and return; leader app force-stopped and restarted after 3 min | Who recovered without touching the phone; resume offered | At least 95 % of returns recover without user action (NFR-REL-01, FR-GATH-10); ended after 5 min (FR-GATH-11); resume works (FR-GATH-13); informs ble-protocol Q9 |
| F-07 | Joining | Join from the list, with a join code, by camera-app QR (App Link verified and the browser fallback), in QR-only mode, and late after three songs | Taps and time to the first lyric; fingerprint shown | Late joiner gets the current song at once (FR-GATH-06); QR join pins the leader (FR-GATH-19); QR-only hides the code (FR-GATH-21); fingerprint matches on leader and singers (FR-GATH-18) |
| F-08 | Requests and delegates | Singers send requests and a free-text request; the leader appoints a delegate with the helper code; the delegate accepts and pushes | Time from send to the leader's screen | Within 5 s (FR-REQ-03); free text of up to 100 characters arrives (FR-REQ-02); the delegate works (FR-LEAD-40, FR-LEAD-45) |
| F-09 | Two gatherings | A second leader tries to start within range; then moves away and starts; then the first leader moves within range of the second | Refusal time; warning while leading | Start refused during the at-least-5-s scan (FR-GATH-16); warning shown while leading (FR-GATH-17); informs ble-protocol Q11 |
| F-10 | Reading at the fire | A real campfire evening with the group's own leader and consenting adults, using the store or closed-test build; observers take notes, nobody films people | Notes on readability, text size chosen, fit-to-width use, taps, whether the phone draws attention | Answers guiDesign Q10; checks D-48 (the phone is not the attraction) and FR-SING-11 by observation |
| F-11 | Sharing the app | Share from a Play install and from the GitHub APK to a phone without the app, over Quick Share and Bluetooth; later, check whether Play updates the shared copy | Installs; fingerprint on About; update behaviour | Installs and joins without leader action (FR-DIST-05, FR-DIST-09); decides architecture Q1 |

### 5.3 How delivery time is measured

A phone or camera films the leader's screen and the singers' screens together, with a running clock in view. The push moment is the leader's tap. A singer's delivery time is the first frame where the complete song is visible on that singer's screen. At 30 frames per second this is accurate to about 0.1 s.

Only screens are filmed: no faces, no hands that identify a person, no voices. Display names are left at their generic defaults (*Zanger 7*). The video is deleted once the times are written into the result file (section 8).

### 5.4 Participants, phones and consent

- **Adult testers** run the `fieldtest` build on their own phones or on project phones. Each adult tester signs the consent of section 5.5 first. The build is never installed on a child's phone (assessment SP-22).
- **Before release**, singer phones in field tests are adult testers' phones and project-owned phones. F-03 runs with as many phones as can be gathered, and the count is recorded (Q1, decided by the owner 2026-10-28). FR-BLE-10's 25 counts as verified only from a run with 25 or more, which may be a later run with a group's own phones and the store build.
- **Scouts** take part only after the app is public, with the store build on their own phones, at a normal campfire led by their own leader (F-10). The group's leadership agrees beforehand, and parents are informed through the group's usual channel. Nothing is recorded on a scout's phone and nobody is filmed.
- The project records the device model only on the session sheet, with the phone owner's consent, never in the app's file (assessment SP-16).

### 5.5 Consent text for the field-test build

Shown on the first start of the `fieldtest` build and signed on paper or by e-mail before a session.

**Nederlands.** *Toestemming testversie Zangbundel.* Deze testversie van Zangbundel houdt op deze telefoon een logbestand bij van hoe de Bluetooth-verbinding werkt: hoeveel uitzendkanalen openen, hoeveel berichten opnieuw verstuurd of opgevraagd worden, hoeveel verbindingen lukken of mislukken, de signaalsterkte in grove stappen, het aantal deelnemers, de Android-versie, de Bluetooth-mogelijkheden van de telefoon en het batterijniveau. Het bestand bevat geen namen, geen naam van het kampvuur, geen liedteksten, geen sleutels of codes en geen adressen van telefoons. Het verlaat de telefoon alleen als u het zelf deelt, via het deelmenu. U kunt op elk moment stoppen: verwijder de testversie, dan is het bestand weg. Meedoen is vrijwillig. Vragen: zangbundel@rfsee.nl. *Ik ben 18 jaar of ouder, ik heb dit gelezen en ik doe mee.*

**English.** *Consent for the Zangbundel test build.* This test build of Zangbundel keeps a log file on this phone about how the Bluetooth connection works:
- how many broadcast channels open;
- how many messages are repeated or requested again;
- how many connections succeed or fail;
- signal strength in coarse steps;
- the number of participants;
- the Android version;
- the phone's Bluetooth capabilities;
- the battery level.

The file holds no names, no campfire name, no lyrics, no keys or codes and no phone addresses. It leaves the phone only when you share it yourself, through the share menu. You can stop at any time: uninstall the test build and the file is gone. Taking part is voluntary. Questions: zangbundel@rfsee.nl. *I am 18 or older, I have read this and I take part.*

### 5.6 Consent text for iPhone testers (TestFlight)

TestFlight builds are the App Store build: no field log (architecture A-20 has no iPhone counterpart), nothing kept but the name, the look and the language (`SingerSettings.swift`), and no network but the update check on a tap (A-38). What reaches the developer comes from TestFlight itself. Per Apple's help *Invite external testers* (read 2026-12-10), a tester who joins through the public link shows as anonymous in App Store Connect, with installation date, sessions and crashes; a tester invited by e-mail shows with name and e-mail address too. Feedback reaches the developer only when the tester sends it from TestFlight; per Apple's help *View tester feedback* it comes with the device and its system version, and with the tester's e-mail address if they enter it. The text goes in the TestFlight *Beta App Description* of the external group and with every invitation, so a tester reads it before installing; installing after reading it is the consent, as no paper is signed for a public link.

**Nederlands.** *Toestemming testversie Zangbundel voor iPhone.* Deze testversie komt via TestFlight van Apple en is dezelfde app als in de App Store: hij houdt geen logbestand bij en bewaart alleen je naam, je weergave en je taalkeuze op de telefoon. De app zelf gaat alleen online als je op *Over* op *Zoeken naar een nieuwe versie* tikt: dan vraagt hij GitHub welke versie de nieuwste is. TestFlight laat de maker van de app zien wanneer je de testversie installeerde, hoe vaak je hem gebruikt en of hij vastloopt; wie via de openbare link meedoet, staat daarbij als anoniem, wie per e-mail is uitgenodigd met naam en e-mailadres. Feedback, met of zonder schermafbeelding, komt alleen bij de maker als je die zelf via TestFlight verstuurt, met het type telefoon en de iOS-versie, en je e-mailadres als je dat invult. Je kunt op elk moment stoppen: verwijder de app of stop met testen in TestFlight. Meedoen is vrijwillig. Vragen: zangbundel@rfsee.nl. *Ik ben 18 jaar of ouder, ik heb dit gelezen en ik doe mee.*

**English.** *Consent for the Zangbundel test build for iPhone.* This test build comes through Apple's TestFlight and is the same app as in the App Store: it keeps no log file and stores only your name, display settings and language choice on the phone. The app itself goes online only when you tap *Check for a new version* on *About*: then it asks GitHub which version is the latest. TestFlight shows the app's maker when you installed the test build, how often you use it and whether it crashes; if you joined through the public link you appear as anonymous, if you were invited by e-mail with your name and e-mail address. Feedback, with or without a screenshot, reaches the maker only when you send it yourself through TestFlight, with your phone model and iOS version, and your e-mail address if you enter it. You can stop at any time: delete the app or stop testing in TestFlight. Taking part is voluntary. Questions: zangbundel@rfsee.nl. *I am 18 or older, I have read this and I take part.*

---

## 6. Security and privacy checks per release

### 6.1 Android

| ID | Check | How | Pass |
|---|---|---|---|
| G-01 | Permissions | Read the merged manifest of the release bundle | Exactly RUNBOOK Step 5; no camera, location only with `maxSdkVersion="30"`, no install permission (assessment S1) |
| G-02 | Backup | Merged manifest and `data_extraction_rules.xml`; `adb shell bmgr` backup attempt on a test phone | Backup and device transfer exclude everything (NFR-PRIV-02, assessment SP-05) |
| G-03 | Network during a gathering | A local packet-capture app on the leader's and a singer's phone (for example PCAPdroid from F-Droid) during D-05 | No network connection at all (FR-BLE-01, FR-NET-01) |
| G-04 | Network during import | The same capture during D-02 | Connections only to the library's host and its download servers; user agent `Zangbundel/<versionName>` (FR-NET-03, architecture A-14, privacy policy) |
| G-05 | Logs | `adb logcat` of the release build through D-01 to D-07 with a display name and a request text set | None of display name, request text, token, key or gathering name appears (NFR-SEC-03, architecture A-20) |
| G-06 | Dependencies | Diff of `./gradlew :app:dependencies` and `verification-metadata.xml` against the last release; review of every new or changed artefact | Every artefact is in architecture section 8 and FLOSS; no Google proprietary group (NFR-SEC-05, FDROID-RUNBOOK) |
| G-07 | Reproducibility | Build the tag twice on clean machines, compare with `diffoscope` | Identical apart from the signature (FDROID-RUNBOOK Step 7) |
| G-08 | Signature | `apksigner verify --print-certs` on the GitHub APK and a Play install | SHA-256 `57:86:7B:…:9B:10` on both (RUNBOOK Step 6) |
| G-09 | Fuzzing | Long budget of 3.4 done | No open finding |
| G-10 | Assessment | `design/security-privacy-assessment.md` | Re-run for anything added since the last pass (its section 7) |

### 6.2 iPhone

For every build that goes to App Store review or to external TestFlight testers, on the archive made from the release commit (`docs/IOS-RUNBOOK.md` Step 7). The iPhone app only sings (architecture A-34), so it has no leader, library, import or network path to check. The shared parsers are covered by G-09. Results go in the same file as the Android checks of that version, or in their own.

| ID | Check | How | Pass |
|---|---|---|---|
| G-11 | Permissions and entitlements | `plutil -p` on the archive's `Info.plist`; `codesign -d --entitlements -` on the app inside the `.ipa` exported for the App Store (Organizer, *Distribute App*, *Export*; unzip the `.ipa`, the app is under `Payload/`) | One usage description, `NSBluetoothAlwaysUsageDescription`, in Dutch, English and German; no `UIBackgroundModes` or queried schemes; one URL type, the scheme `zangbundel` (from 0.7.0, SP-55); entitlements no more than the application and team identifiers, `com.apple.developer.associated-domains` with `applinks:pe1mew.github.io` only (from 0.7.0, SP-55) and `beta-reports-active` (TestFlight), with `get-task-allow` absent or false; the archive itself is signed for development and carries `get-task-allow`, so it is not the one to judge (assessment S1, SP-46) |
| G-12 | Storage and backup | On a phone with the debug build: `-setname` from the Mac (the debug launch flags in `ios/Zangbundel/SingerView.swift`) prints the folder's backup mark and the name file's protection; `-setlook` sets the look, whose file is in the same folder; Xcode's *Devices and Simulators* → *Download Container* lists every file the app wrote; then an unencrypted backup of that phone made in Finder, searched for `singer-name.txt`, `lyric-look.txt`, `app-language.txt` and the app-switcher pictures under `Library/SplashBoard` (assessment SP-53) | Two files only of the app's own, three when a language is chosen on *Instellingen* (from 0.6.0, D-95), in Application Support, marked excluded from backup and protected until first unlock; neither is in the backup; whether the app-switcher pictures are is recorded (assessment SP-49, SP-52, SP-53) |
| G-13 | Network | `nm -u` on the archive's binary for networking symbols (URL session, sockets, the Network framework, name lookup), and a search of the Swift sources for `URLSession`, `Data(contentsOf`, `NWConnection`, `import Network`, `WKWebView` and `AsyncImage`; on a phone, *App Privacy Report* (Settings → Privacy & Security) switched on before D-11, then one tap on *Zoeken naar een nieuwe versie* on *Over* after it | From 0.6.0 (architecture A-38): `nm -u` shows the URL session's symbols and no socket, Network framework or name lookup; the source search finds network code only in `UpdateCheck.swift`, which requests only `api.github.com` and follows no redirect (the App Store address there is opened by the system on a tap, the manual's and the project's in the browser). The report lists no network activity of Zangbundel during the campfire, and after the tap one contact, `api.github.com` (assessment SP-54). Up to 0.5.9: no such symbol or call and no activity at all. The links on *Over* open in the browser, whose traffic is the browser's (FR-BLE-01, FR-NET-01, assessment SP-32) |
| G-14 | Logs and debug code | `nm` and `strings` on the archive's binary; the bundle's file list; the phone's log in Console on the Mac through D-11 with a name and a join code set | No `RadioProbe` or `ConformanceView` symbol, no `singer:` line, no corpus file; nothing of the name, the code or the campfire name in the app's log (NFR-SEC-03, assessment SP-45) |
| G-15 | Dependencies | Diff of `verification-metadata.xml` and the Apple targets' dependencies (`./gradlew :core:framework:dependencies`) against the last iOS release; the libsodium version inside the binding (`strings` on `libsodium.a` inside the binding's `iosArm64` klib in the Gradle cache: 1.0.22 as of 0.5.8) | Every artefact in architecture section 8 and free; a changed binding or libsodium version reviewed and recorded (NFR-SEC-05, assessment SP-48) |
| G-16 | Version and identity | The archive's `Info.plist`; `python3 scripts/ios-assets.py --check` | Bundle identifier `nl.pe1mew.zangbundel.app`; version and build equal Android's `versionName` and `versionCode` of the same commit (`docs/IOS-RUNBOOK.md` Decisions) |
| G-17 | Provenance | `git status` and `git describe` in the checkout the archive was made from; the build number App Store Connect shows | The archive is made from a clean checkout of the release commit, and App Store Connect shows that build number. Apple re-signs and encrypts what it ships, so a byte comparison like G-07 is not possible |
| G-18 | Privacy declarations | `ios/Zangbundel/PrivacyInfo.xcprivacy`; `nm -u` on the binary for the required-reason APIs that are C functions, and a search of the Swift sources for the Foundation ones (`nm` cannot see calls made through Objective-C); App Store Connect's App Privacy page; the privacy policy's item *On an iPhone* | No tracking, no data collected; the reasons declared cover every required-reason API the binary uses (C617.1 only, as of 0.5.8); the label is *Data not collected*; the three agree with each other and with the code |
| G-19 | Export compliance | `docs/IOS-RUNBOOK.md` Step 4 against the code; the build's answers in App Store Connect; Pricing and Availability | The algorithms are those of Step 4 and the answers still fit them; France and China mainland left out unless their documents exist (`docs/IOS-RUNBOOK.md` checklist) |
| G-20 | Assessment | `design/security-privacy-assessment.md` | Re-run for anything added to the iPhone app since the last pass (its section 7, section 5.3) |

---

## 7. Devices and the closed test

### 7.1 Device matrix

F-01 builds the matrix from the phones the groups actually own. Until it has run, the minimum set is:
- one phone on Android 8 or 9 (API 26–28, location permission path);
- one on Android 12 or later (Nearby devices permissions);
- one on the newest Android version available;
- one phone without extended advertising, if one can be found (the legacy carrier only).

The matrix records, per phone, the Android major version and the capability flags. The model goes only on the session sheet (5.4).

### 7.2 Closed test on Play

RUNBOOK Step 7: at least 12 opted-in testers for 14 consecutive days on the track "Scouting testers"; recruit 15 to 20 adults (leaders and parents) so a drop-out does not restart the clock.

Testers:
- run D-01 to D-08 in their own words;
- hold at least two gatherings with each other;
- report through GitHub issues or `zangbundel@rfsee.nl`.

The closed-test build is the release build, not the field-test build; it records nothing.

---

## 8. Recording results

Each session or run gets a file in `design/test-results/`, named `YYYY-MM-DD-<id>.md` (for example `2026-11-14-F-03.md`). Each file holds:
- the scenario IDs;
- the build (`versionName`, `versionCode`, build type);
- the devices (Android major version and capability flags; models only with consent);
- the participants as a count, never names;
- the conditions (open air or indoors, distance, weather);
- the measurements;
- pass or fail per criterion;
- which open questions the result answers.

Exported field-test logs are summarised into the file and then deleted. Raw logs do not go into the repository.

When a result closes an open question, the owning document marks it resolved and cites the result file. That is the same route the architecture used for its decisions.

---

## 9. Release gate

A production release (RUNBOOK Step 9) needs all of these:

1. Every automated layer of section 2 green on the release commit.
2. D-01 to D-08 passed on the internal-testing build of that commit.
3. G-01 to G-10 passed.
4. For the first release: F-02, F-03 with as many phones as could be gathered (5.4), F-04 and F-06 passed, with result files. For a later release: the F-scenarios rerun whenever the protocol or `platform/ble` changed since the last pass.
5. For the first release: the 14-day closed test completed.

An iPhone release (App Store review, or external TestFlight testers) needs:

1. Every automated layer of section 2 green on the release commit, the Apple targets included.
2. D-11 passed with the build from TestFlight against an Android leader of the same version; its repair count is printed only by a debug build and is not recorded for this gate.
3. G-11 to G-20 passed, and G-09 for the shared parsers.

---

## 10. Traceability

| Requirement | Tests |
|---|---|
| FR-BLE-03, NFR-PERF-01 | S-02, S-03, F-02, F-03 |
| FR-BLE-04 | S-01, unit tests of reassembly |
| FR-BLE-10 | S-04, F-03 |
| FR-BLE-16 | S-06 |
| FR-BLE-17 | Unit tests of sealing; G-03, G-05 |
| FR-BLE-19 | D-11 (a); the radio probe (`design/test-results/2026-11-29-ios-radio-probe.md`); F-03 with an iPhone among the singers |
| NFR-PERF-02 | F-04, F-05 |
| NFR-PERF-03 | 3.6 |
| NFR-REL-01, FR-GATH-10, FR-GATH-11 | S-08, F-06 |
| FR-GATH-13, FR-DATA-08 | S-09, F-06, unit tests of the sweep |
| FR-GATH-06, FR-GATH-18, FR-GATH-19, FR-GATH-21, FR-GATH-23 | F-07, D-04 |
| FR-GATH-15 | D-06, F-05 |
| FR-GATH-16, FR-GATH-17 | D-03, F-09 |
| FR-GATH-07, FR-DATA-01 | S-10, D-07 |
| FR-REQ-02, FR-REQ-03, FR-REQ-06 | S-07, F-08 |
| FR-LEAD-40, FR-LEAD-45 | S-07, F-08 |
| FR-LIB-07, FR-LIB-15, FR-LIB-16 | D-02, unit tests of staging |
| FR-LIB-08, FR-LIB-09 | D-02; conformance cases of the library manager's test libraries (FDS O-04); unit tests of the package reader and of L006's UUID rule; fuzz targets of the manifest parsers (assessment SP-09) |
| FR-LIB-18 | D-02, D-09; unit tests of the intent dispatch and URI checks (assessment SP-37) |
| FR-GEN-09 | D-10; unit tests of `AppUpdateCheck` (the answer's parser, the version comparison, the store choice) |
| FR-GEN-10 | The built app's Info.plist holds one usage description, Bluetooth, and no other (checked at each iOS release); the first screen before the question (guiDesign D-89) |
| FR-GATH-24 | D-11 (b), (c); the first screen's sentence (guiDesign D-89) |
| FR-DIST-05, FR-DIST-09 | D-08, F-11 |
| FR-GEN-05, FR-GEN-06, FR-GEN-08 | 3.5, D-01 |
| FR-DISP-04, FR-DISP-05, FR-DISP-10, NFR-ACC-01, NFR-ACC-02 | 3.5 |
| FR-SING-11 | F-10 |
| FR-DATA-07 | Unit tests of storage logic |
| FR-DATA-09 | `CampfireRecordTest` (the record holds only the permitted items, escaping, the season count); the phone test `design/test-results/2026-10-27-statistics.md` |
| FR-NET-01, FR-NET-03, NFR-SEC-03 | G-03, G-04, G-05 |
| NFR-PRIV-02 | G-02 |
| NFR-SEC-04 | 3.4, G-09 |
| NFR-SEC-05 | G-06, G-07 |
| NFR-TEST-01 | 3.3 |
| NFR-MAINT-01 | 3.2 |

---

## 11. Open questions

| # | Question | Affects |
|---|---|---|
| Q1 | *Closed 2026-10-28, by the owner:* as many phones as can be gathered before the release and more after it, with no fixed count: this is a volunteer project by scouts. The count reached is recorded (5.4, section 9). | F-03, FRD Q1 |
| Q2 | Which group or groups host the field tests and F-10, and when (season, weather)? | Section 5 |
| Q3 | *Closed 2026-10-28, by the owner:* screens are filmed as 5.3 describes. | F-02, F-03 |
