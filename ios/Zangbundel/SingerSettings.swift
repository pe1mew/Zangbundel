// SPDX-License-Identifier: Apache-2.0
import Foundation
import ZangbundelCore

/// The one thing the iOS app keeps about its user: the name a singer chose for the leader (FR-SING-01).
///
/// It is a small file in the app's own Application Support folder, in a folder iOS is told to leave out of
/// every backup, written with data protection. It is deliberately not in `UserDefaults`, which is copied
/// into iCloud and computer backups, nor in the keychain, which outlives the app's removal
/// (architecture A-32, assessment SP-49). An empty name removes the file.
enum SingerSettings {
    private static var folder: URL? {
        guard let base = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask).first else { return nil }
        return base.appendingPathComponent("private", isDirectory: true)
    }

    private static var file: URL? { folder?.appendingPathComponent("singer-name.txt", isDirectory: false) }

    /// The stored name, or an empty string when there is none or it cannot be read.
    static func name() -> String {
        guard let file, let data = try? Data(contentsOf: file), data.count <= 256, let text = String(data: data, encoding: .utf8) else { return "" }
        return SingerSession.companion.cleanName(text: text)
    }

    /// Keeps `name` as the leader will get it and returns that; an empty one removes the file.
    /// Returns nil when it could not be written or removed.
    @discardableResult
    static func setName(_ name: String) -> String? {
        let clean = SingerSession.companion.cleanName(text: name)
        guard var folder, let file else { return nil }
        do {
            if clean.isEmpty {
                if FileManager.default.fileExists(atPath: file.path) { try FileManager.default.removeItem(at: file) }
                return clean
            }
            try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
            var values = URLResourceValues()
            values.isExcludedFromBackup = true
            try folder.setResourceValues(values)
            try Data(clean.utf8).write(to: file, options: [.atomic, .completeFileProtectionUntilFirstUserAuthentication])
            return clean
        } catch {
            return nil
        }
    }

    /// For the development build's check: whether the file exists and the data protection iOS reports for it.
    static func fileState() -> String {
        guard let file, FileManager.default.fileExists(atPath: file.path) else { return "absent" }
        let protection = (try? FileManager.default.attributesOfItem(atPath: file.path))?[.protectionKey] as? FileProtectionType
        return "present, protection \(protection?.rawValue ?? "unknown")"
    }

    /// Whether iOS reports the folder as kept out of backups; for the development build's check.
    static func excludedFromBackup() -> Bool {
        guard let folder, let values = try? folder.resourceValues(forKeys: [.isExcludedFromBackupKey]) else { return false }
        return values.isExcludedFromBackup ?? false
    }
}
