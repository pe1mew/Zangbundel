# Store listing – App Store (iPhone)

The texts for App Store Connect, for the iPhone app, which only sings along (architecture A-34): it cannot lead and has no song libraries; it goes on the internet only for the update check on *Over* (from 0.6.0, assessment SP-54). Written 2026-12-05 from the Play listing (`nl-NL.md`, `en-US.md`) and `docs/IOS-RUNBOOK.md`. Apple's limits, as App Store Connect showed them on 2026-12-05: name ≤ 30, subtitle ≤ 30, promotional text ≤ 170, description ≤ 4000, keywords ≤ 100 (comma-separated, no spaces needed), review notes ≤ 4000. Plain text; App Store Connect ignores Markdown. `scripts/` has no check for these yet: count with `python3 -c` before pasting.

Dutch is the primary language of the app record; English is the second. German may follow.

## Nederlands (nl-NL)

### Naam (≤ 30)

Zangbundel

### Ondertitel (≤ 30)

Samen zingen rond het kampvuur

### Promotietekst (≤ 170)

Zing mee met de liedteksten die de leider via Bluetooth naar je iPhone stuurt, rond het kampvuur, zonder internet.

### Beschrijving (≤ 4000)

Zangbundel is de liedbundel-app voor rond het kampvuur, bijvoorbeeld bij scouting.

Eén telefoon is de leider: die start een kampvuur en kiest de liederen; de app stuurt de liedtekst via Bluetooth naar alle telefoons rond het vuur, tegelijk en zonder internet, wifi of hotspot. Op een iPhone zing je mee; leiden doe je met de Zangbundel-app op een andere telefoon (zie de handleiding).

Zo werkt het op je iPhone
• Tik op Kampvuren zoeken; de kampvuren in de buurt verschijnen met hun naam en twee woorden waarmee je het goede kampvuur herkent.
• Tik op het kampvuur om mee te doen, met de deelnamecode als de leider daarom vraagt. Geen account, geen registratie.
• Of scan de QR-code op het scherm van de leider met je camera: Zangbundel opent en doet meteen mee.
• De leider kiest een lied; de tekst verschijnt op je scherm. Alle liederen van de avond staan onder elkaar, het huidige met een oranje streep.
• Groot en duidelijk: zwart op wit of wit op zwart, in vijf tekstgroottes. Tik om regel voor regel te scrollen, veeg opzij naar het volgende couplet, of laat de pagina de leider volgen.
• Als de leider het kampvuur beëindigt, blijft de tekst leesbaar tot je het verlaat; daarna is alles van je telefoon gewist.

Houd de app open terwijl je meezingt: als je hem verlaat of je telefoon vergrendelt, komen er geen liedteksten binnen. Open hem weer en hij haalt het vanzelf in.

Liedbundels
De app bevat zelf geen liedteksten. De leider heeft de liederen uit bundels die een groep of vereniging beheert, met hun eigen licentie. Op je iPhone heb je geen bundel nodig: de leider stuurt de tekst.

Privacy
Zangbundel verzamelt niets en stuurt niets naar de maker van de app. Geen account, geen advertenties, geen analytics; de app gaat alleen op internet als je in Over naar een nieuwe versie zoekt. Je naam (als je er een kiest) en de deelnamecode gaan versleuteld naar de telefoon van de leider. De app vraagt alleen om Bluetooth, nooit om je locatie.

Talen: Nederlands, Engels en Duits.

Zangbundel is open source: https://github.com/pe1mew/Zangbundel

### Trefwoorden (≤ 100)

kampvuur,zingen,liedteksten,liedbundel,scouting,liederen,kampliedjes,bluetooth,meezingen,kamp

### Wat is er nieuw (≤ 4000), 0.7.0

Meedoen met de QR-code: scan de QR-code van de leider met je camera, en Zangbundel opent en doet mee, ook bij een kampvuur dat alleen via de QR-code open is. In Je gegevens staan de namen van knoppen vet. Over zegt dat de app zonder garantie komt.

## English (en-US)

### Name (≤ 30)

Zangbundel

### Subtitle (≤ 30)

Sing together at the campfire

### Promotional text (≤ 170)

Sing along with the lyrics the leader sends to your iPhone over Bluetooth, around the campfire, without internet.

### Description (≤ 4000)

Zangbundel ("songbook" in Dutch) is the songbook app for the campfire, for example at scouting events.

