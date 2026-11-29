// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.songformat

import nl.pe1mew.zangbundel.core.model.utf8
import nl.pe1mew.zangbundel.core.model.hex2
import nl.pe1mew.zangbundel.core.model.codePoints
import nl.pe1mew.zangbundel.core.model.offsetOfCodePoint
import nl.pe1mew.zangbundel.core.model.base64Decode
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException
import java.util.Base64
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The common code that replaced Java calls when the module became multiplatform (architecture A-27), against
 * those calls on generated input: the date-time parser, base64, UTF-8 encoding and the code point helpers. Any
 * difference would change what the Android app accepts.
 */
class DifferentialTest {
    private fun java(s: String): OffsetDateTime? = try { OffsetDateTime.parse(s) } catch (e: DateTimeParseException) { null }

    @Test
    fun `IsoTime accepts what OffsetDateTime accepts and orders alike`() {
        val rnd = Random(20261128)
        val seeds = listOf("2026-11-28T10:00:00Z", "2024-02-29T23:59:59.5+02:00", "1999-12-31T00:00Z", "2026-11-28T10:00:00-18:00", "+12026-01-01T00:00:00Z", "-0001-06-15T12:00:00+00:00:30")
        val alphabet = "0123456789-+:.TZtz 9"
        val accepted = mutableListOf<String>()
        val differences = mutableListOf<String>()
        repeat(400_000) {
            val base = seeds[rnd.nextInt(seeds.size)].toCharArray().toMutableList()
            repeat(rnd.nextInt(1, 4)) {
                when (rnd.nextInt(3)) {
                    0 -> if (base.isNotEmpty()) base[rnd.nextInt(base.size)] = alphabet[rnd.nextInt(alphabet.length)]
                    1 -> if (base.isNotEmpty()) base.removeAt(rnd.nextInt(base.size))
                    else -> base.add(rnd.nextInt(base.size + 1), alphabet[rnd.nextInt(alphabet.length)])
                }
            }
            val s = base.joinToString("")
            val j = java(s)
            val k = IsoTime.parse(s)
            if ((j != null) != (k != null)) differences += "'$s': java ${j != null}, common ${k != null}"
            if (j != null && k != null && accepted.size < 3000) accepted += s
        }
        repeat(200_000) {
            val a = accepted[rnd.nextInt(accepted.size)]; val b = accepted[rnd.nextInt(accepted.size)]
            if (Integer.signum(java(a)!!.compareTo(java(b)!!)) != Integer.signum(IsoTime.parse(a)!!.compareTo(IsoTime.parse(b)!!))) differences += "order of '$a' and '$b'"
        }
        assertTrue(accepted.size >= 1000, "accepted samples: ${accepted.size}")
        assertEquals(emptyList(), differences.take(20), "${differences.size} differences")
    }

    @Test
    fun `base64 decodes what java decodes`() {
        val rnd = Random(7)
        val alphabet = "ABCDwxyz0189+/=-_ \n"
        val differences = mutableListOf<String>()
        repeat(400_000) {
            val s = (1..rnd.nextInt(0, 10)).map { alphabet[rnd.nextInt(alphabet.length)] }.joinToString("")
            val j = try { Base64.getDecoder().decode(s) } catch (e: IllegalArgumentException) { null }
            val k = try { base64Decode(s) } catch (e: IllegalArgumentException) { null }
            if (!(j contentEquals k)) differences += "'${s.replace("\n", "\\n")}': java ${j?.toList()}, common ${k?.toList()}"
        }
        assertEquals(emptyList(), differences.take(20), "${differences.size} differences")
    }

    @Test
    fun `utf8 and the code point helpers give what java gives, lone surrogates included`() {
        val rnd = Random(11)
        val pool = "a\u00e9\u20ac\uD83D\uDD25\uD800\uDBFF\uDC00\uDFFF\u0000 ?"
        val differences = mutableListOf<String>()
        repeat(200_000) {
            val s = (1..rnd.nextInt(0, 8)).map { pool[rnd.nextInt(pool.length)] }.joinToString("")
            val shown = s.map { it.code.toString(16) }
            if (!s.utf8().contentEquals(s.toByteArray(Charsets.UTF_8))) differences += "utf8 $shown"
            if (codePoints(s) != s.codePointCount(0, s.length)) differences += "codePoints $shown"
            val n = rnd.nextInt(0, 9)
            val j = try { s.offsetByCodePoints(0, n) } catch (e: IndexOutOfBoundsException) { -1 }
            val k = try { offsetOfCodePoint(s, n) } catch (e: IndexOutOfBoundsException) { -1 }
            if (j != k) differences += "offset $n in $shown: java $j, common $k"
        }
        repeat(256) { if (hex2(it.toByte()) != "%02x".format(it.toByte())) differences += "hex $it" }
        assertEquals(emptyList(), differences.take(20), "${differences.size} differences")
    }
}
