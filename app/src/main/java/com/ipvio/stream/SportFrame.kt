package com.ipvio.stream

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// T-749: the frame of the new view of the Sports Hub, the same for all eight tabs: line 1 with title, numbers, the tools of the open tab, the
// sport filter and the keys of the hub, line 2 with the tabs. In the view "Classic" there is no frame ([LocalHubFrame] is null) and every tab
// draws its tools itself, as before. The rules (what fits into line 1, where Up and Down lead) are in [SportFrameLogic].

/** Where the open tab hands its tools to the frame ([HubTabTools]). */
@Stable
internal class HubFrameSlot {
    var tools by mutableStateOf<(@Composable RowScope.() -> Unit)?>(null)
    /** The tool Up or Down leads to (the chosen day); without it the first one. */
    var entry: FocusRequester? = null
    val group = FocusRequester()
    /** The tab the tools belong to: a tab that goes away does not clear the tools of the next one. */
    var owner: Any? = null
}

/** The frame around the open tab, also known to the pages above the tabs; null = the view "Classic". */
internal val LocalHubFrame = compositionLocalOf<HubFrameSlot?> { null }

/** Height of a tool in line 1: the same as the sport filter beside it. */
internal val HUB_TOOL = 30.dp

/** Top padding of the list of a tab: the same on all tabs in the new view, [classic] in the view "Classic". */
@Composable
internal fun hubTop(classic: Dp): Dp = if (LocalHubFrame.current != null) 4.dp else classic

/**
 * The tools of a tab. New view: [tools] stand in the frame, in line 1 or below the tabs. "Classic": [classic] is drawn here, in the page.
 * [entry] is attached to the tool that Up or Down should reach first.
 *
 * Inline on purpose: the frame is composed before the tab, and Compose loses the update of a remembered lambda that was already drawn in the
 * same pass (the archive kept showing the days it knew first). This way the frame gets a new lambda whenever the tab is composed again.
 */
@Composable
internal inline fun HubTabTools(entry: FocusRequester? = null, classic: @Composable () -> Unit, crossinline tools: @Composable RowScope.() -> Unit) {
    val slot = LocalHubFrame.current
    if (slot == null) classic() else HandTools(slot, entry) { { tools() } }
}

@Composable
internal fun HandTools(slot: HubFrameSlot, entry: FocusRequester?, tools: () -> (@Composable RowScope.() -> Unit)) {
    val owner = remember { Any() }
    SideEffect { slot.tools = tools(); slot.entry = entry; slot.owner = owner }
    DisposableEffect(slot) { onDispose { if (slot.owner === owner) { slot.tools = null; slot.entry = null } } }
}

/**
 * For a key that can go away while it has the cursor (a choice that became empty): the chosen tab takes the cursor then. [present] = the key
 * is on screen. Goes on the key or on what stands around it.
 */
@Composable
internal fun Modifier.handsOverToTab(present: Boolean): Modifier {
    val hot = remember { booleanArrayOf(false) }
    // Decided while the key is still there
    val lost = remember(present) { !present && hot[0] }
    LaunchedEffect(present) { if (lost) focusSoon(600) { runCatching { ContentFocus.req.requestFocus() }.getOrDefault(false) } }
    return this.onFocusChanged { hot[0] = it.hasFocus }
}

/** Running games and games of today under the filter of the hub, from the games the hub has anyway; counted off the main thread. */
@Composable
internal fun rememberHubNumbers(feed: State<SportFeed.State>, filter: HubFilter, preview: Boolean): State<SportFrameLogic.Numbers?> =
    produceState<SportFrameLogic.Numbers?>(null, feed, filter, preview) {
        if (preview) { value = sampleNumbers(); return@produceState }
        // Reads the states itself, so it counts again exactly when a game, the filter, a favorite or a channel decision changes
        withContext(Dispatchers.Default) {
            snapshotFlow { SportFrameLogic.numbers(filter.of(SportOnlyMine.apply(filter.mine, current(feed.value.games).distinctBy { it.key })).map { it.state }) }.collect { value = it }
        }
    }

/**
 * Up or Down into the group goes to the first of [targets] that takes the cursor; every other way in keeps the normal search. The move is not
 * cancelled: Compose sees that the cursor was sent elsewhere and stops, while after a cancelled one it goes on to the next element above.
 * [onUp] (T-755) sends the cursor somewhere else when it leaves the group with Up.
 */
