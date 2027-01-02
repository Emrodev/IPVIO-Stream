package com.ipvio.stream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// T-749 (step 2): the lists of games in the new view of the Sports Hub: a scoreboard line per game, the games of a competition in one panel with
// thin lines and its name as the heading. In "Classic" nothing here is drawn ([HubLayout.board] is false). The rules are in [SportRowLogic].

/** Is this the new view? The one choice is made in `SportHub` ([LocalHubFrame]). */
@Composable
internal fun hubBoard(): Boolean = LocalHubFrame.current != null

/** How the open view lays out a list of games: [per] columns, [board] = panels, [heads] = the competitions as headings, [gap] = space the list itself puts between its items,
 * [names] = no heading names the competition, so each row does. [group] (T-749, step 4) = the headings are sports, or there are none and the games stand by kick-off time. */
internal class HubLayout(
    val per: Int, val board: Boolean, private val heads: Boolean, val gap: Dp, val names: Boolean = false, val group: SportHubLogic.Group = SportHubLogic.Group.COMPETITION
) {
    private fun sorted(games: List<SportData.Game>) = if (group == SportHubLogic.Group.TIME) SportRowLogic.byTime(games, { it.state == 2 }, { it.start }) else games
    private fun title(g: SportData.Game) = if (group == SportHubLogic.Group.SPORT) sportName(g) else g.groupName
    private fun groups(games: List<SportData.Game>) = SportRowLogic.groups(sorted(games), heads) { title(it) }
    fun lines(games: List<SportData.Game>) = SportRowLogic.lines(SportRowLogic.arrange(groups(games), per), per)
    /** [games] in the order in which they stand on the screen, for the cursor rules ([rememberCellHeir]). [hubCells] gets the list as it is and arranges it itself. */
    fun order(games: List<SportData.Game>): List<SportData.Game> = if (board && heads) SportRowLogic.arrange(groups(games), per).flatMap { it.items } else if (board) sorted(games) else games
    /** The overview: without headings when they would push too many games out of sight ([SportOverviewLogic.headingsFit]). One column has no such limit, and a grouping the user chose stays. */
    fun fitting(parts: OverviewGames, order: List<SportHubLogic.Section>): HubLayout =
        if (!board || !heads || per < 2 || group != SportHubLogic.Group.COMPETITION || SportOverviewLogic.headingsFit(parts.lists(order), parts.beside) { it.groupName }) this else HubLayout(per, board, false, gap, true)
    /** Number of list items [hubCells] makes of [games]. */
    fun rows(games: List<SportData.Game>): Int = if (board) lines(games).size else SportFilterLogic.rows(games, per).size
}

/** [comp] false = all games are of one competition that the page names already. "League" off in "Customize Sports Hub" also means no competitions as headings. */
@Composable
internal fun hubLayout(comp: Boolean = true, gap: Dp = 0.dp): HubLayout {
    val board = hubBoard()
    val group = if (board && comp) SportHubLogic.groupOf(SportHubPrefs.group) else SportHubLogic.Group.COMPETITION
    val heads = when (group) { SportHubLogic.Group.COMPETITION -> comp && SportHubPrefs.rowLeague; SportHubLogic.Group.TIME -> false; SportHubLogic.Group.SPORT -> true }
    return HubLayout(hubColumns(), board, heads, gap, names = group != SportHubLogic.Group.COMPETITION, group)
}

/** Sport of a game in the language of the app, as the heading of its group. */
private fun sportName(g: SportData.Game): String = Lang.tr(SportData.sportLabel(SportData.sportOf(g)).ifBlank { g.catName })

/** True inside a panel whose heading names the competition, so the row does not. */
private val LocalPanel = staticCompositionLocalOf { false }

/** Half of the gap between two panels that stand side by side. */
private val HALF = 3.dp

