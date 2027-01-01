package com.ipvio.stream

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// T-749 (step 3): the Leagues tab of the new view: the list of leagues, beside it the games of today and the table of the chosen one. A league is
// loaded only after the cursor rested on its row ([SportLeagueLogic.REST_MS]) or when the user goes to the right, so running through the list
// asks the service for nothing. "Classic" and narrow screens keep the tiles ([HubLeagues]).

/** What the pane loaded in this session, by league path. It shows at once when the league is chosen again. Main thread only. */
private object LeaguePaneMemory {
    val tables = HashMap<String, List<SportStandings.Group>>()
    val games = HashMap<String, List<SportData.Game>>()
}

/** [top] and [other] as in [SportFilterLogic.splitLeagues], not both empty. */
@Composable
internal fun HubLeaguePanes(top: List<SportData.League>, other: List<SportData.League>, feed: SportFeed.State, hub: HubCtx) {
    val ordered = top + other
    var chosen by remember { mutableStateOf<String?>(null) }
    /** The row with the cursor; null = the cursor is elsewhere, so nothing waits to be loaded. */
    var at by remember { mutableStateOf<String?>(null) }
    val path = SportFilterLogic.chosenLeague(ordered.map { it.path }, chosen)
    val cur = ordered.firstOrNull { it.path == path } ?: return
    LaunchedEffect(at) { if (at != null && at != path) { delay(SportLeagueLogic.REST_MS); chosen = at } }
    val row = remember { FocusRequester() }
    val head = remember { FocusRequester() }
    val counts = SportFilterLogic.leagueCounts(current(feed.games), { it.league }, { it.state })
    val touch = isTouch()
    val cells: @Composable (SportData.League) -> Unit = { l ->
        val mine = l.path == cur.path
        LeagueRow(l, counts[l.name]?.live ?: 0, mine, Modifier.then(if (mine) Modifier.focusRequester(row) else Modifier).onFocusChanged { f -> if (f.hasFocus) at = l.path else if (at == l.path) at = null }) {
            chosen = l.path
            if (!touch || mine) hub.nav.open(HubPage.League(l))
        }
    }
    fun toRow() = runCatching { row.requestFocus() }.getOrDefault(false)
    // Every way into the list leads to the chosen row; when that is out of sight the normal search goes on
    val list = Modifier.focusProperties { onEnter = { if (requestedFocusDirection in KEYS) toRow() } }.focusGroup()
    val pane = Modifier.focusProperties {
        onEnter = {
            val resting = at
            // From the tabs the way leads to the list, not to what happens to stand below the tab
            if (requestedFocusDirection == FocusDirection.Down) toRow()
            // The league of the row is not loaded yet: now it is; the link of the pane is always there, whatever comes below it
            else if (requestedFocusDirection in KEYS && resting != null && resting != cur.path) { chosen = resting; runCatching { head.requestFocus() } }
        }
    }.focusGroup()
    Row(Modifier.fillMaxSize().padding(horizontal = DS.PageX)) {
        LazyColumn(Modifier.width(LIST).fillMaxHeight().then(list), contentPadding = PaddingValues(top = hubTop(2.dp), bottom = 20.dp)) {
            items(top.size, key = { top[it].path }) { cells(top[it]) }
            if (top.isNotEmpty() && other.isNotEmpty()) item(key = "ot") { HubHead("Weitere Wettbewerbe", top = 6.dp, size = 14.sp) }
            items(other.size, key = { other[it].path }) { cells(other[it]) }
        }
        LeaguePane(cur, feed, hub, head, Modifier.weight(1f).fillMaxHeight().padding(start = 14.dp).then(pane))
    }
}

/** The keys of the remote; every other request (focus restored after a page) keeps its target. */
private val KEYS = setOf(FocusDirection.Up, FocusDirection.Down, FocusDirection.Left, FocusDirection.Right)

/** Width of the list of leagues. */
private val LIST = 250.dp

