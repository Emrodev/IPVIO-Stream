package com.ipvio.stream

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * T-262a: the sport bar under the tabs of the Sports Hub, the same on every tab that uses it (see [SportFilterLogic.BAR_TABS]).
 * "All" and every sport with games, each with its number after the name, and the "Favorites only" button at the right.
 * [chosenReq] sits on the chosen chip: Down from the tab bar lands there (not on the nearest chip). The choice is kept in
 * memory for the session only.
 *
 * T-321b: rebuilt after the draft (`docs/design/sports-hub/part-tab-bar.html`): a hairline above the row, rectangular chips
 * ([HubChip], 4.5 dp corners, the chosen one with an accent outline), the number in a muted weight after the name, a gap
 * before the button and a soft fade where the chip row runs under the button (before: a half chip showed next to it).
 */
@Composable
internal fun HubSportBar(
    sel: String?, counts: Map<String, Int>, favOnly: Boolean, chosenReq: FocusRequester,
    onSport: (String?) -> Unit, onFavOnly: (Boolean) -> Unit
) {
    val sports = SportFilterLogic.chips(SportData.SPORTS.map { it.key }, counts, sel).mapNotNull { k -> SportData.SPORTS.firstOrNull { it.key == k } }
    val total = counts.values.sum()
    @Composable fun mod(chosen: Boolean) = if (chosen) Modifier.trackFocus(chosenReq) else Modifier.trackFocus()
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.padding(horizontal = DS.PageX).fillMaxWidth().height(hd(1)).background(DS.Hairline))
        Row(Modifier.fillMaxWidth().padding(top = hd(8)), verticalAlignment = Alignment.CenterVertically) {
            LazyRow(
                Modifier.weight(1f).fadeEnd(), horizontalArrangement = Arrangement.spacedBy(hd(6)),
                contentPadding = PaddingValues(start = DS.PageX, end = hd(24), top = hd(2), bottom = hd(2))
            ) {
                item(key = "all") {
                    HubChip(Lang.tr("Alle"), SportFilterLogic.chipCount(total), sel == null, mod(sel == null)) { onSport(null) }
                }
                items(sports, key = { it.key }) { s ->
                    HubChip(Lang.tr(s.label), SportFilterLogic.chipCount(counts[s.key] ?: 0), sel == s.key, mod(sel == s.key)) { onSport(if (sel == s.key) null else s.key) }
                }
            }
            Spacer(Modifier.width(hd(6)))
            HubChip("Nur Favoriten", null, favOnly, Modifier.trackFocus(), aicon = if (favOnly) AIcon.Star else AIcon.StarOutline, translate = true) { onFavOnly(!favOnly) }
            Spacer(Modifier.width(DS.PageX))
        }
    }
}

/** T-321b: fades the last 24 dp of a scrolling row to transparent, so a chip cut by the button next to it is not read as a chip. */
private fun Modifier.fadeEnd(): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val w = hd(24).toPx()
        drawRect(
            Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = size.width - w, endX = size.width),
            topLeft = Offset(size.width - w, 0f), size = androidx.compose.ui.geometry.Size(w, size.height), blendMode = BlendMode.DstIn
        )
    }

/**
 * T-321b: sport chip and bar button of the Sports Hub (draft: `.sp`). 33 dp high (48 real dp on touch), [DS.RadiusHub] corners,
 * no pill. At rest a faint fill and hairline; chosen: accent outline and faint accent fill; focus: white fill, dark ink (as
 * everywhere). [count] is drawn after the name in a muted weight. Hub-local on purpose: [FilterPill] is used app-wide and stays as it is.
 * [translate] = false for names that are already in the user's language (sport names pass through [Lang.tr] by the caller).
 */
