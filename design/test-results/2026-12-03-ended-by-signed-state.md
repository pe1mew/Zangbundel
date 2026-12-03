# A singer ends on the signed state, on a phone – 2026-12-03

ble-protocol v0.62 10.11 (assessment SP-51; `design/proposals/2026-12-02-ended-by-signed-state.md`). On the Mac, with the owner at the phones. **Result: a singer on the new build, with a leader on the published 0.5.5, was ended by the leader's final state 1.2 s after the beacon changed, and not by the beacon.**

## Phones and builds

| Phone | Android | Build |
|---|---|---|
| Samsung S9 | 10 | debug build of the working tree after `b2e4267`, with the change; operated over adb, its log read |
| Samsung S23 | 17 | 0.5.5 from Google Play, leading; operated by the owner, not read |

## What was done and seen

- The S23 led an open campfire. The S9 joined from its list: `Joined result=0`, `LISTENING`.
- The owner pushed two songs; each new state was followed by the song about a second later, without a repair.
- The owner ended the campfire. On the S9: `newseq 13277` at 18:49:46.07, the beacon of the ended campfire; `Ended` at 18:49:47.24, in the same instant as the state document arriving by broadcast (`delivered doc=1 repair=false`); `state=ENDED`. The page showed the orange bar that the campfire has ended, over the last song, and a tap on it returned to the list.
- Before the change the singer ended at the first beacon with the flag, which here would have been at 18:49:46.07. The 1.2 s between the two is the final state coming in by broadcast.

## Not covered

- **The read of State over a connection.** The final state came by broadcast, as it does when the leader is heard well, so the path for a singer that misses it was not taken on a phone. It is covered by `SingerEngineTest` on the simulated radio (a singer that hears the beacon and no data frame: ended after 2.1 s).
- **A forged beacon.** Not sent on the air; simulated only.
- **The iPhone.** The iOS app builds with the changed core; it was not connected for this run.
- A singer still registering when the campfire ends; a leader other than the S23 on 0.5.5.
