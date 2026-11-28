// SPDX-License-Identifier: Apache-2.0
@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package nl.pe1mew.zangbundel.core.songformat

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import platform.CoreCrypto.CC_SHA256
import platform.CoreCrypto.CC_SHA256_DIGEST_LENGTH
import platform.Foundation.NSString
import platform.Foundation.decomposedStringWithCanonicalMapping
import platform.Foundation.precomposedStringWithCanonicalMapping
import platform.zlib.Z_BUF_ERROR
import platform.zlib.Z_NO_FLUSH
import platform.zlib.Z_OK
import platform.zlib.Z_STREAM_END
import platform.zlib.inflate
import platform.zlib.inflateEnd
import platform.zlib.inflateInit2
import platform.zlib.z_stream

@Suppress("CAST_NEVER_SUCCEEDS")
internal actual fun nfc(s: String): String = (s as NSString).precomposedStringWithCanonicalMapping

@Suppress("CAST_NEVER_SUCCEEDS")
internal actual fun nfd(s: String): String = (s as NSString).decomposedStringWithCanonicalMapping

internal actual fun isNfc(s: String): Boolean = nfc(s) == s

internal actual fun sha256(b: ByteArray): ByteArray {
    val out = UByteArray(CC_SHA256_DIGEST_LENGTH)
    out.usePinned { o ->
        if (b.isEmpty()) CC_SHA256(null, 0u, o.addressOf(0))
        else b.usePinned { i -> CC_SHA256(i.addressOf(0), b.size.convert(), o.addressOf(0)) }
    }
    return out.asByteArray()
}

internal actual fun crc32(b: ByteArray): Long {
    if (b.isEmpty()) return 0
    return b.usePinned { platform.zlib.crc32(0u, it.addressOf(0).reinterpret(), b.size.convert()).toLong() }
}

internal actual fun inflateRaw(data: ByteArray, out: ByteArray): Int = memScoped {
    // One byte more than declared, so a stream that goes on shows itself.
    val buffer = ByteArray(out.size + 1)
    val input = if (data.isEmpty()) ByteArray(1) else data
    val z = alloc<z_stream>()
    z.zalloc = null; z.zfree = null; z.opaque = null
    z.next_in = null; z.avail_in = 0u
    if (inflateInit2(z.ptr, -15) != Z_OK) return@memScoped INFLATE_BAD
    try {
        input.usePinned { i ->
            buffer.usePinned { o ->
                z.next_in = i.addressOf(0).reinterpret()
                z.avail_in = data.size.convert()
                z.next_out = o.addressOf(0).reinterpret()
                z.avail_out = buffer.size.convert()
                while (true) {
                    val before = z.total_out
                    val r = inflate(z.ptr, Z_NO_FLUSH)
                    val n = z.total_out.toInt()
                    if (n > out.size) return@memScoped INFLATE_BEYOND
                    if (r == Z_STREAM_END) {
                        buffer.copyInto(out, 0, 0, n)
                        return@memScoped n
                    }
                    if (r != Z_OK && r != Z_BUF_ERROR) return@memScoped if (r == platform.zlib.Z_NEED_DICT) INFLATE_TRUNCATED else INFLATE_BAD
                    if (z.total_out == before && z.avail_in == 0u) return@memScoped INFLATE_TRUNCATED
                    if (r == Z_BUF_ERROR && z.total_out == before) return@memScoped INFLATE_TRUNCATED
                }
                @Suppress("UNREACHABLE_CODE")
                INFLATE_BAD
            }
        }
    } finally {
        inflateEnd(z.ptr)
    }
}
