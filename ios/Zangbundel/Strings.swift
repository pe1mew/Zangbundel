// SPDX-License-Identifier: Apache-2.0
import Foundation
import Observation

/// A text of the app in its language, by the key it has in the Android string files (architecture A-33): the
/// language chosen on *Instellingen* (guiDesign D-95), or the phone's when none is chosen. The catalog
/// `Localizable.xcstrings` is written by `scripts/ios-strings.py`; a key not in it shows as the key.
///
/// It reads `AppLanguage.shared.tag`, so a SwiftUI view that shows a text is drawn again when the choice changes.
func L(_ key: String, _ arguments: CVarArg...) -> String {
    // Always through the formatter, also without arguments: a text may hold "%%", which is one percent sign.
    // Without a locale, as Android's String.format does with %d: a number gets no thousands separators, so the build
    // number reads 2026120502, not 2.026.120.502 (D-94, found 2026-12-07).
    String(format: NSLocalizedString(key, bundle: AppLanguage.shared.bundle, comment: ""), locale: nil, arguments: arguments)
}

/// A text with the parts between `**` bold (guiDesign D-97): the name of a button or screen in an explanatory text,
/// as `scripts/ios-strings.py` writes Android's `<b>`. Not Markdown: a lone `*`, as in *Sänger\*innen*, stays as it is,
/// and nothing else is read as markup.
func boldNames(_ text: String) -> AttributedString {
    var out = AttributedString()
    for (i, part) in text.components(separatedBy: "**").enumerated() {
        var piece = AttributedString(part)
        if i % 2 == 1 { piece.inlinePresentationIntent = .stronglyEmphasized }
        out += piece
    }
    return out
}

/// The app's language (guiDesign D-76, D-95; FR-LANG-03), as on Android: automatic (the phone's, English when the
/// app does not have it) or one of the app's languages, kept beside the name (`SingerSettings`).
@Observable final class AppLanguage {
    static let shared = AppLanguage()

    /// The app's languages in Android's order (`app_languages`): Dutch first (D-76), then English and German.
    static let all = ["nl", "en", "de"].filter { Bundle.main.localizations.contains($0) }

    /// Nil is automatic.
    private(set) var tag: String?
    @ObservationIgnored private var bundles: [String: Bundle] = [:]

    private init() {
        let stored = SingerSettings.language()
        tag = stored.flatMap { Self.all.contains($0) ? $0 : nil }
    }

    /// The language the app shows now: the chosen one, or the one iOS picked from the phone's languages.
    var shown: String { tag ?? Bundle.main.preferredLocalizations.first ?? "en" }

    /// The strings of the chosen language, or the app's bundle (iOS's own choice) when automatic.
    var bundle: Bundle {
        guard let tag else { return .main }
        if let known = bundles[tag] { return known }
        let found = Bundle.main.path(forResource: tag, ofType: "lproj").flatMap(Bundle.init(path:)) ?? .main
        bundles[tag] = found
        return found
    }

    /// Chooses `tag` (nil for automatic) and keeps it; false when it could not be kept (it holds until the app closes).
    @discardableResult
    func choose(_ tag: String?) -> Bool {
        let tag = tag.flatMap { Self.all.contains($0) ? $0 : nil }
        self.tag = tag
        return SingerSettings.setLanguage(tag)
    }

    /// A language in its own name, so it is found whatever the app's language is: *Nederlands*, *English*, *Deutsch*.
    static func ownName(_ tag: String) -> String {
        let locale = Locale(identifier: tag)
        return (locale.localizedString(forLanguageCode: tag) ?? tag).capitalized(with: locale)
    }
}
