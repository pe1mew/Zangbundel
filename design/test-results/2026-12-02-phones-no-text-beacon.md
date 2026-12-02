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

- The leader's watch with a second gathering on the air, in the first run: the S23's campfire had been ended before the S9 started. Done in the second run, below.
- The release build of this change: no release holds it yet.
- One singer per direction; no Huawei, no iPhone.

## Noted, not from this change

After the owner ended the S23's campfire, the S9's list still showed it for a moment (*Binnen bereik*). The list drops a campfire 10 s after its last beacon (`NEARBY_TIMEOUT_MS`) and ignores a beacon that says "ended" instead of removing the entry at once. The code is as it was before the change. Changed the same day; the second run below.

## Second run, the same day: an ended campfire and two leaders

The S9 on a debug build of the working tree after `a1ece5a`, with the change that a beacon saying "ended" takes a campfire out of the list (`NearbyList`) and out of the leader's note of another gathering (`OtherCampfires`). Two builds: the first removed the entry at the first such beacon; the second, after the review, when such beacons have been heard for 1 s with no running one in between (assessment SP-51). What follows was seen with the first build unless it says otherwise. The S23 as before, on 0.5.5 from Google Play, in the owner's hands.

**An ended campfire leaves the list.** The S23 led an open campfire; the S9's list showed it (*Dichtbij*), sampled about every 2 s. The owner ended it. The S9's log has `nearby ended, entry removed` at 17:11:26.6, the sample at 17:11:26.8 still had the row (its screen read had started before) and the next, at 17:11:28.5, had none; the screen said *Zoeken naar kampvuren…*. The line is written only when a beacon with the ended flag meets a listed entry, so the entry went by the beacon and not by the 10 s.

**The same with the second build.** The S23 led again, the S9's list showed it, the owner ended it: `nearby ended, entry removed` at 17:24:57.1, a row in the sample of 17:24:56.6 and none in that of 17:24:58.2. In this build the line is written when an "ended" beacon meets an entry marked at least 1 s before, so the first "ended" beacon had been heard by 17:24:56.1. The leader's note was not run again with the second build; its rule is covered by `OtherCampfiresTest`.

**Starting next to a running campfire is refused.** With the S23's campfire running, *Zelf een kampvuur leiden* on the S9 gave *Er brandt al een kampvuur* with the offer to sing along, from encoding A alone. Two leaders side by side were therefore made another way: the S9 started first, the owner switched its Bluetooth off, started a campfire on the S23 and switched the S9's Bluetooth on again.

**The leader's watch, from encoding A alone.** Bluetooth was back on the S9 at 17:13:12.9; at 17:13:34.5 its log has `leader other gathering nearby` with the S23's campfire, and the leader bar showed the warning sign. The owner ended the S23's campfire before 17:14:53; at 17:15:04.7, the next listen, the log has `leader other gathering nearby: none` and the sign was gone. Before the change the note would have stayed until the campfire had not been heard for 65 s.

**Found on the way: a leader does not advertise again after Bluetooth off and on.** From the moment Bluetooth went off (17:12:34) the S9's `leader rate` lines show 0 confirmed frames a second on all three sets, and they stayed 0 for the 2 min until the campfire was ended, Bluetooth having been on again since 17:13:13; a healthy leader shows about 10. The app showed the campfire as running throughout. Its listening did come back, which is how the watch above worked. One phone (S9, Android 10), a debug build; cause not looked at, nothing changed. Not seen: what a singer of that campfire shows meanwhile, since none was joined.

## Third run, the same day: the leader after Bluetooth off and on

The S9 on a debug build of the working tree after `bc7b737`, in which `AndroidTransport` opens the beacon, the data sets and the GATT server again when the adapter reports that it is on. The S23 on 0.5.5 from Google Play, in the owner's hands.

- The S9 led an open campfire and had pushed one song; its `leader rate` lines showed about 10 confirmed frames a second on each of three sets. The S23 joined (one singer on the S9).
- The owner switched the S9's Bluetooth off (off at 19:23:41.6) and on again (on at 19:23:54.3). In between the rate lines show 0 on all sets.
- At 19:23:57.9 the log has `leader radio restored count=1 failed=false`, and the rate was back at about 10 a second on all three sets from the next line on.
- The S9 still counted one singer. A second song pushed at 19:24:25.7 was shown on the S23 (the owner), so the beacon and the data sets were heard again.
- The owner left the campfire on the S23; the S9's count went to 0, so the reopened GATT server took the leave.

**The same with the reworked restore** (after the review: opened from what the leader asked for, each part by itself, two more tries, remaining clients of a stopped server reported as gone). The S9 led, the S23 joined; Bluetooth off at 20:06:57.5 and on at 20:07:09.4; `leader radio restored count=1 failed=false` in the rate loop's line of 20:07:12.0, then 10 confirmed frames a second on all three sets. One singer still counted; the second song, pushed after it, was shown on the S23 (the owner); the owner left and the count went to 0. The rate line at the restore showed a negative number, the new sets counting from zero; the count is carried over since, which was not run on a phone.

**And with the build that is committed** (after the second review round: later tries open only what is missing, one restore at a time, a stopped leader sends nothing more to the radio, a start that fails half way lets go of what it opened). The same run: Bluetooth off at 21:50:55.3 and on at 21:51:21.5, 26 s; the system's own list (`dumpsys bluetooth_manager`) shows the app's four advertisers started again between 21:51:21.61 and 21:51:21.65, a tenth of a second after Bluetooth was on; `leader radio restored count=1 failed=false` in the rate loop's line of 21:51:25.8, which showed 8.6 confirmed frames a second and no negative number, then 10 on all three sets. One singer still counted after 26 s of silence; the second song was shown on the S23 (the owner); the owner left and the count went to 0. The campfire was ended at 21:52:34; at 21:53:51, after the 60 s of 10.10, the system's list held no advertiser of the app.

Not covered: what the S23 showed while the leader was silent (not asked), a restore that fails or needs its second try, a connection open at the moment Bluetooth goes off, a phone other than the S9, the extended set (the S9 has none), a release build.
