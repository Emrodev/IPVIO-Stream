package com.ipvio.stream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * T-404: "Customize Sports Hub": the rail of the studio ([AppearanceStudio]) and the preview the hub draws meanwhile. The user orders and
 * switches the tabs and the parts of the overview, picks the size, the start tab and what stands in a game line ([SportHubLogic.Layout]).
 * T-749 (step 4): four pages one level below ([StudioSub]): arrangements, layout, overview, games. With "Classic" chosen the rail offers only what works there.
 * The preview shows invented games: nothing is requested from the results service and nothing of the user's data changes.
 */
internal fun openSportStudio(from: Int) = ViewLive.open(StudioLogic.SPORT_HUB, from)

/** Row id of the settings search hit that opens the studio. */
internal const val SPORT_STUDIO_ROW = "sporthub"

/** Channel every invented game of the preview names. */
internal const val SPORT_SAMPLE_CHANNEL = "Arena Sport 1"

/** Spot of the rows that change the look of the overview as a whole. */
private val OVERVIEW_SPOT = StudioLogic.sport("sec:all")

private fun sectionName(s: SportHubLogic.Section): String = when (s) {
    SportHubLogic.Section.FEATURED -> "Topspiel"
    SportHubLogic.Section.EXCITING -> SPORT_EXCITING
    SportHubLogic.Section.LIVE -> "Läuft jetzt"
    SportHubLogic.Section.UPCOMING -> "Als Nächstes"
    SportHubLogic.Section.AGAIN -> SPORT_AGAIN
    SportHubLogic.Section.FINALS -> "Ergebnisse von heute"
    SportHubLogic.Section.CHANNELS -> SPORT_CHANNELS_NOW
    SportHubLogic.Section.TABLE -> "Tabelle"
    SportHubLogic.Section.NEWS -> "Nachrichten"
}

private fun sectionHint(s: SportHubLogic.Section): String? = when (s) {
    SportHubLogic.Section.EXCITING -> SPORT_EXCITING_HINT
    SportHubLogic.Section.AGAIN -> SPORT_AGAIN_HINT
    SportHubLogic.Section.CHANNELS -> SPORT_CHANNELS_HINT
    SportHubLogic.Section.TABLE -> SPORT_TABLE_HINT
    else -> null
}

// ───────── Rail ─────────

/** The view the rail is built for: the stored one, so a view that is only tried in the open list does not take rows away. */
private fun newView(): Boolean = StudioTrial.stored().hub.look == SportHubLogic.Look.NEW.id

private fun save(st: StudioState, change: (SportHubLogic.Layout) -> SportHubLogic.Layout) = SportHubPrefs.apply(st.ctx, change(SportHubPrefs.layout()))

private fun trial(change: SportHubLogic.Layout.(Int) -> SportHubLogic.Layout): (StudioValues, Int) -> StudioValues = { v, i -> v.copy(hub = v.hub.change(i)) }

/** Id of the first row of the rail: "Classic" has no arrangements, because they set values only the new view uses. */
internal fun sportFirstRow(): String = (if (newView()) StudioSub.SPORT_SETS else StudioSub.SPORT_FRAME).title

/** The four pages. */
@Composable
internal fun SportHubRail() {
    val l = StudioTrial.stored().hub
    val new = newView()
    Hint("Die Vorschau zeigt Beispielspiele.")
    if (new) {
        val set = SportHubLogic.arrangementOf(l)
        StudioLink(
            StudioSub.SPORT_SETS, Lang.tr(set?.let { SPORT_SETS[it.ordinal].first } ?: if (SportHubLogic.asItComes(l)) "Standard" else SPORT_OWN), emptyList(), OVERVIEW_SPOT,
            SPORT_ARRANGEMENTS_HINT, SPORT_SETS[set?.ordinal ?: 0].first
        )
    }
    StudioLink(StudioSub.SPORT_FRAME, Lang.tr(SPORT_LOOKS[SportHubLogic.lookOf(l.look).id]), emptyList(), OVERVIEW_SPOT, SPORT_FRAME_HINT, SPORT_LOOK)
    StudioLink(StudioSub.SPORT_OVERVIEW, null, emptyList(), OVERVIEW_SPOT, if (new) SPORT_OVERVIEW_HINT else "Abschnitte der Übersicht", if (new) SPORT_COUNT else YOURS_ROW)
    StudioLink(StudioSub.SPORT_GAMES, null, emptyList(), OVERVIEW_SPOT, if (new) SPORT_GAMES_HINT else ROW_HINT, if (new) SPORT_GROUP else "Wappen")
}

