// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.songformat

import nl.pe1mew.zangbundel.core.model.utf8Strict
import nl.pe1mew.zangbundel.core.model.utf8
import nl.pe1mew.zangbundel.core.model.hex2
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What the platform gives at the edges the corpus does not reach: normalisation, case folding, the regular
 * expressions the parsers use, UTF-8 in both directions, hashing and inflating. The expected values are what the
 * JVM gave when the module became multiplatform (architecture A-27); every platform must give the same, or two
 * phones would hash or match the same text differently.
 */
class PlatformEqualityTest {
    private fun hex(b: ByteArray) = b.joinToString("") { hex2(it) }
    private fun cp(s: String) = s.map { it.code.toString(16) }.joinToString(" ")
    private fun bytes(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }

    private fun observed(): List<String> {
        val out = mutableListOf<String>()
        fun p(what: String, v: Any?) { out += "$what = $v" }

        p("utf8 lone high surrogate", hex("a\uD800b".utf8()))
        p("utf8 lone low surrogate", hex("a\uDC00b".utf8()))
        p("utf8 reversed pair", hex("\uDC00\uD800".utf8()))
        p("utf8 pair", hex("\ud83d\udd25".utf8()))
        for ((n, b) in listOf(
            "overlong" to bytes(0xC0, 0x80), "surrogate" to bytes(0xED, 0xA0, 0x80), "truncated" to bytes(0xE2, 0x82),
            "beyond U+10FFFF" to bytes(0xF4, 0x90, 0x80, 0x80), "5-byte" to bytes(0xF8, 0x88, 0x80, 0x80, 0x80),
            "lone continuation" to bytes(0x80), "valid 4-byte" to bytes(0xF0, 0x9F, 0x94, 0xA5), "BOM" to bytes(0xEF, 0xBB, 0xBF, 0x41),
        )) p("strict decode $n", try { cp(utf8Strict(b)) } catch (e: CharacterCodingException) { "refused" })

        for (s in listOf("e\u0301", "\u00e9", "\u212b", "\u1e9b\u0323", "\ufb01", "\ud55c", "\u1112\u1161\u11ab", "q\u0307\u0323", "\u0344", "\u0958",
            "\ud834\udd5e", "\u2126", "A\u030a\u0328", "\u0627\u0655\u0654",
            // Characters with canonical mappings added in Unicode 14 to 16, where a platform's tables may lag.
            "\ud807\udf02\ud807\udf30", "\ud805\udf84\ud805\udfbb", "\ud81b\udd67\ud81b\udd67", "\ud801\uddd2\u030c"))
            p("normalise ${cp(s)}", "nfc " + cp(nfc(s)) + " | nfd " + cp(nfd(s)) + " | isNfc " + isNfc(s))

        for (s in listOf("\u039f\u0394\u039f\u03a3", "\u0130stanbul", "STRASSE \u1e9e", "\u01c5", "\u2167", "\u10a0", "\ud801\udc00", "\u212a", "\u00c5", "I"))
            p("lowercase ${cp(s)}", cp(s.lowercase()))

        p("regex Mn", cp("e\u0301a\u0308\u20dd".replace(Regex("\\p{Mn}+"), "")))
        p("regex whitespace", listOf(" ", "\t", "\n", "\r", "\u000b", "\u000c", "\u00a0", "\u2003", "\u0085", "\u2028", "\u3000").map { Regex("\\s").matches(it) })
        p("regex anchors", listOf(Regex("^[a-z]+$").matches("abc\n"), Regex("^[a-z]+$").containsMatchIn("abc\n"), Regex("^[0-9]{4}$").matches("\uff11\uff12\uff13\uff14")))
        p("regex ignore case", listOf("con", "CON.txt", "\u017f", "\u212a", "lpt1.x").map { Regex("^(CON|K|S|LPT[1-9])(\\..*)?$", RegexOption.IGNORE_CASE).matches(it) })
        p("regex setlist entry", Regex("^([^/\\s]+)/([^/\\s#]+)(?:\\s+#.*)?$").matchEntire("lib/song\u00a0x # c")?.groupValues?.map(::cp))
        p("regex split", "a \t b\u00a0c".split(Regex("\\s+")).map(::cp))
        p("regex classes", listOf("ab_C", "a-b", "\u00e9", "a1").map { Regex("[A-Za-z_]+").matches(it) })

        p("trim", cp(" \t\u00a0a\u2003\n".trim()))
        p("isBlank", listOf("", " ", "\u00a0", "\u2003", "\u200b").map { it.isBlank() })

        p("sha256 empty", hex(sha256(ByteArray(0))))
        p("sha256 abc", hex(sha256("abc".utf8())))
        p("crc32", listOf(crc32(ByteArray(0)), crc32("abc".utf8()), crc32(ByteArray(70000) { (it * 31).toByte() })))
        val deflated = bytes(0x4b, 0x4c, 0x4a, 0x4e, 0x4c, 0x4a, 0x06, 0x00) // raw DEFLATE of "abcabc"
        p("inflate exact", ByteArray(6).let { "${inflateRaw(deflated, it)} ${it.decodeToString()}" })
        p("inflate into less, more, none", listOf(5, 7, 0).map { inflateRaw(deflated, ByteArray(it)) })
        p("inflate truncated", inflateRaw(deflated.copyOf(4), ByteArray(6)))
        p("inflate garbage", inflateRaw(bytes(0x07, 0x55, 0x33), ByteArray(6)))
        p("inflate no input", listOf(inflateRaw(ByteArray(0), ByteArray(0)), inflateRaw(ByteArray(0), ByteArray(3))))
        p("inflate stored block", ByteArray(2).let { "${inflateRaw(bytes(0x01, 0x02, 0x00, 0xfd, 0xff, 0x68, 0x69), it)} ${it.decodeToString()}" })
        return out
    }

