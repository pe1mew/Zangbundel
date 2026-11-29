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

/**
 * The conformance corpus (test plan 3.2) through common code: every vector's verdict, codes, hashes and line
 * list against what its `expected.json` says. This folder is compiled twice: into the tests of this module
 * (`CorpusTest`, on every target) and into `core/framework`, so the iOS app can run the same check on a real
 * phone (architecture A-29). It therefore uses the module's public interface only; [read] gives the bytes of
 * `conformance/<name>` and [sha256] is the platform's SHA-256.
 */
class CorpusCheck(private val read: (String) -> ByteArray, private val sha256: (ByteArray) -> ByteArray) {
    /** One folder of the corpus: how many vectors ran and what differed from the expectation. */
    class Outcome(val folder: String, val vectors: Int, val failures: List<String>)

    private fun text(name: String) = read(name).decodeToString()
    private fun json(name: String) = Json.parseToJsonElement(text(name)) as JsonObject
    private fun names(dir: String) = text("$dir/index.txt").lines().filter { it.isNotBlank() }
    private fun hex(b: ByteArray) = b.joinToString("") { hex2(it) }
    private val failures = mutableListOf<String>()
    private fun <T> same(what: String, want: T, got: T) { if (want != got) failures += "$what: expected $want, got $got" }
    private fun done(dir: String, n: Int): Outcome = Outcome(dir, n, failures.toList()).also { failures.clear() }

    fun all(): List<Outcome> = listOf(songs(), libraries(), archives(), setlists(), packages())

    fun songs(): Outcome {
        val names = names("songs")
        for (name in names) {
            val e = json("songs/$name.expected.json")
            val r = SongParser.parse(read("songs/$name.cho"), "songs/$name.cho", "$name.cho")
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
        return done("songs", names.size)
    }

    fun libraries(): Outcome {
        val names = names("libraries")
        for (name in names) {
            val bytes = read("libraries/$name.json")
            val e = json("libraries/$name.expected.json")
            same("$name bytes", e.getValue("sha256").jsonPrimitive.content, hex(sha256(bytes)))
            val r = LibraryFileParser.parse(bytes, e.getValue("app_version").jsonPrimitive.content)
            same("$name codes", e.getValue("codes").jsonArray.map { it.jsonPrimitive.content }, r.report.map { it.code }.distinct().sorted())
            same("$name accepted", e.getValue("accepted").jsonPrimitive.boolean, r.library != null)
        }
        return done("libraries", names.size)
    }

    fun archives(): Outcome {
        val names = names("archives")
        for (name in names) {
            val bytes = read("archives/$name.zbl")
            val e = json("archives/$name.expected.json")
            same("$name bytes", e.getValue("sha256").jsonPrimitive.content, hex(sha256(bytes)))
            val r = ArchiveImport.open(bytes, "1.0.0")
            same("$name refused", e.getValue("refused").jsonPrimitive.boolean, r.refused)
            same("$name codes", e.getValue("codes").jsonArray.map { it.jsonPrimitive.content }, r.report.map { it.code }.distinct().sorted())
        }
        return done("archives", names.size)
    }

    fun setlists(): Outcome {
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
            val bytes = read("setlists/$name.zbs")
            val e = json("setlists/$name.expected.json")
            same("$name bytes", e.getValue("sha256").jsonPrimitive.content, hex(sha256(bytes)))
            val library = e.getValue("library").takeIf { it != JsonNull }?.jsonPrimitive?.content
            val r = SetlistParser.parse(bytes, "setlists/$name.zbs", "$name.zbs", library, library?.let { lib -> state[lib]?.map { it.id }?.toSet() })
            same("$name codes", e.getValue("codes").jsonArray.map { it.jsonPrimitive.content }, r.report.map { it.code }.distinct().sorted())
            same("$name accepted", e.getValue("accepted").jsonPrimitive.boolean, r.setlist != null)
            val set = r.setlist
            e["resolution"]?.let { res -> if (set != null) same("$name resolution", res.jsonArray.map { it.jsonPrimitive.content }, SetlistResolver.resolve(set, state).map(::describe)) }
        }
        return done("setlists", names.size)
    }

    /**
     * Package vectors against the verdict and codes each expects of the app. Common code has no Ed25519 (the app
     * passes libsodium's, architecture A-26), so the verifier here says yes and the vectors that expect the
     * signature itself to be refused (SIG-03) are left to `PackageTest` on the JVM.
     */
    fun packages(): Outcome {
        val names = names("packages")
        var run = 0
        for (name in names) {
            val want = json("packages/$name.expected.json").getValue("app").jsonObject
            val codes = want["codes"]?.jsonArray?.map { it.jsonPrimitive.content }?.sorted() ?: emptyList()
            if ("SIG-03" in codes || name in PackageVectors.knownAppDifferences) continue
            run++
            val r = LibraryOpen.open(read("packages/$name.zbl"), "1.0.0", SignatureVerifier { _, _, _ -> true })
            same("$name verdict", want.getValue("verdict").jsonPrimitive.content, when { r.refused -> "refused"; r.pkg == null -> "accepted as snapshot"; else -> "accepted" })
            same("$name codes", codes, r.report.map { it.code }.filter { '-' in it }.distinct().sorted())
            want["song_format_warnings"]?.let { w -> same("$name warnings", w.jsonArray.map { it.jsonPrimitive.content }.sorted(), r.report.filter { it.level == ReportLevel.WARNING }.map { it.code }.distinct().sorted()) }
            want["signed"]?.let { same("$name signed", it.jsonPrimitive.boolean, r.pkg?.signed ?: false) }
            want["fingerprint"]?.let { same("$name fingerprint", it.jsonPrimitive.content, r.pkg?.author?.fingerprint) }
        }
        return done("packages", run)
    }
}
