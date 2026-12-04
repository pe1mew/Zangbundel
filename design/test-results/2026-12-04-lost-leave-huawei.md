# The lost leave on the Huawei, looked at again – 2026-12-04

Bug 2 of `2026-11-28-join-code.md`: a singer that leaves stays counted on the leader. On the Mac, with the owner at the phones. **Result: no cure. A leaving singer that listens for the beacon before it retries finds the leader's new address when there is one, and it changes little: against a leading S9 most of the Huawei's attempts to tell it fail whatever their address, and against a leading S23 every leave got through. The cause appears to lie below the singer's app. Not separated here: the Huawei, the S9, and what the leader's app does to its advertising after a connection.**

## Phones and builds

| Phone | Android | Role and build |
|---|---|---|
| Huawei Mate 20 Lite (SNE-LX1) | 10 | singer; two debug builds of the working tree after `3140b00`, installed from the Mac in place of the Windows PC's debug build of 2026-11-28 (the owner's permission; the Play install, 0.5.6, untouched): **baseline**, the code as it is, and **listen**, in which a leave whose connection fails listens for the gathering's beacon for at most 1.5 s, at most three times, and connects to the address it comes from |
| Samsung S23 | 17 | leader in the first two sets, 0.5.6 from Google Play |
| Samsung S9 | 10 | leader in the other sets, 0.5.6 from Google Play, started by the owner; its screen read over adb |

Each round, by script over adb: tap the campfire in the Huawei's list, stay 20 s, Back and *Verlaten*, wait 14 s, read `singer leave sent=… ms=…` from the app's log. An open campfire, one song or two pushed.

## Results

| Leader | Build | Rounds | Leave through | Lost (10 s, not sent) | Not registered after 20 s, so nothing to tell |
|---|---|---|---|---|---|
| S23 | baseline | 15 | 15 (13 in 1.8 to 2.2 s, 2 after a retry in 6.8 and 6.9 s) | 0 | 0 |
| S23 | listen | 15 | 15 (14 in 1.8 to 3.0 s, 1 after a retry in 4.9 s) | 0 | 0 |
| S9 | listen | 15 + 8 | 9 | 11 | 3 |
| S9 | baseline | 15 | 4 | 7 | 4 |

On 2026-11-28, with the S9 leading, 12 of 15 leaves got through, before and after the waits were shortened. The S9 showed 19 singers at the end of these sets with no phone singing: the 18 lost leaves of the table and one more from a round run by hand between the sets, counted until its campfire ends.

Of the leaves that had something to tell, 9 of 20 got through with the listening and 4 of 11 without. That is no difference these numbers can carry. The rounds came in streaks (the first nine baseline rounds against the S9 all failed, four of the last six got through), so the rounds are not independent either.

## What a failing attempt looks like

From the Huawei's log of the eight rounds that kept their Bluetooth lines, with the listening, the S9 leading (`BluetoothGatt` and the stack's own lines). The sets with the S23 kept no such lines; there a leave under 3.0 s is taken as a first attempt that worked, which holds for 27 of 30.

- **Fourteen attempts to send the leave, in the six rounds that had one to send; two worked** (rounds 1 and 5). The twelve that failed:

| How | Attempts |
|---|---|
| The connection failed with status 133 | 4 |
| `connect()` was called and no connection came up before the attempt was given up | 3 |
| The connection came up and no answer to the MTU request or to service discovery arrived (4.5 s in one) | 4 |
| The connection came up and both answers arrived tagged with the address of an **earlier** connection to the S9, here the address of the round before; Android's `BluetoothGatt` discards those | 1 |

- **The listening finds a new address when there is one.** After every failed attempt the scanner started. After an attempt whose connection had come up, the next went to another address (4 of 4). After a status 133 it went to the same address (4 of 4): no connection had been made, so the leader had not changed its address. In today's baseline rounds every retry went to the address of the attempt before, as on 2026-11-28.
- **The same happens before the leave**, on the registration and repair connections of the same rounds: over all connections of these eight rounds, 56 were opened, 14 got a discovery answer with the right address, 6 one with another address, and 13 failed with status 133. Leaving is where it shows, because the leader's count stays up.
- **Waiting did not help where it was seen:** an attempt 2.9 s after the last connection was closed found no answer, and one 16 s after got a status 133.
- The S9 takes a new address after nearly every connection (seen on 2026-11-28 and again here). The S23 was not looked at for that, so that the changing address is the cause is a supposition.

## What follows

- **Neither thing tried on the singer's side made these attempts work.** In the eight rounds with their log, two attempts of fourteen succeeded; at such odds the two or three attempts that fit in the leave's 10 s do not rescue it, with or without a fresh address. The leader's side was not tried: what the leading app does when a connection has ended its connectable advertising, and whether the S9 on 0.5.6 behaves as it did on 2026-11-28, when more leaves got through. A longer budget would raise the odds and keep the singer's own list of campfires waiting for as long, since its scan starts after the leave.
- **What would hold is on the leader's side:** a singer that is no longer there should stop being counted without having to say so. The leader has no such expiry (ble-protocol 10.9, the decision of 2026-10-26; the leave notice is 10.11), and a singer that only listens gives the leader nothing to go by. That is a design question for the owner, not answered here.
- **The listening was taken out again** at the owner's word, the same day: it is right about the address and neutral where connections work, and it did not show that it earns its place; it adds up to three scan starts to a leave that has trouble, where Android throttles an app that starts more than five in 30 s. What it was: in `SingerEngine.leave`, after a connection that failed, start a scan, take the address of the first beacon of the gathering heard within 1.5 s, stop the scan, connect there; at most three times; two engine tests with a singer's transport whose connections fail. It was never committed.

## Not covered

- The S9's side of a failing connection: its release build writes no log.
- Why the rounds come in streaks, and whether the growing number of counted singers on the S9 plays a part.
- Another singer than the Huawei against the S9, and another leader with the S9's habit of changing its address.
