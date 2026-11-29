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
