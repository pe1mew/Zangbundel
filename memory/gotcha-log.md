# Gotcha Log

<!-- Structured problem/solution journal. Append-only.
     Part of the self-learning loop: Capture → Surface → Promote → Retire.

     PROMOTION LIFECYCLE:
     - New entries start here (Capture phase), when the problem is found:
       a context compaction before session end loses it. Write pending
       entries before one, and ask its summary to keep the user's
       corrections verbatim (Claude Code: `PreCompact` hook, `/compact <text>`).
     - At end-of-session, review for patterns (Surface phase)
     - When an entry recurs 2-3 times, promote it to the relevant topic file
       as an "if X, then Y" pattern (Promote phase). Word it without the
       first instance's domain, or it will not fire in the next one: "a result
       correct in its own terms is read as covering the claim it is used for",
       not "tests green != prod verified". Check for an existing row first.
     - When a gotcha's root cause is fixed, mark it [RESOLVED] IN THE HEADING
       (Retire phase) — `### Title (2026-08-12) [RESOLVED]`. Curation reads
       headings and the Promoted table, not bodies, so a status written in a
       body is invisible to it — and so is a resolved entry whose heading was
       never marked, which then reads as open forever. Nothing chases you:
       marking the heading is the only thing that keeps the log's open set
       meaningful.
     - Track what you've promoted in the "Promoted" section below

     When the root cause is fixed, mark it resolved here (don't delete).

     ARCHIVE WHEN IT GROWS; STILL DON'T DELETE. Once most of what a grep
     returns is resolved, MOVE entries that are resolved AND dated before the
     current month to gotcha-log-archive.md in the memory/archive/ folder:
     - Select on the `[RESOLVED` PREFIX. Read the kept side, not only the count.
     - Never move `[OPEN]` or `[PARKED]` entries, however old.
     - The Promoted and Mechanized tables stay here.
     - End an entry at the next `##` OR `###` heading.
     - Move, never summarise: afterwards every heading is in exactly one of
       the two files and no body line is missing from both.
     - Point each file at the other by repo-root path, and point the project file's
       stuck-or-debugging row at both.

     This file is tracked in git, so its history is available: questions
     about CHANGE (when did a status move, was every entry present before a
     split present after) are answerable with `git log -p memory/gotcha-log.md`. -->

<!-- Template for new entries:

### [Short description] (YYYY-MM-DD)
**Problem**: What went wrong or was confusing.
**Root cause**: Why it happened.
**Fix**: What solved it.

     Write the lesson and the action, not the narrative of the session
     that found it — having just lived through it, you will overweight
     the detail.

     A real entry runs ~700-1,200 characters and that is fine, so long as
     the process reads headings first. ABOVE ~3,000 CHARACTERS is the signal
     worth acting on — that is a page, and a page belongs in a topic file.

     WHAT TO CUT: precision is a claim specific enough to check; verbosity is
     restatement, emphasis and narration of your own reasoning. Keep the wrong
     value and the right one, the mechanism, file and section names, how it
     was caught, and the rule as if/then. One statement per fact. Do not
     abbreviate words to save characters.

     For this project the likely first entries are spec-level: a cross-reference
     that silently went stale when a section was renumbered, a requirement ID
     cited before it was defined, two documents disagreeing on a number. Log
     them the same way — Problem, Root cause, Fix — and name the documents.
-->

### A GUI wish contradicts a MUST in the FRD (2026-10-19) [x3] [PROMOTED]
**Problem**: Three times in one session the owner described a screen in a way that a MUST requirement forbade: no library download instruction for singers (FR-LEAD-30, MUST), no singer list (FR-LEAD-40 said "chosen from the list of joined singers"), and statistics sent to the author's server (FR-GEN-08 says the app sends nothing to the developer). Each time the GUI decision was written first and the collision found afterwards, once by a follow-up session that had already started amending the FRD.
**Root cause**: The GUI document was written from the owner's description, and the FRD was consulted for citations, not for prohibitions. A MUST that forbids a design is only found when its text is read, not when its ID is cited.
**Fix**: Before writing a design decision from an owner's wish, grep the FRD for the area's requirements and read every MUST in it; when one collides, record the decision with an open question and let the owner choose between amending the FRD (withdraw or demote the requirement, version bump, dependants) and changing the design. Promoted to `memory/MEMORY.md` Recently Promoted.

### Java 8 reads PlantUML sources as cp1252 (2026-10-19)
**Problem**: The rendered title of `design/gui/singer-mode-flow.puml` showed `â€“` for an en dash; arrows and accented Dutch words would garble the same way.
**Root cause**: The PlantUML jar run on Java 8 (`java version 1.8.0_503`, the only Java on the machine) decodes source files with the platform default charset, cp1252 on Windows, not UTF-8.
**Fix**: Always render with `-charset UTF-8`. The render commands in `design/gui/README.md` and `design/ble/README.md` carry the flag; if a rendered diagram shows `â€`, the flag was dropped.

### PlantUML switch and elseif chains render side by side (2026-10-19)
**Problem**: An activity diagram with a twelve-case `switch` rendered 6616 pixels wide; the same content with an `elseif` chain was 5075 pixels wide. Both unreadable for an assessment.
**Root cause**: PlantUML lays every alternative branch horizontally; each case adds width. Independent `if … endif` blocks, one after another, stack vertically.
**Fix**: For an event loop, draw a ladder of independent `if (event?) then (yes) … endif` blocks inside `repeat`; `design/gui/singer-mode-flow.puml` is 905 × 4341 that way. Say in a comment that the events are independent, since the ladder reads as ordered.

### PNG output clipped at 4096 pixels (2026-10-19)
**Problem**: A PNG rendered at exactly 4096 pixels wide with the right part of the diagram missing; the SVG of the same source was complete (viewBox 6617 wide).
**Root cause**: PlantUML's default `PLANTUML_LIMIT_SIZE` is 4096 and it clips rather than failing.
**Fix**: Render with `java -DPLANTUML_LIMIT_SIZE=16384 -jar plantuml.jar …`, and compare the PNG dimensions with the SVG viewBox after every render; a PNG width of exactly 4096 is the symptom.

### PlantUML writes only the last -t format (2026-10-20)
**Problem**: `java -jar plantuml.jar -charset UTF-8 -tsvg -tpng seq-07-helper-code-delegate.puml` rewrote the PNG and left the SVG from the day before; the render commands in `design/ble/README.md`, `design/gui/README.md` and all eight `.puml` header comments had the same two-flag form.
**Root cause**: PlantUML keeps one output format; a second `-t` flag replaces the first instead of adding to it. Nothing warns.
**Fix**: Render each format in its own run. After a render, compare the modification times of `.svg` and `.png`, or grep the SVG for a changed label; the READMEs and header comments now say so.

### Parallel session rewrote spec files under an open edit (2026-10-19)
**Problem**: A batch of edits to `functional-requirements.md` and `song-format.md` failed with "file has been modified since read"; afterwards `git status` showed those files modified although `git diff` was empty.
**Root cause**: A follow-up session started from a proposal card worked in the same checkout at the same time, first amending and then reverting the same files. Its reverts rewrote them with LF endings in a checkout whose `core.autocrlf` expects CRLF, which git reports as modified until it next touches the files.
**Fix**: Re-read a file right before editing it when another session is linked and working in the same folder; treat an empty `git diff` with a "modified" status as a line-ending artefact; when two sessions touch one document, send the second a scope message and let it finish before editing the same file.

### local.properties with single backslashes mangles the SDK path (2026-10-22) [RESOLVED]
**Problem**: The first Gradle run failed with a Dutch Windows IOException ("De syntaxis van de bestandsnaam ... is onjuist") on `:app:compileDebugJavaWithJavac`, with no file named.
**Root cause**: `android/local.properties` is a Java properties file: `\U` and `\:` are escapes, so `C\:\Users\drasv\...` was read as `C:UsersdrasvAppDataLocalAndroidSdk`, a relative path AGP then tried to use.
**Fix**: Write `sdk.dir=C\:/Users/drasv/AppData/Local/Android/Sdk` (escaped colon, forward slashes); lint's PropertyEscape check flags the unescaped form. If a Gradle error is a bare Windows path-syntax exception, then check the properties files for backslashes first.

### lazysodium-android drags the JNA jar next to the JNA aar (2026-10-22) [RESOLVED]
**Problem**: `:app:checkDebugDuplicateClasses` failed with `com.sun.jna.*` found twice (jna aar and jna jar); and `cryptoSignVerifyDetached` refused a `Long` length.
**Root cause**: `lazysodium-android` declares a transitive dependency on the plain `jna` jar, while Android needs the `@aar` artefact with the native libraries. In the Android build of lazysodium, `cryptoSignVerifyDetached` takes an `int` message length while `cryptoSignDetached` and the box calls take `long`.
**Fix**: `implementation(libs.lazysodium.android) { exclude(group = "net.java.dev.jna", module = "jna") }` plus `implementation(libs.jna) { artifact { type = "aar" } }` in `android/platform/crypto/build.gradle.kts`; pass `message.size` without `.toLong()` to the verify call. If a native-backed library is added, then check its pom for a jar/aar double of the same module.

### Newest AndroidX requires compile SDK 37 (2026-10-22) [x2] [RESOLVED]
**Problem**: After pinning the versions lint reported as newest (core 1.19.1, lifecycle 2.11.0, navigation 2.10.2, Compose BOM 2026.09.00), `:app:checkDebugAarMetadata` failed with 32 "requires compile against version 37" issues.
**Root cause**: The aar metadata (`META-INF/com/android/build/gradle/aar-metadata.properties`, `minCompileSdk`) of those releases says 37; the machine has platforms 35 and 36 and the project's decided target is 36.
**Fix**: Downloaded the candidate aars from `dl.google.com/dl/android/maven2` and read `minCompileSdk` directly: core 1.18.0, lifecycle 2.10.0, navigation 2.9.8 and Compose BOM 2026.06.01 (Compose 1.11.4) are the newest at 36; pinned those and said so in `libs.versions.toml`. Raising `compileSdk` to 37 is a decision for the owner (RUNBOOK Decisions keep target 36). If lint's "newer version available" is followed blindly, then expect the compile-SDK ceiling to bite; check `minCompileSdk` before bumping.
**Again 2026-10-25**: lazysodium-java had been bumped to 5.2.0 the same way while nothing used it; the first test that did failed resolution because 5.2.0 targets Java 21 and the build runs on JDK 17. Pinned at 5.1.4. Generalised: a version bump taken from lint's list is untested until something compiles and runs against it; check the artefact's minimum JVM and compile SDK, and bump only what is in use.

### Verification metadata written from a warm cache misses parent and BOM poms (2026-10-22) [RESOLVED]
**Problem**: The first CI run of `android.yml` failed at configuration: "Dependency verification failed for configuration 'classpath': kotlinx-coroutines-bom-1.8.0.pom", although `./gradlew check` passed locally with the same `gradle/verification-metadata.xml`.
**Root cause**: The metadata had been written with `--write-verification-metadata sha256` after several builds had already filled `~/.gradle/caches`; Gradle recorded the artefacts it resolved in that run and silently left out three poms it only had from the cache (`kotlinx-coroutines-bom` 1.8.0 and 1.10.2, `guava-parent` 33.2.1-jre). CI starts from an empty cache, fetches them, and finds no checksum.
**Fix**: Regenerate with every dependency re-fetched and the configuration cache off: `./gradlew --no-configuration-cache --refresh-dependencies --write-verification-metadata sha256 assembleDebug check assembleRelease`; the three missing components appeared. If the metadata is regenerated after a dependency change, then always pass `--refresh-dependencies`, and read the CI run of the push rather than trusting the local pass.

### Verification metadata written on Windows lacks the Linux aapt2 jar (2026-10-22) [RESOLVED]
**Problem**: The second CI run failed in `:platform:ble:androidApis`: "One artifact failed verification: aapt2-8.13.2-14304508-linux.jar", after the pom gap had been closed.
**Root cause**: AGP resolves `com.android.tools.build:aapt2` with a classifier for the host OS; a write pass on this machine records only `-windows.jar`. The Ubuntu runner fetches `-linux.jar`, which has no entry. The same holds for any future artifact with an OS classifier.
**Fix**: Google Maven publishes `.sha256` sidecars: added the `-linux.jar` and `-osx.jar` entries by hand (origin says so) next to the Windows one in `android/gradle/verification-metadata.xml`. Write mode keeps hand-added entries, so a regeneration does not drop them, but a new AGP version brings a new aapt2 version and needs the two sidecars fetched again. If CI fails verification on an artifact whose name ends in an OS, then fetch its sidecar checksum from the repository and add it; do not loosen verification.

### A failed Python write empties the file it was rewriting (2026-10-25) [RESOLVED]
**Problem**: An edit script read `StateTest.kt`, built new text, and called `open(p, 'w').write(s)`; the write raised `UnicodeEncodeError` (a lone surrogate from a `\uD83D` escape in the Python string) and left the file with one line.
**Root cause**: `open(..., 'w')` truncates before `write` runs, so an exception during encoding loses the old content.
**Fix**: Restored from the last commit with `git show HEAD:<path> > <path>` (read-only). If an edit carries non-ASCII or escape sequences, then use the Edit tool, or encode the text to bytes first and open the file only after that succeeded.

### A size limit stated with its reason is false when computed (2026-10-25) [x6] [PROMOTED]
**Problem**: Three numbers in `design/ble-protocol.md` failed the first time code computed them: the extended frame of up to 1000 bytes in one manufacturer-data field cannot be sent (one AD structure holds 255 bytes; measured 251 on a Samsung A52); legal values make a 558-byte state body against the 440-byte MUST of 9.4; Control op 8's 432 bytes of data "so the sealed write stays within 512" make a 527-byte write.
**Root cause**: Each limit was written with its justification but the worst case was never summed: field encodings, CBOR headers, the seal overhead, the AD header. Reading the sentence makes it look checked.
**Fix**: Protocol v0.14 (247-byte frames), v0.16 (417-byte chunks), v0.17 (fit rule, largest body 405 bytes); each figure is now pinned by a unit test that builds the worst case. Promoted to `memory/MEMORY.md` Recently Promoted.
**Again after promotion, 2026-10-25**: ble-protocol 6.5 gave the join link as 60–130 characters of URL and QR version 5 or 6; the encoder makes 99 to 170 (223 with accented names), versions 6 to 9 (11). The 60–130 was the base64 part alone. Caught by the rule itself: the encoder's test asserts the computed sizes. Protocol v0.19.

**Again, 2026-10-25 (GATT)**: 9.7's DATA chunks of MTU − 6 make 514-byte notifications at MTU 517, but an attribute value is at most 512 bytes and Android cut every full chunk by 2; and the HEADER, about 40 bytes, cannot fit the 20 bytes of MTU 23 that 8.2 requires. The first showed only on the phones (6 bytes missing from a 2 kB song), the second only when a test asserted the size. Fixed: chunks capped at 509 (v0.22); the HEADER is ble-protocol Q22.

**Again, 2026-10-26 (timing, not size)**: a proposal gave the cost of a song not held ahead as about 1.3 s later by air; summing the state lead-in of 3 passes and the burst order made it about 3 s, and the proposal was corrected before approval. Same mechanism: a figure written with its reason, never summed.

### ADB on the test phones: sleeping screens and Samsung's hidden switch (2026-10-25) [RESOLVED]
**Problem**: `adb shell am start -W` hung for minutes on the Huawei; the Samsung A52 showed no ADB interface in Windows although USB debugging was on.
**Root cause**: The Huawei's screen had gone to sleep behind its lock screen, and `-W` waits for a launch that cannot complete. The Samsung (One UI 6.1) exposes debugging only after an unplug and replug, and Auto Blocker blocks commands over USB.
**Fix**: The owner unlocked both phones and set stay-awake while charging; for the Samsung: Auto Blocker off, authorisations revoked, cable replugged. If a launch over ADB hangs, then check `dumpsys power` for `mWakefulness` and the lock screen before anything else; if Windows lists a Samsung only as MTP and modem, then replug and check Auto Blocker.

### Bare section references escape the check (2026-10-25) [RESOLVED]
**Problem**: Error `0x8A` in ble-protocol 8.3 pointed at "(9.9)", a section that never existed, and `scripts/check-design.sh` passed.
**Root cause**: The check matches only references written "section N.M"; the protocol mostly cites bare numbers in parentheses.
**Fix**: Corrected by hand in protocol v0.16. A wider check is proposed in the Mechanized table. If a design document cites "(N.M)", then confirm the heading exists; the script will not.

### Git Bash rewrites paths for adb, or with MSYS_NO_PATHCONV not at all (2026-10-25) [x3]
**Problem**: `adb shell cat /sdcard/ui.xml` failed with `C:/Program Files/Git/sdcard/ui.xml`; with `MSYS_NO_PATHCONV=1` set to stop that, `adb install /c/Users/...apk` failed with "failed to stat".
**Root cause**: MSYS converts any argument that looks like a POSIX path for a Windows program: device paths get the Git root prefixed. Switching conversion off also leaves `/c/...` host paths unconverted, which adb.exe cannot open.
**Fix**: Set `MSYS_NO_PATHCONV=1` for adb commands and give host files as `C:/...` paths.
**Recurred 2026-11-06**: `adb install` of a `/c/...` APK under `MSYS_NO_PATHCONV=1`, during the package tests.
**Recurred 2026-11-28**: `uiautomator dump /sdcard/ui.xml` went to `/Files/Git/sdcard/ui.xml`, so the first text dumps came back empty; fixed in the scratchpad helper with `export MSYS_NO_PATHCONV=1`.

### Git converts CRLF in byte-exact test vectors (2026-10-25)
**Problem**: The song vector `non-canonical.cho` (BOM, CRLF, trailing spaces) was staged with its CRLFs turned into LFs (`git ls-files --eol`: `i/lf w/crlf`); committed like that it would no longer test CRLF, and the test would still pass.
**Root cause**: `core.autocrlf` is `true` on this machine and the repository had no attribute for the vectors.
**Fix**: `.gitattributes` marks `conformance/songs/*.cho` `-text`; re-stage with `git add --renormalize`, then compare the staged blob with the file (`cmp <(git show :path) path`). Any new byte-exact fixture needs the same rule.

### Python's zipfile quietly repairs attack vectors (2026-10-25)
**Problem**: Archive vectors for a backslash name and an encrypted entry, built with Python `zipfile` on Windows, looked right when read back with `zipfile`, but its reading turns `\` into `/` again, and `writestr` resets `flag_bits`, so the encrypted vector had no encryption flag.
**Root cause**: `ZipInfo` replaces `os.sep` with `/` and `_open_to_write` rewrites the flags; reading the file back through the same library hides both.
**Fix**: Check attack vectors on their raw bytes (central and local headers), not through the library that wrote them; patch flags in both headers after writing. Each vector's `.expected.json` <!-- placeholder --> carries its SHA-256 so a regenerated or converted file is caught.

### A simulation reports what its constants say (2026-10-25)
**Problem**: The first simulation scenarios gave degraded mode a median of 0.9 s over GATT; `SimulatedAir` charged 20 ms per connection, while a repair connection on the phones took 0.5–1.7 s.
**Root cause**: The simulated air's timing defaults were guesses, never compared with a measurement, so GATT looked about ten times cheaper than it is.
**Fix**: Calibrate a simulation's constants against a phone measurement before reporting from it (600 ms per connection from D-05 run 17), name the calibration in the result file, and rerun. Treat a scenario that beats the phones as a calibration question first.

### Shell heredocs with mixed quotes fail before anything runs (2026-10-25) [x7] [PROMOTED]
**Problem**: Inline Python and Kotlin edits passed through `bash -c` with `<<'EOF'` heredocs stopped with "unexpected EOF while looking for matching `''"; three times in one session. Nothing ran, so no file was half-written, but the edits had to be redone. 2026-10-26: once more as a parse error, and once silently: backticks inside a double-quoted `python -c "…"` ran as command substitution, so a word vanished from a Kotlin comment while the edit reported success.
**Root cause**: The tool's command quoting does not survive a long heredoc with nested single quotes, backticks and backslashes.
**Fix**: Write such scripts to a file in the scratchpad with the Write tool and run the file (`python3 -I <path>`); keep inline heredocs for short text without quotes. Promoted to `memory/MEMORY.md` Recently Promoted on 2026-10-26.
**Again after promotion, 2026-10-26 (twice)**: a long `python - <<'EOF'` edit of `SingerScreen.kt` stopped with the same parse error; and `sed` swallowed the backslash of `\uFE0E`, writing `"☀FE0E"` into Kotlin, valid code that would have shown the letters; a `grep` after the edit caught it. The promotion did not take because `memory/MEMORY.md` is read only on the "picking up" row; on 2026-10-26 the rule was also put in Claude Code's auto-loaded user memory.

### JVM test names cannot carry ':', ';' or '.' (2026-10-25) [x4]
**Problem**: A Kotlin test named with a colon ("as the A52's: the extended singer ...") failed to compile with "Name contains illegal characters"; an earlier session hit the same with `;`.
**Root cause**: Backtick names become JVM method names, which forbid `.`, `;`, `[`, `/`, `<`, `>`, `:` and a few others.
**Fix**: Use commas or "and" in test names; a middle dot `·` passes.
**Again 2026-10-26**, the day after logging it (`LibraryRepositoryTest`): a list after a colon reads naturally in a test name, so the habit wins; one more recurrence and this goes to the memory index.
**Again 2026-10-26** with a `.` in a protocol test name. Fourth time: promoted with the heredoc rule to the auto-loaded user memory.

**Kotlin/Native adds ',' and '(' ')' (2026-11-29)**: a test in `src/commonTest` of a multiplatform module also compiles for iOS and macOS, where a comma or parentheses in a backtick name is "Name contains illegal characters". 30 names in `core/protocol` changed when twelve test classes moved there (a comma became " -"). In `src/commonTest`, use a dash or "and".

### Tapping a remembered coordinate after the screen changed (2026-10-25) [x6] [PROMOTED]
**Problem**: After a button was added to the two-phone test, a tap meant for *Stoppen* on the S23 hit the new *Extended set onderzoeken* and started a probe that advertised for a minute.
**Root cause**: The tap reused coordinates read before the layout changed.
**Fix**: Find every control by its text in a fresh `uiautomator dump` immediately before tapping (the `tap <label>` helper of the later runs); check the log afterwards for what actually started.
**Again 2026-10-26, twice**: a tap meant for the orange ended bar missed after the layout changed (bounds from `uiautomator` fixed it); and on the Huawei a coordinate copied from the S23 landed in the status bar, because the two phones' bars differ in height. 
**Again 2026-11-28, twice**: after Back had left the app, a tap at the old *Kampvuur leiden* spot opened Google search on the S9's home screen; and a tab position read from the Play build opened *Radiocheck* in the debug build, whose home screen has one more row. Also: a Compose `uiautomator dump` lists a closed drawer's contents, so check open or shut with a screenshot.The text-lookup helper has its own trap for transient UI: `uiautomator dump` takes 2–4 s on the Huawei, longer than a toolbar that hides after 3 s, so tap such UI by coordinates read from a screenshot of that phone, taken right after opening it.
**Again 2026-12-11, in a browser**: App Store Connect's export compliance dialog grew after an answer and a *Save* clicked at its old place missed (entry of 2026-12-11).

### A local value named like a receiver property shadows it in Compose lambdas (2026-10-26)
**Problem**: Inside `pointerInput { detectTapGestures { … size.height … } }` the compiler reported "Function invocation 'height(...)' expected": `size` resolved to the screen's own `val size = LYRIC_SIZES_SP[…]` (an `Int`), not to `PointerInputScope.size`.
**Root cause**: In Kotlin a local variable wins over an implicit receiver's member of the same name.
**Fix**: Do not name locals `size`, `density`, `constraints` or other receiver members in a composable that opens scoped lambdas; renamed to `textSize`.

### AnimatedVisibility inside a Column picks the ColumnScope overload (2026-10-26)
**Problem**: An `AnimatedVisibility` for the leader's drawer, written inside a `Column`, would not compile with the enter and exit transitions given.
**Root cause**: Within `ColumnScope` the call resolves to `ColumnScope.AnimatedVisibility`, an extension with its own expectations, not the general one.
**Fix**: Move the animated part into its own composable (`DrawerSlot`), outside the scope. Related: an import clean-up that removed `getValue` / `setValue` broke every `by remember` delegate; prune imports with the compiler, not by eye.

### A LaunchedEffect keyed on app state runs again after a rotation (2026-10-27)
**Problem**: With no campfire running, turning the phone sent the app home from the songbook's reading view, settings and the library. No crash; the activity was made anew at home.
**Root cause**: `LaunchedEffect(mode::class)` in `ZangbundelApp` navigates to the screen the gathering's mode asks for. When the activity is recreated the effect starts again with the same key; for the idle mode its target is home, so it popped the restored back stack. Rotation tests on the leader's and singer's pages passed because there the target was the current screen.
**Fix**: Act only on a real change: remember the mode last followed with `rememberSaveable` and return when it is unchanged. Any effect that navigates or acts once per change needs the same guard; test a rotation on a screen the effect does not own.

### R8 older than Kotlin floods the release build with metadata warnings (2026-10-27)
**Problem**: `bundleRelease` printed about 150 times *An error occurred when parsing kotlin metadata*; the build still succeeded.
**Root cause**: AGP bundles its own R8; AGP 8.13.2 brings R8 8.13, and Kotlin 2.4 needs R8 9.1.29 or newer (developer.android.com/build/kotlin-support). Debug builds never run R8, so only the release path shows it.
**Fix**: pin a newer R8 on the root build script's classpath (`buildscript { dependencies { classpath(libs.r8) } }`) and regenerate the verification metadata. When Kotlin is bumped, check that table first. Related: once `keystore.properties` exists the `fieldtest` build is signed with the upload key and cannot update a debug-signed copy; uninstalling it loses its data.

### A task action that reads a build-script property breaks the configuration cache (2026-10-27)
**Problem**: `./gradlew bundleRelease` failed: *cannot serialize Gradle script object references*. Nothing else used that guard, so it surfaced only when the owner first built a bundle.
**Root cause**: the `doFirst` of the bundle guard read `hasKeystore`, a top-level `val` of `app/build.gradle.kts`; a top-level script value is a member of the script object, so the action captured the whole script.
**Fix**: decide at configuration time (`if (!hasKeystore) doFirst { throw … }`), so the action captures only a string. Any `doFirst`/`doLast` in a `.kts` file must not read script-level values; copy them into a local first, or decide outside the action.

### Play generates an app signing key when the app is created (2026-10-27)
**Problem**: at the first upload Play no longer offered the choice of app signing key; the app-signing page already showed a key *In gebruik* that was not the owner's.
**Root cause**: new Play apps get a Google-generated signing key at creation; the settings moved from *App-integriteit* to *Beveiligd met Play*. `java` on the owner's PATH is Java 8, and PEPK needs 11+.
**Fix**: before any upload, *Beveiligd met Play* → *Play Store-beveiliging* → app signing → *Sleutel wijzigen* → *via Java-keystore*; run PEPK with JDK 17 by full path; verify the fingerprint in the page's Digital Asset Links JSON before uploading a bundle. Details in RUNBOOK Step 6.

### GitHub Pages drops `.well-known` without a root `.nojekyll` (2026-10-27)
**Problem**: `pe1mew.github.io/.well-known/assetlinks.json` <!-- placeholder --> stayed 404 after the repository was pushed; the Pages API said `errored`.
**Root cause**: `.nojekyll` had been created inside `.well-known/`, so Jekyll still ran and skipped the dot-folder. The `errored` status came from builds cancelled by quick successive commits, not from the content.
**Fix**: an empty `.nojekyll` at the repository root; check with `curl -D -` (200, `application/json`) and Google's `assetlinks:check`, then `pm verify-app-links --re-verify` on the phones instead of a reinstall.

### One scan callback: a late `stopScan()` ends someone else's scan (2026-10-27)
**Problem**: 60 s after a leader ended, the home screen showed *Zoeken naar kampvuren…* but found nothing; `dumpsys bluetooth_manager` showed the app's scan stopped 4 s after it started.
**Root cause**: `AndroidTransport` has one `ScanCallback`, so `stopScan()` stops whatever scan is running. The leader's listening loop stopped the scan in its `finally` when the session was cancelled, after `LeaderSession.end()`'s 60 s linger, by which time the home screen had started its own.
**Fix**: stop a loop that scans when its owner ends, not when the session's scope dies; stop the scan in a `finally` only if that loop's own scan is running. Check scan ownership with `dumpsys bluetooth_manager` (per package: *Last 5 scans*, *Ongoing*), not with the screen.

### A PC build differs from CI's only in `lib/*.so` (2026-10-27)
**Problem**: the unsigned release APK of one commit was 240 KB smaller on the owner's PC than on CI; G-07 had passed comparing two builds on the same PC.
**Root cause**: the Android Gradle Plugin strips prebuilt native libraries only when an NDK is installed; the PC has one, CI and F-Droid's build server need not.
**Fix**: `jniLibs.keepDebugSymbols += "**/*.so"`; compare a build with CI's artifact (`gh run download … -n app-release-unsigned`), not with another build on the same machine. Sign for F-Droid with apksigner 34 and `--v1-signing-enabled false`; 36 re-aligns entries.

### F-Droid's container: no JDK 17, skipped sudo, a failed build that exits 0 (2026-10-28)
**Problem**: `fdroid build` failed on `jvmToolchain(17)`; the recipe's `sudo:` lines did nothing; a failed build still returned 0; fdroiddata cloned on Windows broke `readmeta`.
**Root cause**: the buildserver image is Debian 13 (JDK 21 only); fdroid runs `sudo:` only with `--on-server`; it reports failure in its output; Windows Git writes symlinks as text files.
**Fix**: JDK 17 from Debian 12 (`-t bookworm`) in the recipe, `fdroid build --on-server --no-tarball`, grep the output for *build failed*, clone fdroiddata inside the container. All in `scripts/fdroid-container-test.sh`.

### An edit script emptied changelog.md, which was then staged (2026-10-28)
**Problem**: a failed replacement left `changelog.md` with 0 bytes, and the next `git add` staged the deletion of all 304 lines.
**Root cause**: the helper wrote with `open(p, "w").write(fn(t))`: `open(…, "w")` truncates the file before `fn(t)` runs, so an exception in `fn` leaves it empty.
**Fix**: compute first, write after (`new = fn(t)`, then open and write); check `git diff --cached --stat` before staging a file an edit script touched. Restore an emptied tracked file with `git restore <file>` (the owner's step).

### A resource folder added to the release brings every file in it (2026-11-03)
**Problem**: adding `src/debug/res` to the review release failed lint with ExtraTranslation: the German `strings_radiocheck.xml` <!-- placeholder --> came along, and the release has no radiocheck base strings.
**Root cause**: a source set is all or nothing; `src/debug/res` held more than the language under review.
**Fix**: a folder of its own for the languages under review (`src/review/res`), holding nothing else; debug includes it, the release only with `-PreviewVersionCode`.

### An escaped star in a Markdown table cell reaches the script that reads it (2026-11-03)
**Problem**: `check-translation.py` warned that the glossary's *Leiter\*in* was missing from the German strings, which contain *Leiter*in*.
**Root cause**: the glossary is Markdown, where `*` is escaped as `\*`; the script compared the raw cell.
**Fix**: strip the backslash (and compare without the star) when reading a glossary cell.

### R8 renames resource files in the release APK (2026-11-03)
**Problem**: `res/xml/locales_config.xml` <!-- placeholder --> was not in the release APK; aapt2 showed `res/Br.xml` <!-- placeholder --> and similar instead.
**Root cause**: resource shrinking with name obfuscation shortens file paths in release builds.
**Fix**: find a resource by id, not path: `aapt2 dump resources` gives the id and file of `xml/locales_config`, then `aapt2 dump xmltree --file <that file>`.

### `gh issue close --comment` posts nothing on a closed issue (2026-11-03)
**Problem**: the solution comments for #1 to #4 did not appear, with no error worth noticing.
**Root cause**: the owner's commit with "fixes #1 to #4" had closed them on push; `gh issue close` on a closed issue stops before commenting.
**Fix**: check `gh issue list --state all` first; on a closed issue use `gh issue comment`.

### A runbook command relies on a variable set in an earlier block (2026-11-03) [x2] [PROMOTED]
**Problem**: the owner's apksigner command failed: `'\build-tools\34.0.0\apksigner.bat' is not recognized`.
**Root cause**: `$env:ANDROID_HOME` was set only in the build block; the owner signed in a new PowerShell window, where it is empty.
**Fix**: each runbook command block sets what it uses (FDROID-RUNBOOK Step 6 now does); give the owner full paths.
**Recurred 2026-11-06**, twice in one release: the verify block, which still used `$env:ANDROID_HOME` unset, failed in a new window; then `gh release create` with a relative APK path ran in the repository folder ("no matches found"), and the owner reported "done" for a release that did not exist. Each command given to the owner now uses absolute paths and sets its own variables, and FDROID-RUNBOOK Step 6's verify and release blocks do too. After the owner reports an outward step done, check it (`gh release view`) before going on.

### `\u` escapes in an edit became invisible characters in Kotlin source (2026-11-06)
**Problem**: bidi control characters (U+202A to U+202E, U+2066 to U+2069) meant to be written as `\u` escapes in `PickedFile.kt` and `LibraryScreen.kt` ended up in the file as the raw, invisible characters.
**Root cause**: the escapes were decoded on the way into the file, so the source held what it was meant to name.
**Fix**: name such characters by code point in code (a `plain()` helper with integer ranges), never as literals or escapes in the edit text; check with `LC_ALL=C.UTF-8 grep -P '[\x{202A}-\x{202E}\x{2066}-\x{2069}]'`.

### A hardware Enter in a Compose text field moves focus to the next control (2026-11-06)
**Problem**: Enter on a keyboard in the name field of Settings opened the language menu below it.
**Root cause**: `imeAction = Done` covers the soft keyboard only; a hardware Enter is a key event, and the default handling moved focus and clicked.
**Fix**: `onPreviewKeyEvent` on the field: on `Key.Enter` or `Key.NumPadEnter`, finish on key-up and consume both events.

### A glossary term found inside a longer phrase passes the translation check (2026-11-06)
**Problem**: the glossary term *signed* matched *Signed in*, so `check-translation.py` reported it present where the term itself was missing.
**Root cause**: the check looks for the term as a substring.
**Fix**: glossary terms long enough to be unique (*signed by*, *not signed*); if a term is a common word, give it in the phrase the app uses.

### An unreadable `content:` URI throws instead of returning nothing (2026-11-06)
**Problem**: importing from a URI the app had no grant for crashed with a `SecurityException`.
**Root cause**: `ContentResolver.openInputStream` throws `SecurityException` (and `FileNotFoundException`) for URIs from other apps; `readPicked` caught neither.
**Fix**: catch every exception around the read and refuse the import with A001. Treat each URI from another app as untrusted (SP-37).

### A Jazzer finding is saved in the module root, not under `src/fuzz/resources` (2026-11-12) [RESOLVED]
**Problem**: after `fuzz.sh` reported a finding, the input was `android/core/songformat/crash-<sha1>`, untracked, and the regression replay in `check` did not run it.
**Root cause**: Jazzer writes `crash-*` to the Gradle task's working directory. Test plan 3.4 and the `fuzz.sh` header say it lands under `src/fuzz/resources/…Inputs/<target>/`, which is where the replay looks.
**Fix**: after a finding, `git status` the module; move `crash-*` to `src/fuzz/resources/nl/pe1mew/zangbundel/core/<module>/<Class>Inputs/<target>/`, then check that the replay fails before the fix. `.gitattributes` keeps those files `-text`. Resolved 2026-11-15: `fuzz.sh` moves it (test plan v0.22).

### A bounds check written as a sum overflows on 64-bit offsets (2026-11-12)
**Problem**: a 96-byte crafted ZIP passed `offset + size > zip.size` and the reader indexed byte 2^31 - 1 (SP-42).
**Root cause**: ZIP64 fields are u64 up to 2^63 - 1, read into `Long`; the sum wraps to a negative number, and the check passes.
**Fix**: compare by subtraction once each side is known non-negative: `offset < 0 || size < 0 || offset > n || size > n - offset`. Apply it to every length read from untrusted bytes.

### Commands for the owner were missing, then unseen, so "done" was reported for steps that never ran (2026-11-15) [x2]
**Problem**: for the tag and the wiki push, one reply said "they're yours" with no commands; the owner answered "Both pushed", and nothing was on GitHub. The next reply had the commands in the text before a question box, and the owner asked "what commands?".
**Root cause**: the app's next-step box ends the turn and the owner reads the box; the text before it was not read. The first reply simply left the commands out.
**Fix**: put commands the owner must run in the closing message, after a `wrap_up` without a question, or with the ask saying only "run the commands below". After "done", check the remote (`git ls-remote`, `gh release view`) before going on, as the promoted owner-command row says.
**Again 2026-11-28**: the 0.5.2 handover said "tag `v0.5.2` on the commit" with no command; the owner reported "tag v0.5.2 is pushed" and there was none, locally or on GitHub. The `ls-remote` check caught it. Every step handed to the owner gets its command, with the commit hash, even when it is "only" a tag.

### A PowerShell command for the owner, run in Git Bash and then in Command Prompt (2026-11-28) [x2]
**Problem**: the apksigner signing command (`$env:…; & "…\apksigner.bat" …`) failed twice: "syntax error near unexpected token `&'" in Git Bash (MINGW64), then "De syntaxis van de bestandsnaam … is onjuist" in `cmd.exe`.
**Root cause**: the command was PowerShell, but the fenced block was labelled `bash`, and the owner pastes into whichever terminal is open. The promoted owner-command rule (full paths, variables set in the same line) holds within one shell, not across shells.
**Fix**: for the owner, write commands with full paths and no variables, label the fence with the shell they need (`cmd`, `powershell`, `bash`), and say in the text which window to paste into. The form that worked: `"C:\…\apksigner.bat" sign --ks "C:\…\zangbundel-appsigning.jks" … --out "C:\…\zangbundel-<v>.apk" "C:\…\app-release-unsigned.apk"` in Command Prompt. FDROID-RUNBOOK Step 6 still has the PowerShell form. **Again 2026-11-30:** a commit command with a PowerShell here-string (`@'…'@`), written by a side session, was pasted into Git Bash; nothing was committed. A one-line `git commit -m "…"` works in Git Bash and PowerShell alike.

### A GATT connection that connects but never answers: callbacks tagged with another address (2026-11-28)
**Problem**: 3 of 15 leave notices from the Huawei never reached the S9; each connection succeeded (status 0), then the MTU and discovery waits ran out and nothing was written.
**Root cause**: the Huawei's stack (Android 10) sometimes reports the MTU and discovery answers for another address of the leader, often the one of the previous connection (the S9 takes a new random address after each connection); `BluetoothGatt` drops callbacks whose address is not its device's, so the app never sees them. A release build logs nothing of the app (`Log.d` is stripped), so only the debug build showed `singer leave sent=false ms=10013`.
**Fix**: diagnose with the debug build and Android's own `BluetoothGatt` lines (connect address versus `onConfigureMTU` / `onSearchComplete` address; the scratchpad `conns.py` <!-- placeholder --> compares them per connection). Shorter MTU and discovery waits (`38912b2`) let a retry fit; retrying the same stale address still fails, a fresh address from a scan is the open step.

### A second campfire shows no songs on any phone (2026-11-29) [RESOLVED]
**Problem**: the S9 led, songs arrived; after ending and starting again, no singer received anything (XR, S23, Huawei), and `dumpsys bluetooth_manager` showed one Zangbundel advertiser instead of four.
**Root cause**: `Gathering.end` returns to Idle at once while the old `LeaderSession` lingers 60 s (`END_LINGER_MS`) and then calls `transport.stopAdvertising()`, `stopServer()` and `GatheringService.stop`; a campfire started inside that minute shares the transport and loses its sets, server and service.
**Fix**: in the source since 2026-11-29 (`EndTail`, `LeaderSession.end` stops when cancelled; `EndLingerTest`, `EndTailTest`; seen holding on the S9 with a debug build), not in 0.5.2. Workaround for 0.5.2: wait a minute after *Afsluiten* or close the app. When testing with adb, count the advertisers before blaming the singer: `adb shell dumpsys bluetooth_manager | grep -c 'AdvertiserInfo.*zangbundel'` should be 4 on the S9.

### The iPhone app stops with ConcurrentModificationException where Android runs fine (2026-11-29) [RESOLVED]
**Problem**: the iOS singer ended with `The backing map has been modified after this entry was obtained` when it joined a campfire that was already singing.
**Root cause**: shared code kept `map.entries.toList()`, cleared the map and then read the entries. A JVM `LinkedHashMap` entry outlives the clear; a Kotlin/Native `HashMap` entry checks the map and throws.
**Fix**: copy out what is needed before changing the map (`map.map { (k, v) -> k to v }`). The JVM tests cannot show this; a native run does, and since the same day the engine tests in `core/protocol/src/engineTest` run natively (`:core:protocol:macosArm64Test`), where a stopped engine shows as a singer that misses a push. When shared code touches a map while holding its entries, keys or an iterator, assume the iPhone is stricter.

### An iOS app's last words are never said: SwiftUI drops the model before "will terminate" (2026-11-29) [RESOLVED]
**Problem**: a leave notice sent on `UIApplication.willTerminateNotification` never ran when the app was swiped away.
**Root cause**: at a swipe iOS disconnects the scene 8 ms before it posts "will terminate", and SwiftUI releases a view's `@StateObject` at the disconnect; an observer with `[weak self]`, or `.onReceive` on a view, finds nothing left.
**Fix**: register the observer on the model and capture it strongly. To see what iOS really sends, start the app from the Mac with `devicectl … launch --console` and print each lifecycle notification with its time; an app opened by hand has no console. Also: the S9's singer count rises by one for every start from the Mac, because `--terminate-existing` kills the old copy and a killed app stays counted (ble-protocol 10.9).

### The Windows PC's release APK is signed, so its hash never matches CI's (2026-11-29)
**Problem**: asked for the SHA-256 of `app-release-unsigned.apk` after `./gradlew assembleRelease` on the Windows PC; the file did not exist, only `app-release.apk`, 4 096 bytes larger.
**Root cause**: this PC has `android/keystore.properties`, so the release build is signed with the upload key (APK signing block before the central directory; no v1 files at min SDK 26).
**Fix**: take the signing block out and fix the central-directory offset in the EOCD: the scratchpad's `strip_sigblock.py` <!-- placeholder --> (Python, standard library only) did it, and the result was byte for byte CI's unsigned APK. For G-07 itself use a fresh clone without `keystore.properties`, as before.

### A state machine acts on an event in one state only, and another path leaves that state (2026-11-30) [RESOLVED]
**Problem**: after a wrong join code the singer's page stayed empty although the right code was typed; the log had no registration after it.
**Root cause**: `SingerMachine` handled `CodeEntered` only in REGISTERING, while ten seconds of silence and a beacon move a refused singer to LISTENING. The one test of a wrong code never left REGISTERING.
**Fix**: act on the user's event whenever its purpose still holds (in the gathering, not registered), not in one state. When a phone's log lacks a line that should be there, look for the guard that swallowed the event, and write the test that walks the other path first.

### After Bluetooth is switched off and on, a scan does not come back by itself (2026-11-30) [x2] [RESOLVED]
**Problem**: a singer stayed on "opnieuw verbinden…" for good after Bluetooth on the phone was off for a quarter of a minute.
**Root cause**: Android stops every app's scans when the adapter goes off (`stopAllScan` in the log) and starts none when it returns; nothing tells the app except `BluetoothAdapter.ACTION_STATE_CHANGED`.
**Fix**: remember the wanted scan and start it again on state on (`AndroidTransport`). The same holds for advertising sets and the GATT server, which are not yet restarted. From the shell an S9 on Android 10 refuses `svc bluetooth disable`: switch by hand. **Again 2026-12-02, the leader's side:** a leading S9 showed a running campfire and sent nothing after Bluetooth off and on; fixed by reopening the server, the beacon and the data sets on state on (0.5.6). Seen in the leader's rate line (`confirmed/s per set=[0,0, …]`) and in `dumpsys bluetooth_manager` (the app's `AdvertiserInfo` rows), which also works for a release build.

### A bounded queue fed with everything loses the few things that matter (2026-11-30) [RESOLVED]
**Problem**: a singer accepted a few minutes after a wrong join code saw "Wachten op het eerste lied…" although songs had arrived while it was refused.
**Root cause**: the gate (`Admission`, cap 64) was offered every engine event, and the engine reports each frame heard, several a second; the documents were the oldest items and went first. The phone test that passed had the right code within a minute.
**Fix**: hold only what the page uses (`SingerEngine.Event.forThePage`). A count in the debug log at acceptance (`held=64 songs=1`) showed it at once: when something is silently missing, log how many there were. And test a wait with a realistic length, not the shortest one that passes.

### `gh pr create --fill` fails for a branch this checkout never fetched (2026-11-30)
**Problem**: on the Windows PC, `gh pr create --base main --head ios-name-code --fill` stopped with *ambiguous argument 'origin/main...ios-name-code'*.
**Root cause**: `--fill` computes the title and body from the local refs; the branch was pushed from the Mac and never fetched here.
**Fix**: give `--title` and `--body` (read the commit message with `gh api repos/<owner>/<repo>/commits/<sha> --jq .commit.message`), or fetch the branch first.

### A phone test planned for the phone that does not run the changed code (2026-11-30) [x2]
**Problem**: to try the join-code gate after the Android app took the shared `Admission`, the plan was the S9 leading and the iPhone singing; the gate runs in the singer, so that run would have shown nothing about the change.
**Root cause**: the plan was copied from the day before, when the iPhone's gate was the thing under test.
**Fix**: before asking for phones, name the phone that runs the changed code and its role in the run. Caught before the run, after the owner had already unlocked both phones. **Again 2026-12-04, the other way round:** thirty rounds of a singer-side change were run against a leading S23, on which the fault (a lost leave) does not occur; it occurs against the S9, which takes a new address after each connection. Before a run, ask on which phone in which role the fault was seen, and start there.

### A status read from a proxy: "verbonden" is not "accepted", `delay=0` is not "no pause" (2026-11-30) [PROMOTED]
**Problem**: reported that a right join code "got the S9 in" because the page said *verbonden*, and that a repair was retried "without a pause" because the log said `delay=0`. Both were wrong and had to be taken back.
**Root cause**: *verbonden* is set from the machine hearing the beacon, not from the leader's answer; `delay=0` is the delay after the wait, not the wait. Neither was the thing claimed.
**Fix**: put the thing itself in the log (`singer Joined result=<code>`, `singer admitted held=<n> songs=<n>`) and read that; read the code before naming a cause. The page still says *verbonden* for a refused singer that hears the leader: the app's wording, open.

### A background watcher that found nothing still printed a result (2026-11-30)
**Problem**: a background command waited for CI's run on a commit and then printed an APK hash; the run was never found, and the hash came from a file of an earlier download in the same scratch folder.
**Root cause**: `gh run list --commit <short sha>` returned nothing, the script went on with an empty run id, and a `*.apk` glob in a reused folder matched an old file.
**Fix**: give `--commit` the full SHA or look the run up by its id; stop a script when its lookup is empty; download into a new folder per run. Noticed because the hash was one already seen, before it was reported as CI's.

### A fix that acts on a field from the air opened a way to forge it (2026-12-02)
**Problem**: a list fix removed a campfire at the first beacon that said "ended"; the review showed that one forged beacon would hide a running campfire, and that a singer was already ended by one such beacon.
**Root cause**: the beacon is the one unsigned thing on the air, and the change was designed and built before the assessment entry that CLAUDE.md asks for when received bytes are acted on.
**Fix**: before acting on a received field, ask who can send it; write the assessment entry first (SP-51 came after the code). For an unsigned hint: require it for a time with nothing contradicting it (1 s, `GatheringList`), or use it only to fetch what is signed (ble-protocol 10.11).

### A restore that reads what is alive loses what was wanted (2026-12-02)
**Problem**: the first restore of a leader's radio set `beaconSet = null` before starting the new one; one failed start and no later restore brought the beacon back. Each retry also tore down what the try before had opened.
**Root cause**: the handles served as the record of what the leader had asked for.
**Fix**: keep the wanted state apart from the live handles (`lastBeacon`, `wantedLegacy`, `wantedExtended`, `serverHandler`); let go of everything once, then fill only what is missing; one restore at a time, and none for something stopped since (an epoch).

### A clean-up added to a stop path fired a callback that started things again (2026-12-02)
**Problem**: a stopping GATT server now reports its last clients as gone; that could flip the leader out of "busy", which sent a new beacon after the campfire had been stopped.
**Root cause**: the stop path called into a handler that outlives it and still reacts.
**Fix**: a `stopped` flag checked by everything that reaches the radio (`LeaderSession`); stop a set whose start was cancelled half way. When a stop path gains a callback, read what every listener of it does.

### "It refuses every write" is not "it cannot be fetched" (2026-12-02) [PROMOTED]
**Problem**: a proposal said a singer could not fetch the final state from an ended leader, and proposed a leader change; the review showed the state can be read.
**Root cause**: `onWrite` refuses once ended, and the conclusion was drawn without reading `onRead`.
**Fix**: before writing that something is impossible, read the other paths to it (reads next to writes, broadcast next to connection). A negative needs the command or the lines that would have shown the opposite.

### A result seen with an earlier build was reported for the final one (2026-12-03) [x2] [PROMOTED]
**Problem**: the release record credited the released rule with a phone result (the leader's note dropping an ended campfire) that was seen with the first build of that day; and its "known and not fixed" list carried over two of the four items of the release before.
**Root cause**: the summary was written from memory of the day, not from the records; a rework after a review changed the code between runs.
**Fix**: a result names its build; after a rework say what was run again and what rests on tests. Copy a carried-over list whole and strike what was fixed. **Again 2026-12-04, the day it was promoted:** "the listening works every time" (it found a new address in 4 of 8 retries), "28 of 30" (27), "the S9 answered whenever a request reached it" (its log shows requests, not answers), and "each row checked against the code" for two rows carried over unread. All found by the reviews, none before the owner had been told. Write the count next to the claim before saying it.

### The iPhone on its list: it locks itself, and a console has no clock (2026-12-03)
**Problem**: a list test on the iPhone XR found nothing, then could not be timed.
**Root cause**: outside a campfire the app does not keep the screen on; the phone locked 30 s after launch and iOS stopped the scan. The `devicectl … --console` lines carry no time. The device line of the XR starts with the name "iPhone" and an identifier of 8 and 16 hex digits, so a search for "iPhone XR" or for a UUID picks a simulator or nothing.
**Fix**: ask the owner to keep the screen awake; stamp the console at capture (`… | perl -MTime::HiRes=time -MPOSIX=strftime -ne …`, as in `design/test-results/2026-12-03-ios-end-and-list.md`); find the phone by `iPhone11,8` and keep its identifier in `ios/build/`, never in a tracked file. With `-singer auto` and no `-code`, a campfire with a join code is listed and not joined. **Observation, open:** after returning to the front the list took 15.5 s to show a campfire on the air, once.

### After a small edit, tests no longer find a class of another module (2026-12-04)
**Problem**: `:core:protocol:compileTestKotlinJvm` failed with 95 "Unresolved reference 'SimulatedTransport'" after a nested class was added to `Transport.kt`; nothing in the tests or in `core/testing` had changed.
**Root cause**: an incremental compile of `core/testing` had dropped the classes of `SimulatedTransport.kt` from its output and its jar (`FakeClock.class` was there, the thirteen `Simulated*` classes were not), and reported the task up to date.
**Fix**: `./gradlew :core:testing:compileKotlin --rerun-tasks`. When many unresolved references name one class of another module and its source is intact, look in that module's `build/classes` before reading the errors one by one.

### Counts from two phones in one table did not add up (2026-12-04)
**Problem**: a table of what became of 46 connection attempts summed to 47 and was told to the owner as it stood.
**Root cause**: connections counted on the leader were mixed with attempts counted on the singer, and they are not one to one: six attempts were reported connected on a link the leader had not seen close.
**Fix**: count on one phone, add the rows up before writing them down, and give the other phone as a cross-check under the table (`design/test-results/2026-12-04-lost-leave-huawei.md`).

### A question the owner had decided was called open (2026-12-04)
**Problem**: a record, the changelog and the memory index called an expiry for silent singers "a design question for the owner"; it was decided on 2026-10-26 and stands in ble-protocol 10.9.
**Root cause**: the conclusion was written from the day's findings without looking for an earlier decision.
**Fix**: before writing that something is open or for the owner to decide, search `design/proposals/`, the spec's section on it and the change history for the word (`grep -rn -i expiry design/`).

### A filter in the pipe lost the lines it was there for (2026-12-04)
**Problem**: a capture of a phone's log kept the connection lines and none of the MTU lines, so every connection looked unanswered.
**Root cause**: `adb logcat -v time | grep 'Tag: text'`; with `-v time` the line reads `D/Tag( pid): text`, and the pattern matched one of two kinds by luck.
**Fix**: capture whole (`adb logcat -d -v time > file`, with `-G 16M` before a long run) and filter the file; a count of zero for something expected is a reason to look at one raw line. Android writes `BluetoothGattServer: onServerConnectionState` and `onMtuChanged` for every app, so a leader's side can be read from a release build.

### A debug app from the other machine cannot be replaced (2026-12-04)
**Problem**: `adb install -r` of the Mac's debug build on the Huawei failed with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`.
**Root cause**: the installed debug app was built on the Windows PC, and each machine has its own debug key.
**Fix**: uninstall the debug app first, which deletes its data on that phone: ask the owner, and name which app. The Play install is another package and is not touched.

### An unquoted glob ends a zsh command before it runs (2026-12-04) [x4]
**Problem**: `grep -rn pattern dir --include=*.kt`, `ls dir/*Test*` and the like stopped with `(eval):1: no matches found`, four times in one day, sometimes after the first half of the line had run.
**Root cause**: the shell here is zsh, which treats a pattern that matches nothing as an error instead of passing it on.
**Fix**: quote every pattern meant for the program (`--include='*.kt'`), and do not let a listing that may be empty stand in the middle of a line whose rest matters.

### An SVG rendered on the Mac comes out black (2026-12-04)
**Problem**: Exporting the app icon's SVG to PNG: `qlmanage -t` wrote no file, AppKit's `NSImage` drew black, a command-line `WKWebView` snapshot was black even for a trivial SVG, and flattening the alpha with AppKit was black too.
**Root cause**: Not found; the off-screen AppKit and WebKit paths did not draw for a command-line process on this Mac.
**Fix**: Serve a page from a local Python server on 127.0.0.1, load it in the built-in browser pane, draw the SVG on a canvas and POST `canvas.toBlob()` back to the server; drop the alpha with a pure-Python PNG rewrite. For an Android vector drawable, convert its paths to SVG first. Check the PNG by eye (`sips -Z 300`, then Read) before using it.

### SwiftUI scroll ids made from positions move when rows are inserted above (2026-12-04)
**Problem**: The iPhone's setlist page did not stay on the current song: ids from list positions named another song once an earlier song was placed above; setting `scrollPosition(id:)` before the rows were laid out scrolled nowhere; a rotation lost the line at the top.
**Root cause**: Position-based ids are not identities; the scroll-position binding is only read once the target exists; on a size change the scroll view keeps an offset, not a row.
**Fix**: Ids from the content (library, song and hash); scroll explicitly with a `ScrollViewProxy` after the update (`DispatchQueue.main.async`); remember the row last sent to and scroll back to it when rows are added above or the page's size changes. Seen on the XR after each fix.

### A debug change judged on a phone running the release app (2026-12-04)
**Problem**: The centred strip looked left-aligned on the S9, and a cause was written into a code comment ("a Row with a weighted name does not centre"); the owner asked "is the debug running on S9?": it was the Play release 0.5.7 in front, not the debug build.
**Root cause**: The debug and release apps sit side by side (`.debug` suffix); installing the debug build does not bring it to the front, and a screenshot does not show which package is drawn.
**Fix**: Before judging a change on a phone, read the foreground package (`adb shell dumpsys activity activities | grep mResumedActivity`) or start the debug package yourself (`monkey -p nl.pe1mew.zangbundel.app.debug`). Write a cause only once it is shown; the comment was taken back.

### An iOS-only string committed without the translation check fails CI (2026-12-07)
**Problem**: CI failed after the D-94 commit: an apostrophe in `ios_privacy_internet` (`ios/strings/values/strings.xml`) was not escaped; `ios-strings.py --check` had passed locally.
**Root cause**: The iOS string files are checked by `scripts/check-translation.py all`, not by `ios-strings.py`; only the latter was run before the commit.
**Fix**: Escaped as `\'`. Before staging any edit to a `strings.xml`, Android's or iOS's, run `python3 scripts/check-translation.py all` beside `ios-strings.py --check`; done for every later string edit this session.

### A restore on return to the front overrode a change made while away (2026-12-07)
**Problem**: The guard added for "the page stood at song 1 after two hours" saved the top line on `.background` and scrolled back to it on `.active` whenever the top differed, which would also undo a song the leader pushed in the seconds before iOS suspends the app; found by the adversarial review.
**Root cause**: The restore compared only "has the top moved", not "who moved it"; a legitimate move and the unexplained jump look the same at return.
**Fix**: The path that moves the page on purpose (`go(to:)`) clears the saved line, so only an unexplained change is undone. A restore needs the legitimate writers to cancel it.

### An export straight to App Store Connect leaves nothing for the entitlements check (2026-12-07)
**Problem**: G-11 (the entitlements of the exported app) could not be run on 0.6.0: `xcodebuild -exportArchive` with `destination` `upload` sent the build and left no `.ipa` behind.
**Root cause**: With `destination` `upload` the exported package is uploaded and never written to `-exportPath`.
**Fix**: Next time, export once with `destination` `export` (and `manageAppVersionAndBuildNumber` false, so the build number stays) to read the entitlements with `codesign -d --entitlements -`, then upload that archive. 0.6.0's G-11 stays not done.
**Applied 2026-12-11 for 0.7.0**: export with `destination` `export` first, G-11 read on the `.ipa`, then the same archive uploaded with `destination` `upload`.


### A universal link opened the app but did not reach it while it was running (2026-12-10)
**Problem**: Scanning the join QR code with the iPhone camera opened Zangbundel (the universal link worked), but the app did not join while it was already running; a cold start from the camera did join.
**Root cause**: The app took links only in SwiftUI's `onOpenURL`. A universal link reaches a running app as a web-browsing user activity, which `onOpenURL` did not deliver in this case; a `zangbundel:` link and a launch with `devicectl --payload-url` did arrive there, so those tests passed while the camera path failed.
**Fix**: `onContinueUserActivity(NSUserActivityTypeBrowsingWeb)` beside `onOpenURL` (`ios/Zangbundel/ZangbundelApp.swift`), both into `JoinLinkInbox.receive`; the warm scan then joined on the XR. If a link is tested by launching with a URL, then test the real delivery path too (the camera for a universal link): the launch path is not the one users take.

### The release archive failed: its profile lacked the entitlement the debug build had (2026-12-11)
**Problem**: The first Release archive of 0.7.0 failed with "Provisioning profile … doesn't include the Associated Domains capability", although the debug build with the same entitlement had run on the XR the day before.
**Root cause**: A new entitlement (here `applinks:` for the QR link, SP-55) was added to the profiles the debug builds used; the Release archive asks for its own profile, which Xcode had not regenerated.
**Fix**: `xcodebuild archive -allowProvisioningUpdates` lets Xcode add the capability and fetch a new profile; the archive then succeeded (run 2026-12-11). If a change adds an entitlement, then make a trial Release archive before the tag, not only a debug build.

### A release note claimed "every screen" where three screens differ (2026-12-11)
**Problem**: The 0.7.0 release notes in three languages said every screen has a ‹ back button; home, first use and the campfire have none (D-98). The changelog summary left out first use as well. Found by the pre-commit review.
**Root cause**: The notes were written from the feature's name, not from the decision's list of exceptions.
**Fix**: "Most screens now have…" in nl, en and de, the fastlane copies regenerated. If a user-facing text says *every*, *all* or *never* about the app, then read the decision's exceptions before writing it.

### TestFlight: submitting from the build page left the external group unattached (2026-12-11)
**Problem**: Build 2026121101 was sent to Beta App Review from its own page (*Group* +, *Scouting*, *Submit for Review*); the build page then offered *Remove from Review* but listed only *Intern*, and *Scouting*'s *Builds* tab did not list the build.
**Root cause**: Not known. Observed only: after adding the build from the group's own page (*Builds* +), *Scouting* listed 0.7.0 as *Waiting for Review*.
**Fix**: After a TestFlight submission, open the external group's *Builds* tab and check the build is listed; if not, add it there. Whether Apple would have attached it on approval was not tested.

### An App Store Connect dialog moved after an answer, and Save was clicked where it had been (2026-12-11)
**Problem**: The export compliance answers for 0.7.0 were not saved the first time; *Missing Compliance* stayed after a reload.
**Root cause**: Choosing *No* for France grew the dialog with an information box, which moved *Save* down; the click used the position from the screenshot taken before the answer. Same mechanism as "Tapping a remembered coordinate after the screen changed".
**Fix**: Answered again, screenshot after the last answer, *Save* clicked at its new place; *Missing Compliance* gone after a reload. In a browser, click by `ref` from `find` rather than by a coordinate after anything on the page changed.

### GitHub sizes a README image by `width` only: `height` becomes a cap (2026-12-14)
**Problem**: The README's App Store badge (`height="54"`) showed 40 px high and Google Play's (`height="80"`) 54 px visible, sitting higher.
**Root cause**: GitHub rewrites `height="N"` to `style="height: auto; max-height: Npx"`, so an image smaller than N keeps its natural size (Apple's SVG is 120 × 40); Google's PNG carries 41 px of transparent margin all round (646 × 250), and inline images align on the baseline.
**Fix**: Set `width` (kept as given) and `align="middle"` (kept); size a padded badge by its visible part. `gh api markdown -f mode=gfm -f text=…` shows what GitHub keeps; measure in the page (`getBoundingClientRect`) before pushing.

### A check that prints a diff but does not count it passed for two weeks (2026-12-14)
**Problem**: The F-Droid upload file (metadata without comments) was not what `fdroid rewritemeta` writes, so fdroiddata's CI would have failed it; every container test since 0.5.2 (2026-11-28) passed.
**Root cause**: `scandelete` was added above `sudo`, and `rewritemeta` moves it below `gradle`. The script printed rewritemeta's diff under "comments only is fine" but did not compare it, and `rewritemeta` exits 0 whatever it rewrites; the docs repeated a check of 2026-10-28, before `scandelete` existed.
**Fix**: The script now compares the comment-stripped file with rewritemeta's output and fails on any difference (seeded: the old order fails), and saves that output as the file to upload. A check that shows output for a human to read is not a check: make it fail.

## Promoted

<!-- Track gotchas that have been promoted to topic files or the memory index.
     This helps you avoid re-promoting and shows the loop is working.

     STATUS TAGS:
     - [PROMOTED] — lesson was moved up the stack (to a topic file, memory index, or project file)
     - [RESOLVED] — root cause was fixed; entry stays as history. Put it in
       the heading. Same for a recurrence count: `[x3]` in the heading, so the
       promotion step can see it without opening the entry.

     OCCURRENCES is the column that survives compression. Keep incrementing
     AFTER promotion: a promoted pattern that recurs means the promotion did
     not take. Date each recurrence briefly, so a rising rate is visible.

| Date | Gotcha | Occurrences | Promoted to |
|------|--------|-------------|-------------|
| YYYY-MM-DD | [short description] | 1 | `topic-file.md` <!-- placeholder --> |
| YYYY-MM-DD | [a pattern that kept recurring] | **3** — YYYY-MM-DD first; YYYY-MM-DD again; YYYY-MM-DD after promotion | project file, [rule name] |

-->

| Date | Gotcha | Occurrences | Promoted to |
|------|--------|-------------|-------------|
| 2026-10-19 | A GUI wish contradicts a MUST in the FRD | **6** — 2026-10-19 download instruction (FR-LEAD-30); 2026-10-19 singer list (FR-LEAD-40); 2026-10-19 statistics server (FR-GEN-08); 2026-11-03 after promotion, caught by the rule: an update check on About against FR-NET-01/03, written into issue #6 as a point to settle; 2026-12-01 after promotion, not caught by the rule: the decision that the iOS app only sings was written into FR-BLE-08 while FR-GEN-01 (MUST: every installation leads or sings) still said otherwise, found by the pre-commit review; 2026-12-07 after promotion, not caught by the rule: D-95 gave the iPhone a network connection while FRD 2.4 still said the FR-NET requirements bind only the Android app, found by the guarantee review (FRD v0.32) | `memory/MEMORY.md` Recently Promoted |
| 2026-10-25 | A size limit stated with its reason is false when computed | **8** - 2026-10-25 extended frame (v0.14); 2026-10-25 state body (v0.17); 2026-10-25 op 8 chunk (v0.16); 2026-10-25 after promotion: join-link size and QR version (v0.19); 2026-10-25 after promotion: GATT DATA chunk over 512 bytes and HEADER over MTU 23 (v0.22, v0.23); 2026-10-26 after promotion: a proposal's 1.3 s that summed to 3 s; 2026-11-30 after promotion: SP-50's "less than a long evening" for 10 000 codes at 5 to 11 s each, which is 14 to 31 hours, found by the pre-commit review; 2026-12-02 after promotion, caught by the author before staging: a proposal's "19 bytes" for the beacon, which is 12 field bytes and up to 15 of the name | `memory/MEMORY.md` Recently Promoted |
| 2026-10-26 | Shell heredocs with mixed quotes fail before anything runs | **7** - 2026-10-25 three inline edit scripts in one session (protocol docs, test screen, decisions); 2026-10-26 report strings (parse error) and a `python -c` whose backticks were substituted silently; 2026-10-26 after promotion: a heredoc edit of `SingerScreen.kt` and a `sed` that dropped a backslash | `memory/MEMORY.md` Recently Promoted; 2026-10-26 also Claude Code's auto-loaded user memory, since the index is not read every session |
| 2026-11-06 | A command given to the owner relies on a variable or folder from elsewhere | **3** - 2026-11-03 apksigner sign without `ANDROID_HOME`; 2026-11-06 apksigner verify without `ANDROID_HOME`; 2026-11-06 `gh release create` with a relative APK path from the repository folder | `memory/MEMORY.md` Recently Promoted; FDROID-RUNBOOK Step 6 commands made self-contained |
| 2026-10-26 | JVM test names cannot carry ':', ';' or '.' | **4** - 2026-10-25 ';' and ':'; 2026-10-26 ':' (`LibraryRepositoryTest`); 2026-10-26 '.' | Claude Code's auto-loaded user memory |
| 2026-12-04 | A negative claim written without the check that would show the opposite | **5** - 2026-11-30 a fuzz record's "no fuzz target reaches `engine/`", wrong; 2026-12-02 a proposal's "cannot be fetched from an ended leader", wrong, found by the review; 2026-12-04 after promotion, a code comment's "a Row with a weighted name does not centre", unshown (the phone ran the release app), taken back the same hour; 2026-12-07 after promotion, SP-54's "no header but the fixed user agent", false (URLSession adds `Accept-Language` itself), found by two reviews and settled by a local echo server; 2026-12-11 after promotion, caught by the author before staging: a release record's "G-12, G-15 and G-20 are unchanged since 0.6.0", never run, replaced by "not yet run for 0.7.0" | `memory/MEMORY.md` Recently Promoted |
| 2026-12-04 | A result reported beyond the build or the path it was seen on | **4** - 2026-11-30 "verbonden" read as accepted and `delay=0` as no pause; 2026-12-03 a release record crediting the released rule with a result of the earlier build, found by the review; 2026-12-04 after promotion, the same day, not caught by the rule: four statements of the lost-leave investigation said more than their counts (see the entry), found by the reviews; 2026-12-04 again, the iOS look: the design notes said "seen on the XR" for things only shown or not tried (the back button's question, the left-edge swipe, the empty reception rows), found by the reviews of stages 1 to 4 | `memory/MEMORY.md` Recently Promoted |
| 2026-12-11 | Tapping a remembered coordinate after the screen changed | **6** - 2026-10-25 a new button under *Stoppen* on the S23; 2026-10-26 twice, the ended bar after a layout change and an S23 coordinate on the Huawei; 2026-11-28 twice, the home screen after Back and the debug build's extra row; 2026-12-11 in a browser, App Store Connect's compliance dialog grew after an answer | `memory/MEMORY.md` Recently Promoted |

## Mechanized

<!-- Review findings promoted to a deterministic check. The destination for
     `review-changes` Step 3.1. Separate from Promoted above because the
     destinations differ: a gotcha becomes PROSE an agent reads, a review
     finding becomes a CHECK that runs.

     STATUS:
     - `proposed` — the shape is named, no check exists yet
     - `live` — the check exists AND a seeded positive has made it go red.
       Nothing becomes `live` on the author's read of it.
     - `rejected` — judged NOT mechanizable; the Check cell carries the
       reason. Optional: no step writes it since review-changes Step 3.1
       dropped its per-finding triage (framework v1.57.0). Kept, not deleted.
     - `retired` — the class can no longer occur; say what removed it

     OCCURRENCES here counts sightings AFTER the row went `live` only.
     A lens finding a class its own live check covers means the check does
     not fire on the real shape. Investigate the check, not the finding.

     A `proposed` row's Check cell names the path the check WILL live at and
     marks it with the placeholder marker, immediately after the path, in
     that path's own cell. -->

| Date | Finding shape | Check | Status | Occurrences |
|------|---------------|-------|--------|-------------|
| 2026-10-18 | A requirement ID cited in a design document that no FRD entry defines, or defined twice | `scripts/check-design.sh` | live | 1 (2026-12-01: caught three IDs of a proposal cited in the FRD's own change row) |
| 2026-10-18 | A "section N.M" reference in `design/ble-protocol.md` pointing at a heading that no longer exists after renumbering | `scripts/check-design.sh` | live | 2 (2026-10-25: caught "section 9.9" in a change row; 2026-12-07: caught "section 2.4", meant as the FRD's, in a change row of the protocol) |
| 2026-10-25 | A bare "(N.M)" reference in `design/ble-protocol.md` pointing at a heading that does not exist (the "(9.9)" of error `0x8A`) | `scripts/check-design.sh`, extended to parenthesised numbers | proposed | 1 |
| 2026-10-18 | A downstream spec whose "Depends on" header names an FRD version other than the FRD's current one | `scripts/check-design.sh` | live | 1 (2026-12-07: caught `design/architecture.md` and `design/test-plan.md` still on FRD v0.31 after the bump to v0.32) |
| 2026-12-14 | The F-Droid metadata without comments differs from what `fdroid rewritemeta` writes (a key in another place), which fdroiddata's CI rejects | `scripts/fdroid-container-test.sh` | live (seeded 2026-12-14: `scandelete` above `sudo` made it fail, exit 1) | 0 |
