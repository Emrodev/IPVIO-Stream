package com.ipvio.stream

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
        Box(Modifier.padding(horizontal = DS.PageX).fillMaxWidth().height(1.dp).background(DS.Hairline))
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            LazyRow(
                Modifier.weight(1f).fadeEnd(), horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(start = DS.PageX, end = 24.dp, top = 2.dp, bottom = 2.dp)
            ) {
                item(key = "all") {
                    HubChip(Lang.tr("Alle"), SportFilterLogic.chipCount(total), sel == null, mod(sel == null)) { onSport(null) }
                }
                items(sports, key = { it.key }) { s ->
                    HubChip(Lang.tr(s.label), SportFilterLogic.chipCount(counts[s.key] ?: 0), sel == s.key, mod(sel == s.key)) { onSport(if (sel == s.key) null else s.key) }
                }
            }
            Spacer(Modifier.width(6.dp))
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
        val w = 24.dp.toPx()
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
    translate: Boolean = false, caret: Boolean = false, height: Dp = 33.dp, onClick: () -> Unit
) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusHub)
    val ink = if (f) DS.FocusInk else Color.White
    Row(
        modifier
            .height(touchHeight(height))
            .clip(shape)
            .background(if (f) DS.FocusFill else if (active) AccentMark.copy(alpha = 0.14f) else DS.Overlay1)
            .border(if (active && !f) 1.5.dp else 1.dp, if (f) DS.FocusFill else if (active) AccentMark else DS.Hairline, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (aicon != null) AppIcon(aicon, if (f) DS.FocusInk else Tok.TextMid, size = 15.dp)
        Text(name, color = if (f) DS.FocusInk else if (active) Color.White else Tok.TextMid, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, raw = !translate)
        if (count != null) Text(count, color = if (f) DS.FocusInk else Tok.TextLow, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, raw = true)
        if (caret) AppIcon(AIcon.Caret, if (f) DS.FocusInk else Tok.TextMid, size = 14.dp)
    }
}

/**
 * T-321a: competition dropdown of the Live tab (draft: `.dd`, 39 dp high, "Competition: All" with a caret). Same look as [HubChip]
 * (hub-local; [DropdownPill] stays as it is for the other screens). [value] is shown as given, [options] fill the popup.
 */
@Composable
internal fun HubDropdown(label: String, value: String, options: List<String>, selected: Int, active: Boolean, modifier: Modifier = Modifier, onPick: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        HubChip(Lang.tr(label) + ": " + value, null, active, modifier, caret = true, height = 39.dp) { open = true }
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
            .height(touchHeight(37.5.dp))
            .clip(shape)
            .background(if (f) DS.FocusFill else Color.Transparent)
            .drawBehind {
                if (active && !f) drawRect(AccentMark, topLeft = Offset(0f, size.height - 2.25.dp.toPx()), size = androidx.compose.ui.geometry.Size(size.width, 2.25.dp.toPx()))
            }
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (aicon != null) AppIcon(aicon, ink, size = 15.dp)
        Text(text, color = ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** T-321b: the square quick settings button at the end of the tab bar (draft: `.ib`, 37.5 dp, hairline border, [DS.RadiusHub] corners). */
@Composable
internal fun HubIconButton(aicon: AIcon, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusHub)
    Box(
        modifier
            .size(touchHeight(37.5.dp))
            .clip(shape)
            .background(if (f) DS.FocusFill else Color.Transparent)
            .border(1.dp, if (f) DS.FocusFill else DS.Hairline, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { AppIcon(aicon, if (f) DS.FocusInk else Tok.TextMid, size = 16.dp) }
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
            .widthIn(min = 99.dp)
            .height(touchHeight(45.dp))
            .clip(shape)
            .background(if (f) DS.FocusFill else if (selected) AccentMark.copy(alpha = 0.12f) else DS.Overlay1)
            .border(if (selected && !f) 1.5.dp else 1.dp, if (f) DS.FocusFill else if (selected) AccentMark else DS.Hairline, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Text(top, color = if (f) DS.FocusInk else Tok.TextHi, fontSize = 15.75.sp, fontWeight = FontWeight.Bold, maxLines = 1, raw = true)
        Text(bottom, color = if (f) DS.FocusInk else Tok.TextMid, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, raw = true)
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
        Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()).padding(start = DS.PageX, end = DS.PageX, top = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)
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
                Modifier.size(touchHeight(45.dp)).clip(shape).background(if (f) DS.FocusFill else DS.Overlay1)
                    .border(1.dp, if (f) DS.FocusFill else DS.Hairline, shape)
                    .onFocusChanged { f = it.isFocused }.trackFocus().clickable { open = true },
                contentAlignment = Alignment.Center
            ) { FilterIcon(FIcon.Year, if (f) DS.FocusInk else Tok.TextMid, 20.dp) }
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
