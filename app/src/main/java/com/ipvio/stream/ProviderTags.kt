package com.ipvio.stream

/**
 * Provider tags at the start of a title ("NF - …", "A+ | …"): the built-in list plus the user's own entries
 * (Settings: "Own provider tags"). They are hidden in the shown name and left out of the TMDB search.
 */
object ProviderTags {
    /** Entries of the setting: comma or line separated, 2 to 4 characters, letters, digits and "+". */
    fun parse(raw: String): List<String> =
        raw.split(',', '\n', ' ').map { it.trim().uppercase() }
            .filter { it.length in 2..4 && it.all { c -> c.isLetterOrDigit() || c == '+' } }
            .distinct()

    fun apply(raw: String) {
        LangTagLogic.providerTags = (LangTagLogic.PROVIDER_DEFAULTS + parse(raw)).toSet()
    }
}
