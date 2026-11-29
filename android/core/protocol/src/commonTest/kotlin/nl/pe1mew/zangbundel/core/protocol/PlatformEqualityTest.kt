// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol

import nl.pe1mew.zangbundel.core.model.ByteSink
import nl.pe1mew.zangbundel.core.model.base64UrlDecode
import nl.pe1mew.zangbundel.core.model.base64UrlEncode
import nl.pe1mew.zangbundel.core.model.hex
import nl.pe1mew.zangbundel.core.model.toHexString2
import nl.pe1mew.zangbundel.core.protocol.beacon.BeaconCodec
import nl.pe1mew.zangbundel.core.protocol.cbor.Cbor
import nl.pe1mew.zangbundel.core.protocol.cbor.CborException
import nl.pe1mew.zangbundel.core.protocol.cbor.CborText
import nl.pe1mew.zangbundel.core.protocol.frame.Bits
import nl.pe1mew.zangbundel.core.protocol.payload.Deflate
import nl.pe1mew.zangbundel.core.protocol.payload.PayloadException
import nl.pe1mew.zangbundel.core.protocol.payload.truncateChars
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What the platform gives core/protocol at the edges: inflating with a cap, the lock, and the text and byte
 * helpers as the protocol uses them. The expected values are what the JVM gave when the module became
 * multiplatform (architecture A-27); every platform must give the same, or two phones would read the same
 * frame differently. The other tests in this folder run on every platform too.
 */
class PlatformEqualityTest {
    private fun bytes(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }
    private fun cp(s: String) = s.map { it.code.toString(16) }.joinToString(" ")

    // Built from code points, so no escape in this file can turn into an invisible character.
    private val high = Char(0xD800).toString()
    private val low = Char(0xDC00).toString()
    private val fire = Char(0xD83D).toString() + Char(0xDD25).toString()
    private val eAcute = Char(0xE9).toString()
    private val euro = Char(0x20AC).toString()

    private fun inflate(what: String, data: ByteArray, max: Int): String =
        "inflate $what = " + try { "ok " + Deflate.inflate(data, max).toHexString2() } catch (e: PayloadException) { "refused: " + e.message }

    private fun observed(): List<String> {
        val out = mutableListOf<String>()
        fun p(what: String, v: Any?) { out += "$what = $v" }

        val abc = bytes(0x4b, 0x4c, 0x4a, 0x4e, 0x4c, 0x4a, 0x06, 0x00) // raw DEFLATE of "abcabc"
        out += inflate("exact cap", abc, 6)
        out += inflate("roomy cap", abc, 100)
        out += inflate("cap one short", abc, 5)
        out += inflate("cap zero", abc, 0)
        out += inflate("lacking its final zero byte", abc.copyOf(7), 6)
        out += inflate("lacking two bytes", abc.copyOf(6), 6)
        out += inflate("one byte after", abc + bytes(0x00), 6)
        out += inflate("one other byte after", abc + bytes(0x55), 6)
        out += inflate("two bytes after", abc + bytes(0x00, 0x00), 6)
        out += inflate("empty", ByteArray(0), 6)
        out += inflate("garbage", bytes(0x07, 0x55, 0x33), 6)
        out += inflate("stored block", bytes(0x01, 0x02, 0x00, 0xfd, 0xff, 0x68, 0x69), 2)
        out += inflate("stored block over the cap", bytes(0x01, 0x02, 0x00, 0xfd, 0xff, 0x68, 0x69), 1)
        out += inflate("empty stored block", bytes(0x01, 0x00, 0x00, 0xff, 0xff), 0)
        out += inflate("reserved block type", bytes(0x07), 6)
        p("unframe raw over the cap", try { Deflate.unframe(Deflate.ENC_RAW, ByteArray(3), 2).size } catch (e: PayloadException) { "refused" })
        p("unframe unknown enc", try { Deflate.unframe(7, ByteArray(3), 9).size } catch (e: PayloadException) { "refused" })

        p("cbor text lone surrogate", Cbor.encode(CborText("a" + high + "b")).toHexString2())
        p("cbor text pair", Cbor.encode(CborText(fire)).toHexString2())
        for ((n, b) in listOf("overlong" to bytes(0x62, 0xC0, 0x80), "surrogate" to bytes(0x63, 0xED, 0xA0, 0x80), "truncated" to bytes(0x62, 0xE2, 0x82), "valid" to bytes(0x63, 0xE2, 0x82, 0xAC)))
            p("cbor decode text $n", try { cp((Cbor.decode(b, 16) as CborText).value) } catch (e: CborException) { "refused" })

        for ((n, s) in listOf("ascii" to "abcdef", "two-byte at the cut" to "abc$eAcute", "three-byte at the cut" to "ab$euro", "pair at the cut" to "a$fire", "lone high" to "ab" + high + "c", "lone low first" to low + "abc", "reversed pair" to low + high))
            p("truncateUtf8 $n to 4", BeaconCodec.truncateUtf8(s, 4).toHexString2())
        p("truncateChars", listOf("abc" + fire + "d" to 4, fire + fire to 1, "a" + high + "b" to 2, "abc" to 5).map { (s, n) -> cp(truncateChars(s, n)) })

        p("base64url encode", listOf(0, 1, 2, 3, 4).map { n -> base64UrlEncode(ByteArray(n) { (0xFB + it).toByte() }) })
        p("base64url decode", listOf("", "-w", "-_w", "-_3-", "-_3-_w", "+/", "-w==", "-", "-_=", "-x").map { s ->
            try { base64UrlDecode(s).toHexString2() } catch (e: IllegalArgumentException) { "refused" }
        })
        p("hex", listOf(hex(0, 2), hex(255, 2), hex(0x1234, 4), hex(-1, 2), hex(0x80, 4)))

        val bits = Bits(4)
        listOf(1, 3, 70).forEach(bits::set)
        p("bits", listOf(bits[0], bits[1], bits[70], bits[500], bits.nextSetBit(0), bits.nextSetBit(2), bits.nextSetBit(4), bits.nextSetBit(71), bits.previousSetBit(-1), bits.previousSetBit(0), bits.previousSetBit(2), bits.previousSetBit(900)))

        val sink = ByteSink(1)
        sink.write(0x141); sink.write(bytes(2, 3)); sink.write(bytes(9, 4, 5, 9), 1, 2)
        p("byte sink", "${sink.size()} ${sink.toByteArray().toHexString2()}")
        p("uuid", ProtocolConstants.uuidOf(0x2A))
        p("protocol error", ProtocolError(0x8A, "x").toString())
        return out
    }

