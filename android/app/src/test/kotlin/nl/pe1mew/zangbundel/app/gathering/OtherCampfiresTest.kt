// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.gathering

import nl.pe1mew.zangbundel.core.model.GatheringId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Another gathering heard while leading (FR-GATH-17, ble-protocol 10.1 step 6, guiDesign D-68). */
class OtherCampfiresTest {
    private val own = GatheringId(byteArrayOf(1, 2, 3, 4, 5))
    private val a = GatheringId(byteArrayOf(9, 9, 9, 9, 1))
    private val b = GatheringId(byteArrayOf(9, 9, 9, 9, 2))
    /** Stands in for the app's word lists, which come from the resources of the app language. */
    private val words: (GatheringId) -> String = { "words-" + it.bytes.last() }

    @Test
    fun `own beacons, ended gatherings and relays are never another campfire`() {
        val o = OtherCampfires(own, 65_000, words)
        o.seen(own, "wij", ended = false, relay = false, now = 0)
        o.seen(a, "klaar", ended = true, relay = false, now = 0)
        o.seen(b, "doorgegeven", ended = false, relay = true, now = 0)
        assertNull(o.near(1_000, "wij"))
    }

    @Test
    fun `the one heard last is named, and one not heard within the timeout is gone`() {
        val o = OtherCampfires(own, 65_000, words)
        o.seen(a, "Bevers", ended = false, relay = false, now = 0)
        o.seen(b, "Welpen", ended = false, relay = false, now = 30_000)
        assertEquals("Welpen", o.near(31_000, "Kampvuur 27 okt"))
        assertEquals("Welpen", o.near(90_000, "Kampvuur 27 okt"))
        assertNull(o.near(96_000, "Kampvuur 27 okt"))
    }

    @Test
    fun `a gathering whose beacons have said ended for a second is no longer near, and the one before it is named again`() {
        val o = OtherCampfires(own, 65_000, words)
        o.seen(a, "Bevers", ended = false, relay = false, now = 0)
        o.seen(b, "Welpen", ended = false, relay = false, now = 1_000)
        o.seen(b, "Welpen", ended = true, relay = false, now = 2_000)
        assertEquals("Welpen", o.near(2_999, "Kampvuur 27 okt"))
        assertEquals("Bevers", o.near(3_000, "Kampvuur 27 okt"))
        o.seen(a, "Bevers", ended = true, relay = true, now = 4_000)
        assertEquals("Bevers", o.near(5_000, "Kampvuur 27 okt"), "a relay's beacon is ignored, whatever it says")
        o.seen(a, "Bevers", ended = true, relay = false, now = 5_000)
        assertNull(o.near(6_000, "Kampvuur 27 okt"))
    }

    @Test
    fun `a running beacon after an ended one keeps the gathering near, and an ended one heard running again is near again`() {
        val o = OtherCampfires(own, 65_000, words)
        o.seen(a, "Bevers", ended = false, relay = false, now = 0)
        o.seen(a, "Bevers", ended = true, relay = false, now = 100)
        o.seen(a, "Bevers", ended = false, relay = false, now = 200)
        assertEquals("Bevers", o.near(2_000, "Kampvuur 27 okt"))
        o.seen(a, "Bevers", ended = true, relay = false, now = 2_100)
        assertNull(o.near(3_100, "Kampvuur 27 okt"))
        o.seen(a, "Bevers", ended = false, relay = false, now = 3_200)
        assertEquals("Bevers", o.near(3_300, "Kampvuur 27 okt"))
    }

    @Test
    fun `an ended beacon of this gathering's own or of one never heard changes nothing`() {
        val o = OtherCampfires(own, 65_000, words)
        o.seen(own, "wij", ended = true, relay = false, now = 0)
        o.seen(b, "Welpen", ended = true, relay = false, now = 0)
        assertNull(o.near(2_000, "wij"))
        o.seen(a, "Bevers", ended = false, relay = false, now = 2_100)
        assertEquals("Bevers", o.near(5_000, "wij"))
    }

    @Test
    fun `a name the same as this campfire's own is replaced by the other's two words`() {
        val o = OtherCampfires(own, 65_000, words)
        o.seen(a, "Kampvuur 27 okt", ended = false, relay = false, now = 0)
        assertEquals("words-1", o.near(1_000, " kampvuur 27 OKT"))
    }
}
