// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.frame

/**
 * A growing set of small non-negative integers, in place of `java.util.BitSet` (architecture A-27): just the
 * calls the reassembler makes, with the same answers. `DifferentialTest` holds it against `BitSet`.
 */
internal class Bits(size: Int = 64) {
    private var bits = BooleanArray(maxOf(size, 0))

    fun set(index: Int) {
        if (index < 0) throw IndexOutOfBoundsException("bit $index")
        if (index >= bits.size) bits = bits.copyOf(maxOf(bits.size * 2, index + 1))
        bits[index] = true
    }

    operator fun get(index: Int): Boolean {
        if (index < 0) throw IndexOutOfBoundsException("bit $index")
        return index < bits.size && bits[index]
    }

    /** The first set bit at or after [from], or -1. */
    fun nextSetBit(from: Int): Int {
        if (from < 0) throw IndexOutOfBoundsException("bit $from")
        for (i in from until bits.size) if (bits[i]) return i
        return -1
    }

    /** The last set bit at or before [from], or -1; [from] may be -1. */
    fun previousSetBit(from: Int): Int {
        if (from < -1) throw IndexOutOfBoundsException("bit $from")
        for (i in minOf(from, bits.size - 1) downTo 0) if (bits[i]) return i
        return -1
    }
}
