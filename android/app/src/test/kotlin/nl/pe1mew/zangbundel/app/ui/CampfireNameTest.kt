// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.ui

import nl.pe1mew.zangbundel.app.ui.gathering.CampfireName
import java.util.Calendar
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** guiDesign D-25 (v0.95): the campfire name fits the beacon, so singers see it whole. */
class CampfireNameTest {
    private fun day(month: Int, day: Int) = Calendar.getInstance().apply { set(2026, month, day) }.time

    @Test
    fun `the proposed name fits in every language the app speaks`() {
        val words = mapOf("en" to "Campfire", "nl" to "Kampvuur", "de" to "Feuer", "fr" to "Feu", "it" to "Falò")
        for ((tag, w) in words) for (m in 0..11) {
            val name = CampfireName.proposed({ "$w $it" }, Locale.forLanguageTag(tag), day(m, 28))
            assertTrue(CampfireName.fits(name), "$tag: $name")
            assertTrue(name.startsWith("$w "), "$tag: $name")
        }
    }

    @Test
    fun `a trailing dot goes, a long month falls back to its number, and a long word drops the date`() {
        assertEquals("Kampvuur 10 dec", CampfireName.proposed({ "Kampvuur $it" }, Locale.forLanguageTag("nl"), day(11, 10)))
        // British English writes "Sept", one letter too many; older locale data writes "Sep".
        val sept = CampfireName.proposed({ "Campfire $it" }, Locale.UK, day(8, 10))
        assertTrue(sept == "Campfire 10/9" || sept == "Campfire 10 Sep", sept)
        assertEquals("Lagerfeuer", CampfireName.proposed({ "Lagerfeuer $it" }, Locale.GERMAN, day(11, 10)))
    }

    @Test
    fun `fit cuts at a character boundary, counting bytes`() {
        assertEquals("Lagerfeuer 10 D", CampfireName.fit("Lagerfeuer 10 Dez."))
        assertEquals("ééééééé", CampfireName.fit("éééééééé"))
        assertEquals("Kampvuur", CampfireName.fit("Kampvuur"))
    }
}
