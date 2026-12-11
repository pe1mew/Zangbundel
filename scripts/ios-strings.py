#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
"""
Writes the iOS app's string catalogs from the Android string files (architecture A-33).

    python3 scripts/ios-strings.py            # write ios/Zangbundel/*.xcstrings
    python3 scripts/ios-strings.py --check    # write nothing; exit 1 when a catalog is out of step

The Android files are the one source of every text both apps show. Read here:

    android/app/src/main/res/values*/strings.xml   the keys listed in ios/strings/android-keys.txt
    ios/strings/values*/strings.xml                 texts only the iOS app has, every key

`values/` is English, the fallback; `values-<lang>/` every other language of the build. Written:

    ios/Zangbundel/Localizable.xcstrings   what the Swift code asks for with L("key")
    ios/Zangbundel/InfoPlist.xcstrings     the sentence of the system's Bluetooth question (ios_bluetooth_usage,
                                           which the first screen shows as well)

The keys are unchanged. A value is Android's text with its XML and Android escapes resolved and its
placeholders rewritten (`%s` to `%@`, `%d` to `%lld`); a `<b>` around a button's or screen's name becomes
`**` around it (guiDesign D-97), which the app draws bold. A plural becomes a plural variation. A text Android marks
translatable="false" is only in `values/` and goes to every language as it is. It also checks
that every key the Swift sources ask for is in the catalog, that the Xcode project knows every language,
and that the project's base sentence for the Bluetooth question is the English one. Exit status 1 when out of step or on an error
in the sources, 2 on wrong usage. Only the Python standard library is used.
"""
import json
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ANDROID = ROOT / "android" / "app" / "src" / "main" / "res"
IOS_STRINGS = ROOT / "ios" / "strings"
IOS_APP = ROOT / "ios" / "Zangbundel"
KEYS = IOS_STRINGS / "android-keys.txt"
# iOS-only keys that also go to InfoPlist.xcstrings, under the name the system reads there.
INFO_PLIST = {"ios_bluetooth_usage": "NSBluetoothAlwaysUsageDescription"}
PLACEHOLDER = re.compile(r"%(?:(\d+)\$)?([sd%])")
SWIFT_KEY = re.compile(r'\bL\(\s*"([a-z0-9_]+)"')


def fail(text):
    print(f"ios-strings: {text}", file=sys.stderr)
    sys.exit(1)


def text_of(el, where):
    """An element's text as Android shows it: white space collapsed, escapes resolved, a quoted value unquoted."""
    # guiDesign D-97: <b> around the name of a button or screen becomes ** around it, which the app draws bold
    # (Strings.swift, boldNames()). No other markup is converted, and a <b> holds plain text only.
    raw = el.text or ""
    if "**" in raw or any("**" in (c.tail or "") for c in el):
        fail(f"{where}: ** outside <b> would turn the rest of the text bold on the iPhone")
    for child in el:
        if child.tag != "b" or len(child) or not (child.text or "").strip():
            fail(f"{where}: markup inside a text (<{child.tag}>) is not converted; only <b> around plain text is")
        if "**" in child.text:
            fail(f"{where}: ** inside <b>")
        raw += "**" + child.text + "**" + (child.tail or "")
    quoted = len(raw.strip()) >= 2 and raw.strip()[0] == '"' and raw.strip()[-1] == '"'
    raw = raw.strip()[1:-1] if quoted else re.sub(r"\s+", " ", raw).strip()
    if re.search(r'(?<!\\)"', raw):
        fail(f'{where}: an unescaped " inside the text is not converted')
    out, i = [], 0
    while i < len(raw):
        c = raw[i]
        if c == "\\" and i + 1 < len(raw):
            n = raw[i + 1]
            if n == "n":
                out.append("\n"); i += 2
            elif n == "t":
                out.append("\t"); i += 2
            elif n == "u":
                if not re.fullmatch(r"[0-9A-Fa-f]{4}", raw[i + 2:i + 6]):
                    fail(f"{where}: \\u must be followed by four hexadecimal digits")
                out.append(chr(int(raw[i + 2:i + 6], 16))); i += 6
            else:
                out.append(n); i += 2      # \' \" \@ \? \\
        else:
            out.append(c); i += 1
    return "".join(out)


def for_ios(text, where):
    """Android's placeholders as iOS reads them."""
    def swap(m):
        index, kind = m.group(1), m.group(2)
        if kind == "%":
            return "%%"
        return "%" + (index + "$" if index else "") + ("@" if kind == "s" else "lld")
    if "%" in PLACEHOLDER.sub("", text):
        fail(f"{where}: a '%' that is not %s, %d, %n$s, %n$d or %%")
    numbered = {bool(m.group(1)) for m in PLACEHOLDER.finditer(text) if m.group(2) != "%"}
    if len(numbered) > 1:
        fail(f"{where}: numbered and unnumbered placeholders in one text")
    return PLACEHOLDER.sub(swap, text)


def load(path):
    """{key: text} and {key: {quantity: text}} of one strings.xml."""
    strings, plurals = {}, {}
    for el in ET.parse(path).getroot():
        name = el.get("name")
        where = f"{path.relative_to(ROOT)}: {name}"
        if el.tag == "string":
            strings[name] = for_ios(text_of(el, where), where)
        elif el.tag == "plurals":
            plurals[name] = {item.get("quantity"): for_ios(text_of(item, where), where) for item in el.findall("item")}
            if "other" not in plurals[name]:
                fail(f"{where}: a plural needs the quantity \"other\"")
    return strings, plurals


