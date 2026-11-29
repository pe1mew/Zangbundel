# Multiplatform core: `core/model` and `core/songformat` – 2026-11-28

Architecture A-27 (v0.30), assessment SP-44, test plan 3.1 and 3.2 (v0.24). The working tree of `main` at `6a2137a` plus the conversion, before it is committed. On the Mac: Apple M1, macOS 27.2.1, Xcode 27.2, Temurin JDK 17.0.21.1, Kotlin 2.4.21, build-tools 36.0.0. Nothing here ran on the Windows PC, in the F-Droid container or on a real iPhone; CI ran afterwards (the last row).

| Check | How | Result |
|---|---|---|
| The whole project | `./gradlew check`, dependency verification on | **Pass.** |
| `core/songformat` on the JVM | `:core:songformat:jvmTest`: the module's tests as before the conversion, with `CorpusTest`, `PlatformEqualityTest` and `DifferentialTest` | **Pass**, 80 tests. |
| `core/songformat` natively | `:core:songformat:macosArm64Test` and `:iosSimulatorArm64Test`: `CorpusTest` (songs, libraries, archives, setlists, packages) and `PlatformEqualityTest` | **Pass**, 6 tests on each: every corpus vector run gives its expected result, and every platform value equals the JVM's. |
| `core/model` | `jvmTest`, `macosArm64Test`, `iosSimulatorArm64Test` | **Pass**, 2 tests on each. |
| Compiles for the iPhone | `:core:model:compileKotlinIosArm64`, `:core:songformat:compileKotlinIosArm64` | **Pass.** Not run on a phone. |
| The written-out code against Java | `DifferentialTest`: 400 000 generated date-times (acceptance, and the order of 200 000 pairs), 400 000 base64 strings, 200 000 strings with lone surrogates (UTF-8 bytes, code point count and offset), every byte as hex | **Pass:** no difference. |
| Saved fuzz inputs | `:core:songformat:fuzzTest` in `check` | **Pass**, 10 tests. |
| Fuzzing, CI budget | `bash scripts/fuzz.sh 60 <target>` for the eight `core/songformat` targets | **Pass:** 0 findings in 64 to 66 s each. **The release budget (an hour each, G-09) is not run.** |
| The release APK is reproducible | `clean assembleRelease` with `--no-daemon --no-build-cache --no-configuration-cache`, in the repository and in a copy of the tree in another folder, no `keystore.properties` | **Pass on one machine:** both 5 891 682 bytes, SHA-256 `436191eda3a83263293ed3232e161e57e8b1a9a6a600e56c49748a09a1a6ad39`. It differs from 0.5.2 (`efdb7ecb…`), as the code changed. Not compared with CI or the Windows PC. |
| Dependency verification | Regenerated with `--refresh-dependencies` as `android/README.md` says, plus the two `compileKotlinIosArm64` tasks | 131 lines added, none removed: 13 components. `kotlin-native-prebuilt` for Linux and Windows added by hand, each SHA-256 computed from the Maven Central file after its SHA-1 matched the `.sha1` sidecar. **Not checked on those hosts.** |
| CI on Linux | Pull request 8 of `pe1mew/Zangbundel`, commit `ff009b8`, run 46180113983 (`ubuntu-latest`) | **Pass**, 11 minutes (the three runs on `main` before it took 7 to 10). `check` fetched `kotlin-native-prebuilt-linux-x86_64-2.4.21`, so the Linux checksum added by hand was used and accepted; it compiled the iOS simulator and macOS variants of both modules and skipped their test runs. `assembleRelease` and `assembleDebug` ran no native task. **CI's unsigned release APK is byte-size and hash identical to the Mac's:** 5 891 682 bytes, SHA-256 `436191ed…a1a6ad39`, so the converted build is reproducible across two machines and two operating systems. |
| The Windows PC | `./gradlew check` on the branch `multiplatform-core` at `1f4ec5a` | **Pass, as reported by the owner** (2026-11-28: "windows check passed"); nothing was committed there, so there is no log in the repository. A pass means dependency verification accepted what Windows fetched. **Not known:** whether that run fetched `kotlin-native-prebuilt-…-windows-x86_64.zip`, which is what uses the checksum added by hand, and whether the release APK built there equals `436191ed…`. |

**Found on the way.**

- The standard library's Base64 refuses non-zero unused bits in the last character, which `java.util.Base64` accepts (39 644 of 400 000 generated inputs in the spike); the module has a decoder of its own.
- A first date-time parser disagreed with `OffsetDateTime.parse` on an offset of hours only (`+02`, accepted by Java) and on the year `-0000` (refused by Java); found by `DifferentialTest`, not by the corpus.
- A surrogate without its pair encodes to `?` on the JVM and to U+FFFD natively; the module encodes through one function of its own, which gives `?` everywhere.
- `scripts/fuzz.sh` on macOS (bash 3.2) built the module's folder as `core\/songformat`, so a finding's input would not have been moved to the replayed inputs; fixed, and checked with one target. The verdicts were not affected.

**Open.**

- The F-Droid container on the branch (`bash scripts/fdroid-container-test.sh --commit e48a969 --no-binaries` on the Windows PC): **the build passes, as reported by the owner** (2026-11-28: "build passes"); no log or record of it is in the repository. The run of `2026-11-28-fdroid-0.5.2.md` was of tag `v0.5.2`, the code before the conversion. **Not known**, so architecture Q6 stays open on these: whether F-Droid's builder downloaded `kotlin-native-prebuilt`, what `fdroid scanner` said, and whether the APK is `436191ed…`.
- On the Windows PC: that `~/.konan` holds `kotlin-native-prebuilt-windows-x86_64-2.4.21` after `check` (the checksum added by hand was then used), and the release APK's hash.
- The release-budget fuzz run of the eight `core/songformat` targets (G-09) before the next release. The fuzzer runs on the JVM only.
- `core/protocol`.
- A run on the iPhone XR.
