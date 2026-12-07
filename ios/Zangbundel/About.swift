// SPDX-License-Identifier: Apache-2.0
import SwiftUI

/// One entry of the home screen's icon row (guiDesign D-21): the icon with its name under it, small, 48 points
/// at least, as on Android. The label of a link that opens the screen.
struct IconEntry: View {
    let icon: String
    let label: String

    var body: some View {
        // As Android's: a filled icon 28 across, the name in Material's small label.
        VStack(spacing: 0) {
            Image(systemName: icon).resizable().scaledToFit().frame(width: 28, height: 28)
            Text(label).font(Typography.font(11, .caption2, .medium)).lineLimit(1)
        }
        .padding(.horizontal, 4).padding(.vertical, 8)
        .foregroundStyle(Palette.white)
        .frame(minWidth: 64, minHeight: 48)
        .contentShape(Rectangle())
    }
}

/// D-94: a full screen of Android's configuration family: the backdrop, the title in Android's headline at the top,
/// then panels and buttons 12 apart and `margin` from the edges, scrolling. The way back is iOS's own control at the
/// top-left, in white, which keeps the swipe from the screen's left edge; Android has the phone's back button.
struct ConfigurationPage<Content: View>: View {
    let title: String
    var margin: CGFloat = 16
    @ViewBuilder var content: Content

    var body: some View {
        ConfigurationScreen {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    Text(title).font(Typography.headlineMedium).accessibilityAddTraits(.isHeader)
                    content
                }
                .padding(margin)
                .frame(maxWidth: 560, alignment: .leading)
                .frame(maxWidth: .infinity)
            }
            .tint(Palette.fireOrange)
        }
        .navigationBarTitleDisplayMode(.inline)
        .toolbarBackground(.hidden, for: .navigationBar)
        .tint(Palette.white)
    }
}

extension View {
    /// A block of body text the full width on its panel (D-14), 16 inside, as Android's `textPanel().padding(16.dp)`.
    func panel() -> some View {
        frame(maxWidth: .infinity, alignment: .leading).padding(16).textPanel()
    }
}

/// *Instellingen* (FR-SING-01, guiDesign D-44, D-94), as Android's: the group *Zingen* with the singer's name for the
/// leader, optional, never filled in by the app, saved as it is typed. The field asks iOS for no content type and no
/// corrections, so the keyboard does not offer the name from the user's contact card (assessment SP-49). Android's
/// *Taal* comes with the language choice (to-do); *Statistieken* and *Alle gegevens verwijderen* are Android's only.
struct SettingsView: View {
    @State private var name = SingerSettings.name()
    @State private var note = ""
    @FocusState private var typing: Bool

    var body: some View {
        ConfigurationPage(title: L("settings_title")) {
            Text(L("settings_singing")).font(Typography.titleMedium).accessibilityAddTraits(.isHeader)
            VStack(alignment: .leading, spacing: 8) {
                OutlinedField(label: L("settings_name"), text: $name, hint: L("settings_name_hint"), focus: $typing)
                    .textContentType(nil)
                    .autocorrectionDisabled()
                    .textInputAutocapitalization(.words)
                    .submitLabel(.done)
                    .onChange(of: name) { _, typed in
                        guard let kept = SingerSettings.setName(typed) else { note = L("ios_name_save_failed"); return }
                        // The field shows what the leader gets, except a space still being typed at the end.
                        if kept != typed.trimmingCharacters(in: .whitespaces) { name = kept }
                        note = L("settings_name_saved")
                    }
                if !note.isEmpty { Text(note).font(Typography.bodyMedium).lineSpacing(3).foregroundStyle(Palette.fireOrange) }
                Text(L("settings_name_note") + " " + L("ios_name_clear")).font(Typography.bodySmall).lineSpacing(2).foregroundStyle(Palette.offWhite)
            }
            .panel()
        }
        .coveredInBackground("name")
    }
}

/// *Over* (FR-GEN-07, guiDesign section 7, D-86 as far as it holds on iOS, D-94), as Android's: the name, version and
/// build, that it is free software and carries no lyrics, the source repository as a link; then the privacy screen
/// (FR-GEN-08) and the manual as outlined buttons. No libraries, signing fingerprint, install link or update check:
/// the iOS app has no libraries, is signed by Apple and makes no network connection (architecture A-34).
struct AboutView: View {
    private var version: String { Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "" }
    private var build: Int { Int(Bundle.main.object(forInfoDictionaryKey: "CFBundleVersion") as? String ?? "") ?? 0 }

    var body: some View {
        ConfigurationPage(title: L("about_title")) {
            VStack(alignment: .leading, spacing: 0) {
                Text(L("app_name")).font(Typography.titleLarge)
                Text(L("about_version", version, build))
                Text(L("about_free")).font(Typography.bodySmall).lineSpacing(2).foregroundStyle(Palette.offWhite).padding(.top, 8)
                // Section 7: the source as a link in this panel, handed to the browser (SP-32); the app does not go online.
                if let source = URL(string: L("about_source_url")) {
                    Link(destination: source) {
                        Text(L("about_source_url").replacingOccurrences(of: "https://", with: ""))
                            .font(Typography.bodySmall).lineSpacing(2).underline().foregroundStyle(Palette.fireOrange)
                            .frame(minHeight: 48).contentShape(Rectangle())
                    }
                    .padding(.vertical, -4)
                }
            }
            .panel()
            NavigationLink(L("settings_privacy")) { PrivacyView() }.buttonStyle(OutlinedButtonStyle())
            if let manual = URL(string: L("about_manual_url")) {
                Link(L("about_manual"), destination: manual).buttonStyle(OutlinedButtonStyle())
            }
            Text(L("about_links_note")).font(Typography.bodySmall).lineSpacing(2).foregroundStyle(Palette.offWhite)
        }
    }
}

/// *Je gegevens* (FR-GEN-08, assessment SP-07, D-94), as Android's: on the backdrop, a panel per part with its heading.
/// What the iPhone app sends, its internet use, what it keeps and how to delete it, and location, in the UI language:
/// Android's headings with the iPhone's own sentences, as it only sings (it sends only to the leader), has no
/// libraries, no network and no "remove all data".
struct PrivacyView: View {
    var body: some View {
        ConfigurationPage(title: L("privacy_title"), margin: 24) {
            part(L("privacy_sends_title"), L("ios_privacy_sends"))
            part(L("privacy_internet_title"), L("ios_privacy_internet"))
            part(L("privacy_keeps_title"), L("ios_privacy_keeps"))
            part(L("privacy_delete_title"), L("ios_privacy_delete"))
            part(L("privacy_location_title"), L("ios_privacy_location"))
        }
    }

    private func part(_ title: String, _ text: String) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title).font(Typography.titleMedium).accessibilityAddTraits(.isHeader)
            Text(text)
        }
        .panel()
    }
}
