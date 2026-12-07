// SPDX-License-Identifier: Apache-2.0
import Foundation

/// A text of the app in the phone's language, by the key it has in the Android string files (architecture A-33).
/// The catalog `Localizable.xcstrings` is written by `scripts/ios-strings.py`; a key not in it shows as the key.
func L(_ key: String, _ arguments: CVarArg...) -> String {
    // Always through the formatter, also without arguments: a text may hold "%%", which is one percent sign.
    // Without a locale, as Android's String.format does with %d: a number gets no thousands separators, so the build
    // number reads 2026120502, not 2.026.120.502 (D-94, found 2026-12-07).
    String(format: NSLocalizedString(key, comment: ""), locale: nil, arguments: arguments)
}
