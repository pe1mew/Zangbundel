// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.gathering

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The minute an ended campfire still sends its end must not outlive the start of the next one
 * (`design/test-results/2026-11-29-ios-singer.md`, the leader that lost its radio).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EndTailTest {
    /** A session's end as `LeaderSession.end` behaves: it lingers, and stops the radio when done or cancelled. */
    private fun linger(log: MutableList<String>): suspend () -> Unit = {
        log += "end sent"
        try { delay(60_000) } finally { log += "radio stopped" }
    }

    @Test
    fun `left alone the tail runs its minute and then lets go`() = runTest {
        val log = ArrayList<String>()
        val tail = EndTail(backgroundScope)
        tail.start(linger(log)) { log += "service stopped" }
        testScheduler.advanceTimeBy(59_000)
        assertEquals(listOf("end sent"), log)
        assertTrue(tail.running)
        testScheduler.advanceTimeBy(2_000)
        assertEquals(listOf("end sent", "radio stopped", "service stopped"), log)
        assertFalse(tail.running)
    }

    @Test
    fun `what starts next cuts the tail short and finds everything let go`() = runTest {
        val log = ArrayList<String>()
        val tail = EndTail(backgroundScope)
        tail.start(linger(log)) { log += "service stopped" }
        testScheduler.advanceTimeBy(10_000)
        tail.finish()
        log += "next campfire starts"
        assertFalse(tail.running)
        // The old tail does nothing more, however long the new campfire runs.
        testScheduler.advanceTimeBy(300_000)
        assertEquals(listOf("end sent", "radio stopped", "service stopped", "next campfire starts"), log)
    }

    @Test
    fun `finishing when nothing runs returns at once - before any campfire and after a finished tail`() = runTest {
        val log = ArrayList<String>()
        val tail = EndTail(backgroundScope)
        tail.finish()
        assertFalse(tail.running)
        tail.start(linger(log)) { log += "service stopped" }
        testScheduler.advanceTimeBy(61_000)
        tail.finish()
        tail.finish()
        assertEquals(listOf("end sent", "radio stopped", "service stopped"), log)
    }

    @Test
    fun `a second ended campfire gets its own tail`() = runTest {
        val first = ArrayList<String>()
        val second = ArrayList<String>()
        val tail = EndTail(backgroundScope)
        tail.start(linger(first)) { first += "service stopped" }
        testScheduler.advanceTimeBy(5_000)
        tail.finish()
        tail.start(linger(second)) { second += "service stopped" }
        testScheduler.advanceTimeBy(61_000)
        assertEquals(listOf("end sent", "radio stopped", "service stopped"), first)
        assertEquals(listOf("end sent", "radio stopped", "service stopped"), second)
    }
}
