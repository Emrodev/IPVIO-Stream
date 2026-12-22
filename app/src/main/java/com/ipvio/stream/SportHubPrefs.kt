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
    /** Stored tab index whose area is shown when the hub is opened for the first time in a session ([SportHubLogic.areaOf]). */
    var startTab by mutableStateOf(0)
        private set
    val hiddenTabs = mutableStateListOf<Int>()
    /** T-262f (D5): "Hide results": finished games show "– : –" instead of the score (new key `hideResults`, additive, off by default). */
    var hideResults by mutableStateOf(false)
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
    }

    fun setHideResults(c: Context, v: Boolean) { init(c); hideResults = v; prefs(c).edit().putBoolean("hideResults", v).apply() }
    fun setJump(c: Context, v: Boolean) { init(c); jumpOnAlert = v; prefs(c).edit().putBoolean("jump", v).apply() }
    /** T-390: the start area is written as an old tab index, so an older version of the app understands it. */
    fun setStart(c: Context, area: SportHubLogic.Area) { init(c); startTab = area.stored; prefs(c).edit().putInt("start", startTab).apply() }
    fun startArea(): SportHubLogic.Area = SportHubLogic.resolve(SportHubLogic.areaOf(startTab), hidden())
    fun showArea(c: Context, area: SportHubLogic.Area, shown: Boolean) {
        init(c)
        val next = SportHubLogic.withArea(hidden(), area, shown)
        hiddenTabs.clear(); hiddenTabs.addAll(next)
        prefs(c).edit().putString("hidden", SportHubLogic.encode(next)).apply()
    }
    fun hidden(): Set<Int> = hiddenTabs.toSet()
}