    @Test
    fun `every platform gives what the JVM gave`() {
        assertEquals(EXPECTED.trim().lines(), observed().map { it.trimEnd() })
    }

    @Test
    fun `what one platform deflates the same platform inflates - whatever the bytes`() {
        val text = ("Het vuur brandt hoog - de vonken gaan\n").repeat(40).encodeToByteArray()
        for (input in listOf(ByteArray(0), bytes(7), text, ByteArray(5000) { (it * 131 + it / 7).toByte() })) {
            val compressed = Deflate.compress(input)
            assertContentEquals(input, Deflate.inflate(compressed, input.size))
            if (input.size > 1000 && input === text) assertTrue(compressed.size < input.size / 4, "compressed to ${compressed.size}")
        }
    }

    @Test
    fun `the lock can be taken again by its holder and gives the block's value`() {
        val lock = Lock()
        var runs = 0
        val value = lock.withLock { lock.withLock { runs++; 41 } + 1 }
        assertEquals(42, value)
        assertEquals(1, runs)
        // A non-local return leaves the lock free.
        fun early(): Int { lock.withLock { return 7 } }
        assertEquals(7, early())
        assertEquals(8, lock.withLock { 8 })
    }

    private companion object {
        val EXPECTED = """
inflate exact cap = ok 616263616263
inflate roomy cap = ok 616263616263
inflate cap one short = refused: inflated document exceeds 5 bytes
inflate cap zero = refused: inflated document exceeds 0 bytes
inflate lacking its final zero byte = ok 616263616263
inflate lacking two bytes = refused: truncated or unsupported DEFLATE stream
inflate one byte after = refused: 1 bytes after the DEFLATE stream
inflate one other byte after = refused: 1 bytes after the DEFLATE stream
inflate two bytes after = refused: 2 bytes after the DEFLATE stream
inflate empty = refused: truncated or unsupported DEFLATE stream
inflate garbage = refused: malformed DEFLATE stream
inflate stored block = ok 6869
inflate stored block over the cap = refused: inflated document exceeds 1 bytes
inflate empty stored block = ok
inflate reserved block type = refused: malformed DEFLATE stream
unframe raw over the cap = refused
unframe unknown enc = refused
cbor text lone surrogate = 63613f62
cbor text pair = 64f09f94a5
cbor decode text overlong = refused
cbor decode text surrogate = refused
cbor decode text truncated = refused
cbor decode text valid = 20ac
truncateUtf8 ascii to 4 = 61626364
truncateUtf8 two-byte at the cut to 4 = 616263
truncateUtf8 three-byte at the cut to 4 = 6162
truncateUtf8 pair at the cut to 4 = 61
truncateUtf8 lone high to 4 = 61623f63
truncateUtf8 lone low first to 4 = 3f616263
truncateUtf8 reversed pair to 4 = 3f3f
truncateChars = [61 62 63 d83d dd25, d83d dd25, 61 d800, 61 62 63]
base64url encode = [, -w, -_w, -_z9, -_z9_g]
base64url decode = [, fb, fbfc, fbfdfe, fbfdfeff, refused, fb, refused, refused, fb]
hex = [00, ff, 1234, ffffffff, 0080]
bits = [false, true, true, false, 1, 3, 70, -1, -1, -1, 1, 70]
byte sink = 5 4102030405
uuid = 7e2b002a-9f1c-4a7d-b2d4-5a4e47424c45
protocol error = ProtocolError(0x8A: x)
"""
    }
}
