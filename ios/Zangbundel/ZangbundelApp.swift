// SPDX-License-Identifier: Apache-2.0
import SwiftUI

/// The iOS app, so far a development shell (architecture A-29): it links the shared core and runs the
/// conformance corpus through it on this device. No Bluetooth, no network, no storage, no permission.
@main
struct ZangbundelApp: App {
    var body: some Scene {
        WindowGroup {
            ConformanceView()
        }
    }
}
