package com.ipvio.stream

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Shared data service of the hub: one refresh loop per league with a sport-specific interval, the newest version of every
 * game by key (pages read it from here instead of fetching again).
 */
object SportFeed {
    val latest = mutableStateMapOf<String, SportData.Game>()

    class State(val games: List<SportData.Game>, val done: Int, val total: Int) {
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

/** T-337: the channel match of the hub is still running (see [SportWatch.matchPending]); read by the channel lines. */
internal val LocalMatchPending = compositionLocalOf { false }

/** What the areas and pages of the hub need: page stack, channels, play, the menu of a game, change of the area. */
class HubCtx(val nav: HubNav, val live: List<Item>, private val onPlay: (Item, List<Item>) -> Unit, private val goArea: (SportHubLogic.Area, SportHubLogic.Sub?) -> Unit) {
    /** Game whose menu is open (Menu key or long OK on a game). */
    internal var menuFor by mutableStateOf<SportData.Game?>(null)
        private set
    /** The channels of [g], computed here if needed: for actions (OK) and background jobs, not while composing. */
    fun chans(g: SportData.Game): List<Item> = SportWatch.channels(g, live)
    /** T-279: the channels of [g] while composing: stored ones, or empty while they are computed in the background. */
    fun chansShown(g: SportData.Game): List<Item> = SportWatch.hitsShown(g, live)?.map { it.ch }.orEmpty()
    /** T-390: the channel line of [g] while composing: name of the first channel, "searching" while the background job runs, or "no channel". */
    internal fun line(g: SportData.Game, pending: Boolean): ChanLine {
        val hits = SportWatch.hitsShown(g, live)?.map { it.ch }
        return ChanLine(SportStateLogic.channel(hits?.size, pending), SportFilterLogic.channelText(hits.orEmpty().map { it.title }))
    }
    /** Remember the open pages (game, channels …): Back from the player returns to exactly there. */
    fun play(ch: Item, list: List<Item>) { HubMemory.keep = nav.stack.toList(); nav.clear(); onPlay(ch, list) }
    /** Watch: start the best channel directly, otherwise show the channel page (assign by hand). */
    fun watch(g: SportData.Game) {
        val c = chans(g)
        if (c.isNotEmpty()) play(c[0], c) else nav.open(HubPage.Watch(g))
    }
    /** Starts the show of a finished game from the archive of its channel (the same hand-over as the Live TV Archive page). */
    internal fun playArchive(ranked: List<SportArchiveLogic.Hit<Item>>) {
        val h = ranked.firstOrNull() ?: return
        AppNav.archiveShow = h.channel.id to h.show
        play(h.channel, ranked.map { it.channel })
    }
    /** T-390: OK on a game opens its page everywhere in the hub; the page starts on "Watch live", so a second OK starts the channel. */
    fun open(g: SportData.Game) { if (split && nav.stack.isEmpty()) showPane(g) else nav.open(HubPage.Match(g)) }
    /** T-394: tablet held sideways: a game of the list opens next to it instead of above it ([SportTouchLogic.split]). */
    internal var split by mutableStateOf(false)
    internal var pane by mutableStateOf(HubMemory.pane)
        private set
    internal fun showPane(g: SportData.Game?) { pane = g; HubMemory.pane = g }
    /** After an action that removes the pressed button (retry, reset the filter): the area stays, the cursor goes to its head. */
    fun stay(area: SportHubLogic.Area, sub: SportHubLogic.Sub? = null) = goArea(area, sub)
    fun menu(g: SportData.Game?) { menuFor = g }
    fun go(area: SportHubLogic.Area, sub: SportHubLogic.Sub? = null) = goArea(area, sub)
    /** Opens the schedule of today. T-395: the archive filter of an earlier link never stays on, it would hide every coming game. */
    fun schedule(archive: Boolean = false) { HubMemory.day = 0; HubMemory.onlyArchive = archive; go(SportHubLogic.Area.SCHEDULE) }
}

/** The channel line of [g]; empty results stay "searching" while the channel match of the whole list still runs. */
@Composable
internal fun HubCtx.lineOf(g: SportData.Game): ChanLine = line(g, LocalMatchPending.current)

/** Area and filter survive leaving the hub (e.g. after watching and back from the player). */
internal object HubMemory {
    /** Pages that were open when a live stream started (restored when the hub comes back). */
    var keep: List<HubPage> = emptyList()
    /** T-394: the game shown next to the list (tablet). */
    var pane: SportData.Game? = null
    var area: SportHubLogic.Area? = null   // null = not opened yet in this session: the start area of the settings applies
    var sub: SportHubLogic.Sub? = null
    var sport: String? = null
    var favOnly = false
    var day = 0
    var onlyArchive = false
}

/** Name of an area (German key); also used by the settings page and the quick settings. */
internal fun areaName(a: SportHubLogic.Area): String = when (a) {
    SportHubLogic.Area.TODAY -> "Heute"
    SportHubLogic.Area.SCHEDULE -> "Spielplan"
    SportHubLogic.Area.MINE -> "Meine Teams & Ligen"
    SportHubLogic.Area.CHANNELS -> "Sender"
}

private fun areaIcon(a: SportHubLogic.Area): AIcon = when (a) {
    SportHubLogic.Area.TODAY -> AIcon.Live
    SportHubLogic.Area.SCHEDULE -> AIcon.Catchup
    SportHubLogic.Area.MINE -> AIcon.Star
    SportHubLogic.Area.CHANNELS -> AIcon.Play
}

/**
 * Sports Hub, T-390: four areas (Today, Schedule, My teams & leagues, Channels) and one filter in the tab row. Game, league, team, player
 * and channel choice open as pages above them; Back closes them. Before: eight tabs, a sport bar and a second channel page.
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
    SportAlerts.init(ctx)
    var area by remember { mutableStateOf(HubMemory.area ?: SportHubPrefs.startArea()) }
    var sub by remember { mutableStateOf(HubMemory.sub) }
    val filter = remember { HubFilter(HubMemory.sport, HubMemory.favOnly) { s, f -> HubMemory.sport = s; HubMemory.favOnly = f } }
    var quickOpen by remember { mutableStateOf(false) }   // T-262h: quick settings panel
    var retry by remember { mutableIntStateOf(0) }
    val nav = remember { HubNav().also { n -> HubMemory.keep.forEach { n.open(it) }; HubMemory.keep = emptyList() } }
    // Focus after a jump inside the hub: on the head of a list below an area, else on the chosen tab. The element that was pressed is gone then
    val subReq = remember { FocusRequester() }
    var jump by remember { mutableIntStateOf(0) }
    val touch = isTouch()
    LaunchedEffect(jump) {
        if (jump > 0 && !touch) focusSoon(600) { runCatching { (if (sub != null) subReq else ContentFocus.req).requestFocus() }.getOrDefault(false) }
    }
    val hub = remember(live, nav) {
        HubCtx(nav, live, onPlay) { a, s -> area = a; sub = s; HubMemory.area = a; HubMemory.sub = s; jump++ }
    }

    // Today's games of all active leagues, each league with its own refresh interval
    val leaguesKey = SportLeagues.off.joinToString("|")
    val feed by produceState(SportFeed.State(emptyList(), 0, 0), leaguesKey, General.sportLive, retry) {
        if (!General.sportLive) { value = SportFeed.State(emptyList(), 0, 0); return@produceState }
        val ls = SportLeagues.enabled()
        val m = HashMap<String, List<SportData.Game>>()
        val done = HashSet<String>()
        // Opening the hub again: the last loaded games appear at once (no "Loading games" wait), fresh ones replace them as they arrive
        val today = SportData.ymd(0, General.zone())
        for (l in ls) SportData.peek(l, today)?.let { m[l.path] = it }
        val cached = m.values.flatten()
        value = SportFeed.State(cached, if (cached.isEmpty()) 0 else m.size, ls.size)
        SportPerf.feedStart(m.size, ls.size, cached.size, SportWatch.readySportChannels(live) != null)   // T-322 step 0, test builds only
        coroutineScope {
            ls.forEach { l ->
                launch {
                    while (true) {
                        val ts = SportPerf.now()
                        val r = SportData.fetch(l, SportData.ymd(0, General.zone()), 15_000)
                        SportPerf.leagueDone(l.path, SportPerf.now() - ts, r.size)
                        m[l.path] = r
                        done.add(l.path)
                        SportFeed.put(r)
                        value = SportFeed.State(m.values.flatten(), maxOf(done.size, if (cached.isEmpty()) 0 else m.size), ls.size)
                        delay(SportFeed.interval(l, r))
                    }
                }
            }
        }
    }
    // Sports shows of the TV guide (once a minute, off the main thread)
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

    // T-230 (audit B7): Up from the content goes to the chosen tab, not to the nearest one
    val tabChoice = remember { FocusChoice() }
    tabChoice.target = ContentFocus.req
    // T-323: Back in the content goes to the chosen tab first, only from there into the sidebar (Home's handler), like Movies and Series.
    // In a list below an area Back first returns to the area.
    var hubFocused by remember { mutableStateOf(false) }
    var inTabRow by remember { mutableStateOf(false) }
    val backStep = SportHubLogic.back(hubFocused || (touch && sub != null), inTabRow, nav.stack.isNotEmpty(), quickOpen, sub != null)
    BackHandler(enabled = backStep != SportHubLogic.Back.PASS) {
        if (backStep == SportHubLogic.Back.CLOSE_SUB) { sub = null; HubMemory.sub = null }
        jump++
    }
    // T-337: true while the channel match runs; the rows then say "searching", never "no channel" (not indented on purpose)
    CompositionLocalProvider(LocalMatchPending provides SportWatch.matchPending(live)) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
    val split = SportTouchLogic.split(currentSizeClass(), maxWidth.value, maxHeight.value)
    SideEffect { hub.split = split }
    // Turned upright with a game next to the list: its page takes the whole screen
    LaunchedEffect(split) { if (!split) hub.pane?.let { hub.showPane(null); nav.open(HubPage.Match(it)) } }
    val side = hub.pane?.takeIf { split }
    val pane = remember(side?.key) { side?.let { g -> HubPane(g.key) { hub.showPane(null) } } }
    CompositionLocalProvider(LocalHubPane provides pane) {
    Row(Modifier.fillMaxSize()) {
    Column(Modifier.weight(1f).fillMaxHeight().onFocusChanged { hubFocused = it.hasFocus }) {
        // zIndex: the name below the focused quick settings button lies over the page
        val tabs: @Composable (Modifier) -> Unit = { m ->
            LazyRow(m, contentPadding = PaddingValues(start = DS.PageX - 13.dp, end = 6.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                items(SportHubLogic.tabRow(SportHubPrefs.hidden(), area), key = { it.name }) { a ->
                    // The chosen tab is where the focus lands when coming from the sidebar
                    HubTab(areaName(a), a == area, if (a == area) ContentFocus.req else null, if (touch) null else areaIcon(a)) {
                        area = a; sub = null; HubMemory.area = a; HubMemory.sub = null
                    }
                }
            }
        }
        if (Design.narrow) tabs(Modifier.fillMaxWidth().padding(top = 6.dp))   // T-394: held upright the areas have a line of their own
        Row(
            Modifier.fillMaxWidth().zIndex(1f).enterRemembered(tabChoice).padding(top = if (touch) 6.dp else 12.dp, bottom = 6.dp, end = DS.PageX).onFocusChanged { inTabRow = it.hasFocus },
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (Design.narrow) Spacer(Modifier.weight(1f)) else tabs(Modifier.weight(1f))
            HubFilterButton(filter)
            QuickSettings(text = false, onOpen = { quickOpen = it }) { close, leave ->
                SportQuickSettings(onClose = close, onAll = { leave(); onSettings() })
            }
        }
        when {
            // The channels and the TV guide need no results service; every other area says that the results are off
            area == SportHubLogic.Area.CHANNELS -> HubChannels(hub, filter)
            area == SportHubLogic.Area.TODAY && sub == SportHubLogic.Sub.LIVE && General.sportLive -> HubLive(feed, hub, filter, subReq) { hub.go(SportHubLogic.Area.TODAY) }
            area == SportHubLogic.Area.TODAY -> HubToday(feed, hub, filter, onSettings) { retry++ }
            !General.sportLive -> Column(Modifier.fillMaxSize().padding(horizontal = DS.PageX, vertical = 8.dp)) { HubResultsOff(ctx) }
            area == SportHubLogic.Area.SCHEDULE -> HubSchedule(hub, filter)
            sub == SportHubLogic.Sub.LEAGUES -> HubLeagues(hub, filter, subReq) { hub.go(SportHubLogic.Area.MINE) }
            sub == SportHubLogic.Sub.TEAMS -> HubTeams(hub, filter, subReq, onSettings) { hub.go(SportHubLogic.Area.MINE) }
            else -> HubMine(feed, hub, filter)
        }
    }
    if (side != null) Box(Modifier.weight(1f).fillMaxHeight()) { key(side.key) { MatchCenterPage(side, hub) } }
    }
    }
    }
    HubFocusRestore(nav)
    nav.stack.forEachIndexed { i, p ->
        key(i, p) {
            when (p) {
                is HubPage.Match -> MatchCenterPage(p.g, hub)
                is HubPage.League -> LeagueCenterPage(p.l, hub, p.tab)
                is HubPage.Team -> TeamCenterPage(p.l, p.t, hub)
                is HubPage.Player -> SportPlayerPage(p.l, p.id, p.name, hub)
                is HubPage.Watch -> WatchPage(p.g, hub)
            }
        }
    }
    hub.menuFor?.let { HubGameMenu(it, hub) }
    }
}

/** Results are switched off: says so and switches them on. */
@Composable
internal fun HubResultsOff(ctx: android.content.Context) =
    HubEmpty(AIcon.Live, "Live-Ergebnisse sind aus", "Ergebnisse, Tabellen und Spielpläne kommen von ESPN (inoffizielle Quelle). Schalte sie ein, um den Sports Hub zu nutzen.", "Einschalten") { General.setSportLive(ctx, true) }

/** The newest version of every game in [list] (the feed of the hub refreshes them). */
internal fun current(list: List<SportData.Game>): List<SportData.Game> = list.map { SportFeed.latest[it.key] ?: it }

/** Order of a competition by popularity: lower comes first, unknown ones last. */
internal fun popularity(g: SportData.Game): Int = SportData.POPULAR.indexOf(g.league).let { if (it < 0) 99 else it }

/** Games of [list] under the filter of the hub. */
internal fun HubFilter.of(list: List<SportData.Game>): List<SportData.Game> =
    SportFilterLogic.filter(list, sport, favOnly, { SportData.sportOf(it) }, { SportHubFavs.isFavGame(it) })

/** Can the user be reminded of [g]? Only of a game that has not started. */
internal fun canRemind(g: SportData.Game): Boolean = g.state == 0 && statusKind(g) == 0

/**
 * T-390: menu of a game (Menu key or long OK, long press on touch), the same everywhere: watch, reminder, page of the game. Only actions that
 * work now are listed. The first one has the focus.
 */
@Composable
private fun HubGameMenu(g: SportData.Game, hub: HubCtx) {
    val ctx = LocalContext.current
    val touch = isTouch()
    val close = { hub.menu(null) }
    val chans = hub.chansShown(g)
    val archive = SportArchiveMemory.hits[g.key].orEmpty()
    AppDialog(close, dim = QuickPanelLogic.DIM) {
        run {
            val first = remember { FocusRequester() }
            LaunchedEffect(Unit) { if (!touch) focusSoon(600) { runCatching { first.requestFocus() }.getOrDefault(false) } }
            Box(Modifier.fillMaxSize().touchScrim(close), contentAlignment = Alignment.Center) {
                val shape = RoundedCornerShape(DS.RadiusCapsule)
                Column(
                    Modifier.width(430.dp).touchCard().clip(shape).background(KeyWell).border(DS.Line, DS.GlassLine, shape).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(raw = true, text = gameTitle(g), color = Tok.TextHi, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 6.dp))
                    val entries = buildList<Triple<String, AIcon, () -> Unit>> {
                        if (archive.isNotEmpty() && g.state == 2) add(Triple("Von Anfang an ansehen", AIcon.History) { hub.playArchive(archive) })
                        if (chans.isNotEmpty() && g.state != 2) add(Triple(if (g.state == 1) "Live ansehen" else "Sender einschalten", AIcon.Play) { hub.watch(g) })
                        if (canRemind(g)) add(Triple(if (SportAlerts.hasReminder(g.key)) "Erinnerung entfernen" else "Erinnern", AIcon.Bell) { toggleGameReminder(ctx, g) })
                        add(Triple("Zum Spiel", AIcon.Info) { hub.open(g) })
                    }
                    entries.forEachIndexed { i, (text, icon, run) ->
                        QuickRow(if (i == 0) Modifier.focusRequester(first) else Modifier, onClick = { close(); run() }) { f ->
                            AppIcon(icon, if (f) Color.White else Accent2, size = 18.dp)
                            Text(text, color = Tok.TextHi, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