@Composable
internal fun HubChip(
    name: String, count: String?, active: Boolean, modifier: Modifier = Modifier, aicon: AIcon? = null,
    translate: Boolean = false, caret: Boolean = false, height: Dp = hd(33), onClick: () -> Unit
) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusHub)
    Row(
        modifier
            .height(touchHeight(height))
            .clip(shape)
            .background(if (f) DS.FocusFill else if (active) AccentMark.copy(alpha = 0.14f) else DS.Overlay1)
            .border(if (active && !f) hd(1.5) else hd(1), if (f) DS.FocusFill else if (active) AccentMark else DS.Hairline, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = hd(12)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(hd(6))
    ) {
        if (aicon != null) AppIcon(aicon, if (f) DS.FocusInk else Tok.TextMid, size = hd(15))
        Text(name, color = if (f) DS.FocusInk else if (active) Color.White else Tok.TextMid, fontSize = hs(15), fontWeight = FontWeight.SemiBold, maxLines = 1, raw = !translate)
        if (count != null) Text(count, color = if (f) DS.FocusInk else Tok.TextLow, fontSize = hs(15), fontWeight = FontWeight.Medium, maxLines = 1, raw = true)
        if (caret) AppIcon(AIcon.Caret, if (f) DS.FocusInk else Tok.TextMid, size = hd(14))
    }
}

/**
 * T-321a: competition dropdown of the Live tab (draft: `.dd`, 39 dp high, "Competition: All" with a caret). Same look as [HubChip]
 * (hub-local; [DropdownPill] stays as it is for the other screens). [value] is shown as given, [options] fill the popup.
 */
@Composable
internal fun HubDropdown(
    label: String, value: String, options: List<String>, selected: Int, active: Boolean, modifier: Modifier = Modifier,
    height: Dp = hd(39), onPick: (Int) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box {
        // T-321f: a blank [label] shows the value alone (Leagues table: "Bundesliga" with a caret, draft `.dd`)
        HubChip(if (label.isBlank()) value else Lang.tr(label) + ": " + value, null, active, modifier, caret = true, height = height) { open = true }
        if (open) OptionPopup(options, selected, { open = false }) { onPick(it); open = false }
    }
}

/**
 * T-321b: tab of the Sports Hub tab bar (draft: `.tab`). No fill at rest, icon and name; the chosen tab has a 2.25 dp accent
 * underline and brighter ink; focus: white fill with [DS.RadiusHub] top corners and dark ink (the underline is white then).
 * Hub-local: [TopTab] stays for the other screens.
 */
