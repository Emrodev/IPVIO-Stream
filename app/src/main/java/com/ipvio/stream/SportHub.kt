package com.ipvio.stream

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Shared data service of the hub: one refresh loop per league with a sport-specific interval, the newest version of every
 * game by key (pages read it from here instead of fetching again).
 */
object SportFeed {
    val latest = mutableStateMapOf<String, SportData.Game>()

    class State(val games: List<SportData.Game>, val done: Int, val total: Int, val failed: Boolean) {
        val loading: Boolean get() = done < total && games.isEmpty()
    }

    fun put(list: List<SportData.Game>) {
        if (latest.size > 4000) latest.clear()
        list.forEach { latest[it.key] = it }
    }

    /** Refresh interval per league: fast while something runs (depending on the sport), slow when nothing happens. */
    fun interval(l: SportData.League, games: List<SportData.Game>): Long {
        val now = System.currentTimeMillis() / 1000
        return when {
            games.any { it.state == 1 } -> when (l.kind) {
                SportData.KIND_GOLF, SportData.KIND_CRICKET -> 60_000L
                SportData.KIND_FIGHT -> 45_000L
                else -> 30_000L
            }
            games.any { it.state == 0 && it.start - now in 0..900 } -> 60_000L
            else -> 180_000L
        }
    }
}

/** What the tabs and pages of the hub need: page stack, channels, play, change tab. */
class HubCtx(val nav: HubNav, val live: List<Item>, private val onPlay: (Item, List<Item>) -> Unit, val goTab: (Int, String?) -> Unit) {
    /** The channels of [g], computed here if needed: for actions (OK) and background jobs, not while composing. */
    fun chans(g: SportData.Game): List<Item> = SportWatch.channels(g, live)
    /** T-279: the channels of [g] while composing: stored ones, or empty while they are computed in the background. */
    fun chansShown(g: SportData.Game): List<Item> = SportWatch.hitsShown(g, live)?.map { it.ch }.orEmpty()
    /** Remember the open pages (Match Center, Watch Live …): Back from the player returns to exactly there. */
    fun play(ch: Item, list: List<Item>) { HubMemory.keep = nav.stack.toList(); nav.clear(); onPlay(ch, list) }
    /** Watch Live: start the best channel directly, otherwise show the Watch Live page (assign by hand). */
    fun watch(g: SportData.Game) {
        val c = chans(g)
        if (c.isNotEmpty()) play(c[0], c) else nav.open(HubPage.Watch(g))
    }
    fun open(g: SportData.Game) = nav.open(HubPage.Match(g))

    /**
     * OK on a game in a list (maintainer, 23 Nov 2026): a running game with a matching channel starts that channel,
     * every other game opens its Match Center with the details.
     */
    fun select(g: SportData.Game) {
        val c = if (g.state == 1) chans(g) else emptyList()
        if (c.isNotEmpty()) play(c[0], c) else open(g)
    }
}

/** Tab and filters survive leaving the hub (e.g. after Watch Live and back from the player). */
private object HubMemory {
    /** Pages that were open when a live stream started (restored when the hub comes back). */
    var keep: List<HubPage> = emptyList()
    var tab = -1   // -1 = not opened yet in this session: the start tab of the settings applies
    var sport: String? = null
    /** T-262a: "Favorites only" of the sport bar (session only, like [sport]). */
    var favOnly = false
    var day = 0
}

private val HUB_TABS = listOf("Übersicht", "Live", "Spielplan", "Ligen", "Teams", "Favoriten", "Sender", "Archiv")
/** One icon per tab (same order as [HUB_TABS]), so the tabs are told apart at a glance. */
private val HUB_ICONS = listOf(AIcon.Grid, AIcon.Live, AIcon.Catchup, AIcon.Lists, AIcon.Person, AIcon.Star, AIcon.Play, AIcon.History)

/**
 * Sports Hub: Overview, Live, Schedule, Leagues, Teams, Favorites and the channel area (previous sports page).
 * Match Center, League Center, Team Center, players and Watch Live open as pages above the tabs; Back closes them.
 */
