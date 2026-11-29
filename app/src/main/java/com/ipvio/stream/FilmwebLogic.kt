package com.ipvio.stream

import org.json.JSONArray
import org.json.JSONObject

/**
 * Rating from filmweb.pl for Polish users (optional, Settings > Content). Pure logic: addresses, reading the answers
 * and picking the hit.
 *
 * The site's own REST API (`https://www.filmweb.pl/api/v1`) is used; it is not documented or supported by Filmweb and
 * can change at any time. The app therefore asks for one title at a time, only when its page is opened, and keeps every
 * answer, so a title is asked for once.
 */
object FilmwebLogic {
    const val BASE = "https://www.filmweb.pl/api/v1"

    fun searchUrl(title: String): String = BASE + "/live/search?query=" + java.net.URLEncoder.encode(title.trim(), "UTF-8")
    fun ratingUrl(id: Int, tv: Boolean): String = BASE + (if (tv) "/serial/" else "/film/") + id + "/rating"

    class Hit(val id: Int, val title: String, val year: Int?, val type: String)

    /** Search hits of the "live search"; the answer is a list, sometimes wrapped in "searchHits". */
    fun hits(body: String?): List<Hit> {
        if (body.isNullOrBlank()) return emptyList()
        return runCatching {
            val a = (runCatching { JSONArray(body) }.getOrNull())
                ?: JSONObject(body).let { o -> o.optJSONArray("searchHits") ?: o.optJSONArray("hits") ?: JSONArray() }
            (0 until a.length()).mapNotNull { i ->
                val o = a.optJSONObject(i) ?: return@mapNotNull null
                val id = o.optInt("id").takeIf { it > 0 } ?: return@mapNotNull null
                val type = o.optString("type").ifBlank { o.optString("kind") }
                Hit(id, o.optString("title").ifBlank { o.optString("name") }, o.optInt("year").takeIf { it > 1800 }, type)
            }
        }.getOrDefault(emptyList())
    }

    /** Average rating, rounded to one decimal; null when the answer has none. */
    fun rating(body: String?): Double? {
        if (body.isNullOrBlank()) return null
        return runCatching {
            val o = JSONObject(body)
            val r = listOf("rate", "rating", "average").firstNotNullOfOrNull { k -> o.optDouble(k).takeIf { !it.isNaN() && it > 0 } }
            r?.let { Math.round(it * 10) / 10.0 }
        }.getOrNull()
    }

    /** Number of votes, for the hint under the rating (0 = unknown). */
    fun votes(body: String?): Int = runCatching { JSONObject(body!!).optInt("count") }.getOrDefault(0)

    /** Is this hit a series? Filmweb says "serial" / "serialTv"; everything else counts as a movie. */
    fun isTv(type: String): Boolean = type.lowercase().startsWith("serial")

    /**
     * The hit that fits the title: same kind, name matching after [MatchLogic.norm] and, where both have a year, a
     * difference of at most one (release dates differ by country). Without such a hit: null, so no wrong rating shows.
     */
    fun pick(hits: List<Hit>, title: String, year: Int?, tv: Boolean): Hit? {
        val want = MatchLogic.norm(MatchLogic.searchTitle(title))
        if (want.isEmpty()) return null
        val same = hits.filter { isTv(it.type) == tv && MatchLogic.norm(it.title) == want }
        if (same.isEmpty()) return null
        if (year == null) return same.first()
        return same.firstOrNull { it.year != null && kotlin.math.abs(it.year - year) <= 1 }
            ?: same.firstOrNull { it.year == null }
    }
}
