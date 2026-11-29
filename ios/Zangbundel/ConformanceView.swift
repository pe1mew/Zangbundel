// SPDX-License-Identifier: Apache-2.0
import SwiftUI
import ZangbundelCore

/// One folder of the corpus, as the list shows it.
struct FolderResult: Identifiable {
    let folder: String
    let vectors: Int
    let failures: [String]
    var id: String { folder }
    var passed: Bool { failures.isEmpty && vectors > 0 }
}

/// Runs the conformance corpus (test plan 3.2) through the shared Kotlin core and shows what it gave.
/// The corpus travels in the bundle of this development build; a release build will not carry it.
struct ConformanceView: View {
    @State private var results: [FolderResult] = []
    @State private var running = true
    @State private var seconds = 0.0

    private var vectors: Int { results.reduce(0) { $0 + $1.vectors } }
    private var failures: Int { results.reduce(0) { $0 + $1.failures.count } }
    private var passed: Bool { !results.isEmpty && results.allSatisfy(\.passed) }

    var body: some View {
        NavigationStack {
            List {
                Section {
                    if running {
                        HStack { ProgressView(); Text("Running the corpus…") }
                    } else {
                        Label(passed ? "All \(vectors) vectors pass" : "\(failures) differences in \(vectors) vectors",
                              systemImage: passed ? "checkmark.circle.fill" : "xmark.octagon.fill")
                            .foregroundStyle(passed ? .green : .red)
                            .font(.headline)
                        Text("\(Conformance.shared.platform), \(String(format: "%.2f", seconds)) s")
                            .font(.footnote).foregroundStyle(.secondary)
                    }
                }
                ForEach(results) { result in
                    Section(result.folder) {
                        Label("\(result.vectors) vectors", systemImage: result.passed ? "checkmark" : "xmark")
                            .foregroundStyle(result.passed ? Color.primary : Color.red)
                        ForEach(result.failures, id: \.self) { failure in
                            Text(failure).font(.caption.monospaced())
                        }
                    }
                }
            }
            .navigationTitle("Zangbundel core")
#if DEBUG
            .toolbar { NavigationLink("Radio probe") { RadioProbeView() } }
#endif
        }
        .task { await run() }
    }

    private func run() async {
        let folder = Bundle.main.resourcePath! + "/conformance"
        let started = Date()
        let found = await Task.detached(priority: .userInitiated) {
            Conformance.shared.run(corpusFolder: folder).map {
                FolderResult(folder: $0.folder, vectors: Int($0.vectors), failures: $0.failures)
            }
        }.value
        seconds = Date().timeIntervalSince(started)
        results = found
        running = false
        // One line per folder on standard output, so a run can be read without looking at the screen.
        for r in found {
            print("conformance \(r.folder): \(r.vectors) vectors, \(r.failures.count) differences")
            r.failures.forEach { print("  \($0)") }
        }
        print("conformance \(Conformance.shared.platform): \(passed ? "PASS" : "FAIL"), \(vectors) vectors")
    }
}
