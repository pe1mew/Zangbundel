// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol

import nl.pe1mew.zangbundel.core.testing.JvmSodiumCrypto

// What the engine tests of `src/engineTest` take from the platform, on the JVM.

/** libsodium through lazysodium. */
fun testCrypto(): Crypto = JvmSodiumCrypto()

/** A song of the conformance corpus, as its file. */
fun testSongFile(name: String): ByteArray =
    object {}.javaClass.classLoader.getResourceAsStream("conformance/songs/$name.cho")!!.use { it.readBytes() }