@Composable
fun SportHub(live: List<Item>, onSettings: () -> Unit, onPlay: (Item, List<Item>) -> Unit) {
    SideEffect { ContentFocus.tab = MenuLogic.SPORT }
    val ctx = LocalContext.current
    SportFavs.init(ctx)
    SportLeagues.init(ctx)
    SportHubFavs.init(ctx)
    SportFix.init(ctx)
    SportHubPrefs.init(ctx)
    var tab by remember { mutableIntStateOf(SportHubLogic.resolve(if (HubMemory.tab >= 0) HubMemory.tab else SportHubPrefs.startTab, SportHubPrefs.hidden())) }
    var sport by remember { mutableStateOf(HubMemory.sport) }
    var favOnly by remember { mutableStateOf(HubMemory.favOnly) }
    // T-262f: "All sports channels" on the Channels tab shows the earlier channel page (SportTab) instead of the new view
    var allChannels by remember { mutableStateOf(false) }
    var quickOpen by remember { mutableStateOf(false) }   // T-262h: quick settings panel
    var retry by remember { mutableIntStateOf(0) }
    val nav = remember { HubNav().also { n -> HubMemory.keep.forEach { n.open(it) }; HubMemory.keep = emptyList() } }
    val hub = remember(live, nav) {
        HubCtx(nav, live, onPlay) { t, s -> tab = t; HubMemory.tab = t; if (s != null || t == 1) { sport = s; HubMemory.sport = s } }
    }

    // Today's games of all active leagues, each league with its own refresh interval
    val leaguesKey = SportLeagues.off.joinToString("|")
    val feed by produceState(SportFeed.State(emptyList(), 0, 0, false), leaguesKey, General.sportLive, retry) {
        if (!General.sportLive) { value = SportFeed.State(emptyList(), 0, 0, false); return@produceState }
        val ls = SportLeagues.enabled()
        val m = HashMap<String, List<SportData.Game>>()
        // Opening the hub again: the last loaded games appear at once (no "Loading games" wait), fresh ones replace them as they arrive
        val today = SportData.ymd(0, General.zone())
        for (l in ls) SportData.peek(l, today)?.let { m[l.path] = it }
        val cached = m.values.flatten()
        value = SportFeed.State(cached, if (cached.isEmpty()) 0 else m.size, ls.size, false)
        SportPerf.feedStart(m.size, ls.size, cached.size, SportWatch.readySportChannels(live) != null)   // T-322 step 0, test builds only
        coroutineScope {
            ls.forEach { l ->
                launch {
                    while (true) {
                        val ts = SportPerf.now()
                        val r = SportData.fetch(l, SportData.ymd(0, General.zone()), 15_000)
                        SportPerf.leagueDone(l.path, SportPerf.now() - ts, r.size)
                        m[l.path] = r
                        SportFeed.put(r)
                        val all = m.values.flatten()
                        value = SportFeed.State(all, m.size, ls.size, m.size == ls.size && all.isEmpty() && !SportData.lastOk)
                        delay(SportFeed.interval(l, r))
                    }
                }
            }
        }
    }
    // Sports shows of the TV guide for Watch Live (once a minute, off the main thread)
    // T-101: all sports shows of all channels (before: cut after 1,200 shows in playlist order), read again every 30 minutes
    // or when the guide changes; once a minute only the ended shows are dropped.
    // T-322 step B: the scan is stored in SportWatch (per list and guide load, 30 minutes), so opening the hub again reuses it
    LaunchedEffect(live, Xmltv.channelCount) {
        while (true) {
            val now = System.currentTimeMillis() / 1000
            val all = withContext(Dispatchers.Default) { SportWatch.guideScan(live, now) }
            SportWatch.setSlots(withContext(Dispatchers.Default) { SportLogic.current(all, now, 48 * 3600L) })
            delay(60_000)
        }
    }

    val sportReq = remember { FocusRequester() }
    // T-230 (audit B7): Up from the hub content goes to the chosen tab, not to the nearest one. The chosen tab's only requester
    // is ContentFocus.req (the channel tab: its own, as it hands ContentFocus.req to its content)
    val channelTabReq = remember { FocusRequester() }
    val tabChoice = remember { FocusChoice() }
    val oldChannels = tab == 6 && allChannels
    tabChoice.target = if (!oldChannels) ContentFocus.req else channelTabReq
    // T-322 (maintainer): Back in the hub content goes to the chosen tab at the top first, only from there into the sidebar
    // (Home's handler), like Movies and Series. On "All sports channels" Back first returns to the channel tab.
    val backScope = rememberCoroutineScope()
    var hubFocused by remember { mutableStateOf(false) }
    var inTabRow by remember { mutableStateOf(false) }
    val backStep = SportHubLogic.back(hubFocused, inTabRow, nav.stack.isNotEmpty(), quickOpen, oldChannels)
    BackHandler(enabled = backStep != SportHubLogic.Back.PASS) {
        if (backStep == SportHubLogic.Back.CLOSE_ALL_CHANNELS) allChannels = false
        // the chosen tab holds ContentFocus.req (also the channel tab once "All sports channels" is closed): after a page
        // change the requester is attached a frame later, so try a few frames
        backScope.launch {
            repeat(8) {
                if (runCatching { ContentFocus.req.requestFocus() }.getOrDefault(false)) return@launch
                delay(60)
            }
        }
    }
    Column(Modifier.fillMaxSize().onFocusChanged { hubFocused = it.hasFocus }) {
        // B-133: the top-level tabs are HubTab (square, underlined). T-321b: tab row as in the draft (HubTab: icon, label, green underline); the quick settings button sits at the right edge
        Row(Modifier.fillMaxWidth().padding(vertical = dpx(10)).onFocusChanged { inTabRow = it.hasFocus }, verticalAlignment = Alignment.CenterVertically) {
            LazyRow(
                Modifier.weight(1f).enterRemembered(tabChoice),
                contentPadding = PaddingValues(start = DS.PageX, end = dpx(10)),
                horizontalArrangement = Arrangement.spacedBy(dpx(2))
            ) {
                // T-262a: screen order (SportHubLogic.ORDER), the stored indices keep their meaning
                items(SportHubLogic.visible(SportHubPrefs.hidden()), key = { it }) { i ->
                    val t = HUB_TABS[i]
                    // The chosen tab is where the focus lands when coming from the sidebar (the channel tab has its own target)
                    val base = if (i == tab && !oldChannels) Modifier.focusRequester(ContentFocus.req) else if (i == tab) Modifier.trackFocus(channelTabReq) else Modifier.trackFocus()
                    // Live tab: Down goes to the sport filter first (not to the competition row below it)
                    HubTab(t, tab == i, if (SportFilterLogic.usesBar(tab) && !oldChannels && (General.sportLive || tab == 6)) base.focusProperties { down = sportReq } else base, aicon = HUB_ICONS.getOrNull(i)) {
                        tab = i; HubMemory.tab = i; allChannels = false
                    }
                }
            }
            // T-262a/T-262h: quick settings button at the end of the row, only an icon; it opens the quick settings panel
            // (SportQuick.kt), whose last row opens Settings > Sports Hub
            HubIconButton(AIcon.Sliders, Lang.tr("Schnelleinstellungen"), Modifier.padding(end = DS.PageX).trackFocus()) { quickOpen = true }
        }
        if (!General.sportLive && tab != 6) {
            HubEmpty(AIcon.Live, "Live-Ergebnisse sind aus", "Ergebnisse, Tabellen und Spielpläne kommen von ESPN (inoffizielle Quelle). Schalte sie ein, um den Sports Hub zu nutzen.",
                "Einschalten") { General.setSportLive(ctx, true) }
        } else when (tab) {
            0 -> HubOverview(feed, hub, sport, favOnly, sportReq, { sport = it; HubMemory.sport = it }, { favOnly = it; HubMemory.favOnly = it }) { retry++ }
            1 -> HubLive(feed, hub, sport, favOnly, sportReq, { sport = it; HubMemory.sport = it }) { favOnly = it; HubMemory.favOnly = it }
            2 -> HubSchedule(hub, sport, favOnly, sportReq, { sport = it; HubMemory.sport = it }) { favOnly = it; HubMemory.favOnly = it }
            3 -> HubLeagues(hub, sport, favOnly, sportReq, { sport = it; HubMemory.sport = it }) { favOnly = it; HubMemory.favOnly = it }
            4 -> HubTeams(hub, sport, favOnly, sportReq, { sport = it; HubMemory.sport = it }) { favOnly = it; HubMemory.favOnly = it }
            5 -> HubFavorites(feed, hub, sport, favOnly, sportReq, { sport = it; HubMemory.sport = it }) { favOnly = it; HubMemory.favOnly = it }
            // T-262g: Archive (stored index 7, shown after Schedule)
            7 -> HubArchive(hub, sport, favOnly, sportReq, { sport = it; HubMemory.sport = it }) { favOnly = it; HubMemory.favOnly = it }
            else -> if (allChannels) Column(Modifier.fillMaxSize()) {
                FilterPill("Zurück", false, Modifier.padding(horizontal = DS.PageX).trackFocus(), aicon = AIcon.Left) { allChannels = false }
                SportTab(live, onPlay)
            } else HubChannels(hub, sport, favOnly, sportReq, { sport = it; HubMemory.sport = it }, { favOnly = it; HubMemory.favOnly = it }) { allChannels = true }
        }
    }
    if (quickOpen) SportQuickSettings(onClose = { quickOpen = false }, onAll = { quickOpen = false; onSettings() })
    HubFocusRestore(nav)
    nav.stack.forEachIndexed { i, p ->
        key(i, p) {
            when (p) {
                is HubPage.Match -> MatchCenterPage(p.g, hub)
                is HubPage.League -> LeagueCenterPage(p.l, hub)
                is HubPage.Team -> TeamCenterPage(p.l, p.t, hub)
                is HubPage.Player -> SportPlayerPage(p.l, p.id, p.name, hub)
                is HubPage.Watch -> WatchPage(p.g, hub)
            }
        }
    }
}

