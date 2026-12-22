package com.ipvio.stream

/** T-049d, T-390: the areas of the Sports Hub (pure logic, no Android imports, covered by JVM tests). */
object SportHubLogic {
    /**
     * Stored tab indices of the eight tabs before T-390 (protected: `ipvio_sportset` keys `start` and `hidden` keep these meanings):
     * 0 Overview, 1 Live, 2 Schedule, 3 Leagues, 4 Teams, 5 Favorites, 6 Channels, 7 Archive.
     */
    const val TAB_COUNT = 8

    /**
     * T-390: the four areas on screen, in screen order. [tabs] = the stored indices whose content the area shows, [stored] = the index that is
     * written when the area is chosen as the start area, so an older version of the app opens a fitting tab.
     */
    enum class Area(val tabs: Set<Int>, val stored: Int) {
        TODAY(setOf(0, 1), 0), SCHEDULE(setOf(2, 7), 2), MINE(setOf(3, 4, 5), 5), CHANNELS(setOf(6), 6)
    }

    /** T-390: a list one level below its area: all running games (Today), all leagues and the team search (My teams & leagues). */
    enum class Sub(val area: Area) { LIVE(Area.TODAY), LEAGUES(Area.MINE), TEAMS(Area.MINE) }

    /** The area that shows the content of the stored tab [tab]; an unknown index opens Today. */
    fun areaOf(tab: Int): Area = Area.entries.firstOrNull { tab in it.tabs } ?: Area.TODAY

    /** An area is hidden only when all of its old tabs are hidden, so nothing disappears that was still visible before. */
    fun isHidden(area: Area, hidden: Set<Int>): Boolean = hidden.containsAll(area.tabs)

    /** Areas that are shown, in screen order. At least one stays: if all were hidden, all are shown. */
    fun visible(hidden: Set<Int>): List<Area> = Area.entries.filter { !isHidden(it, hidden) }.ifEmpty { Area.entries }

    /** The area to open: [area] if it is shown, otherwise the first shown one. */
    fun resolve(area: Area, hidden: Set<Int>): Area = visible(hidden).let { if (area in it) area else it.first() }

    /** The tab row: the shown areas, plus [open] while a link inside the hub has opened a hidden one (it needs a tab for the focus). */
    fun tabRow(hidden: Set<Int>, open: Area): List<Area> = visible(hidden).let { v -> Area.entries.filter { it in v || it == open } }

    /** The stored set after switching [area] on or off: all old tabs of the area change together, the other numbers stay. */
    fun withArea(hidden: Set<Int>, area: Area, shown: Boolean): Set<Int> = if (shown) hidden - area.tabs else hidden + area.tabs

    fun encode(hidden: Set<Int>): String = hidden.filter { it in 0 until TAB_COUNT }.sorted().joinToString(",")

    fun decode(text: String?): Set<Int> =
        (text ?: "").split(',').mapNotNull { it.trim().toIntOrNull() }.filter { it in 0 until TAB_COUNT }.toSet()

    /** What Back does inside the Sports Hub (T-322 maintainer request, same idea as Movies and Series: one level up at a time). */
    enum class Back { PASS, TO_TAB, CLOSE_SUB }

    /**
     * Back while the focus is in the hub: from the content first to the chosen tab at the top ([Back.TO_TAB]); in a list below an area
     * ([Sub]) first back to the area ([Back.CLOSE_SUB]); from the tab row, or when the focus is not in the hub, or a page, a menu or the
     * quick settings are open, the hub does nothing ([Back.PASS]) and Home handles it (sidebar).
     */
    fun back(hubFocused: Boolean, inTabRow: Boolean, pageOpen: Boolean, quickOpen: Boolean, subOpen: Boolean): Back = when {
        !hubFocused || pageOpen || quickOpen -> Back.PASS
        subOpen -> Back.CLOSE_SUB
        inTabRow -> Back.PASS
        else -> Back.TO_TAB
    }

    /** Is the sport (key) one the user follows? An empty selection means all sports. */
    fun sportShown(selected: Set<String>, sport: String): Boolean = selected.isEmpty() || sport in selected
}
