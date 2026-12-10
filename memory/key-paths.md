# Key Paths

Moved verbatim from `CLAUDE.md` on 2026-10-25 to keep the project file under about 15k characters; the project file's Before You Start row "Looking for a file or a folder" points here. Keep rows in step with the repository. The design sections and code paths (moved from `memory/MEMORY.md` on 2026-11-30) and the repository tree (moved from `CLAUDE.md` on 2026-11-30) follow the table.

| Path | What it is |
|------|-----------|
| `design/functional-requirements.md` | The FRD. Numbered requirements over 20 sections plus Appendix A, phases P1–P3, assumptions, open questions. `check-design.sh` prints the current count. |
| `design/ble-protocol.md` | BLE protocol 1.0 (document version in its header): beacon, carousel, GATT, CBOR payloads, procedures, traceability table. |
| `design/song-format.md` | Song file and library specification: ChordPro profile, metadata, canonical form, content hash, line list, release archive (`.zbl`), setlists (`.zbs`). |
| `design/guiDesign.md` | GUI design: numbered decisions D-nn, screen families, singer and leader mode, traceability, open questions. |
| `design/architecture.md` | Architecture: decisions A-nn, module layout under `android/`, runtime structure, data lifecycle, dependency list, build, test layers. Decisions taken by the owner 2026-10-22; open questions Q1–Q5 wait for builds and field tests. |
| `design/test-plan.md` | Test plan: layers and pass criteria, simulation S-01–S-10, fuzz targets, device D-01–D-08, field F-01–F-11, security checks G-01–G-10, consent text, closed test, release gate, traceability. |
| `design/gui/`, `design/ble/` | GUI assets and diagrams; BLE sequence diagrams. Each folder's README has the render command (PlantUML needs `-charset UTF-8` on Java 8). |
| `design/proposals/` | Dated change proposals; the first, `2026-10-25-erasure-coding.md`, is ble-protocol Q21 and FRD Q14. Approved content moves into the specification it changes. |
| `design/prompts.md` | Dated record of the prompts that produced the specs. |
| `design/security-privacy-assessment.md` | Secure-by-design and privacy-by-design principles, assessment of the design, findings and accepted risks. |
| `scripts/check-design.sh` | Checks requirement IDs, cross-references and dependency versions across `design/`. |
| `memory/MEMORY.md` | Memory index: current state, decisions, key paths. |
| `memory/gotcha-log.md` | Problem → root cause → fix journal. |
| `.claude/review-profile.md` | Risk tiers and guarantee surfaces for pre-commit review. |
| `changelog.md` | Keep a Changelog format; every notable change gets a line under `[Unreleased]`. |
| `docs/RUNBOOK.md` | Google Play: fixed decisions, account and app setup, data safety, permissions declarations, signing, tracks and the 12-tester rule, store listing, release flow. |
| `docs/privacy-policy.md` | The privacy policy the Play listing links to. A published surface: wording changes are reviewed at full depth. |
| `license.md`, `LICENSE`, `NOTICE` | Code: Apache 2.0 (Commons Clause removed 2026-10-20 for F-Droid). App graphics (icon, store graphics, background photograph): CC BY-SA 4.0. Other content: CC BY-NC 4.0. Lyrics: not in this repo. |
| `android/README.md` | Build and test commands, module table, where `keystore.properties` goes. |
| `android/gradle/libs.versions.toml` | Every toolchain and dependency version, pinned (A-19); a new dependency needs a row in architecture section 8. `gradle/verification-metadata.xml` holds the checksums. |
| `android/app/build.gradle.kts` | Application ID, `versionCode`/`versionName`, build types, signing from `keystore.properties`, lint rules, bundle splits off. |
| `docs/ANSSI-DECLARATION.md` | France: what decree 2007-663 requires of the app, the owner's steps to the App Store in France, a French draft of the declaration's technical part. |
| `docs/FDROID-RUNBOOK.md` | F-Droid: requirements check, signing decision, anti-features, in-repo store metadata, fdroiddata metadata file, local test, merge request, updates. |

## Design sections and code paths

Moved verbatim from `memory/MEMORY.md` (Key File Paths) on 2026-11-30; its `changelog.md` row, which repeated the table above, was dropped.

