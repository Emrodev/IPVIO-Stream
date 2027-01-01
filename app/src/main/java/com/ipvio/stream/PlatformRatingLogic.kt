package com.ipvio.stream

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * T-771: sorting and filtering Films and Series by the rating of one platform. No Android imports (PlatformRatingLogicTest).
 *
 * Every score is kept as 0 to 100 ([Platform.ordinal] is its place in [Entry.scores] and in the stored file, so new platforms
 * go at the end). MDBList batch request, from the API author's description (linaspurinis/api.mdblist.com, apiary.apib):
 * `POST /{tmdb|imdb}/{movie|show}/?apikey=KEY` with `{"ids":[...]}`, up to 200 ids, answered by an array of titles with
 * `ids` and `ratings[] {source, value, score}`. **No live call was made** from the development session.
 */
object PlatformRatingLogic {
    /** [label] is a brand name (not translated). */
    enum class Platform(val label: String) {
        IMDB("IMDb"), TOMATOES("Rotten Tomatoes"), AUDIENCE("RT Audience"), METACRITIC("Metacritic"),
        LETTERBOXD("Letterboxd"), TRAKT("Trakt"), TMDB("TMDB")
    }

    /** The platforms whose API key is set: TMDB needs TMDB, IMDb and Rotten Tomatoes OMDb or MDBList, the rest MDBList. */
    fun offered(tmdbKey: Boolean, omdbKey: Boolean, mdbKey: Boolean): List<Platform> = Platform.entries.filter {
        when (it) {
            Platform.TMDB -> tmdbKey
            Platform.IMDB, Platform.TOMATOES -> omdbKey || mdbKey
            else -> mdbKey
        }
    }

    /** MDBList is asked for this platform ([Platform.TMDB] comes with the genre detection). */
    fun asksMdbList(p: Platform, mdbKey: Boolean): Boolean = mdbKey && p != Platform.TMDB

    /** What the device already knows from OMDb and TMDB ([Meta.imdbRating], [Meta.rtRating], [Meta.rating]), as 0..100. */
    fun ownScore(p: Platform, imdb: String?, rt: String?, tmdb: Double?): Int? = when (p) {
        Platform.IMDB -> scale(imdb?.replace(',', '.')?.trim()?.toDoubleOrNull(), 10.0)
        Platform.TOMATOES -> scale(rt?.trim()?.removeSuffix("%")?.toDoubleOrNull(), 1.0)
        Platform.TMDB -> scale(tmdb, 10.0)
        else -> null
    }

    private fun scale(v: Double?, factor: Double): Int? {
        if (v == null || v.isNaN() || v <= 0.0) return null
        return Math.round(v * factor).toInt().takeIf { it in 1..100 }
    }

    /** The thresholds of the "Rating" filter in the platform's own scale; the same places as 5, 6, 7, 8, 9 out of 10. */
    fun thresholdLabels(p: Platform, all: String): List<String> = listOf(all) + when (p) {
        Platform.IMDB, Platform.TMDB -> listOf("≥ 5", "≥ 6", "≥ 7", "≥ 8", "≥ 9")
        Platform.LETTERBOXD -> listOf("≥ 2.5", "≥ 3", "≥ 3.5", "≥ 4", "≥ 4.5")
        else -> listOf("≥ 50", "≥ 60", "≥ 70", "≥ 80", "≥ 90")
    }

    /** The "Rating" filter: [score] (0..100) against the minimum out of 10; 0 = off. A title without the rating is left out. */
    fun atLeast(score: Int?, min: Double): Boolean = min <= 0.0 || (score != null && score >= Math.round(min * 10))

    // ---- Stored entries ----

    /** [scores] has one place per [Platform], null = that platform has none. */
    data class Entry(val atMs: Long, val scores: List<Int?>) {
        val rated: Boolean get() = scores.any { it != null }
        fun score(p: Platform): Int? = scores.getOrNull(p.ordinal)
    }

    const val RATED_MS = 14L * 24 * 60 * 60 * 1000
    const val UNRATED_MS = 3L * 24 * 60 * 60 * 1000

    fun fresh(e: Entry, nowMs: Long): Boolean = nowMs - e.atMs in 0 until if (e.rated) RATED_MS else UNRATED_MS

    /** A title that can be asked for: by its TMDB id, else by its IMDb id. */
    data class Ref(val isTv: Boolean, val tmdbId: Int, val imdbId: String?) {
        val byTmdb: Boolean get() = tmdbId > 0
        val key: String get() = (if (isTv) "s" else "m") + if (byTmdb) ":$tmdbId" else "i:$imdbId"
    }

    private val IMDB_ID = Regex("^tt\\d{5,10}$")

    fun ref(isTv: Boolean, tmdbId: Int, imdbId: String?): Ref? {
        val imdb = imdbId?.trim()?.takeIf { IMDB_ID.matches(it) }
        return if (tmdbId > 0 || imdb != null) Ref(isTv, tmdbId.coerceAtLeast(0), imdb) else null
    }

    private const val HEADER = "v1"

    fun encodeHeader(): String = HEADER
    fun encodeLine(key: String, e: Entry): String = key + "\t" + e.atMs + "\t" + e.scores.joinToString(",") { it?.toString() ?: "" }