private fun current(list: List<SportData.Game>): List<SportData.Game> = list.map { SportFeed.latest[it.key] ?: it }

private fun popularity(g: SportData.Game): Int = SportData.POPULAR.indexOf(g.league).let { if (it < 0) 99 else it }

/**
 * Featured game: prefer one the user can actually watch (own channel found): live favorite, live top competition,
 * then the next favorite or top game; without any channel match the same order over all games, at last the latest result.
 */
private fun featured(games: List<SportData.Game>, hasCh: (SportData.Game) -> Boolean): SportData.Game? {
    fun pick(live: List<SportData.Game>, up: List<SportData.Game>): SportData.Game? =
        live.firstOrNull { SportHubFavs.isFavGame(it) } ?: live.minByOrNull { popularity(it) }
            ?: up.firstOrNull { SportHubFavs.isFavGame(it) } ?: up.minByOrNull { popularity(it) * 100_000L + (it.start / 60) % 100_000L }
    val live = games.filter { it.state == 1 && !it.solo }
    val up = games.filter { it.state == 0 && statusKind(it) == 0 && !it.solo }.sortedBy { it.start }
    return pick(live.filter(hasCh), up.filter(hasCh))
        ?: pick(live, up)
        ?: games.filter { it.state == 1 }.firstOrNull()
        ?: games.filter { it.state == 2 && !it.solo }.maxByOrNull { it.start }
}

