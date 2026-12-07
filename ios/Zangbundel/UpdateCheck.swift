// SPDX-License-Identifier: Apache-2.0
import Foundation

/// D-86, D-95 [FR-GEN-09], assessment SP-54: on a tap on *Over*, ask GitHub for the latest release and compare it
/// with the installed version, as Android's `AppUpdateCheck` does, with the same rules for the untrusted answer.
/// Nothing runs before the tap, nothing is retried, nothing is kept. The iPhone app's only network code.
enum UpdateCheck {
    enum Result: Equatable {
        case newer(latest: String, installed: String)
        case current(latest: String)
        case ahead(installed: String, latest: String)
        case unreachable
    }

    static let latestURL = URL(string: "https://api.github.com/repos/pe1mew/Zangbundel/releases/latest")!
    /// Where an update comes from on an iPhone: the app's App Store page, a fixed address (SP-54).
    static let storePage = URL(string: "https://apps.apple.com/app/zangbundel/id6843350688")!
    /// A release answer is a few kilobytes; its notes are short.
    static let maxBytes = 256 * 1024
    /// D-86: the user waits at most this long for an answer.
    static let timeout: TimeInterval = 15
    private static let tagMax = 32
    /// GitHub's answer nests four deep (release, assets, asset, uploader); deeper input is refused before parsing.
    private static let maxDepth = 16

    /// One GET with no cookies, cache or credentials; the answer read up to `maxBytes` and no further. The headers are
    /// fixed: the user agent with the version, GitHub's own type, and English as the language, so the phone's language
    /// order (which iOS would send by itself) does not go along; iOS adds only how the answer may be compressed. A
    /// redirect is not followed, so the one host asked is `api.github.com` (SP-54, G-13).
    static func check(installed: String) async -> Result {
        let configuration = URLSessionConfiguration.ephemeral
        configuration.timeoutIntervalForRequest = timeout
        configuration.timeoutIntervalForResource = timeout
        configuration.httpCookieAcceptPolicy = .never
        configuration.httpShouldSetCookies = false
        configuration.urlCache = nil
        configuration.requestCachePolicy = .reloadIgnoringLocalCacheData
        configuration.httpAdditionalHeaders = [
            "User-Agent": "Zangbundel/\(installed)",
            "Accept": "application/vnd.github+json",
            "Accept-Language": "en",
        ]
        let session = URLSession(configuration: configuration)
        defer { session.invalidateAndCancel() }
        do {
            let (bytes, response) = try await session.bytes(from: latestURL, delegate: NoRedirect.shared)
            guard let http = response as? HTTPURLResponse, http.statusCode == 200 else { return .unreachable }
            if http.expectedContentLength > Int64(maxBytes) { return .unreachable }
            var data = Data()
            for try await byte in bytes {
                data.append(byte)
                if data.count > maxBytes { return .unreachable }
            }
            guard let latest = parse(data) else { return .unreachable }
            return compare(installed: installed, latest: latest)
        } catch {
            return .unreachable
        }
    }

    /// Refuses every redirect: the 3xx answer itself comes back, which is not 200 and so unreachable.
    private final class NoRedirect: NSObject, URLSessionTaskDelegate {
        static let shared = NoRedirect()
        func urlSession(_ session: URLSession, task: URLSessionTask, willPerformHTTPRedirection response: HTTPURLResponse,
                        newRequest request: URLRequest) async -> URLRequest? { nil }
    }

    /// The release's version as three numbers, or nil when the answer is not one this check can use.
    static func parse(_ data: Data) -> String? {
        guard data.count <= maxBytes, let text = String(data: data, encoding: .utf8), depth(text) <= maxDepth,
              let root = (try? JSONSerialization.jsonObject(with: data)) as? [String: Any],
              let tag = root["tag_name"] as? String, tag.count <= tagMax,
              let numbers = numbers(tag, allowV: true, allowSuffix: false) else { return nil }
        return numbers.map(String.init).joined(separator: ".")
    }

    /// Compares by the three numbers; an installed version without them counts as older, so the newest is offered.
    static func compare(installed: String, latest: String) -> Result {
        let theirs = latest.split(separator: ".").compactMap { Int($0) }
        guard let mine = numbers(installed, allowV: false, allowSuffix: true) else {
            return .newer(latest: latest, installed: installed)
        }
        let shown = mine.map(String.init).joined(separator: ".")
        let order = zip(mine, theirs).map { $0 < $1 ? -1 : $0 > $1 ? 1 : 0 }.first { $0 != 0 } ?? 0
        switch order {
        case ..<0: return .newer(latest: latest, installed: shown)
        case 0: return .current(latest: latest)
        default: return .ahead(installed: shown, latest: latest)
        }
    }

    /// The three numbers of `text`, each one to six digits: `1.2.3`, with a leading `v` if `allowV`, and with a suffix
    /// after `-` or `+` if `allowSuffix` (as Android's `VERSION` and `INSTALLED`).
    private static func numbers(_ text: String, allowV: Bool, allowSuffix: Bool) -> [Int]? {
        var body = Substring(text)
        if allowV, body.first == "v" { body = body.dropFirst() }
        if allowSuffix, let cut = body.firstIndex(where: { $0 == "-" || $0 == "+" }) { body = body[..<cut] }
        let parts = body.split(separator: ".", omittingEmptySubsequences: false)
        guard parts.count == 3 else { return nil }
        var result: [Int] = []
        for part in parts {
            guard (1...6).contains(part.count), part.allSatisfy({ $0.isASCII && $0.isNumber }), let n = Int(part) else { return nil }
            result.append(n)
        }
        return result
    }

    /// Deepest nesting of `{` and `[` outside strings.
    private static func depth(_ text: String) -> Int {
        var depth = 0, deepest = 0, inString = false, escaped = false
        for c in text.unicodeScalars {
            if inString {
                if escaped { escaped = false } else if c == "\\" { escaped = true } else if c == "\"" { inString = false }
                continue
            }
            switch c {
            case "\"": inString = true
            case "{", "[": depth += 1; deepest = max(deepest, depth)
            case "}", "]": depth -= 1
            default: break
            }
        }
        return deepest
    }
}
