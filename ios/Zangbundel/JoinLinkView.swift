// SPDX-License-Identifier: Apache-2.0
import Observation
import SwiftUI
import ZangbundelCore

/// A join link handed to the app (ble-protocol 6.5, guiDesign D-35): the QR code's `https` address, opened from the
/// camera as a universal link, or the `zangbundel://j/…` form the join page's button opens.
/// It waits here until the singer's session can use it: Bluetooth on, no campfire joined.
/// Kept in memory only, never on disk; the link holds the leader's key and maybe the join code (assessment SP-55).
@Observable final class JoinLinkInbox {
    static let shared = JoinLinkInbox()
    private init() {}

    /// The link that came last and is not yet used; a newer one replaces it.
    var pending: String?
    /// Set once a valid link came: the welcome screen is skipped (D-35).
    var skipWelcome = false

    /// Takes a URL iOS opened the app with: the app's own join scheme, or the join page's address, which iOS hands
    /// to the app as a universal link when the camera opens the QR code (Associated Domains). Anything else is
    /// ignored; what is taken is checked by the shared parser before it is used.
    func receive(_ url: URL) {
        let page = url.scheme == "https" && url.host == "pe1mew.github.io" && url.port == nil
            && (url.path == "/Zangbundel/j" || url.path.hasPrefix("/Zangbundel/j/"))
        #if DEBUG
        // Never the link itself (assessment SP-55): its form only.
        print("singer: a URL came, scheme \(url.scheme ?? "-"), \(page || url.scheme == "zangbundel" ? "taken" : "ignored"), fragment \(url.fragment == nil ? "none" : "present")")
        #endif
        guard url.scheme == "zangbundel" || page else { return }
        pending = url.absoluteString
    }
}

/// The joining screen after a join link (guiDesign D-35, FR-GATH-19, FR-GATH-20), as Android's `JoiningScreen`: the
/// name and the two words, and one status line: *Kampvuur zoeken…* until the campfire is heard, *Gevonden,
/// controleren…* until its signed state is in. A state the link's key did not sign says *Dit is niet het kampvuur van
/// de QR-code* and offers only *Naar start*. After a minute without the campfire it offers *Opnieuw zoeken* and *Naar
/// start*; the session never stops looking meanwhile.
struct JoiningView: View {
    @ObservedObject var model: SingerModel
    @State private var now = Date()
    @State private var code = ""
    private let tick = Timer.publish(every: 0.5, on: .main, in: .common).autoconnect()

    /// D-35: how long the screen looks before it offers to search again.
    private static let searchFor: TimeInterval = 60

    var body: some View {
        let session = model.session
        let campfire = session.joined
        let waitedLong = !session.found && now.timeIntervalSince(model.linkSince) >= Self.searchFor
        ConfigurationScreen {
            VStack(spacing: 0) {
                VStack(alignment: .leading, spacing: 8) {
                    Text(L("joining_title")).font(Typography.titleMedium).accessibilityAddTraits(.isHeader)
                    Text(campfire.map(campfireName) ?? "").font(Typography.font(24, .title3))
                    if let campfire, !campfire.name.isEmpty {
                        Text(fingerprintText(campfire)).foregroundStyle(Palette.offWhite)
                    }
                    Spacer().frame(height: 8)
                    if session.notTheCampfire {
                        Text("⚠ " + L("joining_not_this")).foregroundStyle(Palette.fireOrangeLight)
                    } else {
                        HStack(spacing: 12) {
                            ProgressView().tint(Palette.fireOrange).scaleEffect(0.9).frame(width: 18, height: 18)
                            Text(session.found ? L("joining_found") : L("joining_searching"))
                        }
                        if !session.found {
                            Text(L("joining_closer")).font(Typography.bodySmall).lineSpacing(2).foregroundStyle(Palette.offWhite)
                        }
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(16).textPanel()
                .accessibilityElement(children: .combine)
                Spacer().frame(height: 16)
                if waitedLong && !session.notTheCampfire {
                    Button(L("joining_again")) { model.linkSince = Date() }.buttonStyle(PrimaryButtonStyle())
                    Spacer().frame(height: 8)
                }
                if waitedLong || session.notTheCampfire {
                    Button(L("joining_home")) { session.leave() }.buttonStyle(OutlinedButtonStyle())
                } else {
                    Button(L("cancel")) { session.leave() }
                        .font(Typography.labelLarge).foregroundStyle(Palette.offWhite)
                        .frame(minHeight: 48)
                }
            }
            .padding(24)
            .frame(maxWidth: 560)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .onReceive(tick) { now = $0 }
        // D-26 over D-35, as on Android: a code the leader refused is asked again on this screen; cancelling leaves.
        .coveredInBackground("wrong-code", while: session.status == "wrong_code")
        .appDialog(
            isPresented: session.status == "wrong_code", title: L("code_title", session.joined.map(campfireName) ?? ""), text: L("code_wrong"),
            confirm: DialogButton(label: L("code_join"), enabled: !code.isEmpty) { session.enterCode(code: code); code = "" },
            dismiss: DialogButton(label: L("cancel")) { code = ""; session.leave() },
            onOutside: { code = ""; session.leave() }
        ) { CodeDialogFields(code: $code) }
    }
}