private const val YOURS_ROW = "„Heute für dich“"
private const val ROW_HINT = "Was in einer Spielzeile steht."

/** Arrangements: the marked one is shown in the preview, OK writes its values; afterwards every value can be changed on its own. */
@Composable
internal fun SportSetPicks(st: StudioState) {
    val l = StudioTrial.stored().hub
    SportHubLogic.Arrangement.entries.forEach { a ->
        val (name, line) = SPORT_SETS[a.ordinal]
        val chosen = SportHubLogic.arrangementOf(l) == a
        StudioPick(
            name, chosen, emptyList(), null, listOf(line, if (chosen) SPORT_SET_ON else SPORT_SET_KEEPS),
            style = { it.copy(hub = SportHubLogic.arrange(a, it.hub)) }, spot = OVERVIEW_SPOT, trying = SPORT_SET_TRYING
        ) { save(st) { SportHubLogic.arrange(a, it) } }
    }
}

/** Layout: the view first, because it decides what the other pages offer; then the tabs, the columns and the size. */
@Composable
internal fun SportFramePage(st: StudioState) {
    val l = SportHubPrefs.layout()
    StudioChoice(SPORT_LOOK, SPORT_LOOKS, SportHubLogic.lookOf(l.look).id, OVERVIEW_SPOT, listOf(SPORT_LOOK_HINT), trial = trial { copy(look = it) }) { i -> save(st) { it.copy(look = i) } }
    if (newView()) {
        StudioChoice(SPORT_NAV, SPORT_NAVS, SportHubLogic.navLabelOf(l.navLabel).id, OVERVIEW_SPOT, listOf(SPORT_NAV_HINT), trial = trial { copy(navLabel = it) }) { i -> save(st) { it.copy(navLabel = i) } }
        StudioChoice("Spalten", listOf("Automatisch", SPORT_ONE_COLUMN, "Zwei Spalten"), l.cols, OVERVIEW_SPOT, listOf(SPORT_COLUMNS_HINT), trial = trial { copy(cols = it) }) { i -> save(st) { it.copy(cols = i) } }
    }
    StudioChoice(
        "Dichte", listOf("Kompakt", "Normal", "Groß"), SportHubLogic.densityOf(l.density).id, OVERVIEW_SPOT,
        listOf("Größe von Reitern, Spielzeilen und Schrift im Sports Hub. „Kompakt“ zeigt am meisten auf einen Blick."),
        trial = trial { copy(density = it) }
    ) { i -> save(st) { it.copy(density = i) } }
    val shown = l.tabs
    StudioChoice(
        "Start-Reiter", shown.map { tabName(it) }, shown.indexOf(l.startTab).coerceAtLeast(0), StudioLogic.sport(SportHubLogic.START_KEY),
        listOf("Diesen Reiter zeigt der Sports Hub beim Öffnen."),
        trial = trial { copy(start = shown[it].index) }
    ) { i -> save(st) { it.copy(start = shown[i].index) } }
    StudioHeading("Reiter")
    l.tabOrder.forEachIndexed { i, t ->
        // key: the row and the focus on it move together with the tab
        key(t) {
            val on = t.index !in l.hidden
            val canHide = SportHubLogic.canHide(l.hidden, t)
            StudioBlock(
                "t:" + t.id, tabName(t), on, canGrab = true, canHide = canHide, position = i, note = if (canHide) null else "Immer sichtbar",
                info = StudioInfo(tabName(t), StudioLogic.sport(SportHubLogic.tabKey(t)), blockKeys(st)) {
                    listOf(if (on) "Reiter oben im Sports Hub. Ausblenden nimmt ihn aus der Leiste." else "Versteckt: Der Reiter steht nicht in der Leiste.")
                },
                onMove = { d ->
                    save(st) { n -> n.copy(ownOrder = SportHubLogic.tabOrder(StudioLogic.moveShown(n.tabOrder.map { it.id }, t.id, d, fixedFirst = false).joinToString(","))) }
                },
                onToggle = { save(st) { n -> if (SportHubLogic.canHide(n.hidden, t)) n.copy(hidden = SportHubLogic.withTab(n.hidden, t, t.index in n.hidden)) else n } }
            )
        }
    }
    if (st.touch) Hint(TOUCH_BLOCKS)
}

