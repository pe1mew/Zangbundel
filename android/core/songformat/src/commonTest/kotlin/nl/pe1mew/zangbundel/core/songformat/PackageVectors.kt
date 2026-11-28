// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.songformat

/** What `PackageTest` (JVM) and `CorpusTest` (every platform) both need to know about the package vectors. */
object PackageVectors {
    /**
     * The vectors where the app and the shared test libraries still disagree; `PackageTest` explains the list
     * and fails when it is not the true set of differences.
     */
    val knownAppDifferences = setOf(
        // Proposal section 3.1: the ZIP reader refuses before the format is known, with its A-code.
        "zip-truncated", "zip-ratio", "path-traversal", "symlink", "entry-encrypted", "names-case",
        // 3.2: two top-level folders are not a package (APP-02), so A001, not PKG-05.
        "two-top-folders",
        // 3.4: the app reports the first refusing rule only.
        "license-missing", "song-folder-invalid",
    )
}
