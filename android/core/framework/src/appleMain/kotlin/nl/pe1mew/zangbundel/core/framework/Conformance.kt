// SPDX-License-Identifier: Apache-2.0
@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlin.experimental.ExperimentalNativeApi::class)

package nl.pe1mew.zangbundel.core.framework

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import nl.pe1mew.zangbundel.core.songformat.CorpusCheck
import platform.CoreCrypto.CC_SHA256
import platform.CoreCrypto.CC_SHA256_DIGEST_LENGTH
import platform.posix.SEEK_END
import platform.posix.SEEK_SET
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fread
import platform.posix.fseek
import platform.posix.ftell

/** One folder of the conformance corpus as the app shows it. */
class ConformanceResult(val folder: String, val vectors: Int, val failures: List<String>)

/**
 * Runs the conformance corpus (test plan 3.2) through the shared core on the phone it is called on. [run] reads
 * the corpus from the folder given, which the development build of the iOS app carries in its bundle. Nothing
 * is thrown to Swift: a folder that cannot be read or a parser that throws becomes a failure of that folder.
 */
object Conformance {
    val platform: String = kotlin.native.Platform.osFamily.name + "/" + kotlin.native.Platform.cpuArchitecture.name

    fun run(corpusFolder: String): List<ConformanceResult> {
        val check = CorpusCheck({ name -> readFile("$corpusFolder/$name") }, ::sha256)
        val folders: List<Pair<String, () -> CorpusCheck.Outcome>> = listOf(
            "songs" to check::songs, "libraries" to check::libraries, "archives" to check::archives,
            "setlists" to check::setlists, "packages" to check::packages,
        )
        return folders.map { (folder, run) ->
            try {
                run().let { ConformanceResult(it.folder, it.vectors, it.failures) }
            } catch (e: Throwable) {
                ConformanceResult(folder, 0, listOf("stopped: " + (e.message ?: e.toString())))
            }
        }
    }

    private fun readFile(path: String): ByteArray {
        val f = fopen(path, "rb") ?: error("missing $path")
        try {
            fseek(f, 0, SEEK_END)
            val size = ftell(f).toInt()
            fseek(f, 0, SEEK_SET)
            val out = ByteArray(size)
            if (size > 0) out.usePinned { fread(it.addressOf(0), 1u, size.convert(), f) }
            return out
        } finally {
            fclose(f)
        }
    }

    private fun sha256(data: ByteArray): ByteArray {
        val out = UByteArray(CC_SHA256_DIGEST_LENGTH)
        out.usePinned { o ->
            if (data.isEmpty()) CC_SHA256(null, 0u, o.addressOf(0))
            else data.usePinned { d -> CC_SHA256(d.addressOf(0), data.size.convert(), o.addressOf(0)) }
        }
        return out.asByteArray()
    }
}