/** Overview: how much it shows, then its parts. The optional ones stand at their place in the order and say what they need. */
@Composable
internal fun SportOverviewPage(st: StudioState) {
    val l = SportHubPrefs.layout()
    if (newView()) StudioChoice(
        SPORT_COUNT, listOf(Lang.tr("Automatisch")) + SportHubLogic.COUNTS.drop(1).map { it.toString() }, SportHubLogic.COUNTS.indexOf(l.sectionCount).coerceAtLeast(0), OVERVIEW_SPOT,
        listOf(SPORT_COUNT_HINT), raw = true, trial = trial { copy(sectionCount = SportHubLogic.COUNTS[it]) }
    ) { i -> save(st) { it.copy(sectionCount = SportHubLogic.COUNTS[i]) } }
    StudioSwitch(YOURS_ROW, l.yours, OVERVIEW_SPOT, listOf("Die Spiele deiner Teams neben dem Topspiel. Aus: Das Topspiel nutzt die ganze Breite.")) { on -> save(st) { it.copy(yours = on) } }
    StudioHeading("Abschnitte der Übersicht")
    val overview = SportHubLogic.Tab.OVERVIEW.index !in l.hidden
    l.offered.forEachIndexed { i, s ->
        key(s) {
            StudioBlock(
                "s:" + s.id, sectionName(s), s.id !in l.sectionsOff, canGrab = true, canHide = true, position = i,
                info = StudioInfo(sectionName(s), StudioLogic.sport(SportHubLogic.sectionKey(s)), blockKeys(st)) {
                    listOfNotNull(sectionHint(s), if (overview) "Abschnitt der Übersicht. Er erscheint, wenn es dafür etwas gibt." else "Der Reiter „Übersicht“ ist ausgeblendet. Deshalb ist dieser Abschnitt nicht zu sehen.")
                },
                onMove = { d -> save(st) { n -> n.copy(sectionOrder = SportHubLogic.moveSection(n.sectionOrder, n.offered, s, d)) } },
                onToggle = { save(st) { n -> n.copy(sectionsOff = if (s.id in n.sectionsOff) n.sectionsOff - s.id else n.sectionsOff + s.id) } }
            )
        }
    }
    if (st.touch) Hint(TOUCH_BLOCKS)
}

/** Games: how the lists are grouped, how a game looks and what stands in its line. */
@Composable
internal fun SportGamesPage(st: StudioState) {
    val l = SportHubPrefs.layout()
    val narrow = hubNarrow() || Design.narrow
    if (newView()) {
        // The schedule shows all games in one list, so the groups are seen best there
        StudioChoice(
            SPORT_GROUP, listOf("Wettbewerb", "Uhrzeit", SPORT_BY_SPORT), SportHubLogic.groupOf(l.group).id, StudioLogic.sport(SportHubLogic.tabKey(SportHubLogic.Tab.SCHEDULE)),
            listOf(SPORT_GROUP_HINT), trial = trial { copy(group = it) }
        ) { i -> save(st) { it.copy(group = i) } }
        StudioChoice(SPORT_ROW, SPORT_ROWS, SportHubLogic.rowStyleOf(l.rowStyle).id, OVERVIEW_SPOT, listOfNotNull(SPORT_ROW_HINT, SPORT_ROW_NARROW.takeIf { narrow }), trial = trial { copy(rowStyle = it) }) { i -> save(st) { it.copy(rowStyle = i) } }
        StudioHeading(SPORT_IN_ROW)
    }
    val rows = listOf(ROW_HINT)
    StudioSwitch("Wappen", l.crests, OVERVIEW_SPOT, rows) { on -> save(st) { it.copy(crests = on) } }
    StudioSwitch("Sendername", l.channel, OVERVIEW_SPOT, rows) { on -> save(st) { it.copy(channel = on) } }
    StudioSwitch("Liga", l.league, OVERVIEW_SPOT, rows) { on -> save(st) { it.copy(league = on) } }
}

