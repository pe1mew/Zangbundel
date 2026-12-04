// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.engine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import nl.pe1mew.zangbundel.core.model.ContentHash
import nl.pe1mew.zangbundel.core.model.LibraryId
import nl.pe1mew.zangbundel.core.model.SongId
import nl.pe1mew.zangbundel.core.model.SongRef
import nl.pe1mew.zangbundel.core.protocol.Transport
import nl.pe1mew.zangbundel.core.protocol.payload.SongDocument
import nl.pe1mew.zangbundel.core.protocol.testCrypto
import nl.pe1mew.zangbundel.core.protocol.testSongFile
import nl.pe1mew.zangbundel.core.testing.SimulatedAir
import nl.pe1mew.zangbundel.core.testing.SimulatedTransport
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The 60 s an ended gathering keeps sending its end (ble-protocol 10.10), and a new gathering started on the
 * same phone inside them. Found on a Samsung S9 on 2026-11-29: the ended session's stop, when its minute was
 * up, took the new gathering's advertising sets and GATT server with it, so no singer received a song
 * (`design/test-results/2026-11-29-ios-singer.md`).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EndLingerTest {
    private val crypto = testCrypto()

    private fun song(name: String): Pair<SongRef, ByteArray> {
        val file = testSongFile(name)
        return SongRef(LibraryId("zangbundel-voorbeeld"), SongId(name), ContentHash(crypto.sha256(file).copyOf(ContentHash.SIZE))) to file
    }

    /** The phone's radio, noting when a session takes it and lets it go. */
    private class Noting(private val inner: Transport) : Transport by inner {
        val log = ArrayList<String>()
        override suspend fun startServer(handler: Transport.ServerHandler) { log += "start"; inner.startServer(handler) }
        override suspend fun stopAdvertising() { log += "stopAdvertising"; inner.stopAdvertising() }
        override suspend fun stopServer() { log += "stopServer"; inner.stopServer() }
    }

    @Test
    fun `an end that is cut short in its linger lets go of the radio at once`() = runTest {
        val air = SimulatedAir(backgroundScope)
        val (ref, file) = song("vuur-in-de-nacht")
        val phone = Noting(SimulatedTransport(air))
        val own = CoroutineScope(backgroundScope.coroutineContext + Job())
        val leader = LeaderSession(phone, crypto, own, { testScheduler.currentTime }, "Eerste", random = Random(3))
        leader.start(LeaderSession.Publication(ref, "Vuur in de nacht", SongDocument(ref, file, null)))
        testScheduler.advanceTimeBy(5_000)

        val ending = backgroundScope.launch { leader.end() }
        testScheduler.advanceTimeBy(10_000)
        assertEquals(listOf("start"), phone.log, "the end is sent for a minute before the radio stops")
        ending.cancelAndJoin()
        own.cancel() // the session's own loops; left running they would keep this test's clock busy for ever
        assertEquals(listOf("start", "stopAdvertising", "stopServer"), phone.log)
    }

    @Test
    fun `a gathering started inside the linger of the last one keeps its radio after that minute`() = runTest {
        val air = SimulatedAir(backgroundScope)
        val clock = { testScheduler.currentTime }
        val (ref1, file1) = song("vuur-in-de-nacht")
        val (ref2, file2) = song("vader-jacob")
        val phone = Noting(SimulatedTransport(air)) // one phone leads both gatherings
        val firstScope = CoroutineScope(backgroundScope.coroutineContext + Job())
        val first = LeaderSession(phone, crypto, firstScope, clock, "Eerste", random = Random(3))
        first.start(LeaderSession.Publication(ref1, "Vuur in de nacht", SongDocument(ref1, file1, null)))
        testScheduler.advanceTimeBy(5_000)

        // Afsluiten, and ten seconds later a new gathering: the app cuts the linger short first (Gathering, EndTail).
        val ending = backgroundScope.launch { first.end() }
        testScheduler.advanceTimeBy(10_000)
        ending.cancelAndJoin()
        firstScope.cancel()
        val second = LeaderSession(phone, crypto, backgroundScope, clock, "Tweede", random = Random(5))
        second.start(LeaderSession.Publication(ref2, "Vader Jacob", SongDocument(ref2, file2, null)))

        // Well past the minute the first gathering would have lingered: nothing stopped the radio again.
        testScheduler.advanceTimeBy(90_000)
        assertEquals(listOf("start", "stopAdvertising", "stopServer", "start"), phone.log)
        val singer = SingerEngine(SimulatedTransport(air, reception = 1.0), crypto, backgroundScope, clock, { it.name == "Tweede" }, random = Random(6))
        singer.start()
        testScheduler.advanceTimeBy(20_000)
        assertEquals(ref2, assertNotNull(singer.state, "no state heard from the second gathering").body.cur)
        assertEquals(1, second.singers, "the singer could register with the second gathering")
    }

    @Test
    fun `left alone the ended gathering lingers its minute and stops once`() = runTest {
        val air = SimulatedAir(backgroundScope)
        val (ref, file) = song("vuur-in-de-nacht")
        val phone = Noting(SimulatedTransport(air))
        val leader = LeaderSession(phone, crypto, backgroundScope, { testScheduler.currentTime }, "Eerste", random = Random(3))
        leader.start(LeaderSession.Publication(ref, "Vuur in de nacht", SongDocument(ref, file, null)))
        testScheduler.advanceTimeBy(5_000)
        val ending = backgroundScope.launch { leader.end() }
        testScheduler.advanceTimeBy(59_000)
        assertEquals(listOf("start"), phone.log)
        testScheduler.advanceTimeBy(2_000)
        assertEquals(listOf("start", "stopAdvertising", "stopServer"), phone.log)
        assertTrue(ending.isCompleted)
    }

    /** A phone whose only advertiser another app holds (issue 11, architecture A-35): the beacon cannot start. */
    private class NoAdvertiser(private val inner: Transport) : Transport by inner {
        val log = ArrayList<String>()
        override suspend fun startServer(handler: Transport.ServerHandler) { log += "start"; inner.startServer(handler) }
        override suspend fun setBeacon(beacon: ByteArray) { throw Transport.NoFreeAdvertiser("no free advertiser for the beacon") }
        override suspend fun stopAdvertising() { log += "stopAdvertising"; inner.stopAdvertising() }
        override suspend fun stopServer() { log += "stopServer"; inner.stopServer() }
    }

    @Test
    fun `a start that finds no free advertiser says so to the caller and lets go of the server it opened`() = runTest {
        val air = SimulatedAir(backgroundScope)
        val (ref, file) = song("vuur-in-de-nacht")
        val phone = NoAdvertiser(SimulatedTransport(air))
        val own = CoroutineScope(backgroundScope.coroutineContext + Job())
        val leader = LeaderSession(phone, crypto, own, { testScheduler.currentTime }, "Eerste", random = Random(3))
        val failure = runCatching { leader.start(LeaderSession.Publication(ref, "Vuur in de nacht", SongDocument(ref, file, null))) }.exceptionOrNull()
        own.cancel()
        assertTrue(failure is Transport.NoFreeAdvertiser, "the start screen tells this failure apart by its type: $failure")
        assertEquals(listOf("start", "stopAdvertising", "stopServer"), phone.log)
    }
}
