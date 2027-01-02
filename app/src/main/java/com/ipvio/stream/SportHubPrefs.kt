package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf

/**
 * T-049d: settings of the Sports Hub (Settings > Sports Hub), per profile, file `ipvio_sportset` (new, additive).
 * Which leagues are on lives in [SportLeagues]; favourite sports in [SportHubFavs].
 */
object SportHubPrefs {
    /** OK on a goal or kick-off alert jumps to a channel that shows the game. */
    var jumpOnAlert by mutableStateOf(true)
        private set
    /** Stored index of the tab that is shown when the hub is opened for the first time in a session ([SportHubLogic.tabOf]). */
    var startTab by mutableStateOf(0)
        private set
    val hiddenTabs = mutableStateListOf<Int>()
    /** T-404: the user's own order, parts, size and line content (new keys, all additive; see [SportHubLogic.Layout]). */
    private var ownOrder by mutableStateOf<List<SportHubLogic.Tab>?>(null)
    val tabOrder: List<SportHubLogic.Tab> get() = ownOrder ?: SportHubLogic.lookOf(look).tabs
    /** T-749: the view of the hub (new key `look`, additive, 0 = new, 1 = "Classic"; see [SportHubLogic.Look]). */
    var look by mutableStateOf(SportHubLogic.Look.NEW.id)
        private set
    var sectionOrder by mutableStateOf(SportHubLogic.SECTIONS)
        private set
    var sectionsOff by mutableStateOf(SportHubLogic.OPTIONAL)
        private set
    var yours by mutableStateOf(true)
        private set
    var density by mutableStateOf(0)
        private set
    var rowCrests by mutableStateOf(true)
        private set
    var rowChannel by mutableStateOf(true)
        private set
    var rowLeague by mutableStateOf(true)
        private set
    /** T-749 (step 4): new keys `navLabel`, `cols`, `group`, `rowStyle`, `sectionCount` (additive, 0 = the hub as it comes); used in the new view only. */
    var navLabel by mutableStateOf(0)
        private set
    var cols by mutableStateOf(0)
        private set
    var group by mutableStateOf(0)
        private set
    var rowStyle by mutableStateOf(0)
        private set
    var sectionCount by mutableStateOf(0)
        private set
    /** T-262f (D5): "Hide results": finished games show "– : –" instead of the score (new key `hideResults`, additive, off by default). */
    var hideResults by mutableStateOf(false)
        private set
    /** T-742: games whose result the viewer asked to see on their page. Memory only, so it lasts until the app is closed. */
    private val shownResults = mutableStateListOf<String>()
    fun revealed(key: String): Boolean = key in shownResults
    fun reveal(key: String) { if (key !in shownResults) shownResults.add(key) }
    /** T-713: the drawn field of a running football game (new key `field`, additive, on by default). */
    var showField by mutableStateOf(true)
        private set
    /** T-403: chosen sports of the hub (new key `sports`, additive); empty = all. */
    var sports by mutableStateOf<Set<String>>(emptySet())
        private set
    /** T-743: "On my channels" in the filter of the hub as the user chose it (new key `mine`, additive, off by default). */
    var onMine by mutableStateOf(false)
        private set
    /** T-753: "In my languages" (new key `mineLang`, additive, off by default). */
    var mineLang by mutableStateOf(false)
        private set
    /** T-754: the saved filters (new key `filters`, additive, see [SportSavedFilterLogic]). The user's own data: "Reset all settings" keeps them. */
    var savedFilters by mutableStateOf<List<SportSavedFilterLogic.Saved>>(emptyList())
        private set
    /** Only games with a channel: chosen itself, or included in [mineLang]. */
    var mine: Boolean
        get() = onMine || mineLang
        private set(v) { onMine = v }
    private var inited = false
    private fun prefs(c: Context) = Profiles.sp(c, "ipvio_sportset")

    fun init(c: Context) {
        if (inited) return
        inited = true
        val p = prefs(c)
        jumpOnAlert = p.getBoolean("jump", true)
        hideResults = p.getBoolean("hideResults", false)
        showField = p.getBoolean("field", true)
        mine = p.getBoolean("mine", false)
        mineLang = p.getBoolean("mineLang", false)
        startTab = p.getInt("start", 0).coerceIn(0, SportHubLogic.TAB_COUNT - 1)
        hiddenTabs.clear(); hiddenTabs.addAll(SportHubLogic.decode(p.getString("hidden", "")))
        sports = SportHubLogic.decodeSports(p.getString("sports", ""), SPORT_KEYS)
        savedFilters = SportSavedFilterLogic.decode(p.getString("filters", ""), SPORT_KEYS)
        ownOrder = SportHubLogic.ownOrder(p.getString("taborder", ""))
        look = SportHubLogic.lookOf(p.getInt("look", 0)).id
        sectionOrder = SportHubLogic.sectionOrder(p.getString("sections", ""))
        sectionsOff = SportHubLogic.offWith(p.getString("sectionsOff", ""), p.getString("sections", ""))
        yours = p.getBoolean("yours", true)
        density = SportHubLogic.densityOf(p.getInt("density", 0)).id
        rowCrests = p.getBoolean("rowCrests", true)
        rowChannel = p.getBoolean("rowChannel", true)
        rowLeague = p.getBoolean("rowLeague", true)
        navLabel = SportHubLogic.navLabelOf(p.getInt("navLabel", 0)).id
        cols = SportHubLogic.columnsOf(p.getInt("cols", 0))
        group = SportHubLogic.groupOf(p.getInt("group", 0)).id
        rowStyle = SportHubLogic.rowStyleOf(p.getInt("rowStyle", 0)).id
        sectionCount = SportHubLogic.countOf(p.getInt("sectionCount", 0))
    }

