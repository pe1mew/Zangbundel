// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.engine

import nl.pe1mew.zangbundel.core.model.toHexString2
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import nl.pe1mew.zangbundel.core.model.GatheringId
import nl.pe1mew.zangbundel.core.model.SongRef
import nl.pe1mew.zangbundel.core.protocol.Crypto
import nl.pe1mew.zangbundel.core.protocol.ProtocolConstants
import nl.pe1mew.zangbundel.core.protocol.Transport
import nl.pe1mew.zangbundel.core.protocol.beacon.Beacon
import nl.pe1mew.zangbundel.core.protocol.beacon.BeaconCodec
import nl.pe1mew.zangbundel.core.protocol.carousel.Carousel
import nl.pe1mew.zangbundel.core.protocol.frame.FrameCodec
import nl.pe1mew.zangbundel.core.protocol.gatt.LeaderGattService
import nl.pe1mew.zangbundel.core.protocol.payload.Deflate
import nl.pe1mew.zangbundel.core.protocol.payload.DocEntry
import nl.pe1mew.zangbundel.core.protocol.payload.DocumentType
import nl.pe1mew.zangbundel.core.protocol.payload.Info
import nl.pe1mew.zangbundel.core.protocol.payload.SetlistDocument
import nl.pe1mew.zangbundel.core.protocol.payload.SignedState
import nl.pe1mew.zangbundel.core.protocol.payload.SongDocument
import nl.pe1mew.zangbundel.core.protocol.payload.StateBody
import nl.pe1mew.zangbundel.core.protocol.payload.gatheringIdOf
import kotlin.random.Random

/**
 * One running gathering on the leader (ble-protocol 10.1 steps 2–5, 10.5, 10.10): its keys and `gid`,
 * Info, the signed state, the carousel on the data sets the radio grants, and [LeaderGattService]
 * behind them, kept in step on every [push].
 *
 * The setlist's songs go out ahead from the start (7.4 rule 7, FR-BLE-18), so a push only switches.
 * With [resume] it carries on a gathering whose app died (10.9): the same keys, `gid` and singers,
 * `seq` and `ts` going on from where they were. [snapshot] gives what to persist for that.
 * Not wired in yet: [LeaderMachine]'s lifecycle (pre-start scan), messages and requests.
 */
