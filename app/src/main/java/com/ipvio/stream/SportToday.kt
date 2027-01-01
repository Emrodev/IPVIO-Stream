package com.ipvio.stream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext

/** Everything Today shows, computed off the main thread (filters, sorting and the channel match per game are too slow in composition). */
internal class TodayModel(
    val games: List<SportData.Game>,
    /** Running games: the ones on the user's channels first ([SportOverviewLogic.watchableFirst]). */
    val live: List<SportData.Game>,
    val upcoming: List<SportData.Game>,
    val finals: List<SportData.Game>,
    val top: SportData.Game?,
    /** T-262b: favourite games: live, next, results; more than the overview shows, so it can leave some out (T-749). */
    val yours: List<SportData.Game>,
    val newsLeagues: List<SportData.League>,
    /** Games per sport for the filter (the chosen sport is not applied). */
    val counts: Map<String, Int>,
    /** T-322 step 0 (measurement): games whose channels were checked, and the time spent in that check. */
    val checked: Int = 0,
    val chMs: Long = 0,
    /** T-336: number of feed games this model was built from (0 = built before any game arrived). */
    val source: Int = 0,
    /** T-745: close running games in their final phase ([SportTensionLogic]); not shown while "Hide results" is on. */
    val exciting: List<SportData.Game> = emptyList()
)

/**
 * [quick] (T-336): no channel match at all (the sports channels or their word index are not ready yet, so a match would wait up to about 13 s
 * after a cold start): no game counts as "on your channels". [keepTop]: key of the featured game of an earlier quick build, kept while it is
 * listed and not ended (variant 1b).
 */
private fun buildOverview(
    raw: List<SportData.Game>, hub: HubCtx, sports: Set<String>, favOnly: Boolean,
    quick: Boolean = false, keepTop: String? = null, alive: () -> Unit = {}
): TodayModel {
    val all = SportOnlyMine.apply(SportHubPrefs.mine, current(raw))   // T-743
    val counts = SportFilterLogic.counts(all, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) })
    val games = SportFilterLogic.filter(all, sports, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) })
    val chCount = HashMap<String, Int>()
    var chMs = 0L
    fun ch(g: SportData.Game): Boolean = !quick && chCount.getOrPut(g.key) {
        alive()   // T-322 step C: stops here when the hub was left or a newer build started
        val ts = SportPerf.now()
        hub.chans(g).size.also { chMs += SportPerf.now() - ts }
    } > 0
    val liveG = games.filter { it.state == 1 }.sortedWith(compareBy({ if (SportHubFavs.isFavGame(it)) 0 else 1 }, { popularity(it) }))
    val live = SportOverviewLogic.watchableFirst(liveG) { ch(it) }
    val exciting = SportTensionLogic.order(live.filter { isExciting(it) }, { SportHubFavs.isFavGame(it) }, { ch(it) }, { popularity(it) }) { SportTensionLogic.gap(it.home.score, it.away.score) ?: 0 }
    val upcoming = games.filter { canRemind(it) }.sortedBy { it.start }
    upcoming.take(30).forEach { ch(it) }
    val finals = games.filter { it.state == 2 }.sortedByDescending { it.start }
    val featured = { SportOverviewLogic.featured(games.map { SportOverviewLogic.Candidate(it, it.state, statusKind(it) == 0, it.solo, SportHubFavs.isFavGame(it), popularity(it), it.start) }) { ch(it) } }
    val top = SportOverviewLogic.keptTop(keepTop, games, { it.key }, { it.state == 2 }) ?: featured()
    val yours = SportFilterLogic.yourGames(games, { it.state }, { it.start }, { SportHubFavs.isFavGame(it) }, limit = 30)
    val popular = SportData.POPULAR.mapNotNull { SportData.league(it) }.filter { SportLeagues.on(it) }
    val newsLeagues = (popular.filter { p -> games.any { it.league == p.name } } + games.mapNotNull { SportData.leagueOf(it) }).distinctBy { it.path }
    return TodayModel(games, live, upcoming, finals, top, yours, newsLeagues, counts, checked = chCount.size, chMs = chMs, source = raw.size, exciting = exciting)
}

/** T-745: a close game in its final phase? Only results of ESPN: the other sources have no clock. */
private fun isExciting(g: SportData.Game): Boolean {
    val l = SportData.leagueOf(g) ?: return false
    return l.espn && statusKind(g) == 1 && SportTensionLogic.exciting(l.sport, l.path, g.period, g.clock, g.detail, g.home.score, g.away.score)
}

