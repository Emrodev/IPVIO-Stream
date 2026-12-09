package com.ipvio.stream

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import kotlinx.coroutines.delay

/** T-164: live preview of Settings > Customize home. The real home screen stays visible, a bar with the rows sits at the bottom or top. */
object HomeLive {
    var active by mutableStateOf(false)
    /** Bar at the top instead of the bottom. */
    var atTop by mutableStateOf(false)
}

/** Block ids whose row has the list key of the same name on the home screen (the others cannot be scrolled to). */
private val SCROLLABLE = setOf("tiles", "clock", "resume", "favch", "chnow", "trend", "because", "wl", "hist", "histlive", "newm", "topm", "news", "tops")

/**
 * The bar of the live preview: all rows of the home screen side by side in their order (left = top). OK picks the row up, Left/Right
 * moves it, OK drops it; the home screen behind follows every change and scrolls to the row. A button shows or hides the row.
 * It is a dialog window, so the remote control only moves inside the bar; Back drops a picked-up row first, then closes the bar.
 */
@Composable
fun HomeLivePanel(goTab: (Int) -> Unit, onDone: () -> Unit) {
    val ctx = LocalContext.current
    var grabbed by remember { mutableStateOf<String?>(null) }
    var current by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { goTab(0); delay(400); AppNav.homeScrollKey = "top" }
    // The home screen follows the row that has the focus (also after it was moved)
    val place = current?.let { HomeLayout.order.indexOf(it) } ?: -1
    LaunchedEffect(current, place) {
        val id = current ?: return@LaunchedEffect
        delay(150)
        if (id == "hero") AppNav.homeScrollKey = "top" else if (id in SCROLLABLE && HomeLayout.shown(id)) AppNav.homeScrollKey = id
    }
    Dialog(
        onDismissRequest = { if (grabbed != null) grabbed = null else onDone() },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        // No dimming: the home screen behind must look exactly as it will
        (LocalView.current.parent as? DialogWindowProvider)?.window?.setDimAmount(0f)
        val fm = LocalFocusManager.current
        LaunchedEffect(Unit) { delay(250); runCatching { fm.moveFocus(FocusDirection.Next) } }
        Box(Modifier.fillMaxSize(), contentAlignment = if (HomeLive.atTop) Alignment.TopCenter else Alignment.BottomCenter) {
            Column(
                Modifier.fillMaxWidth().background(Tok.GlassStrong).padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Live-Vorschau", color = Accent2, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HomeLayout.order.forEachIndexed { i, id ->
                            val b = HomeLayout.block(id) ?: return@forEachIndexed
                            key(id) {
                                RowChip(
                                    number = i + 1, title = b.title, on = HomeLayout.shown(id), grabbed = grabbed == id,
                                    onFocus = { if (it) current = id },
                                    onClick = { if (b.fixed) HomeLayout.setShown(ctx, id, !HomeLayout.shown(id)) else grabbed = if (grabbed == id) null else id },
                                    onMove = { HomeLayout.move(ctx, id, it) }
                                )
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("OK: Reihe greifen. Links und Rechts verschieben sie. OK legt sie ab.", color = Muted, fontSize = 15.sp, maxLines = 1, modifier = Modifier.weight(1f))
                    val id = current
                    if (id != null) {
                        val on = HomeLayout.shown(id)
                        LChip(if (on) "Ausblenden" else "Einblenden", false) { HomeLayout.setShown(ctx, id, !on) }
                    }
                    LChip(if (HomeLive.atTop) "Leiste nach unten" else "Leiste nach oben", false) { HomeLive.atTop = !HomeLive.atTop }
                    LDone { onDone() }
                }
            }
        }
    }
}

/** One row of the home screen in the bar: number and title; picked up = accent fill, focus = white, hidden = dashed look. */
@Composable
private fun RowChip(number: Int, title: String, on: Boolean, grabbed: Boolean, onFocus: (Boolean) -> Unit, onClick: () -> Unit, onMove: (Int) -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusField)
    val bg = if (grabbed) Accent1 else if (f) DS.FocusFill else if (on) DS.Overlay3 else Color.Transparent
    val ink = if (grabbed || f) DS.FocusInk else if (on) Color.White else Muted
    Row(
        Modifier.height(32.dp).clip(shape).background(bg)
            .border(DS.Line, if (grabbed) Accent1 else if (f) DS.FocusFill else DS.GlassLine, shape)
            .onFocusChanged { f = it.isFocused; onFocus(it.isFocused) }
            // While a row is picked up, Left and Right move it and nothing else
            .onPreviewKeyEvent { e ->
                if (!grabbed) false
                else if (e.type == KeyEventType.KeyDown) when (e.key) {
                    Key.DirectionLeft -> { onMove(-1); true }
                    Key.DirectionRight -> { onMove(1); true }
                    Key.DirectionUp, Key.DirectionDown -> true
                    else -> false
                } else e.key == Key.DirectionLeft || e.key == Key.DirectionRight
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("$number", color = ink.copy(alpha = 0.7f), fontSize = 13.sp, raw = true)
        Text(title, color = ink, fontSize = 15.sp, fontWeight = if (f || grabbed) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
    }
}
