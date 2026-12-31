package com.ipvio.stream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

// T-755: the one search of the Sports Hub: teams, competitions, games and sports shows of the TV guide. Rules: [SportSearchLogic].

/** A team with the league it is shown and opened with. */
internal class TeamHit(val l: SportData.League, val t: SportData.Team)

/** Everything the results service delivered so far, ready to be searched; built in the background, no request. */
internal class SearchPool(
    val teams: List<SportSearchLogic.Named<TeamHit>>, val leagues: List<SportSearchLogic.Named<SportData.League>>, val games: List<SportSearchLogic.Timed<SportData.Game>>
)

/** The searchable texts, kept between two builds of the pool. */
private val searchTexts = SportTextMemo<List<String>, String>(10_000) { SportShowGroupLogic.haystack(it) }

/** Name, short forms and the other names of a team ("Köln" for "Cologne"). */
private fun namesOf(t: SportData.Team): List<String> = listOf(t.name, t.short, t.abbr) + SportMatchLogic.keys(t.name, t.short)

/** Off the main thread: reads every stored day and table. */
internal fun searchPool(nowSec: Long): SearchPool {
    val zone = General.zone()
    val days = SportFilterLogic.SCHEDULE_RANGE.map { SportData.ymd(it, zone) }
    val stored = SportData.LEAGUES.associateWith { SportData.peekAll(it, days) }
    val teams = ArrayList<TeamHit>()
    for (l in SportData.LEAGUES.filter { it.kind == SportData.KIND_TEAM }.sortedBy { SportSearchLogic.rank(it.path) }) {
        SportStandings.peek(l)?.forEach { g -> g.rows.forEach { teams.add(TeamHit(l, it.team)) } }
        stored[l]?.forEach { g -> if (!g.solo) { teams.add(TeamHit(l, g.home)); teams.add(TeamHit(l, g.away)) } }
    }
    // Last, so the league of a table or a game wins; a favorite from before the hub has no league and cannot be opened
    SportHubFavs.teamList().forEach { f -> SportData.LEAGUES.firstOrNull { it.path == f.path }?.let { teams.add(TeamHit(it, f.team())) } }
    val once = SportSearchLogic.teamsOnce(teams.filter { !SportSearchLogic.placeholder(it.t.id, it.t.name) }, { SportSearchLogic.family(it.l.path, it.l.espn) }, { it.t.id }, { it.t.name })
    return SearchPool(
        once.map { SportSearchLogic.Named(it, it.t.name, searchTexts[namesOf(it.t)], SportFavs.has(it.t)) },
        SportData.LEAGUES.map { l ->
            val sport = sportName(l.sport)
            SportSearchLogic.Named(l, l.name, searchTexts[listOf(l.name, sport, Lang.tr(sport), Lang.tr(l.catName))], l.path in SportHubFavs.leagues)
        },
        // The text holds names only, never a score or a note, so it cannot tell a hidden result
        current(stored.values.flatten()).map { g ->
            val names = if (g.solo) listOf(g.title) else namesOf(g.home) + namesOf(g.away)
            SportSearchLogic.Timed(g, g.key, searchTexts[names + g.groupName + g.league], SportHubFavs.isFavGame(g), SportSearchLogic.state(g.state, g.start, nowSec), g.start)
        }
    )
}

/** Tables loaded for the search: once per league and session, a few at a time ([SportSearchLogic.PARALLEL]) also over two openings of the page. */
internal object SportSearchTables {
    private val asked = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val gate = Semaphore(SportSearchLogic.PARALLEL)
    /** Goes up with every answer. */
    var loaded by mutableIntStateOf(0)
        private set

    /** The switched-on ESPN team leagues without a table. TheSportsDB has a small limit, the CFL needs several requests. */
    fun missing(): List<SportData.League> {
        val on = SportLeagues.enabled().filter { it.kind == SportData.KIND_TEAM && it.espn }.associateBy { it.path }
        return SportSearchLogic.toLoad(on.keys.toList(), { SportStandings.peek(on.getValue(it)) != null }, asked, System.currentTimeMillis()).map { on.getValue(it) }
    }

    /** Ends with the last answer. Cancelled: what has not started is not asked for; an answer on its way is still kept. */
    suspend fun load(leagues: List<SportData.League>) = coroutineScope {
        leagues.forEach { l ->
            launch { gate.withPermit { withContext(NonCancellable) { asked[l.path] = System.currentTimeMillis(); SportStandings.fetch(l); loaded++ } } }
        }
    }
}

/** What was found for one text. [ready] = the stored games and the TV guide were both searched. */
internal class SearchHits(
    val query: String, val teams: List<TeamHit>, val leagues: List<SportData.League>, val games: List<SportData.Game>, val shows: List<ShowEntry>, val ready: Boolean
) {
    val size: Int get() = teams.size + leagues.size + games.size + shows.size
}