/** Lists of games for both views: "Classic" as before, else a line of games per item, the heading with the first line of its competition. */
internal fun LazyListScope.hubCells(list: List<SportData.Game>, lay: HubLayout, key: (SportData.Game) -> String, modifier: Modifier = Modifier, cell: @Composable (SportData.Game, Modifier) -> Unit) {
    if (!lay.board) return hubCells(list, lay.per, key, modifier, cell)
    val lines = lay.lines(list)
    val rows = lines.map { it.items }
    val keys = SportListLogic.holdRow(SportListLogic.rowKeys(rows, key), rows, HubCellFocus.held, key)
    items(lines.size, key = { i -> keys[i] }) { i ->
        // T-594: the line with the cursor moved in the list: it stays in sight, as after a key press
        val sight = remember { BringIntoViewRequester() }
        LaunchedEffect(i) { if (rows[i].any { key(it) in HubCellFocus.held }) sight.bringIntoView() }
        BoardLine(lines[i], modifier.bringIntoViewRequester(sight), lay.gap, lay.names, key) { g, mod ->
            val own = key(g)
            val row = keys[i]
            DisposableEffect(Unit) { onDispose { HubCellFocus.held.remove(own) } }
            cell(g, mod.onFocusChanged { f -> HubCellFocus.changed(own, row, f.hasFocus) })
        }
    }
}

/** The same list outside a lazy one, for a few games. */
@Composable
internal fun HubCellColumn(list: List<SportData.Game>, lay: HubLayout, cell: @Composable (SportData.Game, Modifier) -> Unit) =
    Column { lay.lines(list).forEach { l -> BoardLine(l, names = lay.names, id = { it.key }, cell = cell) } }

/** A few games in one panel of one column, without a heading ("Today for you"). */
@Composable
internal fun HubCellPanel(list: List<SportData.Game>, cell: @Composable (SportData.Game, Modifier) -> Unit) =
    Column { SportRowLogic.lines(SportRowLogic.groups(list, false) { "" }, 1).forEach { l -> BoardLine(l, id = { it.key }, cell = cell) } }

/** One line of a panel list: the surface of its panels, the headings when a competition begins here, the games with thin lines between them. */
@Composable
private fun BoardLine(line: SportRowLogic.Line<SportData.Game>, modifier: Modifier = Modifier, gap: Dp = 0.dp, names: Boolean = false, id: (SportData.Game) -> String, cell: @Composable (SportData.Game, Modifier) -> Unit) {
    val n = line.cells.size
    fun sides(k: Int, c: SportRowLogic.Cell<*>?): Modifier = Modifier.padding(start = if (k > 0 && c?.start != false) HALF else 0.dp, end = if (k < n - 1 && c?.end != false) HALF else 0.dp)
    Column(modifier.fillMaxWidth().then(if (line.last) Modifier.padding(bottom = maxOf(0.dp, SportRowLogic.GAP.dp - gap)) else Modifier.joinsNext(gap)).panels(line)) {
        if (line.heads.isNotEmpty()) Row(Modifier.fillMaxWidth()) {
            repeat(n) { k ->
                Text(
                    raw = true, text = line.heads.getOrNull(k).orEmpty(), color = Tok.TextMid, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).then(sides(k, line.cells[k])).padding(start = PAD, end = PAD, top = 1.dp)
                )
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            line.cells.forEachIndexed { k, c ->
                val g = c?.item
                // T-594: the cell belongs to its game, so it moves inside the line together with the cursor. The key stands outside the "if": inside
                // it Compose does not find the cell again in the other column
                key(if (g == null) k else id(g)) {
                    if (g == null) Spacer(Modifier.weight(1f))
                    else CompositionLocalProvider(LocalPanel provides !names) { cell(g, Modifier.weight(1f).then(sides(k, c)).thinLines(!c.bottom, !c.end)) }
                }
            }
        }
    }
}

/** The surfaces behind a line, rounded only where a panel begins or ends. */
private fun Modifier.panels(line: SportRowLogic.Line<*>): Modifier = drawWithCache {
    val n = line.cells.size
    val r = CornerRadius(DS.RadiusKey.toPx())
    val flat = CornerRadius.Zero
    val half = HALF.toPx()
    val rtl = layoutDirection == LayoutDirection.Rtl
    val path = Path()
    line.cells.forEachIndexed { k, c ->
        if (c != null) {
            val from = size.width * k / n + if (k > 0 && c.start) half else 0f
            val to = size.width * (k + 1) / n - if (k < n - 1 && c.end) half else 0f
            fun corner(row: Boolean, side: Boolean) = if (row && side) r else flat
            val left = if (rtl) c.end else c.start
            val right = if (rtl) c.start else c.end
            path.addRoundRect(RoundRect(
                Rect(if (rtl) size.width - to else from, 0f, if (rtl) size.width - from else to, size.height),
                corner(c.top, left), corner(c.top, right), corner(c.bottom, right), corner(c.bottom, left)
            ))
        }
    }
    val fill = Surf
    onDrawBehind { drawPath(path, fill) }
}