/** Everything the overview shows, computed off the main thread (filters, sorting and the channel match per game are too slow in composition). */
private class HubOverviewModel(
    val games: List<SportData.Game>,
    val liveMine: List<SportData.Game>,
    val upcoming: List<SportData.Game>,
    val finals: List<SportData.Game>,
    val top: SportData.Game?,
    val withCh: Set<String>,
    /** T-262b: "Your games today" (favourite games: live, next, results). */
    val yours: List<SportData.Game>,
    /** T-262b: favourite leagues, or the popular ones when there are none ([yourLeaguesFav] tells which). */
    val yourLeagues: List<SportData.League>,
    val yourLeaguesFav: Boolean,
    val leagueCounts: Map<String, SportFilterLogic.LeagueCount>,
    val newsLeagues: List<SportData.League>,
    /** Games per sport for the sport bar (the chosen sport is not applied). */
    val counts: Map<String, Int>,
    /** T-322 step 0 (measurement): games whose channels were checked, and the time spent in that check. */
    val checked: Int = 0,
    val chMs: Long = 0
)

/** T-262b: the sport bar and "Favorites only" filter every section; [counts] stays unfiltered by sport so every chip shows its number. */
private fun buildOverview(raw: List<SportData.Game>, hub: HubCtx, sport: String?, favOnly: Boolean, alive: () -> Unit = {}): HubOverviewModel {
    val all = current(raw)
    val counts = SportFilterLogic.counts(all, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) })
    val games = SportFilterLogic.filter(all, sport, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) })
    val hasCh = HashMap<String, Boolean>()
    var chMs = 0L
    fun ch(g: SportData.Game): Boolean = hasCh.getOrPut(g.key) {
        alive()   // T-322 step C: stops here when the hub was left or a newer build started
        val ts = SportPerf.now()
        hub.chans(g).isNotEmpty().also { chMs += SportPerf.now() - ts }
    }
    val liveG = games.filter { it.state == 1 }.sortedWith(compareBy({ if (SportHubFavs.isFavGame(it)) 0 else 1 }, { popularity(it) }))
    val liveMine = liveG.filter { ch(it) }
    val upcoming = games.filter { it.state == 0 && statusKind(it) == 0 }.sortedBy { it.start }
    upcoming.take(30).forEach { ch(it) }
    val finals = games.filter { it.state == 2 }.sortedByDescending { it.start }
    val top = featured(games) { ch(it) }
    val yours = SportFilterLogic.yourGames(games, { it.state }, { it.start }, { SportHubFavs.isFavGame(it) })
    val popular = SportData.POPULAR.mapNotNull { SportData.league(it) }.filter { SportLeagues.on(it) }
    val favKeys = SportHubFavs.leagues.toList().filter { p -> SportData.LEAGUES.any { it.path == p } }
    val keys = SportFilterLogic.yourLeagues(favKeys, popular.map { it.path })
    val yourLeagues = keys.mapNotNull { k -> SportData.LEAGUES.firstOrNull { it.path == k } }.filter { sport == null || it.sport == sport }.take(12)
    val newsLeagues = (popular.filter { p -> games.any { it.league == p.name } } + games.mapNotNull { SportData.leagueOf(it) }).distinctBy { it.path }
    val leagueCounts = SportFilterLogic.leagueCounts(games, { it.league }, { it.state })
    return HubOverviewModel(games, liveMine, upcoming, finals, top, hasCh.filterValues { it }.keys, yours, yourLeagues, favKeys.isNotEmpty(), leagueCounts, newsLeagues, counts, checked = hasCh.size, chMs = chMs)
}

