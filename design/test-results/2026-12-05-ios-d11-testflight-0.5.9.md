# D-11 with the TestFlight build of 0.5.9 – 2026-12-05

| Field | Value |
|---|---|
| Date | 2026-12-05: first run 19:04 to 19:14, second run 20:11 to 22:33 local time |
| What | Test plan D-11 for the iPhone release gate (section 9), and the phone halves of G-13 and G-14 (section 6.2) |
| Phones | Singer: iPhone XR with Zangbundel 0.5.9 (2026120502) installed through TestFlight (internal group *Intern*), App Privacy Report switched on before the run. Leader: Samsung S9 with 0.5.8 from Play, the open campfire *aardbei-robot* the owner had started. 0.5.9 was not yet on Play; the Android app differs from 0.5.8 only in its version. **This was an exception to the iPhone release gate** (test plan section 9, item 2: a leader of the same version); the second run, below, with the S9 on 0.5.9, supersedes it |
| How | The owner set the name *Tester* in *Instellingen* of the TestFlight app and joined from the list. The session pushed the songs from the S9 over `adb` and took screenshots of the XR (`devicectl device capture screenshot`) 5 s after each push and at once after each return. The owner collected the XR's system log from 19:04 with `sudo log collect` |

## D-11

| Part | What happened | Result |
|---|---|---|
| (a) App in front, three songs a minute apart | *A ram sam sam* pushed 19:05:17, *Advocaatje* 19:07:11, *Wie gaat er mee* 19:08:59; each on the XR's screen in the screenshot 5 s later | **Pass.** The repair count is printed only by a debug build and is not recorded (test plan section 9) |
| (b) Home screen for a minute | The owner went to the home screen; *Vader Jacob* pushed at 19:10:55; the owner opened the app after a minute | **Pass.** The screenshot taken at once after the owner said it was open (19:11:29) showed *Vader Jacob*, the strip *verbonden* |
| (c) Locked for a minute | The owner locked the XR; *Zie, de maan schijnt door de bomen* pushed at 19:13:07; unlocked after a minute | **Pass.** The screenshot at once after unlocking (19:13:54) showed song 6, *Zie, de maan schijnt door de bomen* |

The time from return to the song being shown was not measured more finely than "by the first screenshot after the owner's word". It was well within the 15 s of the criterion in both cases. **Not recorded:** the other half of the (b) and (c) criterion, that the screen did not switch itself off while the campfire was shown; the owner held the phone and the session did not watch for it.

## G-14 on the phone

The log archive (187 MB, all processes, from 19:04) was searched with `log show`, at its default levels and again with `--info --debug`:
- 896 lines of the app's own process at the default levels, all from iOS's frameworks (UIKit events, the app's life cycle, the keyboard);
- *aardbei*, *robot*, *Kampvuur 5*, the song titles and app lines beginning `singer:` match nothing at any level;
- *Tester* matches 33 times with info and debug included, every one Apple's `com.apple.AmbientTester…` identifier (in `syncdefaultsd` and a settings dump), never the singer's name.

**Part: pass for the name and the campfire name.** The campfire was open, so no join code was typed and that half of the criterion was not exercised in this run. The archive was summarised here and is not kept in the repository (test plan section 8).

## G-13 on the phone

**Part: no network lines in the log; App Privacy Report pending.** The criterion names the report, and nobody has read it yet.
- From the log: the app's process has no networking lines; its connections are to local system services only (the keyboard, UI support).
- From the log: the network daemons name Zangbundel only in state updates (in front, suspended).
- App Privacy Report was switched on for the run. Its page is on the phone and was not read here; the owner looks there for Zangbundel under network activity.

## G-12: the backup

**Pass.** At 19:27 the owner made an unencrypted backup of the XR in Finder; the session read its index, `Manifest.db`, which the owner copied to the Desktop, since macOS keeps the backup folder from other apps. For both apps, `AppDomain-nl.pe1mew.zangbundel.app` (TestFlight, the name *Tester* typed in the run and not cleared since, which the session could not see in this app's container) and `…app.debug`, the index lists only empty folders (`Documents`, `Library`, `Library/Preferences`, and for the debug app `Library/Application Support`), no file:
- not `singer-name.txt`;
- not `lyric-look.txt`, which was seen on the phone in the debug app's container the same day;
- not the app-switcher pictures (`Library/SplashBoard`) or the scene state.

The exclusion from backups works for the name and the look, and iOS leaves the pictures out (assessment SP-49, SP-52, SP-53).

## Second run, with a leader on 0.5.9 and a join code

2026-12-05, 20:11 to 22:33, after Play had updated the S9 and the Huawei to 0.5.9 (`dumpsys package`: versionName 0.5.9). The S9 led *hert-strand* with join code 2360; the owner joined from the TestFlight app with the name *Tester* and typed the code. The same pushing and screenshots as above.

| Part | What happened | Result |
|---|---|---|
| (a) App in front | *A ram sam sam* pushed 20:12:32, *Advocaatje* 20:14:14, *Wie gaat er mee* 20:15:55 | **Pass.** Each on screen in the screenshot 5 s later. The owner watched without touching the phone, and the screen stayed on during (a). Not observed during (b) and (c), where the phone was on the home screen or locked |
| (b) Home screen for a minute | Redone at 22:31 (see the observation below): the owner went to the home screen at 22:31:02; *Kerels met baarden* pushed 22:32:08; the owner opened the app at the session's word | **Pass.** At 22:32:42, at once after opening, *Kerels met baarden* at the top of the page |
| (c) Locked for a minute | The owner locked the XR; the lock time was not noted, only that the push followed it after about 20 s and the push steps. *Zie, de maan schijnt door de bomen* pushed 22:26:25 while locked; unlocked 83 s after the push | **Pass.** At 22:27:48, at once after unlocking, the song on screen |

This run removes the exception of the first: the leader ran the same version (test plan section 9, item 2).

**Observation, not understood.** The first try of (b) ran into a two-hour break of the owner's: the session's push script stopped partway on the S9 (its song list left open, search field empty). When the owner opened the app at 22:22, two hours after going to the home screen, it was connected and the page stood at its top, song 1, while later screenshots showed a fourth song present. The log shows one process (pid 4240) from 20:11 into the next morning, so iOS did not end the app. Which songs the S9 had pushed by then is not certain, so whether the page failed to follow the current song after a long suspension is not established. It is for a separate look, after a long background, not D-11's minute.

**G-14 with the code.** The log archive from 20:11 into the next morning was searched with `log show --info --debug`, 3 058 681 lines:
- *hert*, *strand*, *Kampvuur 5*, the song titles and app lines beginning `singer:` match nothing.
- *Tester* matches 3 times, all *attester* in an iCloud server address and a system setting, never the singer's name.
- *2360* occurs 2 353 times, always inside longer numbers or identifiers: never as a number of its own, and never in Zangbundel's 1 806 lines.

**Pass.**

**G-13.** Zangbundel's own lines hold nothing about networking. `symptomsd` names the app only for its foreground state. App Privacy Report, read by the owner on the XR on 2026-12-06, after both runs: no network activity for Zangbundel. **Pass.**

## Still open for the iPhone release gate

- G-11, the export's entitlements;
- none: G-13 passed with App Privacy Report (above).

Not a gate item, for a separate look: the page standing at song 1 after the two-hour break (the observation above), to be tried on purpose with a known setlist and a long background.