One phone is the leader: it starts a campfire and picks the songs; the app sends the lyrics over Bluetooth to every phone around the fire, at the same moment and without internet, Wi-Fi or a hotspot. On an iPhone you sing along; leading needs a second phone with the Zangbundel app (see the manual).

How it works on your iPhone
• Tap Find campfires; the campfires nearby appear with their name and two words that tell you it is the right one.
• Tap the campfire to join, with the join code if the leader asks for one. No account, no registration.
• Or scan the QR code on the leader's screen with your camera: Zangbundel opens and joins at once.
• The leader picks a song; the lyrics appear on your screen. All the evening's songs follow one another, the current one marked in orange.
• Large and clear: black on white or white on black, in five text sizes. Tap to scroll line by line, swipe sideways to the next verse, or let the page follow the leader.
• When the leader ends the gathering, the lyrics stay readable until you leave; then everything is deleted from your phone.

Keep the app open while you sing along: when you leave it or lock your phone, no lyrics come in. Open it again and it catches up by itself.

Song libraries
The app contains no lyrics of its own. The leader has the songs from libraries that a group or association maintains, with their own licence. On your iPhone you need no library: the leader sends the words.

Privacy
Zangbundel collects nothing and sends nothing to the developer. No account, no ads, no analytics; the app goes on the internet only when you check for a new version on About. Your name (if you choose one) and the join code go encrypted to the leader's phone. The app asks only for Bluetooth, never for your location.

Languages: Dutch, English and German.

Zangbundel is open source: https://github.com/pe1mew/Zangbundel

### Keywords (≤ 100)

campfire,singalong,lyrics,songbook,scouting,camp,bluetooth,sing,songs,campfire songs

### What's New in This Version (≤ 4000), 0.7.0

Join with the QR code: scan the leader's QR code with your camera, and Zangbundel opens and joins, also a campfire that is open only through its QR code. In Your data, the names of buttons are bold. About says the app comes without warranty.

## For every language

| Field | Value |
|---|---|
| Support URL | https://github.com/pe1mew/Zangbundel/wiki/Handleiding (Dutch); https://github.com/pe1mew/Zangbundel/wiki/Manual (English) |
| Marketing URL | none, or https://github.com/pe1mew/Zangbundel |
| Privacy policy URL | https://pe1mew.github.io/Zangbundel/privacy/ |
| Copyright | 2026 Remko Welling |
| Category | Music (runbook Decisions) |

## Review notes (App Review Information → Notes, in English)

The steps follow the Android app's English labels. Walked on 2026-12-05 with the S9 (0.5.8 from Play, the app set to English) and the XR: every label matched, step 5's confirm button says "Close"; not tried: installing the GitHub APK on a phone without the app, the songbook-empty branch of step 2, and tapping the iPhone's orange bar (the XR joined by the debug build's `-singer auto`, not by taps).


Zangbundel is a songbook for a group singing around a campfire, with no internet. One phone leads and broadcasts the lyrics over Bluetooth Low Energy; the other phones sing along. The iPhone app only sings along; leading is done by the Android app. To see the iPhone app work you need one Android phone as leader, near the iPhone:

1. On an Android phone, install the app from the APK of the latest GitHub release: https://github.com/pe1mew/Zangbundel/releases/latest (it is in closed testing on Google Play, so not installable from there).
2. Open it and tap "Lead a campfire". If it says to load songs first, tap "To the Songbook", then "Libraries", then "Add Zangbundel bibliotheek" (this needs internet on the Android phone, once); go back and tap "Lead a campfire" again. Choose "Everyone nearby" (no join code) and "No setlist", and tap "Start".
3. On the Android phone, tap "Open the songbook", then "Sing now" beside any song; the song is sent to the phones around.
4. On the iPhone, open Zangbundel, tap "Find campfires", allow Bluetooth, and tap the campfire in the list. The song appears; push another on the Android phone and the iPhone turns to it.
5. To end, tap the bar at the top of the Android phone, choose "End the campfire" at the bottom of the panel and confirm with "Close"; the iPhone shows an orange bar, and tapping it leaves.

No sign-in or demo account is needed: the app has no accounts. It collects no data and asks only for Bluetooth; it goes online only when "Check for a new version" on About is tapped, to read the latest release number from GitHub. The lyrics come from publicly hosted song libraries (git repositories with their own licences) that the leader downloads; the app contains none.
