package com.ipvio.stream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester

/**
 * T-262a: the sport bar under the tabs of the Sports Hub, the same on every tab that uses it (see [SportFilterLogic.BAR_TABS]).
 * "All" and every sport with games, each with its number, and the "Favorites only" switch at the right.
 * [chosenReq] sits on the chosen chip: Down from the tab bar lands there (not on the nearest chip). The choice is kept in
 * memory for the session only.
 */
@Composable
internal fun HubSportBar(
    sel: String?, counts: Map<String, Int>, favOnly: Boolean, chosenReq: FocusRequester,
    onSport: (String?) -> Unit, onFavOnly: (Boolean) -> Unit
) {
    val sports = SportFilterLogic.chips(SportData.SPORTS.map { it.key }, counts, sel).mapNotNull { k -> SportData.SPORTS.firstOrNull { it.key == k } }
    val total = counts.values.sum()
    @Composable fun mod(chosen: Boolean) = if (chosen) Modifier.trackFocus(chosenReq) else Modifier.trackFocus()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        LazyRow(
            Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(dpx(10)),
            contentPadding = PaddingValues(start = DS.PageX, end = dpx(10), top = dpx(4), bottom = dpx(4))
        ) {
            item(key = "all") {
                FilterPill(Lang.tr("Alle") + (if (total > 0) "  $total" else ""), sel == null, mod(sel == null), raw = true) { onSport(null) }
            }
            items(sports, key = { it.key }) { s ->
                val n = counts[s.key] ?: 0
                FilterPill(Lang.tr(s.label) + (if (n > 0) "  $n" else ""), sel == s.key, mod(sel == s.key), raw = true) { onSport(if (sel == s.key) null else s.key) }
            }
        }
        FilterPill("Nur Favoriten", favOnly, Modifier.padding(end = DS.PageX).trackFocus(), aicon = if (favOnly) AIcon.Star else AIcon.StarOutline) { onFavOnly(!favOnly) }
    }
}
