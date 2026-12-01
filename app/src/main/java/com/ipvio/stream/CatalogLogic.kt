package com.ipvio.stream

import java.io.ByteArrayOutputStream

/**
 * T-108b: pure logic of the playlist database (`pl_<key>.db`, ADR 0007, schema in `docs/tasks/T-108-playlist-database.md`,
 * "Proposed final schema"). No Android imports, covered by JVM tests (`CatalogLogicTest`).
 *
 * Rules for every SQL text here: only what SQLite 3.9.2 understands (Android 7, API 24): no row values, no UPSERT, no window
 * functions, no `RETURNING`, no FTS5, no JSON functions (task file, R4). Partial indexes, `instr`, `char` and `substr` exist
 * in 3.9 and are used.
 */
object CatalogLogic {
    /** Raised whenever the schema or the meaning of a column changes; an older file is then rebuilt (it is a cache). */
    const val SCHEMA_VERSION = 1

    /** Titles per write transaction. */
    const val BATCH = 5_000

    /** Distinct address beginnings kept in the prefix table; later ones are stored as full addresses (memory stays small). */
    const val MAX_PREFIXES = 4_096

    /** Shorter beginnings ("http://a/") are not worth a prefix row. */
    const val MIN_PREFIX = 10

    /** The writer stops (and deletes its file) when less free storage than this is left. */
    const val MIN_FREE_BYTES = 256L * 1024 * 1024

    /** Kind codes in the `kind` column. Fixed numbers, independent of the order of [Kind]. */
    fun kindCode(k: Kind): Int = when (k) { Kind.LIVE -> 0; Kind.MOVIE -> 1; Kind.SERIES -> 2 }
    fun kindOf(code: Int): Kind? = when (code) { 0 -> Kind.LIVE; 1 -> Kind.MOVIE; 2 -> Kind.SERIES; else -> null }

    /** Movies and series are paged by the screens (they get rank columns); live channels stay in memory (ADR 0007). */
    fun paged(k: Kind): Boolean = k != Kind.LIVE

    // ------------------------------------------------------------------ schema

    val TABLES: List<String> = listOf(
        "CREATE TABLE meta(k TEXT PRIMARY KEY, v TEXT)",
        "CREATE TABLE prefix(id INTEGER PRIMARY KEY, text TEXT NOT NULL)",
        "CREATE TABLE grp(id INTEGER PRIMARY KEY, kind INTEGER NOT NULL, name TEXT NOT NULL, ord INTEGER NOT NULL)",
        "CREATE TABLE item(rowid INTEGER PRIMARY KEY, id TEXT NOT NULL, kind INTEGER NOT NULL, title TEXT NOT NULL, year INTEGER," +
            " url_pre INTEGER, url_suf TEXT, logo_pre INTEGER, logo_suf TEXT, grp INTEGER NOT NULL, ord INTEGER NOT NULL," +
            " quality TEXT, tvg_id TEXT, lang TEXT NOT NULL, src INTEGER NOT NULL, added INTEGER NOT NULL, tmdb INTEGER," +
            " merge_key TEXT, rank_title INTEGER, rank_new INTEGER, rank_year INTEGER)",
        "CREATE TABLE episodes(series INTEGER PRIMARY KEY, pre INTEGER NOT NULL, data BLOB NOT NULL)"
    )

    /** Created after all rows are written (faster than keeping them up to date row by row). */
    val INDEXES: List<String> = listOf(
        "CREATE INDEX item_id ON item(id)",   // not unique: the same address can be in several categories
        "CREATE INDEX item_kgo ON item(kind, grp, ord)",
        "CREATE INDEX item_kl ON item(kind, lang)",
        "CREATE INDEX item_rt ON item(kind, rank_title) WHERE rank_title IS NOT NULL",
        "CREATE INDEX item_rn ON item(kind, rank_new) WHERE rank_new IS NOT NULL",
        "CREATE INDEX item_ry ON item(kind, rank_year) WHERE rank_year IS NOT NULL",
        "CREATE INDEX item_tmdb ON item(tmdb) WHERE tmdb IS NOT NULL",
        "CREATE INDEX item_mk ON item(merge_key) WHERE merge_key IS NOT NULL"
    )

    val DROP: List<String> = listOf("meta", "prefix", "grp", "item", "episodes").map { "DROP TABLE IF EXISTS $it" }

