// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.platform.apple

import nl.pe1mew.zangbundel.core.protocol.Crypto
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * [AppleCrypto] against fixed values: RFC 8032's second Ed25519 test, and a signature, a sealed box and a
 * hash made by the Android side's binding (lazysodium on the JVM, `JvmSodiumCrypto`) with keys made for this
 * test and used nowhere else. An iPhone and an Android phone must agree on every one (assessment SP-48).
 */
class AppleCryptoTest {
    private val crypto = AppleCrypto()
    private fun hex(s: String) = ByteArray(s.length / 2) { s.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    private val message = "Het vuur brandt".encodeToByteArray()

    // RFC 8032 section 7.1, test 2. libsodium's secret key is the seed followed by the public key.
    private val rfcSeed = "4ccd089b28ff96da9db6c346ec114e0f5b8a319f35aba624da8cf6ed4fb8a6fb"
    private val rfcPublic = "3d4017c3e843895a92b70aa74d1b7ebc9c982ccf2ec4968cc0cd55f12af4660c"
    private val rfcSignature = "92a009a9f0d4cab8720e820b5f642540a2b27b5416503f8fb3762223ebdb69da" +
        "085ac1e43e15996e458f3613d0f11d8c387b2eaeb4302aeeb00d291612bb0c00"

    // Made by JvmSodiumCrypto on 2026-11-29; test keys.
    private val boxPublic = hex("fd1c4ff9edfe5cdb5b2f9dd668d0c655eb8aa2bf8ce979ff260e5e6884275c0b")
    private val boxSecret = hex("5cd12e55ed08a4e43a880bbbbcd4483b1b5c6bad16cb58bd44d6883382af278a")
    private val sealedByJvm = hex("e27cd9bf6dc64e1d499a42999f24b55bd322d12ffd25917620dc33e45759ab4816a393d9c2fd1824b1c2acb95459f0da782eaf3a68d8ca4c90eb815423f1c4")
    private val signPublic = hex("315c62f265bb6d3da833025ec8891ce860f6af6f036ee9b0a785a4c6009bb837")
    private val signedByJvm = hex("84fc77cb5ecd2fd74947fb4cf47ef10524a4fdf83144a167b76f2abe3600c5e0e07f959e3e8c19e910f789ffbd177b99e5979fcafad502b4e09d4c7ce971c202")

    @Test
    fun `signing gives the signature of RFC 8032 and verifies it`() {
        val signature = crypto.sign(hex("72"), hex(rfcSeed + rfcPublic))
        assertContentEquals(hex(rfcSignature), signature)
        assertTrue(crypto.verify(hex("72"), signature, hex(rfcPublic)))
    }

    @Test
    fun `a signature made on the JVM verifies and a changed one does not`() {
        assertTrue(crypto.verify(message, signedByJvm, signPublic))
        assertFalse(crypto.verify(message + 0, signedByJvm, signPublic))
        assertFalse(crypto.verify(message, signedByJvm.copyOf().also { it[5] = (it[5] + 1).toByte() }, signPublic))
        assertFalse(crypto.verify(message, signedByJvm, hex(rfcPublic)))
    }

    @Test
    fun `wrong sizes are refused without throwing`() {
        assertFalse(crypto.verify(message, signedByJvm.copyOf(63), signPublic))
        assertFalse(crypto.verify(message, signedByJvm, signPublic.copyOf(31)))
        assertFalse(crypto.verify(message, ByteArray(0), ByteArray(0)))
        assertNull(crypto.open(ByteArray(47), Crypto.BoxKeyPair(boxPublic, boxSecret)))
        assertNull(crypto.open(ByteArray(0), Crypto.BoxKeyPair(boxPublic, boxSecret)))
    }

    @Test
    fun `a box sealed on the JVM opens and a changed one does not`() {
        val pair = Crypto.BoxKeyPair(boxPublic, boxSecret)
        assertEquals(message.size + Crypto.SEAL_OVERHEAD_BYTES, sealedByJvm.size)
        assertContentEquals(message, crypto.open(sealedByJvm, pair))
        assertNull(crypto.open(sealedByJvm.copyOf().also { it[40] = (it[40] + 1).toByte() }, pair))
        assertNull(crypto.open(sealedByJvm, crypto.generateBoxKeyPair()))
    }

    @Test
    fun `what is sealed here opens here - the empty message too`() {
        val pair = crypto.generateBoxKeyPair()
        assertEquals(Crypto.BOX_PUBLIC_KEY_BYTES, pair.publicKey.size)
        assertEquals(Crypto.BOX_SECRET_KEY_BYTES, pair.secretKey.size)
        for (plain in listOf(ByteArray(0), message, ByteArray(700) { it.toByte() })) {
            val sealed = crypto.seal(plain, pair.publicKey)
            assertEquals(plain.size + Crypto.SEAL_OVERHEAD_BYTES, sealed.size)
            assertContentEquals(plain, crypto.open(sealed, pair))
        }
        // A sealed box is made with a fresh key each time.
        assertFalse(crypto.seal(message, pair.publicKey).contentEquals(crypto.seal(message, pair.publicKey)))
    }

    @Test
    fun `key pairs sign and verify and have the sizes the protocol counts on`() {
        val pair = crypto.generateSigningKeyPair()
        assertEquals(Crypto.SIGN_PUBLIC_KEY_BYTES, pair.publicKey.size)
        assertEquals(Crypto.SIGN_SECRET_KEY_BYTES, pair.secretKey.size)
        val signature = crypto.sign(message, pair.secretKey)
        assertEquals(Crypto.SIGNATURE_BYTES, signature.size)
        assertTrue(crypto.verify(message, signature, pair.publicKey))
    }

    @Test
    fun `sha256 and random bytes`() {
        assertContentEquals(hex("10305a4eb3d3997fe41acd4b0c7935416ca25cba067c731287d12d8f1cf1655c"), crypto.sha256(message))
        assertContentEquals(hex("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"), crypto.sha256(ByteArray(0)))
        assertEquals(0, crypto.randomBytes(0).size)
        assertEquals(16, crypto.randomBytes(16).size)
        assertFalse(crypto.randomBytes(16).contentEquals(crypto.randomBytes(16)))
    }
}