@Composable
private fun HubOverview(
    feed: SportFeed.State, hub: HubCtx, sport: String?, favOnly: Boolean, sportReq: FocusRequester,
    onSport: (String?) -> Unit, onFavOnly: (Boolean) -> Unit, onRetry: () -> Unit
) {
    // produceState keeps the last value while a new filter is computed, so the page does not flash empty on a chip change
    val model by produceState<HubOverviewModel?>(null, feed.games, sport, favOnly) {
        value = withContext(Dispatchers.Default) {
            val ts = SportPerf.now()
            val ready = SportWatch.readySportChannels(hub.live) != null
            // T-322 step C: a build of a closed or replaced Overview stops between games instead of running to the end
            val job = coroutineContext.job
            try {
                buildOverview(feed.games, hub, sport, favOnly) { job.ensureActive() }.also { SportPerf.build(SportPerf.now() - ts, feed.games.size, it.checked, it.chMs, ready) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                SportPerf.buildStopped(SportPerf.now() - ts)
                throw e
            }
        }
    }
    val m = model
    if (m != null) LaunchedEffect(Unit) { SportPerf.shown(m.games.size) }   // T-322 step 0: first model on screen
    Column(Modifier.fillMaxSize()) {
        HubSportBar(sport, m?.counts ?: emptyMap(), favOnly, sportReq, onSport, onFavOnly)
        if (m == null) { HubLoading("Lade Spiele …"); return@Column }
        HubOverviewBody(m, feed, hub, favOnly, onRetry)
    }
}

/** Compact cards, [per] in a row; the last row is filled with empty space so every card keeps the same width. */
@Composable
private fun CompactCardRows(games: List<SportData.Game>, hub: HubCtx, hasCh: (SportData.Game) -> Boolean, onClick: (SportData.Game) -> Unit) {
    val per = 4
    Column(verticalArrangement = Arrangement.spacedBy(dpx(14)), modifier = Modifier.padding(vertical = dpx(4))) {
        SportFilterLogic.rows(games, per).forEach { r ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dpx(14))) {
                r.forEach { g -> MatchCard(g, hasCh(g), Modifier.weight(1f), compact = true) { onClick(g) } }
                repeat(per - r.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** "Your games today": up to three games of the user's teams and leagues (live first, then the next kick-offs, then results). */
@Composable
private fun YourGamesPanel(yours: List<SportData.Game>, hub: HubCtx, modifier: Modifier) {
    HubPanel(modifier) {
        Text("Heute für dich", color = Tok.TextHi, fontSize = spx(18), fontWeight = FontWeight.Bold)
        if (yours.isEmpty()) Text("Heute keine Spiele deiner Favoriten.", color = Muted, fontSize = spx(15))
        yours.forEach { g ->
            FRow({ hub.select(g) }) {
                Text(raw = true, text = statusText(g), color = if (g.state == 1) DS.LiveRed else Accent2, fontSize = spx(15), fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.width(dpx(76)))
                Column(Modifier.weight(1f)) {
                    Text(raw = true, text = if (g.solo) g.title else g.home.short + " – " + g.away.short, color = Tok.TextHi, fontSize = spx(16), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(raw = true, text = g.groupName, color = Muted, fontSize = spx(13), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (g.state != 0 && !g.solo) Text(raw = true, text = scoreLine(g), color = Tok.TextHi, fontSize = spx(17), fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
        }
    }
}

/** T-262b: top row (featured game and "Your games today"), Live now, Your leagues, Coming up, Today's results, news. */
@Composable
private fun HubOverviewBody(m: HubOverviewModel, feed: SportFeed.State, hub: HubCtx, favOnly: Boolean, onRetry: () -> Unit) {
    val games = m.games
    val liveMine = m.liveMine
    val upcoming = m.upcoming
    val finals = m.finals
    val top = m.top
    LazyColumn(contentPadding = PaddingValues(horizontal = DS.PageX, vertical = dpx(8)), verticalArrangement = Arrangement.spacedBy(dpx(18))) {
        when {
            top != null -> item(key = "featured") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dpx(18))) {
                    Box(Modifier.weight(2f)) { FeaturedPanel(top, hub) }
                    YourGamesPanel(m.yours, hub, Modifier.weight(1f))
                }
            }
            feed.loading -> item(key = "load") { HubLoading("Lade Spiele …") }
            feed.failed -> item(key = "err") {
                HubEmpty(AIcon.Warning, "Daten konnten nicht geladen werden", "ESPN antwortet gerade nicht. Prüfe die Internetverbindung und versuche es erneut.", "Erneut versuchen", code = SportData.lastError) { onRetry() }
            }
            else -> item(key = "empty") { HubEmpty(AIcon.Info, "Heute keine Spiele gefunden.", "In deinen Ligen ist heute nichts angesetzt. Im Spielplan siehst du die nächsten Tage.", "Spielplan öffnen") { hub.goTab(2, null) } }
        }
        if (liveMine.isNotEmpty()) item(key = "live") {
            HubSectionTitle("Jetzt live", action = "Alle zeigen") { hub.goTab(1, null) }
            Spacer(Modifier.height(dpx(8)))
            CompactCardRows(liveMine.take(8), hub, { true }) { hub.select(it) }
        }
        if (m.yourLeagues.isNotEmpty()) item(key = "leagues") {
            HubSectionTitle(if (m.yourLeaguesFav) "Deine Ligen" else "Beliebte Ligen", action = "Alle Ligen") { hub.goTab(3, null) }
            Spacer(Modifier.height(dpx(8)))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(dpx(14)), contentPadding = PaddingValues(vertical = dpx(8))) {
                items(m.yourLeagues, key = { it.path }) { l ->
                    val c = m.leagueCounts[l.name]
                    val line = if (c == null) "" else "\n" + Lang.tr("{0} live · {1} heute").replace("{0}", c.live.toString()).replace("{1}", c.total.toString())
                    LogoTile(l.name + line, SportData.leagueLogos[l.path], l.name, marked = SportHubFavs.leagues.contains(l.path)) { hub.nav.open(HubPage.League(l)) }
                }
            }
        }
        if (upcoming.isNotEmpty()) item(key = "up") {
            HubSectionTitle("Demnächst", action = "Spielplan") { hub.goTab(2, null) }
            Spacer(Modifier.height(dpx(8)))
            upcoming.take(3).forEach { g ->
                FRow({ hub.open(g) }) {
                    Text(raw = true, text = hhmm(g.start), color = Accent2, fontSize = spx(17), fontWeight = FontWeight.Bold, modifier = Modifier.width(dpx(76)))
                    Text(raw = true, text = g.groupName, color = Muted, fontSize = spx(15), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(dpx(220)))
                    Text(raw = true, text = if (g.solo) g.title else g.home.short + " – " + g.away.short, color = Tok.TextHi, fontSize = spx(17), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (g.key in m.withCh) AppIcon(AIcon.Play, Accent2, size = dpx(18))
                    if (SportHubFavs.isFavGame(g)) AppIcon(AIcon.Star, DS.Gold, size = dpx(18))
                }
            }
        }
        if (finals.isNotEmpty()) item(key = "fin") {
            HubSectionTitle("Ergebnisse von heute")
            Spacer(Modifier.height(dpx(8)))
            CompactCardRows(finals.take(8), hub, { false }) { hub.open(it) }
        }
        // D3: the "Sports" row is gone (the sport bar replaces it); the news row stays
        if (m.newsLeagues.isNotEmpty()) item(key = "news") { HubNewsRow(m.newsLeagues) }
        if (!SportData.lastOk && games.isNotEmpty()) item(key = "stale") {
            Text("Hinweis: Die letzte Aktualisierung hat nicht geklappt. Angezeigt wird der letzte Stand.", color = Muted, fontSize = spx(15))
        }
    }
}

/** Big panel of the featured game: competition, teams with logos, score or start time, Watch Live and Match Center. */
@Composable
private fun FeaturedPanel(g: SportData.Game, hub: HubCtx) {
    val shape = RoundedCornerShape(DS.RadiusL)
    val chans = hub.chansShown(g)   // T-279: never resolved while composing
    val l = SportData.leagueOf(g)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(featuredBrush(g)).border(1.dp, Tok.Line, shape).padding(dpx(22)),
        verticalArrangement = Arrangement.spacedBy(dpx(14))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(10))) {
            if (l != null) TeamLogo(SportData.leagueLogos[l.path], "", dpx(30))
            Text(raw = true, text = listOf(g.groupName, g.note).filter { it.isNotBlank() }.distinct().joinToString(" · "), color = Tok.TextHi, fontSize = spx(18),
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (SportHubFavs.isFavGame(g)) AppIcon(AIcon.Star, DS.Gold, size = dpx(22))
        }
        MatchHeader(g, 72)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dpx(14), Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            WatchLiveButton(chans) { hub.watch(g) }
            HeroButton("Match Center", AIcon.Info, false, Modifier, 46) { hub.open(g) }
        }
    }
}

/** Live: all running events as a flat list (competition in each row), with the sport bar, a competition dropdown and "Favorites only". */
@Composable
private fun HubLive(feed: SportFeed.State, hub: HubCtx, sport: String?, favOnly: Boolean, sportReq: FocusRequester, onSport: (String?) -> Unit, onFavOnly: (Boolean) -> Unit) {
    val compReq = remember { FocusRequester() }
    var comp by remember { mutableStateOf<String?>(null) }
    val games = current(feed.games).distinctBy { it.key }   // T-263: LazyColumn keys must be unique
    val liveG = games.filter { it.state == 1 }
    val counts = SportFilterLogic.counts(liveG, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) })
    val inSport = SportFilterLogic.filter(liveG, sport, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) })
    val comps = SportFilterLogic.competitions(inSport, { it.groupName }, { popularity(it) })
    val c = comp?.takeIf { it in comps }
    // T-262c (D4): flat list, same order as before (favourites, popularity, competition, start)
    val shown = SportFilterLogic.liveOrder(inSport.filter { c == null || it.groupName == c }, { SportHubFavs.isFavGame(it) }, { popularity(it) }, { it.groupName }, { it.start })
    Column(Modifier.fillMaxSize()) {
        // T-262a: sport and "Favorites only" are the sport bar (same on every tab); the competition stays here
        HubSportBar(sport, counts, favOnly, sportReq, { onSport(it); comp = null }, onFavOnly)
        // T-321a (draft live.png): title "Live games" with red dot and count on the left, competition dropdown right on the same line
        Row(Modifier.fillMaxWidth().padding(start = DS.PageX, end = DS.PageX, top = dpx(6)), verticalAlignment = Alignment.CenterVertically) {
            Text("Live-Spiele", color = Tok.TextHi, fontSize = spx(26), fontWeight = FontWeight.Bold, maxLines = 1)
            Box(Modifier.padding(start = dpx(9)).size(dpx(8)).clip(CircleShape).background(DS.Danger))
            Text(raw = true, text = shown.size.toString(), color = Muted, fontSize = spx(15), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = dpx(9)))
            Spacer(Modifier.weight(1f))
            val compLabels = listOf(Lang.tr("Alle Wettbewerbe")) + comps
            val ci = if (c == null) 0 else comps.indexOf(c) + 1
            HubDropdown("Wettbewerb", if (c == null) Lang.tr("Alle") else c, compLabels, ci, Modifier.focusRequester(compReq)) { i ->
                comp = if (i == 0) null else comps[i - 1]
            }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = DS.PageX, vertical = dpx(9)), verticalArrangement = Arrangement.spacedBy(dpx(4))) {
            when {
                feed.loading -> item(key = "load") { HubLoading("Lade Spiele …") }
                shown.isEmpty() -> {
                    item(key = "empty") {
                        HubEmpty(AIcon.Live, if (liveG.isEmpty()) "Gerade läuft nichts" else "Keine Spiele für diese Auswahl.",
                            if (liveG.isEmpty()) "Sobald ein Spiel deiner Ligen beginnt, erscheint es hier." else "Ändere die Filter oder schau in den Spielplan.",
                            "Spielplan öffnen") { hub.goTab(2, sport) }
                    }
                    val next = SportFilterLogic.filter(games.filter { it.state == 0 && statusKind(it) == 0 }, sport, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) }).sortedBy { it.start }.take(10)
                    if (next.isNotEmpty()) {
                        item(key = "nt") { HubSectionTitle("Als Nächstes") }
                        items(next, key = { "n" + it.key }) { g -> MatchRow(g, hub.chansShown(g).isNotEmpty(), timeFirst = true) { hub.select(g) } }
                    }
                }
                else -> items(shown, key = { "g" + it.key }) { g -> LiveRow(g, hub.chansShown(g).size, { hub.open(g) }) { hub.select(g) } }
            }
        }
        // T-321a: key hints (OK starts the channel, long OK or Menu opens the Match Center)
        HubKeyHints(LiveRowLogic.HINTS, Modifier.padding(start = DS.PageX, end = DS.PageX, bottom = dpx(23)))
    }
}

