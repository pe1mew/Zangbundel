// SPDX-License-Identifier: Apache-2.0
import SwiftUI

/// One entry of the home screen's icon row (guiDesign D-21): the icon with its name under it, small, 48 points
/// at least, as on Android.
struct IconEntry: View {
    let icon: String
    let label: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            VStack(spacing: 4) {
                Image(systemName: icon).font(.system(size: 24))
                Text(label).font(.system(size: 11)).lineLimit(1)
            }
            .foregroundStyle(Palette.white)
            .frame(minWidth: 64, minHeight: 48)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}

/// *Over* (FR-GEN-07, guiDesign D-86 as far as it holds on iOS): the app's name and version, that it is free
/// software and carries no lyrics, the privacy screen (FR-GEN-08) and the manual. No libraries and no update
/// check: the iOS app has neither libraries nor a network connection (architecture A-34).
struct AboutView: View {
    @Environment(\.dismiss) private var dismiss

    private var version: String { Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "" }
    private var build: Int { Int(Bundle.main.object(forInfoDictionaryKey: "CFBundleVersion") as? String ?? "") ?? 0 }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    Text(L("app_name")).font(.title3.bold())
                    Text(L("about_version", version, build))
                    Text(L("about_free")).font(.footnote).foregroundStyle(.secondary)
                }
                Section {
                    NavigationLink(L("settings_privacy")) { PrivacyView() }
                    if let url = URL(string: L("about_manual_url")) {
                        Link(L("about_manual"), destination: url)
                            .tint(Palette.fireOrangeLight)
                    }
                } footer: {
                    Text(L("about_links_note"))
                }
            }
            .navigationTitle(L("about_title"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button(L("settings_name_done")) { dismiss() } } }
        }
    }
}

/// *Je gegevens* (FR-GEN-08, assessment SP-07): what the iPhone app sends, its internet use, what it keeps and how to
/// delete it, and location, in the UI language. Android's headings with the iPhone's own sentences: it only sings
/// (it sends only to the leader), has no libraries, no network and no "remove all data".
struct PrivacyView: View {
    var body: some View {
        Form {
            part(L("privacy_sends_title"), L("ios_privacy_sends"))
            part(L("privacy_internet_title"), L("ios_privacy_internet"))
            part(L("privacy_keeps_title"), L("ios_privacy_keeps"))
            part(L("privacy_delete_title"), L("ios_privacy_delete"))
            part(L("privacy_location_title"), L("ios_privacy_location"))
        }
        .navigationTitle(L("privacy_title"))
        .navigationBarTitleDisplayMode(.inline)
    }

    private func part(_ title: String, _ text: String) -> some View {
        Section(title) { Text(text) }
    }
}
