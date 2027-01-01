package com.ipvio.stream

import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// T-756: the week in the schedule of the Sports Hub: seven days below each other, each with the rows and panels of the day view. The rules are in
// [SportWeekLogic]. The tools of the tab stand in HubSchedule (SportSchedule.kt), the same for day and week.

/** Day or week, the first day of the week and whose games it shows; kept until the app is closed, like the day ([HubMemory.day]). */
internal object HubWeekMemory {
    var on = false
    var start = 0
    var choice = SportWeekLogic.FAVORITES
}

/** Tool "Day" or "Week". One key with a list, so the days beside it keep their room. */
@Composable
internal fun HubViewKey(week: Boolean, onPick: (Boolean) -> Unit) {
    val names = listOf(Lang.tr("Tag"), Lang.tr(WEEK))
    HubDropdown("", names[if (week) 1 else 0], names, if (week) 1 else 0, active = week, height = HUB_TOOL) { onPick(it == 1) }
}

/** Tool of the week: the favorites, every switched-on competition, or one favorite team. */
@Composable
internal fun HubWeekChoice(choice: String, onPick: (String) -> Unit) {
    val teams = SportHubFavs.teamList()
    val values = listOf(SportWeekLogic.FAVORITES, SportWeekLogic.ALL) + teams.map { it.key }
    val names = listOf(Lang.tr("Favoriten"), Lang.tr("Alle Wettbewerbe")) + teams.map { it.name }
    val at = values.indexOf(choice).coerceAtLeast(0)
    HubDropdown("", names[at], names, at, active = at > 0, height = HUB_TOOL) { onPick(values[it]) }
}

/** What is loaded: the days with their dates and limits, and the competitions; [left] = names of the ones only the day view can load. */
private data class WeekPlan(val days: List<Int>, val dates: List<String>, val bounds: List<Long>, val paths: List<String>, val left: List<String>) {
    fun leagues() = SportData.LEAGUES.filter { it.path in paths }
}

/** The plan for the week from [start] and the [choice]. TheSportsDB is left out: its free key allows one request in four seconds. */
@Composable
private fun rememberWeekPlan(start: Int, choice: String): WeekPlan {
    val zone = General.zone()
    val today = SportData.ymd(0, zone)
    val off = SportLeagues.off.toList()
    val leagueFavs = SportHubFavs.leagues.toList()
    val teams = SportHubFavs.teamList().map { it.key to it.path }
    return remember(start, choice, zone, today, off, leagueFavs, teams) {
        val now = System.currentTimeMillis()
        val days = SportWeekLogic.days(start)
        val on = SportLeagues.enabled()
        val known = on.map { SportWeekLogic.League(it.path, it.kind == SportData.KIND_TEAM) }
        val want = when (choice) {
            SportWeekLogic.ALL -> known.map { it.path }
            SportWeekLogic.FAVORITES -> SportWeekLogic.leaguesOfFavorites(leagueFavs, teams.map { it.second }, known)
            else -> SportWeekLogic.leaguesOfTeam(teams.firstOrNull { it.first == choice }?.second.orEmpty(), known)
        }.toSet()
        val (left, load) = on.filter { it.path in want }.partition { it.source == SportSourceLogic.SPORTSDB }
        WeekPlan(days, days.map { SportData.ymd(it, zone, now) }, (days + (days.last() + 1)).map { SportWeekLogic.midnight(it, now, zone) }, load.map { it.path }, left.map { it.name })
    }
}

/** The answers so far, one per day of [plan]. */
private class WeekLoad(val plan: WeekPlan, val parts: List<SportWeekLogic.Part<SportData.Game>?>)

/**
 * Loads the days of [plan] one after the other, the leagues of a day together. The first day fills up as the leagues answer, the others appear when they
 * are complete. Leaving the week stops it. When no league answers a day, the days after it are not asked.
 */