// ───────── Preview ─────────

private const val SAMPLE_LEAGUE = "Nordliga"

private fun sampleTeam(name: String, score: String? = null, winner: Boolean = false) =
    SportData.Team(name, name, name.substringAfter(' ').take(3).uppercase(), null, score, winner, null, null, "")

private fun sample(id: Int, state: Int, start: Long, detail: String, home: SportData.Team, away: SportData.Team, league: String = SAMPLE_LEAGUE, sport: String = "Fußball") =
    SportData.Game("preview|$id", league, sport, start, state, detail, home, away)

/** T-749: the numbers of the invented games in line 1 of the frame. */
internal fun sampleNumbers(): SportFrameLogic.Numbers = sampleModel(0L, true).let { SportFrameLogic.Numbers(it.live.size, it.games.size) }

/**
 * Invented games around [now] (seconds): two running, four to come, two finished. Enough for every part of the overview. [more] (new view): games of four
 * competitions and three sports, and more of them than a part shows, because every game stands there once and every value of the studio has to be seen
 * in the preview (groups, games per part; T-749).
 */
private fun sampleModel(now: Long, more: Boolean): TodayModel {
    val h = 3600L
    val live = ArrayList(listOf(
        sample(1, 1, now - h, "82'", sampleTeam("FC Halvern", "2"), sampleTeam("SV Grauwacht", "1")),
        sample(2, 1, now - h, "31'", sampleTeam("TSV Ostermoor", "0"), sampleTeam("FC Kniephafen", "0"))
    ))
    val upcoming = ArrayList(listOf(
        sample(3, 0, now + h, "", sampleTeam("SV Marschfeld"), sampleTeam("VfB Heidekrug")),
        sample(4, 0, now + 2 * h, "", sampleTeam("FC Brackwasser"), sampleTeam("SG Torfmoor")),
        sample(5, 0, now + 3 * h, "", sampleTeam("BC Lindwarder"), sampleTeam("BG Leuchtfeuer")),
        sample(6, 0, now + 4 * h, "", sampleTeam("EC Nordkap"), sampleTeam("EV Schollenau"))
    ))
    val finals = ArrayList(listOf(
        sample(7, 2, now - 4 * h, "FT", sampleTeam("FC Seegras", "4", true), sampleTeam("SV Dornbusch", "2")),
        sample(8, 2, now - 5 * h, "FT", sampleTeam("SC Wellenbrook", "1"), sampleTeam("FC Turmdeich", "3", true))
    ))
    if (more) {
        // Competition, sport, and per game: id, home, away, then status with the score or the hours until the start
        fun run(id: Int, home: String, away: String, at: String, a: Int, b: Int, began: Double, league: String, sport: String = "Fußball") =
            live.add(sample(id, 1, now - (began * h).toLong(), at, sampleTeam(home, "$a"), sampleTeam(away, "$b"), league, sport))
        fun next(id: Int, home: String, away: String, hours: Double, league: String, sport: String = "Fußball") =
            upcoming.add(sample(id, 0, now + (hours * h).toLong(), "", sampleTeam(home), sampleTeam(away), league, sport))
        fun end(id: Int, home: String, away: String, a: Int, b: Int, ago: Double, league: String, sport: String = "Fußball") =
            finals.add(sample(id, 2, now - (ago * h).toLong(), "FT", sampleTeam(home, "$a", a > b), sampleTeam(away, "$b", b > a), league, sport))
        run(9, "SC Uferstadt", "FC Rantum", "88'", 1, 1, 1.0, CUP)
        run(10, "SV Pellworm", "TuS Ahlbeck", "12'", 0, 2, .25, CUP)
        run(11, "BC Norden", "BG Uelsby", "Q4", 84, 88, 1.5, HALL, "Basketball")
        run(12, "TV Cramsted", "BC Wyk", "Q2", 41, 39, .5, HALL, "Basketball")
        run(13, "EC Frosthagen", "EV Eisbek", "P3", 1, 4, 1.25, ICE, "Eishockey")
        run(14, "EV Dornum", "EC Oldsum", "P1", 0, 0, .25, ICE, "Eishockey")
        run(15, "FC Lunden", "SV Hooge", "54'", 3, 0, 1.0, SAMPLE_LEAGUE)
        run(16, "SV Kappeln", "FC Jever", "9'", 0, 1, .25, SAMPLE_LEAGUE)
        next(17, "SC Birkenau", "SV Quern", 1.0, CUP)
        next(18, "FC Garding", "TSV Tating", 2.0, CUP)
        next(19, "BC Meldorf", "TV Hafenkante", 1.5, HALL, "Basketball")
        next(20, "BG Klinkerhof", "BC Brunsholm", 3.0, HALL, "Basketball")
        next(21, "EC Fehmarn", "EV Rungholt", 2.5, ICE, "Eishockey")
        next(22, "EV Elsfleth", "EC Nordstrand", 4.0, ICE, "Eishockey")
        end(23, "BG Borsfleth", "BC Norden", 97, 112, 3.0, HALL, "Basketball")
        end(24, "EV Husum", "EC Frosthagen", 3, 2, 3.5, ICE, "Eishockey")
        end(25, "SV Oland", "FC Garding", 0, 0, 4.5, CUP)
        end(26, "FC Lunden", "SV Keitum", 2, 1, 5.5, SAMPLE_LEAGUE)
        upcoming.sortBy { it.start }
        finals.sortByDescending { it.start }
    }
    val games = live + upcoming + finals
    return TodayModel(
        if (more) games.sortedBy { it.start } else games, live, upcoming, finals, live[0], listOf(live[1], upcoming[0]),
        listOf(SportData.League(SAMPLE_LEAGUE, "preview", "Fußball")), emptyMap(),
        exciting = listOfNotNull(live[0], live.getOrNull(2))   // T-745: the two in their last minutes
    )
}

