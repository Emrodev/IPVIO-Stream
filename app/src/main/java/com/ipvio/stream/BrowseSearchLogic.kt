package com.ipvio.stream

/** T-765: the search inside a title list (Movies, Series). No Android imports (JVM tests). */
object BrowseSearchLogic {
    /** Longest text the search field takes. */
    const val MAX = 40

    private val SPACES = Regex("""\s+""")

    /**
     * The test of a title for the typed [query]: every word must be in the title, compared as in the global search (case,
     * accents, punctuation and spaces do not matter). Null when the query has nothing to search for: every title stays.
     */
    fun matcher(query: String): ((String) -> Boolean)? {
        val words = query.split(SPACES).map { SearchIndex.norm(it) }.filter { it.isNotEmpty() }
        if (words.isEmpty()) return null
        return { title -> SearchIndex.norm(title).let { t -> words.all { it in t } } }
    }
}
