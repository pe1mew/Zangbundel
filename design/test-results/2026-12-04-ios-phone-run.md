# iPhone singer: rotation, reconnecting and the end, on the XR

| Field | Value |
|---|---|
| Date | 2026-12-04, evening |
| What | The three things of the iOS singer's look (`design/proposals/2026-12-04-ios-singer-look.md`, guiDesign D-91) that had not been seen on a phone: the place kept through a rotation, *opnieuw verbinden…* when the leader falls silent, and the end of a campfire |
| Phones | iPhone XR (iOS 18.7.7), debug build from `main` after `e1097f2` with the fixes below; leader the Samsung S23 with 0.5.7 |
| How | The owner turned the XR, switched the S23's Bluetooth off and on and ended the campfire; the session took screenshots of the XR (`devicectl device capture screenshot`) and read its console (state changes as counts and kinds only) |

## Results

| Check | Result |
|---|---|
| **Rotation keeps the place** (FR-DISP-04, D-42) | **Failed, then fixed and passed.** First run: after two taps the page was two lines down; after turning to landscape and back it was at the song's title row again. The page was not shown anew (the debug log printed "lyric page shown" once); the scroll view lost its top row on the size change. Fixed: the page keeps the row at its top and scrolls back to it when its size changes. Second run: two taps, landscape, portrait: "A ram sam sam - A ram sam sam" stayed at the top; the log shows the two size changes (800×369 and 414×790), each with a row kept. An earlier run had been spoilt by a restart of the campfire between the taps and the turn. |
| **Reconnecting** (FR-GATH-10, D-37) | **Pass.** Bluetooth off on the S23 for about 20 s: the XR's strip read "Kampvuur 4 dec. · egel-wimpel · opnieuw verbinden…" and, 22 s after it began, "· verbonden" again; the lyrics stayed in place. |
| **The end** (FR-GATH-09, D-34, D-37) | **Failed, then fixed and passed.** First run: the orange bar "⚠ Kampvuur 4 dec. is beëindigd · tik om te verlaten" came within 3 s, but the lyrics were gone and the current song showed *Wordt ontvangen…* with a green song bar: the session threw the page away at the end, and the leader's final state then put an empty current song back. Android keeps the page readable until the singer leaves (D-37). Fixed in `SingerSession`: at the end the page stays, nothing received afterwards reaches it, the reception view and the song bar stop; everything goes when the singer leaves. Second run, a new campfire with one song: the bar came, and "A ram sam sam" stayed readable under it. |

## Not covered

Leaving by a tap on the bar after the end, VoiceOver, the song bar while a song comes in, the reception view's empty rows. The S9 joined with the release app 0.5.7, not with these changes.

## After the review

Changed after the pre-commit review, built and installed on the XR, not tried on a phone: events of a campfire left a moment ago no longer reach a new one joined within the leave's 10 s; the reception view and the song bar stay stopped when the end comes during a reception poll, and no song bar is drawn after the end; leaving an ended campfire no longer tries to tell its leader, as on Android.

**Decided by the owner the same evening:** FR-DATA-01 said what a gathering sent MUST be deleted "when the leader ends the gathering", while guiDesign D-37 kept the texts readable until the singer leaves, as both apps do. The owner: "lyrics stay readable until leave". FRD v0.30 amends FR-DATA-01 accordingly; ble-protocol v0.67 10.11, architecture v0.51, assessment v0.51, test plan v0.34, song format v0.44 and the privacy policy follow.

## Follow-the-leader (2026-12-05)

Built at the owner's word (FR-SING-12, D-70, guiDesign v0.87) and tried on the XR in a new campfire from the S23: with *Leider volgen* switched off, the leader's push of "'s Avonds in de keuken bij Dina" left the page on song 1, the new song carrying the orange bar below and the chip *Terug naar het huidige lied* shown; switching it on took the page to song 2 and the chip went. Then, after the pre-commit review asked whether a scroll by finger is noticed: with the switch off, the owner scrolled by finger into song 1 (the debug log printed "page moved by hand") and the S23 pushed "Cowboy Billie Boem"; the page stayed in song 1, song 3 carrying the orange bar and the chip shown. A pause by hand with the switch on, resumed by the next push, was not tried.