/** Row of a league: crest, name, running games in red, star. The chosen one is tinted like the game that stands beside its list. */
@Composable
private fun LeagueRow(l: SportData.League, live: Int, chosen: Boolean, modifier: Modifier, onClick: () -> Unit) =
    FRow(onClick, modifier.semantics { selected = chosen }, fill = if (chosen) lerp(Surf, AccentMark, 0.22f) else Color.Transparent, minHeight = 34.dp) {
        LiveCrest(SportData.leagueLogos[l.path], SportFilterLogic.leagueAbbr(l.name), 24.dp)
        Text(raw = true, text = l.name, color = hubHi(), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (SportHubFavs.leagues.contains(l.path)) AppIcon(AIcon.Star, hubStar(), size = 14.dp)
        if (live > 0) HubLiveBadge(live.toString())
    }

/** The chosen league: its name with the link to its page, below it what [LeagueContent] loads. The link stays while the league changes, so it can take the cursor. */
@Composable
private fun LeaguePane(l: SportData.League, feed: SportFeed.State, hub: HubCtx, head: FocusRequester, modifier: Modifier) = Column(modifier) {
    HubHead(l.name, Modifier.focusRequester(head), top = 0.dp, action = "Alle anzeigen", raw = true) { hub.nav.open(HubPage.League(l)) }
    key(l.path) { LeagueContent(l, feed, hub) { runCatching { head.requestFocus() } } }
}

/** Up to [SportLeagueLogic.GAMES] games of today and the table. [toHead] moves the cursor to the link above when its place goes. */
@Composable
private fun LeagueContent(l: SportData.League, feed: SportFeed.State, hub: HubCtx, toHead: () -> Unit) {
    var retry by remember { mutableIntStateOf(0) }
    val table by produceState(LeaguePaneMemory.tables[l.path], retry) {
        if (retry > 0) value = null
        val now = SportStandings.fetch(l)
        // No answer keeps the table that is there
        if (now.isNotEmpty()) LeaguePaneMemory.tables[l.path] = now
        value = now.ifEmpty { LeaguePaneMemory.tables[l.path] ?: now }
    }
    val inFeed = SportLeagues.on(l)
    val loaded by produceState(LeaguePaneMemory.games[l.path], inFeed) {
        val day = SportData.ymd(0, General.zone())
        // The hub loads the leagues that are switched on; the small free quota of the other sources is not used for a look at the list
        when (SportLeagueLogic.gamesFrom(inFeed, l.espn)) {
            SportLeagueLogic.From.FEED -> Unit
            SportLeagueLogic.From.REQUEST -> SportData.fetch(l, day, 300_000).let { value = it; LeaguePaneMemory.games[l.path] = it }
            SportLeagueLogic.From.MEMORY -> value = SportData.peek(l, day)
        }
    }
    val today = current(if (inFeed) feed.games.filter { it.league == l.name } else loaded.orEmpty()).distinctBy { it.key }
    val games = SportLeagueLogic.today(today, { it.state }, { it.start })
    val heir = rememberCellHeir(true, games.map { it.key }, lost = toHead)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp)) {
        hubCells(games, HubLayout(1, true, false, 0.dp), { "p" + it.key }) { g, mod -> GameCell(g, hub, heir.modifier(g.key, mod)) }
        if (games.isNotEmpty()) item(key = "gap") { Spacer(Modifier.height(6.dp)) }
        val onTeam: ((SportData.Team) -> Unit)? = if (l.kind == SportData.KIND_TEAM) ({ t: SportData.Team -> hub.nav.open(HubPage.Team(l, t)) }) else null
        val groups = table
        when {
            groups == null -> item(key = "load") { HubLoading() }
            groups.isEmpty() -> item(key = "err") {
                HubEmpty(AIcon.Info, "Keine Tabelle verfügbar.", "Die Daten konnten nicht geladen werden. Bitte versuche es erneut.", "Erneut versuchen") { toHead(); retry++ }
            }
            else -> groups.forEachIndexed { i, g -> hubStandingsItems(g, groups.size, onTeam, id = "t$i") }
        }
    }
}
