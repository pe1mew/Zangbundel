# Proposal: an iPhone that leads

| Field | Value |
|---|---|
| Proposal | What must change before an iPhone can lead a campfire: the beacon an iPhone sends (ble-protocol 6.3, encoding B), the singer that must read it, the leader's side of the iOS transport, singers that stay connected in place of a broadcast, and the order in which to build them. Seven decisions for the owner in section 9. |
| Date | 2026-12-01 |
| Status | **Not taken up: decided otherwise by the owner on 2026-12-01.** After reading this proposal and asking whether an iPhone will ever broadcast and whether it can listen to an Android leader's broadcast, the owner decided: "decision, iphone will not lead until broadcast is possible same as android. ios app can inly sing and only has feature required for particpating as a singer. not library support for example etcetera." Recorded as architecture A-34 (v0.40). None of the seven decisions of section 9 is taken; nothing of sections 2 to 8 is built. The proposal is kept for its findings (section 1) and for the day iOS allows a broadcast. What the decision asks of the other documents is in section 11. |
| Asked by | The owner, 2026-12-01 ("start 1"), after deciding on 2026-11-29 that an iPhone may lead in phase 1 (decision 2 of `design/proposals/2026-11-29-ios-specification.md`) |
| Rests on | The radio probe on an iPhone XR with iOS 18.7.7 against a Samsung S9 (`design/test-results/2026-11-29-ios-radio-probe.md`): one iPhone, one iOS version, one desk |
| Affects | `design/ble-protocol.md` 6.3, 7.8, 15.2 and the conformance vectors; `design/functional-requirements.md` (the texts proposed on 2026-11-29, section 4 there); `design/guiDesign.md` D-24; `SingerEngine` and `BeaconCodec` in `core/protocol` (so the Android app too); `AppleTransport` in `platform/apple`; the iOS app |
| Requirements | FR-BLE-08 (either role), FR-GATH-15 (screen off), FR-GATH-17, FR-BLE-10 (capacity); assessment SP-46, SP-47 |

## 1. Where things stand

An iPhone sings along (architecture A-30 to A-32): it finds an Android leader's campfire, joins with or without a code, shows the songs. It cannot lead: `AppleTransport` has no peripheral side (`setBeacon`, `startServer` and the data sets answer "not built"), and the iOS app has no songbook to lead from.

Three facts from the probe decide the design:

1. **An iPhone can advertise a local name and service UUIDs and nothing else.** No manufacturer data, so no broadcast carousel: an iPhone leads in degraded mode only (ble-protocol 7.8), every document fetched over GATT.
2. **Of a 29-byte local name, 26 bytes arrive.** nRF Connect on the S9 showed Flags, a Tx Power Level that iOS adds by itself, the 128-bit service UUID, and a *Shortened Local Name* of 26 characters. Encoding B as specified is `ZB` + 20 characters of Base32 + a space + up to 6 name bytes: the 12 field bytes arrive, the name is cut to **3 bytes** (`Tes` for `Testvuur`).
3. **An Android singer that taps an iPhone's campfire never connects.** In the probe the S9 listed the iPhone's test campfire and went to the singer's page, and no connection followed. The cause is in the code: the app's list reads encoding B, but `SingerEngine.scanned` reads manufacturer data only, so the engine never sees an iPhone leader's beacon.

So encoding B has never worked from end to end, and no leader that sends it exists. It can still be changed freely.

## 2. The beacon an iPhone sends: three ways

The 12 field bytes are `ver` (1), `gid` (5), `seq` (2), `flags` (1), `pos` (1), `cdv` (2). An iPhone leader runs no broadcast, so `cdv` (the hint for a song on the air) is always 0, and `pos` (the line position, karaoke) is a phase 2 field that is 0 in phase 1.

| | A. Keep encoding B | B. Shorter text, all fields | C. Shorter text, the fields an iPhone uses |
|---|---|---|---|
| Text | `ZB` + Base32 of 12 bytes + space | `z` + base64url of 12 bytes | `z` + base64url of the first 9 bytes |
| Fixed part | 23 characters | 17 | 13 |
| Name, within 24 bytes | 1 byte | 7 bytes | **11 bytes** |
| Name, within the 26 measured | 3 bytes | 9 bytes | 13 bytes |
| `Kampvuur 1 dec` shows as | `Kam` | `Kampvuu` | `Kampvuur 1 ` |
| Carries `pos` and `cdv` | yes | yes | no: both read as 0 |

