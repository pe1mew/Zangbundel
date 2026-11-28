// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.songformat

/*
 * The platform seam of core/songformat (architecture A-27). The module is common Kotlin; what the platform
 * must supply is declared here and given in src/jvmMain (Java) and src/appleMain (Foundation, CommonCrypto, zlib).
 * Everything else that Java used to give is written out below, so it reads the same bytes the same way on every
 * platform; `DifferentialTest` holds each against the Java call it replaces.
 */

/** Unicode normalisation form C (song-format 8.1). */
internal expect fun nfc(s: String): String

/** Unicode normalisation form D. */
internal expect fun nfd(s: String): String

internal expect fun isNfc(s: String): Boolean

internal expect fun sha256(b: ByteArray): ByteArray

/** CRC-32 as ZIP uses it, as an unsigned value. */
internal expect fun crc32(b: ByteArray): Long

internal const val INFLATE_BEYOND = -1
internal const val INFLATE_TRUNCATED = -2
internal const val INFLATE_BAD = -3

/**
 * Inflates a raw DEFLATE stream into [out], never beyond it. Returns the number of bytes written, or
 * [INFLATE_BEYOND] when the stream goes on after [out] is full, [INFLATE_TRUNCATED] when it ends early,
 * [INFLATE_BAD] when it is not DEFLATE. The content of [out] is unspecified unless the count equals its size.
 */
internal expect fun inflateRaw(data: ByteArray, out: ByteArray): Int

/** Strict UTF-8: throws [CharacterCodingException] on any malformed sequence. */
internal fun utf8Strict(bytes: ByteArray): String = bytes.decodeToString(throwOnInvalidSequence = true)

/**
 * UTF-8 as `String.getBytes(UTF_8)` gives it: a surrogate without its pair becomes `?`. Text decoded with
 * [utf8Strict] holds none, but a JSON `\ud800` escape does, and the platforms' own encoders disagree on it
 * (`?` on the JVM, U+FFFD natively).
 */
internal fun String.utf8(): ByteArray {
    var lone = false
    var i = 0
    while (i < length) {
        val c = this[i]
        if (c.isHighSurrogate() && i + 1 < length && this[i + 1].isLowSurrogate()) i++
        else if (c.isSurrogate()) { lone = true; break }
        i++
    }
    if (!lone) return encodeToByteArray()
    val fixed = StringBuilder(length)
    i = 0
    while (i < length) {
        val c = this[i]
        if (c.isHighSurrogate() && i + 1 < length && this[i + 1].isLowSurrogate()) { fixed.append(c).append(this[i + 1]); i++ }
        else if (c.isSurrogate()) fixed.append('?')
        else fixed.append(c)
        i++
    }
    return fixed.toString().encodeToByteArray()
}

internal fun hex2(b: Byte): String = (b.toInt() and 0xFF).toString(16).padStart(2, '0')

/** As `String.codePointCount`: a surrogate pair counts once, a lone surrogate once. */
internal fun codePoints(s: String): Int {
    var n = 0
    var i = 0
    while (i < s.length) {
        if (s[i].isHighSurrogate() && i + 1 < s.length && s[i + 1].isLowSurrogate()) i++
        i++; n++
    }
    return n
}

/** As `String.offsetByCodePoints(0, n)`: the index after the first [n] code points. */
internal fun offsetOfCodePoint(s: String, n: Int): Int {
    var i = 0
    repeat(n) {
        if (i >= s.length) throw IndexOutOfBoundsException()
        if (s[i].isHighSurrogate() && i + 1 < s.length && s[i + 1].isLowSurrogate()) i++
        i++
    }
    return i
}

private const val B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

/**
 * Standard base64 as `java.util.Base64.getDecoder()` reads it: padding may be left out but must be right when
 * present, the unused bits of the last character are ignored, anything else throws [IllegalArgumentException].
 * The standard library's decoder is not used: it refuses non-zero unused bits, which Java accepts.
 */
internal fun base64Decode(s: String): ByteArray {
    var end = s.length
    var pad = 0
    while (end > 0 && s[end - 1] == '=' && pad < 2) { end--; pad++ }
    val rest = end % 4
    require(rest != 1) { "base64 length" }
    if (pad > 0) require(rest + pad == 4) { "base64 padding" }
    val out = ByteArray(end / 4 * 3 + if (rest == 0) 0 else rest - 1)
    var o = 0
    var acc = 0
    var bits = 0
    for (i in 0 until end) {
        val v = B64.indexOf(s[i])
        require(v >= 0) { "base64 character" }
        acc = (acc shl 6) or v
        bits += 6
        if (bits >= 8) { bits -= 8; out[o++] = (acc shr bits).toByte() }
    }
    return out
}