    /** null = a broken line. Places of platforms a newer version added are kept out, missing places are "none". */
    fun decodeLine(line: String): Pair<String, Entry>? {
        val p = line.split('\t')
        if (p.size != 3 || p[0].isEmpty()) return null
        val at = p[1].toLongOrNull() ?: return null
        val s = p[2].split(',')
        return p[0] to Entry(at, List(Platform.entries.size) { i -> s.getOrNull(i)?.toIntOrNull()?.takeIf { it in 1..100 } })
    }

    // ---- MDBList batch ----

    const val BATCH = 200
    /** Reported for free accounts by third-party projects (unverified): used when the large request does not work. */
    const val SMALL_BATCH = 10
    /** Batch requests per day: the rest of the 1,000 free requests stays for title pages and MDBList lists. */
    const val DAILY_REQUESTS = 300

    fun batchUrl(byTmdb: Boolean, isTv: Boolean, key: String): String? {
        val k = MdbListLogic.cleanKey(key).ifEmpty { return null }
        return "${MdbListLogic.API_URL}/${if (byTmdb) "tmdb" else "imdb"}/${if (isTv) "show" else "movie"}/?apikey=$k"
    }

    /** All [refs] must be of one kind and one id type (see [batches]). TMDB ids are sent as numbers. */
    fun batchBody(refs: List<Ref>): String {
        val ids = JSONArray()
        for (r in refs) if (r.byTmdb) ids.put(r.tmdbId) else ids.put(r.imdbId)
        return JSONObject().put("ids", ids).toString()
    }

    /** The next request out of [todo] (never empty): the kind and id type of the first title, at most [size] of them. */
    fun batches(todo: List<Ref>, size: Int): List<Ref> {
        val first = todo.first()
        return todo.asSequence().filter { it.isTv == first.isTv && it.byTmdb == first.byTmdb }.take(size).toList()
    }

    /**
     * The scores in one answer, by [Ref.key], for the titles of [asked] only. A title the answer names without a usable rating
     * has an all-empty list. null = the body is not the expected array of titles with `ids` (nothing is stored then).
     */
    fun parseBatch(body: String, asked: List<Ref>): Map<String, List<Int?>>? {
        val arr = runCatching { JSONArray(body) }.getOrNull() ?: return null
        val byTmdb = asked.filter { it.byTmdb }.associateBy { it.tmdbId }
        val byImdb = asked.filter { !it.byTmdb }.associateBy { it.imdbId }
        if (arr.length() > 0 && (0 until arr.length()).none { arr.optJSONObject(it)?.has("ids") == true }) return null
        val out = HashMap<String, List<Int?>>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val ids = o.optJSONObject("ids") ?: continue
            val ref = byTmdb[ids.optInt("tmdb", 0)] ?: byImdb[ids.optString("imdb", "")] ?: continue
            out[ref.key] = scoresOf(o.optJSONArray("ratings"))
        }
        return out
    }

    /** One place per [Platform] from a `ratings` array: `score` (0..100) when given, else `value` in the source's own scale. */
    fun scoresOf(ratings: JSONArray?): List<Int?> {
        val out = arrayOfNulls<Int>(Platform.entries.size)
        if (ratings != null) for (i in 0 until ratings.length()) {
            val r = ratings.optJSONObject(i) ?: continue
            val p = platformOf(r.optString("source", "")) ?: continue
            val score = (r.opt("score") as? Number)?.toDouble()
            val value = (r.opt("value") as? Number)?.toDouble()
            out[p.ordinal] = scale(score, 1.0) ?: fromValue(p, value) ?: out[p.ordinal]
        }
        return out.toList()
    }

    private fun platformOf(source: String): Platform? = when (source.lowercase(Locale.ROOT).filter { it in 'a'..'z' }) {
        "imdb" -> Platform.IMDB
        "tomatoes" -> Platform.TOMATOES
        "popcorn", "audience", "tomatoesaudience" -> Platform.AUDIENCE
        "metacritic" -> Platform.METACRITIC
        "letterboxd" -> Platform.LETTERBOXD
        "trakt" -> Platform.TRAKT
        "tmdb" -> Platform.TMDB
        else -> null
    }

    private fun fromValue(p: Platform, v: Double?): Int? = when {
        v == null -> null
        p == Platform.IMDB || (p == Platform.TMDB && v <= 10.0) -> scale(v, 10.0)
        p == Platform.LETTERBOXD -> scale(v, if (v <= 5.0) 20.0 else 10.0)
        else -> scale(v, 1.0)
    }

    /**
     * A large request answered with exactly [SMALL_BATCH] titles, all of them among the first ten asked: the account takes ten
     * per request. Then the missing ones are not "without a rating".
     */
    fun cutToSmall(asked: List<Ref>, answered: Set<String>): Boolean =
        asked.size > SMALL_BATCH && answered.size == SMALL_BATCH && asked.take(SMALL_BATCH).all { it.key in answered }

    /** Requests of today: [day] and [used] as stored, [today] = days since 1970. Returns what may still be sent today. */
    fun left(day: Long, used: Int, today: Long): Int = if (day != today) DAILY_REQUESTS else (DAILY_REQUESTS - used).coerceAtLeast(0)
}
