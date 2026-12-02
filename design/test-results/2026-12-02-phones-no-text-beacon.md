# The Android app without the text beacon, on two phones – 2026-12-02

The change of 2026-12-02 (`eb75cc9`, ble-protocol v0.57 6.4): the list of campfires and the leader's watch for other gatherings read encoding A only. On the Mac, with the owner at the phones. **Result: with the debug build on one phone and the published 0.5.5 on the other, listing, joining with a code, two songs and leaving work in both directions.**

## Phones and builds

| Phone | Android | Build |
|---|---|---|
| Samsung S9 | 10 | debug build of `main` at `68b7f48`, 0.5.5 (2026120101), installed over USB; operated over adb, its log read |
| Samsung S23 | 17 | 0.5.5 from Google Play, which still reads the text beacon; operated by the owner, not read |

## What was done and seen

**The S23 leads, the S9 sings (the list, changed).**

- The S9's list showed the campfire with its name, its two words, *Dichtbij* and the lock.
- With the join code: `Joined result=0`, then `LISTENING`; one repair, of document 4, done in 2.3 s.
- The owner pushed two songs. On the S9 each new state was followed within about a second by the song from its own library (`LocalSong`), with no repair.
- Leaving: `leave sent=true` after 1.9 s; the S9 was back on its list.

**The S9 leads, the S23 sings (the leader's watch, changed).**

- Started on the S9 with a join code. The S23 joined (the owner); the S9 counted one singer.
- Two songs pushed from the S9, 50 s apart; the log has both and twelve passes of the broadcast with `repairs=0`. The owner saw both songs on the S23.
- Ended on the S9; the closing page came up.

## Not covered

- **The leader's watch with a second gathering on the air.** The S23's campfire had been ended before the S9 started; at most its end was still being sent. That the S9 notes another running gathering from encoding A was not looked at.
- The release build of this change: no release holds it yet.
- One singer per direction; no Huawei, no iPhone.

## Noted, not from this change

After the owner ended the S23's campfire, the S9's list still showed it for a moment (*Binnen bereik*). The list drops a campfire 10 s after its last beacon (`NEARBY_TIMEOUT_MS`) and ignores a beacon that says "ended" instead of removing the entry at once. The code is as it was before the change.
