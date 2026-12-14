# Merge request to fdroiddata (FDROID-RUNBOOK Step 9)

What the owner submits to `https://gitlab.com/fdroid/fdroiddata`. Prepared 2026-10-28 for 0.2.0, filled into fdroiddata's template for a new app. Submitted as !54679 and closed by a maintainer the same evening on the inclusion policy's Quality point 6, 3 months of development (FDROID-RUNBOOK Step 9). **Updated 2026-12-14 for 0.7.0, to resubmit now (the owner: 0.7.0 is in both app stores)** on that point's exception *proven to have some users*; the policy read that day asks 6 months of public development, which this repository (public since 2026-10-18) reaches on 2027-04-18. At a later release before submitting, update the version, the commit and the tag in the screenshot and fastlane links. The checklist follows fdroiddata's new-app template as GitLab filled it in on 2026-12-14 (6 months with a declared exception, exact categories); the categories are `Lyrics` only since that day, `Multimedia` being one of the wide ones the template asks to avoid.

**The file.** `metadata/nl.pe1mew.zangbundel.app.yml` is the copy in this folder **without its comment lines** (`grep -v '^ *#'`): fdroiddata's CI requires the file exactly as `fdroid rewritemeta` writes it. Take it from the container test, which saves rewritemeta's output as `out/rewritemeta.yml` and, since 2026-12-14, fails when rewritemeta changes more than the comments (it had moved `scandelete` from 0.5.2 on). **Upload that file, do not paste it** into GitLab's editor: on 2026-10-28 pasting from Windows gave CRLF line endings and a block twice, and fdroiddata's pipeline failed on both (*duplication of key*, LF required). Rename it to `nl.pe1mew.zangbundel.app.yml` and use GitLab's *Upload file* or *Replace*.

**The branch.** Not the fork's `master`, which GitLab protects in a fork: a branch `nl.pe1mew.zangbundel.app`, unprotected, in a public fork, so maintainers can push fixes.

