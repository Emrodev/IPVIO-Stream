package com.ipvio.stream

/** T-049d: tab choice of the Sports Hub (pure logic, no Android imports, covered by JVM tests). */
object SportHubLogic {
    /**
     * Stored tab indices (protected: `ipvio_sportset` keys `start` and `hidden` keep these meanings):
     * 0 Overview, 1 Live, 2 Schedule, 3 Leagues, 4 Teams, 5 Favorites, 6 Channels, 7 Archive (T-262a, new).
     */
    const val TAB_COUNT = 8
    const val ARCHIVE = 7

    /** T-262: the Archive tab has no content yet (step 7 of the plan); until then it is never shown. */
    const val ARCHIVE_READY = false

    /** Order of the tabs on screen. The Archive sits after Schedule although its stored index is 7. */
    val ORDER: List<Int> = listOf(0, 1, 2, 7, 3, 4, 5, 6)

    /** Tabs that exist in this version, in screen order. */
    fun available(): List<Int> = ORDER.filter { it != ARCHIVE || ARCHIVE_READY }

    /** Tabs that are shown, in screen order. At least one stays: if all were hidden, all are shown. */
    fun visible(hidden: Set<Int>): List<Int> =
        available().filter { it !in hidden }.ifEmpty { available() }

    /** The tab to open: [tab] if it is shown, otherwise the first shown one. */
    fun resolve(tab: Int, hidden: Set<Int>): Int = visible(hidden).let { if (tab in it) tab else it.first() }

    fun encode(hidden: Set<Int>): String = hidden.filter { it in 0 until TAB_COUNT }.sorted().joinToString(",")

    fun decode(text: String?): Set<Int> =
        (text ?: "").split(',').mapNotNull { it.trim().toIntOrNull() }.filter { it in 0 until TAB_COUNT }.toSet()

    /** Is the sport (key) one the user follows? An empty selection means all sports. */
    fun sportShown(selected: Set<String>, sport: String): Boolean = selected.isEmpty() || sport in selected
}