internal fun Modifier.entersAt(onUp: (() -> Unit)? = null, targets: () -> List<FocusRequester>): Modifier =
    this.focusProperties {
        onEnter = {
            if (requestedFocusDirection == FocusDirection.Up || requestedFocusDirection == FocusDirection.Down) targets().any { t -> runCatching { t.requestFocus() }.getOrDefault(false) }
        }
        if (onUp != null) onExit = { if (requestedFocusDirection == FocusDirection.Up) onUp() }
    }.focusGroup()

/** [gap] above the element, but only when it draws something. */
private fun Modifier.gapAbove(gap: Dp): Modifier = this.layout { m, c ->
    val p = m.measure(c)
    val g = if (p.height == 0) 0 else gap.roundToPx()
    layout(p.width, p.height + g) { p.place(0, g) }
}

/**
 * The two lines above the tabs of the hub. [width] = room between the side margins. [marked] = the studio marks this tab, [keys] = Customize
 * and quick settings; [onSearch] opens the search (T-755). [onHead] tells whether the cursor is in line 1 or in the tabs (Back leads to the main menu from there).
 */
@Composable
internal fun HubFrame(
    slot: HubFrameSlot, width: Dp, tabs: List<SportHubLogic.Tab>, cur: SportHubLogic.Tab, list: LazyListState,
    numbers: SportFrameLogic.Numbers?, filter: HubFilter, marked: (SportHubLogic.Tab) -> Boolean, onHead: (Boolean) -> Unit,
    onPick: (SportHubLogic.Tab) -> Unit, onSearch: () -> Unit, keys: @Composable () -> Unit
) {
    val touch = isTouch()
    val high = touchHeight(32.dp)
    val line = linePlan(width)
    val filterGroup = remember { FocusRequester() }
    // Movable: the tools keep their state (an open conference) when a turned phone puts them on the other line
    val tools = remember(slot) {
        movableContentOf { inLine: Boolean ->
            Row(
                Modifier.focusRequester(slot.group).entersAt { listOfNotNull(slot.entry) },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp, if (inLine) Alignment.End else Alignment.Start)
            ) { slot.tools?.invoke(this) }
        }
    }
    // zIndex: the name below a focused key lies over the tabs and the page
    Column(Modifier.fillMaxWidth().zIndex(1f).padding(top = if (touch) 4.dp else DS.PageY, bottom = if (touch) 4.dp else 12.dp)) {
        Column(Modifier.onFocusChanged { onHead(it.hasFocus) }) {
            Row(
                Modifier.fillMaxWidth().zIndex(1f).entersAt { (if (line.tools) listOfNotNull(slot.entry, slot.group) else emptyList()) + filterGroup }.padding(horizontal = DS.PageX).heightIn(min = high),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SportFrameLogic.GAP.dp)
            ) {
                if (line.title) Text("Sport", color = Tok.TextHi, fontSize = TITLE, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                if (line.numbers && numbers != null) HubNum(numbersText(numbers.live.toString(), numbers.today.toString()), Tok.TextMid, NUMBERS, Modifier.padding(start = 4.dp), weight = FontWeight.Medium)
                if (line.tools) Box(Modifier.weight(1f).padding(start = 8.dp), contentAlignment = Alignment.CenterEnd) { tools(true) } else Spacer(Modifier.weight(1f))
                Box(Modifier.focusRequester(filterGroup).focusGroup()) { HubFilterButton(filter, line.compact) }
                HeaderKey(HUB_SEARCH, AIcon.Search, showText = false, onClick = onSearch)
                keys()
            }
            LazyRow(
                Modifier.padding(top = if (touch) 0.dp else 8.dp).fillMaxWidth().entersAt { listOf(ContentFocus.req) }, state = list,
                contentPadding = PaddingValues(horizontal = DS.PageX), horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                items(tabs, key = { it.name }) { t ->
                    val on = t == cur
                    // The chosen tab is where the focus lands when coming from the sidebar
                    Box(Modifier.studioMark(marked(t))) { FrameTab(t, on, SportFrameLogic.badge(numbers).takeIf { t == SportHubLogic.Tab.LIVE }, if (on) ContentFocus.req else null) { onPick(t) } }
                }
            }
            Box(Modifier.padding(horizontal = DS.PageX).fillMaxWidth().height(DS.Line).background(DS.Hairline))
        }
        if (!line.tools) Box(Modifier.gapAbove(if (touch) 4.dp else 8.dp).padding(horizontal = DS.PageX).fillMaxWidth()) { tools(false) }
    }
}

private val TITLE = 22.sp
private val NUMBERS = 12.5.sp

private fun numbersText(live: String, today: String) = Lang.tr("{0} live · {1} heute").replace("{0}", live).replace("{1}", today)

