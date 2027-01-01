package com.ipvio.stream

/** T-768: which language a trailer is asked for, and whether a stored choice still stands. Pure logic, no Android, testable. */
object TrailerLangLogic {
    /** [setting] is the stored choice, "" (or a code the app does not offer) = like the app language. */
    fun wanted(setting: String, app: String): String = setting.takeIf { it in I18nCore.CODES } ?: app

    /** TMDB's `include_video_language`: the chosen, English and the original language of the title, and videos without one. */
    fun videoLanguages(wanted: String, original: String?): String =
        (listOfNotNull(wanted, "en", original?.lowercase()?.takeIf { Regex("^[a-z]{2}$").matches(it) }).distinct() + "null").joinToString(",")

    /**
     * True when the stored trailer can be used. [storedFor] = the language it was chosen for. Entries from before have none:
     * they were chosen for the app language [app] without the season videos, so only a series whose trailer is not in that
     * language is asked once again, and only when the trailer is about to be shown ([needTrailer]), not while browsing.
     */
    fun fits(storedFor: String?, wanted: String, app: String, trailerLang: String?, isTv: Boolean, needTrailer: Boolean): Boolean = when {
        storedFor != null -> storedFor == wanted
        wanted != app -> false
        else -> !needTrailer || !isTv || trailerLang.equals(wanted, ignoreCase = true)
    }
}
