// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A singer with a join code sees nothing until the leader accepts it (FR-GATH-05, assessment SP-43, SP-49); on every platform. */
class AdmissionTest {
    @Test
    fun `without a code everything is shown at once`() {
        val a = Admission<String>(admitted = true)
        assertEquals(listOf("state"), a.offer("state"))
        assertEquals(listOf("song"), a.offer("song"))
        assertEquals(emptyList(), a.admit())
    }

    @Test
    fun `with a code nothing is shown before the leader accepts - then all of it in order`() {
        val a = Admission<String>(admitted = false)
        assertEquals(emptyList(), a.offer("state"))
        assertEquals(emptyList(), a.offer("song"))
        assertEquals(emptyList(), a.offer("hint"))
        assertFalse(a.admitted)
        assertEquals(listOf("state", "song", "hint"), a.admit())
        assertTrue(a.admitted)
        assertEquals(listOf("next"), a.offer("next"))
    }

    @Test
    fun `a refused singer never sees what came in - however long it stays`() {
        val a = Admission<Int>(admitted = false, cap = 3)
        for (i in 1..10) assertEquals(emptyList(), a.offer(i))
        assertFalse(a.admitted)
    }

    @Test
    fun `beyond the cap the oldest held item goes`() {
        val a = Admission<Int>(admitted = false, cap = 3)
        for (i in 1..5) a.offer(i)
        assertEquals(listOf(3, 4, 5), a.admit())
    }

    @Test
    fun `what is not kept does not push out what is - however much of it comes`() {
        // Seen on a phone on 2026-11-30: frames, several a second, filled the 64 places and the songs were gone.
        val a = Admission<String>(admitted = false, cap = 4, keep = { it.startsWith("song") })
        assertEquals(emptyList(), a.offer("song 1"))
        repeat(1_000) { assertEquals(emptyList(), a.offer("frame $it")) }
        assertEquals(emptyList(), a.offer("song 2"))
        assertEquals(listOf("song 1", "song 2"), a.admit())
        // Once admitted everything passes, kept or not.
        assertEquals(listOf("frame"), a.offer("frame"))
    }
}