| Path | Why it matters |
|------|----------------|
| `design/functional-requirements.md` section 1.3 | ID and priority conventions every other document relies on |
| `design/functional-requirements.md` section 20 | Requirement summary by phase; derived from the body, update it when adding or re-tiering a requirement |
| `design/ble-protocol.md` section 7 | The broadcast carousel: the part most likely to change after field tests |
| `design/ble-protocol.md` section 9.8 and 10.12 | Control commands (delegate ops 1–8, helper code op 9, leave op 10) and the delegate procedure |
| `design/ble-protocol.md` section 16 | Protocol-to-requirement traceability; add a row for every new FR-BLE/FR-GATH/FR-LEAD requirement |
| `design/song-format.md` section 8–9 | Canonical form, content hash and line list that the protocol hashes against |
| `design/song-format.md` section 12–13 | Release archive and setlists; the library repository's validator and release tool implement them |
| `design/guiDesign.md` | Numbered GUI decisions D-nn; section 2 (D-48) ranks above later decisions; open questions at the end |
| `design/gui/README.md` | Backdrop assets, rights and consent checklist, measurements, render command for the flowchart |
| `design/ble/README.md` | Sequence diagrams per scenario, render command, findings |
| `design/test-results/` | Result files `YYYY-MM-DD-<id>.md` (test plan section 8); first: `2026-10-25-F-01.md` |
| `android/core/protocol/src/main/kotlin/nl/pe1mew/zangbundel/core/protocol/` | `cbor/`, `frame/`, `fec/`, `payload/`, `beacon/`: the wire layer; `carousel/`, `engine/`, `gatt/`: what runs it; `Platform.kt` and `payload/PlatformDeflate.kt` are the platform seam (A-28) |
| `android/core/model/src/main/kotlin/nl/pe1mew/zangbundel/core/model/Portable.kt` | What Java gave the core, written out for every platform: UTF-8 both ways, hex, base64 and base64url, `ByteSink` |
| `android/core/songformat/src/main/kotlin/nl/pe1mew/zangbundel/core/songformat/` | `SongParser`, `LibraryFileParser`, `LibraryImport`, `ArchiveImport` with `ZipReader`, `Setlist*`; `Platform.kt` is the platform seam (A-27), `IsoTime` the date-time of the release index |
| `android/core/testing/src/main/resources/conformance/` | Song, archive and setlist vectors with `index.txt`; byte-exact by `.gitattributes`; generators lived in the session scratchpad |
| `design/test-results/2026-10-25-S-01-06.md` | Simulation scenarios S-01 to S-06 and what each protocol version changed |
| `android/README.md` | Build commands, module table, `keystore.properties` layout |
| `android/gradle/libs.versions.toml` | Pinned versions; comment explains the SDK 36 ceiling on AndroidX |

## The repository tree

Moved verbatim from `CLAUDE.md` (Architecture) on 2026-11-30; only the `CLAUDE.md` label, which said "this file", was changed.

```
Zangbundel/
├── CLAUDE.md                     ← the project file (Layer 1)
├── design/
│   ├── prompts.md                ← the original ask, verbatim
│   ├── functional-requirements.md  ← FRD: what the app must do (canonical)
│   ├── ble-protocol.md           ← how leader and singers talk (depends on FRD)
│   ├── song-format.md            ← song file, library, release archive and setlist spec (depends on FRD and protocol)
│   ├── guiDesign.md              ← GUI decisions D-nn for every screen (depends on FRD)
│   ├── architecture.md           ← how the app is built: decisions A-nn, modules, storage, build, tests
│   ├── test-plan.md              ← what is tested, how, pass criteria, field tests, release gate
│   ├── security-privacy-assessment.md ← findings SP-nn, accepted risks
│   ├── test-results/             ← one file per test run, YYYY-MM-DD-<id>.md
│   ├── proposals/                ← dated change proposals awaiting the owner's approval
│   ├── gui/                      ← backdrop photograph and exports, singer-mode flowchart (.puml/.svg/.png)
│   ├── ble/                      ← BLE sequence diagrams per scenario (.puml/.svg/.png)
│   ├── icon/                     ← app icon master, launcher layers, feature graphic
│   └── icon-proposals/           ← the six icon proposals and their contact sheet
├── scripts/check-design.sh       ← cross-document consistency check; ios-strings.py writes the iOS string catalogs from the Android string files and ios/strings/ (A-33); ios-assets.py writes the iOS icon, launch screen, backdrop, palette, fingerprint words and version (ios/Version.xcconfig) from the Android and design files (A-33); store-metadata.sh writes fastlane/ from docs/store-listing/; fdroid-container-test.sh builds as F-Droid does; check-translation.py checks the app's languages, test-check-translation.py checks that check
├── fastlane/metadata/android/    ← F-Droid's store texts and graphics, generated; never edit by hand
├── docs/
│   ├── RUNBOOK.md                ← Google Play setup, signing, tracks, release flow
│   ├── ANSSI-DECLARATION.md      ← France: the declaration to ANSSI, steps and draft
│   ├── FDROID-RUNBOOK.md         ← F-Droid requirements, signing decision, metadata, submission
│   ├── TRANSLATING.md            ← for translators and reviewers: rules, the check script, pull requests
│   ├── privacy-policy.md         ← published for the Play listing (EN + NL)
│   ├── privacy/, j/              ← GitHub Pages: rendered privacy policy, join-and-install page
│   ├── app-links/                ← assetlinks, Apple app-site-association template, intent filters (join link)
│   ├── fdroid/                   ← F-Droid build metadata, copied into a fork of fdroiddata at submission
│   └── store-listing/            ← listing texts and graphics for Play, the source of fastlane/
├── wiki/                         ← sources of the GitHub wiki: Home, Handleiding (nl), Manual (en); the owner pushes them to the wiki repo
├── memory/                       ← MEMORY.md index, gotcha-log.md, machine-*.md, session records (committed, shared)
├── .claude/                      ← review-profile.md, launch.json (preview servers)
├── raw/                          ← owner's scratch folder, ignored by git
├── README.md, changelog.md, contributing.md, code_of_conduct.md, license.md, LICENSE, NOTICE
├── .gitattributes                ← LF for scripts; conformance vectors byte-exact (-text)
├── .github/workflows/android.yml ← CI: design check, unit tests, lint, unsigned release APK
├── ios/                          ← the iOS app's Xcode project (A-29, `ios/README.md`)
└── android/                      ← the Gradle project: core/{model,songformat,protocol,testing,framework}, platform/{ble,crypto,storage,net,apple}, app
```
