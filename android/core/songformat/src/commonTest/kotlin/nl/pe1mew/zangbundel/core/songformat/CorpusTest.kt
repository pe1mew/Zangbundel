// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.songformat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Reads `conformance/<name>` of the corpus: the classpath on the JVM, the file system natively. */
expect fun corpus(name: String): ByteArray
expect val platformName: String

/**
 * The conformance corpus (test plan 3.2) through common code, so the same vectors run on the JVM, on macOS and in
 * the iOS simulator and must give the same verdicts, codes, hashes and line lists on each (architecture A-27).
 * The JVM tests beside it check more per vector; this one is what proves the platforms equal. The check itself is
 * `CorpusCheck` in `src/corpusCheck`, which the iOS app runs too (architecture A-29).
 */
class CorpusTest {
    private val check = CorpusCheck(::corpus, ::sha256)

    private fun passes(o: CorpusCheck.Outcome, atLeast: Int = 10) {
        assertTrue(o.vectors >= atLeast, "${o.folder}: only ${o.vectors} vectors")
        assertTrue(o.failures.isEmpty(), "$platformName ${o.folder}:\n" + o.failures.joinToString("\n"))
    }

    @Test fun songs() = passes(check.songs())
    @Test fun libraries() = passes(check.libraries())
    @Test fun archives() = passes(check.archives())
    @Test fun setlists() = passes(check.setlists())

    /** The vectors that expect the signature itself to be refused (SIG-03) are left to `PackageTest` on the JVM. */
    @Test fun packages() = passes(check.packages(), atLeast = 40)

    @Test
    fun `all runs the five folders`() {
        assertEquals(listOf("songs", "libraries", "archives", "setlists", "packages"), check.all().map { it.folder })
    }
}
