package com.ipvio.stream

import org.json.JSONArray
import org.json.JSONObject

/**
 * Filmweb ratings (optional, Settings > General). Pure logic for building URLs, reading responses and matching titles.
 *
 * The site's own REST API (`https://www.filmweb.pl/api/v1`) is used; it is not documented or supported by Filmweb and
 * can change at any time. The app looks up only the title whose details are open.
 */
object FilmwebLogic {
    const val BASE = "https://www.filmweb.pl/api/v1"
    private val YEAR_SUFFIX = Regex("""\s*[\[(](?:18|19|20)\d{2}[\])]\s*$""")

    fun searchTitle(title: String): String = MatchLogic.searchTitle(title).replace(YEAR_SUFFIX, "").trim()
    fun searchUrl(title: String): String = BASE + "/live/search?query=" + java.net.URLEncoder.encode(title.trim(), "UTF-8")
    fun infoUrl(id: Int, tv: Boolean): String = BASE + (if (tv) "/serial/" else "/film/") + id + "/info"
    /** Filmweb uses the film rating endpoint for both movies and series. */
    fun ratingUrl(id: Int): String = "$BASE/film/$id/rating"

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
                val title = listOf("matchedTitle", "title", "name").firstNotNullOfOrNull { field ->
                    o.optString(field).takeIf { !o.isNull(field) && it.isNotBlank() }
                } ?: return@mapNotNull null
                Hit(id, title, o.optInt("year").takeIf { it > 1800 }, type)
            }
        }.getOrDefault(emptyList())
    }

    fun infoYear(body: String?): Int? = body?.let {
        runCatching { JSONObject(it).optInt("year").takeIf { year -> year > 1800 } }.getOrNull()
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

    /**
     * The hit that fits the title: same kind, name matching after [MatchLogic.norm] and, where both have a year, a
     * difference of at most one (release dates differ by country). Without such a hit: null, so no wrong rating shows.
     */
    fun pick(hits: List<Hit>, title: String, year: Int?, tv: Boolean, resolveYear: (Hit) -> Int? = { null }): Hit? {
        val want = MatchLogic.norm(searchTitle(title))
        if (want.isEmpty()) return null
        val same = hits.filter {
            val kindMatches = if (tv) it.type.startsWith("serial", ignoreCase = true) else it.type.equals("film", ignoreCase = true)
            kindMatches && MatchLogic.norm(it.title) == want
        }
        if (year == null) return same.firstOrNull()
        var nearby: Hit? = null
        var undated: Hit? = null
        for (hit in same.take(4)) {
            val foundYear = hit.year ?: resolveYear(hit)
            if (foundYear == year) return hit
            if (foundYear != null && kotlin.math.abs(foundYear - year) == 1 && nearby == null) nearby = hit
            if (foundYear == null && same.size == 1) undated = hit
        }
        return nearby ?: undated
    }
}
