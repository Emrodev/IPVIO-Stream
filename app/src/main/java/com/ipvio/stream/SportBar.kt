package com.ipvio.stream

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// T-390: controls of the Sports Hub in the key look (docs/DESIGN.md section 3). One base ([HubKey]) carries surface, focus and press of every
// control, row and card of the hub, on TV and on touch, so nothing in the hub draws its own focus.

/** True inside a hub element that has the focus or a finger on it: its texts and icons are white then ([hubHi], [hubLow], [hubMark]). */
internal val LocalHubFocus = compositionLocalOf { false }

/** Ink of the main text, of secondary text and of marks (channel, reminder) inside a [HubKey]. */
@Composable internal fun hubHi(): Color = if (LocalHubFocus.current) Color.White else Tok.TextHi
@Composable internal fun hubLow(): Color = if (LocalHubFocus.current) Color.White else Tok.TextLow
@Composable internal fun hubMark(): Color = if (LocalHubFocus.current) Color.White else Accent2
@Composable internal fun hubStar(): Color = if (LocalHubFocus.current) Color.White else DS.Gold

/** T-394: set inside the two columns of a tablet: the game shown at the right and how to close it. Null = the hub has the whole screen. */
internal class HubPane(val game: String, val close: () -> Unit)
internal val LocalHubPane = androidx.compose.runtime.compositionLocalOf<HubPane?> { null }

/** Is the hub too narrow for the columns of a game row (phone held upright)? The rows put competition and channel on a second line then. */
@Composable
internal fun hubNarrow(): Boolean =
    LocalHubPane.current != null || SportTouchLogic.narrow(androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp, LocalUiFactor.current)

/** Number with digits of equal width, so scores, times and table columns stand under each other. [text] is shown as given. */
@Composable
internal fun HubNum(text: String, color: Color, size: TextUnit, modifier: Modifier = Modifier, weight: FontWeight = FontWeight.Bold, align: TextAlign? = null) =
    Text(text, modifier, color = color, fontSize = size, fontWeight = weight, textAlign = align, maxLines = 1, softWrap = false, style = TNUM, raw = true)

/**
 * Base of every element of the hub: solid at rest, filled with the deep accent colour while it has the focus or a finger on it; the text stays
 * light. [onClick] null = a row that is only read (it takes the focus so the list can be scrolled with the remote). [onMenu] = Menu key or
 * long OK, long press on touch. [track] false for an element that must not be remembered as the last one of the content (tabs).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HubKey(
    onClick: (() -> Unit)?, modifier: Modifier = Modifier, fill: Color = Surf, line: Color = Color.Transparent, edge: Boolean = false,
    req: FocusRequester? = null, track: Boolean = true, onMenu: (() -> Unit)? = null, role: Role = Role.Button, radius: Dp = DS.RadiusKey,
    padding: PaddingValues = PaddingValues(), alignment: Alignment = Alignment.Center, content: @Composable BoxScope.() -> Unit
) {
    var f by remember { mutableStateOf(false) }
    val press = remember { MutableInteractionSource() }
    val pressed by press.collectIsPressedAsState()
    val hot = f || pressed
    val shape = RoundedCornerShape(radius)
    val ripple = androidx.compose.foundation.LocalIndication.current
    val own = req ?: remember { FocusRequester() }
    Box(
        modifier.keyClip(shape) { f }.background(focusFill(hot, fill)).focusOutline(hot, shape)
            .then(if (edge && !hot) Modifier.keyEdge() else Modifier)
            .then(if ((hot && Look.focusStyle == FocusLogic.ACCENT) || (!hot && line != Color.Transparent)) Modifier.border(DS.Line, if (hot) Accent2 else line, shape) else Modifier)
            .onFocusChanged { f = it.isFocused }
            .then(if (track) Modifier.trackFocus(own) else Modifier.focusRequester(own))
            .then(
                when {
                    onClick == null -> Modifier.focusable()
                    onMenu == null -> Modifier.clickable(press, ripple, role = role, onClick = onClick)
                    isTouch() -> Modifier.combinedClickable(press, ripple, role = role, onLongClick = onMenu, onClick = onClick)
                    else -> Modifier.favKeys(onMenu).clickable(press, ripple, role = role, onClick = onClick)
                }
            )
            .padding(padding),
        contentAlignment = alignment
    ) { CompositionLocalProvider(LocalHubFocus provides hot) { FocusInkScope(hot) { content() } } }
}

/** Area tab of the hub: icon and name, no surface at rest; the chosen one is brighter with an accent underline. */
@Composable
internal fun HubTab(text: String, active: Boolean, req: FocusRequester? = null, aicon: AIcon? = null, onClick: () -> Unit) {
    HubKey(onClick, Modifier.height(touchHeight(44.dp)).semantics { selected = active }, fill = Color.Transparent, req = req, track = req == null, role = Role.Tab) {
        val ink = if (LocalHubFocus.current) Color.White else if (active) Tok.TextHi else Tok.TextLow
        Row(Modifier.padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            if (aicon != null) AppIcon(aicon, ink, size = 18.dp)
            Text(text, color = ink, fontSize = 18.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold, maxLines = 1)
        }
        if (active && !LocalHubFocus.current) Box(Modifier.align(Alignment.BottomCenter).matchParentSize(), contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 13.dp).height(DS.ProgressHeight).background(AccentMark))
        }
    }
}

