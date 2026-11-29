// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.model

/*
 * What Java used to give the core and common Kotlin does not, written out once so that every platform reads and
 * writes the same bytes the same way (architecture A-27). `DifferentialTest` in core/songformat and core/protocol
 * holds each function against the Java call it replaced. Nothing here knows about songs or the protocol.
 */

/** Strict UTF-8: throws [CharacterCodingException] on any malformed sequence. */
fun utf8Strict(bytes: ByteArray): String = bytes.decodeToString(throwOnInvalidSequence = true)

/**
 * UTF-8 as `String.getBytes(UTF_8)` gives it: a surrogate without its pair becomes `?`. Text decoded with
 * [utf8Strict] holds none, but a JSON escape or a typed name can, and the platforms' own encoders disagree on it
 * (`?` on the JVM, U+FFFD natively).
 */
fun String.utf8(): ByteArray {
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

/** Two lower-case hex digits, as `"%02x".format(b)`. */
fun hex2(b: Byte): String = (b.toInt() and 0xFF).toString(16).padStart(2, '0')

/** Lower-case hex of every byte. */
fun ByteArray.toHexString2(): String = joinToString("") { hex2(it) }

/** As `"%0<width>x".format(value)`: lower-case hex of the 32 bits, zero-padded to [width]. */
fun hex(value: Int, width: Int): String = (value.toLong() and 0xFFFFFFFFL).toString(16).padStart(width, '0')

/** As `String.codePointCount`: a surrogate pair counts once, a lone surrogate once. */
fun codePoints(s: String): Int {
    var n = 0
    var i = 0
    while (i < s.length) {
        if (s[i].isHighSurrogate() && i + 1 < s.length && s[i + 1].isLowSurrogate()) i++
        i++; n++
    }
    return n
}

/** As `String.offsetByCodePoints(0, n)`: the index after the first [n] code points. */
fun offsetOfCodePoint(s: String, n: Int): Int {
    var i = 0
    repeat(n) {
        if (i >= s.length) throw IndexOutOfBoundsException()
        if (s[i].isHighSurrogate() && i + 1 < s.length && s[i + 1].isLowSurrogate()) i++
        i++
    }
    return i
}

private const val B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
private const val B64_URL = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

/**
 * Standard base64 as `java.util.Base64.getDecoder()` reads it: padding may be left out but must be right when
 * present, the unused bits of the last character are ignored, anything else throws [IllegalArgumentException].
 * The standard library's decoder is not used: it refuses non-zero unused bits, which Java accepts.
 */
fun base64Decode(s: String): ByteArray = decode64(s, B64)

/** URL-safe base64 as `java.util.Base64.getUrlDecoder()` reads it; the same rules as [base64Decode]. */
fun base64UrlDecode(s: String): ByteArray = decode64(s, B64_URL)

/** URL-safe base64 without padding, as `java.util.Base64.getUrlEncoder().withoutPadding()` writes it. */
fun base64UrlEncode(bytes: ByteArray): String {
    val sb = StringBuilder((bytes.size * 4 + 2) / 3)
    var acc = 0
    var bits = 0
    for (b in bytes) {
        acc = (acc shl 8) or (b.toInt() and 0xFF)
        bits += 8
        while (bits >= 6) { bits -= 6; sb.append(B64_URL[(acc shr bits) and 63]) }
    }
    if (bits > 0) sb.append(B64_URL[(acc shl (6 - bits)) and 63])
    return sb.toString()
}

private fun decode64(s: String, alphabet: String): ByteArray {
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
        val v = alphabet.indexOf(s[i])
        require(v >= 0) { "base64 character" }
        acc = (acc shl 6) or v
        bits += 6
        if (bits >= 8) { bits -= 8; out[o++] = (acc shr bits).toByte() }
    }
    return out
}

/** A growing byte buffer, in place of `java.io.ByteArrayOutputStream`. */
class ByteSink(capacity: Int = 32) {
    private var buffer = ByteArray(maxOf(capacity, 16))
    private var count = 0

    fun size(): Int = count

    /** Appends the low 8 bits of [b]. */
    fun write(b: Int) {
        ensure(1)
        buffer[count++] = b.toByte()
    }

    fun write(bytes: ByteArray) = write(bytes, 0, bytes.size)

    fun write(bytes: ByteArray, offset: Int, length: Int) {
        if (offset < 0 || length < 0 || offset > bytes.size - length) throw IndexOutOfBoundsException()
        ensure(length)
        bytes.copyInto(buffer, count, offset, offset + length)
        count += length
    }

    fun toByteArray(): ByteArray = buffer.copyOf(count)

    private fun ensure(more: Int) {
        if (count + more > buffer.size) buffer = buffer.copyOf(maxOf(buffer.size * 2, count + more))
    }
}
