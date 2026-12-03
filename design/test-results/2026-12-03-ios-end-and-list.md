# The iPhone with the changes of 2026-12-02: the end of a campfire and the list – 2026-12-03

ble-protocol v0.62 10.11 (a singer ends on the signed state) and 6.4 (an ended gathering leaves the list after 1 s of "ended" beacons), both from the shared core. On the Mac, with the owner at the phones. **Result: on the iPhone XR a campfire ended when the leader ended it, and its list dropped an ended campfire 0.3 s after the S9's list did.**

## Phones and builds

| Phone | System | Build |
|---|---|---|
| iPhone XR | iOS, as on 2026-12-02 | debug build of `main` at `6427499`, installed from Xcode's build; its console read on the Mac |
| Samsung S23 | Android 17 | 0.5.5 from Google Play, leading; operated by the owner |
| Samsung S9 | Android 10 | debug build with the same changes, on its list as a reference; its log read |

## What was done and seen

**The end of a campfire.** The app was started with automatic joining. The S23 led an open campfire and the owner pushed a song: the console went to `status connected` with 10 items of a song, 4 documents delivered, 1 repair. The owner ended the campfire: `status ended`, 0 items, and one more document delivered after that, the final state. This run's console lines carried no time, so how long the end took was not measured.

**The list.** The app again, on its list, each console line stamped by the Mac; the S9 on its list next to it. The S23 led a campfire with a join code, which the iPhone lists and does not join. The owner ended it.

| | Time (the Mac's clock) |
|---|---|
| The S9's log: `nearby ended, entry removed` (19:00:29.12 on the S9, whose clock was 0.57 s ahead) | 19:00:28.55 |
| The iPhone's console: from 1 campfire to 0 | 19:00:28.89 |

The S9 removes an entry 1 s after the first "ended" beacon it hears; the iPhone followed 0.3 s later. By the 10 s of silence alone it would have been about 9 s later.

## Found on the way

- **The iPhone locks itself on the list.** The app went to the background 30 s after it was started, on its list and before any campfire: outside a campfire the app does not keep the screen on, and iOS then stops its scan. That is as designed (the first screen says the app must stay open), noted because it cost one attempt.
- **After coming back to the front the list took 15.5 s to show a campfire that was on the air** (in front at 18:59:42.1, listed at 18:59:57.7; the S9 showed it at once). Seen once; cause not looked at. In device test D-11 a joined singer had its song back 1 s after the app returned, so this is about the list.

## The texts not yet seen on the iPhone

The app started three times, in Dutch, German and English (`-AppleLanguages`), with the S23 leading a campfire with a join code. The owner read on the iPhone, against the texts of the string catalog given to them: the list, the dialog that asks for the join code before the first try (title with the campfire's name, text, field, two buttons) and the name screen (*Je naam*: hint, note, the sentence on removing the name, the button). The owner's answer for each language: looks right. That is the owner's reading of three screens in three languages, for texts cut off, wrapped badly or left in another language; it is not a review of the German, whose ten iOS-only texts no German speaker has read.

## Not covered

- How long the end takes on the iPhone, and the read of the state over a connection: neither was measured or forced.
- VoiceOver and a large text size. The Bluetooth sentence of the system's own question in German and English: the permission was given long ago and iOS does not ask again. The lyric page and the refusal dialog in German and English.
- A release build; another iPhone.
