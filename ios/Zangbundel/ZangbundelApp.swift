// SPDX-License-Identifier: Apache-2.0
import SwiftUI

/// The iOS app (architecture A-29, A-30): a singer can find campfires nearby, join an open one and read the
/// song the leader sends. Debug builds also have the conformance corpus and the radio probe behind *Test*.
@main
struct ZangbundelApp: App {
    var body: some Scene {
        WindowGroup {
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
}