@Composable
private fun rememberWeekLoad(plan: WeekPlan, retry: Int): State<WeekLoad> =
    produceState(WeekLoad(plan, plan.days.map { null }), plan, retry) {
        val leagues = plan.leagues()
        val parts = arrayOfNulls<SportWeekLogic.Part<SportData.Game>>(plan.days.size)
        fun publish() { value = WeekLoad(plan, parts.toList()) }
        publish()
        if (leagues.isEmpty()) return@produceState
        for ((i, day) in plan.days.withIndex()) {
            val date = plan.dates[i]
            val got = LinkedHashMap<String, List<SportData.Game>>()
            fun games() = got.values.flatten().distinctBy { it.key }
            fun some() { if (i == 0 && got.values.any { it.isNotEmpty() }) { parts[0] = SportWeekLogic.Part(games(), false); publish() } }
            if (i == 0) { leagues.forEach { l -> SportData.peek(l, date)?.let { got[l.path] = it } }; some() }
            coroutineScope {
                leagues.map { l -> launch { got[l.path] = SportData.fetch(l, date, SportWeekLogic.maxAge(day)); some() } }.joinAll()
            }
            SportFeed.put(games())
            val silent = leagues.count { SportData.peek(it, date) == null || (!it.espn && SportData.state(it).failing) }
            parts[i] = SportWeekLogic.Part(games(), true, failed = silent > 0 && silent * 2 >= leagues.size)
            if (silent == leagues.size) { for (k in i + 1 until parts.size) parts[k] = SportWeekLogic.Part(emptyList(), true, failed = true); publish(); return@produceState }
            publish()
        }
    }

/** A day of the list; [hidden] = it has games, but the filter shows none of them. */
private class WeekDay(val day: Int, val games: List<SportData.Game>, val done: Boolean, val failed: Boolean, val hidden: Boolean)

/** What the list shows. [listed] = the games of the choice before the filter of the hub. */
private class WeekView(val plan: WeekPlan, val days: List<WeekDay>, val listed: List<SportData.Game>, val counts: Map<String, Int>, val service: SportStateLogic.Feed) {
    val done = days.all { it.done }
    val shown = days.flatMap { it.games }
}

/** Sorts the answers to days, off the main thread; again when a game, the filter, a favorite or a channel decision changes. */
@Composable
private fun rememberWeekView(load: State<WeekLoad>, choice: String, filter: HubFilter): State<WeekView?> =
    produceState<WeekView?>(null, load, choice, filter) {
        withContext(Dispatchers.Default) { snapshotFlow { weekView(load.value, choice, filter) }.collect { value = it } }
    }

private fun weekView(load: WeekLoad, choice: String, filter: HubFilter): WeekView {
    val plan = load.plan
    val favPaths = SportHubFavs.leagues.toSet()
    val favNames = SportData.LEAGUES.filter { it.path in favPaths }.map { it.name }.toSet()
    val wanted: (SportData.Game) -> Boolean = when (choice) {
        SportWeekLogic.ALL -> { _ -> true }
        SportWeekLogic.FAVORITES -> { g -> g.league in favNames || SportFavs.isFavGame(g) }
        else -> { g -> !g.solo && (SportFavs.key(g.home) == choice || SportFavs.key(g.away) == choice) }
    }
    val parts = load.parts.map { p -> p?.let { SportWeekLogic.Part(current(it.games.filter(wanted)), it.done, it.failed) } }
    val byDay = SportWeekLogic.split(parts, plan.bounds, { it.key }, { it.start }, { it.end })
    val listed = byDay.flatten().distinctBy { it.key }
    val watchable = SportOnlyMine.apply(filter.mine, listed)
    val days = plan.days.mapIndexed { i, d ->
        val games = SportFilterLogic.scheduleOrder(filter.of(SportOnlyMine.apply(filter.mine, byDay[i])), { it.start }, { popularity(it) }, { it.groupName })
        WeekDay(d, games, parts[i]?.done == true, parts[i]?.failed == true, games.isEmpty() && byDay[i].isNotEmpty())
    }
    return WeekView(
        plan, days, listed, SportFilterLogic.counts(watchable, filter.favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) }),
        SportStateLogic.feed(plan.leagues().map { SportData.state(it) }, listed.size)
    )
}

/** Running games of another day than today, whose day is on the screen, are loaded again; today comes from the feed of the hub. */
@Composable
private fun WeekRefresh(load: WeekLoad, onScreen: Set<String>) {
    val running = load.parts.flatMapIndexed { i, p ->
        if (load.plan.days[i] == 0) emptyList()
        else p?.games.orEmpty().filter { it.key in onScreen && SportData.kindOf(it) == SportData.KIND_TEAM }.map { load.plan.dates[i] to it.league }.distinct()
    }
    LaunchedEffect(running) {
        while (running.isNotEmpty()) {
            delay(RUNNING_MS)
            running.forEach { (date, name) -> SportData.league(name)?.let { SportFeed.put(SportData.fetch(it, date, 15_000)) } }
        }
    }
}