/** Tabs of a page (game, league, team): text with an accent underline, a hairline under the bar. [first] gets the focus when the page opens. */
@Composable
internal fun HubTabs(tabs: List<String>, cur: String, first: FocusRequester? = null, modifier: Modifier = Modifier, onSel: (String) -> Unit) {
    Column(modifier) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            itemsIndexed(tabs, key = { _, t -> t }) { i, t ->
                HubKey({ onSel(t) }, Modifier.height(touchHeight(42.dp)).semantics { selected = cur == t }, fill = Color.Transparent, req = if (i == 0) first else null, role = Role.Tab) {
                    val on = cur == t
                    Text(t, color = if (LocalHubFocus.current) Color.White else if (on) Tok.TextHi else Tok.TextLow, fontSize = 17.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold, maxLines = 1, modifier = Modifier.padding(horizontal = 13.dp))
                    if (on && !LocalHubFocus.current) Box(Modifier.matchParentSize(), contentAlignment = Alignment.BottomCenter) {
                        Box(Modifier.fillMaxWidth().padding(horizontal = 13.dp).height(DS.ProgressHeight).background(AccentMark))
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(DS.Line).background(DS.Hairline))
    }
}

/** Chosen sport and "Favorites only" of the hub (for this session), with the number of entries per sport on the open area. */
internal class HubFilter(sport: String?, favOnly: Boolean, private val changed: (String?, Boolean) -> Unit) {
    var sport by mutableStateOf(sport)
        private set
    var favOnly by mutableStateOf(favOnly)
        private set
    /** Entries per sport on the open area; the area writes it ([Counts]). */
    var counts by mutableStateOf<Map<String, Int>>(emptyMap())
    val active: Boolean get() = sport != null || favOnly
    fun pick(sport: String?, favOnly: Boolean = this.favOnly) { this.sport = sport; this.favOnly = favOnly; changed(sport, favOnly) }

    @Composable
    fun Counts(now: Map<String, Int>) = SideEffect { if (counts != now) counts = now }
}

/**
 * T-390: the one filter of the hub (before: a row of sport chips under the tabs). The button names the active choice; its list has
 * "Favorites only" first, then "All sports" and the sports with entries, each with its number.
 */
@Composable
internal fun HubFilterButton(filter: HubFilter) {
    var open by remember { mutableStateOf(false) }
    val sports = SportFilterLogic.chips(SportData.SPORTS.map { it.key }, filter.counts, filter.sport).mapNotNull { k -> SportData.SPORTS.firstOrNull { it.key == k } }
    val label = SportFilterLogic.filterLabel(
        filter.sport?.let { Lang.tr(SportData.sportLabel(it)) }, filter.favOnly, Lang.tr("Alle Sportarten"), Lang.tr("Nur Favoriten"), Lang.tr("Favoriten"))
    Box {
        HubChip(label, null, filter.active, Modifier.widthIn(max = 230.dp), icon = FIcon.Genre, caret = true, height = 34.dp) { open = true }
        if (open) {
            val names = listOf(Lang.tr("Nur Favoriten") + ": " + Lang.tr(if (filter.favOnly) "An" else "Aus"), Lang.tr("Alle Sportarten")) +
                sports.map { s -> Lang.tr(s.label) + (SportFilterLogic.chipCount(filter.counts[s.key] ?: 0)?.let { "  ·  $it" } ?: "") }
            val icons = listOf(if (filter.favOnly) AIcon.Star else AIcon.StarOutline) + List(sports.size + 1) { null }
            OptionPopup(names, 1 + (sports.indexOfFirst { it.key == filter.sport } + 1), { open = false }, icons) { i ->
                open = false
                if (i == 0) filter.pick(filter.sport, !filter.favOnly) else filter.pick(if (i == 1) null else sports[i - 2].key)
            }
        }
    }
}

/** Chip of the hub: solid key, the chosen one with an accent line and accent text. [count] follows the name, muted. [translate] = [name] is a German key. */
@Composable
internal fun HubChip(
    name: String, count: String?, active: Boolean, modifier: Modifier = Modifier, aicon: AIcon? = null, icon: FIcon? = null,
    translate: Boolean = false, caret: Boolean = false, height: Dp = 40.dp, onClick: () -> Unit
) {
    HubKey(onClick, modifier.height(touchHeight(height)), fill = Surf2, line = if (active) AccentMark else Color.Transparent, edge = true) {
        val ink = if (LocalHubFocus.current) Color.White else if (active) Accent2 else Tok.TextHi
        Row(Modifier.padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            if (icon != null) FilterIcon(icon, ink, 18.dp)
            if (aicon != null) AppIcon(aicon, ink, size = 16.dp)
            Text(name, color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, raw = !translate, modifier = Modifier.weight(1f, fill = false))
            if (count != null) HubNum(count, hubLow(), 15.sp, weight = FontWeight.Medium)
            if (caret) AppIcon(AIcon.Caret, ink, size = 14.dp)
        }
    }
}

/** Choice as one chip with a list. A blank [label] shows the value alone. [value] and [options] are shown as given. */
@Composable
internal fun HubDropdown(
    label: String, value: String, options: List<String>, selected: Int, active: Boolean, modifier: Modifier = Modifier,
    height: Dp = 40.dp, onPick: (Int) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        HubChip(if (label.isBlank()) value else Lang.tr(label) + ": " + value, null, active, caret = true, height = height) { open = true }
        if (open) OptionPopup(options, selected, { open = false }) { onPick(it); open = false }
    }
}

