# Proposal: what the specifications must say before the iOS app gets Bluetooth

| Field | Value |
|---|---|
| Proposal | Fill the specification gaps that `design/proposals/2026-11-28-ios-preparation.md` section 5 lists, before any CoreBluetooth code is written: what an iPhone can and cannot do in a gathering, the requirements and decisions that follow, and what must be measured on a real iPhone first. |
| Date | 2026-11-29 |
| Status | **Proposed; decision 1 (the probe) approved by the owner on 2026-11-29 ("Approve the probe") and built; first measurements in `design/test-results/2026-11-29-ios-radio-probe.md` (the name in encoding B arrives as 3 of 6 bytes; the XR has no extended scanning; the legacy carrier is heard well).** Nothing in the FRD, the protocol, the GUI design or the architecture is changed by this document. The assessment has its entry (SP-46), because that must exist before the design; `docs/IOS-RUNBOOK.md` exists as a draft. |
| Asked by | The owner, 2026-11-29: "Start the specification pass". |
| Affects | `design/functional-requirements.md` (2.4, 3, 6, 7, 8.5, 17, 18), `design/ble-protocol.md` (6.3, 7.8, 15.2, open questions), `design/guiDesign.md` (D-24, D-76, new decisions), `design/architecture.md` (new decisions after A-29, section 8), `design/test-plan.md` (device and field tests), `design/security-privacy-assessment.md` (SP-46 and later entries), `docs/IOS-RUNBOOK.md`, `docs/privacy-policy.md`, the join page under `docs/j/` |
| Requirements | FRD section 1.2 and 2.4 (iOS later, same functions, interoperable over BLE); FR-BLE-01, FR-BLE-02, FR-BLE-08; FR-GEN-05; FR-GATH-15; FR-DIST-01; NFR-PORT-01; constraints 3 and 11 |

## 1. Where things stand

- The shared core (`core/model`, `core/songformat`, `core/protocol`) runs on an iPhone: the development shell passes the conformance corpus on the owner's iPhone XR with iOS 18.7.7 (`design/test-results/2026-11-29-ios-shell.md`, architecture A-27 to A-29).
- Nothing on iOS uses the radio, stores anything or asks a permission.
- The specifications mention iOS in a few places, all written before an iPhone was on the desk: FRD 2.4 ("later"), constraint 3 and 11, FR-BLE-08; ble-protocol 6.3 (encoding B), 7.8 (degraded mode) and 15.2 ("iOS (future)"). None of it has been checked against a real iPhone.

This proposal separates three kinds of statement, because the honesty rule of `CLAUDE.md` needs them apart:

- **Known:** what Apple's platform documents and what does not depend on a device.
- **To measure:** what the documents leave open or what the protocol assumes, to be settled by a radio probe on the XR (section 3) before the design is fixed.
- **To decide:** what is the owner's (section 8).

## 2. What an iPhone can and cannot do

### 2.1 As a singer (CoreBluetooth central)

| Subject | Status | What it means |
|---|---|---|
| Scanning in the foreground with duplicates allowed | Known | The app gets a callback per advertisement received, with manufacturer data. This is what the broadcast carousel needs. |
| Scanning in the background | Known | Only with a service UUID filter, without duplicates, and slowly. A singer whose app is in the background or whose screen is locked receives no carousel. It catches up over GATT when it returns (ble-protocol 15.2 says so already). |
| Keeping the screen on | Known | The app can stop the screen from dimming while a gathering is shown (`isIdleTimerDisabled`). No permission. |
| Manufacturer data of an Android leader's legacy frames | To measure | Expected to arrive. How many of the leader's advertising events an iPhone delivers to the app decides whether NFR-PERF-01 holds for an iOS singer; on Android singers it was 17 to 40 % (FRD Q14). |
| Extended advertising frames (up to 247 bytes) | To measure | The XR's chip supports Bluetooth 5 and iOS reports support through `CBCentralManager.supports(.extendedScanAndConnect)`. Whether the app receives the manufacturer data of a non-connectable extended advertisement whole is not documented clearly. If not, an iOS singer stays on the legacy carrier, which the protocol allows (7.1). |
| The leader's address | Known | iOS never shows a Bluetooth address. The app gets an identifier per device that is stable on that iPhone only. The core's `DeviceAddress` must be able to hold it; frames are tied to a gathering by `gid`, not by address, so the protocol itself is not affected. |
| GATT as a client to an Android leader | Known | Supported in the foreground. The MTU is negotiated by iOS (185 is typical); the Transfer procedure already works at MTU 23 (ble-protocol Q22). |
| Permission | Known | One system question, "Zangbundel would like to use Bluetooth", with the app's own sentence (`NSBluetoothAlwaysUsageDescription`). **No location permission**, unlike Android. |

