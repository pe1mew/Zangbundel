// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol

import nl.pe1mew.zangbundel.platform.apple.AppleCrypto

// What the engine tests of `src/engineTest` take from the platform, natively.

/** The crypto the iPhone app uses (architecture A-31). */
fun testCrypto(): Crypto = AppleCrypto()

/**
 * A song file for a test. A native test has no resources to read the conformance corpus from, and the engines
 * carry a song as bytes without reading it, so this is a song written here: the same for a name every time,
 * different for different names, and of a size that takes more than one frame.
 */
fun testSongFile(name: String): ByteArray = buildString {
    append("{title: Proeflied ").append(name).append("}\n")
    for (verse in 1..4) {
        append("\n{start_of_verse}\n")
        for (line in 1..4) append("Regel ").append(line).append(" van couplet ").append(verse).append(" van ").append(name).append('\n')
        append("{end_of_verse}\n")
    }
}.encodeToByteArray()
