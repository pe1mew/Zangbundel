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
        // The back control as a chevron only: its word would be in the phone's language, not the app's (D-95).
        .toolbarRole(.editor)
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
/// *Taal* first (D-95); *Statistieken* and *Alle gegevens verwijderen* are Android's only.
struct SettingsView: View {
    @State private var name = SingerSettings.name()
    /// The key of the note under the field, so that it follows a change of language.
    @State private var note: String?
    @FocusState private var typing: Bool

    var body: some View {
        ConfigurationPage(title: L("settings_title")) {
            // D-76, D-95 (FR-LANG-03): first, so it is found also by someone who cannot read the current language.
            Text(L("settings_language")).font(Typography.titleMedium).accessibilityAddTraits(.isHeader)
            LanguageMenu().panel()
            Text(L("settings_singing")).font(Typography.titleMedium).accessibilityAddTraits(.isHeader)
            VStack(alignment: .leading, spacing: 8) {
                OutlinedField(label: L("settings_name"), text: $name, hint: L("settings_name_hint"), focus: $typing)
                    .textContentType(nil)
                    .autocorrectionDisabled()
                    .textInputAutocapitalization(.words)
                    .submitLabel(.done)
                    .onChange(of: name) { _, typed in
                        guard let kept = SingerSettings.setName(typed) else { note = "ios_name_save_failed"; return }
                        // The field shows what the leader gets, except a space still being typed at the end.
                        if kept != typed.trimmingCharacters(in: .whitespaces) { name = kept }
                        note = "settings_name_saved"
                    }
                if let note { Text(L(note)).font(Typography.bodyMedium).lineSpacing(3).foregroundStyle(Palette.fireOrange) }
                Text(L("settings_name_note") + " " + L("ios_name_clear")).font(Typography.bodySmall).lineSpacing(2).foregroundStyle(Palette.offWhite)
            }
            .panel()
        }
        .coveredInBackground("name")
    }
}

/// *Over* (FR-GEN-07, guiDesign section 7, D-86 as far as it holds on iOS, D-94), as Android's: the name, version and
/// build, that it is free software and carries no lyrics, that it comes without warranty or liability (D-96), the source
/// repository and the licence as links; then the privacy screen
/// (FR-GEN-08) and the manual as outlined buttons, with the update check between (D-86, D-95). No libraries, signing
/// fingerprint or install link: the iOS app has no libraries and is signed by Apple (architecture A-34).
struct AboutView: View {
    private var version: String { Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "" }
    private var build: Int { Int(Bundle.main.object(forInfoDictionaryKey: "CFBundleVersion") as? String ?? "") ?? 0 }

    var body: some View {
        ConfigurationPage(title: L("about_title")) {
            VStack(alignment: .leading, spacing: 0) {
                Text(L("app_name")).font(Typography.titleLarge)
                Text(L("about_version", version, build))
                Text(L("about_free")).font(Typography.bodySmall).lineSpacing(2).foregroundStyle(Palette.offWhite).padding(.top, 8)
                // D-96: no warranty and no liability, as far as the law allows (the licence's sections 7 and 8).
                Text(L("about_warranty")).font(Typography.bodySmall).lineSpacing(2).foregroundStyle(Palette.offWhite).padding(.top, 4)
                // Section 7: the source as a link in this panel, handed to the browser (SP-32); the app does not go online.
                if let source = URL(string: L("about_source_url")) {
                    Link(destination: source) {
                        Text(L("about_source_url").replacingOccurrences(of: "https://", with: ""))
                            .font(Typography.bodySmall).lineSpacing(2).underline().foregroundStyle(Palette.fireOrange)
                            .frame(minHeight: 48).contentShape(Rectangle())
                    }
                    .padding(.vertical, -4)
                }
                // D-96: the licence itself, in the browser.
                if let licence = URL(string: L("about_licence_url")) {
                    Link(destination: licence) {
                        Text(L("about_licence"))
                            .font(Typography.bodySmall).lineSpacing(2).underline().foregroundStyle(Palette.fireOrange)
                            .frame(minHeight: 48).contentShape(Rectangle())
                    }
                    .padding(.vertical, -4)
                }
            }
            .panel()
            UpdateCheckView(installed: version)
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
/// Android's headings with the iPhone's own sentences, as it only sings (it sends only to the leader, and asks GitHub
/// for the latest version only on a tap on *Over*, D-95), has no libraries and no "remove all data".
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
            Text(boldNames(text))
        }
        .panel()
    }
}