    /** The arrangement as one value. */
    fun layout() = SportHubLogic.Layout(ownOrder, hidden(), startTab, sectionOrder, sectionsOff, yours, density, rowCrests, rowChannel, rowLeague, look, navLabel, cols, group, rowStyle, sectionCount)

    /** T-430: [l] in memory only, for [StudioTrial]; nothing is stored. */
    fun preview(l: SportHubLogic.Layout) {
        ownOrder = l.ownOrder; look = l.look; sectionOrder = l.sectionOrder; sectionsOff = l.sectionsOff; yours = l.yours
        density = l.density; rowCrests = l.crests; rowChannel = l.channel; rowLeague = l.league; startTab = l.start
        navLabel = l.navLabel; cols = l.cols; group = l.group; rowStyle = l.rowStyle; sectionCount = l.sectionCount
        hiddenTabs.clear(); hiddenTabs.addAll(l.hidden)
    }

    /** Stores [l]; the keys `start` and `hidden` are the same as before. */
    fun apply(c: Context, l: SportHubLogic.Layout) {
        init(c)
        preview(l)
        forgetHidden()
        prefs(c).edit()
            .putString("taborder", SportHubLogic.encodeOrder(l.ownOrder)).putInt("look", l.look)
            .putString("sections", l.sectionOrder.joinToString(",") { it.id })
            .putString("sectionsOff", l.sectionsOff.sorted().joinToString(","))
            .putBoolean("yours", l.yours).putInt("density", l.density)
            .putBoolean("rowCrests", l.crests).putBoolean("rowChannel", l.channel).putBoolean("rowLeague", l.league)
            .putInt("start", l.start).putString("hidden", SportHubLogic.encode(l.hidden))
            .putInt("navLabel", l.navLabel).putInt("cols", l.cols).putInt("group", l.group).putInt("rowStyle", l.rowStyle).putInt("sectionCount", l.sectionCount)
            .apply()
    }

    /** Back to the hub as it comes (sports, leagues, alerts and favorites are not touched). */
    fun resetLayout(c: Context) = apply(c, SportHubLogic.Layout())

    /** A tab that was switched off is not the one the hub comes back to. */
    private fun forgetHidden() { HubMemory.tab?.let { if (it.index in hiddenTabs) HubMemory.tab = null } }

    fun setHideResults(c: Context, v: Boolean) { init(c); hideResults = v; prefs(c).edit().putBoolean("hideResults", v).apply() }
    fun setMine(c: Context, v: Boolean) { init(c); mine = v; prefs(c).edit().putBoolean("mine", v).apply() }
    fun setMineLang(c: Context, v: Boolean) { init(c); mineLang = v; prefs(c).edit().putBoolean("mineLang", v).apply() }
    fun setShowField(c: Context, v: Boolean) { init(c); showField = v; prefs(c).edit().putBoolean("field", v).apply() }
    fun setJump(c: Context, v: Boolean) { init(c); jumpOnAlert = v; prefs(c).edit().putBoolean("jump", v).apply() }
    fun setLook(c: Context, id: Int) { init(c); look = SportHubLogic.lookOf(id).id; prefs(c).edit().putInt("look", look).apply() }
    fun setStart(c: Context, tab: SportHubLogic.Tab) { init(c); startTab = tab.index; prefs(c).edit().putInt("start", startTab).apply() }
    fun startingTab(): SportHubLogic.Tab = layout().startTab
    fun showTab(c: Context, tab: SportHubLogic.Tab, shown: Boolean) {
        init(c)
        val next = SportHubLogic.withTab(hidden(), tab, shown)
        hiddenTabs.clear(); hiddenTabs.addAll(next)
        forgetHidden()
        prefs(c).edit().putString("hidden", SportHubLogic.encode(next)).apply()
    }
    fun pickSports(c: Context, v: Set<String>) { init(c); sports = v; prefs(c).edit().putString("sports", SportHubLogic.encodeSports(v)).apply() }
    fun setSavedFilters(c: Context, v: List<SportSavedFilterLogic.Saved>) { init(c); savedFilters = v; prefs(c).edit().putString("filters", SportSavedFilterLogic.encode(v)).apply() }
    fun hidden(): Set<Int> = hiddenTabs.toSet()

    /** Keys a stored sport choice may name: the sports of the results service and "other" (shows of the TV guide). */
    val SPORT_KEYS: List<String> get() = SportData.SPORTS.map { it.key } + SPORT_OTHER
}

/** T-403: key of the sports the results service does not know (TV guide shows and channels). */
internal const val SPORT_OTHER = "other"
