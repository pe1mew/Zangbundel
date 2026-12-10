// SPDX-License-Identifier: Apache-2.0
import SwiftUI

/// The iOS app (architecture A-29, A-30): a singer can find campfires nearby, join an open one and read the
/// song the leader sends. Debug builds also have the conformance corpus and the radio probe behind *Test*.
@main
struct ZangbundelApp: App {
    /// D-05: the welcome screen once while the app stays in memory; the app's struct lives as long as the process.
    @State private var welcomed = false
    @Environment(\.scenePhase) private var phase

    var body: some Scene {
        WindowGroup {
            ZStack {
                screens
                if !welcomed {
                    WelcomeView { withAnimation(.easeOut(duration: 0.2)) { welcomed = true } }.transition(.opacity)
                }
            }
            .preferredColorScheme(.dark)
            // D-94: the app's accent is fire orange, so what stays an iOS control takes Android's colour.
            .tint(Palette.fireOrange)
            // Assessment SP-53 (c): screens with typed data are covered as the app leaves the foreground.
            .onChange(of: phase) { _, now in PrivacyCover.shared.phase(now) }
            // guiDesign D-35: the home screen takes a join link, joins it once it can, and says when a valid one came,
            // which skips the welcome screen.
            .onOpenURL { url in JoinLinkInbox.shared.receive(url) }
            // A universal link from the camera comes as a web-browsing activity; taken the same way.
            .onContinueUserActivity(NSUserActivityTypeBrowsingWeb) { activity in
                if let url = activity.webpageURL { JoinLinkInbox.shared.receive(url) }
            }
            .onChange(of: JoinLinkInbox.shared.skipWelcome) { _, skip in if skip { welcomed = true } }
        }
    }

    @ViewBuilder private var screens: some View {
#if DEBUG
            // `-probe listen|send|ruler` starts the radio probe at once, so a run can be driven from the Mac.
            if let i = CommandLine.arguments.firstIndex(of: "-probe"), i + 1 < CommandLine.arguments.count {
                NavigationStack { RadioProbeView(script: CommandLine.arguments[i + 1]) }
            } else {
                SingerHomeView()
            }
#else
            SingerHomeView()
#endif
    }
}
