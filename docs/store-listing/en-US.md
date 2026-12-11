# Store listing – English (en-US)

Limits: app name ≤ 30, short description ≤ 80, full description ≤ 4000 characters. Plain text; Play ignores Markdown. Describes phase 1 only. F-Droid reads a copy in `fastlane/metadata/android/en-US/`: edit here, then run `bash scripts/store-metadata.sh`; each release note is headed `### <versionName> (<versionCode>)`.

## App name (≤ 30)

Zangbundel

## Short description (≤ 80)

Sing together at the campfire. Lyrics over Bluetooth, no internet needed.

## Full description (≤ 4000)

Zangbundel ("songbook" in Dutch) is the songbook app for the campfire, for example at scouting events.

One phone is the leader. The leader starts a gathering and picks the songs; the app sends the lyrics over Bluetooth to every phone around the fire, at the same moment and without internet, Wi-Fi or a hotspot. Everyone sees the same words when the song starts.

How it works
• The leader starts a gathering and shows a QR code, or singers pick the gathering from a list.
• Singers scan the code and join. No account, no registration.
• The leader picks a song; the lyrics appear on everyone's phone.
• Singers scroll along line by line, large and clear: black on white by day, white on black at night; or let the leader do the scrolling.
• The leader sees how many singers have joined and whether the connection is good.
• Anyone can leave at any time. The leader ends the gathering; the lyrics disappear from the phones again and the list of songs sung stays as a memory.

Song libraries
The app contains no lyrics of its own. Songs come from libraries that a group or association maintains, with their licence information. You download a library when you have internet, for example at home before camp; after that no internet is needed. Singers without the library receive the words from the leader over Bluetooth.

Privacy
Zangbundel collects nothing and sends nothing to the developer. No account, no ads, no analytics. Your display name is encrypted to the leader's phone; lyrics are broadcast unencrypted because they contain nothing personal. Everything you receive during a gathering is deleted when it ends.

Permissions
• Bluetooth: to find and join gatherings, and to broadcast as leader.
• On Android 11 and older, Android requires the location permission to scan for Bluetooth devices. Zangbundel never reads your location.
• Internet: only to download song libraries and setlists when you confirm, or, if you switch it on, to check over Wi-Fi for a new version of a library; and when you tap "Check for a new version" on the About screen, to ask GitHub for the app's latest version.
• Notifications: only the leader is asked, for a notification while the campfire runs.

The app can be passed on without internet too: a nearby Android phone receives it over Quick Share or Bluetooth.

Languages: Dutch, English and German; song libraries can be in any language.

Zangbundel is open source: https://github.com/pe1mew/Zangbundel

## Release notes (≤ 500)

### 0.7.0 (2026121101)

A campfire's name is now at most 15 letters, so singers see the whole name. Most screens now have a back button ‹, and names of buttons are bold in the explanations. Without songs, the line under Lead a campfire says why you cannot start yet. After the end, the notification says the campfire is over. About says the app comes without warranty.

### 0.6.0 (2026120701)

The lock beside a campfire that asks for a code is now drawn in the app's own colour, so it looks the same on every phone.

### 0.5.9 (2026120502)

Nothing changes in the Android app. This version keeps the Android and iPhone apps at the same version number.

### 0.5.8 (2026120501)

The line at the top of the lyrics, with the campfire's name, its two words and the connection, is now centred. The privacy policy now says plainly what the app already did: the lyrics stay readable after the leader ends a campfire, until you leave.

### 0.5.7 (2026120401)

A clearer message when a campfire cannot start. On some phones the Bluetooth advertising is already in use by another app or by the phone itself; the app now says so in plain words, with what you can do: try again later or start the campfire on another phone. Such a phone can still join a campfire. The message appears in a dialog, so your choices stay in view.

### 0.5.6 (2026120301)

Three improvements. If the leader switches Bluetooth off and on, the campfire is back on the air by itself. A campfire that has ended leaves the list of campfires within a second. And a campfire now ends for the singers only on the leader's signed message, no longer on an unsigned signal that someone else could imitate.

### 0.5.5 (2026120101)

Improvements for singers. After a mistyped join code, the right code was sometimes not sent, or the page stayed empty until the next song; both are fixed. If Bluetooth is switched off and on during a campfire, the app now finds the campfire again by itself. A singer's phone that cannot reach the leader also tries less often after a while. (This is what 0.5.4 contained; that version did not reach the testers.)

### 0.5.4 (2026113001)

Improvements for singers. After a mistyped join code, the right code was sometimes not sent, or the page stayed empty until the next song; both are fixed. If Bluetooth is switched off and on during a campfire, the app now finds the campfire again by itself. A singer's phone that cannot reach the leader also tries less often after a while.

### 0.5.3 (2026112901)

Fixed: a campfire started within a minute of ending the last one lost its Bluetooth broadcast, so singers saw no songs and could not join. The new campfire now keeps working. Under the hood, the core of the app was rebuilt so that an iPhone app can share it; you should notice no difference. If something works differently from 0.5.2, please let us know.

### 0.5.2 (2026112801)

Fixed: a singer who typed a wrong join code still saw the lyrics. Now nothing appears until the leader has accepted the code. Improved: when you leave a campfire, the leader's phone hears about it more often, so the number of singers is right more often. On some phones that message was sometimes lost.

### 0.5.1 (2026111201)

Fixed: a song that repeats its chorus inside its own chorus could fill the phone's memory and close the app, when you added a library or when the leader sent that song at a campfire. Such a song is now skipped; when you add a library, the app says why. Every other song stays as it was. A damaged library file no longer closes the app either; it is refused.

### 0.5.0 (2026111101)

New: the tags in the Songbook show a library's own names for them, in your language, such as Campfire instead of kampvuur. Libraries from the library manager are checked by the same rules the manager uses, so the app and the manager agree on what is wrong with a library.

### 0.4.0 (2026110601)

New: libraries made with the library manager, which can be signed. The library list shows who signed a library, or that it is not signed. Got a library in WhatsApp, or downloaded one? Choose Share → Zangbundel. About can now check whether a new version of the app is out. In Settings, a check mark finishes entering your name.

### 0.3.0 (2026110301)

New: Zangbundel speaks German. Choose Deutsch under Settings → Language, or let the app follow the phone. Clearer words: the leader's button on the home screen is now called Lead a campfire, and the name field in Settings is called Your name.

### 0.2.0 (2026102801)

New: choose the app's language under Settings → Language, or let it follow the phone. The two words of a campfire appear in your phone's language. In the songbook, swipe to the next or previous song, or use the round buttons at the bottom; the middle one shows the song info. Settings is tidier.

### 0.1.1 (2026102701)

Fixed: after ending a campfire, the home screen finds other campfires again. New: tap the two words of a campfire to read what they mean. About links to the source code and has a button for the manual. Scanning the leader's QR code with the camera now opens the app directly.

### 0.1.0 (2026102201)

First release: start or join a gathering by QR code, lyrics over Bluetooth, day and night display, import song libraries, pass the app on without internet.
