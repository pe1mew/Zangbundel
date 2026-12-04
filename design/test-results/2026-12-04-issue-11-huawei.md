# The message for a phone whose advertiser is taken, on the Huawei – 2026-12-04

Issue 11, architecture A-35, guiDesign D-24 as amended in v0.75. On the Mac, with the owner at the phone. **Result: the message appears when it should. Its advice did not hold on this phone: with Quick Share switched off, and after Bluetooth off and on, the campfire still could not start. The log points to Google Play services as the holder; it does not prove it. The text was changed the same day (below).**

## Phone and build

Huawei Mate 20 Lite (SNE-LX1), Android 10, the phone of issue 11. A debug build of `main` at `3d2a5a1`, next to the Play install (0.5.6), which was not touched. The debug app was new on the phone: it took the default library first (release 2026.11.1, 271 kB, 267 songs, licence accepted at the owner's word), since the app does not lead without songs.

## What was done and seen

| Time | Step | The phone's log (`bt_stack`, `BluetoothLeAdvertiser`) | The start screen |
|---|---|---|---|
| 12:49:39 | Quick Share on (the owner); an open campfire started | `no free advertiser instance, enabled inst: 0`; `failed, status: 2` | Stays, with the text of guiDesign v0.75 in full: *Het kampvuur kon niet starten: een andere app zendt al uit via Bluetooth en er is geen plek meer voor het kampvuur. Zet Quick Share uit, of de andere app die Bluetooth gebruikt, en probeer het opnieuw.* |
| 12:50:32 | Quick Share switched off (the owner); *Starten* again | the same two lines | the same text |
| 12:51:07 | *Starten* again, half a minute later | the same two lines | the same text |
| 12:56:10 | Bluetooth switched off and on (the owner) | Google Play services logs that its sharing stops scanning and advertising "because Bluetooth is disabled"; at 12:56:11 `startAdvertisingSet, calling package name = com.google.android.gms`, with no refusal after it | |
| 12:56:34 | *Starten* again | the same two lines, for the app's own `startAdvertisingSet` | the same text |

The two lines of the stack are those of 2026-11-28 (`design/test-results/2026-11-28-internal-test-0.5.2.md`).

## What it shows

- **The case is recognised.** `Transport.NoFreeAdvertiser` reaches the start screen, which shows the specific text and stays, so the leader can try again.
- **"Zet Quick Share uit" is not enough here.** With Quick Share switched off the start failed three times, and once more after Bluetooth had been off and on.
- **The log points to Google Play services.** A second after Bluetooth returned it asked for an advertising set and no refusal followed; 23 s later the app's own start was refused. No success line for its set is in the log, the holder at the first three failures was not identified, and the stack's own words `enabled inst: 0` are not explained here. Its log lines of that moment are from its sharing and its Fast Pair parts. Which setting makes it advertise while Quick Share is switched off was not found.
- So the app could not lead on this phone in any of five tries over seven minutes, and the text of v0.75 told the leader to do something that did not help.

## The text changed, and seen

At the owner's word the text was changed the same day (guiDesign v0.76 D-24): it no longer names Quick Share, and says that the phone's Bluetooth advertising is in use by another app or by the phone itself, to try later or to start the campfire on another phone, and that the phone can still sing along. Seen on this phone at 13:34 with a debug build of that change: the same two lines in the log, and on the start screen *Het kampvuur kon niet starten: de Bluetooth-uitzending van deze telefoon is al in gebruik door een andere app of door de telefoon zelf, en er is geen tweede vrij. Probeer het later opnieuw, of start het kampvuur op een andere telefoon. Meezingen kan op deze telefoon wel.*, in eight lines above the button, the setlist choice shrunk to make room; nothing cut off.

## The text in five languages, and a dialog

The same afternoon, the debug app switched through its own language setting (*Instellingen → Taal*), a failed start each time:

| Language | The text | The setlist list above it |
|---|---|---|
| Dutch | 8 lines, complete | shrunk, its choice visible |
| English | 7 lines, complete | shrunk, visible |
| German | 9 lines, complete | squeezed to a sliver, its choice gone |
| French | 8 lines, complete | just visible |
| Italian | 7 lines, complete | visible |

As a line under the choices the longer text took the setlist list's room. At the owner's word it became a dialog with *Klaar* (guiDesign v0.77, D-24 and D-67, on the start and the resume screen). Seen in German at 16:07: the whole text in the dialog with *Fertig*; after *Fertig* the start screen as before, *Keine Setlist* and *Starten* in view. The app was set back to the phone's language afterwards.

## Not covered

- **What does free the advertiser.** Nothing tried here did. Other switches under the phone's Google settings were not tried.
- Whether this is so on every Huawei of this kind or on this one's settings. On 2026-10-25 the radio check opened one set on this phone (`2026-10-25-F-01.md`).
- This phone's system report does not list who holds an advertiser, as a Samsung's does; the holder is taken from the log.
- The resume screen's dialog on a phone: a resume needs a campfire that was running, which this phone cannot start. A large font size. Another phone with a single instance; a release build.