/** Thin line below a game that is not the last of its panel, and between the two columns of one panel. */
private fun Modifier.thinLines(below: Boolean, beside: Boolean): Modifier = this.drawBehind {
    val w = DS.Line.toPx()
    val inset = PAD.toPx()
    if (below) drawLine(DS.Hairline, Offset(inset, size.height - w / 2), Offset(size.width - inset, size.height - w / 2), w)
    if (beside) (if (layoutDirection == LayoutDirection.Rtl) w / 2 else size.width - w / 2).let { x -> drawLine(DS.Hairline, Offset(x, 0f), Offset(x, size.height), w) }
}.padding(bottom = if (below) DS.Line else 0.dp, end = if (beside) DS.Line else 0.dp)

/** Draws over the [gap] the list puts below this item, so the panel goes on without a break. */
private fun Modifier.joinsNext(gap: Dp): Modifier = if (gap == 0.dp) this else layout { m, c ->
    val p = m.measure(c)
    layout(p.width, maxOf(0, p.height - gap.roundToPx())) { p.place(0, 0) }
}

private val PAD = 8.dp

/**
 * Scoreboard line of a game, for [HubGameCell] in the new view: time, live mark or status with [day] below | both teams, one below the other,
 * with the scores in one column | star and bell | channel or archive channel. A game without a channel leaves that column empty. On a narrow screen
 * and on a phone the channel stands below the teams. On touch the place of the play or bell key stays, so the scores of all rows stand under each other.
 * T-749 (step 4): in the row style "one line" both teams stand beside the score ([BoardPair]); a field event and a long cricket score keep the two lines.
 */
