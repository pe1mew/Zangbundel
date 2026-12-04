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
            .navigationTitle(L("app_name"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbarBackground(.hidden, for: .navigationBar)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) { Button(L("settings_name")) { naming = true }.tint(Palette.fireOrangeLight) }
                #if DEBUG
                ToolbarItem(placement: .topBarTrailing) {
                    Menu("Test") {
                        NavigationLink("Conformance corpus") { ConformanceView() }
                        NavigationLink("Radio probe") { RadioProbeView() }
                    }
                    .tint(Palette.fireOrangeLight)
                }
                #endif
            }
        }
        .sheet(isPresented: $naming) { NameView() }
        // guiDesign D-26: a campfire with a join code asks for it first.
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
            .navigationTitle(L("settings_name"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button(L("settings_name_done")) { dismiss() } } }
        }
    }
}

/// The lyric page of a campfire (guiDesign D-27, D-15, D-17, D-20, D-36, D-37, D-43; proposal 2026-12-04 stage 2):
/// edge to edge in black or white, night first; a header strip with the campfire's name, its two words and the
/// state; a tap on the strip, or a long press on the lyrics, shows the toolbar with the theme, the five sizes and leaving. The theme and the size
/// last as long as the app is in memory: the iOS app stores nothing but the name (architecture A-34).
struct LyricsView: View {
    @ObservedObject var model: SingerModel
    @State private var code = ""
    @State private var toolbar = false
    @State private var touched = 0
    @State private var confirmLeave = false
    @State private var explainWords = false
    /// The first item in view, kept through a rotation (FR-DISP-04).
    @State private var top: Int?
    @State private var cue = false
    private let look = LyricLook.shared
    @Environment(\.dynamicTypeSize) private var typeSize

    private var colors: LyricColors { look.night ? .night : .day }

    private var statusText: String {
        switch model.session.status {
        case "connecting": return L("singer_connecting")
        case "connected": return L("singer_connected")
        case "reconnecting": return L("singer_reconnecting")
        case "wrong_code": return L("ios_status_needs_code")
        case "refused": return L("ios_status_refused")
        case "ended": return L("singer_ended")
        default: return ""
        }
    }