/** Schedule: sport bar, day chips (7 days back, 14 ahead; calendar button), heading with the full date, flat list of the day's games by kick-off time. */
@Composable
private fun HubSchedule(hub: HubCtx, sport: String?, favOnly: Boolean, sportReq: FocusRequester, onSport: (String?) -> Unit, onFavOnly: (Boolean) -> Unit) {
    val ctx = LocalContext.current
    SportAlerts.init(ctx)
    var day by remember { mutableIntStateOf(HubMemory.day) }
    var retry by remember { mutableIntStateOf(0) }
    val leaguesKey = SportLeagues.off.joinToString("|")
    val games by produceState<List<SportData.Game>?>(null, day, leaguesKey, retry) {
        value = null
        val ymd = SportData.ymd(day, General.zone())
        // T-077: each league shows its games as soon as it answers (before: all leagues had to answer first, up to 12 s)
        val got = LinkedHashMap<String, List<SportData.Game>>()
        coroutineScope {
            SportLeagues.enabled().map { l ->
                launch {
                    val part = SportData.fetch(l, ymd, if (day == 0) 40_000 else 300_000)
                    got[l.path] = part
                    val all = got.values.flatten().distinctBy { it.key }
                    if (all.isNotEmpty()) value = all
                }
            }.joinAll()
        }
        val r = got.values.flatten().distinctBy { it.key }
        SportFeed.put(r)
        value = r
    }
    val list = current(games.orEmpty())
    val counts = SportFilterLogic.counts(list, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) })
    // T-262d: flat list by kick-off time (D4), the competition sits in each row
    val shown = SportFilterLogic.scheduleOrder(SportFilterLogic.filter(list, sport, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) }), { it.start }, { popularity(it) }, { it.groupName })
    Column(Modifier.fillMaxSize()) {
        // T-262a: the sport bar (same as on Live), then T-262d: day chips (Yesterday, Today, Tomorrow, weekdays) and the calendar button
        HubSportBar(sport, counts, favOnly, sportReq, onSport, onFavOnly)
        DateSelector(day, SportFilterLogic.SCHEDULE_RANGE, SportFilterLogic.scheduleChips(day)) { day = it; HubMemory.day = it }
        // Heading with the full date and the number of games
        val daySec = System.currentTimeMillis() / 1000 + day * 86_400L
        val rel = when (SportFilterLogic.dayChipKind(day)) { -1 -> Lang.tr("Gestern") + " · "; 0 -> Lang.tr("Heute") + " · "; 1 -> Lang.tr("Morgen") + " · "; else -> "" }
        Row(Modifier.fillMaxWidth().padding(horizontal = DS.PageX, vertical = dpx(4)), verticalAlignment = Alignment.CenterVertically) {
            Text(raw = true, text = rel + fullDayLabel(daySec) + (if (games != null) " · " + shown.size else ""), color = Tok.TextHi, fontSize = spx(17), fontWeight = FontWeight.Bold,
                maxLines = 1, modifier = Modifier.weight(1f))
            // T-262f (D5): key hint (the remote has Menu or a long OK; on touch a long press does the same, so no hint there)
            if (!isTouch()) Text("OK: Spiel öffnen · Menü: Erinnern", color = Muted, fontSize = spx(14), maxLines = 1)
        }
        LazyColumn(contentPadding = PaddingValues(horizontal = DS.PageX, vertical = dpx(8)), verticalArrangement = Arrangement.spacedBy(dpx(4))) {
            when {
                games == null -> item(key = "load") { HubLoading("Lade Spiele …") }
                list.isEmpty() && !SportData.lastOk -> item(key = "err") {
                    HubEmpty(AIcon.Warning, "Daten konnten nicht geladen werden", "ESPN antwortet gerade nicht. Bitte versuche es erneut.", "Erneut versuchen", code = SportData.lastError) { retry++ }
                }
                shown.isEmpty() -> item(key = "empty") {
                    HubEmpty(AIcon.Info, "Keine Spiele für diese Auswahl.", "An diesem Tag ist in deinen Ligen nichts angesetzt. Tennis, Formel 1, UFC, Golf und Cricket zeigt ESPN nur für die laufenden Turniere und Wochenenden.")
                }
                else -> items(shown, key = { "g" + it.key }) { g ->
                    // T-262f (D5): "Remind me" (Menu key or long OK) only for games that have not started
                    ScheduleRow(g, hub.chansShown(g).size, if (g.state == 0 && statusKind(g) == 0) ({ toggleGameReminder(ctx, g) }) else null) { hub.select(g) }
                }
            }
        }
    }
}
