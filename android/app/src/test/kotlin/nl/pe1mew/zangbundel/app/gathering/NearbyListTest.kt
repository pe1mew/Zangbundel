// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.gathering

import nl.pe1mew.zangbundel.core.model.GatheringId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The list of campfires on the home screen (FR-GATH-03, FR-GATH-04, ble-protocol 6.4). */
class NearbyListTest {
    private val a = GatheringId(byteArrayOf(9, 9, 9, 9, 1))
    private val b = GatheringId(byteArrayOf(9, 9, 9, 9, 2))
    private val none = emptyList<Gathering.Nearby>()

    private fun List<Gathering.Nearby>.hear(
        gid: GatheringId, rssi: Int, now: Long, ended: Boolean = false, relay: Boolean = false, name: String = "vuur", code: Boolean = false,
    ) = NearbyList.heard(this, gid, name, rssi, code, ended = ended, relay = relay, now = now)

    @Test
    fun `one entry for each gathering, the strongest first, with what the latest beacon says`() {
        val list = none.hear(a, -80, 0).hear(b, -60, 100).hear(a, -50, 200, name = "nieuw", code = true)
        assertEquals(listOf(a, b), list.map { it.gid })
        assertEquals(listOf(-50, -60), list.map { it.rssi })
        assertEquals(Triple("nieuw", true, 200L), list.first().let { Triple(it.name, it.codeRequired, it.seenAt) })
    }

    @Test
    fun `beacons that say ended for a second take the entry away, and only that one`() {
        val list = none.hear(a, -80, 0).hear(b, -60, 100).hear(a, -40, 200, ended = true)
        assertEquals(listOf(b, a), list.map { it.gid }, "the first ended beacon alone removes nothing")
        assertEquals(listOf(b, a), list.hear(a, -40, 1_199, ended = true).map { it.gid })
        assertEquals(listOf(b), list.hear(a, -40, 1_200, ended = true).map { it.gid })
        assertEquals(listOf(b, a), list.hear(a, -40, 1_200, ended = true, relay = true).map { it.gid }, "a relay's beacon is ignored, whatever it says")
    }

    @Test
    fun `a running beacon between two ended ones keeps the campfire on the list`() {
        var list = none.hear(a, -80, 0)
        for (t in 100L..5_000L step 200) {
            list = list.hear(a, -30, t, ended = true)
            assertEquals(listOf(a), list.map { it.gid })
            list = list.hear(a, -80, t + 100)
            assertEquals(listOf(a), list.map { it.gid })
        }
        assertEquals(listOf(a), list.map { it.gid })
        assertEquals(listOf(a), list.hear(a, -30, 9_000, ended = true).map { it.gid }, "the wait starts anew after a running beacon")
    }

    @Test
    fun `a campfire that ended is listed again when it is heard running, and an ended one never heard running is not listed`() {
        assertTrue(none.hear(a, -40, 0, ended = true).isEmpty())
        val gone = none.hear(a, -80, 0).hear(a, -80, 100, ended = true).hear(a, -80, 1_100, ended = true)
        assertTrue(gone.isEmpty())
        assertEquals(listOf(a), gone.hear(a, -80, 1_200).map { it.gid })
    }

    @Test
    fun `a relay's beacon neither lists a gathering nor refreshes its entry`() {
        assertTrue(none.hear(a, -40, 0, relay = true).isEmpty())
        val list = none.hear(a, -80, 0).hear(a, -40, 9_000, relay = true)
        assertEquals(-80, list.single().rssi)
        assertTrue(NearbyList.current(list, 10_001, 10_000).isEmpty())
    }

    @Test
    fun `an entry not heard for the timeout goes, one heard just in time stays, an ended beacon does not refresh it`() {
        val list = none.hear(a, -80, 0).hear(b, -60, 5_000).hear(a, -80, 9_900, ended = true)
        assertEquals(listOf(b, a), NearbyList.current(list, 10_000, 10_000).map { it.gid })
        assertEquals(listOf(b), NearbyList.current(list, 10_001, 10_000).map { it.gid })
    }
}
