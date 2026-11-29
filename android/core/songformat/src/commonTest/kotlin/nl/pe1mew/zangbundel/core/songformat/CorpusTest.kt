// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.songformat

import nl.pe1mew.zangbundel.core.model.utf8
import nl.pe1mew.zangbundel.core.model.hex2
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Reads `conformance/<name>` of the corpus: the classpath on the JVM, the file system natively. */
expect fun corpus(name: String): ByteArray
expect val platformName: String

/**
 * The conformance corpus (test plan 3.2) through common code, so the same vectors run on the JVM, on macOS and in
 * the iOS simulator and must give the same verdicts, codes, hashes and line lists on each (architecture A-27).
 * The JVM tests beside it check more per vector; this one is what proves the platforms equal.
 */
class CorpusTest {
    private fun text(name: String) = corpus(name).decodeToString()
    private fun json(name: String) = Json.parseToJsonElement(text(name)) as JsonObject
    private fun names(dir: String) = text("$dir/index.txt").lines().filter { it.isNotBlank() }
    private fun hex(b: ByteArray) = b.joinToString("") { hex2(it) }
    private val failures = mutableListOf<String>()
    private fun <T> same(what: String, want: T, got: T) { if (want != got) failures += "$what: expected $want, got $got" }
    private fun done(dir: String, n: Int) {
        assertTrue(n >= 10, "$dir: only $n vectors")
        assertTrue(failures.isEmpty(), "$platformName $dir:\n" + failures.joinToString("\n"))
    }

    @Test
    fun songs() {
        val names = names("songs")
        for (name in names) {
            val e = json("songs/$name.expected.json")
            val r = SongParser.parse(corpus("songs/$name.cho"), "songs/$name.cho", "$name.cho")
            same("$name codes", e.getValue("codes").jsonArray.map { it.jsonPrimitive.content }, r.report.map { it.code }.distinct().sorted())
            val accepted = e.getValue("accepted").jsonPrimitive.boolean
            same("$name accepted", accepted, r.song != null)
            val song = r.song
            if (accepted && song != null) {
                same("$name canonical", e.getValue("canonical_sha256").jsonPrimitive.content, hex(sha256(song.canonical.utf8())))
                same("$name hash", e.getValue("hash").jsonPrimitive.content, song.hash.toHex())
                same("$name lines", e.getValue("lines").jsonArray.map { it.jsonPrimitive.content }, song.lines)
            }
        }
        done("songs", names.size)
    }

    @Test
    fun libraries() {
        val names = names("libraries")
        for (name in names) {
            val bytes = corpus("libraries/$name.json")
            val e = json("libraries/$name.expected.json")
            same("$name bytes", e.getValue("sha256").jsonPrimitive.content, hex(sha256(bytes)))
            val r = LibraryFileParser.parse(bytes, e.getValue("app_version").jsonPrimitive.content)
            same("$name codes", e.getValue("codes").jsonArray.map { it.jsonPrimitive.content }, r.report.map { it.code }.distinct().sorted())
            same("$name accepted", e.getValue("accepted").jsonPrimitive.boolean, r.library != null)
        }
        done("libraries", names.size)
    }

    @Test
    fun archives() {
        val names = names("archives")
        for (name in names) {
            val bytes = corpus("archives/$name.zbl")
            val e = json("archives/$name.expected.json")
            same("$name bytes", e.getValue("sha256").jsonPrimitive.content, hex(sha256(bytes)))
            val r = ArchiveImport.open(bytes, "1.0.0")
            same("$name refused", e.getValue("refused").jsonPrimitive.boolean, r.refused)
            same("$name codes", e.getValue("codes").jsonArray.map { it.jsonPrimitive.content }, r.report.map { it.code }.distinct().sorted())
        }
        done("archives", names.size)
    }

    @Test
    fun setlists() {
        val state: Map<String, List<SongMeta>> = json("setlists/library-state.json").mapValues { (_, songs) ->
            songs.jsonArray.map { s ->
                val o = s.jsonObject
                SongMeta(id = o.getValue("id").jsonPrimitive.content, title = o.getValue("title").jsonPrimitive.content, language = "nl",
                    sortTitle = o["sorttitle"]?.jsonPrimitive?.content)
            }
        }
        fun describe(r: SetlistResolver.Resolution): String = when (r) {
            is SetlistResolver.Resolution.Resolved -> "resolved ${r.library}/${r.song.id}"
            is SetlistResolver.Resolution.Unresolved ->
                "unresolved ${r.reason}" + if (r.reason == SetlistResolver.Reason.NO_SINGLE_TITLE_MATCH) " ${r.candidates.size}" else ""
        }
        val names = names("setlists")
        for (name in names) {
            val bytes = corpus("setlists/$name.zbs")
            val e = json("setlists/$name.expected.json")
            same("$name bytes", e.getValue("sha256").jsonPrimitive.content, hex(sha256(bytes)))
            val library = e.getValue("library").takeIf { it != JsonNull }?.jsonPrimitive?.content
            val r = SetlistParser.parse(bytes, "setlists/$name.zbs", "$name.zbs", library, library?.let { lib -> state[lib]?.map { it.id }?.toSet() })
            same("$name codes", e.getValue("codes").jsonArray.map { it.jsonPrimitive.content }, r.report.map { it.code }.distinct().sorted())
            same("$name accepted", e.getValue("accepted").jsonPrimitive.boolean, r.setlist != null)
            val set = r.setlist
            e["resolution"]?.let { res -> if (set != null) same("$name resolution", res.jsonArray.map { it.jsonPrimitive.content }, SetlistResolver.resolve(set, state).map(::describe)) }
        }
        done("setlists", names.size)
    }

    /**
     * Package vectors against the verdict and codes each expects of the app. Common code has no Ed25519 (the app
     * passes libsodium's, architecture A-26), so the verifier here says yes and the vectors that expect the
     * signature itself to be refused (SIG-03) are left to `PackageTest` on the JVM.
     */
    @Test
    fun packages() {
        val names = names("packages")
        var run = 0
        for (name in names) {
            val want = json("packages/$name.expected.json").getValue("app").jsonObject
            val codes = want["codes"]?.jsonArray?.map { it.jsonPrimitive.content }?.sorted() ?: emptyList()
            if ("SIG-03" in codes || name in PackageVectors.knownAppDifferences) continue
            run++
            val r = LibraryOpen.open(corpus("packages/$name.zbl"), "1.0.0", SignatureVerifier { _, _, _ -> true })
            same("$name verdict", want.getValue("verdict").jsonPrimitive.content, when { r.refused -> "refused"; r.pkg == null -> "accepted as snapshot"; else -> "accepted" })
            same("$name codes", codes, r.report.map { it.code }.filter { '-' in it }.distinct().sorted())
            want["song_format_warnings"]?.let { w -> same("$name warnings", w.jsonArray.map { it.jsonPrimitive.content }.sorted(), r.report.filter { it.level == ReportLevel.WARNING }.map { it.code }.distinct().sorted()) }
            want["signed"]?.let { same("$name signed", it.jsonPrimitive.boolean, r.pkg?.signed ?: false) }
            want["fingerprint"]?.let { same("$name fingerprint", it.jsonPrimitive.content, r.pkg?.author?.fingerprint) }
        }
        assertTrue(run >= 40, "package vectors run: $run of ${names.size}")
        done("packages", run)
    }
}
