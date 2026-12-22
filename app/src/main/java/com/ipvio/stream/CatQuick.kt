package com.ipvio.stream

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * T-369 (#430): quick settings panel of the Categories screen (Movies and Series), the same look as the Sports Hub panel ([SportQuickSettings]):
 * a glass panel on the right edge, the page dimmed behind it, focus on the first row, Back closes. Rows: sort of the titles in the categories (new,
 * key `cat_sort`, see [CatSortLogic]) and mirrors of settings that exist as pills on the page (order of the categories, view, columns, source).
 * The last row opens Settings > View. The pills stay as they are.
 */
@Composable
internal fun CatQuickSettings(
    series: Boolean, area: String?, provider: Boolean, az: Boolean, onAz: (Boolean) -> Unit,
    mode: Int, onSource: (Int) -> Unit, onClose: () -> Unit, onAll: () -> Unit,
    /** T-276f: false = the page has one source only (Anime hub). */
    source: Boolean = true
) {
    val ctx = LocalContext.current
    androidx.compose.ui.window.Dialog(onDismissRequest = onClose, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        (androidx.compose.ui.platform.LocalView.current.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.setDimAmount(0.62f)
        val first = remember { FocusRequester() }
        LaunchedEffect(Unit) { focusSoon(FocusSwapLogic.waitMs(120)) { runCatching { first.requestFocus() }.getOrDefault(false) } }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
            Row(Modifier.fillMaxHeight().width(352.5.dp).background(Tok.GlassStrong)) {
                Box(Modifier.fillMaxHeight().width(1.dp).background(DS.Hairline))
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = 21.dp, vertical = 22.5.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Kategorie-Einstellungen", color = Tok.TextHi, fontSize = 22.5.sp, fontWeight = FontWeight.Bold)
                    Text("Für Filme und Serien · Zurück schließt", color = Tok.TextLow, fontSize = 13.5.sp, modifier = Modifier.padding(bottom = 7.5.dp))
                    // 1. Sort of the titles: "Same as default sort" first, then the sorts of the lists (series only: "last modified")
                    val sortIds = SORTS.indices.filter { it != CatSortLogic.LAST_MODIFIED || series }
                    val cur = CatSortLogic.effective(CatPrefs.titleSort, AppSettings.browseSort, SORTS.size, series)
                    val follow = CatPrefs.titleSort == CatSortLogic.FOLLOW
                    val opts = listOf(Lang.tr("Wie die Standardsortierung")) + sortIds.map { Lang.tr(SORTS[it]) }
                    val selPos = if (follow) 0 else sortIds.indexOf(cur).coerceAtLeast(0) + 1
                    QuickSelectRow("Sortierung der Titel", null, opts[selPos], opts, selPos, true, Modifier.focusRequester(first)) { i ->
                        CatPrefs.setTitleSort(ctx, if (i == 0) CatSortLogic.FOLLOW else sortIds[i - 1])
                    }
                    // 2. Source of the categories
                    val modes = listOf("Anbieter-Kategorien", "Auto-Genres").map { Lang.tr(it) }
                    val msel = if (mode == 0) 1 else 0
                    if (source) QuickSelectRow("Quelle", null, modes[msel], modes, msel, true, Modifier) { onSource(it) }
                    // 3. Order of the categories (the "Sorting" pill)
                    val orders = listOf("Standard", "A–Z", "Eigene Reihenfolge").map { Lang.tr(it) }
                    if (provider && area != null) {
                        val si = CatOrder.mode(area).coerceIn(0, 2)
                        QuickSelectRow("Sortierung", null, orders[si], orders, si, true, Modifier) { CatOrder.setMode(ctx, area, it) }
                    } else {
                        val two = orders.take(2)
                        QuickSelectRow("Sortierung", null, two[if (az) 1 else 0], two, if (az) 1 else 0, true, Modifier) { onAz(it == 1) }
                    }
                    // 4. View and columns
                    val views = listOf("Liste", "Kacheln").map { Lang.tr(it) }
                    val vi = if (CatPrefs.listView) 0 else 1
                    QuickSelectRow("Ansicht", null, views[vi], views, vi, true, Modifier) { CatPrefs.set(ctx, it == 0) }
                    if (CatPrefs.listView) {
                        val pr = listOf(0, 4, 5, 6, 7)
                        val prl = pr.map { if (it == 0) "Auto (5)" else "$it" }
                        val pi = pr.indexOf(General.perRow).let { if (it < 0) 0 else it }
                        QuickSelectRow("Spalten", null, prl[pi], prl, pi, true, Modifier) { General.setPerRow(ctx, pr[it]) }
                    }
                    QuickRow(Modifier.padding(top = 4.5.dp), 39.dp, onClick = onAll) { f ->
                        Text("Alle Ansichtseinstellungen", color = if (f) DS.FocusInk else Tok.TextHi, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
                        AppIcon(AIcon.Right, if (f) DS.FocusInk else Tok.TextMid, size = 15.dp)
                    }
                }
            }
        }
    }
}
