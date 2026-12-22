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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
private class TodayModel(
    val games: List<SportData.Game>,
    /** Running games: the ones on the user's channels first ([SportOverviewLogic.watchableFirst]). */
    val live: List<SportData.Game>,
    val upcoming: List<SportData.Game>,
    val finals: List<SportData.Game>,
    val top: SportData.Game?,
    /** T-262b: favourite games: live, next, results. */
    val yours: List<SportData.Game>,
    val newsLeagues: List<SportData.League>,
    /** Games per sport for the filter (the chosen sport is not applied). */
    val counts: Map<String, Int>,
    /** T-322 step 0 (measurement): games whose channels were checked, and the time spent in that check. */
    val checked: Int = 0,
    val chMs: Long = 0,
    /** T-336: number of feed games this model was built from (0 = built before any game arrived). */
    val source: Int = 0
)

/**
 * [quick] (T-336): no channel match at all (the sports channels or their word index are not ready yet, so a match would wait up to about 13 s
 * after a cold start): no game counts as "on your channels". [keepTop]: key of the featured game of an earlier quick build, kept while it is
 * listed and not ended (variant 1b).
 */
private fun buildOverview(
    raw: List<SportData.Game>, hub: HubCtx, sport: String?, favOnly: Boolean,
    quick: Boolean = false, keepTop: String? = null, alive: () -> Unit = {}
): TodayModel {
    val all = current(raw)
    val counts = SportFilterLogic.counts(all, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) })
    val games = SportFilterLogic.filter(all, sport, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) })
    val chCount = HashMap<String, Int>()
    var chMs = 0L
    fun ch(g: SportData.Game): Boolean = !quick && chCount.getOrPut(g.key) {
        alive()   // T-322 step C: stops here when the hub was left or a newer build started
        val ts = SportPerf.now()
        hub.chans(g).size.also { chMs += SportPerf.now() - ts }
    } > 0
    val liveG = games.filter { it.state == 1 }.sortedWith(compareBy({ if (SportHubFavs.isFavGame(it)) 0 else 1 }, { popularity(it) }))
    val live = SportOverviewLogic.watchableFirst(liveG) { ch(it) }
    val upcoming = games.filter { canRemind(it) }.sortedBy { it.start }
    upcoming.take(30).forEach { ch(it) }
    val finals = games.filter { it.state == 2 }.sortedByDescending { it.start }
    val featured = { SportOverviewLogic.featured(games.map { SportOverviewLogic.Candidate(it, it.state, statusKind(it) == 0, it.solo, SportHubFavs.isFavGame(it), popularity(it), it.start) }) { ch(it) } }
    val top = SportOverviewLogic.keptTop(keepTop, games, { it.key }, { it.state == 2 }) ?: featured()
    val yours = SportFilterLogic.yourGames(games, { it.state }, { it.start }, { SportHubFavs.isFavGame(it) })
    val popular = SportData.POPULAR.mapNotNull { SportData.league(it) }.filter { SportLeagues.on(it) }
    val newsLeagues = (popular.filter { p -> games.any { it.league == p.name } } + games.mapNotNull { SportData.leagueOf(it) }).distinctBy { it.path }
    return TodayModel(games, live, upcoming, finals, top, yours, newsLeagues, counts, checked = chCount.size, chMs = chMs, source = raw.size)
}

/**
 * Today (T-390, before: the tabs Overview and Live): the most important game the user can watch with "Today for you" beside it, then what runs
 * now, what comes next, the results of today and the news. Every game names its channel. Without games it shows the next games and latest results
 * of the user's teams and the sports of the TV guide instead of an empty page.
 */
