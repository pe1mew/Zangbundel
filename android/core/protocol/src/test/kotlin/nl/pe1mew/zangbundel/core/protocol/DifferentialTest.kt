// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol

import nl.pe1mew.zangbundel.core.model.ByteSink
import nl.pe1mew.zangbundel.core.model.base64UrlDecode
import nl.pe1mew.zangbundel.core.model.base64UrlEncode
import nl.pe1mew.zangbundel.core.model.hex
import nl.pe1mew.zangbundel.core.model.toHexString2
import nl.pe1mew.zangbundel.core.protocol.beacon.BeaconCodec
import nl.pe1mew.zangbundel.core.protocol.frame.Bits
import nl.pe1mew.zangbundel.core.protocol.payload.truncateChars
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.BitSet
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The common code that replaced Java calls when core/protocol became multiplatform (architecture A-27), against
 * those calls on generated input: the bit set, base64url, hex formatting, the byte buffer, and the two places
 * that cut text at a character boundary. Any difference would change what goes on the air.
 */
class DifferentialTest {
    private val pool = "a" + Char(0xE9) + Char(0x20AC) + Char(0xD83D) + Char(0xDD25) + Char(0xD800) + Char(0xDBFF) + Char(0xDC00) + Char(0xDFFF) + Char(0) + " ?"
    private fun text(rnd: Random, max: Int) = (1..rnd.nextInt(0, max)).map { pool[rnd.nextInt(pool.length)] }.joinToString("")
    private fun shown(s: String) = s.map { it.code.toString(16) }

    @Test
    fun `Bits answers as BitSet does`() {
        val rnd = Random(3)
        val differences = mutableListOf<String>()
        repeat(20_000) {
            val size = rnd.nextInt(0, 40)
            val mine = Bits(size)
            val java = BitSet(size)
            repeat(rnd.nextInt(0, 12)) { val i = rnd.nextInt(0, 90); mine.set(i); java.set(i) }
            repeat(8) {
                val i = rnd.nextInt(-1, 100)
                if (i >= 0 && mine[i] != java[i]) differences += "get $i"
                if (i >= 0 && mine.nextSetBit(i) != java.nextSetBit(i)) differences += "nextSetBit $i"
                if (mine.previousSetBit(i) != java.previousSetBit(i)) differences += "previousSetBit $i"
            }
        }
        assertEquals(emptyList(), differences.take(20), "${differences.size} differences")
    }

    @Test
    fun `base64url reads and writes as java does`() {
        val rnd = Random(5)
        val alphabet = "ABCDwxyz0189-_+/= \n"
        val differences = mutableListOf<String>()
        repeat(300_000) {
            val s = (1..rnd.nextInt(0, 10)).map { alphabet[rnd.nextInt(alphabet.length)] }.joinToString("")
            val j = try { Base64.getUrlDecoder().decode(s) } catch (e: IllegalArgumentException) { null }
            val k = try { base64UrlDecode(s) } catch (e: IllegalArgumentException) { null }
            if (!(j contentEquals k)) differences += "decode '${s.replace("\n", "\\n")}': java ${j?.toList()}, common ${k?.toList()}"
        }
        repeat(100_000) {
            val b = rnd.nextBytes(rnd.nextInt(0, 40))
            val j = Base64.getUrlEncoder().withoutPadding().encodeToString(b)
            if (j != base64UrlEncode(b)) differences += "encode ${b.toHexString2()}"
            if (!base64UrlDecode(j).contentEquals(b)) differences += "round trip ${b.toHexString2()}"
        }
        assertEquals(emptyList(), differences.take(20), "${differences.size} differences")
    }

    @Test
    fun `hex and the byte sink give what format and ByteArrayOutputStream give`() {
        val rnd = Random(9)
        val differences = mutableListOf<String>()
        repeat(100_000) {
            val v = if (rnd.nextInt(4) == 0) rnd.nextInt() else rnd.nextInt(0, 70_000)
            if (hex(v, 2) != "%02x".format(v)) differences += "hex2 $v"
            if (hex(v, 4) != "%04x".format(v)) differences += "hex4 $v"
        }
        repeat(20_000) {
            val mine = ByteSink(rnd.nextInt(0, 8))
            val java = ByteArrayOutputStream()
            repeat(rnd.nextInt(0, 12)) {
                when (rnd.nextInt(3)) {
                    0 -> { val b = rnd.nextInt(-300, 300); mine.write(b); java.write(b) }
                    1 -> { val a = rnd.nextBytes(rnd.nextInt(0, 50)); mine.write(a); java.write(a) }
                    else -> { val a = rnd.nextBytes(rnd.nextInt(1, 50)); val off = rnd.nextInt(0, a.size); val len = rnd.nextInt(0, a.size - off + 1); mine.write(a, off, len); java.write(a, off, len) }
                }
                if (mine.size() != java.size()) differences += "size"
            }
            if (!mine.toByteArray().contentEquals(java.toByteArray())) differences += "bytes"
        }
        assertEquals(emptyList(), differences.take(20), "${differences.size} differences")
    }

    /** `BeaconCodec.truncateUtf8` as it was written with Java's code point calls. */
    private fun truncateUtf8Java(text: String, maxBytes: Int): ByteArray {
        val out = ByteArrayOutputStream()
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val bytes = String(Character.toChars(cp)).toByteArray(Charsets.UTF_8)
            if (out.size() + bytes.size > maxBytes) break
            out.write(bytes)
            i += Character.charCount(cp)
        }
        return out.toByteArray()
    }

    /** `truncateChars` as it was written with Java's code point calls. */
    private fun truncateCharsJava(text: String, maxChars: Int): String {
        if (text.codePointCount(0, text.length) <= maxChars) return text
        return text.substring(0, text.offsetByCodePoints(0, maxChars))
    }

    @Test
    fun `text is cut at a character boundary as java cut it - lone surrogates included`() {
        val rnd = Random(13)
        val differences = mutableListOf<String>()
        repeat(200_000) {
            val s = text(rnd, 12)
            val n = rnd.nextInt(0, 16)
            if (!BeaconCodec.truncateUtf8(s, n).contentEquals(truncateUtf8Java(s, n))) differences += "truncateUtf8 ${shown(s)} to $n"
            if (truncateChars(s, n) != truncateCharsJava(s, n)) differences += "truncateChars ${shown(s)} to $n"
        }
        assertEquals(emptyList(), differences.take(20), "${differences.size} differences")
    }
}
