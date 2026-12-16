package com.ipvio.stream

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * T-262h (step 8 of T-262): the quick settings panel of the Sports Hub, opened from the icon button at the end of the tab bar.
 * A glass panel on the right edge, the focus starts on the first row, Back closes it. It reuses [ToggleRow] and [SelectRow] and the
 * existing settings (alerts, delay, score overlay, start tab, "Hide results"); the only new setting is the reminder switch
 * (`remindersOn`, [SportAlerts.setRemindersOn]). The row order is [SportQuickLogic.ROWS]. While it is open the score overlay shows an example.
 * [onAll] opens Settings > Sports Hub (closes the panel first).
 */
@Composable
internal fun SportQuickSettings(onClose: () -> Unit, onAll: () -> Unit) {
    val ctx = LocalContext.current
    SportAlerts.init(ctx)
    SportHubPrefs.init(ctx)
    DisposableEffect(Unit) { SportAlerts.preview = true; onDispose { SportAlerts.preview = false } }
    androidx.compose.ui.window.Dialog(onDismissRequest = onClose, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        (androidx.compose.ui.platform.LocalView.current.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.setDimAmount(0.25f)
        val first = remember { FocusRequester() }
        LaunchedEffect(Unit) { focusSoon(FocusSwapLogic.waitMs(120)) { runCatching { first.requestFocus() }.getOrDefault(false) } }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
            Column(
                Modifier.fillMaxHeight().width(380.dp).background(Tok.GlassStrong).border(DS.Line, DS.Hairline)
                    .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Schnelleinstellungen", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Für den ganzen Sports Hub · Zurück schließt", color = Muted, fontSize = 15.sp, modifier = Modifier.padding(bottom = 6.dp))
                for (row in SportQuickLogic.ROWS) {
                    // The first row takes the focus (a requester on the wrapper moves the focus to the row inside)
                    Box(if (row == SportQuickLogic.ROWS.first()) Modifier.focusRequester(first) else Modifier) {
                        when (row) {
                            SportQuickLogic.Row.ALERTS ->
                                ToggleRow("Hinweise bei Spielen deiner Teams", "Hinweise bei Anstoß und Toren", SportAlerts.enabled) { SportAlerts.setEnabled(ctx, it) }
                            SportQuickLogic.Row.DELAY -> {
                                val delays = SportAlerts.DELAYS
                                val now = if (SportAlerts.delaySec == 0) Lang.tr("Sofort") else SportAlerts.delaySec.toString() + " s"
                                SelectRow("Verzögerung", now, delays.map { if (it == 0) Lang.tr("Sofort") else "$it s" }, delays.indexOf(SportAlerts.delaySec).coerceAtLeast(0), active = true) {
                                    while (SportAlerts.delaySec != delays[it]) SportAlerts.cycleDelay(ctx)
                                }
                            }
                            SportQuickLogic.Row.REMINDER ->
                                ToggleRow("Erinnerung für markierte Spiele", "Hinweis kurz vor dem Anstoß, auch wenn die Hinweise für deine Teams aus sind", SportAlerts.remindersOn) { SportAlerts.setRemindersOn(ctx, it) }
                            SportQuickLogic.Row.OVERLAY -> {
                                val opts = listOf(Lang.tr("Aus")) + SportAlerts.POS_NAMES.map { Lang.tr(it) }
                                val sel = SportQuickLogic.overlayIndex(SportAlerts.miniOn, SportAlerts.miniPos)
                                SelectRow("Score-Overlay", opts[sel], opts, sel, active = SportAlerts.miniOn) { i ->
                                    val (on, pos) = SportQuickLogic.overlayPick(i)
                                    if (pos != null) SportAlerts.setMini(ctx, on = on, pos = pos) else SportAlerts.setMini(ctx, on = on)
                                }
                            }
                            SportQuickLogic.Row.HIDE_RESULTS ->
                                ToggleRow("Ergebnisse verbergen", "Zeigt – : – statt der Ergebnisse beendeter Spiele", SportHubPrefs.hideResults) { SportHubPrefs.setHideResults(ctx, it) }
                            SportQuickLogic.Row.START_TAB -> {
                                val names = SPORT_AREA_NAMES
                                val vis = SportHubLogic.visible(SportHubPrefs.hidden())
                                val cur = SportHubLogic.resolve(SportHubPrefs.startTab, SportHubPrefs.hidden())
                                SelectRow("Startbereich", Lang.tr(names[cur]), vis.map { Lang.tr(names[it]) }, vis.indexOf(cur).coerceAtLeast(0), active = true) { SportHubPrefs.setStart(ctx, vis[it]) }
                            }
                            SportQuickLogic.Row.ALL_SETTINGS ->
                                PillButton("Alle Sports-Hub-Einstellungen", Modifier.padding(top = 8.dp), light = true, trailing = AIcon.Caret) { onAll() }
                        }
                    }
                }
            }
        }
    }
}