**Recommended: C**, kept within **24 bytes**, two under what was measured, because the 26 rest on one iPhone and one iOS version and Apple documents the room only roughly.

- The name in the list is what a scout looks for; 11 bytes show the default name up to the day, and the two words of the fingerprint are shown beside it as now.
- The full name is in the Info document, as for every leader; the page shows it after joining.
- `pos` is needed from an iPhone leader only when karaoke comes (phase 2). Then the line position goes over GATT like everything else in degraded mode, or encoding B gets a successor; the lower-case first letter leaves room for one (`y`, `x`).
- The lower-case `z` cannot be mistaken for the old `ZB…`. The old form is dropped, not kept beside it: nothing sends it but the debug probe.

Proposed text for 6.3:

> **6.3 Encoding B – iOS leader (text).** Advertisement: the Zangbundel service UUID as the only advertised service, and the local name. Local name = `z` + base64url (RFC 4648 section 5, no padding) of the first 9 field bytes (`ver`, `gid`, `seq`, `flags`; 12 characters) + up to 11 bytes of `name`, truncated at a character boundary. Total ≤ 24 bytes: an iPhone delivers 26 bytes of a local name beside the 128-bit service UUID (measured on an iPhone XR with iOS 18.7.7). `pos` and `cdv` are not carried and read as 0. An iOS leader MUST restart advertising whenever `seq` or `flags` change. `BCAST` and `EXT` are always 0 for an iOS leader.

It is a change on the air, with a new document version and conformance vectors for the encoder and the decoder (a name of 11 bytes, a name cut inside a two-byte character, an empty name, the old `ZB…` form refused).

## 3. The singer must read it

`SingerEngine` is shared, so this is one change for both apps.

- `scanned` takes a beacon from the local name when there is no manufacturer data, as the app's list already does.
- From there the rules exist: a beacon with `BCAST` = 0 puts the machine in the mode of 7.8 (`noBroadcast`): at every new `seq` the singer connects after a random delay, reads the state, fetches what changed, disconnects.
- That mode is simulated already (test plan S-05: 25 singers against a leader with no data set), but with a beacon in encoding A. The simulated leader gets a text beacon as well, and the engine tests run a join, three pushes and an end against it, on the JVM and natively.
- The repair pause of ble-protocol v0.55 applies unchanged; with a leader that serves everything over GATT it matters more, and is one of the things to watch in the measurement of section 7.

**This part can go into an Android release before any iPhone leads.** Then the phones in the field can already follow an iPhone leader when the first one appears, and the change is tested for regressions against Android leaders in the meantime. An Android phone with an older app lists an iPhone's campfire only if it can read the new text, which no released version can: to those phones an iPhone leader is invisible, not broken.

## 4. The leader's side on iOS

1. **`AppleTransport`, peripheral side** (`CBPeripheralManager`): `setBeacon` advertises the service UUID and the text of section 2, and restarts advertising when it changes; `openLegacyDataSets` and `openExtendedDataSet` answer 0 and false; `startServer` publishes the GATT service of ble-protocol 8 with its characteristics and notifications. `capabilities.peripheralMode` becomes true. `LeaderSession` from the shared core then runs as it is: with no data set it sets `BCAST` = 0 by itself.
2. **Songs to lead from.** The iOS app has no songbook: libraries, their storage and the download are step 4 of the build plan of 2026-11-29 and are not built. **An iPhone cannot lead before it can hold a library.** That step needs its own assessment entries (storage on iOS, the network, a parser of downloaded bytes on iOS) and is the larger half of the work.
3. **A leader's screen** on iOS: start with a name and who may join, *Nu*, the setlist, end. Its texts come from the Android files (architecture A-33).
4. **In front, screen on.** In the background iOS drops the local name and hides the service UUID from all but iPhones. The app keeps the screen on while leading, as it does while singing, and tells the leader before the start (the requirement proposed as FR-GATH-25).

## 5. In place of a broadcast: singers that stay connected

*(Added 2026-12-01 after the owner asked whether an iPhone will ever broadcast.)*

**Will an iPhone broadcast? Not with the iOS that exists.** An app can advertise a local name and service UUIDs, one advertisement, and nothing else; that has not changed since the interface appeared, and nothing known says it will. Ways around it, most realistic first:

1. **Singers stay connected and the leader notifies them.** The protocol has this already, and so far only as an extra: the Join answer's `stay` (9.3) lets a singer keep its connection and receive State notifications, and 10.8 grants it to delegates first and otherwise only while connections are at most half of `max_conn`. For a leader without a broadcast it becomes the main path: a singer that stays gets the new state at once and fetches the changed documents on the connection it has, with no beacon to wait for and no reconnecting. For as many singers as the iPhone holds connected, a push then feels like a broadcast.
2. **An Android phone relays for the iPhone** (FR-BLE-11, the beacon's `RELAY` flag): it repeats on the air what the iPhone leads. The relay role is not built, and an iPhone leader would then depend on a helper with an Android phone.
3. **Data cycled through the local name:** about 20 bytes at each restart of the advertisement. A song is a hundred restarts or more, and how fast an iPhone restarts was not measured (probe question 8). Not a way to carry songs.
4. **Wi-Fi or Apple's own device-to-device networking:** outside the rule that a gathering works over BLE alone (FR-BLE-01), and Android phones would not hear it.

Proposed: **1, for a leader with `BCAST` = 0.** What it needs:

- *In the protocol (10.8):* a leader that runs no data set grants `stay` to every singer while a slot is free, keeping one slot open for a phone that wants to join; delegates keep their priority. The half-of-`max_conn` rule stays as it is for a leader that broadcasts. No change on the air: `stay` and the State notification exist.
- *In the code:* neither side has it. The leader always answers `stay` = false (`LeaderGattService.join`), and `SingerEngine` closes every connection when its work is done. To build: the leader grants it by the rule above and notifies State on those connections; a singer told to stay keeps the connection, subscribes to State, and fetches on it. When the connection drops it falls back to the mode of 7.8.
- *A number that must be measured:* how many connections an iPhone holds as a peripheral. It is not documented. The singers beyond it take turns as in 7.8, and the leader is told how many are served at once (FR-BLE-10's message).

This also helps an Android phone that can open no data set (the Huawei of issue 11 leads in the same mode once it can start at all).

## 6. What an iPhone leader will not do

- **No broadcast.** Every singer connects for every change. The protocol says this "meets the FRD only for small groups" and gives no number. FR-BLE-10 asks for 25 singers at least and a clear message to those beyond what the leader can serve; whether an iPhone reaches 25 is measurement 2 of section 7, and if it does not, the message of FR-BLE-10 and the notice of FR-GATH-25 are what the requirement leaves.
- **Nothing with the screen off or the app left.** FR-GATH-15 cannot be met on iOS; the campfire is invisible to Android singers for as long as the leader's app is not in front.
- **No resume record across a restart** until storage on iOS exists (step 4).
- **The leader's phone can read an Android singer's Bluetooth name**, as measured (SP-47, accepted for both roles on 2026-11-29). An iPhone gives only `iPhone` to those who connect.

## 7. What must be measured before it is called working

With the phones at hand (the S9, the S23, the Huawei as singers; the XR leading):

1. Does the text of section 2 arrive whole, name and all, on each Android phone, and how long after a change of `seq` does a singer see the new one? (Probe questions 6 and 8.)
2. How many singers can be connected at once, and for how long does the iPhone hold them (in the probe one connection dropped by itself after half a minute)? What happens to the next one: does `BUSY` hold it off as 10.8 says? With the singers of section 5 staying connected: does a State notification reach all of them, and how long from a push to the song on each?
3. How long from a push to the song on three singers' screens?
4. What happens when the iPhone locks, and when the app comes back to the front? (Probe question 9.)
5. A second iPhone model or iOS version for the 26 bytes, when one can be borrowed. Until then the 24-byte limit is the margin.

## 8. Order of work

| Step | What | Needs | Ends in |
|---|---|---|---|
| 1 | Encoding B as decided, in the protocol, `BeaconCodec` and the conformance vectors | Decision 1 | Unit tests and vectors on the JVM and natively |
| 2 | `SingerEngine` reads the text beacon; a simulated iPhone-like leader in the engine tests | Step 1 | The engine tests; an Android release can carry it (decision 2) |
| 3 | `AppleTransport` peripheral side, tried with the debug probe's test leader and real Android singers | Steps 1, 2 | Measurements 1, 2 and 4 of section 7 |
| 4 | Libraries on iOS: storage, download, the songbook | Its own proposal and assessment entries (decision 3) | An iPhone that holds a library |
| 3a | Singers that stay connected to a leader without broadcast: 10.8, `SingerEngine`, the simulated leader | Steps 2, 3; decision 7 | Engine tests; measurement 2 with staying singers |
| 5 | The leader's screen on iOS, with the notice of section 4 | Steps 3, 4; decisions 4 and 6 | An iPhone that leads; measurement 3 |

Steps 1 to 3 touch no personal data and add no permission beyond the Bluetooth one the iOS app has. SP-46 covers advertising and serving on an iPhone in its five points; step 3 gets a line there when it is built. Step 4 does not start without its assessment.

## 9. Decisions for the owner

1. **The beacon of an iPhone leader:** A, B or C of section 2. Recommended: **C**, 24 bytes at most, the old form dropped.
2. **The reader in an Android release before an iPhone leads** (section 3). Recommended: yes, in the release after 0.5.5.
3. **Libraries on iOS before the leader** (section 4 point 2). There is no way around it; the decision is whether its proposal is the next piece of work after steps 1 to 3. Recommended: yes.
4. **The FRD texts proposed on 2026-11-29** (section 4 of that proposal: 2.4, FR-GEN-10, FR-GATH-24, FR-GATH-25, FR-BLE-19, constraint 14, the sentence for FR-GATH-15, FR-BLE-08 as it stands). They were held until the probe; the probe is done. Recommended: approve them as written, FR-BLE-19's pass criterion as "nine in ten legacy frames on a desk, to be confirmed in the field", in one FRD version.
5. **The bundle identifier `nl.pe1mew.zangbundel.app` for the App Store** (decision 7 of 2026-11-29; permanent with the first upload). Recommended: yes, the same as on Android. Not urgent: nothing is uploaded before the Apple Developer Program (decided 2026-12-01: not yet).
6. **How the leader is told of the limits** (guiDesign D-24 extended to the iPhone): one screen before the first start, or a line on the start screen every time. Recommended: a line on the start screen every time, since the limit holds every time and a scout leader may not be the one who saw the first screen.
7. **Singers stay connected to a leader that cannot broadcast** (section 5): `stay` for every singer while a slot is free, in place of a connection for each change. Recommended: yes, as step 3a, after the first measurement of how many connections an iPhone holds; if that number is very small, the step is not worth building and the mode of 7.8 stays.

## 10. Not in this proposal

Requests, delegates and karaoke on iOS (phase 2); TestFlight and the App Store listing; relays; an iPhone leader's behaviour among fifty phones, which no desk shows.

## 11. What the decision of 2026-12-01 asks of the other documents

Added after the decision as proposed texts. *Applied the same day at the owner's word ("write it into FRD"): FRD v0.27 (1.2, 2.2, 2.4, FR-BLE-08, FR-GEN-01) and ble-protocol v0.56 (6.3, 15.2, 7.8). Not applied: the texts of 2026-11-29 that are additions, and the assessment's SP-46.*

- **FRD 1.2 / 2.4** say the design must allow an iOS version "with the same functionality". Proposed: *an iOS version that takes part in a gathering as a singer; leading, libraries and everything a singer does not need stay on Android until iOS can broadcast.*
- **FR-BLE-08** (MUST: Android and iOS devices take part in the same gathering "in either role"). Proposed: *… can take part in the same gathering: an Android device in either role, an iOS device as a singer.* The protocol stays platform-neutral in what a singer needs.
- **The FRD texts proposed on 2026-11-29** (section 4 of that proposal): FR-GEN-10 (the Bluetooth question on iOS), FR-GATH-24 (screen on, the notice that lyrics stop when the app is left) and FR-BLE-19 (an iOS singer receives the broadcast) still fit and still wait; FR-GATH-25 (an iPhone that leads tells the leader) falls away; constraint 14 becomes *an iPhone takes part as a singer only, and only while the app is in front*.
- **ble-protocol 6.3 and 15.2:** encoding B and the iOS leader are marked as not built and not in use; the Android app's list still reads encoding B, which can go. No change on the air.
- **guiDesign D-24** ("a device that cannot lead says so, once") is not extended to the iPhone: the iOS app offers no leading at all.
- **Assessment SP-46:** its points on advertising and serving from an iPhone no longer apply; the iOS app has no network and no storage but the name (A-32), which makes the later entries for storage, the network and a downloaded-bytes parser on iOS unnecessary.
- **`design/proposals/2026-11-29-ios-specification.md`:** decision 2 superseded; of its build steps, 4 (libraries and the memory) and 5 (the leader) are dropped.