@Composable
internal fun HubToday(feed: SportFeed.State, hub: HubCtx, filter: HubFilter, onSettings: () -> Unit, onRetry: () -> Unit) {
    val ctx = LocalContext.current
    // T-336 (variant 1b): featured game of the last quick build; full builds keep it while it is listed and not ended
    val pin = remember { java.util.concurrent.atomic.AtomicReference<String?>(null) }
    // produceState keeps the last value while a new filter is computed, so the page does not flash empty on a change
    val model by produceState<TodayModel?>(null, feed.games, filter.sport, filter.favOnly) {
        // T-322 step C: a build of a closed or replaced page stops between games instead of running to the end
        val job = coroutineContext.job
        suspend fun build(quick: Boolean): TodayModel = withContext(Dispatchers.Default) {
            val ts = SportPerf.now()
            val ready = SportWatch.readySportChannels(hub.live) != null
            try {
                buildOverview(feed.games, hub, filter.sport, filter.favOnly, quick, if (quick) null else pin.get()) { job.ensureActive() }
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
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)) {
        if (state == SportStateLogic.Today.GAMES && service == SportStateLogic.Feed.STALE) item(key = "stale") { Box(pad.padding(bottom = 9.dp)) { HubStaleNotice(leagues) { onRetry() } } }
        when (state) {
            SportStateLogic.Today.GAMES -> todayGames(m ?: return@LazyColumn, hub, pad)
            SportStateLogic.Today.LOADING -> item(key = "load") { Box(pad) { HubLoading("Lade Spiele …") } }
            SportStateLogic.Today.RESULTS_OFF -> item(key = "off") { Box(pad) { HubResultsOff(ctx) } }
            SportStateLogic.Today.NO_LEAGUES -> item(key = "none") {
                Box(pad) { HubEmpty(AIcon.Info, "Keine Liga aktiv.", "Alle Wettbewerbe sind ausgeschaltet. Schalte in den Einstellungen die ein, die du verfolgen willst.", "Wettbewerbe auswählen") { onSettings() } }
            }
            SportStateLogic.Today.FAILED -> item(key = "err") {
                Box(pad) { HubEmpty(AIcon.Warning, "Der Ergebnisdienst antwortet gerade nicht.", "Prüfe die Internetverbindung oder versuche es später noch einmal.", "Erneut versuchen", code = SportData.lastError) { onRetry(); hub.stay(SportHubLogic.Area.TODAY) } }
            }
            SportStateLogic.Today.EMPTY -> {
                item(key = "empty") {
                    Box(pad) {
                        if (filter.active && feed.games.isNotEmpty()) HubEmpty(AIcon.Info, "Keine Spiele für diese Auswahl.", "Den Filter findest du oben rechts.", "Filter zurücksetzen") { filter.pick(null, false); hub.stay(SportHubLogic.Area.TODAY) }
                        else HubEmpty(AIcon.Info, "Heute keine Spiele in deinen Ligen.", "Darunter stehen die nächsten Spiele deiner Teams und Sport aus dem TV-Programm.", "Spielplan öffnen") { hub.go(SportHubLogic.Area.SCHEDULE) }
                    }
                }
                item(key = "teams") { TeamsAround(hub, filter, pad) }
            }
        }
        if (shows != null) sportNowItems(hub, shows, pad)
    }
}

private fun LazyListScope.todayGames(m: TodayModel, hub: HubCtx, pad: Modifier) {
    val top = m.top
    if (top != null) item(key = "featured") {
        val hero = @Composable { mod: Modifier ->
            val line = hub.lineOf(top)
            HubHero(top, line, mod, { hub.watch(top) }, { hub.open(top) })
        }
        if (hubNarrow()) Column(pad, verticalArrangement = Arrangement.spacedBy(12.dp)) { hero(Modifier); YourGamesPanel(m.yours, hub, Modifier.fillMaxWidth()) }
        else Row(pad.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            hero(Modifier.weight(1f).fillMaxHeight())
            YourGamesPanel(m.yours, hub, Modifier.width(300.dp))
        }
    }
    if (m.live.isNotEmpty()) item(key = "live") {
        Column(pad) {
            HubHead("Läuft jetzt", count = m.live.size, top = 14.dp, action = if (m.live.size > LIVE_CARDS) "Alle zeigen" else null) { hub.go(SportHubLogic.Area.TODAY, SportHubLogic.Sub.LIVE) }
            HubGrid(m.live.take(LIVE_CARDS)) { g, mod -> HubLiveCard(g, hub.lineOf(g), mod, { hub.menu(g) }) { hub.open(g) } }
        }
    }
    if (m.upcoming.isNotEmpty()) {
        item(key = "up") { HubHead("Als Nächstes", pad, action = "Spielplan") { HubMemory.day = 0; hub.go(SportHubLogic.Area.SCHEDULE) } }
        items(m.upcoming.take(6), key = { "u" + it.key }) { g -> Box(pad.padding(bottom = 6.dp)) { GameRow(g, hub) } }
    }
    if (m.finals.isNotEmpty()) item(key = "fin") {
        Column(pad) {
            HubHead("Ergebnisse von heute", action = "Im Archiv ansehen") { HubMemory.day = 0; HubMemory.onlyArchive = true; hub.go(SportHubLogic.Area.SCHEDULE) }
            HubGrid(m.finals.take(8)) { g, mod -> HubResultCard(g, mod) { hub.open(g) } }
        }
    }
    if (m.newsLeagues.isNotEmpty()) item(key = "news") { HubNewsRow(m.newsLeagues, pad) }
}

/** Cards of "Live now" on Today: one row, so "Up next" stays on the first screen. */
private const val LIVE_CARDS = 4

/** The game row with the actions of the hub: OK opens the page, Menu or long OK the menu; on touch a bell and a play key are visible. */
@Composable
internal fun GameRow(g: SportData.Game, hub: HubCtx, comp: Boolean = true, day: String? = null, channel: Boolean = true) {
    val ctx = LocalContext.current
    // The TV guide of the hub reaches 48 hours ahead: for a later game "no channel" would be a guess
    val line = if (channel && SportStateLogic.knowsChannel(g.state, g.start, System.currentTimeMillis() / 1000)) hub.lineOf(g) else null
    val touch = isTouch()
    HubGameRow(
        g, line, { hub.menu(g) }, comp, day,
        onRemind = if (touch && canRemind(g)) ({ toggleGameReminder(ctx, g) }) else null,
        onPlay = if (touch && g.state == 1 && line?.state == SportStateLogic.Channel.FOUND) ({ hub.watch(g) }) else null
    ) { hub.open(g) }
}

/** "Today for you" beside the featured game: up to three games of the user's teams; without favourites the way to choose some. */
@Composable
private fun YourGamesPanel(yours: List<SportData.Game>, hub: HubCtx, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth().height(touchHeight(36.dp)), verticalAlignment = Alignment.CenterVertically) {
            Text("Heute für dich", color = Tok.TextHi, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
            if (!SportHubFavs.isEmpty()) HubMore("Alle", chevron = false) { hub.go(SportHubLogic.Area.MINE) }
        }
        if (yours.isEmpty()) {
            val none = SportHubFavs.isEmpty()
            Text(if (none) "Noch keine Teams gemerkt" else "Heute keine Spiele deiner Favoriten.", color = Tok.TextLow, fontSize = 16.sp, lineHeight = 21.sp)
            if (none) HubChip("Teams auswählen", null, false, aicon = AIcon.Star, translate = true) { hub.go(SportHubLogic.Area.MINE, SportHubLogic.Sub.TEAMS) }
        }
        yours.forEach { g -> HubTodayRow(g, { hub.menu(g) }) { hub.open(g) } }
    }
}