@Composable
internal fun HubBoardRow(
    g: SportData.Game, line: ChanLine?, onMenu: (() -> Unit)?, modifier: Modifier, day: String?, archive: String?, comp: Boolean,
    onRemind: (() -> Unit)?, onPlay: (() -> Unit)?, onClick: () -> Unit
) {
    val kind = statusKind(g)
    val hide = SportFilterLogic.hidesScore(SportHubPrefs.hideResults, g.state)
    val lead = SportFilterLogic.scheduleLead(kind, statusText(g))
    val shown = LocalHubPane.current?.game == g.key
    val slim = hubNarrow() || Design.narrow || SportTouchLogic.channelBelow(currentSizeClass())
    val names = SportHubPrefs.rowChannel
    val single = hubOneLine() && (g.solo || hide || !SportFilterLogic.longScore(g.home.score, g.away.score))
    // The competition only where no heading names it (calendar, overview with many small competitions)
    val info = listOfNotNull(g.groupName.takeIf { comp && SportHubPrefs.rowLeague && !LocalPanel.current }, lead?.note).filter { it.isNotBlank() }.joinToString(" · ")
    val channel: @Composable (Modifier, Boolean) -> Unit = { m, end ->
        if (archive != null) Row(m, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp, if (end) Alignment.End else Alignment.Start)) {
            AppIcon(AIcon.History, hubMark(), size = 12.dp)
            Text(raw = true, text = archive, color = hubMark(), fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        } else if (line != null && names && line.state != SportStateLogic.Channel.NONE) HubChannelLine(line, m, end, 12.sp)
    }
    HubKey(onClick, modifier.heightIn(min = touchHeight(((if (single) SportRowLogic.ROW_LINE else SportRowLogic.ROW) - 1).dp)), fill = if (shown) lerp(Surf, AccentMark, 0.22f) else Surf, onMenu = onMenu, alignment = Alignment.CenterStart) {
        Row(Modifier.fillMaxWidth().padding(horizontal = PAD, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(Modifier.width(statusColumn(54.dp, 11.5.sp))) {
                if (lead == null) {
                    val t = hhmm(g.start)
                    HubNum(t, hubHi(), if (t.length > 5) 11.5.sp else 15.sp)
                } else if (kind == 1) LiveMark(statusText(g), 12)
                else Text(raw = true, text = lead.badge, color = if (LocalHubFocus.current) hubHi() else when (kind) { 3 -> DS.Warning; 4 -> DS.Error; else -> Tok.TextLow },
                    fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                if (day != null) Text(raw = true, text = day, color = hubLow(), fontSize = 11.5.sp, lineHeight = 14.sp, maxLines = 1, softWrap = false)
            }
            Column(Modifier.weight(1f)) {
                if (g.solo) {
                    val first = if (g.state != 0 && !hide) g.field.firstOrNull() else null
                    Text(raw = true, text = gameTitle(g), color = hubHi(), fontSize = 14.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = if (first == null) 2 else 1, overflow = TextOverflow.Ellipsis)
                    if (first != null) Text(raw = true, text = "1. " + first.name + (if (first.value.isNotBlank()) "  " + first.value else ""), color = hubLow(), fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                } else if (single) BoardPair(g, hide)
                else {
                    BoardTeam(g.home, g.away, g.state, hide)
                    BoardTeam(g.away, g.home, g.state, hide)
                }
                if (slim) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    channel(Modifier, false)   // first: it takes the room it needs, the clock gets the rest
                    if (info.isNotEmpty()) BoardInfo(info, Modifier.weight(1f, fill = false))
                }
            }
            Column(Modifier.width(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (SportHubFavs.isFavGame(g)) AppIcon(AIcon.Star, hubStar(), size = 12.dp)
                if (onRemind == null && SportAlerts.hasReminder(g.key)) AppIcon(AIcon.Bell, hubMark(), size = 12.dp)
            }
            if (!slim) Column(Modifier.weight(if (names || archive != null) 0.62f else 0.4f), horizontalAlignment = Alignment.End) {
                channel(Modifier, true)
                if (info.isNotEmpty()) BoardInfo(info)
            }
            if (isTouch()) Box(Modifier.width(touchHeight(34.dp))) {
                if (onPlay != null) HubIconKey(AIcon.Play, "Live ansehen", true, onPlay)
                else if (onRemind != null) HubIconKey(AIcon.Bell, "Erinnern", SportAlerts.hasReminder(g.key), onRemind)
            }
        }
    }
}

/** Both teams in one line with the score between them, so the scores of all rows stand under each other; the same rules for bold and dimmed names as [BoardTeam]. */
@Composable
private fun BoardPair(g: SportData.Game, hide: Boolean) {
    @Composable fun name(t: SportData.Team, other: SportData.Team, modifier: Modifier, align: TextAlign) = Text(
        raw = true, text = t.short, modifier = modifier, color = if (g.state == 2 && other.winner && !hide && !LocalHubFocus.current) Tok.TextLow else hubHi(), fontSize = 14.sp, lineHeight = 17.sp,
        fontWeight = if (t.winner && !hide) FontWeight.Bold else FontWeight.SemiBold, textAlign = align, maxLines = 1, overflow = TextOverflow.Ellipsis
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        name(g.home, g.away, Modifier.weight(1f), TextAlign.End)
        if (SportHubPrefs.rowCrests) LiveCrest(g.home.logo, g.home.abbr.ifBlank { g.home.short }, 16.dp)
        HubScore(g, 14.sp, 26.dp)
        if (SportHubPrefs.rowCrests) LiveCrest(g.away.logo, g.away.abbr.ifBlank { g.away.short }, 16.dp)
        name(g.away, g.home, Modifier.weight(1f), TextAlign.Start)
    }
}

/** A team with its score at the end of the line; the winner of a finished game is bold, the loser dimmed. A long score (cricket) takes room from the name. */
@Composable
private fun BoardTeam(t: SportData.Team, other: SportData.Team, state: Int, hide: Boolean) {
    val ink = if (state == 2 && other.winner && !hide && !LocalHubFocus.current) Tok.TextLow else hubHi()
    val score = if (hide) "–" else if (state == 0) null else t.score ?: if (other.score != null) "–" else null
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (SportHubPrefs.rowCrests) LiveCrest(t.logo, t.abbr.ifBlank { t.short }, 16.dp)
        Text(raw = true, text = t.short, modifier = Modifier.weight(1f), color = ink, fontSize = 14.sp, lineHeight = 17.sp, fontWeight = if (t.winner && !hide) FontWeight.Bold else FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (score != null) Text(
            raw = true, text = score, modifier = Modifier.widthIn(max = 110.dp), color = ink, fontSize = if (score.length > SportFilterLogic.LONG_SCORE) 12.sp else 14.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End, maxLines = 1, overflow = TextOverflow.Ellipsis, style = TNUM
        )
    }
}

/** Second line of the channel column: a status that is too long for the first one, or the competition. */
@Composable
private fun BoardInfo(text: String, modifier: Modifier = Modifier) =
    Text(raw = true, text = text, color = hubLow(), fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = modifier)