**The title.** `New app: Zangbundel` (the template's *New app: app name*).

**The description** (paste in place of the template):

---

## Abstract for new app inclusion

### Please introduce the functions and usage of your app in summary, and also attach some screenshots.

Zangbundel ("songbook" in Dutch) is a songbook for singing together around a campfire, made for scouting groups. One phone is the campfire leader: it chooses the songs and sends the lyrics over Bluetooth Low Energy to every phone nearby. The others sing along and see each song as the leader sends it. During the campfire there is no internet, no Wi-Fi and no Bluetooth pairing; singers join from a list of campfires nearby or by scanning the leader's QR code.

The app contains no lyrics. Songs come from song libraries the leader adds, each with its own licence; the default library is https://github.com/pe1mew/Zangbundel-bibliotheek. Leaders prepare setlists, and after each campfire the list of songs sung is kept as a memory. Dutch, English and German.

![Home](https://raw.githubusercontent.com/pe1mew/Zangbundel/v0.7.0/fastlane/metadata/android/en-US/images/phoneScreenshots/1.png)
![Screenshot 2](https://raw.githubusercontent.com/pe1mew/Zangbundel/v0.7.0/fastlane/metadata/android/en-US/images/phoneScreenshots/2.png)
![Screenshot 3](https://raw.githubusercontent.com/pe1mew/Zangbundel/v0.7.0/fastlane/metadata/android/en-US/images/phoneScreenshots/3.png)

The store texts and all five screenshots are in the repository's Fastlane folder: https://github.com/pe1mew/Zangbundel/tree/v0.7.0/fastlane/metadata/android

### Please elaborate why you wrote this app. Please highlight the unique functions it provides over other similar apps in F-Droid.

Scouting groups sing from printed songbooks that are hard to read in the dark and go out of date. Zangbundel puts the current song on every phone around the fire, readable in the dark, without depending on a network at a campsite. What it adds: the leader's phone broadcasts to any number of singers over BLE alone (a broadcast carousel with repair over short GATT connections); every song is signed by the leader's key, so no one else can put text into a campfire; the app is made for users under 18, so it sends nothing to its makers, keeps no names and needs no account (privacy policy: https://pe1mew.github.io/Zangbundel/privacy/); and lyrics stay outside the app, in libraries with their own licences.

## Checklist

### Policy

* [x] The app complies with the [inclusion policy](https://f-droid.org/docs/Inclusion_Policy). **An exception applies to the 6 months, and I declare it here: the app has been proven to have some users.** The repository is public since 2026-10-18, less than 6 months. Version 0.7.0 is on Google Play for everyone since 13 December 2026 (https://play.google.com/store/apps/details?id=nl.pe1mew.zangbundel.app), after a closed test of more than 14 days with at least 12 testers, and its singer-only iPhone version is on the App Store since 6 December 2026. An earlier request, !54679 (0.2.0), was closed on this point on 2026-10-28; since then 13 releases followed, 0.3.0 to 0.7.0, each tagged. Code Apache-2.0, graphics CC BY-SA 4.0; until 2026-10-20 the code also carried the Commons Clause, removed so the app is free software; every tag is later (`license.md`, history paragraph). All dependencies come from Maven Central and Google's Maven repository; no Google Play Services, Firebase or other proprietary library.
* [x] The original app author has been notified (and does not oppose the inclusion). I am the author.
* [x] The upstream app source code repo contains the app metadata in a [Fastlane](https://gitlab.com/snippets/1895688) or [Triple-T](https://gitlab.com/snippets/1901490) folder structure. `fastlane/metadata/android/`: title, summary, description and changelogs in `en-US`, `nl-NL` and `de-DE`; icon, feature graphic and five screenshots in `en-US`.

### Docs

* [x] Please read [the guide](https://gitlab.com/fdroid/fdroiddata/-/blob/master/CONTRIBUTING.md) first if this is your first contribution.
* [x] Please make sure your metadata follows the best practice in [our templates](https://gitlab.com/fdroid/fdroiddata/tree/master/templates).
* [x] Please read the [Build Metadata Reference](https://f-droid.org/docs/Build_Metadata_Reference/) and make sure your metadata is valid.
* [x] Please read the [Quick Start Guide](https://f-droid.org/en/docs/Submitting_to_F-Droid_Quick_Start_Guide/).

### Merge Request Setup

* [x] The title of this merge request should follow "New app: app name" format.
* [x] Please make sure your fdroiddata fork is public and your branch is not protected. See <https://docs.gitlab.com/user/project/repository/branches/protected/>.
* [x] Please read [our Git guide](https://gitlab.com/fdroid/wiki/-/wikis/Tips-for-fdroiddata-contributors/Git-Usage) if you don't know how to rebase your branch. Don't rebase your branch if there is no conflict.
* [x] All related [fdroiddata](https://gitlab.com/fdroid/fdroiddata/issues) and [RFP issues](https://gitlab.com/fdroid/rfp/issues) have been referenced in this merge request. The earlier merge request !54679; there is no RFP issue.
* [x] Please only submit one app in one MR.

### Metadata

* [x] Metadata must be put in `metadata/<applicationId>.yml`.
* [x] Metadata must be a valid YAML file.
* [x] Metadata must use LF as line ending.
* [x] Don't add summary/description/changelog/images or anything that should be provided in upstream repo. Please check the Changes tab to make sure there is no other unrelated files added in the MR.
* [x] Releases are tagged and auto update is enabled unless there is a special reason. Tags `v<versionName>`; `UpdateCheckMode: Tags` with a pattern that leaves out the date-style tags of the song library.
* [x] There is an issue tracker and contact info of the author so that we can report bugs and contact the author.
* [x] An AuthorName must be added. It doesn't need to be the real name.
* [x] External repos are added as git submodules instead of srclibs. There are none.
* [x] Enable [Reproducible Builds](https://f-droid.org/docs/Reproducible_Builds). `Binaries` and `AllowedAPKSigningKeys` are set. Built in `registry.gitlab.com/fdroid/fdroidserver:buildserver` with `fdroid build --on-server` against today's fdroiddata: for 0.7.0 the unsigned APK is byte-identical to the project's CI build and to builds on my PC and Mac (SHA-256 `1a7da8ea7aa193f726e66beedafecee695296d55aa3b99fb501514e63534a332`), and fdroid reported "compared built binary to supplied reference binary successfully" for the signed GitHub APK. `fdroid lint`, `rewritemeta` and `scanner` (0 problems) pass.
* [x] Setup abi split if the APK is large and the splitted ones can be much smaller. Not set up, on purpose: the native libraries (libsodium and JNA, in seven ABIs) are 2.6 MB of the 5.9 MB APK, so per-ABI APKs would be about 3.7 MB; but the app shares its own installed APK offline from phone to phone, to a phone that may have another ABI, so it needs the one APK that runs everywhere, and one APK also keeps the Play, GitHub and F-Droid builds identical.
* [x] Only the latest versions should be kept in the metadata before it's merged. If you update the metadata, please replace the old versions with the new ones.
* [x] Don't add any disabled versions in the metadata.
* [x] The `commit` field should be the full hash. Please don't use tag or branch in commit.
* [x] Choose exact categories from the [list](https://gitlab.com/fdroid/fdroiddata/-/blob/master/config/categories.yml). **Please avoid those wide categories if possible.** `Lyrics` only.

Notes for reviewers: the `sudo` block installs JDK 17 from Debian 12, because the build asks Gradle for a JDK 17 toolchain (as its CI uses) and the Debian 13 buildserver has only JDK 21. The only native code is the prebuilt libsodium (through lazysodium-android) and JNA from Maven Central, and AndroidX DataStore's small native part; the app compiles no native code itself.

### Pipeline

* [ ] All pipelines should pass.
* [ ] All warnings and errors in the Reports tab should be fixed or explained.
* [x] F-Droid CI runners are under GitLab's FOSS program, so there's no need for you to pay for any CI time. If Gitlab starts asking for phone numbers or credit cards don't submit anything, just leave a note in the MR so we know we need to trigger the CI.

/label ~"New App"

---

After opening it: watch the merge request's pipeline, tick the two pipeline boxes once it passes, and answer reviewers' questions; FDROID-RUNBOOK Step 9 lists the likely ones.

**The Reports tab of !62307 (2026-12-14)** listed 23 Code Quality findings: 19 Info (the permissions, the signing key, the reproducible-build APK, the Fastlane texts per language, the R8 marker, ABI sizes) and four that need an answer, posted as a comment (`C:\Users\drasv\build\fdroid-0.7.0\merge-request-reports-comment.md`):

- *Major – APK has different libs in different ABI:* JNA ships `libjnidispatch.so` for seven ABIs including `armeabi`, `mips` and `mips64`; libsodium, AndroidX graphics and DataStore only for the four current ones. With `minSdk` 26 no device runs those three, so they are never loaded. A packaging exclude for `lib/armeabi/**`, `lib/mips/**` and `lib/mips64/**` would remove them, at the cost of a new APK, so only with a release.
- *Minor – INTERNET:* library import over HTTPS and the update check on About, both started by the user; a campfire uses BLE only.
- *Minor – ACCESS_FINE_LOCATION:* `maxSdkVersion="30"`, for BLE scanning on Android 11 and older; `BLUETOOTH_SCAN` with `neverForLocation` from Android 12.
- *Minor – de-DE uses Markdown in description:* the German gender asterisk (*Sänger\*innen*), not Markdown; en-US and nl-NL have none. The gender forms are the German reviewers' decision (`docs/TRANSLATING.md`).
