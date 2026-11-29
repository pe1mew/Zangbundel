// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.payload

/**
 * Raw DEFLATE at the best compression level. The bytes may differ between platforms and zlib versions; every
 * inflater reads them all the same, and nothing hashes or signs the compressed form of a stream it did not make.
 */
internal expect fun deflateRaw(bytes: ByteArray): ByteArray

/**
 * Inflates a complete raw DEFLATE stream. Throws [PayloadException] when the output would exceed [maxOutput],
 * the stream is malformed or truncated, or bytes follow its end. Both platforms give the stream one zero byte
 * more than it has, because `java.util.zip.Inflater` may need it; so a stream that lacks only a final zero byte
 * is read alike everywhere.
 */
internal expect fun inflateRaw(compressed: ByteArray, maxOutput: Int): ByteArray
