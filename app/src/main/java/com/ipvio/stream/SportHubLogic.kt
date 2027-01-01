package com.ipvio.stream

/** T-049d, T-390, T-403: tabs and overview sections of the Sports Hub (pure logic, no Android imports, covered by JVM tests). */
object SportHubLogic {
    /** Number of stored tab indices (protected: `ipvio_sportset` keys `start` and `hidden`). */
    const val TAB_COUNT = 8

    /**
     * T-403: the eight tabs. [index] is the value stored in `ipvio_sportset` (the same meaning as in every earlier version),
     * [id] a fixed name for settings that order or hide tabs.
     */
    enum class Tab(val index: Int, val id: String) {
        OVERVIEW(0, "overview"), LIVE(1, "live"), SCHEDULE(2, "schedule"), LEAGUES(3, "leagues"), TEAMS(4, "teams"),
        FAVORITES(5, "favorites"), CHANNELS(6, "channels"), ARCHIVE(7, "archive")
    }

    /** Screen order of the tabs in the view "Classic"; also the neighbours a stored order is completed with ([order]). */
    val TABS: List<Tab> = listOf(Tab.OVERVIEW, Tab.LIVE, Tab.SCHEDULE, Tab.LEAGUES, Tab.TEAMS, Tab.FAVORITES, Tab.CHANNELS, Tab.ARCHIVE)

    /** T-749: screen order of the tabs in the new view: what is followed first, what is looked up behind it. */
    val NEW_TABS: List<Tab> = listOf(Tab.OVERVIEW, Tab.LIVE, Tab.SCHEDULE, Tab.FAVORITES, Tab.LEAGUES, Tab.TEAMS, Tab.CHANNELS, Tab.ARCHIVE)

    /** T-749: the view of the hub (key `look` of `ipvio_sportset`): the frame with two lines on every tab, or the hub as it was before. */
    enum class Look(val id: Int, val tabs: List<Tab>) { NEW(0, NEW_TABS), CLASSIC(1, TABS) }

    /** The view of a stored value; a missing or unknown one is the new view. */
    fun lookOf(id: Int): Look = Look.entries.firstOrNull { it.id == id } ?: Look.NEW

    /**
     * T-403: the parts of the overview, in screen order, each with a fixed [id]. [optional] (T-749, step 4): only in the new view and off until the
     * user switches it on ([offWith]).
     */
    enum class Section(val id: String, val optional: Boolean = false) {
        FEATURED("featured"), EXCITING("exciting"), LIVE("live"), UPCOMING("upcoming"), AGAIN("again", true), FINALS("finals"),
        CHANNELS("channels", true), TABLE("table", true), NEWS("news")
    }

    val SECTIONS: List<Section> = Section.entries

    /** T-749: ids of the optional parts: what is off in a hub nobody changed. */
    val OPTIONAL: Set<String> = SECTIONS.filter { it.optional }.map { it.id }.toSet()

    /** T-749 (step 4): what stands on a tab of the frame (key `navLabel`). */
    enum class NavLabel(val id: Int) { BOTH(0), TEXT(1), ICON(2) }

    /** T-749 (step 4): what the games of a list are grouped by (key `group`). */
    enum class Group(val id: Int) { COMPETITION(0), TIME(1), SPORT(2) }

    /** T-749 (step 4): a game as the two lines of a scoreboard or in one line (key `rowStyle`). */
    enum class RowStyle(val id: Int) { BOARD(0), LINE(1) }

    /** T-749 (step 4): columns of the lists (key `cols`) and games per part of the overview (key `sectionCount`); 0 = automatic. */
    val COLUMNS: List<Int> = listOf(0, 1, 2)
    val COUNTS: List<Int> = listOf(0, 3, 5, 8)

    fun navLabelOf(id: Int): NavLabel = NavLabel.entries.firstOrNull { it.id == id } ?: NavLabel.BOTH
    fun groupOf(id: Int): Group = Group.entries.firstOrNull { it.id == id } ?: Group.COMPETITION
    fun rowStyleOf(id: Int): RowStyle = RowStyle.entries.firstOrNull { it.id == id } ?: RowStyle.BOARD
    fun columnsOf(n: Int): Int = if (n in COLUMNS) n else 0
    fun countOf(n: Int): Int = if (n in COUNTS) n else 0

    /** The tab of a stored index; an unknown one opens the overview. */
    fun tabOf(index: Int): Tab = Tab.entries.firstOrNull { it.index == index } ?: Tab.OVERVIEW

    /** Tabs that are shown, in the chosen [order]. At least one stays: if all were hidden, all are shown. */
    fun visible(hidden: Set<Int>, order: List<Tab> = TABS): List<Tab> = order.filter { it.index !in hidden }.ifEmpty { order }

    /** The tab to open: [tab] if it is shown, otherwise the first shown one. */
    fun resolve(tab: Tab, hidden: Set<Int>, order: List<Tab> = TABS): Tab = visible(hidden, order).let { if (tab in it) tab else it.first() }

