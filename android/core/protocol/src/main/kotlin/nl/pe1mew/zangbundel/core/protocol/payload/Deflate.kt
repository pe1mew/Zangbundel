// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.payload


/**
 * Raw DEFLATE (RFC 1951, no zlib or gzip wrapper) for documents 3–7 (ble-protocol 7.3), with an
 * output cap on inflation (architecture section 7, NFR-SEC-04): a stream that would expand past the
 * cap is refused while inflating, before the excess is held in memory.
 */
object Deflate {
    /** `enc` values of the state manifest (9.4). */
    const val ENC_RAW = 0
    const val ENC_DEFLATE = 1

    /** 7.3: compress only when that saves at least 10 %. */
    private const val MIN_SAVING_PERCENT = 10

    fun compress(bytes: ByteArray): ByteArray = deflateRaw(bytes)

    /**
     * The framed form of a document and its `enc`: DEFLATE when it saves at least 10 %, raw otherwise.
     */
    fun frame(document: ByteArray): Pair<Int, ByteArray> {
        val compressed = compress(document)
        return if (compressed.size.toLong() * 100 <= document.size.toLong() * (100 - MIN_SAVING_PERCENT)) ENC_DEFLATE to compressed
        else ENC_RAW to document
    }

    /** Inverse of [frame]: the document bytes, inflating with [maxOutput] as the cap. */
    fun unframe(enc: Int, framed: ByteArray, maxOutput: Int): ByteArray = when (enc) {
        ENC_RAW -> framed.also { if (it.size > maxOutput) throw PayloadException("document of ${it.size} bytes exceeds $maxOutput") }
        ENC_DEFLATE -> inflate(framed, maxOutput)
        else -> throw PayloadException("unknown enc $enc")
    }

    /**
     * Inflates a complete raw DEFLATE stream. Throws [PayloadException] when the output would exceed
     * [maxOutput], the stream is malformed or truncated, or bytes follow its end.
     */
    fun inflate(compressed: ByteArray, maxOutput: Int): ByteArray = inflateRaw(compressed, maxOutput)
}