### 2.2 As a leader (CoreBluetooth peripheral)

| Subject | Status | What it means |
|---|---|---|
| What can be advertised | Known | A local name and service UUIDs, nothing else. No manufacturer data, no extended advertising, one advertisement. So no broadcast carousel from an iPhone: degraded mode only (ble-protocol 7.8). |
| Room in the advertisement | **To measure, and a risk** | Apple documents 28 bytes in the advertisement for the two keys together and 10 more bytes in the scan response for the local name only. The 128-bit service UUID takes 18 of them. Encoding B (ble-protocol 6.3) needs a local name of up to 29 bytes. **It is likely that an iPhone truncates it**, and then encoding B as specified does not work. The probe must show what an Android phone actually receives. |
| Advertising in the background | Known | The local name is dropped and the service UUID moves to an Apple-specific area only other iPhones can find. An iOS leader works with the app in front and the screen on, and not otherwise. FR-GATH-15 ("keeps running while the screen is off") cannot be met on iOS. |
| GATT server | Known | Supported in the foreground. How many singers can be connected at once is not documented; ble-protocol's slot handling with `BUSY` covers whatever the number is. |
| The phone's name | **To measure, and a privacy risk** | Every phone has the standard *Device Name* characteristic, readable by a connected device. On an iPhone it may hold the name the user gave the phone ("Anna's iPhone"). If so, every singer that connects to an iOS leader can read the leader's first name. The app cannot change it. See SP-46. |
| Capacity | To measure | Degraded mode is one connection per singer per change. The protocol says it meets the FRD "only for small groups" without a number. |

### 2.3 Other platform facts

| Subject | Status | What it means |
|---|---|---|
| Installing without internet | Known | Not possible (FRD constraint 11). FR-DIST-05 to FR-DIST-07 do not apply to iOS. |
| The join QR code | Known | The system camera opens `https://pe1mew.github.io/Zangbundel/j…` in the app when the site serves an `apple-app-site-association` file naming the app, beside the existing `assetlinks.json`. The app needs no camera permission. This needs the paid developer account (the file names a team identifier). |
| Libraries | Known | Downloading over HTTPS and opening a `.zbl` from the Files app or a share sheet are ordinary iOS functions without a permission. |
| Languages | To decide | iOS does not read Android's `strings.xml`. Either the iOS strings are generated from the Android files, so that `scripts/check-translation.py` keeps guarding one source, or they are kept by hand. |
| The store | Known | The App Store requires the paid Apple Developer Program; so does TestFlight. Privacy labels must match the Play Data safety form: nothing collected. |

## 3. A radio probe before the design

A debug-only screen in the iOS shell, in two halves. It is the iOS counterpart of the Android radio check and two-phone test (assessment SP-23, SP-24).

**Listening (the iPhone as singer),** against an Android leader running an ordinary test gathering:

1. Does the beacon arrive, and its manufacturer data whole?
2. What share of the leader's legacy frames reaches the app, over a minute, with duplicates allowed?
3. Do extended frames arrive, and whole?
4. Can it connect, and what MTU does it get?
5. What does the Android leader's *Device Name* read as?

**Sending (the iPhone as leader),** observed by an Android phone:

6. How many bytes of the local name does the Android phone receive, in the advertisement and in the scan response? Does encoding B fit?
7. What does the iPhone's *Device Name* characteristic return to a connected Android phone?
8. How long after a change of the local name does the Android phone see the new one?
9. What happens to all of this when the iPhone's screen locks?

The probe needs the Bluetooth permission and transmits, so it has its own conditions in SP-46: debug builds only, a fixed neutral test name, nothing personal sent, nothing kept but the counts shown on screen.

## 4. Proposed changes to the FRD

To be written into the FRD by the owner's approval, with a new version. Proposed texts; the numbers are the next free ones in each area.

**2.4 Platforms** becomes: Android phones and tablets (P1); iPhone from iOS 17, built after the Android app, with the limits of constraint 14.

**FR-GEN-10** (MUST, P1) — On iOS the app MUST ask for the Bluetooth permission only, at the moment the user first joins or starts a gathering, after explaining in plain language why. It MUST NOT ask for location, camera, contacts, notifications or tracking.

**FR-GATH-24** (MUST, P1) — While a gathering is shown on an iPhone, the app MUST keep the screen on, and MUST tell the singer once that lyrics stop arriving when the app is left or the phone is locked. On return it MUST catch up by itself.

**FR-GATH-25** (MUST, P1) — An iPhone that leads MUST tell the leader, before the gathering starts, that it leads with limited capacity and only while the app stays in front with the screen on. *(Only if the owner decides that an iPhone may lead: section 8, decision 2.)*

**FR-BLE-19** (MUST, P1) — An iOS singer MUST receive the broadcast of an Android leader without connecting for each song, as an Android singer does. *(Pass criterion to be set after the probe.)*

**FR-BLE-08** stays as it is ("in either role") or is narrowed to "as a singer; as a leader where the platform allows", by decision 2.

**FR-DIST-01** is already written for the App Store.

**New constraint 14:** an iPhone takes part only while the app is in front; it cannot run the broadcast as a leader; it cannot be installed or pass the app on without internet (constraint 11).

**New open questions:** the capacity of an iOS leader; whether NFR-PERF-01 holds for iOS singers on the legacy carrier alone.

FR-GATH-15 gets one sentence: on iOS the platform's limit is that nothing runs with the screen off.

## 5. Proposed changes to the other documents

- **ble-protocol.** 15.2 loses "(future)" and is rewritten from the probe's results. 6.3 is confirmed or replaced: if the local name is truncated, the iOS leader needs another way to carry the 12 beacon bytes (a shorter text form, or a readable characteristic with only the gathering marker in the name); that is a protocol change, with a version and a conformance vector. 7.8 gets the measured capacity. A new open question holds the probe until it is done. `DeviceAddress` is described as opaque.
- **guiDesign.** D-24 ("a device that cannot lead says so, once") is extended to the iPhone, with decision 2. New decisions: the one Bluetooth question and its explanation; the "keep the app in front" notice; no notification and no foreground-service wording on iOS; the system back gesture instead of a back button. D-76 gets the answer on the string files.
- **architecture.** New decisions after A-29, each of them the owner's (section 8): where the CoreBluetooth transport is written, the crypto binding, storage, and the list of allowed dependencies for iOS in section 8.
- **test-plan.** Device tests with one Android and one iOS phone in each role that is allowed; a field test with iPhones among the singers; the probe as a recorded test.
- **security-privacy-assessment.** SP-46 now; further entries before storage, the crypto binding, the network and the store listing.
- **privacy policy and the join page.** A paragraph for iOS (the same promise: nothing collected); the App Store link beside Google Play; `apple-app-site-association` once the team identifier exists.

## 6. How the iOS app would be built, in steps

Each step ends in something that runs on the XR and is recorded.

1. **The probe** (section 3). Needs: the Bluetooth permission, SP-46. No protocol code.
2. **A singer that joins an open gathering and shows the lyrics**, without a library and without storing anything: the transport, the singer engine from the shared core, one screen. Needs the crypto binding, because the singer verifies the leader's signed state.
3. **The join code, the QR link and requests**: sealed payloads, the universal link.
4. **Libraries and the gathering memory**: storage, HTTPS, the songbook. *Dropped 2026-12-01 (architecture A-34).*
5. **The leader**, if decided, in degraded mode. *Dropped 2026-12-01 (architecture A-34).*
6. **TestFlight**, then the App Store: the developer account, the runbook.

