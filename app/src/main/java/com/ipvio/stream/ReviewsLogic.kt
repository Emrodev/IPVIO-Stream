package com.ipvio.stream

import org.json.JSONObject

/** Reviews of a title from TMDB (pure logic: reading the answer, shortening, order). */
object ReviewsLogic {
    class Review(val author: String, val rating: Double?, val date: String, val text: String, val url: String?)

    /** At most this many characters per review in the list; the rest is behind "Read more". */
    const val SHORT = 600

    fun parse(body: String?): List<Review> {
        if (body.isNullOrBlank()) return emptyList()
        return runCatching {
            val a = JSONObject(body).optJSONArray("results") ?: return emptyList()
            (0 until a.length()).mapNotNull { i ->
                val o = a.optJSONObject(i) ?: return@mapNotNull null
                val text = o.optString("content").trim()
                if (text.isEmpty()) return@mapNotNull null
                val d = o.optJSONObject("author_details")
                Review(
                    author = o.optString("author").ifBlank { d?.optString("username") ?: "" }.ifBlank { "TMDB" },
                    rating = d?.optDouble("rating")?.takeIf { !it.isNaN() && it > 0 },
                    date = o.optString("created_at").take(10),
                    text = clean(text),
                    url = o.optString("url").takeIf { it.startsWith("http") },
                )
            }.sortedByDescending { it.date }
        }.getOrDefault(emptyList())
    }

    /** TMDB reviews are written in Markdown; the few marks that occur get in the way on a TV. */
    fun clean(t: String): String = t
        .replace(Regex("""\r\n?"""), "\n")
        .replace(Regex("""!?\[([^]]*)]\([^)]*\)"""), "$1")
        .replace(Regex("""[*_]{1,3}(?=\S)([^*_]+)(?<=\S)[*_]{1,3}"""), "$1")
        .replace(Regex("""<[^>]+>"""), "")
        .replace(Regex("""\n{3,}"""), "\n\n")
        .trim()

    fun short(t: String, max: Int = SHORT): String =
        if (t.length <= max) t else t.take(t.lastIndexOf(' ', max).takeIf { it > max / 2 } ?: max).trimEnd() + " …"
}
