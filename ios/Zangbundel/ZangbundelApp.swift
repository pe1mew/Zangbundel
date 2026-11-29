// SPDX-License-Identifier: Apache-2.0
import SwiftUI

/// The iOS app, so far a development shell (architecture A-29): it links the shared core and runs the
/// conformance corpus through it on this device. No Bluetooth, no network, no storage, no permission.
@main
struct ZangbundelApp: App {
    var body: some Scene {
        WindowGroup {
#if DEBUG
            // `-probe listen|send|ruler` starts the radio probe at once, so a run can be driven from the Mac.
            if let i = CommandLine.arguments.firstIndex(of: "-probe"), i + 1 < CommandLine.arguments.count {
                NavigationStack { RadioProbeView(script: CommandLine.arguments[i + 1]) }
            } else {
                ConformanceView()
            }
#else
            ConformanceView()
#endif
        }
    }
}