    var body: some View {
        let session = model.session
        let ended = session.status == "ended"
        ZStack(alignment: .top) {
            colors.background.ignoresSafeArea()
            VStack(spacing: 0) {
                if ended { endedBanner } else { strip }
                page
            }
            if toolbar && !ended { toolbarView.padding(.top, 28).transition(.opacity) }
        }
        .statusBarHidden(true)
        .persistentSystemOverlays(.hidden)
        .preferredColorScheme(look.night ? .dark : .light)
        .simultaneousGesture(TapGesture().onEnded { touched += 1 })
        .task(id: touched) {
            // D-17: the toolbar goes three seconds after the last touch.
            guard toolbar else { return }
            try? await Task.sleep(for: .seconds(3))
            if !Task.isCancelled { withAnimation { toolbar = false } }
        }
        .onChange(of: session.song) { _, song in
            // D-43: a new song is announced, not interrupted: to its start, the bar lit, two short taps of the phone.
            // By the song's hash, so a song with the same title as the one before is announced too.
            guard !song.isEmpty else { return }
            top = 0
            cue = true
            let tap = UIImpactFeedbackGenerator(style: .medium)
            tap.impactOccurred()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.15) { tap.impactOccurred() }
            DispatchQueue.main.asyncAfter(deadline: .now() + 1) { cue = false }
        }
        // guiDesign D-26: a code the leader refused brings the question back; cancelling leaves the campfire.
        .alert(L("code_title", session.joined?.name ?? ""), isPresented: Binding(get: { session.status == "wrong_code" }, set: { _ in })) {
            TextField(L("code_label"), text: $code).keyboardType(.numberPad)
            Button(L("code_join")) {
                // An empty field cannot be sent, and the alert is gone by now: leave, as the cancel button does.
                if SingerSession.companion.cleanCode(text: code).isEmpty { session.leave() } else { session.enterCode(code: code) }
                code = ""
            }
            Button(L("cancel"), role: .cancel) { code = ""; session.leave() }
        } message: {
            Text(L("code_wrong"))
        }
        .alert(L("singer_leave_title"), isPresented: $confirmLeave) {
            Button(L("singer_leave"), role: .destructive) { session.leave() }
            Button(L("singer_stay"), role: .cancel) {}
        } message: {
            Text(L("singer_leave_text"))
        }
        .alert(L("words_title"), isPresented: $explainWords) {
            Button(L("words_close"), role: .cancel) {}
        } message: {
            Text(L("words_text"))
        }
        .onAppear { UIApplication.shared.isIdleTimerDisabled = true }
        .onDisappear { UIApplication.shared.isIdleTimerDisabled = false }
    }

    /// D-20, D-36: 24 points, the name · the two words · the state; only the name gives way when it is narrow.
    private var strip: some View {
        HStack(spacing: 0) {
            Text(model.session.joined?.name ?? "").lineLimit(1).truncationMode(.tail).layoutPriority(0)
            Text(" · ").fixedSize()
            Text(model.session.joined.map(fingerprintText) ?? "").underline().fixedSize()
                .onTapGesture { explainWords = true }
                .accessibilityAddTraits(.isButton)
            Text(" · " + statusText).fixedSize()
            Spacer(minLength: 0)
        }
        .font(.system(size: 13))
        .foregroundStyle(colors.secondary)
        .padding(.horizontal, 16)
        .frame(height: 24)
        .frame(maxWidth: .infinity)
        .contentShape(Rectangle())
        .onTapGesture { withAnimation { toolbar.toggle() } }
        .accessibilityElement(children: .combine)
        .accessibilityAction { withAnimation { toolbar.toggle() } }
    }

    /// D-34 (v0.19), as on Android: once ended, an orange bar with a warning sign; a tap leaves.
    private var endedBanner: some View {
        Button { model.session.leave() } label: {
            HStack(spacing: 12) {
                Text("⚠").font(.system(size: 18))
                Text(L("singer_ended_banner", model.session.joined?.name ?? "")).font(.system(size: 15, weight: .bold)).lineLimit(2)
                Spacer(minLength: 0)
            }
            .foregroundStyle(Palette.nightBlueDark)
            .padding(.horizontal, 16)
            .frame(maxWidth: .infinity, minHeight: 48)
            .background(Palette.fireOrange)
        }
        .buttonStyle(.plain)
    }

    private var page: some View {
        let session = model.session
        let size = UIFontMetrics.default.scaledValue(for: lyricSizes[look.size])
        return ScrollView {
            LazyVStack(alignment: .leading, spacing: 0) {
                if session.title.isEmpty && session.lyrics.isEmpty {
                    Text(session.status == "ended" ? L("summary_title") : L("singer_waiting"))
                        .foregroundStyle(colors.secondary).padding(16).id(-1)   // never the title row's id
                } else {
                    // D-16: the current song's title row carries the orange bar; D-43 lights it wider for a second.
                    HStack(spacing: 12) {
                        Rectangle().fill(Palette.fireOrange).frame(width: cue ? 8 : 4, height: 24)
                        Text(session.title).font(.system(size: UIFontMetrics.default.scaledValue(for: 22), weight: .bold)).foregroundStyle(colors.lyric)
                    }
                    .padding(16).id(0)
                    ForEach(Array(session.lyrics.enumerated()), id: \.offset) { i, item in
                        row(item, size: size).padding(.horizontal, 16).id(i + 1)
                    }
                    Spacer().frame(height: 120)
                }
            }
            .scrollTargetLayout()
            // D-17: a long press anywhere on the lyrics shows the toolbar too, a larger target than the strip.
            .contentShape(Rectangle())
            .onLongPressGesture(minimumDuration: 0.5) { withAnimation { toolbar = true }; touched += 1 }
        }
        .scrollPosition(id: $top, anchor: .top)
        .animation(.easeOut(duration: 0.2), value: cue)
    }

    @ViewBuilder private func row(_ item: LyricItem, size: CGFloat) -> some View {
        switch item.kind {
        case "line":
            LyricLine(text: item.text, size: size, color: colors.lyric)
        case "remark": Text(item.text).font(.system(size: UIFontMetrics.default.scaledValue(for: 16))).italic().foregroundStyle(colors.secondary)
        case "gap": Spacer().frame(height: 12)
        default:
            Text(heading(item)).font(.system(size: UIFontMetrics.default.scaledValue(for: 14))).foregroundStyle(colors.secondary).padding(.top, 20)
                .accessibilityAddTraits(.isHeader)
        }
    }

    /// D-17: the toolbar of stage 2: the theme, smaller and larger, and leaving (Android has leaving in the songlist
    /// sheet, which comes with stage 3).
    private var toolbarView: some View {
        HStack(spacing: 4) {
            toolButton(look.night ? L("toolbar_day") : L("toolbar_night")) {
                #if DEBUG
                print("singer: theme button tapped")
                #endif
                look.night.toggle(); touched += 1
            }
            toolButton(L("toolbar_smaller"), enabled: look.size > 0) { look.size -= 1; touched += 1 }
            toolButton(L("toolbar_larger"), enabled: look.size < lyricSizes.count - 1) { look.size += 1; touched += 1 }
            toolButton(L("sheet_leave")) { withAnimation { toolbar = false }; confirmLeave = true }
        }
        .padding(6)
        // D-17: the toolbar is dark in both themes.
        .background(Palette.nightBlueDark.opacity(0.9), in: Capsule())
        .environment(\.colorScheme, .dark)
    }

    private func toolButton(_ text: String, enabled: Bool = true, _ action: @escaping () -> Void) -> some View {
        Button(text, action: action)
            .font(.system(size: 15, weight: .semibold))
            .foregroundStyle(enabled ? Palette.white : Palette.offWhite.opacity(0.4))
            .padding(.horizontal, 10).frame(minHeight: 48)
            .disabled(!enabled)
    }

    /// A section's own label, or one made here in the phone's language (song-format 7.1).
    private func heading(_ item: LyricItem) -> String {
        if !item.text.isEmpty { return item.text }
        switch item.kind {
        case "chorus": return L("song_chorus")
        case "bridge": return L("song_bridge")
        default: return item.number > 0 ? L("song_verse_n", Int(item.number)) : L("song_verse")
        }
    }
}
