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
 * The preview shows invented games: nothing is requested from the results service and nothing of the user's data changes.
 */
internal fun openSportStudio(from: Int) = ViewLive.open(StudioLogic.SPORT_HUB, from)

/** Row id of the settings search hit that opens the studio. */
internal const val SPORT_STUDIO_ROW = "sporthub"

/** Id of the first row of the rail. */
internal const val SPORT_FIRST_ROW = SPORT_LOOK

/** Channel every invented game of the preview names. */
internal const val SPORT_SAMPLE_CHANNEL = "Arena Sport 1"

/** Spot of the rows that change the look of the overview as a whole. */
private val OVERVIEW_SPOT = StudioLogic.sport("sec:all")

private fun sectionName(s: SportHubLogic.Section): String = when (s) {
    SportHubLogic.Section.FEATURED -> "Topspiel"
    SportHubLogic.Section.EXCITING -> SPORT_EXCITING
    SportHubLogic.Section.LIVE -> "Läuft jetzt"
    SportHubLogic.Section.UPCOMING -> "Als Nächstes"
    SportHubLogic.Section.FINALS -> "Ergebnisse von heute"
    SportHubLogic.Section.NEWS -> "Nachrichten"
}

// ───────── Rail ─────────

@Composable
internal fun SportHubRail(st: StudioState) {
    val ctx = st.ctx
    val l = SportHubPrefs.layout()
    fun now() = SportHubPrefs.layout()
    fun save(next: SportHubLogic.Layout) = SportHubPrefs.apply(ctx, next)

    Hint("Die Vorschau zeigt Beispielspiele.")
    // T-749: the view first: it decides how everything below looks
    StudioChoice(
        SPORT_LOOK, SPORT_LOOKS, SportHubLogic.lookOf(l.look).id, OVERVIEW_SPOT, listOf(SPORT_LOOK_HINT),
        trial = { v, i -> v.copy(hub = v.hub.copy(look = i)) }
    ) { save(now().copy(look = it)) }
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
                    val ids = now().tabOrder.map { it.id }
                    save(now().copy(ownOrder = SportHubLogic.tabOrder(StudioLogic.moveShown(ids, t.id, d, fixedFirst = false).joinToString(","))))
                },
                onToggle = {
                    val n = now()
                    if (SportHubLogic.canHide(n.hidden, t)) save(n.copy(hidden = SportHubLogic.withTab(n.hidden, t, t.index in n.hidden)))
                }
            )
        }
    }
    val shown = l.tabs
    StudioChoice(
        "Start-Reiter", shown.map { tabName(it) }, shown.indexOf(l.startTab).coerceAtLeast(0), StudioLogic.sport(SportHubLogic.START_KEY),
        listOf("Diesen Reiter zeigt der Sports Hub beim Öffnen."),
        trial = { v, i -> v.copy(hub = v.hub.copy(start = shown[i].index)) }
    ) { save(now().copy(start = shown[it].index)) }

    StudioHeading("Abschnitte der Übersicht")
    val overview = SportHubLogic.Tab.OVERVIEW.index !in l.hidden
    l.sectionOrder.forEachIndexed { i, s ->
        key(s) {
            val on = s.id !in l.sectionsOff
            StudioBlock(
                "s:" + s.id, sectionName(s), on, canGrab = true, canHide = true, position = i,
                info = StudioInfo(sectionName(s), StudioLogic.sport(SportHubLogic.sectionKey(s)), blockKeys(st)) {
                    listOfNotNull(SPORT_EXCITING_HINT.takeIf { s == SportHubLogic.Section.EXCITING }, if (overview) "Abschnitt der Übersicht. Er erscheint, wenn es dafür etwas gibt." else "Der Reiter „Übersicht“ ist ausgeblendet. Deshalb ist dieser Abschnitt nicht zu sehen.")
                },
                onMove = { d ->
                    val ids = now().sectionOrder.map { it.id }
                    save(now().copy(sectionOrder = SportHubLogic.sectionOrder(StudioLogic.moveShown(ids, s.id, d, fixedFirst = false).joinToString(","))))
                },
                onToggle = { val n = now(); save(n.copy(sectionsOff = if (s.id in n.sectionsOff) n.sectionsOff - s.id else n.sectionsOff + s.id)) }
            )
        }
    }
    StudioSwitch("„Heute für dich“", l.yours, OVERVIEW_SPOT, listOf("Die Spiele deiner Teams neben dem Topspiel. Aus: Das Topspiel nutzt die ganze Breite.")) { save(now().copy(yours = it)) }

    StudioHeading("Darstellung")
    StudioChoice(
        "Dichte", listOf("Kompakt", "Normal", "Groß"), SportHubLogic.densityOf(l.density).id, OVERVIEW_SPOT,
        listOf("Größe von Reitern, Spielzeilen und Schrift im Sports Hub. „Kompakt“ zeigt am meisten auf einen Blick."),
        trial = { v, i -> v.copy(hub = v.hub.copy(density = i)) }
    ) { save(now().copy(density = it)) }
    val rows = listOf("Was in einer Spielzeile steht.")
    StudioSwitch("Wappen", l.crests, OVERVIEW_SPOT, rows) { save(now().copy(crests = it)) }
    StudioSwitch("Sendername", l.channel, OVERVIEW_SPOT, rows) { save(now().copy(channel = it)) }
    StudioSwitch("Liga", l.league, OVERVIEW_SPOT, rows) { save(now().copy(league = it)) }
    if (st.touch) Hint(TOUCH_BLOCKS)
}