/** Next games and latest results of the user's teams, from the data of the team pages (at most four teams). */
@Composable
private fun TeamsAround(hub: HubCtx, filter: HubFilter, pad: Modifier) {
    val favs = SportHubFavs.teamList().filter { it.id.isNotBlank() }.take(4)
    val games by produceState<List<SportData.Game>>(emptyList(), favs.map { it.key }) {
        value = coroutineScope {
            favs.map { f -> async { SportData.LEAGUES.firstOrNull { it.path == f.path }?.let { l -> SportTeamData.fetch(l, f.team()) } } }.awaitAll()
        }.filterNotNull().flatMap { it.next.take(3) + it.last.take(3) }.distinctBy { it.key }
    }
    val shown = SportFilterLogic.filter(games, filter.sport, false, { SportData.sportOf(it) }, { true })
    val next = shown.filter { canRemind(it) }.sortedBy { it.start }.take(4)
    val last = shown.filter { it.state == 2 }.sortedByDescending { it.start }.take(4)
    Column(pad, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (next.isNotEmpty()) HubHead("Nächste Spiele", top = 6.dp)
        next.forEach { GameRow(it, hub, day = dayLabel(it.start)) }
        if (last.isNotEmpty()) HubHead("Letzte Ergebnisse", top = 12.dp)
        last.forEach { GameRow(it, hub, day = dayLabel(it.start)) }
    }
}

/** All running games as one list (opened from "Show all" on Today), with the choice of a competition. */
@Composable
internal fun HubLive(feed: SportFeed.State, hub: HubCtx, filter: HubFilter, req: FocusRequester, onBack: () -> Unit) {
    var comp by remember { mutableStateOf<String?>(null) }
    val games = current(feed.games).distinctBy { it.key }   // T-263: LazyColumn keys must be unique
    val liveG = games.filter { it.state == 1 }
    filter.Counts(SportFilterLogic.counts(liveG, filter.favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) }))
    val inSport = filter.of(liveG)
    val comps = SportFilterLogic.competitions(inSport, { it.groupName }, { popularity(it) })
    val c = comp?.takeIf { it in comps }
    val shown = SportFilterLogic.liveOrder(inSport.filter { c == null || it.groupName == c }, { SportHubFavs.isFavGame(it) }, { popularity(it) }, { it.groupName }, { it.start })
    Column(Modifier.fillMaxSize()) {
        HubSubHead("Läuft jetzt", shown.size, req, onBack) {
            if (comps.size > 1) HubDropdown("Wettbewerb", c ?: Lang.tr("Alle"), listOf(Lang.tr("Alle Wettbewerbe")) + comps, if (c == null) 0 else comps.indexOf(c) + 1, active = c != null, height = 44.dp) { i ->
                comp = if (i == 0) null else comps[i - 1]
            }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = DS.PageX, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            when {
                feed.loading -> item(key = "load") { HubLoading("Lade Spiele …") }
                shown.isEmpty() -> item(key = "empty") {
                    HubEmpty(AIcon.Live, if (liveG.isEmpty()) "Gerade läuft nichts" else "Keine Spiele für diese Auswahl.",
                        if (liveG.isEmpty()) "Sobald ein Spiel deiner Ligen beginnt, erscheint es hier." else "Ändere die Filter oder schau in den Spielplan.",
                        "Spielplan öffnen") { hub.go(SportHubLogic.Area.SCHEDULE) }
                }
                else -> items(shown, key = { "g" + it.key }) { g -> GameRow(g, hub) }
            }
        }
        if (shown.isNotEmpty()) HubHint(listOf("OK: Zum Spiel", "Menü oder OK lang: Ansehen und Erinnern"))
    }
}