/**
 * Overview (T-390, T-403): the parts of [SportHubLogic.SECTIONS]: the most important game the user can watch with "Today for you" beside it,
 * the close games (T-745), what runs now, what comes next, the results of today and the news, the games in two columns. Every game names its channel. Without games it shows the next games and latest results
 * of the user's teams and the sports of the TV guide instead of an empty page.
 */
@Composable
internal fun HubToday(feed: SportFeed.State, hub: HubCtx, filter: HubFilter, onSettings: () -> Unit, onRetry: () -> Unit) {
    val ctx = LocalContext.current
    // T-336 (variant 1b): featured game of the last quick build; full builds keep it while it is listed and not ended
    val pin = remember { java.util.concurrent.atomic.AtomicReference<String?>(null) }
    // produceState keeps the last value while a new filter is computed, so the page does not flash empty on a change
    SportOnlyMineSearch(filter.mine, if (filter.mine) current(feed.games) else emptyList(), hub.live)   // T-743
    val decided = if (filter.mine) SportOnlyMine.version to SportArchiveMemory.searched else null
    val model by produceState<TodayModel?>(null, feed.games, filter.sports, filter.favOnly, filter.mine, decided) {
        // T-322 step C: a build of a closed or replaced page stops between games instead of running to the end
        val job = coroutineContext.job
        suspend fun build(quick: Boolean): TodayModel = withContext(Dispatchers.Default) {
            val ts = SportPerf.now()
            val ready = SportWatch.readySportChannels(hub.live) != null
            try {
                buildOverview(feed.games, hub, filter.sports, filter.favOnly, quick, if (quick) null else pin.get()) { job.ensureActive() }
                    .also { SportPerf.build(SportPerf.now() - ts, feed.games.size, it.checked, it.chMs, ready) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                SportPerf.buildStopped(SportPerf.now() - ts)
                throw e
            }
        }
        // T-336: while the sports channels or their word index are not ready (about 13 s after a cold start on a big list), the
        // games are shown at once without channel hits; the full build follows as soon as the channel match can run
        if (!SportWatch.channelMatchReady(hub.live)) {
            val q = build(true)
            q.top?.let { pin.set(it.key) }
            value = q
            withContext(Dispatchers.IO) { runCatching { SportWatch.prepareChannelMatch(hub.live) } }
        }
        value = build(false)
    }
    val m = model
    if (m != null) LaunchedEffect(Unit) { SportPerf.shown(m.games.size) }   // T-322 step 0: first model on screen
    filter.Counts(m?.counts ?: emptyMap())
    val leagues = SportLeagues.enabled()
    val service = SportStateLogic.feed(leagues.map { SportData.state(it) }, feed.games.size)
    val loading = feed.loading || m == null || SportOverviewLogic.waitingForBuild(m.source, feed.games.size)
    val state = SportStateLogic.today(General.sportLive, leagues.size, loading, service, m?.games?.size ?: 0)
    val shows = if (state == SportStateLogic.Today.GAMES || state == SportStateLogic.Today.LOADING) null else rememberSportShows(filter)
    val pad = Modifier.padding(horizontal = DS.PageX)
    val layout = SportHubPrefs.layout()
    val board = hubBoard()
    val hide = SportHubPrefs.hideResults
    val base = hubLayout()
    // T-749 (step 4): the optional parts ask and read nothing while they are off
    val again = if (SportHubLogic.Section.AGAIN in layout.sections && m != null) rememberAgain(m.finals, feed.games, hub) else emptyList()
    val onTv = if (SportHubLogic.Section.CHANNELS in layout.sections) rememberSportShows(filter) else null
    val tables = if (SportHubLogic.Section.TABLE in layout.sections) overviewTables(filter.sports) else emptyList()
    val extra = OverviewExtra(onTv, tables)
    val parts = remember(m, layout, board, hide, base.per, again) { m?.parts(layout, board, hide, base.per, again) }
    val lay = remember(parts, base.per, base.board, base.group, SportHubPrefs.rowLeague) { parts?.let { base.fitting(it, layout.sections) } ?: base }
    // T-749: in the new view a part can end at any time (its games stand elsewhere then), so the cursor is always looked after
    // T-745: a close game can end or be decided at any time, so with "Exciting now" this also holds for "Classic"
    val keep = filter.mine || board || SportHubLogic.Section.EXCITING in layout.sections
    val cells = if (keep && state == SportStateLogic.Today.GAMES) parts?.cells(layout, lay, extra).orEmpty() else emptyList()
    // T-745: a game that leaves "Exciting now" mostly goes on in "On now" right below: the cursor stays on it there
    val twins = layout.sections.let { s -> s.indexOf(SportHubLogic.Section.EXCITING).let { i -> i >= 0 && s.getOrNull(i + 1) == SportHubLogic.Section.LIVE } }
    // T-749: a result that is found in an archive goes on in "To watch again"
    val heir = rememberCellHeir(keep, cells, { if (twins && it.startsWith("x")) "l" + it.drop(1) else if (it.startsWith("f")) "a" + it.drop(1) else null }) { hub.stay(SportHubLogic.Tab.OVERVIEW) }
    // T-749: an optional part is found a moment later than the games. When it is the first one, a page that stands at its top stays there instead of
    // keeping the games in place and the new part out of sight above them
    val list = rememberLazyListState()
    val head = if (m != null && parts != null && state == SportStateLogic.Today.GAMES) layout.sections.firstOrNull { if (it == SportHubLogic.Section.CHANNELS) extra.tiles(layout).isNotEmpty() else m.has(it, parts, extra) } else null
    val headWas = remember { arrayOf(head) }
    SideEffect {
        if (head != headWas[0] && head?.optional == true && list.firstVisibleItemIndex == 0 && list.firstVisibleItemScrollOffset == 0) list.requestScrollToItem(0)
        headWas[0] = head
    }
    Column(Modifier.fillMaxSize()) {   // T-743: room for the line under the list (not indented on purpose)
    LazyColumn(Modifier.weight(1f).fillMaxWidth(), list, contentPadding = PaddingValues(top = hubTop(2.dp), bottom = 20.dp)) {
        if (state == SportStateLogic.Today.GAMES && service == SportStateLogic.Feed.STALE) item(key = "stale") { Box(pad.padding(bottom = 9.dp)) { HubStaleNotice(leagues) { onRetry() } } }
        // T-404: every part switched off: say so and lead to the studio
        if (layout.sections.isEmpty()) {
            item(key = "custom") { Box(pad) { HubNoParts() } }
            return@LazyColumn
        }
        when (state) {
            SportStateLogic.Today.GAMES -> {
                val games = m ?: return@LazyColumn
                val shown = parts ?: return@LazyColumn
                if (layout.sections.none { games.has(it, shown, extra) }) item(key = "custom") { Box(pad) { HubNoParts() } }
                else todayGames(shown, games.newsLeagues, hub, pad, lay, layout, extra, heir::modifier)
            }
            SportStateLogic.Today.LOADING -> item(key = "load") { Box(pad) { HubLoading("Lade Spiele …") } }
            SportStateLogic.Today.RESULTS_OFF -> item(key = "off") { Box(pad) { HubResultsOff(ctx) } }
            SportStateLogic.Today.NO_LEAGUES -> item(key = "none") {
                Box(pad) { HubEmpty(AIcon.Info, "Keine Liga aktiv.", "Alle Wettbewerbe sind ausgeschaltet. Schalte in den Einstellungen die ein, die du verfolgen willst.", "Wettbewerbe auswählen") { onSettings() } }
            }
            SportStateLogic.Today.FAILED -> item(key = "err") {
                Box(pad) { HubEmpty(AIcon.Warning, "Der Ergebnisdienst antwortet gerade nicht.", "Prüfe die Internetverbindung oder versuche es später noch einmal.", "Erneut versuchen", code = SportData.lastError) { onRetry(); hub.stay(SportHubLogic.Tab.OVERVIEW) } }
            }
            SportStateLogic.Today.EMPTY -> {
                item(key = "empty") {
                    Box(pad) {
                        if (filter.mine && filter.of(current(feed.games)).isNotEmpty()) HubOnlyMineEmpty { filter.reset(); hub.stay(SportHubLogic.Tab.OVERVIEW) }
                        else if (filter.active && feed.games.isNotEmpty()) HubEmpty(AIcon.Info, "Keine Spiele für diese Auswahl.", "Den Filter findest du oben rechts.", "Filter zurücksetzen") { filter.reset(); hub.stay(SportHubLogic.Tab.OVERVIEW) }
                        else HubEmpty(AIcon.Info, "Heute keine Spiele in deinen Ligen.", "Darunter stehen die nächsten Spiele deiner Teams und Sport aus dem TV-Programm.", "Spielplan öffnen") { hub.schedule() }
                    }
                }
                item(key = "teams") { TeamsAround(hub, filter, pad, lay) }
            }
        }
        if (shows != null) sportNowItems(hub, shows, pad)
    }
    if (state == SportStateLogic.Today.GAMES && SportHubLogic.Section.UPCOMING in layout.sections) HubBeyondGuide(filter.mine, parts?.upcoming.orEmpty())
    }
}

/**
 * The games of the overview as its parts show them. [once] = every game in one part only (T-749, new view); "Classic" repeats them.
 * [hide] = "Hide results": "Exciting now" is empty then, because being in it says that the game is close (T-745).
 * [again] = the finished games that are in an archive, for the optional part (T-749, step 4).
 */
internal fun TodayModel.parts(layout: SportHubLogic.Layout, once: Boolean, hide: Boolean, columns: Int, again: List<SportData.Game> = emptyList()): OverviewGames {
    val close = if (hide || SportHubLogic.Section.EXCITING !in layout.sections) emptyList() else exciting
    return if (once) SportOverviewLogic.once(layout.sections, top, layout.yours, yours, live, upcoming, finals, close, columns, again, layout.sectionCount) { it.key }
    else SportOverviewLogic.Parts(
        top, yours.take(SportOverviewLogic.YOURS).takeIf { layout.yours }, live.take(SportOverviewLogic.LIVE), upcoming.take(SportOverviewLogic.NEXT),
        finals.take(SportOverviewLogic.NEXT), live.size, live.size > SportOverviewLogic.LIVE,
        close.take(SportOverviewLogic.EXCITING)
    )
}

internal typealias OverviewGames = SportOverviewLogic.Parts<SportData.Game>

/** T-743: ids of the cells of the overview in the order of the page ([todayGames]); in the new view also the links of the headings, which go with their part. */
private fun OverviewGames.cells(layout: SportHubLogic.Layout, lay: HubLayout, extra: OverviewExtra): List<String> = layout.sections.flatMap { s ->
    fun link(id: String, shown: Boolean) = if (lay.board && shown) listOf(id) else emptyList()
    when (s) {
        // The featured card keeps its id when its game changes: the cursor stays on it
        SportHubLogic.Section.FEATURED -> if (top == null) emptyList() else listOf("h") + (yours?.let { y -> link("ya", true) + y.map { "y" + it.key } } ?: emptyList())
        SportHubLogic.Section.EXCITING -> lay.order(exciting).map { "x" + it.key }
        SportHubLogic.Section.LIVE -> link("la", moreLive) + lay.order(live).map { "l" + it.key }
        SportHubLogic.Section.UPCOMING -> link("ua", upcoming.isNotEmpty()) + lay.order(upcoming).map { "u" + it.key }
        SportHubLogic.Section.FINALS -> link("fa", finals.isNotEmpty()) + lay.order(finals).map { "f" + it.key }
        SportHubLogic.Section.AGAIN -> link("aa", again.isNotEmpty()) + lay.order(again).map { "a" + it.key }
        SportHubLogic.Section.CHANNELS -> extra.tiles(layout).let { t -> link("ca", t.isNotEmpty()) + t.map { tileId(it) } }
        SportHubLogic.Section.TABLE, SportHubLogic.Section.NEWS -> emptyList()
    }
}

/** Rows of the table and tiles of the channels on the overview when the user chose no number of games. */
private const val TABLE_ROWS = 5
private const val TILES = 5

/**
 * T-749 (step 4): what the optional parts of the overview show besides games: the sports shows of the TV guide ([shows]) and the competitions whose table
 * can be chosen ([tables]). [sample] and [archive] = the table and the archive channel of the studio preview, which asks nobody.
 */
internal class OverviewExtra(val shows: SportShows? = null, val tables: List<SportData.League> = emptyList(), val sample: SportStandings.Group? = null, val archive: String? = null) {
    fun tiles(layout: SportHubLogic.Layout): List<SportLogic.Slot> = shows?.now.orEmpty().take(if (layout.sectionCount > 0) layout.sectionCount else TILES)
}

private fun tileId(s: SportLogic.Slot): String = "c:" + s.ch.id + "|" + s.prog.start

/**
 * T-749 (step 4): the finished games of [finals] that the user can watch from the start. The search is the one of the Archive tab ([rememberArchiveSearch]: the
 * guides of the channels with an archive, four at a time, ten minutes in memory) over the finished games of [today], and it runs only while the part is on.
 */
@Composable
private fun rememberAgain(finals: List<SportData.Game>, today: List<SportData.Game>, hub: HubCtx): List<SportData.Game> {
    rememberArchiveSearch(hub, rememberArchivePool(hub), 0, today, true)
    val hits = SportArchiveMemory.hits
    return remember(finals, hits) { finals.filter { !hits[it.key].isNullOrEmpty() } }
}

/** Competitions for the table of the overview: of the first favorite team, then the favorite ones, without favorites the popular ones; the head of the table offers the others. */
private fun overviewTables(sports: Set<String>): List<SportData.League> {
    val team = SportHubFavs.teamList().mapNotNull { f -> SportData.LEAGUES.firstOrNull { it.path == f.path } }.filter { SportFilterLogic.matchesSport(sports, it.sport) }.take(1)
    return (team + favoriteLeagues(sports).take(8)).distinctBy { it.path }
}

/** Has [s] something to show? */
private fun TodayModel.has(s: SportHubLogic.Section, parts: OverviewGames, extra: OverviewExtra): Boolean = when (s) {
    SportHubLogic.Section.FEATURED -> top != null
    SportHubLogic.Section.EXCITING -> parts.exciting.isNotEmpty()
    SportHubLogic.Section.LIVE -> live.isNotEmpty()
    SportHubLogic.Section.UPCOMING -> upcoming.isNotEmpty()
    SportHubLogic.Section.FINALS -> finals.isNotEmpty()
    SportHubLogic.Section.AGAIN -> parts.again.isNotEmpty()
    SportHubLogic.Section.CHANNELS -> extra.shows.let { it != null && (it.all == null || it.now.isNotEmpty()) }   // while the TV guide is read the page is not "empty"
    SportHubLogic.Section.TABLE -> extra.tables.isNotEmpty()
    SportHubLogic.Section.NEWS -> newsLeagues.isNotEmpty()
}

/** T-404: a studio row marks its part in the preview. */
private fun marked(s: SportHubLogic.Section): Modifier = Modifier.studioMark(ViewLive.active && ViewLive.spot.keys.firstOrNull() == SportHubLogic.sectionKey(s))

/** The parts of the overview, in the user's order. [news] draws the news row (the studio preview has its own, without a request). */
internal fun LazyListScope.todayGames(
    m: OverviewGames, newsLeagues: List<SportData.League>, hub: HubCtx, pad: Modifier, lay: HubLayout, layout: SportHubLogic.Layout,
    extra: OverviewExtra = OverviewExtra(),
    cell: (String, Modifier) -> Modifier = { _, mod -> mod },
    news: @Composable (List<SportData.League>, Modifier) -> Unit = { l, p -> HubNewsRow(l, p) }
) {
    for (section in layout.sections) when (section) {
        SportHubLogic.Section.FEATURED -> m.top?.let { top ->
            item(key = section.id) {
                val hero = @Composable { mod: Modifier -> HubHero(top, hub.lineOf(top), mod, { hub.watch(top) }, { hub.open(top) }) }
                val yours = m.yours
                Box(marked(section)) {
                    if (yours == null) Box(pad) { hero(cell("h", Modifier)) }
                    else if (hubNarrow() || Design.narrow || hubLarge()) Column(pad, verticalArrangement = Arrangement.spacedBy(8.dp)) { hero(cell("h", Modifier)); YourGamesPanel(yours, hub, Modifier.fillMaxWidth(), cell) }
                    else Row(pad.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        hero(cell("h", Modifier.weight(1f).fillMaxHeight()))
                        YourGamesPanel(yours, hub, Modifier.width(270.dp), cell)
                    }
                }
            }
        }
        SportHubLogic.Section.EXCITING -> if (m.exciting.isNotEmpty()) {
            item(key = section.id) { HubHead(SPORT_EXCITING, marked(section).then(pad), top = 8.dp) }
            hubCells(m.exciting, lay, { "x" + it.key }, pad) { g, mod -> GameCell(g, hub, cell("x" + g.key, mod)) }
        }
        SportHubLogic.Section.LIVE -> if (m.live.isNotEmpty()) {
            // T-749: no number in the new view: it stands on the tab and in line 1, and the featured game is not in this list
            item(key = section.id) { HubHead("Läuft jetzt", cell("la", marked(section).then(pad)), count = if (lay.board) null else m.running, top = if (lay.board && m.exciting.isNotEmpty()) 4.dp else 8.dp, action = if (m.moreLive) "Alle anzeigen" else null) { hub.go(SportHubLogic.Tab.LIVE) } }
            hubCells(m.live, lay, { "l" + it.key }, pad) { g, mod -> GameCell(g, hub, cell("l" + g.key, mod)) }
        }
        SportHubLogic.Section.UPCOMING -> if (m.upcoming.isNotEmpty()) {
            item(key = section.id) { HubHead("Als Nächstes", cell("ua", marked(section).then(pad)), top = 4.dp, action = "Spielplan") { hub.schedule() } }
            hubCells(m.upcoming, lay, { "u" + it.key }, pad) { g, mod -> GameCell(g, hub, cell("u" + g.key, mod)) }
        }
        SportHubLogic.Section.FINALS -> if (m.finals.isNotEmpty()) {
            item(key = section.id) { HubHead("Ergebnisse von heute", cell("fa", marked(section).then(pad)), top = 4.dp, action = "Im Archiv ansehen") { hub.schedule(archive = true) } }
            hubCells(m.finals, lay, { "f" + it.key }, pad) { g, mod -> GameCell(g, hub, cell("f" + g.key, mod)) }
        }
        SportHubLogic.Section.AGAIN -> if (m.again.isNotEmpty()) {
            item(key = section.id) { HubHead(SPORT_AGAIN, cell("aa", marked(section).then(pad)), top = 4.dp, action = "Archiv") { hub.schedule(archive = true) } }
            hubCells(m.again, lay, { "a" + it.key }, pad) { g, mod ->
                val found = SportArchiveMemory.hits[g.key].orEmpty()
                HubGameCell(g, null, { hub.menu(g) }, cell("a" + g.key, mod), archive = found.firstOrNull()?.channel?.title ?: extra.archive) { hub.playArchive(found) }
            }
        }
        SportHubLogic.Section.CHANNELS -> extra.tiles(layout).let { tiles ->
            if (tiles.isNotEmpty()) {
                item(key = section.id) { HubHead(SPORT_CHANNELS_NOW, cell("ca", marked(section).then(pad)), top = 4.dp, action = "Alle anzeigen") { hub.go(SportHubLogic.Tab.CHANNELS) } }
                item(key = "tiles") { Box(pad.padding(bottom = 4.dp)) { SportTiles(tiles, hub, extra.shows?.now.orEmpty(), extra.shows?.nowSec ?: 0L) { s, mod -> cell(tileId(s), mod) } } }
            }
        }
        SportHubLogic.Section.TABLE -> if (extra.tables.isNotEmpty()) item(key = section.id) {
            Box(marked(section).then(pad).padding(top = 6.dp, bottom = 4.dp)) { LeagueTable(extra.tables, if (layout.sectionCount > 0) layout.sectionCount else TABLE_ROWS, hub, Modifier.fillMaxWidth(), wide = true, sample = extra.sample) }
        }
        SportHubLogic.Section.NEWS -> if (newsLeagues.isNotEmpty()) item(key = section.id) { Box(marked(section)) { news(newsLeagues, pad) } }
    }
}

/**
 * The game cell with the actions of the hub: OK opens the page, Menu or long OK the menu; on touch a bell or play key is visible.
 * [archive] = the channel that has the finished game in its archive.
 */
@Composable
internal fun GameCell(g: SportData.Game, hub: HubCtx, modifier: Modifier, day: String? = null, channel: Boolean = true, comp: Boolean = true, archive: String? = null) {
    val ctx = LocalContext.current
    // The TV guide of the hub reaches 48 hours ahead: for a later game "no channel" would be a guess
    val line = if (channel && SportStateLogic.knowsChannel(g.state, g.start, System.currentTimeMillis() / 1000)) hub.lineOf(g) else null
    val touch = isTouch()
    HubGameCell(
        g, line, { hub.menu(g) }, modifier, day, archive = archive, comp = comp,
        onRemind = if (touch && canRemind(g)) ({ toggleGameReminder(ctx, g) }) else null,
        onPlay = if (touch && g.state == 1 && line?.state == SportStateLogic.Channel.FOUND) ({ hub.watch(g) }) else null
    ) { hub.open(g) }
}

/** "Today for you" beside the featured game: up to three games of the user's teams; without favourites the way to choose some. */
@Composable
private fun YourGamesPanel(yours: List<SportData.Game>, hub: HubCtx, modifier: Modifier, cell: (String, Modifier) -> Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(Modifier.fillMaxWidth().height(touchHeight(24.dp)), verticalAlignment = Alignment.CenterVertically) {
            Text("Heute für dich", color = Tok.TextHi, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
            if (!SportHubFavs.isEmpty()) HubMore("Alle", cell("ya", Modifier), chevron = false) { hub.go(SportHubLogic.Tab.FAVORITES) }
        }
        if (yours.isEmpty()) {
            val none = SportHubFavs.isEmpty()
            Text(if (none) "Noch keine Teams gemerkt" else "Heute keine Spiele deiner Favoriten.", color = Tok.TextLow, fontSize = 13.sp, lineHeight = 17.sp)
            if (none) HubChip("Teams auswählen", null, false, aicon = AIcon.Star, translate = true) { hub.go(SportHubLogic.Tab.TEAMS) }
        }
        @Composable fun row(g: SportData.Game, m: Modifier) = HubTodayRow(g, { hub.menu(g) }, cell("y" + g.key, m)) { hub.open(g) }
        if (hubBoard()) HubCellPanel(yours) { g, m -> row(g, m) } else yours.forEach { g -> key(g.key) { row(g, Modifier) } }
    }
}

/** Next games and latest results of the user's teams, from the data of the team pages (at most four teams). */
@Composable
private fun TeamsAround(hub: HubCtx, filter: HubFilter, pad: Modifier, lay: HubLayout) {
    val favs = SportHubFavs.teamList().filter { it.id.isNotBlank() }.take(4)
    val games by produceState<List<SportData.Game>>(emptyList(), favs.map { it.key }) {
        value = coroutineScope {
            favs.map { f -> async { SportData.LEAGUES.firstOrNull { it.path == f.path }?.let { l -> SportTeamData.fetch(l, f.team()) } } }.awaitAll()
        }.filterNotNull().flatMap { it.next.take(3) + it.last.take(3) }.distinctBy { it.key }
    }
    SportOnlyMineSearch(filter.mine, games, hub.live)   // T-743
    val shown = SportFilterLogic.filter(SportOnlyMine.apply(filter.mine, games), filter.sports, false, { SportData.sportOf(it) }, { true })
    val next = shown.filter { canRemind(it) }.sortedBy { it.start }.take(6)
    val last = shown.filter { it.state == 2 }.sortedByDescending { it.start }.take(6)
    val heir = rememberCellHeir(filter.mine, (lay.order(next) + lay.order(last)).map { it.key }) { hub.stay(SportHubLogic.Tab.OVERVIEW) }
    Column(pad, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (next.isNotEmpty()) HubHead("Nächste Spiele", top = 4.dp)
        AroundCells(next, lay, hub, heir)
        HubBeyondGuide(filter.mine, next)
        if (last.isNotEmpty()) HubHead("Letzte Ergebnisse", top = 6.dp)
        AroundCells(last, lay, hub, heir)
    }
}

/** The games of one part of [TeamsAround], with the day of each game. */
@Composable
private fun AroundCells(games: List<SportData.Game>, lay: HubLayout, hub: HubCtx, heir: CellHeir) {
    if (lay.board) HubCellColumn(games, lay) { g, m -> GameCell(g, hub, heir.modifier(g.key, m), day = dayNumLabel(g.start)) }
    else SportFilterLogic.rows(games, lay.per).forEach { r -> CellRow(r, lay.per, hub, heir) }
}

/** One row of game cells outside a lazy list, with the day of each game. */
@Composable
private fun CellRow(games: List<SportData.Game>, per: Int, hub: HubCtx, heir: CellHeir) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        games.forEach { g -> key(g.key) { GameCell(g, hub, heir.modifier(g.key, Modifier.weight(1f)), day = dayNumLabel(g.start)) } }
        repeat(per - games.size) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f)) }
    }
}

