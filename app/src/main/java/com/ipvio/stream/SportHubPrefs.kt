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
    /** T-262f (D5): "Hide results": finished games show "– : –" instead of the score (new key `hideResults`, additive, off by default). */
    var hideResults by mutableStateOf(false)
        private set
    /** T-403: chosen sports of the hub (new key `sports`, additive); empty = all. */
    var sports by mutableStateOf<Set<String>>(emptySet())
        private set
    private var inited = false
    private fun prefs(c: Context) = Profiles.sp(c, "ipvio_sportset")

    fun init(c: Context) {
        if (inited) return
        inited = true
        val p = prefs(c)
        jumpOnAlert = p.getBoolean("jump", true)
        hideResults = p.getBoolean("hideResults", false)
        startTab = p.getInt("start", 0).coerceIn(0, SportHubLogic.TAB_COUNT - 1)
        hiddenTabs.clear(); hiddenTabs.addAll(SportHubLogic.decode(p.getString("hidden", "")))
        sports = SportHubLogic.decodeSports(p.getString("sports", ""), SPORT_KEYS)
    }

    fun setHideResults(c: Context, v: Boolean) { init(c); hideResults = v; prefs(c).edit().putBoolean("hideResults", v).apply() }
    fun setJump(c: Context, v: Boolean) { init(c); jumpOnAlert = v; prefs(c).edit().putBoolean("jump", v).apply() }
    fun setStart(c: Context, tab: SportHubLogic.Tab) { init(c); startTab = tab.index; prefs(c).edit().putInt("start", startTab).apply() }
    fun startingTab(): SportHubLogic.Tab = SportHubLogic.resolve(SportHubLogic.tabOf(startTab), hidden())
    fun showTab(c: Context, tab: SportHubLogic.Tab, shown: Boolean) {
        init(c)
        val next = SportHubLogic.withTab(hidden(), tab, shown)
        hiddenTabs.clear(); hiddenTabs.addAll(next)
        prefs(c).edit().putString("hidden", SportHubLogic.encode(next)).apply()
    }
    fun pickSports(c: Context, v: Set<String>) { init(c); sports = v; prefs(c).edit().putString("sports", SportHubLogic.encodeSports(v)).apply() }
    fun hidden(): Set<Int> = hiddenTabs.toSet()

    /** Keys a stored sport choice may name: the sports of the results service and "other" (shows of the TV guide). */
    val SPORT_KEYS: List<String> get() = SportData.SPORTS.map { it.key } + SPORT_OTHER
}

/** T-403: key of the sports the results service does not know (TV guide shows and channels). */
internal const val SPORT_OTHER = "other"
