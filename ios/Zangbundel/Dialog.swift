// SPDX-License-Identifier: Apache-2.0
import SwiftUI
import ZangbundelCore

// guiDesign D-94: the app's own dialogs, drawn as Android's (Material 3's AlertDialog in the Android app's theme),
// because iOS's alert cannot be restyled. They replace iOS's alerts for the join code, a refused code, leaving and
// the two words; D-91 had chosen iOS's own.

/// One button of a dialog: Material's text button, the label in fire orange, faint while it cannot be used.
struct DialogButton {
    let label: String
    var enabled = true
    let action: () -> Void
}

/// Material 3's surface colours for a dialog on the Android app's dark theme, which leaves them at their defaults.
private enum DialogColors {
    static let container = Color(red: 0x2B / 255.0, green: 0x29 / 255.0, blue: 0x30 / 255.0)
    // Android dims what lies behind a dialog by 60 %, the platform's default for a dialog window.
    static let scrim = Color.black.opacity(0.6)
}

/// A dialog as Android's: a dark card with corners of 28, 24 inside, at least 280 and at most 560 wide; the title
/// left-aligned in Material's small headline, the text under it, then any fields, and the buttons at the right, the
/// confirming one last. A tap beside it, or VoiceOver's escape, does what the dismissing button does.
private struct AppDialog<Fields: View>: View {
    let title: String?
    let text: String
    let confirm: DialogButton
    let dismiss: DialogButton?
    let onOutside: () -> Void
    @ViewBuilder var fields: Fields

    var body: some View {
        ZStack {
            DialogColors.scrim.ignoresSafeArea()
                .onTapGesture(perform: onOutside)
                .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 0) {
                if let title {
                    Text(title).font(Typography.font(24, .title3)).foregroundStyle(Palette.white)
                        .accessibilityAddTraits(.isHeader)
                        .padding(.bottom, 16)
                }
                // As tall as the text while it fits; scrolling when it does not (large text, the number pad up), so
                // the buttons stay on the screen (NFR-ACC-02).
                ViewThatFits(in: .vertical) {
                    message
                    ScrollView { message }
                }
                HStack(spacing: 8) {
                    Spacer(minLength: 0)
                    if let dismiss { button(dismiss) }
                    button(confirm)
                }
                .padding(.top, 20)
            }
            .padding(24)
            .frame(minWidth: 280, maxWidth: 560, alignment: .leading)
            .background(DialogColors.container, in: RoundedRectangle(cornerRadius: 28))
            .padding(.horizontal, 24)
            .accessibilityElement(children: .contain)
            .accessibilityAddTraits(.isModal)
            .accessibilityAction(.escape, onOutside)
        }
        .environment(\.colorScheme, .dark)
        .tint(Palette.fireOrange)
        .transition(.opacity)
    }

    private var message: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(text).font(Typography.bodyMedium).lineSpacing(3).foregroundStyle(Palette.offWhite)
                .frame(maxWidth: .infinity, alignment: .leading)
            fields
        }
    }

    private func button(_ b: DialogButton) -> some View {
        Button(action: b.action) {
            Text(b.label).font(Typography.labelLarge)
                .foregroundStyle(b.enabled ? Palette.fireOrange : Palette.white.opacity(0.38))
                .padding(.horizontal, 12)
                // 40 high as Material's text button, touched over 48 (D-18, NFR-ACC-01).
                .frame(minHeight: 48)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .disabled(!b.enabled)
    }
}

/// Android's outlined text field: the label above the outline (in orange while typing), the hint inside it while it
/// is empty, the outline orange and thicker while typing.
struct OutlinedField: View {
    let label: String
    @Binding var text: String
    var hint: String?
    var focus: FocusState<Bool>.Binding

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(label).font(Typography.bodySmall).lineSpacing(2).foregroundStyle(focus.wrappedValue ? Palette.fireOrange : Palette.offWhite)
            // Without a hint the field stays empty inside: its name is already above it.
            TextField(label, text: $text, prompt: Text(hint ?? "").foregroundStyle(Palette.offWhite.opacity(0.7)))
                .focused(focus)
                .foregroundStyle(Palette.white)
                .padding(.horizontal, 16)
                .frame(minHeight: 56)
                .overlay(RoundedRectangle(cornerRadius: 4).strokeBorder(focus.wrappedValue ? Palette.fireOrange : outline, lineWidth: focus.wrappedValue ? 2 : 1))
        }
    }
}

/// The join code dialog (guiDesign D-26), as Android's `CodeDialog`: the campfire's name in the title, the text (or,
/// after a refusal, that the code was wrong), the field with the number pad, *Meedoen* only with something typed.
/// The field has the keyboard as soon as the dialog shows.
struct CodeDialogFields: View {
    @Binding var code: String
    @FocusState private var typing: Bool

    var body: some View {
        OutlinedField(label: L("code_label"), text: $code, focus: $typing)
            .keyboardType(.numberPad)
            .autocorrectionDisabled()
            .onAppear { typing = true }
            // As Android's field: no white space, at most as many characters as a code can have (the core's rule).
            .onChange(of: code) { _, typed in
                let clean = SingerSession.companion.cleanCode(text: typed)
                if clean != typed { code = clean }
            }
    }
}

extension View {
    /// Shows the app's own dialog over this view while `isPresented` holds (D-94).
    func appDialog<Fields: View>(
        isPresented: Bool, title: String?, text: String, confirm: DialogButton, dismiss: DialogButton?, onOutside: @escaping () -> Void,
        @ViewBuilder fields: () -> Fields = { EmptyView() }
    ) -> some View {
        let content = fields()
        // What lies under the dialog is out of VoiceOver's reach while it shows, as under iOS's alert.
        return accessibilityHidden(isPresented)
        .overlay {
            if isPresented {
                AppDialog(title: title, text: text, confirm: confirm, dismiss: dismiss, onOutside: onOutside) { content }
            }
        }
        .animation(.easeOut(duration: 0.15), value: isPresented)
    }
}
