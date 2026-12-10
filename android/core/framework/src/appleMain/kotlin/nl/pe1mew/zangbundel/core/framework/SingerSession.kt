// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.framework

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import nl.pe1mew.zangbundel.core.model.GatheringId
import nl.pe1mew.zangbundel.core.model.SingerState
import nl.pe1mew.zangbundel.core.model.SongRef
import nl.pe1mew.zangbundel.core.model.toHexString2
import nl.pe1mew.zangbundel.core.protocol.Transport
import nl.pe1mew.zangbundel.core.protocol.beacon.Beacon
import nl.pe1mew.zangbundel.core.protocol.beacon.BeaconCodec
import nl.pe1mew.zangbundel.core.protocol.beacon.GatheringList
import nl.pe1mew.zangbundel.core.protocol.beacon.JoinLink
import nl.pe1mew.zangbundel.core.protocol.engine.Admission
import nl.pe1mew.zangbundel.core.protocol.engine.SingerEngine
import nl.pe1mew.zangbundel.core.protocol.frame.Reassembler
import nl.pe1mew.zangbundel.core.protocol.payload.DocumentType
import nl.pe1mew.zangbundel.core.protocol.payload.JoinRequest
import nl.pe1mew.zangbundel.core.protocol.payload.JoinResponse
import nl.pe1mew.zangbundel.core.protocol.payload.SongDocument
import nl.pe1mew.zangbundel.core.protocol.payload.truncateChars
import nl.pe1mew.zangbundel.core.songformat.Item
import nl.pe1mew.zangbundel.core.songformat.Kind
import nl.pe1mew.zangbundel.core.songformat.Part
import nl.pe1mew.zangbundel.core.songformat.Song
import nl.pe1mew.zangbundel.core.songformat.SongParser
import nl.pe1mew.zangbundel.platform.apple.AppleCrypto
import nl.pe1mew.zangbundel.platform.apple.AppleTransport
import kotlin.time.TimeSource

/** A campfire heard nearby. [first] and [second] are where its two words stand in the word lists (ble-protocol 6.6). */
class Campfire(val id: String, val name: String, val needsCode: Boolean, val first: Int, val second: Int, val rssi: Int)

/** One thing on the lyric page: a section heading (`verse`, `chorus`, `bridge`), a `line`, a `remark` or a `gap`. */
class LyricItem(val kind: String, val text: String, val number: Int)

/** A song file's metadata as guiDesign D-45 shows it; a list is joined with commas, an absent value is empty. */
class SongInfo(
    val title: String, val subtitle: String, val lyricists: String, val composers: String, val melody: String,
    val year: String, val copyright: String, val license: String, val source: String, val tags: String,
)

/**
 * One song on the singer's page (guiDesign D-29, D-47): [key] its library, song id and content hash, unique on the page; [items] null while it is still
 * coming in, or for good when [libraryOnly] (the leader sends only its reference, to be shown from the library
 * [library], which the iOS app does not have); [info] null until it is in.
 */
/**
 * One row of the reception view (guiDesign D-81, FR-SING-05), as the Android app draws it from the same engine:
 * [kind] `song`, `setlist` or `ahead` (one row per setlist position, [position] from 1, when the leader sends songs
 * ahead); [blocks] one character per source block, `r` received, `p` still to come, `m` missed, empty when no frame
 * has come yet; [title] the song's title when it was pushed, else empty; [onAir] false for a setlist entry that has
 * no song to send.
 */
class ReceptionRow(val kind: String, val blocks: String, val position: Int, val current: Boolean, val title: String, val onAir: Boolean)

class SungSong(val key: String, val title: String, val items: List<LyricItem>?, val libraryOnly: Boolean, val library: String, val info: SongInfo?)

/**
 * The singer's side of a campfire for the iOS app: campfires in range, joining one, with its join code when
 * it has one and the singer's name when there is one, and the current song as the leader sends it
 * (architecture A-30). It runs the shared [SingerEngine] on the CoreBluetooth
 * transport; Swift reads the properties and is told through [onChange] when one of them changed. Everything
 * happens on the main thread. Nothing is stored: what was received is gone when the session is left.
 *
 * The name and the code are given at [join], sealed to the leader by the engine, and kept nowhere here
 * beyond the session (assessment SP-49).
 *
 * Not built yet: joining from a QR code, requests, the setlist, the library.
 */