internal fun searchHits(query: String, pool: SearchPool?, shows: List<ShowEntry>?, nowSec: Long): SearchHits {
    val games = SportSearchLogic.timed(pool?.games.orEmpty(), query, SportSearchLogic.MAX_GAMES)
    val listed = games.mapTo(HashSet()) { it.key }
    val guide = SportSearchLogic.withoutListed(shows.orEmpty().mapNotNull { it.at(nowSec) }, listed) { it.game }
    return SearchHits(
        query, SportSearchLogic.named(pool?.teams.orEmpty(), query, SportSearchLogic.MAX_TEAMS), SportSearchLogic.named(pool?.leagues.orEmpty(), query, SportSearchLogic.MAX_LEAGUES), games,
        SportSearchLogic.timed(guide.map { SportSearchLogic.Timed(it, it.id, it.hay, it.fav, if (it.liveAt(nowSec)) 1 else 0, it.start) }, query, SportSearchLogic.MAX_SHOWS), pool != null && shows != null
    )
}

/**
 * The search page. The text is kept in [HubMemory.searchQuery], so it is there again after a result or a channel; Back empties it first and
 * leaves then. Hits that arrive later never move the cursor.
 */
@Composable
internal fun SportSearchPage(hub: HubCtx) {
    val ctx = LocalContext.current
    val touch = isTouch()
    var query by remember { mutableStateOf(HubMemory.searchQuery) }
    val type: (String) -> Unit = { query = it.take(60); HubMemory.searchQuery = query }
    val field = remember { FocusRequester() }
    val toField = { runCatching { field.requestFocus() }; Unit }
    val clear = { toField(); type("") }
    val results = General.sportLive

    val everything = remember { HubFilter(emptySet(), false) { _, _ -> } }
    val shows = rememberSportShows(everything)
    val nowSec = shows.nowSec
    val entries = rememberShowEntries(shows)
    val pool by produceState<SearchPool?>(null, SportSearchTables.loaded, nowSec / 120, results, SportHubFavs.leagues.size, SportFavs.keys.size) {
        if (value != null) delay(300)   // tables that arrive together are read once
        value = if (results) withContext(Dispatchers.Default) { searchPool(nowSec) } else SearchPool(emptyList(), emptyList(), emptyList())
    }
    // The hits of the last text stay until the new ones are there
    val hits by produceState<SearchHits?>(null, query, pool, entries, nowSec) {
        val (q, p, e) = Triple(query, pool, entries)
        value = if (SportSearchLogic.searches(q)) withContext(Dispatchers.Default) { searchHits(q, p, e, nowSec) } else null
    }
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(query, results) {
        val more = if (results && SportSearchLogic.loads(query)) withContext(Dispatchers.Default) { SportSearchTables.missing() } else emptyList()
        loading = more.isNotEmpty()
        if (more.isEmpty()) return@LaunchedEffect
        delay(SportSearchLogic.PAUSE_MS)
        SportSearchTables.load(more)
        loading = false
    }

    val h = hits.takeIf { SportSearchLogic.searches(query) }
    val cells = remember(h) { h?.let { x -> x.teams.map { teamKey(it) } + x.leagues.map { "c" + it.path } + x.games.map { "g" + it.key } + x.shows.map { "s" + it.id } }.orEmpty() }
    val heir = rememberCellHeir(true, cells) { toField() }
    // Down from the field or the clear key goes to the first hit, not to the one below the middle of the field
    val first = remember { FocusRequester() }
    fun cell(id: String, m: Modifier) = heir.modifier(id, if (id == cells.firstOrNull()) m.focusRequester(first) else m)
    val list = rememberLazyListState()
    val inList = remember { booleanArrayOf(false) }
    // A new text starts at the top. Later hits are put in above: they are shown, unless the user is in the list already
    LaunchedEffect(h?.query) { list.scrollToItem(0) }
    LaunchedEffect(cells) { if (!inList[0] && list.firstVisibleItemIndex <= NEAR_TOP) list.scrollToItem(0) }
    val actions = remember { EntryActions() }
    val per = SportTouchLogic.columns(4, hubNarrow() || Design.narrow)
    val two = hubColumns()

    HubPageFrame("", "", { if (query.isNotEmpty()) clear() else hub.nav.pop() }, field, heading = false, end = {
        val name = listOf(Lang.tr(HUB_SEARCH), query).filter { it.isNotBlank() }.joinToString(", ")
        Box(Modifier.weight(1f)) {
            Field(
                query, type, HUB_SEARCH_HINT, inner = Modifier.focusRequester(field).semantics { contentDescription = name }, autoOpen = touch && query.isEmpty(), height = touchHeight(36.dp), textSize = 15.sp, padStart = 10.dp,
                leading = { AppIcon(AIcon.Search, Tok.TextLow, size = 16.dp) }, phone = PhoneKeyboardLogic.Mode.SHARED
            )
        }
        val spoken = Lang.tr("Suche löschen")
        HubKey({ clear() }, Modifier.size(touchHeight(36.dp)).semantics { contentDescription = spoken }, fill = Surf2) { AppIcon(AIcon.Close, if (query.isEmpty()) hubLow() else hubHi(), size = 15.dp) }
    }) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth().onFocusChanged { inList[0] = it.hasFocus }
            // Up from the first line goes to the field, also from the left column below "Back"
            .focusProperties { onExit = { if (requestedFocusDirection == FocusDirection.Up) toField() } }
            .entersAt { listOfNotNull(first.takeIf { cells.isNotEmpty() && results }) }, state = list, contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp)) {
            if (!results) item(key = "off") { HubNotice(Lang.tr("Live-Ergebnisse sind aus"), "Einschalten", AIcon.Info) { toField(); General.setSportLive(ctx, true) } }
            when (SportSearchLogic.view(query, h?.size ?: 0, h?.ready == true, loading)) {
                SportSearchLogic.View.START -> item(key = "start") { HubEmpty(AIcon.Search, HUB_SEARCH_TITLE, HUB_SEARCH_START) }
                SportSearchLogic.View.WAIT -> item(key = "wait") { HubLoading("Lade …") }
                SportSearchLogic.View.NOTHING -> item(key = "none") { HubEmpty(AIcon.Info, "Keine Treffer", if (Xmltv.channelCount == 0) "TV-Guide wird noch geladen" else HUB_SEARCH_NONE) }
                SportSearchLogic.View.HITS -> h?.let { x ->
                    teamItems(x.teams, per, ::cell, hub)
                    if (x.leagues.isNotEmpty()) {
                        item(key = "ch") { HubHead("Wettbewerbe", count = x.leagues.size, top = 6.dp) }
                        hubCells(x.leagues, per, { "c" + it.path }) { l, m -> HubLeagueTile(l, Lang.tr(sportName(l.sport)), false, l.path in SportHubFavs.leagues, cell("c" + l.path, m)) { hub.nav.open(HubPage.League(l)) } }
                    }
                    if (x.games.isNotEmpty()) {
                        val (from, until) = SportData.dayRange(SportData.ymd(0, General.zone()), General.zone())
                        item(key = "gh") { HubHead("Spiele", count = x.games.size, top = 6.dp) }
                        hubCells(x.games, two, { "g" + it.key }) { g, m ->
                            GameCell(SportFeed.latest[g.key] ?: g, hub, cell("g" + g.key, m), day = if (g.start in from until until) null else dayNumLabel(g.start))
                        }
                    }
                    if (x.shows.isNotEmpty()) {
                        val playlist = x.shows.map { it.shows[0].ch }.distinctBy { it.id }
                        item(key = "sh") { HubHead("Sport im TV-Programm", count = x.shows.size, top = 6.dp) }
                        hubCells(x.shows, 1, { "s" + it.id }) { e, m ->
                            Box(cell("s" + e.id, m)) { EntryRow(e, nowSec, General.zone(), { actions.remind(e, ctx) }) { actions.open(e, hub, playlist) } }
                        }
                    }
                    if (loading) item(key = "more") { HubLoading("Lade Teams …") }
                }
            }
        }
    }
    EntryChoice(actions, hub, nowSec)
}