    const val INSERT_ITEM = "INSERT INTO item(rowid, id, kind, title, year, url_pre, url_suf, logo_pre, logo_suf, grp, ord, quality," +
        " tvg_id, lang, src, added, tmdb, merge_key, rank_title, rank_new, rank_year) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"
    const val INSERT_PREFIX = "INSERT INTO prefix(id, text) VALUES(?,?)"
    const val INSERT_GROUP = "INSERT INTO grp(id, kind, name, ord) VALUES(?,?,?,?)"
    const val INSERT_EPISODES = "INSERT INTO episodes(series, pre, data) VALUES(?,?,?)"
    const val INSERT_META = "INSERT OR REPLACE INTO meta(k, v) VALUES(?,?)"
    const val UPDATE_RANKS = "UPDATE item SET rank_title = ?, rank_new = ?, rank_year = ? WHERE rowid = ?"

    // ------------------------------------------------------------------ sort orders (rank columns)

    enum class Order { TITLE, NEW, YEAR }

    /**
     * Rows of movies and series in the order of [o]; their position (1, 2, …) is the rank. Ranks are unique over the
     * whole table and kinds stay together, so a page is `WHERE kind = ? AND rank_x > ? ORDER BY rank_x LIMIT n` at any depth.
     * - TITLE: lower-case title (the part of `merge_key` before the separator), ties in playlist order. Same as the
     *   Browse sort "A–Z" (`title.lowercase()`), except that SQLite compares UTF-8 bytes: characters outside the basic
     *   plane (emoji) sort after U+E000–U+FFFF instead of before. Descending pages reverse the ties.
     * - NEW: provider's added date, newest first, ties and titles without a date in playlist order (as
     *   [RecentSortLogic.newestFirst] for lists with dates; for a list without any date the reader pages backwards).
     * - YEAR: playlist year, newest first, titles without a year last, ties in playlist order. The Browse year sort
     *   prefers the TMDB year when it is known; that part is not in the database (T-108e decides).
     */
    fun rankQuery(o: Order): String {
        val by = when (o) {
            Order.TITLE -> "substr(merge_key, 1, instr(merge_key, char(1)) - 1), rowid"
            Order.NEW -> "added DESC, rowid"
            Order.YEAR -> "CASE WHEN year > 0 THEN year ELSE 0 END DESC, rowid"   // unknown (NULL or 0) last, all equal
        }
        return "SELECT rowid FROM item WHERE kind IN (1, 2) ORDER BY kind, $by"
    }

    // ------------------------------------------------------------------ column values

    /** Separator inside `merge_key`; below every printable character, so a shorter title sorts first. */
    const val SEP = '\u0001'

    /** Stored key of one title across languages (T-099): lower-case title and year. */
    fun mergeKey(title: String, year: Int?): String = title.lowercase() + SEP + (year ?: 0)

    /** [Item.mk] of a stored row, so in-memory and stored keys match ("MOVIE|inception|2010"). */
    fun mkOf(kind: Kind, mergeKey: String): String {
        val i = mergeKey.lastIndexOf(SEP)
        if (i < 0) return kind.name + "|" + mergeKey + "|0"
        return kind.name + "|" + mergeKey.substring(0, i) + "|" + mergeKey.substring(i + 1)
    }

    /** Beginning of an address up to and including the last "/" (as [EpisodeTable.prefixOf]); "" when too short. */
    fun prefixOf(url: String): String {
        val i = url.lastIndexOf('/')
        return if (i + 1 >= MIN_PREFIX) url.substring(0, i + 1) else ""
    }

    /** Full address from a prefix (null = none) and the stored end. */
    fun join(prefix: String?, suffix: String?): String = (prefix ?: "") + (suffix ?: "")

    /**
     * Shared beginnings of stream and logo addresses (server, user and password once per playlist instead of once per title).
     * [onNew] is called once per new prefix with its id, so the writer can store it. Id 0 = no prefix.
     */
    class PrefixTable(private val cap: Int = MAX_PREFIXES, private val onNew: (Int, String) -> Unit = { _, _ -> }) {
        private val ids = HashMap<String, Int>()
        private val texts = ArrayList<String>()
        val size: Int get() = texts.size

        /** Id of the beginning of [url], 0 when it has none or the table is full and it is new. */
        fun idOf(url: String): Int {
            val p = prefixOf(url)
            if (p.isEmpty()) return 0
            ids[p]?.let { return it }
            if (texts.size >= cap) return 0
            texts.add(p)
            val id = texts.size
            ids[p] = id
            onNew(id, p)
            return id
        }