    /** The tab row: the shown tabs, plus [open] while a link inside the hub has opened a hidden one (it needs a tab for the focus). */
    fun tabRow(hidden: Set<Int>, open: Tab, order: List<Tab> = TABS): List<Tab> = visible(hidden, order).let { v -> order.filter { it in v || it == open } }

    /** May the tab be switched off? The last shown one stays. */
    fun canHide(hidden: Set<Int>, tab: Tab): Boolean = tab.index in hidden || visible(hidden).size > 1

    /** The stored set after switching [tab] on or off. */
    fun withTab(hidden: Set<Int>, tab: Tab, shown: Boolean): Set<Int> = if (shown) hidden - tab.index else hidden + tab.index

    fun encode(hidden: Set<Int>): String = hidden.filter { it in 0 until TAB_COUNT }.sorted().joinToString(",")

    fun decode(text: String?): Set<Int> =
        (text ?: "").split(',').mapNotNull { it.trim().toIntOrNull() }.filter { it in 0 until TAB_COUNT }.toSet()

    /** What Back does inside the Sports Hub (T-322 maintainer request, same idea as Movies and Series: one level up at a time). */
    enum class Back { PASS, TO_TAB }

    /**
     * Back while the focus is in the hub: from the content first to the chosen tab at the top ([Back.TO_TAB]); from the tab row, or when
     * the focus is not in the hub, or a page, a menu or the quick settings are open, the hub does nothing ([Back.PASS]) and Home handles it.
     */
    fun back(hubFocused: Boolean, inTabRow: Boolean, pageOpen: Boolean, quickOpen: Boolean): Back = when {
        !hubFocused || pageOpen || quickOpen || inTabRow -> Back.PASS
        else -> Back.TO_TAB
    }

    /** Is the sport (key) one the user follows? An empty selection means all sports. */
    fun sportShown(selected: Set<String>, sport: String): Boolean = selected.isEmpty() || sport in selected

    // ───────── T-404: the user's own layout ─────────

    /** Size of everything on the tabs of the hub; [id] is the stored value. */
    enum class Density(val id: Int, val scale: Float) { COMPACT(0, 1f), NORMAL(1, 1.15f), LARGE(2, 1.3f) }

    fun densityOf(id: Int): Density = Density.entries.firstOrNull { it.id == id } ?: Density.COMPACT

    /**
     * Everything the user arranges in "Customize Sports Hub", as one value (undo, reset, preview). The defaults are the hub as it
     * comes. [ownOrder] and [sectionOrder] are complete lists, [hidden] holds tab indices, [sectionsOff] section ids.
     */
    data class Layout(
        /** T-749: the order the user chose, the same in both views; null = none, the order of the view applies. */
        val ownOrder: List<Tab>? = null,
        val hidden: Set<Int> = emptySet(),
        val start: Int = 0,
        val sectionOrder: List<Section> = SECTIONS,
        val sectionsOff: Set<String> = OPTIONAL,
        /** "Today for you" beside the featured game. */
        val yours: Boolean = true,
        val density: Int = 0,
        val crests: Boolean = true,
        val channel: Boolean = true,
        val league: Boolean = true,
        /** T-749: stored value of the view ([lookOf]). */
        val look: Int = Look.NEW.id,
        /** T-749 (step 4): only the new view uses these ([NavLabel], [COLUMNS], [Group], [RowStyle], [COUNTS]); 0 = the hub as it comes. */
        val navLabel: Int = 0,
        val cols: Int = 0,
        val group: Int = 0,
        val rowStyle: Int = 0,
        val sectionCount: Int = 0
    ) {
        val tabOrder: List<Tab> get() = ownOrder ?: lookOf(look).tabs
        /** The tab the hub opens with. */
        val startTab: Tab get() = resolve(tabOf(start), hidden, tabOrder)
        val tabs: List<Tab> get() = visible(hidden, tabOrder)
        /** The parts the view offers, in order: "Classic" has no optional ones. */
        val offered: List<Section> get() = sectionOrder.filter { !it.optional || lookOf(look) == Look.NEW }
        /** The parts of the overview that are shown, in order. */
        val sections: List<Section> get() = offered.filter { it.id !in sectionsOff }
    }

    /**
     * A stored order: the known ids of [text] in their order, unknown ones (a newer version) are dropped, and every missing one (an older
     * backup, a new entry) goes behind the entry that stands before it by default, or to the front.
     */
    fun <T : Any> order(text: String?, all: List<T>, id: (T) -> String): List<T> {
        val out = (text ?: "").split(',').mapNotNull { n -> all.firstOrNull { id(it) == n.trim() } }.distinct().toMutableList()
        all.forEachIndexed { i, x -> if (x !in out) out.add(if (i == 0) 0 else out.indexOf(all[i - 1]) + 1, x) }
        return out
    }

    fun tabOrder(text: String?): List<Tab> = order(text, TABS) { it.id }

    /** T-749: the stored order of the user, or null when none is stored (or nothing in it is known). */
    fun ownOrder(text: String?): List<Tab>? =
        if ((text ?: "").split(',').any { n -> TABS.any { it.id == n.trim() } }) tabOrder(text) else null

