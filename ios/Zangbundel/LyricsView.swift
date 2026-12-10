// SPDX-License-Identifier: Apache-2.0
import SwiftUI
import UIKit
import ZangbundelCore

/// The lyric page of a campfire, as the Android singer's (guiDesign D-27, D-29, D-30, D-31, D-15, D-17, D-20, D-33,
/// D-36, D-37, D-43; proposal 2026-12-04, stages 2 and 3): every song the leader pushed, in order, as one page with
/// the songs sung before at its top; edge to edge in black or white, night first. The header strip carries the
/// campfire's name, its two words and the state; a tap on it, or a long press on the lyrics, shows the toolbar. A tap
/// on the lyrics moves one line, down on the lower half and up on the upper (FR-SING-11); a sideways swipe jumps to
/// the next or the previous verse or chorus (FR-SING-13). The round buttons go to the previous or the next song and
/// open the song list, which ends with *Kampvuur verlaten*. A push turns the page to the new song. The theme and the
/// size last as long as the app is in memory: the iOS app stores nothing but the name (architecture A-34).
struct LyricsView: View {
    @ObservedObject var model: SingerModel
    @State private var code = ""
    @State private var toolbar = false
    @State private var touched = 0
    @State private var dimmed = false
    @State private var confirmLeave = false
    @State private var explainWords = false
    @State private var list = false
    @State private var info: SungSong?
    /// The row at the top of the page, kept through a rotation (FR-DISP-04, D-42).
    @State private var top: String?
    /// For scrolling by id: setting [top] alone does not scroll to a row that is not laid out yet.
    @State private var proxy: ScrollViewProxy?
    /// The row the page was last sent to, until the singer scrolls by hand: where it stays when songs are placed above.
    @State private var anchor: String?
    /// Set once the page has been opened at the current song, so that showing the page again does not move it.
    @State private var opened = false
    /// FR-SING-12, D-70: *Leider volgen*, on when joining; [paused] by any move by hand, until the next push.
    @State private var follow = true
    @State private var paused = false
    /// The row at the top when the page last had its size: what a rotation keeps in view (FR-DISP-04, D-42).
    @State private var kept: String?
    /// The line at the top as the app went to the background, put back when it is in front again (found 2026-12-06:
    /// after two hours away the page stood at the first song; the cause is not known).
    @State private var away: String?
    @Environment(\.scenePhase) private var phase
    /// D-81: the reception view, opened by a long press on the strip and closed by a tap; never by itself.
    @State private var reception = false
    /// The song whose title row is lit for a second after a push (D-43).
    @State private var cue: String?
    private let look = LyricLook.shared

    private var colors: LyricColors { look.night ? .night : .day }
    private var session: SingerSession { model.session }

    private var statusText: String {
        switch session.status {
        case "connecting": return L("singer_connecting")
        case "connected": return session.cleared ? L("singer_cleared") : L("singer_connected")
        case "reconnecting": return L("singer_reconnecting")
        case "wrong_code": return L("ios_status_needs_code")
        case "refused": return L("ios_status_refused")
        case "ended": return L("singer_ended")
        default: return ""
        }
    }

