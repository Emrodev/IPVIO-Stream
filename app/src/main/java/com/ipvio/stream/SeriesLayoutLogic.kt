package com.ipvio.stream

/**
 * T-717: the three layouts of the series page on TV (Settings > View > "Series page"), stored as `look_series`. Pure Kotlin without Android imports, so a
 * JVM test covers it.
 */
object SeriesLayoutLogic {
    /** Info and buttons left, seasons and episodes right (T-380). The default. */
    const val COLUMNS = 0
    /** The page before T-380: info on top, below it the seasons as a list on the left and the episodes with large pictures. */
    const val CLASSIC = 1
    /** Info on top, below it one season as a row of episode cards; Up and Down change the season. */
    const val CARDS = 2

    /** German keys (dictionary) of the names, by value. */
    val NAMES = listOf("Zwei Spalten", "Klassisch", "Folgenkarten")

    fun sanitize(stored: Int): Int = if (stored in NAMES.indices) stored else COLUMNS

    /**
     * Layout of a page. Phone and tablet keep their page. [embedded]: the strip of the cinema view keeps the look it has
     * (T-496); with another layout a series opens as a page of its own there ([ownPage]).
     */
    fun of(chosen: Int, series: Boolean, touch: Boolean, embedded: Boolean): Int =
        if (!series || touch || embedded) COLUMNS else sanitize(chosen)

    /** Cinema view: a series opens as a full page instead of unfolding in the view. */
    fun ownPage(chosen: Int, series: Boolean, touch: Boolean): Boolean = of(chosen, series, touch, embedded = false) != COLUMNS

    enum class Press { UP, DOWN, BACKWARD, FORWARD }

    /** What a key does on an episode card. MOVE = the usual way to the neighbour in that direction. */
    enum class Step { MOVE, PREVIOUS, NEXT, BUTTONS, STAY }

    /**
     * Up and Down: the season before and after (a long season: its sections first). Above the first one are the buttons, below
     * the last one cast and similar titles. [Press.BACKWARD] (Left) on the first card goes to the buttons at once, so the way
     * there does not lead through all seasons.
     */
    fun step(key: Press, card: Int, cards: Int, section: Int, sections: Int, season: Int, seasons: Int): Step = when (key) {
        Press.UP -> if (section > 0 || season > 0) Step.PREVIOUS else Step.MOVE
        Press.DOWN -> if (section < sections - 1 || season < seasons - 1) Step.NEXT else Step.MOVE
        Press.BACKWARD -> if (card == 0) Step.BUTTONS else Step.MOVE
        Press.FORWARD -> if (card >= cards - 1) Step.STAY else Step.MOVE
    }
}
