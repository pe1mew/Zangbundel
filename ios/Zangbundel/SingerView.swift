// SPDX-License-Identifier: Apache-2.0
import SwiftUI
import ZangbundelCore

/// What the screens show of the singer's session. The session itself is the shared Kotlin core on the
/// CoreBluetooth transport (architecture A-30); this class only tells SwiftUI when it changed.
final class SingerModel: ObservableObject {
    private(set) lazy var session = SingerSession(onChange: { [weak self] in self?.changed() })
    @Published private(set) var searching = false
    @Published private(set) var revision = 0
    private var closing: NSObjectProtocol?

    #if DEBUG
    private var watching: [NSObjectProtocol] = []
    #endif

    init() {
        #if DEBUG
        // What iOS tells the app when it is put away or closed, on the Mac's console with the time.
        setvbuf(stdout, nil, _IONBF, 0)
        let began = Date()
        for name in [UIApplication.willResignActiveNotification, UIApplication.didEnterBackgroundNotification, UIApplication.willEnterForegroundNotification,
                     UIApplication.didBecomeActiveNotification, UIApplication.willTerminateNotification, UIScene.didDisconnectNotification, UIScene.didEnterBackgroundNotification] {
            watching.append(NotificationCenter.default.addObserver(forName: name, object: nil, queue: nil) { _ in
                print("singer: iOS says \(name.rawValue) at \(Int(Date().timeIntervalSince(began) * 1000)) ms")
            })
        }
        #endif
        // Held strongly on purpose: iOS disconnects the scene, and SwiftUI lets go of this model, a few
        // milliseconds before it says the app will terminate. The model lives as long as the app anyway.
        closing = NotificationCenter.default.addObserver(forName: UIApplication.willTerminateNotification, object: nil, queue: nil) { _ in
            self.leaveBeforeTerminating()
        }
    }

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
        // Never the name or the join code (assessment SP-49).
        print("singer: bluetooth \(s.bluetooth), \(s.campfires.count) campfires, status \(s.status.isEmpty ? "-" : s.status), "
              + "title \"\(s.title)\", \(s.lyrics.count) items, \(s.delivered) delivered, \(s.repairs) repairs")
        if autoJoin, s.joined == nil, let first = s.campfires.first(where: { !$0.needsCode || autoCode != nil }) {
            autoJoin = false
            print("singer: joining a campfire \(first.needsCode ? "with a code" : "without a code"), name \(SingerSettings.name().isEmpty ? "not set" : "set"), "
                  + "name folder \(SingerSettings.excludedFromBackup() ? "excluded from backup" : "not marked")")
            join(first, code: first.needsCode ? autoCode : nil)
        }
        if s.status == "wrong_code", let next = autoRetry {
            autoRetry = nil
            // `-retryafter <seconds>`: stay refused for a while first, as someone asking for the code again would.
            DispatchQueue.main.asyncAfter(deadline: .now() + (autoRetryAfter ?? 0)) { if s.status == "wrong_code" { s.enterCode(code: next) } }
        }
        if s.status == "connected", let after = autoLeaveAfter {
            autoLeaveAfter = nil
            DispatchQueue.main.asyncAfter(deadline: .now() + after) {
                let began = Date()
                print("singer: leaving")
                s.leave(whenTold: { print("singer: the leader was \($0.boolValue ? "told" : "not told") after \(Int(Date().timeIntervalSince(began) * 1000)) ms") })
            }
        }
        if s.leaves != leavesPrinted { leavesPrinted = s.leaves; print("singer: left \(s.leaves) times, the leader was told \(s.leavesTold) times") }
        #endif
    }

    /// Joins with the singer's stored name, and the code when the campfire asks for one.
    func join(_ campfire: Campfire, code: String?) {
        let name = SingerSettings.name()
        session.join(id: campfire.id, code: code, name: name.isEmpty ? nil : name)
    }

    #if DEBUG
    /// `-singer auto` on the command line: search at once and join the first open campfire heard.
    var autoJoin = false
    /// `-code 1234`: the join code `-singer auto` uses; `-retry 5678`: the one it enters after a refusal.
    var autoCode: String?
    var autoRetry: String?
    var autoRetryAfter: Double?
    /// `-leaveafter 15`: leaves that many seconds after the leader accepted.
    var autoLeaveAfter: Double?
    private var leavesPrinted: Int32 = 0
    #endif

    /// The app is being closed while in a campfire: the leader is told before it goes (ble-protocol 10.9), as the
    /// Android app does when it is swiped away. iOS gives a few seconds; the main run loop is kept turning for at
    /// most three of them, because the Bluetooth transport works on the main thread.
    func leaveBeforeTerminating() {
        #if DEBUG
        print("singer: closing, \(session.joined == nil ? "not in a campfire" : "telling the leader")")
        #endif
        guard session.joined != nil else { return }
        var over = false
        var told = false
        let began = Date()
        session.leave(whenTold: { told = $0.boolValue; over = true })
        let limit = began.addingTimeInterval(4)
        while !over && Date() < limit { RunLoop.current.run(mode: .default, before: Date().addingTimeInterval(0.05)) }
        #if DEBUG
        print("singer: closing, \(over ? (told ? "the leader was told" : "the leader was not told") : "out of time") after \(Int(Date().timeIntervalSince(began) * 1000)) ms")
        #endif
    }
}

