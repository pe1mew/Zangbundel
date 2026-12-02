// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.beacon

import nl.pe1mew.zangbundel.core.protocol.beacon.GatheringList.Action
import kotlin.test.Test
import kotlin.test.assertEquals

/** What a list of gatherings does with one beacon (ble-protocol 6.4, assessment SP-51); on every platform. */
class GatheringListTest {
    private fun on(ended: Boolean = false, relay: Boolean = false, listed: Boolean = true, endedSince: Long? = null, now: Long = 5_000) =
        GatheringList.on(ended, relay, listed, endedSince, now)

    @Test
    fun `a running beacon lists the gathering and clears a mark`() {
        assertEquals(Action.LIST, on(listed = false))
        assertEquals(Action.LIST, on(listed = true))
        assertEquals(Action.LIST, on(listed = true, endedSince = 100))
    }

    @Test
    fun `the first ended beacon only marks and one for an unlisted gathering does nothing`() {
        assertEquals(Action.MARK, on(ended = true))
        assertEquals(Action.IGNORE, on(ended = true, listed = false))
    }

    @Test
    fun `an ended beacon removes the entry a second after the mark and not before`() {
        assertEquals(Action.IGNORE, on(ended = true, endedSince = 4_001))
        assertEquals(Action.REMOVE, on(ended = true, endedSince = 4_000))
        assertEquals(Action.REMOVE, on(ended = true, endedSince = 0))
    }

    @Test
    fun `a relay beacon is ignored whatever it says`() {
        assertEquals(Action.IGNORE, on(relay = true, listed = false))
        assertEquals(Action.IGNORE, on(relay = true, ended = true))
        assertEquals(Action.IGNORE, on(relay = true, ended = true, endedSince = 0))
    }
}