/** Day of the schedule: day name on top, date under it; the chosen one with an accent line. Both lines are shown as given. */
@Composable
internal fun HubDayChip(top: String, bottom: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    HubKey(onClick, modifier.widthIn(min = 98.dp).height(touchHeight(48.dp)), fill = Surf2, line = if (selected) AccentMark else Color.Transparent, edge = true) {
        Column(Modifier.padding(horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(top, color = if (LocalHubFocus.current) Color.White else if (selected) Accent2 else Tok.TextHi, fontSize = 16.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, raw = true)
            Text(bottom, color = hubLow(), fontSize = 15.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium, maxLines = 1, raw = true)
        }
    }
}

/**
 * Day row of the schedule: [chips] are day offsets to today ([SportFilterLogic.scheduleChips]), the calendar button lists the whole [range].
 * The row can be swiped sideways. [end] stands at the right edge and does not scroll (the archive switch).
 */
@Composable
internal fun HubDayBar(day: Int, chips: List<Int>, range: IntRange, end: (@Composable () -> Unit)? = null, onDay: (Int) -> Unit) {
    val now = System.currentTimeMillis() / 1000
    var open by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(end = DS.PageX), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(
            Modifier.weight(1f).horizontalScroll(androidx.compose.foundation.rememberScrollState()).padding(start = DS.PageX, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            chips.forEach { d ->
                val sec = now + d * 86_400L
                val top = when (SportFilterLogic.dayChipKind(d)) { -1 -> Lang.tr("Gestern"); 0 -> Lang.tr("Heute"); 1 -> Lang.tr("Morgen"); else -> weekdayLabel(sec) }
                HubDayChip(top, shortDateLabel(sec), d == day) { onDay(d) }
            }
            Box {
                val spoken = Lang.tr("Datum")
                HubKey({ open = true }, Modifier.size(touchHeight(48.dp)).semantics { contentDescription = spoken }, fill = Surf2, edge = true) { FilterIcon(FIcon.Year, hubHi(), 21.dp) }
                if (open) {
                    val all = range.toList()
                    val labels = all.map { d ->
                        when (d) { -1 -> Lang.tr("Gestern") + " · "; 0 -> Lang.tr("Heute") + " · "; 1 -> Lang.tr("Morgen") + " · "; else -> "" } + dayLabel(now + d * 86_400L)
                    }
                    OptionPopup(labels, all.indexOf(day).coerceAtLeast(0), { open = false }) { onDay(all[it]); open = false }
                }
            }
        }
        end?.invoke()
    }
}

/** Quiet link at the right end of a heading ("Show all"): text and chevron without a surface at rest. [text] is a German key. */
@Composable
internal fun HubMore(text: String, modifier: Modifier = Modifier, chevron: Boolean = true, onClick: () -> Unit) {
    HubKey(onClick, modifier.height(touchHeight(36.dp)), fill = Color.Transparent) {
        Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(text, color = hubMark(), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            if (chevron) AppIcon(AIcon.Right, hubMark(), size = 14.dp)
        }
    }
}

/** Switch of a bar ("In the archive only"): name and a check mark, accent line while it is on. [text] is a German key. */
@Composable
internal fun HubToggle(text: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) =
    HubChip(text, null, on, modifier.semantics { toggleableState = ToggleableState(on) }, aicon = if (on) AIcon.Check else AIcon.History, translate = true, height = 48.dp, onClick = onClick)

/** Square key with an icon only, for touch ("Remind me", "Channel" in a row). [label] is spoken (German key). */
@Composable
internal fun HubIconKey(icon: AIcon, label: String, on: Boolean, onClick: () -> Unit) {
    val spoken = Lang.tr(label)
    HubKey(onClick, Modifier.size(touchHeight(40.dp)).semantics { contentDescription = spoken }, fill = Surf2) {
        AppIcon(icon, if (LocalHubFocus.current) Color.White else if (on) Accent2 else Tok.TextHi, size = 20.dp)
    }
}

/** Key hints at the foot of a list, TV only (on touch the same actions are visible keys). [parts] are German keys. */
@Composable
internal fun HubHint(parts: List<String>, modifier: Modifier = Modifier) {
    if (isTouch()) return
    Row(modifier.fillMaxWidth().padding(start = DS.PageX, end = DS.PageX, top = 8.dp, bottom = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        parts.forEachIndexed { i, p ->
            if (i > 0) Box(Modifier.padding(horizontal = 12.dp).width(DS.Line).height(16.dp).background(DS.Hairline))
            Text(p, color = Tok.TextLow, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = if (i == parts.lastIndex) Modifier.weight(1f, fill = false) else Modifier)
        }
    }
}

/** Heading of a section: title, number, link at the right. More space above ([top]) than below. [raw] = [title] is shown as given. */
@Composable
internal fun HubHead(
    title: String, modifier: Modifier = Modifier, count: Int? = null, top: Dp = 20.dp, action: String? = null, size: TextUnit = 22.sp, raw: Boolean = false,
    // last, so that a trailing lambda at the call site binds here
    onAction: (() -> Unit)? = null
) {
    Row(modifier.fillMaxWidth().padding(top = top, bottom = 7.dp).heightIn(min = 36.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Tok.TextHi, fontSize = size, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, raw = raw, modifier = Modifier.weight(1f, fill = false))
            if (count != null) HubNum(count.toString(), Tok.TextLow, 16.sp, Modifier.padding(start = 9.dp), weight = FontWeight.SemiBold)
        }
        if (action != null && onAction != null) HubMore(action, onClick = onAction)
    }
}

/** Head of a list one level below an area ([SportHubLogic.Sub]): back button, title, number. */
@Composable
internal fun HubSubHead(title: String, count: Int?, req: FocusRequester, onBack: () -> Unit, end: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = DS.PageX, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        HubBack(req, onBack)
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Tok.TextHi, fontSize = 24.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (count != null) HubNum(count.toString(), Tok.TextLow, 17.sp, Modifier.padding(start = 10.dp), weight = FontWeight.SemiBold)
        }
        end?.invoke()
    }
}

/** Back key of a page or list: arrow only, the name is spoken. */
@Composable
internal fun HubBack(req: FocusRequester? = null, onBack: () -> Unit) {
    val spoken = Lang.tr("Zurück")
    HubKey(onBack, Modifier.size(touchHeight(44.dp)).semantics { contentDescription = spoken }, fill = Surf2, edge = true, req = req) { AppIcon(AIcon.Left, hubHi(), size = 20.dp) }
}