private const val CUP = "Inselpokal"
private const val HALL = "Hallenliga"
private const val ICE = "Eisliga"

/** T-749 (step 4): what the optional parts show in the preview: running shows of invented channels and an invented table. */
private fun sampleExtra(m: TodayModel, now: Long): OverviewExtra {
    val shows = listOf(
        SPORT_SAMPLE_CHANNEL to "FC Halvern – SV Grauwacht", "Arena Sport 2" to "TSV Ostermoor – FC Kniephafen", "Deich Sport" to "SC Uferstadt – FC Rantum",
        "Sport Nord" to "EC Frosthagen – EV Eisbek", "Hallen TV" to "BC Norden – BG Uelsby", "Lotsen TV" to "FC Lunden – SV Hooge", "Arena Sport 3" to "SV Pellworm – TuS Ahlbeck", "Sport Insel" to "TV Cramsted – BC Wyk"
    ).mapIndexed { i, (channel, show) ->
        SportLogic.Slot(Item("preview|ch$i", Kind.LIVE, channel, null, "", null, ""), EpgEntry(show, "", now - 1800L - i * 300L, now + 3600L), true)
    }
    val teams = listOf("FC Halvern", "SV Marschfeld", "TSV Ostermoor", "FC Seegras", "SV Grauwacht", "FC Lunden", "VfB Heidekrug", "SV Hooge")
    val rows = teams.mapIndexed { i, t -> SportStandings.Row(sampleTeam(t), "${i + 1}", listOf("17", "${11 - i}", "${3 + i % 2}", "${3 + i - i % 2}", "${36 - 3 * i + i % 2}")) }
    return OverviewExtra(SportShows(emptyList(), shows, emptyList(), emptyMap(), now), m.newsLeagues, SportStandings.Group("", listOf("Sp", "S", "U", "N", "Pkt"), rows), SPORT_SAMPLE_CHANNEL)
}

