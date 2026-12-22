package com.ipvio.stream

/**
 * T-402: keys and the growing row of the episode list on the detail page. Pure Kotlin without Android imports, so a JVM test
 * covers it.
 */
object EpisodeNavLogic {
    /** The focused row grows only after the cursor rested this long, so a held Down key scrolls without rows opening. */
    const val EXPAND_DELAY_MS = 350L

    /** What Left does in the episode list. Right always goes on: next section, at the end of the season the next season. */
    enum class Left { PREVIOUS_SECTION, PREVIOUS_SEASON, SEASONS }

    /**
     * Left goes back a section as before. On the first episode of a season (where Right lands) it goes back a season, the mirror
     * of Right. Everywhere else, and in the first season, it goes to the season buttons as before.
     */
    fun left(sectionIndex: Int, rowInSection: Int, seasonIndex: Int): Left = when {
        sectionIndex > 0 -> Left.PREVIOUS_SECTION
        rowInSection == 0 && seasonIndex > 0 -> Left.PREVIOUS_SEASON
        else -> Left.SEASONS
    }

    /** A row without a description has nothing more to show and keeps its height. */
    fun canExpand(overview: String?): Boolean = !overview.isNullOrBlank()

    /** Key (dictionary) of the second part of the key hint: what Right does here; null = nothing to go to. */
    fun rightHint(sections: Int, seasons: Int): String? = when {
        sections > 1 -> "Rechts: nächster Abschnitt"
        seasons > 1 -> "Rechts: nächste Staffel"
        else -> null
    }
}
