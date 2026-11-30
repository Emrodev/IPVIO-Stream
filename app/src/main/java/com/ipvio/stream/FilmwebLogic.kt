package com.ipvio.stream

import org.json.JSONArray
import org.json.JSONObject

/**
 * Filmweb preview, rating and trailer URLs, response parsing and title matching.
 *
 * The site's own REST API (`https://www.filmweb.pl/api/v1`) is used; it is not documented or supported by Filmweb and
 * can change at any time. Lookups are limited to titles shown in a preview or detail header.
 */
object FilmwebLogic {
    private const val SITE = "https://www.filmweb.pl"
    const val BASE = "$SITE/api/v1"
    private val YEAR_SUFFIX = Regex("""\s*[\[(](?:18|19|20)\d{2}[\])]\s*$""")
    private val TRAILER_LINK = Regex("""\bhref\s*=\s*["']((?:https://www\.filmweb\.pl)?/video/Zwiastun/[A-Za-z0-9%+_.,~-]+-\d+)(?:#[^"']*)?["']""", RegexOption.IGNORE_CASE)
    private val META_TAG = Regex("""<meta\b[^>]*>""", RegexOption.IGNORE_CASE)
    private val META_ATTR = Regex("""\b(property|content)\s*=\s*(?:"([^"]*)"|'([^']*)')""", RegexOption.IGNORE_CASE)
    private val CDN_VIDEO = Regex("""https://fwcdn\.pl/video/(?:[A-Za-z0-9_-]+/)*[A-Za-z0-9_.-]+\.mp4""")
    private val CDN_IMAGE_PATH = Regex("""/(?:[0-9]+/)+[A-Za-z0-9_-]+\.\$\.(?:jpg|jpeg|png|webp)""")

    fun searchTitle(title: String): String = MatchLogic.searchTitle(title).replace(YEAR_SUFFIX, "").trim()

    internal fun cacheKey(kind: Kind, title: String, year: Int?): String? {
        val name = MatchLogic.norm(searchTitle(title)).takeIf(String::isNotEmpty) ?: return null
        return "$kind|$name|${year ?: 0}"
    }
    fun searchUrl(title: String): String = BASE + "/live/search?query=" + java.net.URLEncoder.encode(title.trim(), "UTF-8")
    fun infoUrl(id: Int, tv: Boolean): String = BASE + (if (tv) "/serial/" else "/film/") + id + "/info"
    /** Filmweb uses the film rating endpoint for both movies and series. */
    fun ratingUrl(id: Int): String = "$BASE/film/$id/rating"
    fun previewUrl(id: Int): String = "$BASE/film/$id/preview"

    data class Preview(
        val overview: String?, val backdrop: String?, val poster: String?, val year: Int?, val runtime: Int?,
        val genres: List<String>, val directors: List<String>, val cast: List<String>,
    )

    fun preview(body: String?, expectedId: Int): Preview? {
        if (body.isNullOrBlank()) return null
        return runCatching {
            val data = JSONObject(body)
            if (data.optInt("id") != expectedId) return null
            val cover = data.optJSONObject("coverPhoto")
            Preview(
                overview = data.text("plotOrDescriptionSynopsis") ?: data.optJSONObject("plot")?.text("synopsis"),
                backdrop = image("fph", cover?.optJSONObject("photo")?.text("sourcePath"), 1)
                    ?: image("fcp", cover?.text("mobilePath"), 1),
                poster = image("fpo", data.optJSONObject("poster")?.text("path"), 3),
                year = data.optInt("year").takeIf { it > 1800 },
                runtime = data.optInt("duration").takeIf { it > 0 },
                genres = data.names("genres") { it.optJSONObject("name")?.text("text") },
                directors = data.names("directors") { it.text("name") },
                cast = data.names("mainCast") { it.text("name") },
            )
        }.getOrNull()
    }

    private fun JSONObject.text(field: String): String? = if (isNull(field)) null else optString(field).trim().takeIf(String::isNotEmpty)

    private fun JSONObject.names(field: String, name: (JSONObject) -> String?): List<String> {
        val entries = optJSONArray(field) ?: return emptyList()
        return (0 until entries.length()).mapNotNull { entries.optJSONObject(it)?.let(name) }
    }

    private fun image(folder: String, path: String?, size: Int): String? = path?.takeIf(CDN_IMAGE_PATH::matches)
        ?.let { "https://fwcdn.pl/$folder${it.replace("$", size.toString())}" }

    fun videosUrl(hit: Hit, year: Int?, tv: Boolean): String {
        val kind = if (tv) "serial" else "film"
        val title = java.net.URLEncoder.encode(hit.title, "UTF-8")
        // Filmweb redirects the slug and year to the canonical page for this ID.
        return "$SITE/$kind/$title-${hit.year ?: year ?: 1900}-${hit.id}/video"
    }

    fun trailerPages(html: String): List<String> = TRAILER_LINK.findAll(html).map { it.groupValues[1] }
        .map { if (it.startsWith('/')) "$SITE$it" else it }.distinct().toList()

    fun validTrailerMedia(url: String?): Boolean = url != null && CDN_VIDEO.matches(url)

    /** The public video page publishes its own MP4 address in Open Graph metadata. */
    fun trailerMedia(html: String?): String? = html?.let {
        META_TAG.findAll(it).firstNotNullOfOrNull { tag ->
            val attrs = META_ATTR.findAll(tag.value).associate { attr ->
                attr.groupValues[1].lowercase() to attr.groupValues[2].ifEmpty { attr.groupValues[3] }
            }
            attrs["content"].takeIf { url ->
                attrs["property"] in setOf("og:video", "og:video:url", "og:video:secure_url") && validTrailerMedia(url)
            }
        }
    }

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