@Composable
internal fun HubTab(text: String, active: Boolean, modifier: Modifier = Modifier, aicon: AIcon? = null, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(topStart = DS.RadiusHub, topEnd = DS.RadiusHub)
    val ink = if (f) DS.FocusInk else if (active) Tok.TextHi else Tok.TextLow
    Row(
        modifier
            .height(touchHeight(hd(37.5)))
            .clip(shape)
            .background(if (f) DS.FocusFill else Color.Transparent)
            .drawBehind {
                if (active && !f) drawRect(AccentMark, topLeft = Offset(0f, size.height - hd(2.25).toPx()), size = androidx.compose.ui.geometry.Size(size.width, hd(2.25).toPx()))
            }
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = hd(8)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(hd(5))
    ) {
        if (aicon != null) AppIcon(aicon, ink, size = hd(15))
        Text(text, color = ink, fontSize = hs(15), fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** T-321b: the square quick settings button at the end of the tab bar (draft: `.ib`, 37.5 dp, hairline border, [DS.RadiusHub] corners). */
@Composable
internal fun HubIconButton(aicon: AIcon, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusHub)
    Box(
        modifier
            .size(touchHeight(hd(37.5)))
            .clip(shape)
            .background(if (f) DS.FocusFill else Color.Transparent)
            .border(hd(1), if (f) DS.FocusFill else DS.Hairline, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { AppIcon(aicon, if (f) DS.FocusInk else Tok.TextMid, size = hd(16)) }
}

/**
 * T-321c: day chip of the Schedule (draft: `.day`, 132 x 60 px = 99 x 45 dp): two lines, the day name in bold on top ("Today", "Monday"),
 * the date under it ("Mon 21 Apr"). Chosen: accent outline and faint accent fill; focus: white fill, dark ink. Hub-local ([FilterPill] stays).
 * Both lines are given in the user's language by the caller.
 */
@Composable
internal fun HubDayChip(top: String, bottom: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusHub)
    Column(
        modifier
            .widthIn(min = hd(99))
            .height(touchHeight(hd(45)))
            .clip(shape)
            .background(if (f) DS.FocusFill else if (selected) AccentMark.copy(alpha = 0.12f) else DS.Overlay1)
            .border(if (selected && !f) hd(1.5) else hd(1), if (f) DS.FocusFill else if (selected) AccentMark else DS.Hairline, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = hd(9)),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Text(top, color = if (f) DS.FocusInk else Tok.TextHi, fontSize = hs(15.75), fontWeight = FontWeight.Bold, maxLines = 1, raw = true)
        Text(bottom, color = if (f) DS.FocusInk else Tok.TextMid, fontSize = hs(15), fontWeight = FontWeight.SemiBold, maxLines = 1, raw = true)
    }
}

/**
 * T-321c: the day row of the Schedule (draft: day chips with a 9 dp gap and a square calendar button): [chips] are day offsets to today
 * ([SportFilterLogic.scheduleChips]), the calendar button lists the whole [range] in a popup. The row scrolls sideways on a narrow screen.
 */
@Composable
internal fun HubDayBar(day: Int, chips: List<Int>, range: IntRange, onDay: (Int) -> Unit) {
    val now = System.currentTimeMillis() / 1000
    var open by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()).padding(start = DS.PageX, end = DS.PageX, top = hd(6)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(hd(9))
    ) {
        chips.forEach { d ->
            val sec = now + d * 86_400L
            val top = when (SportFilterLogic.dayChipKind(d)) { -1 -> Lang.tr("Gestern"); 0 -> Lang.tr("Heute"); 1 -> Lang.tr("Morgen"); else -> weekdayLabel(sec) }
            HubDayChip(top, shortDateLabel(sec), d == day, Modifier.trackFocus()) { onDay(d) }
        }
        Box {
            val shape = RoundedCornerShape(DS.RadiusHub)
            var f by remember { mutableStateOf(false) }
            Box(
                Modifier.size(touchHeight(hd(45))).clip(shape).background(if (f) DS.FocusFill else DS.Overlay1)
                    .border(hd(1), if (f) DS.FocusFill else DS.Hairline, shape)
                    .onFocusChanged { f = it.isFocused }.trackFocus().clickable { open = true },
                contentAlignment = Alignment.Center
            ) { FilterIcon(FIcon.Year, if (f) DS.FocusInk else Tok.TextMid, hd(20)) }
            if (open) {
                val all = range.toList()
                val labels = all.map { d ->
                    val sec = now + d * 86_400L
                    when (d) { -1 -> Lang.tr("Gestern") + " · "; 0 -> Lang.tr("Heute") + " · "; 1 -> Lang.tr("Morgen") + " · "; else -> "" } + dayLabel(sec)
                }
                OptionPopup(labels, all.indexOf(day).coerceAtLeast(0), { open = false }) { onDay(all[it]); open = false }
            }
        }
    }
}

/**
 * T-321d: "Show all" style button at the right end of a section heading (draft: `.more`, 15 sp, 4.5 dp corners, chevron after the text).
 * Focus: white fill, dark ink. Hub-local: [FilterPill] stays as it is for the other screens. [text] is a German key (translated).
 */
@Composable
internal fun HubMore(text: String, modifier: Modifier = Modifier, chevron: Boolean = true, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusHub)
    val ink = if (f) DS.FocusInk else Tok.TextMid
    Row(
        modifier
            .height(touchHeight(hd(33)))
            .clip(shape)
            .background(if (f) DS.FocusFill else Color.Transparent)
            .onFocusChanged { f = it.isFocused }
            .trackFocus()
            .clickable(onClick = onClick)
            .padding(horizontal = hd(10.5)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(hd(4.5))
    ) {
        Text(text, color = ink, fontSize = hs(15), fontWeight = FontWeight.SemiBold, maxLines = 1)
        if (chevron) AppIcon(AIcon.Right, ink, size = hd(13.5))
    }
}

/**
 * T-321e: switch button of the Archive day row (draft: `.tg` + `.sw`, 36 dp high, 4.5 dp corners): [text] and a small switch (33 x 18 dp,
 * accent track and dark knob at the right when [on]; faint track and light knob at the left when off). Focus: white fill, dark ink.
 * Hub-local: [FilterPill] stays as it is for the other screens. [text] is a German key (translated).
 */
@Composable
internal fun HubToggle(text: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusHub)
    Row(
        modifier
            .height(touchHeight(hd(36)))
            .clip(shape)
            .background(if (f) DS.FocusFill else DS.Overlay1)
            .border(hd(1), if (f) DS.FocusFill else DS.Hairline, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(role = Role.Switch, onClick = onClick)
            .padding(horizontal = hd(12)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(hd(9))
    ) {
        Text(text, color = if (f) DS.FocusInk else Tok.TextHi, fontSize = hs(15), fontWeight = FontWeight.SemiBold, maxLines = 1)
        Box(
            Modifier.size(width = hd(33), height = hd(18)).clip(shape).background(if (on) AccentMark else Color.White.copy(alpha = 0.2f)),
            contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(Modifier.padding(hd(2.25)).size(hd(13.5)).clip(shape).background(if (on) DS.FocusInk else Tok.TextMid))
        }
    }
}

/**
 * T-321e: key hint line at the foot of a tab (draft: parts in the muted ink with a hairline between them, 22.5 dp above the screen edge).
 * [parts] are German keys (translated); the last one is cut with "..." when the line is too long. Not drawn on touch by the caller.
 */
@Composable
internal fun HubHint(parts: List<String>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(start = DS.PageX, end = DS.PageX, top = hd(12), bottom = hd(22.5)), verticalAlignment = Alignment.CenterVertically) {
        parts.forEachIndexed { i, p ->
            if (i > 0) Box(Modifier.padding(horizontal = hd(12)).width(hd(1)).height(hd(16)).background(DS.Hairline))
            Text(p, color = Tok.TextLow, fontSize = hs(15), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = if (i == parts.lastIndex) Modifier.weight(1f, fill = false) else Modifier)
        }
    }
}

/**
 * T-321d: heading of an Overview section (draft: `.hd` + `.h2`): title 22.5 sp bold, the number muted after it, [action] right.
 * [top] is the space above (21 dp between sections, draft 28 px); the space below is 9 dp. [title] is a German key (translated).
 */
@Composable
internal fun HubHead(
    title: String, modifier: Modifier = Modifier, count: Int? = null, top: Dp = hd(21), action: String? = null, onAction: (() -> Unit)? = null,
    /** T-321f: 18 sp for a sub-heading (draft: 24 px "Other competitions"), [raw] = [title] is already in the user's language. */
    size: TextUnit = hs(22.5), raw: Boolean = false
) {
    Row(modifier.fillMaxWidth().padding(top = top, bottom = hd(9)), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Tok.TextHi, fontSize = size, fontWeight = FontWeight.Bold, maxLines = 1, raw = raw)
        if (count != null) Text(count.toString(), color = Tok.TextLow, fontSize = hs(15), fontWeight = FontWeight.SemiBold, raw = true, modifier = Modifier.padding(start = hd(7.5)))
        Spacer(Modifier.weight(1f))
        if (action != null && onAction != null) HubMore(action, onClick = onAction)
    }
}

/**
 * T-321d: button of the featured game (draft: `.btn`, 40.5 dp high, 4.5 dp corners). [primary] = accent fill (Watch live), else glass
 * (Match Center). Focus: white fill, dark ink, zoom 1.04 (the draft shows the primary button focused). Hub-local: [HeroButton] is a pill and stays as it is.
 */
@Composable
internal fun HubButton(text: String, icon: AIcon, primary: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val sc by animateFloatAsState(if (f) focusScale(1.04f) else 1f, focusTween(), label = "hubbutton")
    val shape = RoundedCornerShape(DS.RadiusHub)
    val ink = if (f) DS.FocusInk else if (primary) OnAccent else Color.White
    Row(
        modifier
            .focusZoom { sc }
            .height(touchHeight(hd(40.5)))
            .clip(shape)
            .background(if (f) DS.FocusFill else if (primary) Accent1 else DS.Overlay3)
            .border(hd(1), if (f) DS.FocusFill else if (primary) Accent1 else DS.GlassLine, shape)
            .onFocusChanged { f = it.isFocused }
            .trackFocus()
            .clickable(onClick = onClick)
            .padding(horizontal = hd(18)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(hd(7.5))
    ) {
        AppIcon(icon, ink, size = hd(15))
        Text(text, color = ink, fontSize = hs(15.75), fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
