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

/// The first screen: campfires nearby, and joining one. The texts come from the Android string files by their
/// keys (`L`, architecture A-33): Dutch, English and German, following the phone's language.
struct SingerHomeView: View {
    @StateObject private var model = SingerModel()
    @State private var asking: Campfire?
    @State private var code = ""
    @State private var naming = false
    @State private var about = false

    var body: some View {
        NavigationStack {
            ConfigurationScreen {
                if !model.searching {
                    ScrollView {
                        VStack(spacing: 24) {
                            Text(L("app_name")).font(.largeTitle.bold())
                            VStack(spacing: 16) {
                                Text(L("ios_bluetooth_usage"))
                                // FR-GATH-24, guiDesign D-89: every time, since the app keeps nothing to know it was read.
                                Text(L("ios_stay_open")).foregroundStyle(Palette.offWhite)
                            }
                            .multilineTextAlignment(.center)
                            .padding(16).textPanel()
                            Button(L("ios_search")) { model.search() }.buttonStyle(PrimaryButtonStyle())
                        }
                        .padding(24)
                        .frame(maxWidth: 560)
                        .frame(maxWidth: .infinity)
                    }
                } else {
                    campfires
                }
            }
            // guiDesign D-21, as on Android: a small row of icons at the bottom that never competes with joining.
            // Settings holds the name; Herinneringen is an Android feature (FRD 2.4, architecture A-34).
            .safeAreaInset(edge: .bottom, spacing: 0) {
                HStack(spacing: 32) {
                    IconEntry(icon: "gearshape", label: L("home_settings")) { naming = true }
                    IconEntry(icon: "info.circle", label: L("home_about")) { about = true }
                }
                .frame(maxWidth: .infinity)
                .padding(.top, 6).padding(.bottom, 4)
                // So that the campfire cards do not show through the icons when the list scrolls under them.
                .background(LinearGradient(colors: [.clear, Palette.black.opacity(0.85)], startPoint: .top, endPoint: .center).ignoresSafeArea())
            }
            .navigationTitle(L("app_name"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbarBackground(.hidden, for: .navigationBar)
            .toolbar {
                #if DEBUG
                // `-storeshots` hides this menu, so screenshots for the App Store look as the release build does.
                if !CommandLine.arguments.contains("-storeshots") {
                    ToolbarItem(placement: .topBarTrailing) {
                        Menu("Test") {
                            NavigationLink("Conformance corpus") { ConformanceView() }
                            NavigationLink("Radio probe") { RadioProbeView() }
                        }
                        .tint(Palette.fireOrangeLight)
                    }
                }
                #endif
            }
        }
        .sheet(isPresented: $naming) { NameView() }
        .sheet(isPresented: $about) { AboutView() }
        // guiDesign D-26: a campfire with a join code asks for it first.
        .coveredInBackground("join-code", while: asking != nil)
        .alert(L("code_title", asking?.name ?? ""), isPresented: Binding(get: { asking != nil }, set: { if !$0 { asking = nil } }), presenting: asking) { campfire in
            TextField(L("code_label"), text: $code).keyboardType(.numberPad)
            Button(L("code_join")) { model.join(campfire, code: code); code = "" }
            Button(L("cancel"), role: .cancel) { code = "" }
        } message: { _ in
            Text(L("code_text"))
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
            // `-singer search`: only searches, so the list can be looked at from the Mac.
            if value("-singer") == "search" { model.search() }
            // `-setlook day 3` sets the lyric page's theme and size step as the toolbar would, so A-36 can be tried without taps.
            if let i = arguments.firstIndex(of: "-setlook"), i + 2 < arguments.count, let step = Int(arguments[i + 2]) {
                LyricLook.shared.night = arguments[i + 1] != "day"
                LyricLook.shared.size = min(max(step, 0), lyricSizes.count - 1)
            }
            // What the lyric page will open with (A-36): the stored theme and size step, or none.
            print("singer: lyric look stored: \(SingerSettings.look().map { "\($0.night ? "night" : "day"), step \($0.size)" } ?? "none")")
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
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                switch session.bluetooth {
                case "off": notice(L("ios_bluetooth_off"))
                case "not_allowed": notice(L("ios_bluetooth_denied"))
                case "not_supported": notice(L("ios_bluetooth_unsupported"))
                default:
                    if session.campfires.isEmpty {
                        HStack(spacing: 12) { ProgressView().tint(Palette.white); Text(L("home_searching")) }
                            .frame(maxWidth: .infinity, alignment: .leading).padding(16).textPanel()
                    } else {
                        Text(L("home_nearby")).font(.headline).padding(.top, 8).accessibilityAddTraits(.isHeader)
                        ForEach(session.campfires, id: \.id) { campfire in
                            Button {
                                if campfire.needsCode { code = ""; asking = campfire } else { model.join(campfire, code: nil) }
                            } label: {
                                card(campfire)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }
            .padding(16)
            .frame(maxWidth: 560)
            .frame(maxWidth: .infinity)
        }
    }

    private func notice(_ text: String) -> some View {
        Text(text).frame(maxWidth: .infinity, alignment: .leading).padding(16).textPanel()
    }

    /// A campfire as Android's list shows it (guiDesign D-22, D-36): the name, the two words and the signal, and a
    /// lock when it asks for a join code; the strongest first, as the session sorts them.
    private func card(_ campfire: Campfire) -> some View {
        HStack(spacing: 8) {
            VStack(alignment: .leading, spacing: 2) {
                Text(campfire.name).font(.system(size: 17, weight: .semibold)).foregroundStyle(Palette.white)
                Text(fingerprintText(campfire) + " · " + signalText(campfire.rssi)).font(.system(size: 13)).foregroundStyle(Palette.offWhite)
            }
            Spacer(minLength: 0)
            if campfire.needsCode { Text("🔒").accessibilityLabel(L("start_code")) }
        }
        .padding(16)
        .frame(maxWidth: .infinity, minHeight: 72, alignment: .leading)
        .textPanel()
        .contentShape(RoundedRectangle(cornerRadius: 12))
        .accessibilityElement(children: .combine)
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
                    TextField(L("settings_name_hint"), text: $name)
                        .textContentType(nil)
                        .autocorrectionDisabled()
                        .textInputAutocapitalization(.words)
                        .submitLabel(.done)
                        .onChange(of: name) { _, typed in
                            guard let kept = SingerSettings.setName(typed) else { note = L("ios_name_save_failed"); return }
                            // The field shows what the leader gets, except a space still being typed at the end.
                            if kept != typed.trimmingCharacters(in: .whitespaces) { name = kept }
                            note = L("settings_name_saved")
                        }
                } header: {
                    Text(L("settings_name"))
                } footer: {
                    Text(L("settings_name_note") + " " + L("ios_name_clear")
                         + (note.isEmpty ? "" : "\n\n" + note))
                }
            }
            .navigationTitle(L("settings_title"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button(L("settings_name_done")) { dismiss() } } }
        }
        .coveredInBackground("name")
    }
}