/// The first screen: campfires nearby, and joining one. Dutch is the app's first language (guiDesign D-76);
/// the texts here are placeholders until the iOS strings are taken from the Android ones.
struct SingerHomeView: View {
    @StateObject private var model = SingerModel()
    @State private var asking: Campfire?
    @State private var code = ""
    @State private var naming = false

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
            .toolbar {
                ToolbarItem(placement: .topBarLeading) { Button("Je naam") { naming = true } }
                #if DEBUG
                ToolbarItem(placement: .topBarTrailing) {
                    Menu("Test") {
                        NavigationLink("Conformance corpus") { ConformanceView() }
                        NavigationLink("Radio probe") { RadioProbeView() }
                    }
                }
                #endif
            }
        }
        .sheet(isPresented: $naming) { NameView() }
        // guiDesign D-26: a campfire with a join code asks for it first.
        .alert("Meedoen met \(asking?.name ?? "")", isPresented: Binding(get: { asking != nil }, set: { if !$0 { asking = nil } }), presenting: asking) { campfire in
            TextField("Deelnamecode", text: $code).keyboardType(.numberPad)
            Button("Meedoen") { model.join(campfire, code: code); code = "" }
            Button("Annuleren", role: .cancel) { code = "" }
        } message: { _ in
            Text("Dit kampvuur heeft een deelnamecode. Vraag de leider erom, of scan de QR-code van de leider.")
        }
        .fullScreenCover(isPresented: Binding(get: { model.session.joined != nil }, set: { if !$0 { model.session.leave() } })) {
            LyricsView(model: model)
        }
        #if DEBUG
        .onAppear {
            let arguments = CommandLine.arguments
            func value(_ flag: String) -> String? { arguments.firstIndex(of: flag).flatMap { $0 + 1 < arguments.count ? arguments[$0 + 1] : nil } }
            // `-setname Anna` keeps that name as the name screen would, `-setname ""` removes it; then says what is kept.
            if let name = value("-setname") {
                let kept = SingerSettings.setName(name)
                print("singer: name \(kept == nil ? "not written" : "kept, \(kept!.count) characters"), read back \(SingerSettings.name().count) characters, "
                      + "folder \(SingerSettings.excludedFromBackup() ? "excluded from backup" : "not marked"), file \(SingerSettings.fileState())")
            }
            if value("-singer") == "auto" {
                model.autoCode = value("-code")
                model.autoRetry = value("-retry")
                model.autoRetryAfter = value("-retryafter").flatMap(Double.init)
                model.autoLeaveAfter = value("-leaveafter").flatMap(Double.init)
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
                                if campfire.needsCode { code = ""; asking = campfire } else { model.join(campfire, code: nil) }
                            } label: {
                                VStack(alignment: .leading) {
                                    Text(campfire.name).font(.headline)
                                    if campfire.needsCode {
                                        Text("Met een deelnamecode").font(.footnote).foregroundStyle(.secondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/// The singer's name for the leader (FR-SING-01, guiDesign D-44): optional, never filled in by the app, saved as
/// it is typed. The field asks iOS for no content type and no corrections, so the keyboard does not offer the
/// name from the user's contact card (assessment SP-49).
struct NameView: View {
    @Environment(\.dismiss) private var dismiss
    @State private var name = SingerSettings.name()
    @State private var note = ""

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    TextField("Alleen je voornaam of bijnaam", text: $name)
                        .textContentType(nil)
                        .autocorrectionDisabled()
                        .textInputAutocapitalization(.words)
                        .submitLabel(.done)
                        .onChange(of: name) { _, typed in
                            guard let kept = SingerSettings.setName(typed) else { note = "Opslaan is niet gelukt."; return }
                            // The field shows what the leader gets, except a space still being typed at the end.
                            if kept != typed.trimmingCharacters(in: .whitespaces) { name = kept }
                            note = "Opgeslagen."
                        }
                } header: {
                    Text("Je naam")
                } footer: {
                    Text("Niet verplicht. Alleen de leider ziet hem. Zonder naam ben je een zanger met een nummer. Een wijziging geldt vanaf de volgende keer dat je meezingt. Maak het veld leeg om je naam van dit toestel te verwijderen."
                         + (note.isEmpty ? "" : "\n\n" + note))
                }
            }
            .navigationTitle("Je naam")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Klaar") { dismiss() } } }
        }
    }
}

/// The lyric page of a campfire: the song the leader sent, large, with the screen kept on.
struct LyricsView: View {
    @ObservedObject var model: SingerModel
    @State private var code = ""

    private var statusText: String {
        switch model.session.status {
        case "connecting": return "verbinden…"
        case "connected": return "verbonden"
        case "wrong_code": return "deelnamecode nodig"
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
        // guiDesign D-26: a code the leader refused brings the question back; cancelling leaves the campfire.
        .alert("Meedoen met \(session.joined?.name ?? "")", isPresented: Binding(get: { session.status == "wrong_code" }, set: { _ in })) {
            TextField("Deelnamecode", text: $code).keyboardType(.numberPad)
            Button("Meedoen") {
                // An empty field cannot be sent, and the alert is gone by now: leave, as *Annuleren* does.
                if SingerSession.companion.cleanCode(text: code).isEmpty { session.leave() } else { session.enterCode(code: code) }
                code = ""
            }
            Button("Annuleren", role: .cancel) { code = ""; session.leave() }
        } message: {
            Text("De leider heeft de code niet aangenomen. Vraag de code nog eens, of scan de QR-code van de leider.")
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
