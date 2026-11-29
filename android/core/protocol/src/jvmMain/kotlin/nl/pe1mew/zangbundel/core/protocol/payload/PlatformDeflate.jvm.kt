// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.payload

import java.io.ByteArrayOutputStream
import java.util.zip.DataFormatException
import java.util.zip.Deflater
import java.util.zip.Inflater

// Both bodies are the ones `Deflate` had before the module became multiplatform, unchanged.

internal actual fun deflateRaw(bytes: ByteArray): ByteArray {
    val deflater = Deflater(Deflater.BEST_COMPRESSION, true)
    try {
        deflater.setInput(bytes)
        deflater.finish()
        val out = ByteArrayOutputStream(bytes.size / 2 + 16)
        val buffer = ByteArray(4096)
        while (!deflater.finished()) out.write(buffer, 0, deflater.deflate(buffer))
        return out.toByteArray()
    } finally {
        deflater.end()
    }
}

internal actual fun inflateRaw(compressed: ByteArray, maxOutput: Int): ByteArray {
    val inflater = Inflater(true)
    try {
        // With nowrap the inflater may need one byte past the stream (java.util.zip.Inflater).
        inflater.setInput(compressed.copyOf(compressed.size + 1))
        val out = ByteArrayOutputStream(minOf(maxOutput, compressed.size * 4 + 64))
        val buffer = ByteArray(4096)
        while (!inflater.finished()) {
            val room = maxOutput - out.size()
            // Ask for one byte more than the room left, so an overrun is seen without holding it.
            val n = inflater.inflate(buffer, 0, minOf(buffer.size, room + 1))
            if (n > room) throw PayloadException("inflated document exceeds $maxOutput bytes")
            out.write(buffer, 0, n)
            if (n == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                throw PayloadException("truncated or unsupported DEFLATE stream")
            }
        }
        if (inflater.remaining > 1) throw PayloadException("${inflater.remaining - 1} bytes after the DEFLATE stream")
        return out.toByteArray()
    } catch (e: DataFormatException) {
        throw PayloadException("malformed DEFLATE stream")
    } finally {
        inflater.end()
    }
}