    @Test
    fun `every platform gives what the JVM gave`() {
        assertEquals(EXPECTED.trim().lines(), observed(), "platform $platformName")
    }

    private companion object {
        val EXPECTED = """
utf8 lone high surrogate = 613f62
utf8 lone low surrogate = 613f62
utf8 reversed pair = 3f3f
utf8 pair = f09f94a5
strict decode overlong = refused
strict decode surrogate = refused
strict decode truncated = refused
strict decode beyond U+10FFFF = refused
strict decode 5-byte = refused
strict decode lone continuation = refused
strict decode valid 4-byte = d83d dd25
strict decode BOM = feff 41
normalise 65 301 = nfc e9 | nfd 65 301 | isNfc false
normalise e9 = nfc e9 | nfd 65 301 | isNfc true
normalise 212b = nfc c5 | nfd 41 30a | isNfc false
normalise 1e9b 323 = nfc 1e9b 323 | nfd 17f 323 307 | isNfc true
normalise fb01 = nfc fb01 | nfd fb01 | isNfc true
normalise d55c = nfc d55c | nfd 1112 1161 11ab | isNfc true
normalise 1112 1161 11ab = nfc d55c | nfd 1112 1161 11ab | isNfc false
normalise 71 307 323 = nfc 71 323 307 | nfd 71 323 307 | isNfc false
normalise 344 = nfc 308 301 | nfd 308 301 | isNfc false
normalise 958 = nfc 915 93c | nfd 915 93c | isNfc false
normalise d834 dd5e = nfc d834 dd57 d834 dd65 | nfd d834 dd57 d834 dd65 | isNfc false
normalise 2126 = nfc 3a9 | nfd 3a9 | isNfc false
normalise 41 30a 328 = nfc 104 30a | nfd 41 328 30a | isNfc false
normalise 627 655 654 = nfc 625 654 | nfd 627 655 654 | isNfc false
normalise d807 df02 d807 df30 = nfc d807 df02 d807 df30 | nfd d807 df02 d807 df30 | isNfc true
normalise d805 df84 d805 dfbb = nfc d805 df84 d805 dfbb | nfd d805 df84 d805 dfbb | isNfc true
normalise d81b dd67 d81b dd67 = nfc d81b dd67 d81b dd67 | nfd d81b dd67 d81b dd67 | isNfc true
normalise d801 ddd2 30c = nfc d801 ddd2 30c | nfd d801 ddd2 30c | isNfc true
lowercase 39f 394 39f 3a3 = 3bf 3b4 3bf 3c2
lowercase 130 73 74 61 6e 62 75 6c = 69 307 73 74 61 6e 62 75 6c
lowercase 53 54 52 41 53 53 45 20 1e9e = 73 74 72 61 73 73 65 20 df
lowercase 1c5 = 1c6
lowercase 2167 = 2177
lowercase 10a0 = 2d00
lowercase d801 dc00 = d801 dc28
lowercase 212a = 6b
lowercase c5 = e5
lowercase 49 = 69
regex Mn = 65 61 20dd
regex whitespace = [true, true, true, true, true, true, false, false, false, false, false]
regex anchors = [false, true, false]
regex ignore case = [true, true, true, true, true]
regex setlist entry = [6c 69 62 2f 73 6f 6e 67 a0 78 20 23 20 63, 6c 69 62, 73 6f 6e 67 a0 78]
regex split = [61, 62 a0 63]
regex classes = [true, false, false, false]
trim = 61
isBlank = [true, true, true, true, false]
sha256 empty = e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855
sha256 abc = ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad
crc32 = [0, 891568578, 1124812942]
inflate exact = 6 abcabc
inflate into less, more, none = [-1, 6, -1]
inflate truncated = -2
inflate garbage = -3
inflate no input = [-2, -2]
inflate stored block = 2 hi
"""
    }
}
