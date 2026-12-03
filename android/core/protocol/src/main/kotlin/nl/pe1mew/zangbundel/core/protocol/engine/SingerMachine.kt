// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.engine

import nl.pe1mew.zangbundel.core.model.GatheringId
import nl.pe1mew.zangbundel.core.model.SingerState
import nl.pe1mew.zangbundel.core.protocol.ProtocolConstants
import nl.pe1mew.zangbundel.core.protocol.frame.Carrier
import nl.pe1mew.zangbundel.core.protocol.payload.DocumentType
import nl.pe1mew.zangbundel.core.protocol.payload.JoinResponse
import kotlin.random.Random

/**
 * The singer's state machine (ble-protocol 3.3) with the procedures that drive it: discover,
 * verify and register (10.2), follow the carousel and repair (10.3, 10.4, 7.6: the rate-based rule
 * of v0.21 for erasure-coded documents), loss of contact
 * (10.9), ended and leaving (10.11).
 *
 * Pure: every [Event] carries the time, [handle] returns the [Effect]s the engine must carry out,
 * and nothing here touches the radio or a clock. Signatures, hashes and frames are checked before
 * events are made: [Event.StateApplied] means a state record verified with the pinned key.
 */
class SingerMachine(private val random: Random = Random.Default) {

    sealed interface Event {
        val now: Long
        data class DiscoveryStarted(override val now: Long) : Event
        /**
         * A beacon (6.1) of any gathering while discovering, or of the joined one afterwards. [broadcast]
         * false is `BCAST` = 0: degraded mode (7.8), where everything comes over GATT.
         */
        data class BeaconSeen(override val now: Long, val gid: GatheringId, val seq: Int, val ended: Boolean, val busy: Boolean, val broadcast: Boolean = true) : Event
        /** The user picked a gathering; [pk] when it came from the join QR code (6.5), which pins it at once. */
        data class Selected(override val now: Long, val gid: GatheringId, val carrier: Carrier, val pk: ByteArray? = null) : Event
        /** Info collected and `SHA-256(pk)[0..5] == gid` checked (9.2). */
        data class InfoVerified(override val now: Long, val pk: ByteArray, val major: Int) : Event
        /**
         * A state record verified against the pinned key and newer by `ts` (9.4). [missing] are the
         * (`doc`, `dv`) groups its manifest names that the singer does not hold; 7.6 watches them from now.
         */
        data class StateApplied(
            override val now: Long,
            val seq: Int,
            val ended: Boolean,
            val songIsLocal: Boolean,
            val missing: List<Pair<Int, Int>> = emptyList(),
        ) : Event
        /**
         * A new distinct frame of a document version arrived: [have] distinct frames of the [needed]
         * (`k`) that decode it (7.3). Drives the repair rule of 7.6.
         */
        data class FrameProgress(override val now: Long, val doc: Int, val dv: Int, val have: Int, val needed: Int) : Event
        data class DocumentComplete(override val now: Long, val doc: Int, val dv: Int) : Event
        /** The engine fell back to another carrier (7.1, v0.23); the repair rule's limit follows it. */
        data class CarrierChanged(override val now: Long, val carrier: Carrier) : Event
        data class JoinAnswered(override val now: Long, val result: Int) : Event
        /** The user entered the join code again after result 1. */
        data class CodeEntered(override val now: Long) : Event
        /**
         * A connection failed (status 133, timeout) or the leader answered `0x84`. [repair] says which it was:
         * the repair connection of 10.4, or else the registration of 10.2. Both can be under way at once, and
         * each has its own retry.
         */
        data class ConnectionFailed(override val now: Long, val repair: Boolean) : Event
        data class RepairDone(override val now: Long) : Event
        data class Tick(override val now: Long) : Event
        data class LeaveRequested(override val now: Long) : Event
    }

    sealed interface Effect {
        data object StartScan : Effect
        data object StopScan : Effect
        /**
         * Connect after [delayMs], write the sealed Join, read the answer (10.2). When Info or the state
         * has not come by broadcast, the engine reads it on this connection first and verifies it.
         */
        data class Register(val delayMs: Long) : Effect
        /**
         * Connect after [delayMs] and fetch the missing ranges of these (`doc`, `dv`) groups (10.4).
         * [readState] (10.11, v0.62): the beacon says the gathering has ended, and a leader that has ended refuses
         * every write, a Transfer too (10.10); the state is then read from its characteristic first. Only when
         * that state does not end the gathering are [groups] fetched, on the same connection: a beacon is not
         * signed, and what the singer was collecting must not be lost to a forged one.
         */
        data class Repair(val groups: List<Pair<Int, Int>>, val delayMs: Long, val readState: Boolean = false) : Effect
        data class ShowJoinResult(val result: Int) : Effect
        data object ShowUpdateRequired : Effect
        data object ShowReconnecting : Effect
        data object ShowReconnected : Effect
        data object ShowEnded : Effect
        /** Best-effort Control op 10 before leaving (10.11). */
        data object SendLeave : Effect
        /** FR-DATA-01, FR-DATA-06: everything received during the gathering. */
        data object DeleteGatheringData : Effect
        /** FR-DATA-03: the memory from the last verified setlist. */
        data object WriteGatheringMemory : Effect
    }

