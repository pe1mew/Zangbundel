# Proposal: a longer pause for a singer whose repairs keep failing

| Field | Value |
|---|---|
| Proposal | ble-protocol 10.4: after a run of failed repair connections the pause between tries grows beyond 2 s, to **30 s** at most, and returns to 300 ms at the first success. A healthy gathering behaves as it does now. |
| Date | 2026-11-30 |
| Status | **Decided and built, 2026-11-30.** The owner chose the direction ("do all as recommended") and then left the decision on this proposal to the session that wrote it ("take 2 decisions"). Taken as proposed, with the open points of section 4 answered as written there: the count does not return to zero on a new state, `0x84` counts as a failure, and nothing is shown to the singer. ble-protocol v0.55 10.4; `SingerMachine` (`LONG_PAUSE_AFTER`, `LONG_PAUSE_CAP_MS`); a test of the whole table and of the return to 300 ms. The numbers stay a first choice until a field test (open point 1). Added by the review of the build: the run of failures also ends when the singer loses contact. Sections 1 to 5 below are the proposal as it was written, before v0.55; "now" in them means before the change. |
| Asked by | The phone tests of 2026-11-30 (`design/test-results/2026-11-30-phones-0.5.3.md`): a singer connected about every 4 s, 18 times in 75 s, to a leader that had lost its GATT service and still sent its beacon |
| Affects | `design/ble-protocol.md` 10.4 (and its version); `SingerMachine` in `android/core/protocol` (a failure count; as built `LONG_PAUSE_AFTER` and `LONG_PAUSE_CAP_MS`, `BACKOFF_CAP_MS` unchanged), so the Android and the iOS app; `design/song-format.md` only for the version it depends on |
| Requirements | FR-BLE-15 and FR-BLE-16 (repair); NFR-PERF-01; no requirement changes |

## 1. What happens now

10.4 says: "Retry with exponential backoff starting at 300 ms, doubling, capped at 2 s, with ±25 % jitter, on connection failure (Android status 133, timeout) or `0x84`." The app does exactly that (`SingerMachine.connectionFailed`: 300, 600, 1 200, 2 000, 2 000 ms and so on).

There is no end and no longer pause. That is right for what the rule was written for: a connection that fails once or twice in a crowd. It is not right when the leader cannot serve at all while its beacon is still heard:

- the singer never goes to "reconnecting", because the beacon keeps arriving, so it stays in repair;
- every try is a connection, about 1.3 s on the phones measured, then 2 s of pause: one try about every 4 s, for as long as the gathering lasts;
- every singer does the same. Thirty singers are seven or eight connection attempts a second at a phone that is already in trouble, and each of them spends battery on it.

Seen once, against a leader with 0.5.2 whose service was gone after the quick-restart defect that 0.5.3 fixes. Other causes are possible and not seen: a leader whose Bluetooth stack has hung, a leader at the edge of range whose beacon arrives and whose connections do not.

## 2. The proposal

Keep the first tries as they are, then let the pause grow.

| Failed tries in a row | Pause before the next try (before jitter) |
|---|---|
| 1 | 300 ms |
| 2 | 600 ms |
| 3 | 1.2 s |
| 4 to 6 | 2 s |
| 7 | 4 s |
| 8 | 8 s |
| 9 | 16 s |
| 10 and more | 30 s |

- ±25 % jitter on every pause, as now, so singers do not line up.
- The count returns to zero, and the pause to 300 ms, at the first repair connection that succeeds.
- While waiting the singer keeps listening, as now: frames that arrive by broadcast still complete the document, and a completed document ends the repair.
- Registration keeps its own rules (10.2): this is about repair only.

Proposed text for 10.4, in place of the sentence quoted above:

> Retry with exponential backoff starting at 300 ms, doubling, capped at 2 s, with ±25 % jitter, on connection failure (Android status 133, timeout) or `0x84`. After six failures in a row the cap no longer holds: the pause keeps doubling, to 30 s at most *(v0.55)*, so that a leader that cannot serve is not called every few seconds by every singer. The first repair that succeeds returns the pause to 300 ms.

## 3. What it costs and what it gives

- **A healthy gathering:** nothing changes. The first six tries, about 8 s of pauses plus the connections, are as now; a leader that is merely busy answers within those.
- **A leader that cannot serve:** a singer tries six times in the first quarter minute, then four more times in the next minute, then twice a minute. Thirty singers go from seven or eight attempts a second to about one.
- **A leader that recovers after a long failure:** a singer may wait up to 30 s (37 s with jitter) before its next try. The broadcast is not affected, so songs pushed after the recovery arrive as always; only a document that needs repair waits.
- **Battery:** fewer connections on every phone in the failing case. Not measured.

## 4. Open points

1. **The numbers are a first guess**, like the timers of open question Q9: six tries before the cap lifts, 30 s as the new cap. A field test with a leader made to fail (its app stopped while a beacon is replayed, or simply the 0.5.2 defect on a spare phone) would show whether 30 s is too long to wait after a recovery.
2. **Should the count also return to zero when the leader publishes a new state?** A new state shows the leader's app is alive, though not that it can serve. Left out here to keep the rule simple.
3. **`0x84`** (the leader answers "busy") is in the same sentence. A busy leader is healthy; six busy answers in a row would start the longer pauses too. That seems right, since it also thins the crowd, but it is a choice.
4. **The singer's screen** shows nothing of this today (the page says "verbonden" while repairs fail). Whether a singer should be told that the leader is not answering is a question for the GUI design, not part of this proposal.

## 5. If approved

1. ble-protocol 10.4 with the text of section 2 and a new document version; song format's "depends on" in step.
2. `SingerMachine`: a count of failed repairs in a row; the cap lifted after six; reset in `RepairDone`. Tests in `SingerMachineTest` for the table of section 2 and for the reset, on the JVM and natively.
3. `./gradlew check`, the pre-commit review, and a line in the changelog. A phone test as in open point 1 when a failing leader can be arranged.