    /** T-749: what is stored for [own]; empty = no order of the user's own. */
    fun encodeOrder(own: List<Tab>?): String = own.orEmpty().joinToString(",") { it.id }

    fun sectionOrder(text: String?): List<Section> = order(text, SECTIONS) { it.id }

    fun sectionsOff(text: String?): Set<String> = (text ?: "").split(',').map { it.trim() }.filter { n -> SECTIONS.any { it.id == n } }.toSet()

    /**
     * T-749 (step 4): the parts that are off: the stored ones ([off]) and every optional part the stored order [sections] does not name. So an
     * optional part stays off for everyone whose order, hidden parts or backup are older than it; no key of its own is needed.
     */
    fun offWith(off: String?, sections: String?): Set<String> = sectionsOff(off) + (OPTIONAL - sectionsOff(sections))

    /** T-749: [order] after moving [s] by [delta] among the parts the page offers; the others keep their places. */
    fun moveSection(order: List<Section>, offered: List<Section>, s: Section, delta: Int): List<Section> {
        val moved = StudioLogic.moveShown(offered.map { it.id }, s.id, delta, fixedFirst = false).map { id -> offered.first { it.id == id } }.iterator()
        return order.map { if (it in offered) moved.next() else it }
    }

    /**
     * T-749 (step 4): a set of values for the overview and the lists, chosen in one go. Nothing of it is stored: it writes the same values the rows
     * of the studio write. Tabs, start tab, size, what stands on a tab and in a game line stay as they are.
     */
    enum class Arrangement(val on: List<Section>, val group: Group = Group.COMPETITION, val rowStyle: RowStyle = RowStyle.BOARD, val count: Int = 0) {
        EVERYTHING(SECTIONS),
        LIVE_FIRST(listOf(Section.EXCITING, Section.LIVE, Section.UPCOMING, Section.CHANNELS, Section.FINALS), count = 8),
        MY_TEAMS(listOf(Section.FEATURED, Section.TABLE, Section.EXCITING, Section.LIVE, Section.UPCOMING, Section.FINALS, Section.NEWS), count = 5),
        TV_GUIDE(listOf(Section.CHANNELS, Section.LIVE, Section.UPCOMING, Section.AGAIN, Section.FINALS), Group.TIME, RowStyle.LINE, 8)
    }

    fun arrange(a: Arrangement, l: Layout): Layout = l.copy(
        sectionOrder = a.on + SECTIONS.filter { it !in a.on }, sectionsOff = SECTIONS.filter { it !in a.on }.map { it.id }.toSet(),
        yours = true, cols = 0, group = a.group.id, rowStyle = a.rowStyle.id, sectionCount = a.count
    )

    /** The arrangement whose values [l] has, or null for a hub of the user's own. */
    fun arrangementOf(l: Layout): Arrangement? = Arrangement.entries.firstOrNull { arrange(it, l) == l }

    /** Does [l] have the values of a hub nobody changed wherever an arrangement writes? */
    fun asItComes(l: Layout): Boolean =
        l == l.copy(sectionOrder = SECTIONS, sectionsOff = OPTIONAL, yours = true, cols = 0, group = 0, rowStyle = 0, sectionCount = 0)

    /** Where a row of the studio points the preview: a tab, a part of the overview or the start tab. */
    fun tabKey(t: Tab): String = "tab:" + t.id
    fun sectionKey(s: Section): String = "sec:" + s.id
    const val START_KEY = "start"

    /** The tab the preview shows for the marked row: that tab (or the first shown one if it is off), else the overview. */
    fun previewTab(key: String?, l: Layout): Tab = when {
        key == null || key.startsWith("sec:") -> Tab.OVERVIEW
        key == START_KEY -> l.startTab
        else -> resolve(Tab.entries.firstOrNull { tabKey(it) == key } ?: Tab.OVERVIEW, l.hidden, l.tabOrder)
    }

    // ───────── T-403: choice of several sports ─────────

    /**
     * The choice after a press on one sport. Empty = "All sports", its own state: from there the first sport is the only one, more are
     * added, removing the last returns to all, and ticking every sport of [all] is "All sports" again.
     */
    fun toggleSport(selected: Set<String>, sport: String, all: Collection<String>): Set<String> {
        val next = if (sport in selected) selected - sport else selected + sport
        return if (all.isNotEmpty() && next.containsAll(all)) emptySet() else next
    }

    /** Stored value of the sport choice (key `sports`); empty = all. */
    fun encodeSports(selected: Set<String>): String = selected.sorted().joinToString(",")

    /** A single sport written alone is read as a choice of one; unknown names are dropped. */
    fun decodeSports(text: String?, known: Collection<String>): Set<String> =
        (text ?: "").split(',').map { it.trim() }.filter { it in known }.toSet()

    /**
     * The sports a channel stands under in "All sports channels": the one its name or group says and the ones of its shows; [other] only
     * when neither names one, so every channel is found somewhere.
     */
    fun channelSports(named: String, shows: Collection<String>, other: String): Set<String> =
        (shows + named).filter { it != other }.toSet().ifEmpty { setOf(other) }
}
