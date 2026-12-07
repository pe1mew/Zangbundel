// SPDX-License-Identifier: Apache-2.0
import Foundation
import ZangbundelCore

/// What the iOS app keeps: the name a singer chose for the leader (FR-SING-01), the lyric page's theme and text
/// size (FR-DISP-05, architecture A-36) and the app's language when one is chosen (guiDesign D-95), which say
/// nothing about who uses the phone.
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

    private static var lookFile: URL? { folder?.appendingPathComponent("lyric-look.txt", isDirectory: false) }

    /// The lyric page's theme and size step as stored (A-36), or nil when none is stored or it cannot be read.
    static func look() -> (night: Bool, size: Int)? {
        guard let lookFile, let data = try? Data(contentsOf: lookFile), data.count <= 32, let text = String(data: data, encoding: .utf8) else { return nil }
        let parts = text.split(separator: " ")
        guard parts.count == 2, let night = Int(parts[0]), let size = Int(parts[1]), night == 0 || night == 1 else { return nil }
        return (night == 1, size)
    }

    /// Keeps the lyric page's theme and size step beside the name, with the same protection; false when it could not.
    @discardableResult
    static func setLook(night: Bool, size: Int) -> Bool {
        guard var folder, let lookFile else { return false }
        do {
            try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
            var values = URLResourceValues()
            values.isExcludedFromBackup = true
            try folder.setResourceValues(values)
            try Data("\(night ? 1 : 0) \(size)".utf8).write(to: lookFile, options: [.atomic, .completeFileProtectionUntilFirstUserAuthentication])
            return true
        } catch {
            return false
        }
    }

    private static var languageFile: URL? { folder?.appendingPathComponent("app-language.txt", isDirectory: false) }

    /// The app's language as stored (D-95), or nil for automatic, or when none is stored or it cannot be read.
    static func language() -> String? {
        guard let languageFile, let data = try? Data(contentsOf: languageFile), data.count <= 16,
              let text = String(data: data, encoding: .utf8), !text.isEmpty, text.allSatisfy({ $0.isASCII && $0.isLetter }) else { return nil }
        return text
    }

    /// Keeps the app's language beside the name, with the same protection; nil (automatic) removes the file.
    /// False when it could not be written or removed.
    @discardableResult
    static func setLanguage(_ tag: String?) -> Bool {
        guard var folder, let languageFile else { return false }
        do {
            guard let tag else {
                if FileManager.default.fileExists(atPath: languageFile.path) { try FileManager.default.removeItem(at: languageFile) }
                return true
            }
            try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
            var values = URLResourceValues()
            values.isExcludedFromBackup = true
            try folder.setResourceValues(values)
            try Data(tag.utf8).write(to: languageFile, options: [.atomic, .completeFileProtectionUntilFirstUserAuthentication])
            return true
        } catch {
            return false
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
