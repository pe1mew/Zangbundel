// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.songformat

import java.security.MessageDigest
import java.text.Normalizer
import java.util.zip.CRC32
import java.util.zip.DataFormatException
import java.util.zip.Inflater

internal actual fun nfc(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFC)
internal actual fun nfd(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFD)
internal actual fun isNfc(s: String): Boolean = Normalizer.isNormalized(s, Normalizer.Form.NFC)
internal actual fun sha256(b: ByteArray): ByteArray = MessageDigest.getInstance("SHA-256").digest(b)
internal actual fun crc32(b: ByteArray): Long = CRC32().apply { update(b) }.value

// The loop ZipReader had before the module became multiplatform, unchanged.
internal actual fun inflateRaw(data: ByteArray, out: ByteArray): Int {
    val inflater = Inflater(true)
    try {
        inflater.setInput(data)
        var n = 0
        while (!inflater.finished()) {
            if (n == out.size) {
                val probe = ByteArray(1)
                if (inflater.inflate(probe) > 0) return INFLATE_BEYOND
                if (!inflater.finished()) return INFLATE_TRUNCATED
                break
            }
            val got = inflater.inflate(out, n, out.size - n)
            if (got == 0 && (inflater.needsInput() || inflater.needsDictionary())) return INFLATE_TRUNCATED
            n += got
        }
        return n
    } catch (e: DataFormatException) {
        return INFLATE_BAD
    } finally {
        inflater.end()
    }
}