/**
 * Live: all running games, two columns, with the choice of a competition. New view (T-749): below them the games that start soon
 * ([SportOverviewLogic.soon]), under the same filter, from the games the hub has anyway.
 */
@Composable
internal fun HubLive(feed: SportFeed.State, hub: HubCtx, filter: HubFilter) {
    var comp by remember { mutableStateOf<String?>(null) }
    val games = current(feed.games).distinctBy { it.key }   // T-263: LazyColumn keys must be unique
    val liveG = games.filter { it.state == 1 }
    val board = hubBoard()
    val nowSec = System.currentTimeMillis() / 1000
    val coming = if (board) games.filter { canRemind(it) }.sortedBy { it.start } else emptyList()
    SportOnlyMineSearch(filter.mine, liveG + coming, hub.live)   // T-743
    val watchable = SportOnlyMine.apply(filter.mine, liveG)
    filter.Counts(SportFilterLogic.counts(watchable, filter.favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) }))
    val inSport = filter.of(watchable)
    val later = filter.of(SportOnlyMine.apply(filter.mine, coming))
    val comps = SportFilterLogic.competitions(inSport + later, { it.groupName }, { popularity(it) })
    val c = comp?.takeIf { it in comps }
    val lay = hubLayout()
    val shown = SportFilterLogic.liveOrder(inSport.filter { c == null || it.groupName == c }, { SportHubFavs.isFavGame(it) }, { popularity(it) }, { it.groupName }, { it.start })
    val pad = Modifier.padding(horizontal = DS.PageX)
    val soon = SportOverviewLogic.soon(later.filter { c == null || it.groupName == c }, nowSec) { it.start }
    // T-603: the game under the cursor ends: the cursor moves to its neighbour; nothing is left: to the tab
    // "e" = the key of the empty page, which goes when a game comes
    val cells = lay.order(shown).map { "g" + it.key } + (if (soon.isNotEmpty()) listOf("sa") else if (shown.isEmpty()) listOf("e") else emptyList()) + lay.order(soon).map { "s" + it.key }
    val heir = rememberCellHeir(true, cells) { hub.stay(SportHubLogic.Tab.LIVE) }
    Column(Modifier.fillMaxSize()) {
        // A function, not a stored lambda: see HubTabTools
        @Composable fun competition(high: Dp) {
            Box(Modifier.handsOverToTab(comps.size > 1)) {
                if (comps.size > 1) HubDropdown("Wettbewerb", c ?: Lang.tr("Alle"), listOf(Lang.tr("Alle Wettbewerbe")) + comps, if (c == null) 0 else comps.indexOf(c) + 1, active = c != null, height = high) { i ->
                    comp = if (i == 0) null else comps[i - 1]
                }
            }
        }
        HubTabTools(classic = {
            Row(pad.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                HubHead("Läuft jetzt", Modifier.weight(1f), count = shown.size, top = 2.dp)
                HubConference(inSport, hub)
                competition(28.dp)
            }
        }) { HubConference(inSport, hub, HUB_TOOL); competition(HUB_TOOL) }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = hubTop(3.dp), bottom = 3.dp)) {
            when {
                feed.loading -> item(key = "load") { Box(pad) { HubLoading("Lade Spiele …") } }
                shown.isEmpty() && filter.mine && filter.of(liveG).isNotEmpty() && inSport.isEmpty() -> item(key = "mine") {
                    Box(pad) { HubOnlyMineEmpty { filter.reset(); hub.stay(SportHubLogic.Tab.LIVE) } }
                }
                shown.isEmpty() -> item(key = "empty") {
                    Box(pad) {
                        HubEmpty(AIcon.Live, if (liveG.isEmpty()) "Gerade läuft nichts" else "Keine Spiele für diese Auswahl.",
                            if (liveG.isEmpty()) "Sobald ein Spiel deiner Ligen beginnt, erscheint es hier." else "Ändere die Filter oder schau in den Spielplan.",
                            // The heading below leads to the schedule
                            if (soon.isEmpty()) "Spielplan öffnen" else null, actionModifier = heir.modifier("e", Modifier)) { hub.schedule() }
                    }
                }
                else -> hubCells(shown, lay, { "g" + it.key }, pad) { g, mod -> GameCell(g, hub, heir.modifier("g" + g.key, mod)) }
            }
            if (!feed.loading && soon.isNotEmpty()) {
                item(key = "sh") { HubHead("Als Nächstes", heir.modifier("sa", pad), top = 4.dp, action = "Spielplan") { hub.schedule() } }
                hubCells(soon, lay, { "s" + it.key }, pad) { g, mod -> GameCell(g, hub, heir.modifier("s" + g.key, mod)) }
            }
        }
        HubBeyondGuide(filter.mine, soon)
        if (shown.isNotEmpty() || soon.isNotEmpty()) HubHint(listOf("OK: Zum Spiel", "Menü oder OK lang: Ansehen und Erinnern"))
    }
}

/** T-404: the overview has nothing to show because of the user's own choice of parts. */
@Composable
internal fun HubNoParts() = HubEmpty(
    AIcon.Sliders, "Die Übersicht ist leer", "Deine ausgewählten Abschnitte sind ausgeschaltet oder gerade leer.", "Anpassen"
) { openSportStudio(MenuLogic.SPORT) }
