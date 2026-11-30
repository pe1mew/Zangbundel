# iOS singer: join code and the singer's name – 2026-11-29

Architecture A-32 (v0.37), assessment SP-49 (v0.43), FR-GATH-05, FR-SING-01, guiDesign D-26 and D-44. `main` at `3063609` plus this change, before it is committed. Built in a copy of the tree on the Mac (Apple M1, Xcode 27.2, Kotlin 2.4.21), because the release-budget fuzz run was using the checkout; the code was kept out of the checkout until that run ended, so that its targets compile `main`. Phones: the owner's iPhone XR (iOS 18.7.7) with the debug build, started from the Mac; a Samsung S9 (SM-G960F, Android 10) leading with the debug build of `9d775c3`, driven over adb with every control found by its text. On one desk. Evening, about 20:00 to 20:10. One run of each row.

What the iPhone showed is read from the app's own line per change on the Mac's console (status, title, counts; never the name or the code). Nobody looked at the iPhone's screen: the two dialogs and the name screen were built and not seen.

| Check | How | Result |
|---|---|---|
| The rule "nothing before the leader accepts", shared | `Admission` in `core/protocol`, `AdmissionTest` in `commonTest`: `:core:protocol:jvmTest` and `:core:protocol:macosArm64Test` | **Pass**, 4 tests on each; the native run is 132 tests in all, none failing. |
| A wrong code | The S9 led a campfire with a join code and was singing a song. The iPhone was started with `-singer auto -code 0000` | **Pass.** `connecting`, then `wrong_code`, and it stayed there for the 35 s watched: no title, no items, nothing counted as delivered, though the song was on the air throughout. The S9 kept showing 0 singers. |
| The right code after a wrong one | `-singer auto -code 0000 -retry <the code>` | **Pass.** `wrong_code`, `connecting`, `connected`; the title and the song's 10 items appeared only after `connected`. The S9 showed 1 singer. |
| The right code at once, with a name | `-setname` with a 37-character name with spaces around it, then `-singer auto -code <the code>` | **Pass.** The name was kept as 23 characters (cut at 24, the space left at the end removed) and read back the same. The Join with the name and the code was accepted and the song shown. That the leader read the name is not seen on a phone: the leader shows a count only (guiDesign D-73). |
| Where the name is kept (SP-49 point 1) | The same start; the app asks iOS about its own folder and file | **Pass.** The folder is reported as excluded from backup; the file has protection `NSFileProtectionCompleteUntilFirstUserAuthentication`. With `-setname ""` the file was absent afterwards. That a backup really leaves it out was not tried: no backup of the phone was made. |
| The end | *Afsluiten* on the S9 | **Pass.** The iPhone was at `ended` within 12 s, with no title and no items. |
| The iOS build | `xcodebuild` for the iPhone, Debug | **Pass.** |
| Android, with the engine fix | `./gradlew check assembleRelease :core:protocol:macosArm64Test` in the copy of the tree, dependency verification on | **Pass**, 1 m 38 s. The unsigned release APK is 5 891 682 bytes, SHA-256 `3f9f9e51664efb559afc635572e835041d5103f7332e44c11fdb079715a82b55`: the same size as `main`'s and other bytes, as the fix is in code the Android app runs too. Before the engine fix, with only the new shared class, the APK was `main`'s byte for byte (`a35d1f6a…d74bdf`). |

## A defect found on the way: an iPhone that joins while a song is on the air stops

The first start in this run ended the app: `kotlin.ConcurrentModificationException: The backing map has been modified after this entry was obtained`, in `SingerEngine.state`. The engine copies the entries of the map of documents that completed before the state, clears the map, and then reads the entries. On the JVM an entry of a cleared map can still be read; in Kotlin/Native it cannot. It happens whenever a document is complete before the signed state arrives, which is the usual case for a singer who joins while a song is being sung. It has nothing to do with the join code, and it does not affect Android. The runs earlier in the day did not meet it because the iPhone joined before the first song each time.

Fixed in `SingerEngine.state`: the keys and values are copied out as pairs before the map is cleared. After the fix the same start passed the same point, three times (the rows above; the song was on the air before each).

When it was found no machine test could show it: the tests of `SingerEngine` were JVM tests, and the JVM does not have the fault. The same evening they were made to run natively as well, and two of them fail without the fix (`design/test-results/2026-11-29-native-engine-tests.md`). The rest of the shared code was searched for the same pattern and has none.

## Not done

- The dialogs and the name screen looked at by a person, with VoiceOver and at a large text size.
- Joining from a QR code on iOS; the name asked at the first join (D-26; not built on Android either).
- A backup of the iPhone, to see the name is not in it.
- The Windows PC, the F-Droid container.
- After the starts above the S9 counted 2 singers for one iPhone: each start from the Mac kills the running copy, and a killed app stays counted by design (`design/test-results/2026-11-29-ios-leave.md`).
- The Android app still had its own copy of `Admission`; it takes the shared one since 2026-11-30 (changelog).

## CI and `main` (2026-11-30)

The four parts of the evening (this record, `2026-11-29-ios-leave.md`, `2026-11-29-native-engine-tests.md`) went to `main` together as pull request 15: the branch `ios-name-code`, `104877d`, with `main` at 0.5.3 (`99d8216`) merged in as `ebb6fa5`; merged as `56375d2`.

- **CI on Linux, on `ebb6fa5`: pass** (run 46452844768, 11 minutes). Its unsigned release APK is byte for byte the Mac's build of the same tree: 5 891 686 bytes, SHA-256 `4a40cc76494be6e3157ede273431ab578fa81934015c9bb5fb584b726b4f95c6`. It differs from 0.5.3's (`803f6521…`) by the `SingerEngine.state` change.
- **On the Mac, on `56375d2`:** `bash scripts/check-design.sh`, `./gradlew check assembleRelease` and the native tests of `core/protocol` on macOS and in the iOS simulator pass; the APK is the same file. `56375d2` differs from `ebb6fa5` in documents only (the context audit `81a2fb7`).
- Not run: CI's own run on `56375d2` was still going when this was written; the iOS build on `56375d2` (no iOS or shared code changed after the build of 2026-11-30); Windows; the F-Droid container.
