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
import nl.pe1mew.zangbundel.core.model.toHexString2
import nl.pe1mew.zangbundel.core.protocol.Transport
import nl.pe1mew.zangbundel.core.protocol.beacon.Beacon
import nl.pe1mew.zangbundel.core.protocol.beacon.BeaconCodec
import nl.pe1mew.zangbundel.core.protocol.engine.SingerEngine
import nl.pe1mew.zangbundel.core.protocol.payload.DocumentType
import nl.pe1mew.zangbundel.core.protocol.payload.JoinResponse
import nl.pe1mew.zangbundel.core.protocol.payload.SongDocument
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

/**
 * The singer's side of a campfire for the iOS app: campfires in range, joining an open one, and the current
 * song as the leader sends it (architecture A-30). It runs the shared [SingerEngine] on the CoreBluetooth
 * transport; Swift reads the properties and is told through [onChange] when one of them changed. Everything
 * happens on the main thread. Nothing is stored: what was received is gone when the session is left.
 *
 * Not built yet: a campfire with a join code, the display name, requests, the setlist, the library.
 */
class SingerSession(private val onChange: () -> Unit) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val transport = AppleTransport()
    private val crypto = AppleCrypto()
    private val started = TimeSource.Monotonic.markNow()
    private fun now(): Long = started.elapsedNow().inWholeMilliseconds

    private class Heard(val beacon: Beacon, val rssi: Int, val at: Long)
    private val heard = LinkedHashMap<String, Heard>()
    private var engine: SingerEngine? = null
    /** The songs received in this campfire, by content hash, oldest first; gone when the campfire is left or ends. */
    private val received = LinkedHashMap<String, Song>()
    /** The hash of the song the leader's state names as current, or null when none is. */
    private var current: String? = null
    private var singing: Job? = null

    /** `unknown`, `on`, `off`, `not_allowed` or `not_supported`. */
    var bluetooth: String = "unknown"
        private set
    var campfires: List<Campfire> = emptyList()
        private set
    /** The campfire joined, or null on the list. */
    var joined: Campfire? = null
        private set
    /** While joined: `connecting`, `connected`, `refused` or `ended`. */
    var status: String = ""
        private set
    var title: String = ""
        private set
    var lyrics: List<LyricItem> = emptyList()
        private set
    /** Counts for the development build: documents delivered and repairs made. */
    var delivered: Int = 0
        private set
    var repairs: Int = 0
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
        heard[id] = Heard(beacon, result.rssi, now())
        if (beacon.ended) heard.remove(id)
        if (known == null || known.beacon.name != beacon.name || known.beacon.codeRequired != beacon.codeRequired || beacon.ended) publish()
    }

    private fun publish() {
        if (heard.size > MAX_CAMPFIRES) heard.keys.take(heard.size - MAX_CAMPFIRES).forEach(heard::remove)
        campfires = heard.map { (id, h) -> campfire(id, h.beacon, h.rssi) }.sortedByDescending { it.rssi }
        onChange()
    }

    private fun campfire(id: String, beacon: Beacon, rssi: Int) = Campfire(
        id, beacon.name, beacon.codeRequired, beacon.gid.bytes[0].toInt() and 0xFF, beacon.gid.bytes[1].toInt() and 0xFF, rssi,
    )

    /** Joins the campfire with this id from [campfires]. One with a join code is not joined: that is not built yet. */
    fun join(id: String) {
        val target = heard[id] ?: return
        if (joined != null || target.beacon.codeRequired) return
        val gid: GatheringId = target.beacon.gid
        joined = campfire(id, target.beacon, target.rssi)
        status = "connecting"
        forget()
        delivered = 0
        repairs = 0
        onChange()
        val job = Job(scope.coroutineContext[Job])
        val own = CoroutineScope(scope.coroutineContext + job)
        val e = SingerEngine(transport, crypto, own, ::now, chooses = { it.gid == gid })
        engine = e
        singing = job
        own.launch { e.events.collect(::happened) }
        e.start()
    }

    private fun happened(event: SingerEngine.Event) {
        when (event) {
            is SingerEngine.Event.Joined -> status = if (event.result == JoinResponse.ACCEPTED) "connected" else "refused"
            is SingerEngine.Event.Ended -> {
                // What the campfire sent goes when it ends (FR-DATA-01); the gathering memory is not built yet.
                status = "ended"
                forget()
            }
            is SingerEngine.Event.Delivered -> {
                delivered++
                when (event.doc) {
                    DocumentType.STATE -> moved()
                    DocumentType.SONG -> show(event)
                }
            }
            is SingerEngine.Event.EarlierSong -> keep(event.song)
            is SingerEngine.Event.HintedSong -> keep(event.song)?.let { current = it; turnTo(it) }
            is SingerEngine.Event.HintWithdrawn -> moved()
            is SingerEngine.Event.Repaired -> if (event.ok) repairs++
            else -> return
        }
        onChange()
    }

    /**
     * A new state from the leader: the current song moves. A song is sent once and the leader may come back to
     * it, so the page is turned to the copy kept here; one not received yet shows its title and waits.
     */
    private fun moved() {
        val body = engine?.state?.body ?: return
        val now = body.cur?.hash?.toHex()
        current = now
        if (now == null) return // cleared by the leader: the page stays as it is (guiDesign D-65)
        if (!turnTo(now)) {
            title = body.title ?: ""
            lyrics = emptyList()
        }
    }

    private fun show(event: SingerEngine.Event.Delivered) {
        val document = try { SongDocument.decode(event.document()) } catch (e: Exception) { return }
        val key = keep(document) ?: return
        if (current == null || current == key) turnTo(key)
    }

    /** Keeps a song when its file hashes to what the signed state named (FR-BLE-04); returns its key. */
    private fun keep(document: SongDocument): String? {
        if (!document.fileMatchesHash(crypto)) return null
        val key = document.ref.hash.toHex()
        if (key !in received) {
            received[key] = SongParser.parse(document.file).song ?: return null
            while (received.size > MAX_SONGS) received.remove(received.keys.first())
        }
        return key
    }

    private fun turnTo(key: String): Boolean {
        val song = received[key] ?: return false
        title = song.meta.title
        lyrics = items(song)
        return true
    }

    private fun forget() {
        received.clear()
        current = null
        title = ""
        lyrics = emptyList()
    }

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
    fun leave() {
        val e = engine ?: return
        val job = singing
        engine = null
        singing = null
        joined = null
        status = ""
        forget()
        onChange()
        scope.launch {
            try { e.leave() } catch (x: Exception) { }
            job?.cancel()
            transport.startScan(Transport.ScanMode.DISCOVERY)
        }
    }

    /** Stops everything; the session is not used again. */
    fun close() {
        scope.launch { transport.stopScan() }.invokeOnCompletion { scope.cancel() }
    }

    private companion object {
        const val PRUNE_EVERY_MS = 2_000L
        const val FORGET_AFTER_MS = 10_000L
        const val MAX_CAMPFIRES = 32
        /** A long evening's songs; more than this and the oldest is fetched again if the leader returns to it. */
        const val MAX_SONGS = 64
    }
}