private const val RUNNING_MS = 30_000L

/**
 * The seven days from [start]. [aim] = the day whose heading is brought to the top: it is followed while days arrive, until the cursor enters the list or
 * a finger moves it ([onArrived]). [onAll] = "Show all", [onToday] = the schedule of today.
 */
@Composable
internal fun ColumnScope.HubWeek(hub: HubCtx, filter: HubFilter, start: Int, choice: String, aim: Int?, onArrived: () -> Unit, onAll: () -> Unit) {
    var retry by remember { mutableIntStateOf(0) }
    val plan = rememberWeekPlan(start, choice)
    val load = rememberWeekLoad(plan, retry)
    val view = rememberWeekView(load, choice, filter).value?.takeIf { it.plan == plan }
    val stay = { hub.stay(SportHubLogic.Tab.SCHEDULE) }
    if (view != null) filter.Counts(view.counts)
    SportOnlyMineSearch(filter.mine, view?.listed.orEmpty(), hub.live)   // T-743
    val lay = hubLayout()
    val days = view?.days.orEmpty()
    val heir = rememberCellHeir(filter.mine, if (filter.mine) days.flatMap { d -> lay.order(d.games).map { cellId(d.day, it) } } else emptyList()) { stay() }
    val pad = Modifier.padding(horizontal = DS.PageX)
    val list = rememberLazyListState()
    val stale = view?.service == SportStateLogic.Feed.STALE
    val rows = remember(view, lay.per, lay.board, SportHubPrefs.rowLeague) { days.map { lay.rows(it.games) } }
    val heads = SportWeekLogic.headings(if (stale) 1 else 0, rows)
    val end = heads.lastOrNull()?.let { it + 1 + rows.last() } ?: 0

    val dragged by list.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(dragged) { if (dragged) onArrived() }
    // Again with every day that arrives, also an empty one (a line of text more, no row): the heading reaches the top only when enough stands below it
    val target = days.indexOfFirst { it.day == aim }.let { heads.getOrNull(it) }
    // Past the space at the top: the last game of the day before would stick out there and take the cursor that comes down
    val space = with(LocalDensity.current) { LIST_PAD.roundToPx() }
    LaunchedEffect(aim, target, days) { if (target != null) list.scrollToItem(target, if (target == 0) 0 else space) }

    val live = remember(view) { days.map { d -> d.games.filter { it.state == 1 }.map { it.key } } }
    val onScreen by remember(view, heads) {
        derivedStateOf {
            val seen = list.layoutInfo.visibleItemsInfo
            if (seen.isEmpty() || live.all { it.isEmpty() }) emptySet()
            else SportWeekLogic.onScreen(heads, end, seen.first().index, seen.last().index).flatMap { live[it] }.toSet()
        }
    }
    if (view != null) WeekRefresh(load.value, onScreen)

    LazyColumn(Modifier.weight(1f).onFocusChanged { if (it.hasFocus) onArrived() }, list, contentPadding = PaddingValues(vertical = LIST_PAD)) {
        fun state(key: String, content: @Composable () -> Unit) = item(key = key) { Box(pad) { content() } }
        when {
            SportLeagues.enabled().isEmpty() -> state("none") { HubEmpty(AIcon.Info, "Keine Liga aktiv.", "Alle Wettbewerbe sind ausgeschaltet. Schalte in den Einstellungen die ein, die du verfolgen willst.") }
            plan.paths.isEmpty() -> state("nofav") {
                // Only competitions of TheSportsDB: the line below the list names them
                if (choice == SportWeekLogic.ALL) HubEmpty(AIcon.Info, WEEK_NONE, WEEK_NONE_ALL)
                else HubEmpty(AIcon.StarOutline, WEEK_NO_FAVORITES, WEEK_NO_FAVORITES_TEXT, "Alle anzeigen") { onAll(); stay() }
            }
            view == null -> state("load") { HubLoading("Lade Spiele …") }
            !view.done || view.shown.isNotEmpty() -> {
                if (stale) item(key = "stale") { Box(pad.padding(bottom = 4.dp)) { HubStaleNotice(plan.leagues()) { retry++; stay() } } }
                val next = days.indexOfFirst { !it.done && it.games.isEmpty() }
                days.forEachIndexed { i, d ->
                    item(key = "day" + d.day) { WeekHead(d, loading = i == next, first = i == 0, pad) }
                    hubCells(d.games, lay, { "w" + cellId(d.day, it) }, pad) { g, cell ->
                        GameCell(g, hub, heir.modifier(cellId(d.day, g), cell), archive = SportArchiveMemory.hits[g.key]?.firstOrNull()?.channel?.title)
                    }
                }
            }
            view.listed.isEmpty() && days.any { it.failed } -> state("err") {
                HubEmpty(AIcon.Warning, "Der Ergebnisdienst antwortet gerade nicht.", "Prüfe die Internetverbindung oder versuche es später noch einmal.", "Erneut versuchen", code = SportData.lastError) { retry++; stay() }
            }
            filter.sports.isNotEmpty() && filter.sports.none { SportData.hasDays(it) } -> state("nodays") {
                HubEmpty(AIcon.Info, "Für diese Sportart gibt es keinen Kalender.", "Der Ergebnisdienst zeigt hier nur die laufenden Turniere und Wochenenden.", "Filter zurücksetzen") { filter.reset(); stay() }
            }
            filter.mine && filter.of(view.listed).isNotEmpty() -> state("mine") { HubOnlyMineEmpty { filter.reset(); stay() } }
            filter.active && view.listed.isNotEmpty() -> state("filtered") { HubEmpty(AIcon.Info, "Keine Spiele für diese Auswahl.", "Den Filter findest du oben rechts.", "Filter zurücksetzen") { filter.reset(); stay() } }
            choice == SportWeekLogic.ALL -> state("empty") { HubEmpty(AIcon.Info, WEEK_NONE, WEEK_NONE_ALL) }
            else -> state("empty") { HubEmpty(AIcon.Info, WEEK_NONE, WEEK_NONE_FAVORITES, "Alle anzeigen") { onAll(); stay() } }
        }
    }
    HubBeyondGuide(filter.mine, view?.shown.orEmpty())
    if (plan.left.isNotEmpty()) Text(
        raw = true, text = Lang.tr(WEEK_LEFT_OUT).replace("{0}", plan.left.joinToString(", ")), color = Tok.TextLow, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth().padding(horizontal = DS.PageX)
    )
    if (view != null && view.shown.isNotEmpty()) HubHint(listOf("OK: Zum Spiel", "Menü oder OK lang: Ansehen und Erinnern"))
}