    var body: some View {
        let ended = session.status == "ended"
        ZStack(alignment: .top) {
            colors.background.ignoresSafeArea()
            VStack(spacing: 0) {
                if ended { endedBanner } else { strip }
                page
            }
            // The round buttons and the chip stand above the reception view while it is open, as on Android (D-81).
            VStack(spacing: 0) {
                ZStack { if !session.songs.isEmpty && !ended { overlays } else { Color.clear } }
                if reception && !ended {
                    // D-81 (v0.54): empty rows for the song and the setlist before anything is on the air.
                    ReceptionIsland(rows: session.reception.isEmpty ? nothingOnAir : session.reception) { reception = false }
                }
            }
            if toolbar && !ended { toolbarView.padding(.top, 28).transition(.opacity) }
        }
        // D-94: the status bar shows, as on Android; the home indicator stays out of the way of the lyrics.
        .persistentSystemOverlays(.hidden)
        // iOS's back gesture, a swipe in from the left edge, does what the back button does. Watched alongside the
        // page's own gestures, so nothing at the edge stops a tap or a scroll.
        .simultaneousGesture(DragGesture(minimumDistance: 20, coordinateSpace: .global).onEnded { drag in
            if drag.startLocation.x < 24 && drag.translation.width > 80 && abs(drag.translation.height) < drag.translation.width / 2 { back() }
        })
        .preferredColorScheme(look.night ? .dark : .light)
        .simultaneousGesture(TapGesture().onEnded { touch() })
        .task(id: touched) {
            // D-17: the toolbar goes three seconds after the last touch; D-30: the round buttons dim then.
            try? await Task.sleep(for: .seconds(3))
            if Task.isCancelled { return }
            withAnimation { toolbar = false; dimmed = true }
        }
        .onChange(of: session.song) { _, song in
            // D-43: a new song is announced, not interrupted: the page to its start, its bar lit for a second. By the
            // song's hash, so a song with the same title as the one before is announced too. No vibration, as on
            // Android, until both apps have it with its switch (FR-SING-02, the owner's decision of 2026-12-04).
            guard !song.isEmpty, session.current >= 0 else { return }
            // D-70: a push resumes following; with *Leider volgen* off the page stays where it is.
            paused = false
            if follow { go(to: Row.title(song)) }
            cue = song
            DispatchQueue.main.asyncAfter(deadline: .now() + 1) { if cue == song { cue = nil } }
        }
        // guiDesign D-26: a code the leader refused brings the question back; cancelling leaves the campfire.
        .coveredInBackground("wrong-code", while: session.status == "wrong_code")
        .appDialog(
            isPresented: session.status == "wrong_code", title: L("code_title", session.joined.map(campfireName) ?? ""), text: L("code_wrong"),
            confirm: DialogButton(label: L("code_join"), enabled: !code.isEmpty) { session.enterCode(code: code); code = "" },
            // As on Android: cancelling, or a tap beside it, leaves the campfire.
            dismiss: DialogButton(label: L("cancel")) { code = ""; session.leave() },
            onOutside: { code = ""; session.leave() }
        ) { CodeDialogFields(code: $code) }
        .appDialog(
            isPresented: confirmLeave, title: L("singer_leave_title"), text: L("singer_leave_text"),
            confirm: DialogButton(label: L("singer_leave")) { confirmLeave = false; session.leave() },
            dismiss: DialogButton(label: L("singer_stay")) { confirmLeave = false },
            onOutside: { confirmLeave = false }
        )
        .appDialog(
            isPresented: explainWords, title: L("words_title"), text: L("words_text"),
            confirm: DialogButton(label: L("words_close")) { explainWords = false }, dismiss: nil,
            onOutside: { explainWords = false }
        )
        .sheet(isPresented: $list) { songList }
        .onChange(of: list) { _, open in
            #if DEBUG
            print("singer: song list \(open ? "opened" : "closed"), \(session.songs.count) songs")
            #endif
        }
        .sheet(item: Binding(get: { info.map(InfoItem.init) }, set: { info = $0?.song })) { SongInfoView(song: $0.song) }
        .onAppear {
            UIApplication.shared.isIdleTimerDisabled = true
            if !opened, !session.song.isEmpty { opened = true; go(to: Row.title(session.song), animated: false) }
            #if DEBUG
            print("singer: lyric page shown, \(opened ? "opened before" : "first time")")
            #endif
        }
        .onDisappear { UIApplication.shared.isIdleTimerDisabled = false }
    }

    /// Whether the page still has the row [id] (a song may have been trimmed while the app was away).
    private func rowExists(_ id: String) -> Bool {
        session.songs.contains { song in
            id == Row.title(song.key) || (0..<(song.items?.count ?? 0)).contains { id == Row.item(song.key, $0) }
        }
    }

    /// Scrolls the page so that the row [id] is at the top.
    private func go(to id: String, animated: Bool = true) {
        top = id
        anchor = id
        // A song pushed while the app is away decides where the page stands; the line kept at leaving is dropped.
        away = nil
        DispatchQueue.main.async {
            if animated { withAnimation { proxy?.scrollTo(id, anchor: .top) } } else { proxy?.scrollTo(id, anchor: .top) }
        }
    }

