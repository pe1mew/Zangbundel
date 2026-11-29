// SPDX-License-Identifier: Apache-2.0
import SwiftUI
import ZangbundelCore

/// What the screens show of the singer's session. The session itself is the shared Kotlin core on the
/// CoreBluetooth transport (architecture A-30); this class only tells SwiftUI when it changed.
final class SingerModel: ObservableObject {
    private(set) lazy var session = SingerSession(onChange: { [weak self] in self?.changed() })
    @Published private(set) var searching = false
    @Published private(set) var revision = 0

    /// Starts listening for campfires. This is the moment iOS asks for Bluetooth, after the screen has said why.
    func search() {
        guard !searching else { return }
        searching = true
        session.start()
    }

    private func changed() {
        revision += 1
        #if DEBUG
        // One line per change on standard output, so a run can be followed from the Mac. Counts and the title only.
        let s = session
        print("singer: bluetooth \(s.bluetooth), \(s.campfires.count) campfires, status \(s.status.isEmpty ? "-" : s.status), "
              + "title \"\(s.title)\", \(s.lyrics.count) items, \(s.delivered) delivered, \(s.repairs) repairs")
        if autoJoin, s.joined == nil, let first = s.campfires.first(where: { !$0.needsCode }) { autoJoin = false; s.join(id: first.id) }
        #endif
    }

    #if DEBUG
    /// `-singer auto` on the command line: search at once and join the first open campfire heard.
    var autoJoin = false
    #endif
}

/// The first screen: campfires nearby, and joining one. Dutch is the app's first language (guiDesign D-76);
/// the texts here are placeholders until the iOS strings are taken from the Android ones.
struct SingerHomeView: View {
    @StateObject private var model = SingerModel()

    var body: some View {
        NavigationStack {
            Group {
                if !model.searching {
                    VStack(spacing: 24) {
                        Text("Zangbundel").font(.largeTitle.bold())
                        Text("Zangbundel gebruikt Bluetooth om kampvuren in de buurt te vinden en de liedteksten te ontvangen. Er wordt niets over jou verzameld en je locatie wordt niet gebruikt.")
                            .multilineTextAlignment(.center)
                        Button("Kampvuren zoeken") { model.search() }.buttonStyle(.borderedProminent)
                    }
                    .padding(32)
                } else {
                    campfires
                }
            }
            .navigationTitle("Zangbundel")
            .navigationBarTitleDisplayMode(.inline)
            #if DEBUG
            .toolbar {
                Menu("Test") {
                    NavigationLink("Conformance corpus") { ConformanceView() }
                    NavigationLink("Radio probe") { RadioProbeView() }
                }
            }
            #endif
        }
        .fullScreenCover(isPresented: Binding(get: { model.session.joined != nil }, set: { if !$0 { model.session.leave() } })) {
            LyricsView(model: model)
        }
        #if DEBUG
        .onAppear {
            if let i = CommandLine.arguments.firstIndex(of: "-singer"), i + 1 < CommandLine.arguments.count, CommandLine.arguments[i + 1] == "auto" {
                model.autoJoin = true
                model.search()
            }
        }
        #endif
    }

    @ViewBuilder private var campfires: some View {
        let session = model.session
        List {
            switch session.bluetooth {
            case "off": Text("Bluetooth staat uit. Zet Bluetooth aan om kampvuren te vinden.")
            case "not_allowed": Text("Zangbundel mag Bluetooth niet gebruiken. Sta het toe in Instellingen → Zangbundel.")
            case "not_supported": Text("Dit toestel heeft geen Bluetooth die Zangbundel kan gebruiken.")
            default:
                if session.campfires.isEmpty {
                    HStack { ProgressView(); Text("Zoeken naar kampvuren…") }
                } else {
                    Section("Kampvuren in de buurt") {
                        ForEach(session.campfires, id: \.id) { campfire in
                            Button {
                                session.join(id: campfire.id)
                            } label: {
                                VStack(alignment: .leading) {
                                    Text(campfire.name).font(.headline)
                                    if campfire.needsCode {
                                        Text("Met een deelnamecode: dat kan deze versie nog niet").font(.footnote).foregroundStyle(.secondary)
                                    }
                                }
                            }
                            .disabled(campfire.needsCode)
                        }
                    }
                }
            }
        }
    }
}

/// The lyric page of a campfire: the song the leader sent, large, with the screen kept on.
struct LyricsView: View {
    @ObservedObject var model: SingerModel

    private var statusText: String {
        switch model.session.status {
        case "connecting": return "verbinden…"
        case "connected": return "verbonden"
        case "refused": return "de leider liet je niet toe"
        case "ended": return "het kampvuur is afgelopen"
        default: return ""
        }
    }

    var body: some View {
        let session = model.session
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 6) {
                    if session.lyrics.isEmpty {
                        Text(session.status == "ended" ? "Het kampvuur is afgelopen." : "Wachten op het eerste lied…")
                            .foregroundStyle(.secondary).padding(.top, 40)
                    } else {
                        Text(session.title).font(.title2.bold()).padding(.bottom, 8)
                        ForEach(Array(session.lyrics.enumerated()), id: \.offset) { _, item in
                            row(item)
                        }
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding()
            }
            .navigationTitle((session.joined?.name ?? "") + (statusText.isEmpty ? "" : " · " + statusText))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .cancellationAction) { Button("Verlaten") { session.leave() } } }
        }
        .onAppear { UIApplication.shared.isIdleTimerDisabled = true }
        .onDisappear { UIApplication.shared.isIdleTimerDisabled = false }
    }

    @ViewBuilder private func row(_ item: LyricItem) -> some View {
        switch item.kind {
        case "line": Text(item.text).font(.system(size: 28))
        case "remark": Text(item.text).font(.system(size: 20)).italic().foregroundStyle(.secondary)
        case "gap": Spacer().frame(height: 14)
        default: Text(heading(item)).font(.headline).foregroundStyle(.secondary).padding(.top, 16)
        }
    }

    /// A section's own label, or one made here in Dutch (song-format 7.1).
    private func heading(_ item: LyricItem) -> String {
        if !item.text.isEmpty { return item.text }
        switch item.kind {
        case "chorus": return "Refrein"
        case "bridge": return "Brug"
        default: return item.number > 0 ? "Couplet \(item.number)" : "Couplet"
        }
    }
}