// ───────── Preview ─────────

private const val SAMPLE_LEAGUE = "Nordliga"

private fun sampleTeam(name: String, score: String? = null, winner: Boolean = false) =
    SportData.Team(name, name, name.substringAfter(' ').take(3).uppercase(), null, score, winner, null, null, "")

private fun sample(id: Int, state: Int, start: Long, detail: String, home: SportData.Team, away: SportData.Team) =
    SportData.Game("preview|$id", SAMPLE_LEAGUE, "Fußball", start, state, detail, home, away)

/** T-749: the numbers of the invented games in line 1 of the frame. */
internal fun sampleNumbers(): SportFrameLogic.Numbers = sampleModel(0L, true).let { SportFrameLogic.Numbers(it.live.size, it.games.size) }

/**
 * Invented games around [now] (seconds): two running, four to come, two finished. Enough for every part of the overview. [more] (new view): two
 * more running ones, because every game stands there once and "On now" would be empty (T-749).
 */
private fun sampleModel(now: Long, more: Boolean): TodayModel {
    val h = 3600L
    val live = listOf(
        sample(1, 1, now - h, "82'", sampleTeam("FC Halvern", "2"), sampleTeam("SV Grauwacht", "1")),
        sample(2, 1, now - h, "31'", sampleTeam("TSV Ostermoor", "0"), sampleTeam("FC Kniephafen", "0"))
    ) + if (!more) emptyList() else listOf(
        sample(9, 1, now - h, "88'", sampleTeam("SC Uferstadt", "1"), sampleTeam("FC Rantum", "1")),
        sample(10, 1, now - h, "12'", sampleTeam("SV Pellworm", "0"), sampleTeam("TuS Ahlbeck", "2"))
    )
    val upcoming = listOf(
        sample(3, 0, now + h, "", sampleTeam("SV Marschfeld"), sampleTeam("VfB Heidekrug")),
        sample(4, 0, now + 2 * h, "", sampleTeam("FC Brackwasser"), sampleTeam("SG Torfmoor")),
        sample(5, 0, now + 3 * h, "", sampleTeam("BC Lindwarder"), sampleTeam("BG Leuchtfeuer")),
        sample(6, 0, now + 4 * h, "", sampleTeam("EC Nordkap"), sampleTeam("EV Schollenau"))
    )
    val finals = listOf(
        sample(7, 2, now - 4 * h, "FT", sampleTeam("FC Seegras", "4", true), sampleTeam("SV Dornbusch", "2")),
        sample(8, 2, now - 5 * h, "FT", sampleTeam("SC Wellenbrook", "1"), sampleTeam("FC Turmdeich", "3", true))
    )
    return TodayModel(
        live + upcoming + finals, live, upcoming, finals, live[0], listOf(live[1], upcoming[0]),
        listOf(SportData.League(SAMPLE_LEAGUE, "preview", "Fußball")), emptyMap(),
        exciting = listOfNotNull(live[0], live.getOrNull(2))   // T-745: the two in their last minutes
    )
}

/**
 * The hub behind the studio: the overview with the user's layout, or for another [tab] its name over invented games. The part the marked
 * row of the rail is about comes into view.
 */
@Composable
internal fun HubPreview(hub: HubCtx, tab: SportHubLogic.Tab, layout: SportHubLogic.Layout) {
    val board = hubBoard()
    val m = remember(board) { sampleModel(System.currentTimeMillis() / 1000, board) }
    val hide = SportHubPrefs.hideResults
    val base = hubLayout()
    val parts = remember(m, layout, hide, base.per) { m.parts(layout, board, hide, base.per) }
    val pad = Modifier.padding(horizontal = DS.PageX)
    val lay = base.fitting(parts, layout.sections)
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
                SportHubLogic.Section.FINALS -> part(parts.finals)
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
        else todayGames(parts, m.newsLeagues, hub, pad, lay, layout) { _, p -> SampleNews(p) }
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