    private func touch() {
        touched += 1
        if dimmed { withAnimation { dimmed = false } }
    }

    // MARK: The strip and the end

    /// D-20, D-36: 24 points, the name · the two words · the state, centred (the owner, 2026-12-04); only the name
    /// gives way when it is narrow.
    private var strip: some View {
        HStack(spacing: 0) {
            Spacer(minLength: 0)
            Text(session.joined.map(campfireName) ?? "").lineLimit(1).truncationMode(.tail).layoutPriority(0)
            Text(" · ").fixedSize()
            Text(session.joined.map(fingerprintText) ?? "").underline().fixedSize()
                .onTapGesture { explainWords = true }
                .accessibilityAddTraits(.isButton)
            Text(" · " + statusText).fixedSize()
            Spacer(minLength: 0)
        }
        .font(Typography.fixed(13))
        .foregroundStyle(colors.secondary)
        .padding(.horizontal, 16)
        .frame(height: 24)
        .frame(maxWidth: .infinity)
        .contentShape(Rectangle())
        .onTapGesture { withAnimation { toolbar.toggle() } }
        // D-81 (FRD v0.17): the reception view is a hidden feature, opened by pressing and holding the strip.
        .onLongPressGesture(minimumDuration: 0.5) { reception = true }
        .accessibilityElement(children: .combine)
        .accessibilityAction { withAnimation { toolbar.toggle() } }
        .accessibilityAction(named: L("words_title")) { explainWords = true }
        .accessibilityAction(named: L("reception_description")) { reception = true }
        // Android's back button asks before leaving (D-34); an iPhone has none, so the strip carries one at its left.
        .overlay(alignment: .leading) {
            Button { back() } label: {
                Image(systemName: "chevron.left").font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(colors.secondary)
                    .frame(width: 44, height: 44)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel(L("sheet_leave"))
        }
    }

    /// D-34: back asks before leaving; once ended there is nothing to ask.
    private func back() {
        if session.status == "ended" { session.leave() } else { confirmLeave = true }
    }

    /// D-34 (v0.19), as on Android: once ended, an orange bar with a warning sign; a tap leaves.
    private var endedBanner: some View {
        Button { session.leave() } label: {
            HStack(spacing: 12) {
                Text("⚠").font(.system(size: 18))
                Text(L("singer_ended_banner", session.joined.map(campfireName) ?? "")).font(Typography.fixed(15, .bold)).lineLimit(2)
                Spacer(minLength: 0)
            }
            .foregroundStyle(Palette.nightBlueDark)
            .padding(.horizontal, 16)
            .frame(maxWidth: .infinity, minHeight: 48)
            .background(Palette.fireOrange)
        }
        .buttonStyle(.plain)
    }

    // MARK: The page

    /// The page's rows in order, for the line taps, the jumps and the round buttons.
    private var rows: [Row] {
        var out: [Row] = []
        for (i, song) in session.songs.enumerated() {
            out.append(Row(id: Row.title(song.key), song: i, heading: true))
            for (j, item) in (song.items ?? []).enumerated() {
                out.append(Row(id: Row.item(song.key, j), song: i, heading: item.kind != "line" && item.kind != "remark" && item.kind != "gap"))
            }
        }
        return out
    }

    private var page: some View {
        let size = UIFontMetrics.default.scaledValue(for: lyricSizes[look.size])
        return GeometryReader { space in
            ScrollViewReader { reader in
            ScrollView {
                LazyVStack(alignment: .leading, spacing: 0) {
                    if session.songs.isEmpty {
                        Text(session.status == "ended" ? L("summary_title") : L("singer_waiting"))
                            .foregroundStyle(colors.secondary).padding(16).id(Row.waiting)
                    }
                    ForEach(Array(session.songs.enumerated()), id: \.element.key) { i, song in
                        titleRow(i, song)
                        if let items = song.items {
                            ForEach(Array(items.enumerated()), id: \.offset) { j, item in
                                row(item, size: size).padding(.horizontal, 16).id(Row.item(song.key, j))
                            }
                        } else {
                            Text(song.libraryOnly ? L("singer_library_only", song.library) : L("singer_receiving"))
                                .foregroundStyle(colors.secondary).padding(16)
                        }
                        Spacer().frame(height: 24)
                    }
                    // D-29 (v0.24): the page runs on below the last song, so a pushed song can come to the top.
                    if !session.songs.isEmpty { Spacer().frame(height: space.size.height * (reception ? 1.15 : 0.85)) }
                }
                .scrollTargetLayout()
                .contentShape(Rectangle())
                // FR-SING-11: a tap moves one line, down on the lower half of the page, up on the upper.
                .onTapGesture(coordinateSpace: .named("page")) { at in step(down: at.y > space.size.height / 2) }
                // D-17: a long press anywhere on the lyrics shows the toolbar too, a larger target than the strip.
                .onLongPressGesture(minimumDuration: 0.5) { withAnimation { toolbar = true }; touch() }
            }
            .coordinateSpace(name: "page")
            .scrollPosition(id: $top, anchor: .top)
            .onAppear { proxy = reader }
            // FR-DISP-04, D-42: on a rotation the line that was at the top stays at the top.
            .onChange(of: top) { _, now in if now != nil { kept = now } }
            .onChange(of: space.size) { _, size in
                #if DEBUG
                print("singer: page size \(Int(size.width))x\(Int(size.height)), top kept \(kept == nil ? "none" : "a row")")
                #endif
                guard let line = kept else { return }
                DispatchQueue.main.async { reader.scrollTo(line, anchor: .top); top = line }
            }
            // D-47: a song placed above the one at the top does not move the page.
            .onChange(of: session.songs.count) { _, _ in if let anchor { go(to: anchor, animated: false) } }
            .onChange(of: phase) { _, now in
                if now == .background { away = top ?? kept; return }
                guard now == .active, let line = away else { return }
                away = nil
                #if DEBUG
                print("singer: back in front, top \(top == line ? "unchanged" : "moved, put back")")
                #endif
                // A pushed song that arrived meanwhile went through go(to:), which drops [away] (D-43, D-70); otherwise
                // the line comes back.
                if top != line, rowExists(line) {
                    DispatchQueue.main.async { reader.scrollTo(line, anchor: .top); top = line; anchor = line }
                }
            }
            // FR-SING-13: a sideways swipe jumps to the next verse or chorus (to the left) or the previous one.
            .simultaneousGesture(DragGesture(minimumDistance: 24).onChanged { _ in
                #if DEBUG
                if anchor != nil || !paused { print("singer: page moved by hand") }
                #endif
                anchor = nil; paused = true
            }.onEnded { drag in
                let dx = drag.translation.width, dy = drag.translation.height
                if abs(dx) > 64 && abs(dx) > 2 * abs(dy) { jump(forward: dx < 0) }
            })
            }
        }
    }

    /// D-29: a song's title row with its place in the list; the current song carries the orange bar, lit wider for a
    /// second after a push (D-43).
    private func titleRow(_ i: Int, _ song: SungSong) -> some View {
        let current = i == Int(session.current)
        return VStack(spacing: 0) {
            if i > 0 { Rectangle().fill(colors.divider).frame(height: 1) }
            HStack(spacing: 12) {
                Rectangle().fill(current ? Palette.fireOrange : .clear).frame(width: cue == song.key ? 8 : 4, height: 24)
                Text("\(i + 1) · \(song.title)").font(Typography.fixed(UIFontMetrics.default.scaledValue(for: 22), .bold))
                    .foregroundStyle(colors.lyric)
                    .accessibilityAddTraits(.isHeader)
                Spacer(minLength: 0)
                // D-29 (v0.21): about a centimetre showing how much of the current song is in, while it is coming in.
                // Decided by the song itself, as on Android: white until a block is in, gone as soon as the lyrics are.
                if current && song.items == nil && !song.libraryOnly && session.status != "ended" { Blocks(blocks: session.collecting ?? "", emptyAsPending: true).frame(width: 63, height: 8) }
            }
            .padding(16)
            .animation(.easeOut(duration: 0.2), value: cue)
        }
        .id(Row.title(song.key))
    }

    @ViewBuilder private func row(_ item: LyricItem, size: CGFloat) -> some View {
        switch item.kind {
        case "line": LyricLine(text: item.text, size: size, color: colors.lyric)
        // Roboto's italic face, bundled for this (D-94).
        case "remark": Text(item.text).font(Typography.fixed(UIFontMetrics.default.scaledValue(for: 16)).italic()).foregroundStyle(colors.secondary)
        case "gap": Spacer().frame(height: 12)
        default:
            Text(heading(item)).font(Typography.fixed(UIFontMetrics.default.scaledValue(for: 14))).foregroundStyle(colors.secondary).padding(.top, 20)
                .accessibilityAddTraits(.isHeader)
        }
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

    // MARK: Moving through the page

    /// Where the top of the page is in [rows]; the first row when it is not known.
    private func topIndex(_ rows: [Row]) -> Int { rows.firstIndex { $0.id == top } ?? 0 }

    /// FR-SING-11: one row down or up; a wrapped line moves as one.
    private func step(down: Bool) {
        let rows = rows
        guard !rows.isEmpty else { return }
        let at = topIndex(rows)
        let next = min(max(at + (down ? 1 : -1), 0), rows.count - 1)
        paused = true
        go(to: rows[next].id)
    }

    /// FR-SING-13, D-29: the next heading below the top of the page, or the one above it; past the last of a
    /// song, the next song's title; before the first, the song's title.
    private func jump(forward: Bool) {
        let rows = rows
        guard !rows.isEmpty else { return }
        let at = topIndex(rows)
        let target = forward ? rows[(at + 1)...].first { $0.heading } : rows[..<at].last { $0.heading }
        if let target { paused = true; go(to: target.id) }
    }

    /// The song the top of the page is in.
    private var songInView: Int { rows.first { $0.id == top }?.song ?? 0 }

    // MARK: Round buttons, the chip back to the current song

    private var overlays: some View {
        let inView = songInView
        let current = Int(session.current)
        let keys = session.songs.map(\.key)
        let atTitle = keys.indices.contains(inView) && top == Row.title(keys[inView])
        return ZStack(alignment: .bottomTrailing) {
            Color.clear
            // D-29, FR-SING-14: away from the current song, the chip that returns to it in one tap.
            if current >= 0 && inView != current {
                Button(L("singer_back_to_current")) { paused = false; go(to: Row.title(keys[current])) }
                    .font(Typography.fixed(15, .bold))
                    .foregroundStyle(Palette.nightBlueDark)
                    .padding(.horizontal, 20).padding(.vertical, 12)
                    .background(Palette.fireOrange, in: Capsule())
                    .frame(maxWidth: .infinity)
                    .padding(.trailing, 88 - 16)
                    .padding(.bottom, 24)
            }
            // D-30: previous song (or the start of this one), the song list, the next song; dimmed after 3 s.
            VStack(spacing: 12) {
                round("chevron.up", L("round_prev"), enabled: inView > 0 || !atTitle) {
                    paused = true
                    go(to: Row.title(keys[atTitle ? inView - 1 : inView]))
                }
                round("list.bullet", L("round_list"), enabled: true) { list = true }
                round("chevron.down", L("round_next"), enabled: inView < session.songs.count - 1) {
                    paused = true
                    go(to: Row.title(keys[inView + 1]))
                }
            }
            .opacity(dimmed ? 0.4 : 1)
        }
        .padding(16)
    }

    private func round(_ icon: String, _ label: String, enabled: Bool, _ action: @escaping () -> Void) -> some View {
        Button { touch(); action() } label: {
            Image(systemName: icon).font(.system(size: 22, weight: .semibold))
                .foregroundStyle((look.night ? Color.white : Color.black).opacity(enabled ? 1 : 0.3))
                .frame(width: 56, height: 56)
                .background(look.night ? Color(white: 0x1A / 255.0).opacity(0.8) : Color(white: 0xE6 / 255.0).opacity(0.8), in: Circle())
        }
        .buttonStyle(.plain)
        .disabled(!enabled)
        .accessibilityLabel(label)
    }

    /// D-31: the song list, the current song first with the orange bar, then the songs in order, sung ones with a
    /// check; a tap goes to that song. It ends with *Kampvuur verlaten* (D-34). Dark in both themes, as on Android.
    private var songList: some View {
        let current = Int(session.current)
        let songs = Array(session.songs.enumerated())
        return VStack(spacing: 0) {
            // D-94: Android's tab row with the one tab the iPhone has (no songbook, A-34): the name centred in
            // Material's tab text, the orange line under it.
            VStack(spacing: 0) {
                Text(L("round_list")).font(Typography.titleSmall).foregroundStyle(Palette.white)
                    .frame(maxWidth: .infinity, minHeight: 48)
                Rectangle().fill(Palette.fireOrange).frame(height: 2)
            }
            .padding(.top, 12)
            .accessibilityElement(children: .combine)
            .accessibilityAddTraits(.isHeader)
            List {
                if current >= 0, current < songs.count { listRow(current, songs[current].element) }
                ForEach(songs.filter { $0.offset != current }, id: \.offset) { i, song in listRow(i, song) }
            }
            .listStyle(.plain)
            // Pinned under the list, so it is in view however many songs there are and however far the sheet is pulled
            // up; on Android it is the list's last row.
            .safeAreaInset(edge: .bottom, spacing: 0) {
                VStack(spacing: 0) {
                    Rectangle().fill(LyricColors.night.divider).frame(height: 1)
                    Button {
                        list = false
                        // The question after the sheet has gone: an alert asked for while it is closing can be lost.
                        if session.status == "ended" { session.leave() } else {
                            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { confirmLeave = true }
                        }
                    } label: {
                        Text(L("sheet_leave")).font(Typography.font(16, .body, .bold)).foregroundStyle(Palette.fireOrange)
                            .frame(maxWidth: .infinity, minHeight: 52, alignment: .leading)
                            .padding(.horizontal, 16)
                            .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                }
                .background(Color(white: 0x12 / 255.0))
            }
            .scrollContentBackground(.hidden)
            .background(Color(white: 0x12 / 255.0))
        }
        .background(Color(white: 0x12 / 255.0))
        // Android's sheet has a handle at the top; this is iOS's.
        .presentationDragIndicator(.visible)
        .presentationDetents([.medium, .large])
        .environment(\.colorScheme, .dark)
    }

    private func listRow(_ i: Int, _ song: SungSong) -> some View {
        let current = i == Int(session.current)
        return Button {
            list = false
            paused = true
            go(to: Row.title(song.key))
        } label: {
            HStack(spacing: 12) {
                Rectangle().fill(current ? Palette.fireOrange : .clear).frame(width: 4, height: 24)
                Text(song.title).font(Typography.fixed(18, current ? .bold : .regular)).lineLimit(1)
                Spacer(minLength: 0)
                if !current { Text("✓").foregroundStyle(LyricColors.night.secondary) }
            }
            .foregroundStyle(Color.white)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .listRowBackground(Color(white: 0x12 / 255.0))
    }

    // MARK: The toolbar

    /// D-17: dark in both themes; the theme, smaller and larger, the song info of the song in view, and *Leider volgen*
    /// (FR-SING-12). Fit to width, brightness and keep-screen-on are not built on iOS.
    private var toolbarView: some View {
        let inView = session.songs.indices.contains(songInView) ? session.songs[songInView] : nil
        let following = follow && !paused
        return VStack(spacing: 0) {
            HStack(spacing: 4) {
                toolButton(look.night ? L("toolbar_day") : L("toolbar_night")) {
                    #if DEBUG
                    print("singer: theme button tapped")
                    #endif
                    look.night.toggle(); touch()
                }
                toolButton(L("toolbar_smaller"), enabled: look.size > 0) { look.size -= 1; touch() }
                toolButton(L("toolbar_larger"), enabled: look.size < lyricSizes.count - 1) { look.size += 1; touch() }
            }
            HStack(spacing: 4) {
                toolButton(L("toolbar_info"), enabled: inView?.info != nil) { withAnimation { toolbar = false }; info = inView }
                // FR-SING-12, D-70: shown on while following; switching it on goes to the current song.
                Button {
                    touch()
                    if following { follow = false } else {
                        follow = true
                        paused = false
                        if session.current >= 0, session.songs.indices.contains(Int(session.current)) { go(to: Row.title(session.songs[Int(session.current)].key)) }
                    }
                } label: {
                    HStack(spacing: 6) {
                        Image(systemName: following ? "checkmark.circle.fill" : "circle")
                            .foregroundStyle(following ? Palette.fireOrange : Palette.offWhite)
                        Text(L("toolbar_follow"))
                    }
                    .font(Typography.fixed(15, .semibold))
                    .foregroundStyle(Palette.white)
                    .padding(.horizontal, 10).frame(minHeight: 48)
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(following ? .isSelected : [])
            }
        }
        .padding(6)
        .background(Palette.nightBlueDark.opacity(0.9), in: RoundedRectangle(cornerRadius: 20))
        .environment(\.colorScheme, .dark)
    }

    private func toolButton(_ text: String, enabled: Bool = true, _ action: @escaping () -> Void) -> some View {
        Button(text, action: action)
            .font(Typography.fixed(15, .semibold))
            .foregroundStyle(enabled ? Palette.white : Palette.offWhite.opacity(0.4))
            .padding(.horizontal, 10).frame(minHeight: 48)
            .disabled(!enabled)
    }
}

/// D-81 (v0.54): the rows shown before anything is on the air.
private let nothingOnAir = [
    ReceptionRow(kind: "song", blocks: "", position: 0, current: false, title: "", onAir: true),
    ReceptionRow(kind: "setlist", blocks: "", position: 0, current: false, title: "", onAir: true),
]

/// A row of the page by its scroll id: a song's title row, an item of a song, or the waiting text. The ids are
/// made from the song's content hash, so a song placed above (D-47) does not move the page.
private struct Row {
    let id: String
    let song: Int
    let heading: Bool

    static let waiting = "-"
    static func title(_ key: String) -> String { key }
    static func item(_ key: String, _ item: Int) -> String { key + "#" + String(item) }
}

private struct InfoItem: Identifiable {
    let song: SungSong
    var id: String { song.key }
}

/// The song-info sheet of guiDesign D-45 (FR-SING-15): the song file's metadata in D-45's order and only what is
/// there, then where it came from. Dark in both themes, as on Android.
struct SongInfoView: View {
    let song: SungSong

    var body: some View {
        let info = song.info
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                Text(info?.title ?? song.title).font(Typography.fixed(22, .bold))
                if let sub = info?.subtitle, !sub.isEmpty { Text(sub).font(Typography.fixed(16)).foregroundStyle(LyricColors.night.secondary) }
                Spacer().frame(height: 8)
                field(L("info_lyricist"), info?.lyricists)
                field(L("info_composer"), info?.composers)
                field(L("info_melody"), info?.melody)
                field(L("info_year"), info?.year)
                field(L("info_copyright"), info.flatMap { $0.copyright.isEmpty ? nil : "© " + $0.copyright })
                field(L("info_licence"), info?.license)
                field(L("info_source"), info?.source)
                field(L("info_tags"), info?.tags)
                field(L("info_library"), L("info_from_leader"))
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(16)
        }
        .foregroundStyle(Color.white)
        .background(Color(white: 0x12 / 255.0))
        .presentationDetents([.medium, .large])
        .environment(\.colorScheme, .dark)
    }

    @ViewBuilder private func field(_ label: String, _ value: String?) -> some View {
        if let value, !value.isEmpty {
            VStack(alignment: .leading, spacing: 2) {
                Text(label).font(Typography.fixed(13)).foregroundStyle(LyricColors.night.secondary)
                Text(value).font(Typography.fixed(16))
            }
            .padding(.vertical, 6)
        }
    }
}
