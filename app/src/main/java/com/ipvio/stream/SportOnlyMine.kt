package com.ipvio.stream

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * T-743: the last known channel decision of every game, for the filter "On my channels". Kept apart from the hit cache of
 * [SportWatch], which is dropped with every new guide version: a hidden game must not come back while it is searched again.
 */
internal object SportOnlyMine {
    /** [fixed] = the channels chosen by hand when [channel] was decided; another choice makes the game unknown again. */
    private class Decision(val fixed: Int, val channel: Boolean)

    private var decisions by mutableStateOf<Map<String, Decision>>(emptyMap())

    /** Changes with every new decision; lists that are built off the main thread use it as their key. */
    val version: Any get() = decisions

    /** Is [g] listed while the filter is on? Cheap, safe while composing. */
    fun shows(g: SportData.Game): Boolean {
        val fixed = SportFix.ids(g)
        return SportOnlyMineLogic.shown(
            g.state, g.start, System.currentTimeMillis() / 1000,
            decisions[g.key]?.takeIf { it.fixed == fixed.hashCode() }?.channel,
            fixed.isNotEmpty(), g.key in SportArchiveMemory.hits, g.key in SportArchiveMemory.searched
        )
    }

    fun apply(on: Boolean, games: List<SportData.Game>): List<SportData.Game> = if (on) games.filter { shows(it) } else games

    private fun guideKnown(live: List<Item>): Boolean =
        !SportOnlyMineLogic.guidePending(Xmltv.channelCount, GuideSetupLogic.loading(Xmltv.busy, Xmltv.status)) &&
            SportWatch.isScanned(live, Xmltv.channelCount)

    @Synchronized private fun put(found: Map<String, Decision>) {
        if (found.all { (k, d) -> decisions[k].let { it != null && it.fixed == d.fixed && it.channel == d.channel } }) return
        decisions = (if (decisions.size > MAX) emptyMap() else decisions) + found
    }

    /**
     * Searches the channels of [games] off the main thread, one game after the other, and stores the decisions in batches. Waits
     * for the channel match and the TV guide; until then every game counts as not known. Cancel it when the list changes.
     */
    suspend fun search(games: List<SportData.Game>, live: List<Item>) = withContext(BgWork.io) {
        SportWatch.prepareChannelMatch(live)
        // [Xmltv.busy] is no Compose state, so the guide is asked again here
        while (!guideKnown(live)) delay(1_000)
        val now = System.currentTimeMillis() / 1000
        // Games without a decision first: a new guide version restarts the search, also before it reached the end
        games.filter { it.state != 2 && !SportOnlyMineLogic.beyondGuide(it.state, it.start, now) }.sortedBy { it.key in decisions }.chunked(BATCH).forEach { batch ->
            val found = HashMap<String, Decision>()
            for (g in batch) {
                ensureActive()
                val fixed = SportFix.ids(g).hashCode()
                val hits = SportWatch.resolve(g, live).size
                SportOnlyMineLogic.channelKnown(hits, !SportWatch.matchPending(live), guideKnown(live))?.let { found[g.key] = Decision(fixed, it) }
            }
            put(found)
        }
    }

    private const val BATCH = 40
    private const val MAX = 4000
}

/** Runs [SportOnlyMine.search] for [games] while the filter is on; a new list, guide or channel choice stops and restarts it. */
@Composable
internal fun SportOnlyMineSearch(on: Boolean, games: List<SportData.Game>, live: List<Item>) {
    if (!on) return
    val list = games.map { Triple(it.key, it.state, SportFix.ids(it)) }
    // The minute: a game comes into the reach of the TV guide as time passes
    LaunchedEffect(list, live, SportWatch.version, SportWatch.matchTick, Xmltv.channelCount, System.currentTimeMillis() / 60_000) {
        SportOnlyMine.search(games, live)
    }
}

/** The game cells of a page and the one with the cursor. No Compose state: moving the cursor builds nothing again. */
internal class CellCursor {
    var cells = emptyList<String>()
    var cell: String? = null
}

/** Hands the cursor of a game that goes (filtered out, or in the new view for any reason) to its neighbour ([SportGamePageLogic.heir]); [modifier] goes on every game cell. */
internal class CellHeir(private val on: Boolean, private val heir: String?, private val focus: FocusRequester, private val cursor: CellCursor) {
    fun modifier(cell: String, base: Modifier): Modifier {
        if (!on) return base
        val seen = base.onFocusChanged { f -> if (f.hasFocus) cursor.cell = cell else if (cursor.cell == cell) cursor.cell = null }
        return if (cell == heir) seen.focusRequester(focus) else seen
    }
}

/**
 * [cells] = the ids of the cells of the page in their order. Active while [on]: with the filter, and always in the new view (T-749); [lost] runs
 * when the cell with the cursor goes and no other cell takes it. [twin] = the cell of the same game in another part ([SportGamePageLogic.heir]).
 */
@Composable
internal fun rememberCellHeir(on: Boolean, cells: List<String>, twin: (String) -> String? = { null }, lost: () -> Unit): CellHeir {
    val cursor = remember { CellCursor() }
    val focus = remember { FocusRequester() }
    // Decided while the old cell is still there
    val move = remember(on, cells) {
        val at = cursor.cell
        val heir = if (on) SportGamePageLogic.heir(cursor.cells, cells, at, at?.let(twin)) else null
        val gone = on && heir == null && at != null && at in cursor.cells && at !in cells
        cursor.cells = cells
        heir to gone
    }
    LaunchedEffect(cells) {
        // T-749: the neighbour can stand outside the part of the list that is drawn, then the cursor would be lost
        if (move.first != null) { if (!focusSoon(600) { runCatching { focus.requestFocus() }.getOrDefault(false) }) lost() }
        else if (move.second) lost()
    }
    return CellHeir(on, move.first, focus, cursor)
}

/** Why games are missing: the empty area of a tab, with the way out. */
@Composable
internal fun HubOnlyMineEmpty(onReset: () -> Unit) = HubEmpty(
    AIcon.Info, "Keine Spiele für diese Auswahl.", ONLY_MINE_EMPTY, "Filter zurücksetzen", onAction = onReset
)

/** The line under a list that holds games later than the TV guide reaches. */
@Composable
internal fun HubBeyondGuide(on: Boolean, games: List<SportData.Game>) {
    if (!on) return
    val now = System.currentTimeMillis() / 1000
    if (games.none { SportOnlyMineLogic.beyondGuide(it.state, it.start, now) }) return
    Text(ONLY_MINE_BEYOND, color = Tok.TextLow, fontSize = 12.5.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = DS.PageX))
}