        fun text(id: Int): String? = if (id in 1..texts.size) texts[id - 1] else null

        /** The part of [url] after the prefix [id]. */
        fun suffix(url: String, id: Int): String = if (id == 0) url else url.substring(texts[id - 1].length)
    }

    // ------------------------------------------------------------------ counts (meta)

    /** Titles per kind, per kind and language, per category, and how many of them carry an added date. Precomputed for the screens. */
    class Counts {
        private val kinds = IntArray(3)
        private val kindsDated = IntArray(3)
        private val langs = HashMap<String, Int>()
        private val groups = HashMap<Int, IntArray>()

        fun add(kind: Int, lang: String, grp: Int, dated: Boolean) {
            if (kind !in 0..2) return
            kinds[kind]++
            if (dated) kindsDated[kind]++
            val lk = "n.k$kind.$lang"
            langs[lk] = (langs[lk] ?: 0) + 1
            val g = groups.getOrPut(grp) { IntArray(2) }
            g[0]++
            if (dated) g[1]++
        }

        fun total(): Int = kinds.sum()

        /** Meta rows: `n.k<kind>`, `dated.k<kind>`, `n.k<kind>.<lang>`, `n.g<grp>`, `dated.g<grp>`. */
        fun meta(): List<Pair<String, String>> {
            val out = ArrayList<Pair<String, String>>(6 + langs.size + groups.size * 2)
            for (k in 0..2) { out.add("n.k$k" to kinds[k].toString()); out.add("dated.k$k" to kindsDated[k].toString()) }
            for ((k, v) in langs) out.add(k to v.toString())
            for ((g, v) in groups) { out.add("n.g$g" to v[0].toString()); out.add("dated.g$g" to v[1].toString()) }
            return out
        }
    }

    /** A map of numbers as one meta value ("DE\u0002120\u0001EN\u000260"); language codes never contain the separators. */
    fun encodeMap(m: Map<String, Number>): String =
        m.entries.sortedBy { it.key }.joinToString("\u0001") { it.key + "\u0002" + it.value }

    fun decodeMap(s: String?): Map<String, Long> {
        if (s.isNullOrEmpty()) return emptyMap()
        val out = LinkedHashMap<String, Long>()
        for (part in s.split('\u0001')) {
            val i = part.indexOf('\u0002')
            if (i <= 0) continue
            part.substring(i + 1).toLongOrNull()?.let { out[part.substring(0, i)] = it }
        }
        return out
    }

    fun encodeSet(s: Set<String>): String = s.sorted().joinToString("\u0001")
    fun decodeSet(s: String?): Set<String> = if (s.isNullOrEmpty()) emptySet() else s.split('\u0001').toSet()

    /** The writer goes on only while this much storage is free. */
    fun enoughSpace(freeBytes: Long): Boolean = freeBytes >= MIN_FREE_BYTES

    /** One numbers-only line for Settings > Diagnostics after a database was written. */
    fun reportLine(titles: Int, episodes: Int, bytes: Long, insertMs: Long, rankMs: Long, indexMs: Long): String =
        "Database test write: $titles titles, $episodes episodes, ${bytes / 1_000_000} MB, insert $insertMs ms, " +
            "ranks $rankMs ms, indexes $indexMs ms"

    // ------------------------------------------------------------------ episodes as one block per series

    private const val BLOCK_VERSION = 1
    private val QUALITIES = arrayOf(null, "HD", "FHD", "4K")
    private const val F_TITLE = 1
    private const val F_VARIANTS = 2
    private const val F_OWN_PRE = 4

    /** Encoded episodes of one series: [pre] is the prefix id most episodes share (stored in its own column). */
    class Block(val pre: Int, val data: ByteArray, val count: Int)