/**
 * The hub behind the studio: the overview with the user's layout, or for another [tab] its name over invented games. The part the marked
 * row of the rail is about comes into view.
 */
@Composable
internal fun HubPreview(hub: HubCtx, tab: SportHubLogic.Tab, layout: SportHubLogic.Layout) {
    val board = hubBoard()
    val (m, extra) = remember(board) { (System.currentTimeMillis() / 1000).let { now -> sampleModel(now, board).let { it to sampleExtra(it, now) } } }
    val hide = SportHubPrefs.hideResults
    val base = hubLayout()
    val parts = remember(m, layout, hide, base.per) { m.parts(layout, board, hide, base.per, m.finals.take(3)) }
    val pad = Modifier.padding(horizontal = DS.PageX)
    val lay = if (tab == SportHubLogic.Tab.OVERVIEW) base.fitting(parts, layout.sections) else base   // the other tabs always show their groups
    val list = rememberLazyListState()
    val mark = ViewLive.spot.keys.firstOrNull()
    LaunchedEffect(mark, tab, layout) {
        // Index of the marked part: the featured game and the news are one item, the others a heading and their rows (nothing when they are empty)
        fun part(games: List<SportData.Game>) = if (games.isEmpty()) 0 else 1 + lay.rows(games)
        var at = 0
        for (s in layout.sections) {
            if (mark == SportHubLogic.sectionKey(s)) { list.scrollToItem(at); return@LaunchedEffect }
            at += when (s) {
                SportHubLogic.Section.EXCITING -> part(parts.exciting)
                SportHubLogic.Section.LIVE -> part(parts.live)
                SportHubLogic.Section.UPCOMING -> part(parts.upcoming)
                SportHubLogic.Section.AGAIN -> part(parts.again)
                SportHubLogic.Section.FINALS -> part(parts.finals)
                SportHubLogic.Section.CHANNELS -> 2
                else -> 1
            }
        }
        list.scrollToItem(0)
    }
    LazyColumn(Modifier.fillMaxSize(), list, contentPadding = PaddingValues(top = hubTop(2.dp), bottom = 20.dp)) {
        if (tab != SportHubLogic.Tab.OVERVIEW) {
            val onLive = tab == SportHubLogic.Tab.LIVE
            if (!board) item(key = "head") { HubHead(tabName(tab), pad, top = 4.dp) }   // in the frame the tab says its name already
            hubCells(if (onLive) m.live else m.games, lay, { "p" + it.key }, pad) { g, mod -> GameCell(g, hub, mod) }
            if (onLive && board) {
                item(key = "soon") { HubHead("Als Nächstes", pad, top = 4.dp, action = "Spielplan") {} }
                hubCells(m.upcoming, lay, { "p" + it.key }, pad) { g, mod -> GameCell(g, hub, mod) }
            }
        } else if (layout.sections.isEmpty()) item(key = "custom") { Box(pad) { HubNoParts() } }
        else todayGames(parts, m.newsLeagues, hub, pad, lay, layout, extra) { _, p -> SampleNews(p) }
    }
}

/** The news row with invented headlines. */
@Composable
private fun SampleNews(pad: Modifier) {
    Column {
        HubHead("Nachrichten", pad)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(horizontal = DS.PageX, vertical = 3.dp)) {
            items(listOf("FC Halvern – SV Grauwacht", "SV Marschfeld – VfB Heidekrug", "FC Seegras – SV Dornbusch")) { headline ->
                HubCardFrame(Modifier.width(200.dp), 62.dp, {}) {
                    Text(raw = true, text = SAMPLE_LEAGUE, color = hubMark(), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(raw = true, text = headline, color = hubHi(), fontSize = 13.sp, lineHeight = 15.5.sp, fontWeight = FontWeight.SemiBold, minLines = 2, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