/// D-76, D-95: Android's language field, one line showing the choice, a tap opening the list: *Automatisch* and the
/// app's languages, each in its own name. A choice shows at once in every screen and is kept.
private struct LanguageMenu: View {
    @State private var failed = false

    var body: some View {
        let language = AppLanguage.shared
        VStack(alignment: .leading, spacing: 8) {
            Menu {
                Button(L("settings_language_auto")) { choose(nil) }
                ForEach(AppLanguage.all, id: \.self) { tag in Button(AppLanguage.ownName(tag)) { choose(tag) } }
            } label: {
                HStack(spacing: 12) {
                    Text(language.tag.map(AppLanguage.ownName) ?? L("settings_language_auto"))
                        .multilineTextAlignment(.leading).lineLimit(2)
                    Spacer(minLength: 0)
                    Image(systemName: "arrowtriangle.down.fill").font(.system(size: 10))
                }
                .foregroundStyle(Palette.white)
                .padding(.horizontal, 16)
                .frame(maxWidth: .infinity, minHeight: 56, alignment: .leading)
                .overlay(RoundedRectangle(cornerRadius: 4).strokeBorder(outline, lineWidth: 1))
                .contentShape(Rectangle())
            }
            .accessibilityLabel(L("settings_language"))
            .accessibilityValue(language.tag.map(AppLanguage.ownName) ?? L("settings_language_auto"))
            if failed { Text(L("ios_name_save_failed")).font(Typography.bodySmall).lineSpacing(2).foregroundStyle(Palette.fireOrange) }
        }
    }

    private func choose(_ tag: String?) {
        failed = !AppLanguage.shared.choose(tag)
    }
}

/// D-86, D-95 [FR-GEN-09], SP-54, as Android's: the button, the line that it needs the internet, and after a tap the
/// answer; with a newer release, a button to the App Store. The answer lives only as long as the screen: leaving
/// *Over* cancels a check still running, so no request is under way once a campfire can be joined (FR-GEN-09, G-13).
private struct UpdateCheckView: View {
    let installed: String
    @State private var checking = false
    @State private var result: UpdateCheck.Result?
    @State private var task: Task<Void, Never>?

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Button(checking ? L("about_update_checking") : L("about_update_check")) {
                checking = true
                result = nil
                task = Task {
                    let answer = await UpdateCheck.check(installed: installed)
                    if Task.isCancelled { return }
                    result = answer
                    checking = false
                }
            }
            .buttonStyle(OutlinedButtonStyle())
            .disabled(checking)
            Text(L("about_update_note")).font(Typography.bodySmall).lineSpacing(2).foregroundStyle(Palette.offWhite)
            switch result {
            case let .newer(latest, mine):
                Text(L("about_update_newer", latest, mine)).padding(.top, 4)
                // The App Store's own page, a fixed address; nothing from GitHub's answer is opened (SP-54).
                Link(L("ios_update_open_appstore"), destination: UpdateCheck.storePage).buttonStyle(OutlinedButtonStyle())
            case let .current(latest): Text(L("about_update_current", latest)).padding(.top, 4)
            case let .ahead(mine, latest): Text(L("about_update_ahead", mine, latest)).padding(.top, 4)
            case .unreachable: Text(L("about_update_unreachable")).padding(.top, 4)
            case nil: EmptyView()
            }
        }
        .accessibilityElement(children: .contain)
        .onDisappear { task?.cancel(); task = nil; checking = false }
    }
}