/** A game of several days stands on each of them, so its cell is named by the day too. */
private fun cellId(day: Int, g: SportData.Game) = "$day|${g.key}"

/** Heading of a day, and what there is to say while it has no games. One item, so the list keeps its place when the games arrive. */
@Composable
private fun WeekHead(d: WeekDay, loading: Boolean, first: Boolean, pad: Modifier) {
    val date = shortDateLabel(SportWeekLogic.noon(d.day, System.currentTimeMillis(), General.zone()))
    val rel = when (d.day) { -1 -> Lang.tr("Gestern"); 0 -> Lang.tr("Heute"); 1 -> Lang.tr("Morgen"); else -> "" }
    Column(pad) {
        HubHead(SportFilterLogic.dayHeading(SportFilterLogic.dayChipKind(d.day), rel, date), Modifier.semantics { heading() }, count = d.games.size.takeIf { it > 0 }, top = if (first) 0.dp else WEEK_GAP, raw = true)
        if (d.games.isEmpty()) {
            if (d.done) Text(
                if (d.failed) "Der Ergebnisdienst antwortet gerade nicht." else if (d.hidden) "Keine Spiele für diese Auswahl." else "Keine Spiele an diesem Tag",
                color = Tok.TextLow, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
            ) else if (loading) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LoadingCircle(14.dp)
                Text("Lade Spiele …", color = Tok.TextLow, fontSize = 13.sp)
            }
        }
    }
}

/** Space above the heading of a day: clearly more than between two competitions. */
private val WEEK_GAP: Dp = 10.dp

/** Space above the first and below the last row, as in the day view. */
private val LIST_PAD: Dp = 4.dp
