package com.ipvio.stream

/**
 * T-757: when several channels show a game, the ones in the user's language come first. Pure logic, no Android imports
 * (`SportChannelLangLogicTest`).
 *
 * The languages are the codes of [LangTagLogic] ("?" = no tag). Order: the preferred languages in the order of the user, then
 * the channels without a known language, then every other language. A tag can be wrong or missing, so "unknown" stands before a
 * known foreign language. No channel is left out, and inside a group the order stays as it was.
 */
object SportChannelLangLogic {
    /** Croatian, Serbian and Bosnian: the settings name them one by one, the channel tags only as [BALKAN]. */
    private val BALKAN_PREF = setOf("hr", "sr", "bs")
    private const val BALKAN = "yu"

    /** The preferred languages ([LangMergeLogic.pref]) as channel tag codes, each once. */
    fun preferred(pref: List<String>): List<String> = pref.map { if (it in BALKAN_PREF) BALKAN else it }.distinct()

    /** Place of a channel in [lang]; smaller comes first. [preferred] as made by [preferred]. */
    fun rank(lang: String, preferred: List<String>): Int {
        val i = preferred.indexOf(lang)
        return when {
            i >= 0 -> i
            lang == LangTagLogic.UNKNOWN -> preferred.size
            else -> preferred.size + 1
        }
    }

    /** T-753: is a channel of [lang] in one of the user's languages? No language tag is no match. [preferred] as made by [preferred]. */
    fun matches(lang: String, preferred: List<String>): Boolean = lang != LangTagLogic.UNKNOWN && lang in preferred

    /** T-753: the names of the languages [preferred] ("Deutsch, English"). */
    fun names(preferred: List<String>): String = preferred.joinToString(", ") { LangTagLogic.name(it) }

    /** [hits] with the ones chosen by hand first, in their order; the rest by language. [preferred] as made by [preferred]. */
    fun <T> order(hits: List<T>, chosen: (T) -> Boolean, lang: (T) -> String, preferred: List<String>): List<T> {
        val (own, found) = hits.partition(chosen)
        return own + found.sortedBy { rank(lang(it), preferred) }
    }

    /** The name of the language of a channel for its row, or null when the channel has no language tag. */
    fun label(lang: String): String? =
        if (lang == LangTagLogic.UNKNOWN || lang == LangTagLogic.ADULT) null else LangTagLogic.name(lang)
}