    var state: SingerState = SingerState.IDLE
        private set
    var gid: GatheringId? = null
        private set
    var registered: Boolean = false
        private set
    var pinnedPk: ByteArray? = null
        private set

    private var carrier = Carrier.LEGACY
    private var lastHeard = 0L
    private var lastSeq: Int? = null
    private var busy = false
    private var noBroadcast = false
    private var songIsLocal = false
    private var stateSeen = false
    /**
     * The last beacon of the gathering carried `ENDED`. A beacon is not signed, so this ends nothing (10.11,
     * v0.62; assessment SP-51): it only says how to fetch the state the singer is waiting for.
     */
    private var endedHint = false
    private var registerAsked = false
    /** The leader refused the join code; nothing registers until the user enters another ([Event.CodeEntered]). */
    private var codeRefused = false
    /** The user entered a code and its answer has not come: a connection that fails is retried soon, not in the background. */
    private var codeWaiting = false
    private var registrationRetryAt: Long? = null
    private var selectedAt = 0L
    private var repairRetryAt: Long? = null
    private var backoffMs = BACKOFF_START_MS
    /** Repair connections that failed in a row (10.4, v0.55); the first that succeeds ends the run. */
    private var repairFailures = 0
    /** Progress of one document version for the repair rule of 7.6. */
    private class Collecting(val since: Long) {
        var lastNew = since
        var have = 0
        var needed: Int? = null
        val samples = ArrayDeque<Pair<Long, Int>>()   // (time, have) over the last RATE_WINDOW_MS
    }

    private val collecting = LinkedHashMap<Pair<Int, Int>, Collecting>()
    private val repairing = ArrayList<Pair<Int, Int>>()

    private val inGathering: Boolean
        get() = state == SingerState.REGISTERING || state == SingerState.LISTENING ||
            state == SingerState.REPAIRING || state == SingerState.RECONNECTING

    fun handle(event: Event): List<Effect> {
        val fx = ArrayList<Effect>()
        when (event) {
            is Event.DiscoveryStarted -> if (state == SingerState.IDLE || state == SingerState.ENDED) { state = SingerState.IDLE; fx += Effect.StartScan }
            is Event.BeaconSeen -> beacon(event, fx)
            is Event.Selected -> select(event)
            is Event.InfoVerified -> info(event, fx)
            is Event.StateApplied -> applied(event, fx)
            is Event.FrameProgress -> if (inGathering) progress(event)
            is Event.DocumentComplete -> if (inGathering) { heard(event.now); collecting.remove(event.doc to event.dv) }
            is Event.CarrierChanged -> carrier = event.carrier
            is Event.JoinAnswered -> if (inGathering && registerAsked) joinAnswered(event, fx)
            // Whatever the state: a refused singer that lost the leader for a while is LISTENING or RECONNECTING
            // by now, and its new code must still go out.
            is Event.CodeEntered -> if (inGathering && !registered) { codeRefused = false; codeWaiting = true; if (!registerAsked) fx += register() }
            is Event.ConnectionFailed -> connectionFailed(event)
            is Event.RepairDone -> {
                // A repair that succeeded ends the run of failures whatever the state: the singer may have
                // gone to RECONNECTING and back while that connection was under way.
                repairFailures = 0
                if (state == SingerState.REPAIRING) {
                    state = SingerState.LISTENING
                    backoffMs = BACKOFF_START_MS
                    repairRetryAt = null
                    repairing.clear()
                }
            }
            is Event.Tick -> tick(event.now, fx)
            is Event.LeaveRequested -> when {
                inGathering -> leave(fx)
                state != SingerState.IDLE -> { fx += Effect.StopScan; state = SingerState.IDLE }   // any, user leaves: IDLE (3.3)
            }
        }
        return fx
    }

    // ---- events ----