def languages(res):
    """{language: folder} of the values folders that hold a strings.xml; `values` is en."""
    found = {}
    for d in sorted(res.iterdir()):
        if not (d / "strings.xml").is_file():
            continue
        if d.name == "values":
            found["en"] = d
        else:
            m = re.fullmatch(r"values-([a-z]{2,3})", d.name)
            if not m:
                fail(f"{d.relative_to(ROOT)}: only values and values-<language> are converted (no region or other qualifier)")
            found[m.group(1)] = d
    return found


def unit(value):
    return {"stringUnit": {"state": "translated", "value": value}}


def entry(per_language, plural):
    localizations = {}
    for lang in sorted(per_language):
        value = per_language[lang]
        if plural:
            localizations[lang] = {"variations": {"plural": {q: unit(value[q]) for q in sorted(value)}}}
        else:
            localizations[lang] = unit(value)
    return {"extractionState": "manual", "localizations": localizations}


def catalog(strings):
    body = {"sourceLanguage": "en", "strings": {k: strings[k] for k in sorted(strings)}, "version": "1.0"}
    # Xcode's own layout (" : "), so that opening the file in Xcode does not rewrite it.
    return json.dumps(body, ensure_ascii=False, indent=2, separators=(",", " : ")) + "\n"


def build():
    wanted = [l.strip() for l in KEYS.read_text(encoding="utf-8").splitlines() if l.strip() and not l.startswith("#")]
    if len(set(wanted)) != len(wanted):
        fail(f"{KEYS.relative_to(ROOT)}: a key is listed twice")
    android_langs, ios_langs = languages(ANDROID), languages(IOS_STRINGS)
    if set(android_langs) != set(ios_langs):
        fail(f"languages differ: Android has {sorted(android_langs)}, ios/strings has {sorted(ios_langs)}")
    localizable, info = {}, {}
    collected = {}                        # key -> (plural?, {lang: value})
    # A text Android marks translatable="false" (an address) is only in values/; every language takes it from there.
    english = load(android_langs["en"] / "strings.xml")[0]
    fixed = {el.get("name") for el in ET.parse(android_langs["en"] / "strings.xml").getroot() if el.tag == "string" and el.get("translatable") == "false"}
    for lang in android_langs:
        strings, plurals = load(android_langs[lang] / "strings.xml")
        for key in wanted:
            if key in strings:
                collected.setdefault(key, (False, {}))[1][lang] = strings[key]
            elif key in fixed:
                collected.setdefault(key, (False, {}))[1][lang] = english[key]
            elif key in plurals:
                collected.setdefault(key, (True, {}))[1][lang] = plurals[key]
            else:
                fail(f"{key}: listed in {KEYS.relative_to(ROOT)}, not in {(android_langs[lang] / 'strings.xml').relative_to(ROOT)}")
        own, own_plurals = load(ios_langs[lang] / "strings.xml")
        for key, value in own.items():
            if key in wanted:
                fail(f"{key}: in both the Android list and ios/strings")
            collected.setdefault(key, (False, {}))[1][lang] = value
        for key, value in own_plurals.items():
            collected.setdefault(key, (True, {}))[1][lang] = value
    for key, (plural, per_language) in collected.items():
        if set(per_language) != set(android_langs):
            fail(f"{key}: missing in {sorted(set(android_langs) - set(per_language))}")
        if len({isinstance(v, dict) for v in per_language.values()}) > 1:
            fail(f"{key}: a plural in one language and a plain text in another")
        localizable[key] = entry(per_language, plural)
        if key in INFO_PLIST:
            info[INFO_PLIST[key]] = entry(per_language, plural)
    # The Xcode project must know every language, or the built app leaves it out.
    project = (ROOT / "ios" / "Zangbundel.xcodeproj" / "project.pbxproj").read_text(encoding="utf-8")
    regions = re.search(r"knownRegions = \(([^)]*)\)", project)
    known = set(re.findall(r"[A-Za-z-]+", regions.group(1))) if regions else set()
    absent = sorted(set(android_langs) - known)
    if absent:
        fail(f"not in knownRegions of ios/Zangbundel.xcodeproj/project.pbxproj: {', '.join(absent)}")
    base = re.findall(r'INFOPLIST_KEY_NSBluetoothAlwaysUsageDescription = "([^"]*)";', project)
    english = collected["ios_bluetooth_usage"][1]["en"]
    if any(b != english for b in base):
        fail("INFOPLIST_KEY_NSBluetoothAlwaysUsageDescription in the Xcode project differs from the English ios_bluetooth_usage")
    used = set()
    for swift in sorted(IOS_APP.rglob("*.swift")):
        used |= set(SWIFT_KEY.findall(swift.read_text(encoding="utf-8")))
    missing = sorted(used - set(localizable))
    if missing:
        fail(f"asked for in the Swift sources and not in the catalog: {', '.join(missing)}")
    unused = sorted(set(localizable) - used)
    return {"Localizable.xcstrings": catalog(localizable), "InfoPlist.xcstrings": catalog(info)}, sorted(android_langs), unused


def main(argv):
    if argv not in ([], ["--check"]):
        print(__doc__.strip(), file=sys.stderr)
        return 2
    files, langs, unused = build()
    stale = []
    for name, text in files.items():
        path = IOS_APP / name
        if argv:
            if not path.is_file() or path.read_bytes() != text.encode("utf-8"):
                stale.append(name)
        else:
            path.write_bytes(text.encode("utf-8"))      # bytes: the same file on every system
    for key in unused:
        print(f"note: {key} is in the catalog and no Swift source asks for it")
    if stale:
        print(f"FAIL: out of step with the string files: {', '.join(stale)}. Run python3 scripts/ios-strings.py")
        return 1
    verb = "PASS: ios/Zangbundel matches" if argv else "Wrote ios/Zangbundel from"
    print(f"{verb} the string files: {', '.join(langs)}; {sum(t.count('extractionState') for t in files.values())} keys")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
