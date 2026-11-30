# Release check G-09 at the release budget – 2026-11-29/30

Test plan section 3.4 at its release budget: `bash scripts/fuzz.sh 3600`, an hour per Jazzer target, on the Mac (Apple M1, 8 cores, OpenJDK 17.0.21.1). **Result: all 16 targets fuzzed for an hour each, no finding.** It is the first release-budget run of the multiplatform core (architecture A-27, A-28; assessment SP-44) and the first of all sixteen targets in one run. The run shared the working tree with a day of work, so the code was not one commit throughout; the table says what each target compiled. Whether `cbor` counts for G-09 of 0.5.3 is the owner's decision (see below).

| Target | Module | Started | Fuzzed | Result | Code compiled |
|---|---|---|---|---|---|
| songParser | core:songformat | 29 Nov 11:37 | 3 606 s | pass | as `main` (`3063609`) |
| setlistParser | core:songformat | 12:37 | 3 605 s | pass | as `main` |
| libraryFile | core:songformat | 13:37 | 3 610 s | pass | as `main` |
| releaseIndex | core:songformat | 14:37 | 3 606 s | pass | as `main` |
| archiveManifest | core:songformat | 15:38 | 3 606 s | pass | as `main` |
| archive | core:songformat | 16:38 | 3 605 s | pass | as `main` |
| packageManifest | core:songformat | 17:38 | 3 605 s | pass | as `main` |
| libraryOpen | core:songformat | 18:38 | 3 605 s | pass | as `main` |
| cbor | core:protocol | 19:38 | 3 606 s | pass | `main` plus one uncommitted file |
| payloads | core:protocol | 20:38 | 3 605 s | pass | `main` |
| deflate | core:protocol | 21:38 | 3 606 s | pass | `main` |
| beacon | core:protocol | 22:38 | 3 605 s | pass | `main` |
| joinLink | core:protocol | 23:38 | 3 605 s | pass | `main` |
| reassembly | core:protocol | 30 Nov 00:38 | 3 605 s | pass | `main` |
| erasure | core:protocol | 01:38 | 3 605 s | pass | `main` |
| gattWrites | core:protocol | 02:39 | 3 605 s | pass | `main` |

The log is `android/build/fuzz-2026-11-29.log` (not committed): first line the commit at the start, `52c8936`, then the start time, one line per target, `findings: 0`, `exit 0`. It ended at 03:39 on 30 November. The start times in the table are computed from the log's start time and the durations; the script does not log them.

**Which code.** `scripts/fuzz.sh` starts one Gradle run per target, so each target compiles the working tree as it is when that target starts.

- *The eight `core:songformat` targets* ran from 11:37 to 19:38, while the tree moved through the branches `ios-specification`, `ios-singer` and `ios-singer-earlier-song` and back to `main`. No commit between `52c8936` and `3063609` changes a file under `android/core/songformat/` or `android/core/model/` (`git diff --stat 52c8936 3063609`, and the same against each branch head), so these targets ran on the songformat and model code of `main`. Not checked: uncommitted edits in the tree during those hours; none to those two modules is known.
- *The eight `core:protocol` targets* started at 19:38, an hour after the tree reached `3063609` at 18:33, which holds the one change of the day to `core/protocol`'s main code (`LeaderSession.kt`, the linger fix of `9d775c3`; no fuzz target uses that class).
- *`cbor`* started at 19:38 with two uncommitted files of the iOS work in `core/protocol`: `engine/Admission.kt` (a new class that no other code used) and its test in `src/commonTest`. They were in the tree from 18:38 to 20:04. Nothing that the target fuzzes was changed: `cbor/` was as on `main`. The files were taken out before `payloads` started, and from then until the run ended the code under `android/` was kept equal to `main`; `git status` showed no change there at the end.

**The decision that is the owner's.** Strictly, `cbor` did not compile a commit. The difference is one unused class and its test. Either the hour counts, or `bash scripts/fuzz.sh 3600 cbor` is run again on the release commit (one hour).

**What a pass means here.** As in `2026-10-28-fuzz-release-budget.md`: a target passes when its Gradle run exits cleanly, so Jazzer reported no finding. No `crash-*` file appeared in a module's folder and nothing new under `src/fuzz/resources/`. The script discards Jazzer's output, so the number of inputs per target and the coverage reached are not recorded.

**Not covered.** The code restored into the tree after the run (the `SingerEngine.state` fix, `Admission`, the engine tests moved to `src/engineTest`; `2026-11-29-ios-name-code.md`, `2026-11-29-native-engine-tests.md`): it changes no parser or decoder. Of `engine/` the fuzz targets use `ResumeRecord` only (the imports of `ProtocolFuzz`), which is unchanged; they do not use `SingerEngine`, `LeaderSession` or `Admission`. The run on the 0.5.3 release commit itself. The Apple targets: Jazzer fuzzes the JVM build only.
