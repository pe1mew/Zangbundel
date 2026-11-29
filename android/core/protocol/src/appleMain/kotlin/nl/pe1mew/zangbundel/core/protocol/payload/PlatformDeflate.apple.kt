// SPDX-License-Identifier: Apache-2.0
@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package nl.pe1mew.zangbundel.core.protocol.payload

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import nl.pe1mew.zangbundel.core.model.ByteSink
import platform.zlib.Z_BEST_COMPRESSION
import platform.zlib.Z_BUF_ERROR
import platform.zlib.Z_DEFAULT_STRATEGY
import platform.zlib.Z_DEFLATED
import platform.zlib.Z_FINISH
import platform.zlib.Z_NO_FLUSH
import platform.zlib.Z_OK
import platform.zlib.Z_STREAM_END
import platform.zlib.deflate
import platform.zlib.deflateEnd
import platform.zlib.deflateInit2
import platform.zlib.inflate
import platform.zlib.inflateEnd
import platform.zlib.inflateInit2
import platform.zlib.z_stream

private const val RAW = -15      // window bits, negative: no zlib or gzip wrapper
private const val MEM_LEVEL = 8  // zlib's default, as java.util.zip.Deflater uses
private const val CHUNK = 4096

internal actual fun deflateRaw(bytes: ByteArray): ByteArray = memScoped {
    val z = alloc<z_stream>()
    z.zalloc = null; z.zfree = null; z.opaque = null
    if (deflateInit2(z.ptr, Z_BEST_COMPRESSION, Z_DEFLATED, RAW, MEM_LEVEL, Z_DEFAULT_STRATEGY) != Z_OK) error("deflateInit2")
    try {
        val input = if (bytes.isEmpty()) ByteArray(1) else bytes
        val out = ByteSink(bytes.size / 2 + 16)
        val buffer = ByteArray(CHUNK)
        input.usePinned { i ->
            buffer.usePinned { o ->
                z.next_in = i.addressOf(0).reinterpret()
                z.avail_in = bytes.size.convert()
                while (true) {
                    z.next_out = o.addressOf(0).reinterpret()
                    z.avail_out = CHUNK.convert()
                    val r = deflate(z.ptr, Z_FINISH)
                    out.write(buffer, 0, CHUNK - z.avail_out.toInt())
                    if (r == Z_STREAM_END) break
                    if (r != Z_OK && r != Z_BUF_ERROR) error("deflate $r")
                }
            }
        }
        out.toByteArray()
    } finally {
        deflateEnd(z.ptr)
    }
}

internal actual fun inflateRaw(compressed: ByteArray, maxOutput: Int): ByteArray = memScoped {
    val z = alloc<z_stream>()
    z.zalloc = null; z.zfree = null; z.opaque = null
    z.next_in = null; z.avail_in = 0u
    if (inflateInit2(z.ptr, RAW) != Z_OK) throw PayloadException("malformed DEFLATE stream")
    try {
        // One zero byte more than the stream has, as the JVM side gives java.util.zip.Inflater.
        val input = compressed.copyOf(compressed.size + 1)
        val out = ByteSink(minOf(maxOutput, compressed.size * 4 + 64))
        val buffer = ByteArray(CHUNK)
        input.usePinned { i ->
            buffer.usePinned { o ->
                z.next_in = i.addressOf(0).reinterpret()
                z.avail_in = input.size.convert()
                while (true) {
                    val room = maxOutput - out.size()
                    // One byte more than the room left, so an overrun is seen without holding it.
                    val ask = minOf(CHUNK, room + 1)
                    z.next_out = o.addressOf(0).reinterpret()
                    z.avail_out = ask.convert()
                    val r = inflate(z.ptr, Z_NO_FLUSH)
                    if (r != Z_OK && r != Z_STREAM_END && r != Z_BUF_ERROR) {
                        throw PayloadException(if (r == platform.zlib.Z_NEED_DICT) "truncated or unsupported DEFLATE stream" else "malformed DEFLATE stream")
                    }
                    val n = ask - z.avail_out.toInt()
                    if (n > room) throw PayloadException("inflated document exceeds $maxOutput bytes")
                    out.write(buffer, 0, n)
                    if (r == Z_STREAM_END) break
                    if (n == 0 && z.avail_in == 0u) throw PayloadException("truncated or unsupported DEFLATE stream")
                    if (n == 0 && r == Z_BUF_ERROR) throw PayloadException("truncated or unsupported DEFLATE stream")
                }
            }
        }
        val remaining = z.avail_in.toInt()
        if (remaining > 1) throw PayloadException("${remaining - 1} bytes after the DEFLATE stream")
        out.toByteArray()
    } finally {
        inflateEnd(z.ptr)
    }
}