class LeaderSession(
    private val transport: Transport,
    private val crypto: Crypto,
    private val scope: CoroutineScope,
    private val clock: () -> Long,
    val name: String,
    random: Random = Random.Default,
    maxSingers: Int = LeaderGattService.DEFAULT_MAX_SINGERS,
    /** FR-GATH-05: when set, a Join must carry it; the beacon sets `CODE` (6.2). Fixed for the gathering (guiDesign D-71). */
    val joinCode: String? = null,
    /** 10.9: a gathering to carry on; the caller passes its join code as [joinCode] too. */
    private val resume: Resume? = null,
) {
    /** The protocol's part of the resume record (10.1 step 2, v0.39). The delegate list `dlg` follows with delegates (phase 2). */
    class Resume(
        val signing: Crypto.SigningKeyPair,
        val box: Crypto.BoxKeyPair,
        val joinCode: String?,
        val seq: Int,
        val ts: Long,
        val singers: List<LeaderGattService.Registered>,
    )

    /**
     * What the singers get (9.4, 9.5): the current song and the setlist as far as it has been sung
     * (guiDesign D-47: nothing upcoming). [song] is null for a song its library marks "do not
     * redistribute" [FR-LIB-22]: the state then carries [cur] and [title] only.
     *
     * [ahead] (v0.32, FR-BLE-18): every song of the setlist in setlist order, null where it may not be
     * broadcast, sent ahead as document 9 for the rest of the gathering; null keeps the list given before.
     * Each must be the document 3 the song is pushed with, so the two frame to the same bytes (9.5).
     */
    class Publication(
        val cur: SongRef? = null,
        val title: String? = null,
        val song: SongDocument? = null,
        val setlist: SetlistDocument? = null,
        val ahead: List<SongDocument?>? = null,
        /** v0.35 (9.4 keys 15, 16): the current song's setlist position, and every position pushed so far. */
        val cpos: Int? = null,
        val sung: Set<Int> = emptySet(),
    ) {
        init { require(song == null || song.ref == cur) { "the song document is the current song" } }
    }

    private val signing = resume?.signing ?: crypto.generateSigningKeyPair()
    val gid: GatheringId = gatheringIdOf(signing.publicKey, crypto)
    /** The gathering's public key, for the fingerprint words and the join QR code (FR-GATH-18, ble-protocol 6.5). */
    val publicKey: ByteArray get() = signing.publicKey.copyOf()
    private val gid16 = ((gid.bytes[0].toInt() and 0xFF) shl 8) or (gid.bytes[1].toInt() and 0xFF)
    private val ek = resume?.box ?: crypto.generateBoxKeyPair()
    private val mutex = Mutex()
    private var flags = 0
    private var busy = false
    private var ended = false
    /** Set by [stop]: nothing reaches the radio after it, so that a late event cannot start the beacon again. */
    private var stopped = false
    var seq: Int = resume?.seq ?: random.nextInt(0x10000)
        private set
    private var ts = resume?.ts ?: 0L
    /** 9.4: a resumed gathering's `ts` goes on from the last one, so singers take its states as newer. */
    private val startedAt = clock() - ts
    private var carousel: Carousel? = null
    private var loop: Job? = null
    private var last: Built = Built(null, null, emptyMap(), null, emptySet())
    /** The setlist's songs as documents 9, per setlist position (7.4 rule 7); null where not broadcast. */
    private var songsAhead: List<Framed?> = emptyList()

    val service = LeaderGattService(gid, ek, crypto, scope, clock, maxSingers = maxSingers, joinCode = joinCode, onBusyChanged = { b -> scope.launch { busyChanged(b) } })
        .also { s -> resume?.let { s.restore(it.singers) } }

    /** What to persist now to resume later (10.1 step 2): keys, `seq`, `ts` and the singer table. */
    suspend fun snapshot(): Resume = mutex.withLock { Resume(signing, ek, joinCode, seq, ts, service.registered()) }

    /** Singers registered and not left or timed out (10.9). */
    val singers: Int get() = service.singerCount

    var legacySets: Int = 0
        private set
    var extendedSet: Boolean = false
        private set
    var framesSent: Long = 0
        private set
    /** Diagnostics: ticks of the send loop (one frame per set each), and the milliseconds spent in them. */
    var ticks: Long = 0
        private set
    var tickWorkMs: Long = 0
        private set

    /**
     * How far the current song has gone out (guiDesign D-56): the burst passes the carousel has sent
     * since the push, on the slowest set in use, and how often singers fetched missing pieces of it
     * over GATT. Broadcast is unacknowledged, so who received it by air alone is not known. Null when
     * the song is not broadcast (none pushed, or display-only, FR-LIB-22).
     */
    data class PushProgress(val passesDone: Int, val passes: Int, val repairs: Int)

    suspend fun progress(): PushProgress? = mutex.withLock {
        val dv = last.docs[DocumentType.SONG]?.entry?.dv ?: return@withLock null
        val c = carousel ?: return@withLock null
        val passes = activeLanes().minOfOrNull { c.burstPassesDone(it) } ?: Carousel.BURST_PASSES
        PushProgress(passes, Carousel.BURST_PASSES, service.transfersOf(DocumentType.SONG, dv))
    }

    /**
     * guiDesign D-56 (v0.21): the share of registered singers the leader helped over GATT in the last
     * [windowMs], 0 to 1. Not a delivery count: singers who hear the air well never connect.
     */
    fun helpShare(windowMs: Long = HELP_WINDOW_MS): Float {
        val n = service.singerCount
        return if (n == 0) 0f else (service.helpedWithin(windowMs).toFloat() / n).coerceAtMost(1f)
    }

    private fun activeLanes(): List<Carousel.Lane> =
        carousel?.lanes.orEmpty().filter { (it == Carousel.Lane.Extended && extendedSet) || (it != Carousel.Lane.Extended && legacySets > 0) }

    /** 10.1 step 4: GATT server, beacon, data sets; then the carousel. Throws if the beacon is refused. */
    suspend fun start(publication: Publication = Publication()) = start(build(publication))

    /** 10.5: `seq` + 1, a new signed state; carousel, GATT and beacon follow. The same publication again is a re-push [FR-LEAD-06]. */
    suspend fun push(publication: Publication) = mutex.withLock { publish(build(publication)) }

    /**
     * 10.10: the final state with `status` 1 and `ENDED`, broadcast for [lingerMs] while every write is
     * refused, then all advertising and the GATT server stop. Cancelled while it lingers, it stops them at once
     * and then lets the cancellation through. The keys go with this object.
     */
    suspend fun end(lingerMs: Long = END_LINGER_MS) {
        mutex.withLock {
            if (ended) return
            ended = true
            flags = flags or ProtocolConstants.FLAG_ENDED
            service.end()
            publish(last)
        }
        // The radio is let go of when the linger is over, and at once when the caller is cancelled in it: a new
        // gathering on this phone shares the transport, and a stop that came later would take its sets and its
        // server away (found 2026-11-29, EndLingerTest).
        try {
            delay(lingerMs)
        } finally {
            withContext(NonCancellable) { stop() }
        }
    }

    suspend fun stop() {
        loop?.cancel()
        mutex.withLock {
            stopped = true
            transport.stopAdvertising()
            transport.stopServer()
        }
    }

    private suspend fun start(first: Built) = mutex.withLock {
        try {
            transport.startServer(service)
            transport.setBeacon(beaconBytes())
            legacySets = transport.openLegacyDataSets(Carousel.MAX_LEGACY_DATA_SETS)
            extendedSet = transport.openExtendedDataSet()
        } catch (e: Throwable) {
            // A start that fails half way leaves nothing open: no server without a gathering, no beacon without one.
            stopped = true
            withContext(NonCancellable) {
                runCatching { transport.stopAdvertising() }
                runCatching { transport.stopServer() }
            }
            throw e
        }
        flags = (if (legacySets > 0 || extendedSet) ProtocolConstants.FLAG_BCAST else 0) or (if (extendedSet) ProtocolConstants.FLAG_EXT else 0) or
            (if (joinCode != null) ProtocolConstants.FLAG_CODE else 0)
        // The carousel needs a legacy lane; on a phone that opens none it is built but never sent.
        val c = Carousel(gid16, legacySets.coerceAtLeast(1), extendedSet)
        carousel = c
        publish(first)
        val lanes = activeLanes()
        loop = scope.launch {
            // 7.4 rule 6: one frame per set every 100 ms, at a fixed rate. Waiting 100 ms after the work, as
            // before, gave 7.4 frames a second on the A52, whose four data updates take about 30 ms a tick.
            var next = clock()
            while (isActive) {
                val started = clock()
                mutex.withLock {
                    for (lane in lanes) c.next(lane)?.let { f ->
                        val set = when (lane) {
                            Carousel.Lane.Small -> 0
                            is Carousel.Lane.Large -> lane.index
                            Carousel.Lane.Extended -> Transport.EXTENDED_SET
                        }
                        transport.setFrame(set, FrameCodec.encode(f))
                        framesSent++
                    }
                    ticks++
                    tickWorkMs += clock() - started
                }
                next += Carousel.ADVERTISING_INTERVAL_MS
                val wait = next - clock()
                if (wait > 0) delay(wait) else next = clock()   // fallen behind: carry on, no burst of catch-up ticks
            }
        }
    }

    /** A document framed for the air (7.3: DEFLATE when it saves at least 10 %) with its manifest entry. */
    private class Framed(val enc: Int, val bytes: ByteArray, val entry: DocEntry)

    private class Built(val cur: SongRef?, val title: String?, val docs: Map<Int, Framed>, val cpos: Int?, val sung: Set<Int>)

    private fun framed(document: ByteArray): Framed {
        val (enc, bytes) = Deflate.frame(document)
        return Framed(enc, bytes, DocEntry.of(bytes, enc, crypto))
    }

    private fun build(p: Publication): Built {
        p.ahead?.let { list -> songsAhead = list.map { it?.let { d -> framed(d.encode()) } } }
        val docs = LinkedHashMap<Int, Framed>()
        p.song?.let { docs[DocumentType.SONG] = framed(it.encode()) }
        // 9.5 as of v0.35: with songs ahead the setlist is their `dh` by position alone, the same on every push.
        val setlist = if (songsAhead.isEmpty()) p.setlist else SetlistDocument(emptyList(), songsAhead.map { it?.entry?.dh ?: ByteArray(0) })
        setlist?.let { docs[DocumentType.SETLIST] = framed(it.encode()) }
        return Built(p.cur, p.title, docs, p.cpos, p.sung)
    }

    /**
     * 7.4 rule 7: the songs ahead in the order to send them, each distinct song once, starting with
     * the one after the current song in setlist order and wrapping around.
     */
    private fun aheadOrder(b: Built): List<Carousel.Document> {
        if (songsAhead.isEmpty()) return emptyList()
        val current = b.docs[DocumentType.SONG]?.entry?.dh
        val at = current?.let { dh -> songsAhead.indexOfFirst { it?.entry?.dh?.contentEquals(dh) == true } } ?: -1
        val seen = HashSet<String>()
        return songsAhead.indices.map { songsAhead[(at + 1 + it) % songsAhead.size] }
            .filterNotNull()
            .filter { seen.add(it.entry.dh.toHexString2()) }
            .map { Carousel.Document(DocumentType.AHEAD, it.entry.dv, it.bytes) }
    }

    private suspend fun publish(b: Built) {
        if (stopped) return
        last = b
        seq = (seq + 1) and 0xFFFF
        ts = maxOf(ts + 1, clock() - startedAt)          // 9.4: strictly increasing
        val state = SignedState.sign(body(b), signing.secretKey, crypto) // fits the body to 440 bytes as 9.4 orders
        val info = Info(
            ProtocolConstants.PROTOCOL_MAJOR, ProtocolConstants.PROTOCOL_MINOR, gid, name, flags, service.singerCount.toLong(),
            signing.publicKey, nsets = legacySets, ext = extendedSet, ek = ek.publicKey,
        ).encode()
        val infoDv = DocEntry.of(info, Deflate.ENC_RAW, crypto).dv
        val stateBytes = state.encode()
        carousel?.publish(
            listOf(Carousel.Document(DocumentType.STATE, seq, stateBytes), Carousel.Document(DocumentType.INFO, infoDv, info)) +
                b.docs.map { (doc, f) -> Carousel.Document(doc, f.entry.dv, f.bytes) },
            aheadOrder(b),
        )
        service.publish(
            info, stateBytes, seq,
            listOf(
                LeaderGattService.Served(DocumentType.STATE, seq, stateBytes, Deflate.ENC_RAW, crypto = crypto),
                LeaderGattService.Served(DocumentType.INFO, infoDv, info, Deflate.ENC_RAW, crypto = crypto),
            ) + b.docs.map { (doc, f) ->
                LeaderGattService.Served(doc, f.entry.dv, f.bytes, f.enc, if (doc == DocumentType.SONG) b.cur?.hash?.bytes else null, crypto)
            },
        )
        transport.setBeacon(beaconBytes())
    }

    private fun body(b: Built) = StateBody(
        gid = gid, seq = seq, ts = ts, status = if (ended) StateBody.STATUS_ENDED else StateBody.STATUS_RUNNING, flags = flags,
        cur = b.cur, title = b.title, singers = service.singerCount.toLong(),
        docs = b.docs.mapValues { it.value.entry }, rseq = 0, ek = ek.publicKey, pt = carousel?.songPassTimeMs(),
        cpos = b.cpos, sung = StateBody.sungBitmap(b.sung),
    )

    private suspend fun busyChanged(b: Boolean) = mutex.withLock {
        if (stopped) return@withLock      // the server reports its last clients as gone while it stops
        busy = b
        transport.setBeacon(beaconBytes())
    }

    /** 6.1: `cdv` (v0.43) names the current song's document 3, so a singer holding it ahead can show it at once (7.5). */
    private fun beaconBytes() = BeaconCodec.encodeA(
        Beacon(1, gid, seq, flags or (if (busy) ProtocolConstants.FLAG_BUSY else 0), 0, name, cdv = last.docs[DocumentType.SONG]?.entry?.dv ?: 0),
    )

    companion object {
        /** 10.10 step 2. */
        const val END_LINGER_MS = 60_000L
        /** guiDesign D-56: the leader's help bar looks back this far. */
        const val HELP_WINDOW_MS = 5_000L
    }
}