/** The list counts as "at the top" up to this item: hits put in above push the first ones down. */
private const val NEAR_TOP = 4

private fun teamKey(h: TeamHit) = "t" + h.l.path + "|" + h.t.id + "|" + h.t.name

private fun LazyListScope.teamItems(teams: List<TeamHit>, per: Int, cell: (String, Modifier) -> Modifier, hub: HubCtx) {
    if (teams.isEmpty()) return
    item(key = "th") { HubHead("Teams", count = teams.size, top = 2.dp) }
    hubCells(teams, per, ::teamKey) { x, m -> TeamHitTile(x, cell(teamKey(x), m)) { hub.nav.open(HubPage.Team(x.l, x.t)) } }
}

/** A team with its league below the name: teams of several leagues stand beside each other here. Looks like [HubLeagueTile]. */
@Composable
private fun TeamHitTile(x: TeamHit, modifier: Modifier, onClick: () -> Unit) = HubCardFrame(modifier, 40.dp, onClick, padV = 4.dp) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        LiveCrest(x.t.logo, x.t.abbr.ifBlank { x.t.short }, 26.dp)
        Column(Modifier.weight(1f)) {
            Text(raw = true, text = x.t.name, color = hubHi(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(raw = true, text = x.l.name, color = hubLow(), fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (SportFavs.has(x.t)) AppIcon(AIcon.Star, hubStar(), size = 15.dp)
    }
}
