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
 * T-262h (step 8 of T-262), rebuilt in T-321h after the draft (`quick-settings.png`) and the real screenshot: the quick settings panel of the
 * Sports Hub, opened from the icon button at the end of the tab bar. A glass panel on the right edge (352.5 dp, draft 470 px), the hub dimmed
 * behind it, the focus starts on the first row, Back closes it. Rows are the hub-local [QuickRow] pieces (title, description line, value or switch,
 * "NEW" badge); the settings behind them are the existing ones (alerts, delay, score overlay, start tab, "Hide results") plus the reminder switch
 * (`remindersOn`, [SportAlerts.setRemindersOn]). Row order, titles and description keys: [SportQuickLogic]. While it is open the score overlay shows an
 * example. [onAll] opens Settings > Sports Hub (closes the panel first). [ToggleRow] and [SelectRow] stay as they are for the settings pages.
 */
@Composable
internal fun SportQuickSettings(onClose: () -> Unit, onAll: () -> Unit) {
    val ctx = LocalContext.current
    SportAlerts.init(ctx)
    SportHubPrefs.init(ctx)
    DisposableEffect(Unit) { SportAlerts.preview = true; onDispose { SportAlerts.preview = false } }
    androidx.compose.ui.window.Dialog(onDismissRequest = onClose, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        // Draft: the hub behind the panel is shaded (62 percent)
        (androidx.compose.ui.platform.LocalView.current.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.setDimAmount(0.62f)
        val first = remember { FocusRequester() }
        LaunchedEffect(Unit) { focusSoon(FocusSwapLogic.waitMs(120)) { runCatching { first.requestFocus() }.getOrDefault(false) } }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
            Row(Modifier.fillMaxHeight().width(hd(352.5)).background(Tok.GlassStrong)) {
                Box(Modifier.fillMaxHeight().width(hd(1)).background(DS.Hairline))
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = hd(21), vertical = hd(22.5)),
                    verticalArrangement = Arrangement.spacedBy(hd(6))
                ) {
                    Text("Schnelleinstellungen", color = Tok.TextHi, fontSize = hs(22.5), fontWeight = FontWeight.Bold)
                    Text("Für den ganzen Sports Hub · Zurück schließt", color = Tok.TextLow, fontSize = hs(13.5), modifier = Modifier.padding(bottom = hd(7.5)))
                    for (row in SportQuickLogic.ROWS) {
                        // The first row takes the focus (the requester sits on the focusable row itself)
                        val m = if (row == SportQuickLogic.ROWS.first()) Modifier.focusRequester(first) else Modifier
                        val title = SportQuickLogic.title(row)
                        val desc = SportQuickLogic.description(row)
                        val isNew = SportQuickLogic.isNew(row)
                        when (row) {
                            SportQuickLogic.Row.ALERTS ->
                                QuickSwitchRow(title, desc, isNew, SportAlerts.enabled, m) { SportAlerts.setEnabled(ctx, it) }
                            SportQuickLogic.Row.DELAY -> {
                                val delays = SportAlerts.DELAYS
                                val now = if (SportAlerts.delaySec == 0) Lang.tr("Sofort") else SportAlerts.delaySec.toString() + " s"
                                QuickSelectRow(title, desc, isNew, now, delays.map { if (it == 0) Lang.tr("Sofort") else "$it s" }, delays.indexOf(SportAlerts.delaySec).coerceAtLeast(0), true, m) {
                                    while (SportAlerts.delaySec != delays[it]) SportAlerts.cycleDelay(ctx)
                                }
                            }
                            SportQuickLogic.Row.REMINDER ->
                                QuickSwitchRow(title, desc, isNew, SportAlerts.remindersOn, m) { SportAlerts.setRemindersOn(ctx, it) }
                            SportQuickLogic.Row.OVERLAY -> {
                                val opts = listOf(Lang.tr("Aus")) + SportAlerts.POS_NAMES.map { Lang.tr(it) }
                                val sel = SportQuickLogic.overlayIndex(SportAlerts.miniOn, SportAlerts.miniPos)
                                QuickSelectRow(title, desc, isNew, opts[sel], opts, sel, SportAlerts.miniOn, m) { i ->
                                    val (on, pos) = SportQuickLogic.overlayPick(i)
                                    if (pos != null) SportAlerts.setMini(ctx, on = on, pos = pos) else SportAlerts.setMini(ctx, on = on)
                                }
                            }
                            SportQuickLogic.Row.HIDE_RESULTS ->
                                QuickSwitchRow(title, desc, isNew, SportHubPrefs.hideResults, m) { SportHubPrefs.setHideResults(ctx, it) }
                            SportQuickLogic.Row.START_TAB -> {
                                val names = SPORT_AREA_NAMES
                                val vis = SportHubLogic.visible(SportHubPrefs.hidden())
                                val cur = SportHubLogic.resolve(SportHubPrefs.startTab, SportHubPrefs.hidden())
                                QuickSelectRow(title, desc, isNew, Lang.tr(names[cur]), vis.map { Lang.tr(names[it]) }, vis.indexOf(cur).coerceAtLeast(0), true, m) { SportHubPrefs.setStart(ctx, vis[it]) }
                            }
                            SportQuickLogic.Row.ALL_SETTINGS ->
                                QuickRow(m.padding(top = hd(4.5)), hd(39), onClick = onAll) { f ->
                                    Text(title, color = if (f) DS.FocusInk else Tok.TextHi, fontSize = hs(15), fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
                                    AppIcon(AIcon.Right, if (f) DS.FocusInk else Tok.TextMid, size = hd(15))
                                }
                        }
                    }
                }
            }
        }
    }
}

