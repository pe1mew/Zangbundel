// SPDX-License-Identifier: Apache-2.0
@file:OptIn(ExperimentalUnsignedTypes::class, kotlinx.cinterop.ExperimentalForeignApi::class)

package nl.pe1mew.zangbundel.platform.apple

import com.ionspin.kotlin.crypto.LibsodiumInitializer
import com.ionspin.kotlin.crypto.box.Box
import com.ionspin.kotlin.crypto.signature.Signature
import com.ionspin.kotlin.crypto.util.LibsodiumRandom
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import nl.pe1mew.zangbundel.core.protocol.Crypto
import platform.CoreCrypto.CC_SHA256
import platform.CoreCrypto.CC_SHA256_DIGEST_LENGTH

/**
 * The protocol's Crypto interface on libsodium for Apple platforms (architecture A-31, ble-protocol 8.4): the
 * same C library the Android app uses through lazysodium, so a signature or a sealed box means the same on
 * both. SHA-256 is CommonCrypto's, as in `core/songformat`.
 */
class AppleCrypto : Crypto {
    init {
        if (!LibsodiumInitializer.isInitialized()) LibsodiumInitializer.initializeWithCallback { }
    }

    override fun generateSigningKeyPair(): Crypto.SigningKeyPair =
        Signature.keypair().let { Crypto.SigningKeyPair(it.publicKey.asByteArray(), it.secretKey.asByteArray()) }

    override fun sign(message: ByteArray, secretKey: ByteArray): ByteArray =
        Signature.detached(message.asUByteArray(), secretKey.asUByteArray()).asByteArray()

    override fun verify(message: ByteArray, signature: ByteArray, publicKey: ByteArray): Boolean {
        if (signature.size != Crypto.SIGNATURE_BYTES || publicKey.size != Crypto.SIGN_PUBLIC_KEY_BYTES) return false
        return try {
            Signature.verifyDetached(signature.asUByteArray(), message.asUByteArray(), publicKey.asUByteArray())
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun generateBoxKeyPair(): Crypto.BoxKeyPair =
        Box.keypair().let { Crypto.BoxKeyPair(it.publicKey.asByteArray(), it.secretKey.asByteArray()) }

    override fun seal(plaintext: ByteArray, recipientPublicKey: ByteArray): ByteArray =
        Box.seal(plaintext.asUByteArray(), recipientPublicKey.asUByteArray()).asByteArray()

    override fun open(sealed: ByteArray, keyPair: Crypto.BoxKeyPair): ByteArray? {
        if (sealed.size < Crypto.SEAL_OVERHEAD_BYTES) return null
        return try {
            Box.sealOpen(sealed.asUByteArray(), keyPair.publicKey.asUByteArray(), keyPair.secretKey.asUByteArray()).asByteArray()
        } catch (e: Exception) {
            null
        }
    }

    override fun sha256(data: ByteArray): ByteArray {
        val out = UByteArray(CC_SHA256_DIGEST_LENGTH)
        out.usePinned { o ->
            if (data.isEmpty()) CC_SHA256(null, 0u, o.addressOf(0))
            else data.usePinned { d -> CC_SHA256(d.addressOf(0), data.size.convert(), o.addressOf(0)) }
        }
        return out.asByteArray()
    }

    override fun randomBytes(count: Int): ByteArray = if (count == 0) ByteArray(0) else LibsodiumRandom.buf(count).asByteArray()
}
