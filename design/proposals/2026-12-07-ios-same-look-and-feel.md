# Proposal: the iPhone app with the same look and feel as the Android app

| Field | Value |
|---|---|
| Proposal | Make every screen the iPhone singer has look and behave as the Android singer's screen does, as the owner made mandatory, and list each place where they differ today for a decision |
| Date | 2026-12-07 |
| Status | **Decided 2026-12-07**, the owner: "Take all as proposed"; of the two open points, the iPhone shows the status bar on the lyric page too (12), and Roboto is bundled in the iPhone app (13). Recorded as guiDesign D-94. **Built 2026-12-07** in the four steps of section 6 and seen on the XR beside the Android screenshots; what was built is in D-94's *As built*. |
| Asked by | The owner, 2026-12-06: "the coloring and shape of the buttons in the iphone app shall be the same as the android app. it is mandatory to have the same look and feel." (`memory/todo.md`) |
| Affects | `ios/Zangbundel/` (SwiftUI screens and `Look.swift`); `design/guiDesign.md` (a decision that supersedes what D-91 says about iOS's own sheets and alerts) |
| Requirements | No requirement changes; FR-GEN-10 (the Bluetooth question after the explanation) and FR-GATH-24 stay as they are |

## 1. How the comparison was made

On 2026-12-07 the same screens were captured on both platforms with the released 0.5.9:
- **Android:** the S9 for the home screen, *Instellingen*, *Over* and *Je gegevens*. The Huawei as a singer for the campfire list, the code dialog, the lyric page, the song list and the leave question, with the S9 leading a campfire with a join code.
- **iPhone:** the XR with the App Store build; the owner opened each screen and the session took screenshots.

The screenshots are kept out of the repository (some show lyrics). The finding that the Huawei saw the campfire only after its app was restarted is noted at the end.

## 2. What already matches

| Element | Both platforms |
|---|---|
| Backdrop | The same photograph under the same scrim, on the first screen and the campfire list (D-01, D-08 to D-14) |
| Campfire card | Night-blue card with the name, the two words and the distance, a lock for a join code (D-22, D-36) |
| Lyric page | Black page, orange bar beside the current song's title, *Couplet* labels, hanging indent, the three round buttons on the right, the strip at the top centred (D-15, D-20, D-91) |
| Palette | Generated from Android's `Theme.kt` by `scripts/ios-assets.py` |
| Song list | A sheet from the bottom, the current song with the orange bar, *Kampvuur verlaten* in orange at the bottom |

## 3. Where they differ, each for a decision

| # | Where | Android | iPhone today | Proposed |
|---|---|---|---|---|
| 1 | *Instellingen* | A full screen on the backdrop: white title, night-blue panels, the language choice, outlined pill buttons (*Statistieken*, *Alle gegevens verwijderen*) | A grey iOS sheet (`Form`) with a blue *Klaar*, only the name field | A full screen on the backdrop with Android's panels and title. Back by a control at the top-left in white, since an iPhone has no back button of its own. The language choice comes with the to-do item for it |
| 2 | *Over* | A full screen on the backdrop: version and the format and protocol line, the repository link, *Zoeken naar een nieuwe versie* as an outlined pill, panels, *Wat gebeurt er met mijn gegevens?* and *Handleiding* as outlined pills | A grey iOS sheet: version, the licence line, a row to *Je gegevens*, *Handleiding* as an orange text link | As Android. The rows that don't apply to the iPhone stay out (libraries, the signing fingerprint, sharing the app); the repository link and the version check come with their to-do items |
| 3 | *Je gegevens* | A full screen on the backdrop, night-blue panels with bold headings | A grey iOS page with grey cards, capitals headings, a blue *‹ Over* | As Android: backdrop, panels, headings as Android writes them |
| 4 | Dialogs: the join code, a refused code, leaving | Dark rounded dialog, title left-aligned, an outlined field, buttons as orange text at the right | iOS's own alert: centred, grey, buttons blue (*Annuleren*, *Meedoen*, *Blijven*) or red (*Verlaten*) | A dialog of the app's own, drawn as Android's. iOS's alert can't be restyled. It must keep the number pad for the code and stay above everything; the app-switcher cover of SP-53 then needs checking again |
| 5 | Colour of iOS's own controls | Orange accent everywhere | iOS blue where the system draws: *Klaar*, *‹ Over*, alert buttons | Set the app's accent to fire orange, so whatever stays an iOS control (the keyboard's return key, a toggle) takes Android's colour |
| 6 | First screen, title | One large *Zangbundel* | A small *Zangbundel* in the navigation bar **and** the large one | Remove the small one |
| 7 | First screen, panel text | Left-aligned | Centred | Left-aligned |
| 8 | First screen, main button | Full-width orange pill (*Kampvuur leiden*), regular weight | A shorter orange pill (*Kampvuren zoeken*), bold | Full width, Android's height, weight and corner radius. The iPhone keeps its own button (it asks for Bluetooth after the explanation, FR-GEN-10); only its look changes |
| 9 | Song list header | Two tabs, *Liedjeslijst* and *Zangbundel*, the selected one underlined in orange | A centred title *Liedjeslijst* | Android's tab look with one tab, *Liedjeslijst*, underlined in orange. The iPhone has no songbook (A-34), so no second tab |
| 10 | Lock on the campfire card | The 🔒 emoji, as the phone draws it (bright yellow on the Huawei) | The same emoji as iOS draws it (grey-yellow) | Draw the lock in the app's own orange-yellow on both, so it no longer depends on the phone's emoji |
| 11 | Lyric page, ‹ back | None (Android's system back) | A white *‹* at the top-left | Keep: the owner chose it on 2026-12-04 ("Keep it"). Listed for completeness |
| 12 | Lyric page, status bar | Shown | Hidden | Open. Android shows the clock and battery; the iPhone hides them for more lines. Decide which way both go |
| 13 | Font | Roboto (Android's) | San Francisco (iOS's) | Open. Bundling Roboto (SIL Open Font License 1.1; Apache 2.0 was written here at first, wrongly) would match letter for letter. Keeping each platform's own font keeps iOS's text sizes and accessibility settings |

## 4. A bug found on the way

*Over* on the iPhone shows **"Versie 0.5.9 (2.026.120.502)"**; Android shows "(2026120502)". The iPhone formats every number in a text through Foundation with the phone's locale (`L()` in `Strings.swift`), which groups digits; Android's `%d` does not. **Proposed:** format numbers without grouping, as Android does, in `L()`, so every text with a number behaves alike. That would be in 0.6.0, or a 0.5.10 if you want it sooner.

## 5. An observation, not about the look

The Huawei on 0.5.9 searched without listing the S9's campfire until its app was stopped and started again; then it listed it at once. Not repeated, and its cause is not known. For a separate look on Android.

## 6. Order of building, once decided

1. The accent colour (5) and the bug (section 4): small, every screen.
2. The first screen (6, 7, 8), the lock (10), the song list header (9).
3. *Instellingen*, *Over* and *Je gegevens* as full screens on the backdrop (1, 2, 3), with the repository link.
4. The app's own dialogs (4), and SP-53's cover checked again.
5. Each step seen side by side with an Android phone, as in this comparison, and recorded in a guiDesign decision that supersedes D-91 where it changes it.