/**
 * T-321h: row of the quick settings panel (draft: `.opt`, 49.5 dp high at least, 4.5 dp corners, card fill; white fill with dark ink and zoom 1.03
 * on focus). [modifier] carries the focus requester of the first row. [content] gets the focus state for its ink. Hub-local: no focus memory of the
 * hub is touched (the panel is a dialog).
 */
@Composable
private fun QuickRow(modifier: Modifier, minHeight: Dp, role: Role? = null, onClick: () -> Unit, content: @Composable RowScope.(Boolean) -> Unit) {
    var f by remember { mutableStateOf(false) }
    val sc by animateFloatAsState(if (f) focusScale(1.03f) else 1f, focusTween(), label = "quickrow")
    val shape = RoundedCornerShape(DS.RadiusHub)
    Row(
        modifier.fillMaxWidth().focusZoom { sc }.clip(shape)
            .background(if (f) DS.FocusFill else DS.Overlay1)
            .onFocusChanged { f = it.isFocused }
            .clickable(role = role, onClick = onClick)
            .heightIn(min = touchHeight(minHeight))
            .padding(horizontal = hd(12), vertical = hd(6)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(hd(10.5))
    ) { content(f) }
}

/** Title (up to two lines), the "NEW" badge after it when [isNew], and the description line under it. [title] and [desc] are German keys. */
@Composable
private fun RowScope.QuickTexts(title: String, desc: String?, isNew: Boolean, f: Boolean) {
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(hd(1.5))) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(hd(6))) {
            Text(title, color = if (f) DS.FocusInk else Tok.TextHi, fontSize = hs(15), fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
            if (isNew) {
                val ink = if (f) DS.FocusInk else DS.Gold
                Text(Lang.tr("Neu").uppercase(), raw = true, color = ink, fontSize = hs(10.5), lineHeight = hs(15), fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
                    modifier = Modifier.border(hd(1.1), ink, RoundedCornerShape(DS.RadiusHub)).padding(horizontal = hd(4.5)))
            }
        }
        if (desc != null) Text(desc, color = if (f) DS.FocusInk else Tok.TextLow, fontSize = hs(13.5), lineHeight = hs(16))
    }
}

/** Switch row (draft: `.sw`, 34.5 x 19.5 dp, accent track and dark knob at the right when on). OK flips it. */
@Composable
private fun QuickSwitchRow(title: String, desc: String?, isNew: Boolean, on: Boolean, modifier: Modifier, onChange: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(DS.RadiusHub)
    QuickRow(modifier, hd(49.5), role = Role.Switch, onClick = { onChange(!on) }) { f ->
        QuickTexts(title, desc, isNew, f)
        Box(
            Modifier.size(width = hd(34.5), height = hd(19.5)).clip(shape)
                .background(if (on) AccentMark else if (f) DS.FocusInk.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.22f)),
            contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(Modifier.padding(hd(2.25)).size(hd(15)).clip(shape).background(if (on) DS.FocusInk else if (f) Color.White else Tok.TextHi))
        }
    }
}

/** Selection row: title and description left, the current value right (accent when [active], draft: no caret), OK opens the list. [value] is already in the user's language. */
@Composable
private fun QuickSelectRow(
    title: String, desc: String?, isNew: Boolean, value: String, options: List<String>, selected: Int, active: Boolean,
    modifier: Modifier, onPick: (Int) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box {
        QuickRow(modifier, hd(49.5), onClick = { open = true }) { f ->
            QuickTexts(title, desc, isNew, f)
            Text(value, raw = true, color = if (f) DS.FocusInk else if (active) Accent2 else Tok.TextMid, fontSize = hs(15), fontWeight = FontWeight.SemiBold, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = hd(130)))
        }
        if (open) OptionPopup(options, selected, { open = false }) { onPick(it); open = false }
    }
}