/** [SportFrameLogic.line] for the texts of the app language, the font and the text size of the device. */
@Composable
private fun linePlan(width: Dp): SportFrameLogic.Line {
    val measure = rememberTextMeasurer()
    val density = LocalDensity.current
    val font = General.fontFamily()
    val key = touchHeight(dpx(48))
    val title = Lang.tr("Sport")
    val numbers = numbersText("00", "000")
    return remember(width, density, font, key, title, numbers) {
        fun wide(text: String, style: TextStyle) = with(density) { measure.measure(text, style.copy(fontFamily = font), softWrap = false, density = density).size.width.toDp().value }
        SportFrameLogic.line(width.value, wide(title, TextStyle(fontSize = TITLE, fontWeight = FontWeight.Bold)), 4f + wide(numbers, TNUM.copy(fontSize = NUMBERS, fontWeight = FontWeight.Medium)), key.value, density.fontScale)
    }
}

/**
 * Tab of the frame: icon and name, the chosen one on the tinted accent surface of the main menu's open entry. [badge] = number of running
 * games. The page tabs inside the hub ([HubTabs]) keep the underline: they are one level below.
 * T-749 (step 4): the user can choose the name or the icon alone. With icons the chosen tab keeps its name, and the name of another one hangs below it
 * while it has the cursor, as with the keys at the end of a header.
 */
@Composable
private fun FrameTab(t: SportHubLogic.Tab, active: Boolean, badge: String?, req: FocusRequester?, onClick: () -> Unit) {
    val label = SportHubLogic.navLabelOf(SportHubPrefs.navLabel)
    val named = active || label != SportHubLogic.NavLabel.ICON
    val spoken = Lang.tr(tabName(t))
    val high = touchHeight(32.dp)
    var hot by remember { mutableStateOf(false) }
    Box {
        HubKey(
            onClick, Modifier.height(high).widthIn(min = high).onFocusChanged { hot = it.isFocused }.semantics { selected = active; if (!named) contentDescription = spoken },
            fill = if (active) AccentMark.copy(alpha = .16f) else Color.Transparent, req = req, track = req == null, role = Role.Tab
        ) {
            val ink = if (LocalHubFocus.current) Color.White else if (active) AccentMark else Tok.TextMid
            Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (label != SportHubLogic.NavLabel.TEXT) TabIcon(t, ink)
                if (named) Text(tabName(t), color = ink, fontSize = 14.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold, maxLines = 1, softWrap = false)
                if (badge != null) HubLiveBadge(badge)
            }
        }
        // No size of its own, so the other tabs stay where they are
        if (hot && !named) Box(Modifier.align(Alignment.BottomCenter).layout { m, _ -> m.measure(Constraints()).let { p -> layout(0, 0) { p.place(-p.width / 2, 4.dp.roundToPx()) } } }) { HangingName(tabName(t)) }
    }
}

/** Number of running games on red, the same with and without the cursor (tab "Live", list of leagues). */
@Composable
internal fun HubLiveBadge(count: String) = FocusInkScope(false) {
    Box(Modifier.heightIn(min = 16.dp).widthIn(min = 16.dp).clip(RoundedCornerShape(DS.RadiusBadge)).background(DS.SignLive).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
        HubNum(count, Color.White, 11.5.sp)
    }
}

/** Icons the app has already; the ones with a page in the main menu use its icon. */
@Composable
private fun TabIcon(t: SportHubLogic.Tab, ink: Color) = when (t) {
    SportHubLogic.Tab.OVERVIEW -> MenuIcon(MenuLogic.HOME, ink, Modifier.size(17.dp))
    SportHubLogic.Tab.LIVE -> AppIcon(AIcon.Live, ink, size = 15.dp)
    SportHubLogic.Tab.SCHEDULE -> FilterIcon(FIcon.Year, ink, 15.dp)
    SportHubLogic.Tab.LEAGUES -> MenuIcon(MenuLogic.SPORT, ink, Modifier.size(17.dp))
    SportHubLogic.Tab.TEAMS -> AppIcon(AIcon.Person, ink, size = 15.dp)
    SportHubLogic.Tab.FAVORITES -> AppIcon(AIcon.StarOutline, ink, size = 15.dp)
    SportHubLogic.Tab.CHANNELS -> MenuIcon(LIVE_TV, ink, Modifier.size(17.dp))
    SportHubLogic.Tab.ARCHIVE -> MenuIcon(MenuLogic.ARCHIVE, ink, Modifier.size(17.dp))
}

/** Main menu id of Live TV. */
private const val LIVE_TV = 3