## 7. The three technical choices

**Where the CoreBluetooth transport is written.** The core's `Transport` interface is Kotlin with suspending functions and flows.

| | A. In Kotlin, in a new Apple-only module | B. In Swift, in the app |
|---|---|---|
| How | Kotlin/Native calls CoreBluetooth directly (`platform.CoreBluetooth`) | A Swift class implements the exported Kotlin interface |
| For | Suspending functions and flows are native; the engines and the transport can be tested together in Kotlin; Swift stays a thin UI | CoreBluetooth is written for Swift; every example is in Swift |
| Against | Writing delegates in Kotlin is less usual; fewer examples | Suspending functions and flows cross the language border awkwardly and need adapters by hand |

Recommended: A.

**The crypto binding.** The protocol uses Ed25519 signatures and libsodium sealed boxes (ble-protocol 8.4); packages use Ed25519 (A-26).

| | A. libsodium on iOS too | B. Apple's CryptoKit plus own code |
|---|---|---|
| How | The same C library, through a binding | Ed25519 and X25519 from CryptoKit; the sealed box written by hand |
| For | Byte for byte the same as Android, also in the edge cases of signature checking where libraries differ | No dependency |
| Against | A dependency for iOS, the first one; how it is fetched and verified must be decided (a Swift package, or the C source built by Gradle) | CryptoKit has neither XSalsa20 nor BLAKE2b, so the sealed box would be hand-written cryptography; two verifiers may disagree on a malformed signature, and then two phones disagree about one leader |

Recommended: A. The form of the dependency needs its own look at the free-software rule and at how it is pinned, since "from Maven Central" does not cover Swift packages.

**Storage.** Not needed until step 4. The candidates are the multiplatform edition of the database library the Android app already uses, which would let both apps share the schema, or a Swift library, or files only. To be proposed when step 3 is done.

## 8. Decisions for the owner

1. **Approve the probe** (section 3) as the next piece of work, under SP-46's conditions. Recommended: yes. *Approved 2026-11-29.*
2. *Decided 2026-11-29: yes, an iPhone may lead in phase 1. **Superseded 2026-12-01 by the owner (architecture A-34): an iPhone does not lead until it can broadcast as an Android phone does; the iOS app only sings.*** **May an iPhone lead at all in phase 1?** It can only lead in degraded mode, in front, with the screen on, and possibly while showing its owner's name to singers (SP-46). Recommended: decide after the probe; build the singer first either way.
3. **The transport in Kotlin (A) or Swift (B).** Recommended: A. *Decided 2026-11-29: Kotlin (architecture A-30).*
4. **libsodium on iOS (A) or CryptoKit with own code (B).** Recommended: A, with the form of the dependency proposed separately. *Decided 2026-11-29: libsodium (architecture A-31), with the binding named there accepted by the owner the same day.*
5. **The strings:** generated from the Android files, or kept by hand. Recommended: generated, so one check covers both apps. *Decided 2026-12-01 (the owner left decisions 5 and 6 to the session: "take decisions 5 to 6"): generated (architecture A-33). Not built yet; it comes with the first iOS screen that takes its texts from the catalog.*
6. **The Apple Developer Program:** when. It is needed for TestFlight and for the join link from the camera, not for steps 1 and 2. `docs/IOS-RUNBOOK.md` holds the rest. *Decided 2026-12-01 (as decision 5): not yet. Enrol when the first of these is due: the iOS app goes to a tester other than the owner (TestFlight), or the join link from the camera is built. Until then the app runs on the owner's iPhone with the free Apple ID, in builds that last seven days. Enrolling and paying are the owner's own acts (`docs/IOS-RUNBOOK.md` Step 2).*
7. **The bundle identifier** `nl.pe1mew.zangbundel.app` for the App Store (A-29 sets it; it becomes permanent with the first upload).
