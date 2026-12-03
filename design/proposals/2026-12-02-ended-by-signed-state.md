# Proposal: a singer ends a gathering on the signed state, not on the beacon's flag

| Field | Value |
|---|---|
| Proposal | ble-protocol 10.11: a singer in a gathering no longer ends it on the beacon's `ENDED` flag. It ends on a verified state with `status` 1, as now, or on the 5-minute timeout, as now. The flag only makes the singer fetch the state when the broadcast has not brought it. |
| Date | 2026-12-02 |
| Status | **Decided and built, 2026-12-02.** The owner: "Approve, build it". Built as proposed, with the open points answered so: the state is fetched by a read of State, which needs no change to the leader (point 1); `0x88` and a Join answered "ended" needed no change (point 2); the singer waits the usual time of 7.6 before it reads (point 3). ble-protocol v0.62 10.11; `SingerMachine` (`endedHint`, `Effect.Repair.readState`) and `SingerEngine.repair`; assessment v0.49. Changed after the review of the build: a repair made while the flag is on the air reads the state first and then fetches what the singer was collecting, and a singer still registering that holds a state reads it too. On a phone: `design/test-results/2026-12-03-ended-by-signed-state.md`. Point 4, a field test of ending at the edge of range, is not done. The sections below are the proposal as written; "now" in them means before the change. |
| Asked by | Assessment SP-51 (v0.47, Medium, open): a beacon is not signed, and one beacon with a gathering's `gid` and `ENDED` ends that gathering on every singer in range |
| Affects | `design/ble-protocol.md`: the singer's state diagram, 10.11, 13 (threat table), and its version; `SingerMachine` and `SingerEngine` in `android/core/protocol`, so the Android and the iOS app; no change to the leader; `design/song-format.md` only for the version it depends on; assessment SP-51 |
| Requirements | FR-GATH-10, FR-GATH-11, FR-DATA-01, FR-DATA-06; no requirement changes |

## 1. What happens now

10.11 says: "On `ENDED` in the beacon, `status` 1 in a verified state, or the 5-minute timeout: show 'gathering ended', delete all documents received during the gathering, write the gathering memory from the last verified setlist." The app does that (`SingerMachine.beacon`: a beacon of the gathering's `gid` with the flag set calls `end` at once).

The beacon is the one thing on the air that carries no signature: the `gid`, the name and the flags (6.1). The `gid` is in every beacon the leader sends. So a phone with a changed app, or any Bluetooth tool, can send one advertisement that ends the campfire on every singer that hears it: the page says the campfire has ended and the songs received are deleted. Nothing personal is exposed, and each singer can join again from the list, with the join code where one is set. Not tried as an attack; read in the code and confirmed by the review of 2026-12-02.

The threat table of section 13 said a fake "ended" was covered by the signed state. That holds for the state's `status` and not for the flag; v0.60 corrected the row.

## 2. The proposal

The leader already sends what is needed. When it ends a gathering it sets `status` 1 in the state, signs it, broadcasts it in a burst and keeps it in the carousel for 60 s, next to the beacon with the flag (10.10 steps 1 and 2). A singer already ends on that state once it is verified (`SingerMachine`, the `ended` of a verified state).

Proposed, for a singer that is in a gathering and has the leader's key:

1. **The flag no longer ends anything.** A beacon with `ENDED` is treated as any other beacon of the gathering, except for step 2.
2. **The flag is a hint to get the state.** The beacon of an ended gathering has a new `seq`, so the singer already starts collecting the new state from the broadcast (7.6). If that state has not arrived after the usual wait, the singer connects and reads the State characteristic (section 4, point 1). A state fetched that way is verified like one from the broadcast.
3. **Only a verified state with `status` 1 ends the gathering,** with everything 10.11 says about deleting and the memory. The 5-minute timeout stays as it is.
4. **A singer that has no key yet** (registering from the list, before Info was read) cannot verify a state. It ignores the flag as well; if the gathering has really ended, the Info and State it reads on its registration connection give it a verified state with `status` 1 during the 60 s, and after that the list has dropped the campfire (6.4).

Proposed text for 10.11, in place of its first sentence:

> On `status` 1 in a verified state, or the 5-minute timeout: show "gathering ended", delete all documents received during the gathering [FR-DATA-01, FR-DATA-06], write the gathering memory from the last verified setlist [FR-DATA-03]. The beacon's `ENDED` flag ends nothing by itself *(v0.61; was a third cause)*: the beacon is not signed (assessment SP-51). A singer that sees the flag and has not received the final state by broadcast connects and reads State (9.4).

## 3. What it costs and what it gives

- **A forged "ended" beacon** no longer ends anything. At worst it makes singers look for a state that does not exist: one connection each, then the pauses of 10.4. That connection goes to the address the last beacon of the gathering came from, forged or not: the unsigned beacon also sets where a singer connects, today as with the proposal. What comes back is verified or thrown away. The forger could cause the same with a forged `seq` today.
- **A real end, heard well:** no change that a singer notices. The final state goes out in a burst, a few hundred bytes; on the phones measured the state arrives about a second after the beacon changes.
- **A real end, heard badly:** today one beacon is enough; with the proposal the singer needs the whole final state, by broadcast or by one connection within the 60 s. A singer that gets neither stays on its last song, goes to "reconnecting" 10 s after the leader falls silent and ends after 5 minutes, as a singer that walked out of range does today.
- **Both apps** get the change from the shared core. An old singer with a new leader, and a new singer with an old leader, both work: the leader's side does not change.

## 4. Open points

1. **How the singer fetches the final state.** The leader refuses every write with `0x88` once it has ended (10.10 step 3; read on 2026-12-02 in `LeaderGattService.onWrite`: the check comes before Join, Transfer, Request and Control alike), and a repair is a write to Transfer. A read is not refused: `onRead` does not look at whether the gathering has ended, and the State characteristic can be read during the 60 s, as a registering singer already does (`GattClient.readState`). So step 2 of section 2 means: connect and read State, not Transfer. That needs no change to the leader and works against a leader of 0.5.5. The state read is verified like any other.
2. **`0x88` and a Join answered "ended"** (read in the code, 2026-12-02). `0x88` never ends a gathering on a singer today: on a Join it is a failed connection that is tried again, on a Transfer a failed repair, on a leave the singer gives up. No code sends a Join response "ended"; the singer would act on one only while its own registration is under way, and it could not be forged without the key that travels inside the sealed Join. Nothing to change here.
3. **How long the singer waits** before repairing the final state: the usual wait of 7.6, or at once because the flag says the leader will be gone in 60 s? At once costs a connection per singer at the moment the leader ends, when it has nothing else to do; the usual wait is simpler.
4. **A field test** of ending with singers at the edge of range would show how many fall to the 5-minute timeout. Not arranged.

## 5. If approved

1. ble-protocol: 10.11 with the text of section 2, the singer's state diagram, the threat-table row; a new version; song format in step. Assessment SP-51 resolved for the singer.
2. `SingerMachine`: the flag no longer calls `end`; tests in `SingerMachineTest` for a forged flag (nothing ends), a real end by broadcast, a real end by a read of State, and the timeout; on the JVM and natively. A simulation scenario with a lossy end.
3. `./gradlew check`, the pre-commit review, a line in the changelog, and a phone run: end a campfire with the S9 and the iPhone singing.
