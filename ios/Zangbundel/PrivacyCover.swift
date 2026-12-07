// SPDX-License-Identifier: Apache-2.0
import SwiftUI
import UIKit

/// Assessment SP-53, option (c), the owner's choice of 2026-12-05: iOS keeps a picture of the app's last screen for
/// the app switcher, in the app's own folder. While a screen with something the singer typed is open (the name on
/// *Instellingen*, a join code in either code dialog), the app covers itself with the launch artwork as it leaves
/// the foreground, so that picture shows the artwork instead. The lyric page is not covered (option (a)).
///
/// The cover is a window of its own above everything the app draws, its own dialogs (D-94) and sheets included.
@MainActor
final class PrivacyCover {
    static let shared = PrivacyCover()

    private var reasons = Set<String>()
    private var window: UIWindow?

    /// Whether the screen named [reason] is open now.
    func set(_ reason: String, _ open: Bool) {
        if open { reasons.insert(reason) } else { reasons.remove(reason) }
    }

    /// Covers when the app leaves the foreground with such a screen open; uncovers when it is in front again.
    func phase(_ phase: ScenePhase) {
        if phase == .active {
            window?.isHidden = true
            window = nil
        } else if !reasons.isEmpty && window == nil {
            show()
        }
    }

    private func show() {
        guard let scene = UIApplication.shared.connectedScenes.compactMap({ $0 as? UIWindowScene }).first else { return }
        let cover = UIWindow(windowScene: scene)
        cover.windowLevel = .alert + 1
        cover.rootViewController = UIHostingController(rootView: CoverView())
        cover.isHidden = false
        window = cover
    }
}

/// The launch screen's look: the backdrop, the artwork in the middle, nothing typed.
private struct CoverView: View {
    var body: some View {
        ConfigurationScreen {
            Image("LaunchArtwork").resizable().frame(width: 220, height: 220)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .ignoresSafeArea()
        }
        .preferredColorScheme(.dark)
        .accessibilityHidden(true)
    }
}

extension View {
    /// Tells [PrivacyCover] that the screen named [reason] is open while [open] holds and this view is shown.
    func coveredInBackground(_ reason: String, while open: Bool = true) -> some View {
        onAppear { PrivacyCover.shared.set(reason, open) }
            .onChange(of: open) { _, now in PrivacyCover.shared.set(reason, now) }
            .onDisappear { PrivacyCover.shared.set(reason, false) }
    }
}
