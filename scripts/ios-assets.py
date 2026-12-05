#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""
Writes the iOS app's shared assets from the Android and design files (`design/proposals/2026-12-04-ios-singer-look.md`
section 3.2), as `scripts/ios-strings.py` writes its texts.

    python3 scripts/ios-assets.py            # write the files under ios/Zangbundel and ios/Version.xcconfig
    python3 scripts/ios-assets.py --check    # write nothing; exit 1 when a file is out of step

Read:

    design/icon/ios-app-icon-1024.png         the app icon as the Android launcher shows it: the foreground of
                                              android/app/src/main/res/drawable/ic_launcher_foreground.xml on the
                                              colour ic_launcher_background, cut to the launcher's 72 of 108 dp;
                                              rendered once (the vector's paths as SVG, drawn on a canvas)
    design/icon/ios-launch-artwork-660.png    that foreground alone, transparent, the whole 108 dp at 660 pixels: what
                                              the Android welcome screen draws at 220 dp; for the launch and welcome
                                              screens (guiDesign D-90)
    design/icon/*.png.source                  one line per file the PNG was rendered from: its SHA-256 and its path.
                                              A PNG whose source has changed since is refused, so it is rendered again
    android/app/src/main/res/drawable{,-land}-nodpi/backdrop.webp    the backdrop of guiDesign D-08 to D-13
    android/app/src/main/kotlin/nl/pe1mew/zangbundel/app/ui/theme/Theme.kt    the palette (`object Palette`)
    android/app/src/main/res/values{,-nl,-de}/strings_words.xml               the fingerprint words (D-36)

Written, under ios/Zangbundel (and one beside it):

    Assets.xcassets/   AppIcon, LaunchArtwork and the colour LaunchBackground (night blue dark)
    Backdrop/backdrop.webp, Backdrop/backdrop-land.webp    copied as they are; iOS decodes WebP
    Generated/Palette.swift              `enum Palette` with the Android palette's colours
    Generated/FingerprintWords.swift     the two word lists per language
    ../Version.xcconfig                  MARKETING_VERSION and CURRENT_PROJECT_VERSION from the Android app's
                                         versionName and versionCode (android/app/build.gradle.kts): the iOS
                                         version follows Android's (the owner, 2026-12-05)

Exit status 1 when out of step or on an error in the sources, 2 on wrong usage. Only the standard library.
"""
import hashlib
import json
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "android" / "app" / "src" / "main" / "res"
THEME = ROOT / "android" / "app" / "src" / "main" / "kotlin" / "nl" / "pe1mew" / "zangbundel" / "app" / "ui" / "theme" / "Theme.kt"
ICON = ROOT / "design" / "icon"
GRADLE = ROOT / "android" / "app" / "build.gradle.kts"
APP = ROOT / "ios" / "Zangbundel"
LANGUAGES = {"en": "values", "nl": "values-nl", "de": "values-de"}
WORDS_PER_LIST = 256


def fail(text):
    print(f"ios-assets: {text}", file=sys.stderr)
    sys.exit(1)


def rendered(png):
    """The bytes of a PNG rendered once from source files, refused when one of them changed after the rendering."""
    source = Path(str(png) + ".source")
    if not png.is_file() or not source.is_file():
        fail(f"{png.relative_to(ROOT)} or its .source is missing")
    lines = [l.split() for l in source.read_text(encoding="utf-8").splitlines() if l.strip()]
    if not lines or any(len(w) != 2 or not (ROOT / w[1]).is_file() for w in lines):
        fail(f"{source.relative_to(ROOT)} must hold, per line, a SHA-256 and the path of a file that exists")
    for digest, path in lines:
        if hashlib.sha256((ROOT / path).read_bytes()).hexdigest() != digest:
            fail(f"{png.relative_to(ROOT)} is older than {path}: render it again and write the new hash to its .source")
    return png.read_bytes()


def contents(body):
    return (json.dumps(body, indent=2) + "\n").encode("utf-8")


def palette():
    """`enum Palette` from the Android palette: every `val Name = Color(0xAARRGGBB)` of `object Palette`."""
    text = THEME.read_text(encoding="utf-8")
    block = re.search(r"object Palette \{(.*?)\n\}", text, re.S)
    if not block:
        fail(f"{THEME.relative_to(ROOT)}: no `object Palette`")
    colours = re.findall(r"val (\w+) = Color\(0x([0-9A-Fa-f]{8})\)", block.group(1))
    # A colour written another way would be left out without a word: every single `val X = Color(` must match.
    if len(colours) != len(re.findall(r"val \w+ = Color\(", block.group(1))):
        fail(f"{THEME.relative_to(ROOT)}: a colour of `object Palette` is not written as Color(0xAARRGGBB)")
    if not colours:
        fail(f"{THEME.relative_to(ROOT)}: no colours in `object Palette`")
    lines = [
        "// SPDX-License-Identifier: Apache-2.0",
        "// Generated by scripts/ios-assets.py from android/app/src/main/kotlin/nl/pe1mew/zangbundel/app/ui/theme/Theme.kt.",
        "// Do not edit: change the Android palette and run the script.",
        "import SwiftUI",
        "",
        "/// The app's palette (guiDesign section 9), the same values as the Android app's `Palette`.",
        "enum Palette {",
    ]
    for name, argb in colours:
        a, r, g, b = (int(argb[i:i + 2], 16) for i in (0, 2, 4, 6))
        swift = name[0].lower() + name[1:]
        lines.append(f"    static let {swift} = Color(.sRGB, red: {r}.0 / 255, green: {g}.0 / 255, blue: {b}.0 / 255, opacity: {a}.0 / 255)")
    lines.append("}")
    night = dict(colours).get("NightBlueDark")
    if not night:
        fail("the palette has no NightBlueDark, which the launch screen needs")
    return "\n".join(lines) + "\n", night


def words():
    """The two word lists per language, from the Android files, checked as the app checks them."""
    out = {}
    for lang, folder in LANGUAGES.items():
        path = RES / folder / "strings_words.xml"
        lists = {}
        for el in ET.parse(path).getroot().findall("string-array"):
            items = [(i.text or "").strip() for i in el.findall("item")]
            if len(items) != WORDS_PER_LIST or any(not w or '"' in w or "\\" in w for w in items):
                fail(f"{path.relative_to(ROOT)}: {el.get('name')} needs {WORDS_PER_LIST} plain words")
            lists[el.get("name")] = items
        if set(lists) != {"fingerprint_words_1", "fingerprint_words_2"}:
            fail(f"{path.relative_to(ROOT)}: needs fingerprint_words_1 and fingerprint_words_2")
        out[lang] = (lists["fingerprint_words_1"], lists["fingerprint_words_2"])
    lines = [
        "// SPDX-License-Identifier: Apache-2.0",
        "// Generated by scripts/ios-assets.py from android/app/src/main/res/values*/strings_words.xml. Do not edit.",
        "",
        "/// The two lists of fingerprint words per app language (FR-GATH-18, ble-protocol 6.6, guiDesign D-36):",
        "/// word n of each list means the same in every language, so phones in different languages show the same pair.",
        "enum FingerprintWords {",
        "    static let lists: [String: ([String], [String])] = [",
    ]
    for lang, (first, second) in out.items():
        lines.append(f'        "{lang}": (')
        lines.append("            [" + ", ".join(f'"{w}"' for w in first) + "],")
        lines.append("            [" + ", ".join(f'"{w}"' for w in second) + "]),")
    lines += ["    ]", "}"]
    return "\n".join(lines) + "\n"