    /**
     * Episodes of a series as one compact block (as [EpisodeTable] does in memory): numbers as variable-length integers,
     * addresses as prefix id plus end, labels and languages once per block. Everything of an [Episode] is kept: season,
     * number, title, address, quality and all sources ([Variant]). [prefixes] gives the ids of address beginnings.
     */
    fun encodeEpisodes(eps: List<Episode>, prefixes: PrefixTable): Block {
        val n = eps.size
        val strings = LinkedHashMap<String, Int>()
        fun str(s: String): Int = strings.getOrPut(s) { strings.size }
        // most common prefix of the episode addresses = the block's own prefix
        val ids = IntArray(n)
        val freq = HashMap<Int, Int>()
        for (i in 0 until n) { ids[i] = prefixes.idOf(eps[i].url); freq[ids[i]] = (freq[ids[i]] ?: 0) + 1 }
        val pre = freq.maxByOrNull { it.value }?.key ?: 0
        val body = Bytes()
        body.varint(n)
        for (i in 0 until n) {
            val e = eps[i]
            val customTitle = e.title != EpTitles.of(e.num)
            var f = 0
            if (customTitle) f = f or F_TITLE
            if (e.variants.isNotEmpty()) f = f or F_VARIANTS
            if (ids[i] != pre) f = f or F_OWN_PRE
            body.varint(e.season); body.varint(e.num); body.varint(f)
            if (ids[i] != pre) body.varint(ids[i])
            body.text(prefixes.suffix(e.url, ids[i]))
            body.varint(qualityCode(e.quality, ::str))
            if (customTitle) body.varint(str(e.title))
            if (e.variants.isNotEmpty()) {
                body.varint(e.variants.size)
                for (v in e.variants) {
                    val vid = prefixes.idOf(v.url)
                    body.varint(vid)
                    body.text(prefixes.suffix(v.url, vid))
                    body.varint(str(v.label))
                    body.varint(qualityCode(v.quality, ::str))
                    body.varint(if (v.lang == null) 0 else str(v.lang) + 1)
                }
            }
        }
        val out = Bytes()
        out.varint(BLOCK_VERSION)
        out.varint(strings.size)
        for (s in strings.keys) out.text(s)
        out.raw(body)
        return Block(pre, out.toByteArray(), n)
    }

    /** Episodes back from a block; [prefix] gives the text of a prefix id (null = unknown). Throws on a damaged block. */
    fun decodeEpisodes(pre: Int, data: ByteArray, prefix: (Int) -> String?): List<Episode> {
        val r = Reader(data)
        require(r.varint() == BLOCK_VERSION) { "episode block version" }
        val strings = Array(r.varint()) { r.text() }
        val n = r.varint()
        val out = ArrayList<Episode>(n)
        for (i in 0 until n) {
            val season = r.varint(); val num = r.varint(); val f = r.varint()
            val pid = if (f and F_OWN_PRE != 0) r.varint() else pre
            val url = join(if (pid == 0) null else prefix(pid), r.text())
            val q = qualityOf(r.varint(), strings)
            val title = if (f and F_TITLE != 0) strings[r.varint()] else EpTitles.of(num)
            var vars = emptyList<Variant>()
            if (f and F_VARIANTS != 0) {
                val m = r.varint()
                vars = List(m) {
                    val vid = r.varint()
                    val vu = join(if (vid == 0) null else prefix(vid), r.text())
                    val label = strings[r.varint()]
                    val vq = qualityOf(r.varint(), strings)
                    val l = r.varint()
                    Variant(vu, label, vq, if (l == 0) null else strings[l - 1])
                }
            }
            out.add(Episode(season, num, title, url, vars, q))
        }
        return out
    }

    /** 0–3 = no quality, HD, FHD, 4K; 4 + i = string i of the block (any other text a provider uses). */
    private fun qualityCode(q: String?, str: (String) -> Int): Int {
        val i = QUALITIES.indexOf(q)
        return if (i >= 0) i else 4 + str(q!!)
    }

    private fun qualityOf(code: Int, strings: Array<String>): String? = if (code < 4) QUALITIES[code] else strings[code - 4]

    /** Growable byte buffer with variable-length integers (7 bits per byte) and length-prefixed UTF-8 texts. */
    private class Bytes : ByteArrayOutputStream(64) {
        fun varint(v: Int) {
            require(v >= 0) { "negative" }
            var x = v
            while (x >= 0x80) { write((x and 0x7F) or 0x80); x = x ushr 7 }
            write(x)
        }
        fun text(s: String) { val b = s.toByteArray(Charsets.UTF_8); varint(b.size); write(b, 0, b.size) }
        fun raw(o: Bytes) { write(o.buf, 0, o.count) }
    }

    private class Reader(private val b: ByteArray) {
        private var p = 0
        fun varint(): Int {
            var shift = 0
            var v = 0
            while (true) {
                val x = b[p++].toInt() and 0xFF
                v = v or ((x and 0x7F) shl shift)
                if (x < 0x80) return v
                shift += 7
                require(shift <= 28) { "varint" }
            }
        }
        fun text(): String { val n = varint(); val s = String(b, p, n, Charsets.UTF_8); p += n; return s }
    }
}