    private fun beacon(e: Event.BeaconSeen, fx: MutableList<Effect>) {
        if (state == SingerState.IDLE) { state = SingerState.DISCOVERED; return }
        if (!inGathering || e.gid != gid) return
        endedHint = e.ended
        busy = e.busy
        noBroadcast = !e.broadcast
        if (state == SingerState.RECONNECTING) { state = if (registered || stateSeen) SingerState.LISTENING else SingerState.REGISTERING; fx += Effect.ShowReconnected }
        heard(e.now)
        if (lastSeq != null && e.seq != lastSeq) {
            // 10.3 step 1: a new seq means a new state record; the repair rule watches it from now.
            collecting.getOrPut(DocumentType.STATE to e.seq) { Collecting(e.now) }
        }
        lastSeq = e.seq
    }

    private fun select(e: Event.Selected) {
        if (state != SingerState.IDLE && state != SingerState.DISCOVERED) return
        state = SingerState.REGISTERING
        gid = e.gid
        carrier = e.carrier
        pinnedPk = e.pk?.copyOf()
        lastHeard = e.now
        selectedAt = e.now
    }

    private fun info(e: Event.InfoVerified, fx: MutableList<Effect>) {
        if (!inGathering) return
        heard(e.now)
        if (e.major != ProtocolConstants.PROTOCOL_MAJOR) {
            // 10.2: another major version: do not register, show the update message.
            fx += Effect.ShowUpdateRequired
            reset(fx)
            return
        }
        if (pinnedPk == null) pinnedPk = e.pk.copyOf()   // a pk from the QR code is never replaced
    }

    private fun applied(e: Event.StateApplied, fx: MutableList<Effect>) {
        if (!inGathering) return
        heard(e.now)
        stateSeen = true
        lastSeq = e.seq
        songIsLocal = e.songIsLocal
        collecting.keys.removeAll { it.first == DocumentType.STATE }
        if (songIsLocal) collecting.keys.removeAll { it.first == DocumentType.SONG }
        if (e.ended) { end(fx); return }
        // 7.6 (v0.22): a document the manifest names is watched from now, even if no frame of it ever comes.
        for (g in e.missing) if (!(g.first == DocumentType.SONG && songIsLocal)) collecting.getOrPut(g) { Collecting(e.now) }
        // 10.2: Join needs `ek` from a verified state, so registration starts only now.
        // Not after a wrong code: the same code would be refused again at every state the leader publishes.
        if (state == SingerState.REGISTERING && !registerAsked && !codeRefused) fx += register()
    }

    private fun progress(e: Event.FrameProgress) {
        heard(e.now)
        if (e.doc == DocumentType.SONG && songIsLocal) return     // 7.6: a singer with the song never repairs it
        if (e.doc == DocumentType.INFO && registered) return       // 7.6 (v0.34): a registered singer never repairs Info
        val c = collecting.getOrPut(e.doc to e.dv) { Collecting(e.now) }
        c.needed = e.needed
        if (e.have > c.have) { c.have = e.have; c.lastNew = e.now }
        c.samples.addLast(e.now to c.have)
        while (c.samples.size > 1 && c.samples[1].first <= e.now - RATE_WINDOW_MS) c.samples.removeFirst()
    }

    /**
     * 7.6: repair when nothing new has arrived for [NO_PROGRESS_MS], or when, from the rate of new
     * distinct frames over the last [RATE_WINDOW_MS], `k` will not be reached within [DEADLINE_MS] of
     * the group's start (v0.24, Q26); the estimate is first made [RATE_WINDOW_MS] after the start.
     */
    private fun repairDue(doc: Int, c: Collecting, now: Long): Boolean {
        if (noBroadcast) return true                              // 7.8: nothing will come by broadcast
        if (now - c.lastNew >= (if (doc == DocumentType.STATE) STATE_NO_PROGRESS_MS else NO_PROGRESS_MS)) return true
        val needed = c.needed ?: return false
        val state = doc == DocumentType.STATE
        if (now - c.since < (if (state) STATE_RATE_WINDOW_MS else RATE_WINDOW_MS)) return false
        val (t0, h0) = c.samples.firstOrNull() ?: return false
        val span = (now - t0).coerceAtLeast(1)
        val rate = (c.have - h0).toDouble() / span                // frames per millisecond
        if (rate <= 0.0) return false                              // covered by NO_PROGRESS_MS
        val etaMs = (needed - c.have) / rate
        return (now - c.since) + etaMs > (if (state) STATE_DEADLINE_MS else DEADLINE_MS)
    }

