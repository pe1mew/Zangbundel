// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.ui.gathering

import nl.pe1mew.zangbundel.core.protocol.beacon.BeaconCodec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The campfire's name is no longer than the beacon carries (guiDesign D-25, v0.95, issue 18): a singer
 * choosing from the list sees the whole name, not its first 15 bytes. The limit is in UTF-8 bytes
 * (ble-protocol 6.2), so a letter such as é takes two of them.
 */
internal object CampfireName {
    const val MAX_BYTES = BeaconCodec.NAME_BYTES_A

    /** [text] cut at a character boundary to what the beacon carries. */
    fun fit(text: String): String = BeaconCodec.truncateUtf8(text, MAX_BYTES).decodeToString()

    fun fits(text: String): Boolean = text.encodeToByteArray().size <= MAX_BYTES

    /**
     * The proposed name: [word] with the day and the short month, or with the day and the month number
     * when that is too long, and [word] alone as a last resort, since a date cut short would be a wrong date.
     * A trailing dot of the date goes ("10 dec.").
     */
    fun proposed(word: (String) -> String, locale: Locale, date: Date): String {
        val names = listOf("d MMM", "d/M").map { word(SimpleDateFormat(it, locale).format(date).trimEnd('.')) }
        return names.firstOrNull(::fits) ?: fit(word("").trim()).trim()
    }
}