def version():
    """ios/Version.xcconfig from the Android app's versionName and versionCode."""
    text = GRADLE.read_text(encoding="utf-8")
    name = re.findall(r'^\s*versionName = "(\d+\.\d+\.\d+)"', text, re.M)
    code = re.findall(r'^\s*versionCode = (\d{10})\b', text, re.M)
    if len(name) != 1 or len(code) != 1:
        fail(f"{GRADLE.relative_to(ROOT)}: needs exactly one versionName \"x.y.z\" and one ten-digit versionCode")
    return ("// SPDX-License-Identifier: Apache-2.0\n"
            "// Generated by scripts/ios-assets.py from android/app/build.gradle.kts. Do not edit: the iOS version follows\n"
            "// the Android app's (the owner, 2026-12-05); change the Android version and run the script.\n"
            f"MARKETING_VERSION = {name[0]}\n"
            f"CURRENT_PROJECT_VERSION = {code[0]}\n").encode("utf-8")


def build():
    files = {}
    files["../Version.xcconfig"] = version()
    swift_palette, night = palette()
    files["Generated/Palette.swift"] = swift_palette.encode("utf-8")
    files["Generated/FingerprintWords.swift"] = words().encode("utf-8")
    cat = "Assets.xcassets/"
    info = {"info": {"author": "xcode", "version": 1}}
    files[cat + "Contents.json"] = contents(info)
    files[cat + "AppIcon.appiconset/Contents.json"] = contents({
        "images": [{"filename": "AppIcon-1024.png", "idiom": "universal", "platform": "ios", "size": "1024x1024"}], **info})
    files[cat + "AppIcon.appiconset/AppIcon-1024.png"] = rendered(ICON / "ios-app-icon-1024.png")
    files[cat + "LaunchArtwork.imageset/Contents.json"] = contents({
        "images": [{"idiom": "universal", "scale": "1x"}, {"idiom": "universal", "scale": "2x"},
                   {"filename": "LaunchArtwork@3x.png", "idiom": "universal", "scale": "3x"}], **info})
    files[cat + "LaunchArtwork.imageset/LaunchArtwork@3x.png"] = rendered(ICON / "ios-launch-artwork-660.png")
    a, r, g, b = (int(night[i:i + 2], 16) for i in (0, 2, 4, 6))
    files[cat + "LaunchBackground.colorset/Contents.json"] = contents({
        "colors": [{"color": {"color-space": "srgb", "components": {
            "alpha": f"{a / 255:.3f}", "red": f"0x{r:02X}", "green": f"0x{g:02X}", "blue": f"0x{b:02X}"}}, "idiom": "universal"}], **info})
    files["Backdrop/backdrop.webp"] = (RES / "drawable-nodpi" / "backdrop.webp").read_bytes()
    files["Backdrop/backdrop-land.webp"] = (RES / "drawable-land-nodpi" / "backdrop.webp").read_bytes()
    return files


def main(argv):
    if argv not in ([], ["--check"]):
        print(__doc__.strip(), file=sys.stderr)
        return 2
    files = build()
    stale = []
    for name, data in files.items():
        path = APP / name
        if argv:
            if not path.is_file() or path.read_bytes() != data:
                stale.append(name)
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
    if stale:
        print(f"FAIL: out of step with the Android and design files: {', '.join(stale)}. Run python3 scripts/ios-assets.py")
        return 1
    print(f"{'PASS: ios/Zangbundel matches' if argv else 'Wrote ios/Zangbundel from'} the Android and design files: {len(files)} files")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