class SingerSession(private val onChange: () -> Unit) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val transport = AppleTransport()
    private val crypto = AppleCrypto()
    private val started = TimeSource.Monotonic.markNow()
    private fun now(): Long = started.elapsedNow().inWholeMilliseconds

    /** [endedAt]: when its beacons began to say "ended" ([GatheringList]); null while they do not. */
    private class Heard(val beacon: Beacon, val rssi: Int, val at: Long, val endedAt: Long? = null)
    private val heard = LinkedHashMap<String, Heard>()
    private var engine: SingerEngine? = null
    /** A song on the page as the session keeps it; [song] null until received. [earlier]: its setlist position when sung before the singer joined (D-47). */
    private inner class Entry(val ref: SongRef, val title: String, val song: Song?, val libraryOnly: Boolean, val earlier: Int?) {
        val shown: SungSong by lazy {
            SungSong(keyOf(ref), song?.meta?.title ?: title, song?.let(::items), libraryOnly, ref.library.value, song?.meta?.let(::info))
        }
    }
    /** The page: the songs of this campfire in the order the leader pushed them, the ones sung earlier first. Gone when left or ended. */
    private val entries = ArrayList<Entry>()
    /** The song the latest verified state (or a hint) names as current, or null when none is. */
    private var currentRef: SongRef? = null
    /** BLE 7.5: the song a beacon hinted at before the state confirmed it, and whether the hint put it on the page. */
    private var hintedRef: SongRef? = null
    private var hintAdded = false
    private var singing: Job? = null
    /** With a join code nothing received is shown until the leader accepts it (SP-43, SP-49). */
    private var admission = Admission<SingerEngine.Event>(admitted = true)

    /** `unknown`, `on`, `off`, `not_allowed` or `not_supported`. */
    var bluetooth: String = "unknown"
        private set
    var campfires: List<Campfire> = emptyList()
        private set
    /** The campfire joined, or null on the list. */
    var joined: Campfire? = null
        private set
    /**
     * While joined: `connecting`, `connected`, `reconnecting` (contact with the leader lost and being looked for,
     * FR-GATH-10), `wrong_code` (the leader refused the code: [enterCode]), `refused` or `ended`.
     */
    var status: String = ""
        private set
    /** Joined from a join link (guiDesign D-35): the leader's key is pinned from the link's QR code. */
    var viaLink: Boolean = false
        private set
    /** D-35: the engine has heard the campfire of the link and is checking it. */
    var found: Boolean = false
        private set
    /** D-35, FR-GATH-19: a campfire with the link's identifier was heard, but its state is not signed by the link's key. */
    var notTheCampfire: Boolean = false
        private set
    /** The songs of the page, in order (guiDesign D-29). */
    var songs: List<SungSong> = emptyList()
        private set
    /** Where the current song is in [songs], or -1 when none is (none pushed yet, or cleared). */
    var current: Int = -1
        private set
    /** The leader cleared the current song (D-65): nothing is current, the page stays. */
    var cleared: Boolean = false
        private set
    /** The current song's title, empty when none. */
    var title: String = ""
        private set
    /** The current song's content hash, empty when none: changes when the leader moves to another song, also one of the same title. */
    var song: String = ""
        private set
    /** The current song's lines, empty while it is coming in. */
    var lyrics: List<LyricItem> = emptyList()
        private set
    /** The reception view's rows (D-81), refreshed every half second while joined and admitted; empty before anything is on the air. */
    var reception: List<ReceptionRow> = emptyList()
        private set
    /**
     * D-29's song bar: the current song's blocks while it is still coming in, as in [ReceptionRow.blocks]; null when
     * no song is coming in.
     */
    var collecting: String? = null
        private set
    /** Counts for the development build: documents delivered and repairs made. */
    var delivered: Int = 0
        private set
    var repairs: Int = 0
        private set
    /** For the development build: campfires left, and how many of those the leader was told of. */
    var leaves: Int = 0
        private set
    var leavesTold: Int = 0
        private set

    /** Starts listening for campfires. The first call makes iOS ask for Bluetooth. */
    fun start() {
        scope.launch {
            transport.radio.collect {
                bluetooth = it.name.lowercase()
                onChange()
            }
        }
        scope.launch { transport.scanResults().collect(::scanned) }
        scope.launch { transport.startScan(Transport.ScanMode.DISCOVERY) }
        scope.launch {
            while (isActive) {
                delay(PRUNE_EVERY_MS)
                val before = heard.size
                heard.values.removeAll { now() - it.at > FORGET_AFTER_MS }
                if (heard.size != before) publish()
            }
        }
    }

    private fun scanned(result: Transport.ScanResult) {
        val beacon = result.manufacturerData?.let(BeaconCodec::decodeA) ?: return
        val id = beacon.gid.bytes.toHexString2()
        val known = heard[id]
        val now = now()
        // The rule the Android list has: one unsigned "ended" beacon removes nothing (assessment SP-51).
        when (GatheringList.on(beacon.ended, beacon.relay, known != null, known?.endedAt, now)) {
            GatheringList.Action.IGNORE -> return
            GatheringList.Action.MARK -> { heard[id] = Heard(known!!.beacon, known.rssi, known.at, now); return }
            GatheringList.Action.REMOVE -> { heard.remove(id); publish() }
            GatheringList.Action.LIST -> {
                heard[id] = Heard(beacon, result.rssi, now)
                if (known == null || known.beacon.name != beacon.name || known.beacon.codeRequired != beacon.codeRequired) publish()
            }
        }
    }

    private fun publish() {
        if (heard.size > MAX_CAMPFIRES) heard.keys.take(heard.size - MAX_CAMPFIRES).forEach(heard::remove)
        campfires = heard.map { (id, h) -> campfire(id, h.beacon, h.rssi) }.sortedByDescending { it.rssi }
        onChange()
    }

    private fun campfire(id: String, beacon: Beacon, rssi: Int) = Campfire(
        id, beacon.name, beacon.codeRequired, beacon.gid.bytes[0].toInt() and 0xFF, beacon.gid.bytes[1].toInt() and 0xFF, rssi,
    )

    /**
     * Joins the campfire with this id from [campfires]. [code] is the join code the singer typed, needed when
     * the campfire asks for one (FR-GATH-05); [name] is the name the singer chose for the leader, or null or
     * empty for none (FR-SING-01). Both go to the leader sealed and are not kept after the session.
     */
    fun join(id: String, code: String?, name: String?) {
        val target = heard[id] ?: return
        val typed = code?.let(::cleanCode)?.ifEmpty { null }
        if (joined != null || (target.beacon.codeRequired && typed == null)) return
        sing(target.beacon.gid, campfire(id, target.beacon, target.rssi), typed, name, pinnedKey = null)
    }

    /**
     * Joins the campfire of a join link (ble-protocol 6.5, guiDesign D-35, FR-GATH-19, FR-GATH-20): the
     * `https` form of the QR code or the `zangbundel:` form the join page's button opens. The leader's key is
     * pinned from the link before anything is heard, and the link's join code is used without asking. The
     * campfire need not be in [campfires]: one shown only by its QR code is listed with the lock but can be
     * joined only this way (D-22). Its name is the link's, never an unsigned beacon's; empty when the link has
     * none, and the screen then shows the two words, as Android does (D-35). Returns false
     * when [link] is not a valid join link (malformed, or a key that does not match the identifier), true
     * otherwise; a link that comes while a campfire is joined changes nothing.
     */
    fun joinLink(link: String, name: String?): Boolean {
        val parsed = JoinLink.parse(link, crypto) ?: return false
        if (joined != null) return true
        val gid = parsed.gid
        val shown = Campfire(
            gid.bytes.toHexString2(), parsed.name ?: "", parsed.code != null,
            gid.bytes[0].toInt() and 0xFF, gid.bytes[1].toInt() and 0xFF, heard[gid.bytes.toHexString2()]?.rssi ?: 0,
        )
        sing(gid, shown, parsed.code?.let(::cleanCode)?.ifEmpty { null }, name, pinnedKey = parsed.pk)
        return true
    }

    /** Whether [link] is a valid join link (ble-protocol 6.5), checked as [joinLink] checks it; joins nothing. */
    fun isJoinLink(link: String): Boolean = JoinLink.parse(link, crypto) != null

    private fun sing(gid: GatheringId, shown: Campfire, typed: String?, name: String?, pinnedKey: ByteArray?) {
        joined = shown
        viaLink = pinnedKey != null
        found = false
        notTheCampfire = false
        status = "connecting"
        forget()
        delivered = 0
        repairs = 0
        onChange()
        val job = Job(scope.coroutineContext[Job])
        val own = CoroutineScope(scope.coroutineContext + job)
        admission = Admission(admitted = typed == null, keep = { it.forThePage })
        val e = SingerEngine(
            transport, crypto, own, ::now, chooses = { it.gid == gid }, name = name?.let(::cleanName)?.ifEmpty { null }, code = typed,
            pinnedKey = pinnedKey,
        )
        engine = e
        singing = job
        // Only this engine's events: one left a moment ago may still end its own campfire while it tells its leader.
        own.launch { e.events.collect { if (engine === e) happened(it) } }
        // D-81, D-29: the reception view and the song bar, from the engine every half second, as the Android app does.
        own.launch {
            while (isActive) {
                delay(RECEPTION_EVERY_MS)
                if (engine !== e) break
                if (!admission.admitted) continue      // SP-43: nothing of the campfire before the code is accepted
                if (status == "ended") continue        // nothing is coming any more
                val rows = e.reception()
                if (engine !== e) break                // left or rejoined while the engine was busy
                if (status == "ended") continue        // ended while the engine was busy
                val titles = entries.associate { it.ref to it.shown.title }
                val now = rows.map { r ->
                    val kind = when (r.doc) { DocumentType.SONG -> "song"; DocumentType.SETLIST -> "setlist"; else -> "ahead" }
                    ReceptionRow(kind, blocks(r.blocks), r.position ?: 0, r.current, r.ref?.let(titles::get) ?: "", r.onAir)
                }
                val waiting = entries.getOrNull(current)?.let { it.song == null && !it.libraryOnly } == true
                val bar = if (waiting) rows.firstOrNull { it.doc == DocumentType.SONG }?.blocks?.let(::blocks) else null
                if (same(now, reception) && bar == collecting) continue
                reception = now
                collecting = bar
                onChange()
            }
        }
        // Lost contact is a state of the engine, not an event: looked at once a second, as the Android app does.
        own.launch {
            while (isActive) {
                delay(FOLLOW_EVERY_MS)
                if (engine !== e) break
                // D-35: heard and being checked, as Android's joining screen says.
                if (viaLink && !found && e.machine.state != SingerState.IDLE) { found = true; onChange() }
                val next = when (e.machine.state) {
                    SingerState.RECONNECTING -> if (status == "connected") "reconnecting" else null
                    SingerState.LISTENING, SingerState.REPAIRING -> if (status == "reconnecting") "connected" else null
                    // As Android does: the engine's end counts even if its event did not reach this session.
                    SingerState.ENDED -> if (status != "ended") "ended" else null
                    else -> null
                }
                if (next == "ended") { ended(); onChange() } else if (next != null) { status = next; onChange() }
            }
        }
        e.start()
    }

    /** After `wrong_code`: registers again with the code the singer typed now. */
    fun enterCode(code: String) {
        val e = engine ?: return
        val typed = cleanCode(code)
        if (status != "wrong_code" || typed.isEmpty()) return
        status = "connecting"
        onChange()
        scope.launch { if (engine === e) e.enterCode(typed) }
    }

    private fun happened(event: SingerEngine.Event) {
        // Once ended nothing more comes onto the page: the leader's final state would bring back an empty current song.
        if (status == "ended") return
        when (event) {
            is SingerEngine.Event.Joined -> when (event.result) {
                JoinResponse.ACCEPTED -> {
                    status = "connected"
                    admission.admit().forEach(::shown)
                }
                JoinResponse.WRONG_CODE -> status = "wrong_code"
                else -> status = "refused"
            }
            is SingerEngine.Event.NotTheCampfire -> notTheCampfire = true
            is SingerEngine.Event.Ended -> {
                // As on Android (guiDesign D-37): the page stays readable until the singer leaves, and what the campfire
                // sent goes then ([leave], FR-DATA-01 as amended in FRD v0.30); the reception view and the song bar stop.
                // The gathering memory is not built yet.
                ended()
            }
            else -> {
                // Nothing to tell the screen when the event is held until the leader accepts the code, or changes nothing.
                if (admission.offer(event).count(::shown) == 0) return
            }
        }
        onChange()
    }

    /** One event of an admitted singer, on the page; false when it changes nothing there. */
    private fun shown(event: SingerEngine.Event): Boolean {
        when (event) {
            is SingerEngine.Event.Delivered -> {
                delivered++
                when (event.doc) {
                    DocumentType.STATE -> moved()
                    DocumentType.SONG -> received(event)
                }
            }
            is SingerEngine.Event.EarlierSong -> earlier(event)
            is SingerEngine.Event.HintedSong -> hinted(event)
            is SingerEngine.Event.HintWithdrawn -> unhinted(event)
            is SingerEngine.Event.Repaired -> if (event.ok) repairs++
            else -> return false
        }
        page()
        return true
    }

    // The page follows the Android app's singer (`Gathering.current`, `received`, `earlier`, `hinted`, `unhinted`, `place`).

    /** A new state: the current song moves; a song not yet received gets its place with the state's title (D-29). */
    private fun moved() {
        val body = engine?.state?.body ?: return
        hintedRef = null      // the engine confirmed or withdrew any hint before delivering this state
        val cur = body.cur
        if (cur == null) {
            // D-65: cleared; nothing is current, the songs stay on the page.
            if (currentRef != null) { currentRef = null; cleared = true }
            return
        }
        currentRef = cur
        cleared = false
        if (entries.none { it.ref == cur }) add(Entry(cur, body.title ?: cur.song.value, null, libraryOnly = DocumentType.SONG !in body.docs, earlier = null))
    }

    /** FR-BLE-04: a song is shown only when its file hashes to the reference the signed state named. */
    private fun received(event: SingerEngine.Event.Delivered) {
        val document = try { SongDocument.decode(event.document()) } catch (e: Exception) { return }
        if (!document.fileMatchesHash(crypto)) return
        place(document.ref, SongParser.parse(document.file).song ?: return)
    }

    /** D-47: a song sung before this singer joined, placed before the songs pushed since, in setlist order among the earlier ones. */
    private fun earlier(event: SingerEngine.Event.EarlierSong) {
        if (entries.any { it.ref == event.song.ref }) return
        val song = SongParser.parse(event.song.file).song ?: return
        val at = entries.indexOfFirst { it.earlier == null || it.earlier > event.position }.takeIf { it >= 0 } ?: entries.size
        entries.add(at, Entry(event.song.ref, song.meta.title, song, libraryOnly = false, earlier = event.position))
        trim()
    }

    /** BLE 7.5: the beacon named a song held ahead; it is the current song now, until the state says otherwise. */
    private fun hinted(event: SingerEngine.Event.HintedSong) {
        val song = SongParser.parse(event.song.file).song ?: return
        hintAdded = entries.none { it.ref == event.song.ref }
        hintedRef = event.song.ref
        currentRef = event.song.ref
        cleared = false
        place(event.song.ref, song)
    }

    /** The hint was not confirmed: the page as the applied state has it, without the hinted song if the hint brought it. */
    private fun unhinted(event: SingerEngine.Event.HintWithdrawn) {
        if (hintedRef != event.ref) return
        hintedRef = null
        if (hintAdded) entries.removeAll { it.ref == event.ref }
        currentRef = engine?.state?.body?.cur
    }

    private fun place(ref: SongRef, song: Song) {
        val at = entries.indexOfFirst { it.ref == ref }
        if (at >= 0) entries[at] = Entry(ref, song.meta.title, song, libraryOnly = false, earlier = entries[at].earlier)
        else add(Entry(ref, song.meta.title, song, libraryOnly = false, earlier = null))
    }

    private fun add(entry: Entry) {
        entries.add(entry)
        trim()
    }

    /** A long evening's songs; beyond [MAX_SONGS] the oldest that is not current goes (Android keeps them all); if the leader returns to it, it comes back with its title until it is sent again. */
    private fun trim() {
        while (entries.size > MAX_SONGS) {
            val i = entries.indexOfFirst { it.ref != currentRef }.takeIf { it >= 0 } ?: return
            entries.removeAt(i)
        }
    }

    /** The page's properties from [entries]. */
    private fun page() {
        songs = entries.map { it.shown }
        // As on Android (`Gathering.place`): with no song named yet and nothing cleared, the last song in is the current one.
        current = entries.indexOfFirst { it.ref == currentRef }.takeIf { it >= 0 || currentRef != null || cleared } ?: entries.lastIndex
        val now = songs.getOrNull(current)
        title = now?.title ?: ""
        song = now?.key ?: ""
        lyrics = now?.items ?: emptyList()
    }

    private fun ended() {
        status = "ended"
        reception = emptyList()
        collecting = null
    }

    private fun forget() {
        entries.clear()
        currentRef = null
        hintedRef = null
        cleared = false
        reception = emptyList()
        collecting = null
        page()
    }

    private fun blocks(list: List<Reassembler.Block>): String = buildString {
        for (b in list) append(when (b) { Reassembler.Block.RECEIVED -> 'r'; Reassembler.Block.MISSED -> 'm'; Reassembler.Block.PENDING -> 'p' })
    }

    private fun same(a: List<ReceptionRow>, b: List<ReceptionRow>) = a.size == b.size && a.indices.all { i ->
        val x = a[i]; val y = b[i]
        x.kind == y.kind && x.blocks == y.blocks && x.position == y.position && x.current == y.current && x.title == y.title && x.onAir == y.onAir
    }

    private fun keyOf(ref: SongRef) = ref.library.value + "/" + ref.song.value + "/" + ref.hash.toHex()

    private fun info(meta: nl.pe1mew.zangbundel.core.songformat.SongMeta) = SongInfo(
        meta.title, meta.subtitle ?: "", meta.lyricists.joinToString(", "), meta.composers.joinToString(", "), meta.melody ?: "",
        meta.year ?: "", meta.copyright ?: "", meta.license ?: "", meta.source ?: "", meta.tags.joinToString(", "),
    )

    private fun items(song: Song): List<LyricItem> = buildList {
        for (part in song.body) when (part) {
            is Part.Remark -> add(LyricItem("remark", part.text, 0))
            is Part.Section -> {
                val kind = when (part.kind) { Kind.VERSE -> "verse"; Kind.CHORUS -> "chorus"; Kind.BRIDGE -> "bridge" }
                add(LyricItem(kind, part.label ?: "", part.verseNumber ?: 0))
                for (item in part.items) when (item) {
                    is Item.Line -> add(LyricItem("line", item.text, item.number))
                    is Item.Remark -> add(LyricItem("remark", item.text, 0))
                    Item.Gap -> add(LyricItem("gap", "", 0))
                }
            }
        }
    }

    /** Leaves the campfire: tells the leader when it can, stops listening for it, and forgets what it sent. */
    fun leave() = leave(null)

    /**
     * Leaves as [leave] does; [whenTold] is called once the notice to the leader is over, with whether the
     * leader took it (ble-protocol 10.11: tried for at most 10 s). At once, with false, when no campfire is joined.
     */
    fun leave(whenTold: ((Boolean) -> Unit)?) {
        val e = engine
        if (e == null) { whenTold?.invoke(false); return }
        val job = singing
        // As on Android: a campfire that has ended has no leader left to tell.
        val wasEnded = status == "ended"
        engine = null
        singing = null
        joined = null
        viaLink = false
        found = false
        notTheCampfire = false
        status = ""
        forget()
        onChange()
        scope.launch {
            val told = if (wasEnded) false else try { e.leave() } catch (x: Exception) { false }
            job?.cancel()
            leaves++
            if (told) leavesTold++
            whenTold?.invoke(told)
            transport.startScan(Transport.ScanMode.DISCOVERY)
            onChange()
        }
    }

    /** Stops everything; the session is not used again. */
    fun close() {
        scope.launch { transport.stopScan() }.invokeOnCompletion { scope.cancel() }
    }

    companion object {
        /** The longest name the leader takes (FR-SING-01), in characters. */
        const val NAME_MAX_CHARS = JoinRequest.NAME_MAX_CHARS
        /** The longest join code (ble-protocol), in characters; a code a leader says aloud has four digits. */
        const val CODE_MAX_CHARS = JoinRequest.CODE_MAX_CHARS

        /**
         * A name as it is kept and sent: one line without control characters, no space at either end, at most
         * [NAME_MAX_CHARS] characters. The screen shows what this gives, so the singer sees what the leader gets.
         */
        fun cleanName(text: String): String =
            truncateChars(text.filterNot { it.isISOControl() }.trim(), NAME_MAX_CHARS).trim()

        /** A join code as typed: no spaces or control characters, at most [CODE_MAX_CHARS] characters. */
        fun cleanCode(text: String): String =
            truncateChars(text.filterNot { it.isWhitespace() || it.isISOControl() }, CODE_MAX_CHARS)

        private const val PRUNE_EVERY_MS = 2_000L
        private const val FOLLOW_EVERY_MS = 1_000L
        private const val RECEPTION_EVERY_MS = 500L
        private const val FORGET_AFTER_MS = 10_000L
        private const val MAX_CAMPFIRES = 32
        /** A long evening's songs; more than this and the oldest is fetched again if the leader returns to it. */
        private const val MAX_SONGS = 64
    }
}