    private fun joinAnswered(e: Event.JoinAnswered, fx: MutableList<Effect>) {
        heard(e.now)
        registerAsked = false
        codeWaiting = false
        backoffMs = BACKOFF_START_MS
        when (e.result) {
            JoinResponse.ACCEPTED -> {
                registered = true
                registrationRetryAt = null
                if (state == SingerState.REGISTERING) state = SingerState.LISTENING
            }
            JoinResponse.FULL, JoinResponse.TRY_LATER -> {
                // 10.2: keep listening, retry registration every 30–60 s in the background.
                if (state == SingerState.REGISTERING) state = SingerState.LISTENING
                registrationRetryAt = e.now + random.nextLong(REGISTRATION_RETRY_MIN_MS, REGISTRATION_RETRY_MAX_MS + 1)
                fx += Effect.ShowJoinResult(e.result)
            }
            JoinResponse.WRONG_CODE -> { codeRefused = true; fx += Effect.ShowJoinResult(e.result) }   // waits for CodeEntered
            JoinResponse.VERSION_NOT_SUPPORTED -> { fx += Effect.ShowUpdateRequired; reset(fx) }
            JoinResponse.ENDED -> end(fx)
        }
    }

    private fun connectionFailed(e: Event.ConnectionFailed) {
        // 10.4: exponential backoff from 300 ms, doubling, capped at 2 s, ±25 % jitter.
        val delay = jitter(backoffMs)
        backoffMs = minOf(backoffMs * 2, BACKOFF_CAP_MS)
        if (e.repair) {
            // The read of a registering singer (see [tick]) failed: the state is awaited again, and read again when due.
            if (state == SingerState.REGISTERING && endedHint && stateSeen) collecting.getOrPut(DocumentType.STATE to (lastSeq ?: 0)) { Collecting(e.now) }
            // The repair's own retry; a registration under way at the same time keeps waiting for its answer.
            if (state == SingerState.REPAIRING) {
                repairFailures++
                repairRetryAt = e.now + maxOf(delay, jitter(longPause(repairFailures)))
            }
            return
        }
        when {
            state == SingerState.REGISTERING -> { registerAsked = false; registrationRetryAt = e.now + delay }
            registerAsked && !registered -> {
                // A background registration retry (results 2 and 5) failed to connect: next long retry.
                // A code the user just entered is not background: it is retried with the backoff.
                registerAsked = false
                registrationRetryAt = e.now + if (codeWaiting) delay else random.nextLong(REGISTRATION_RETRY_MIN_MS, REGISTRATION_RETRY_MAX_MS + 1)
            }
        }
    }

    private fun tick(now: Long, fx: MutableList<Effect>) {
        if (!inGathering) return
        val silent = now - lastHeard
        if (state == SingerState.RECONNECTING) {
            if (silent >= ENDED_AFTER_MS) end(fx)      // 10.9: 5 minutes without anything
            return
        }
        if (silent >= RECONNECTING_AFTER_MS) {       // 10.9: nothing for 10 s
            state = SingerState.RECONNECTING
            repairFailures = 0        // the run of failed repairs ends with the contact; what comes after starts at 300 ms
            fx += Effect.ShowReconnecting
            return
        }
        registrationRetryAt?.let { at ->
            if (now >= at && !registered && !registerAsked && !codeRefused && (stateSeen || state == SingerState.REGISTERING)) { registrationRetryAt = null; fx += register() }
        }
        // 10.2: Info not collected within 1.5 s: read it, and the state, on the registration connection.
        if (state == SingerState.REGISTERING && !registerAsked && !codeRefused && !stateSeen && registrationRetryAt == null &&
            (noBroadcast || now - selectedAt >= INFO_WAIT_MS)
        ) {
            fx += register()
        }
        // 10.11 (v0.62): a singer that is not through its registration and holds a state does not repair, and its
        // Join would be refused by a leader that has ended. When the beacon says so and the final state has not
        // come, it reads the state as a listening singer would, and asks for nothing else.
        if (state == SingerState.REGISTERING && endedHint && stateSeen && !registerAsked &&
            collecting.any { (g, c) -> g.first == DocumentType.STATE && repairDue(g.first, c, now) }
        ) {
            collecting.keys.removeAll { it.first == DocumentType.STATE }
            fx += Effect.Repair(emptyList(), repairDelay(), readState = true)
        }
        when (state) {
            SingerState.LISTENING -> {
                if (collecting.any { (g, c) -> repairDue(g.first, c, now) }) {
                    // 7.6, 10.4 (v0.25): one connection fetches everything still being collected, the state first.
                    val groups = collecting.keys.sortedBy { if (it.first == DocumentType.STATE) 0 else 1 }
                    collecting.clear()
                    repairing.clear(); repairing += groups
                    state = SingerState.REPAIRING
                    fx += repair(repairDelay())
                }
            }
            SingerState.REPAIRING -> repairRetryAt?.let { at ->
                if (now >= at) { repairRetryAt = null; fx += repair(0) }
            }
            else -> {}
        }
    }

