package com.ipvio.stream

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight

/**
 * T-321b: the shared tab bar and sport bar of the Sports Hub as in `docs/design/sports-hub/part-tab-bar.html`
 * (px of the draft divided by 1.33, 6 px corners, green underline and green chosen chip). Hub-local: the shared
 * [TopTab] and [FilterPill] keep their look (D1, the app-wide radius, stays open).
 */

/** Tab of the hub tab bar: icon and label, green underline when chosen; focus = white tab with dark ink, rounded on top only. */
@Composable
internal fun HubTab(text: String, active: Boolean, modifier: Modifier = Modifier, aicon: AIcon? = null, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(topStart = DS.RadiusCard, topEnd = DS.RadiusCard)
    val ink = if (f) DS.FocusInk else if (active) Tok.TextHi else Muted
    Column(
        modifier.height(touchHeight(dpx(38))).clip(shape)
            .background(if (f) DS.FocusFill else Color.Transparent)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = dpx(8)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(5))) {
            if (aicon != null) AppIcon(aicon, ink, size = dpx(15))
            Text(text, color = ink, fontSize = spx(15), fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
        // The underline of the chosen tab; under focus the white tab fill takes its place (draft)
        Box(Modifier.fillMaxWidth().height(dpx(2)).background(if (active && !f) Accent2 else Color.Transparent))
    }
}

/** Square icon button at the end of the tab bar (quick settings): 6 dp corners, fine line, white when focused. */
@Composable
internal fun HubIconButton(icon: AIcon, description: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusCard)
    val sc by animateFloatAsState(if (f) focusScale(1.06f) else 1f, focusTween(), label = "hubib")
    Box(
        modifier.focusZoom { sc }.size(touchHeight(dpx(38))).clip(shape)
            .background(if (f) DS.FocusFill else Color.Transparent)
            .border(DS.Line, if (f) DS.FocusFill else Color.White.copy(alpha = 0.15f), shape)
            .onFocusChanged { f = it.isFocused }
            .semantics { contentDescription = description }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { AppIcon(icon, if (f) DS.FocusInk else Tok.TextMid, size = dpx(17)) }
}

/**
 * Sport chip: label and a count in a softer ink. Chosen = green tint with a green line, focus = white fill with dark ink.
 * [label] is shown as given (already translated), [count] hidden when null or 0.
 */
@Composable
internal fun HubChip(label: String, count: Int?, active: Boolean, modifier: Modifier = Modifier, aicon: AIcon? = null, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusCard)
    val sc by animateFloatAsState(if (f) focusScale(1.04f) else 1f, focusTween(), label = "hubchip")
    val ink = if (f) DS.FocusInk else if (active) Tok.TextHi else Tok.TextMid
    Row(
        modifier.focusZoom { sc }.height(touchHeight(dpx(33))).clip(shape)
            .background(if (f) DS.FocusFill else if (active) Accent2.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f))
            .border(DS.Line, if (f) DS.FocusFill else if (active) Accent2 else Color.White.copy(alpha = 0.10f), shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = dpx(12)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(6))
    ) {
        if (aicon != null) AppIcon(aicon, ink, size = dpx(15))
        Text(raw = true, text = label, color = ink, fontSize = spx(15), fontWeight = FontWeight.SemiBold, maxLines = 1)
        if (count != null && count > 0) Text(raw = true, text = count.toString(), color = if (f) ink else Muted, fontSize = spx(15), fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

/**
 * T-262a: the sport bar under the tabs of the Sports Hub, the same on every tab that uses it (see [SportFilterLogic.BAR_TABS]).
 * "All" and every sport with games, each with its number, and the "Favorites only" switch at the right.
 * [chosenReq] sits on the chosen chip: Down from the tab bar lands there (not on the nearest chip). The choice is kept in
 * memory for the session only. T-321b: drawn with [HubChip], a hairline above the bar as in the draft.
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
        Box(Modifier.padding(horizontal = DS.PageX).fillMaxWidth().height(DS.Line).background(Color.White.copy(alpha = 0.10f)))
        Row(Modifier.fillMaxWidth().padding(top = dpx(6)), verticalAlignment = Alignment.CenterVertically) {
            LazyRow(
                Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(dpx(6)),
                contentPadding = PaddingValues(start = DS.PageX, end = dpx(10), top = dpx(4), bottom = dpx(4))
            ) {
                item(key = "all") {
                    HubChip(Lang.tr("Alle"), total, sel == null, mod(sel == null)) { onSport(null) }
                }
                items(sports, key = { it.key }) { s ->
                    HubChip(Lang.tr(s.label), counts[s.key], sel == s.key, mod(sel == s.key)) { onSport(if (sel == s.key) null else s.key) }
                }
            }
            HubChip(Lang.tr("Nur Favoriten"), null, favOnly, Modifier.padding(end = DS.PageX).trackFocus(), aicon = if (favOnly) AIcon.Star else AIcon.StarOutline) { onFavOnly(!favOnly) }
        }
    }
}