    private fun leave(fx: MutableList<Effect>) {
        if (registered) fx += Effect.SendLeave
        fx += Effect.DeleteGatheringData
        fx += Effect.WriteGatheringMemory
        reset(fx)
    }

    // ---- helpers ----

    private fun end(fx: MutableList<Effect>) {
        fx += Effect.ShowEnded
        fx += Effect.DeleteGatheringData
        fx += Effect.WriteGatheringMemory
        fx += Effect.StopScan
        clear()
        state = SingerState.ENDED
    }

    /** Back to IDLE, forgetting the gathering: token, `sid`, `xk` and the pinned `pk` go with it (10.11). */
    private fun reset(fx: MutableList<Effect>) {
        fx += Effect.StopScan
        clear()
        state = SingerState.IDLE
    }

    private fun clear() {
        gid = null; pinnedPk = null; registered = false; registerAsked = false; codeRefused = false; codeWaiting = false; stateSeen = false
        lastSeq = null; songIsLocal = false; busy = false; noBroadcast = false; endedHint = false
        registrationRetryAt = null; repairRetryAt = null; backoffMs = BACKOFF_START_MS; repairFailures = 0
        collecting.clear(); repairing.clear()
    }

    private fun register(): Effect { registerAsked = true; return Effect.Register(repairDelay()) }

    /** The repair of what [repairing] holds; while the beacon says "ended", with a read of the state first. */
    private fun repair(delayMs: Long): Effect = Effect.Repair(repairing.toList(), delayMs, readState = endedHint)

    private fun heard(now: Long) { lastHeard = maxOf(lastHeard, now) }

    /** 7.6: random 0–400 ms before connecting, 0–2 s while the beacon shows `BUSY`. */
    private fun repairDelay(): Long = random.nextLong(0, (if (busy) BUSY_DELAY_MAX_MS else DELAY_MAX_MS) + 1)

    /**
     * 10.4 (v0.55): after [LONG_PAUSE_AFTER] repair failures in a row the 2 s cap no longer holds; the pause
     * doubles from there to [LONG_PAUSE_CAP_MS], so that a leader that cannot serve is not called every few
     * seconds by every singer. 0 while the cap still holds.
     */
    private fun longPause(failures: Int): Long {
        val beyond = failures - LONG_PAUSE_AFTER
        if (beyond <= 0) return 0
        return if (beyond >= 4) LONG_PAUSE_CAP_MS else minOf(BACKOFF_CAP_MS shl beyond, LONG_PAUSE_CAP_MS)
    }

    private fun jitter(ms: Long): Long = (ms * random.nextDouble(0.75, 1.25)).toLong()

    companion object {
        const val RECONNECTING_AFTER_MS = 10_000L
        /** 10.2: Info not collected by broadcast within this long is read over the registration connection. */
        const val INFO_WAIT_MS = 1_500L
        const val ENDED_AFTER_MS = 5 * 60_000L
        const val REGISTRATION_RETRY_MIN_MS = 30_000L
        const val REGISTRATION_RETRY_MAX_MS = 60_000L
        const val BACKOFF_START_MS = 300L
        const val BACKOFF_CAP_MS = 2_000L
        /** 10.4 (v0.55): repair failures in a row after which the pause grows beyond [BACKOFF_CAP_MS]. */
        const val LONG_PAUSE_AFTER = 6
        const val LONG_PAUSE_CAP_MS = 30_000L
        const val DELAY_MAX_MS = 400L
        const val BUSY_DELAY_MAX_MS = 2_000L
        /** 7.6 (v0.21): nothing new for this long means repair. */
        const val NO_PROGRESS_MS = 3_000L
        /** 7.6 (v0.33): the state record's frames stop when its pass moves on to the song; a second of silence ends it. */
        const val STATE_NO_PROGRESS_MS = 1_000L
        /** 7.6 (v0.21): the window over which a singer measures its rate of new distinct frames. */
        const val RATE_WINDOW_MS = 2_000L
        /** 7.6 (v0.24, Q26): repair when `k` is not expected within this long of the group's start, on either carrier (NFR-PERF-01). */
        const val DEADLINE_MS = 5_000L
        /** 7.6 (v0.34): the state record is judged 1 s after the new `seq` against 3 s, so a singer that cannot catch it by air connects at once. */
        const val STATE_RATE_WINDOW_MS = 1_000L
        const val STATE_DEADLINE_MS = 3_000L
    }
}
