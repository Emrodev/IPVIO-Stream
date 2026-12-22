package com.ipvio.stream

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent

@Composable
fun FilterPill(text: String, active: Boolean, modifier: Modifier = Modifier, icon: FIcon? = null, caret: Boolean = false, aicon: AIcon? = null, raw: Boolean = false, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val s by animateFloatAsState(if (f) focusScale(1.06f) else 1f, label = "fp")
    val key = LocalKeyLook.current
    val shape = RoundedCornerShape(if (key) DS.RadiusKey else DS.RadiusField)   // B-132: filter pills are rectangles
    val focus = focusColors()
    // Consistent with the buttons of the detail page (round 15): slightly transparent with a fine border, selection filled light
    val c = ButtonColors(
        if (f) focus.bg else if (key) Surf2 else if (active) Color.White.copy(alpha = 0.3f) else DS.Overlay3,
        if (f) focus.text else if (key && active) Accent2 else Color.White
    )
    Box(
        modifier.focusZoom { s }
            .height(touchHeight(dpx(42)))   // T-224a: 48 real dp on touch
            .clip(shape)
            .background(c.bg)
            .then(if (key) Modifier.keyEdge() else Modifier)
            .border(1.dp, if (f) focus.line else if (key) (if (active) AccentMark else Color.Transparent) else if (active) Color.White.copy(alpha = 0.7f) else DS.Overlay4, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = dpx(18)),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (icon != null) FilterIcon(icon, c.text, 20.dp)
            if (aicon != null) AppIcon(aicon, c.text, size = 17.dp)
            if (text.isNotEmpty()) Text(text, color = c.text, fontSize = spx(14.3f), fontWeight = FontWeight.SemiBold, maxLines = 1, raw = raw)
            if (caret) AppIcon(AIcon.Caret, c.text, size = 16.dp)
        }
    }
}

/**
 * T-079: filter tile for the Movies and Series header: icon, value in bold, small setting name below (instead of the round pill).
 * Same focus and click behaviour as [FilterPill]; only used where the tile look is wanted.
 */
@Composable
fun FilterTile(value: String, label: String?, active: Boolean, modifier: Modifier = Modifier, icon: FIcon? = null, caret: Boolean = false, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val s by animateFloatAsState(if (f) focusScale(1.05f) else 1f, label = "ft")
    val key = LocalKeyLook.current
    val focus = focusColors()
    val shape = RoundedCornerShape(if (key) DS.RadiusKey else DS.RadiusField)   // B-132: filter tiles are rectangles
    val ink = if (f) focus.text else if (key && active) Accent2 else Color.White
    Row(
        modifier.focusZoom { s }
            .widthIn(min = dpx(150)).height(touchHeight(dpx(54)))   // T-224a
            .clip(shape)
            .background(if (f) focus.bg else if (key) Surf2 else if (active) Color.White.copy(alpha = 0.3f) else DS.Overlay2)
            .then(if (key) Modifier.keyEdge() else Modifier)
            .border(1.dp, if (f) focus.line else if (key) (if (active) AccentMark else Color.Transparent) else if (active) Color.White.copy(alpha = 0.7f) else DS.Overlay3, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = dpx(14)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (icon != null) FilterIcon(icon, ink, 20.dp)
        Column(verticalArrangement = Arrangement.Center) {
            Text(value, color = ink, fontSize = spx(15f), fontWeight = FontWeight.SemiBold, maxLines = 1)
            if (label != null) Text(label, color = if (f) ink else Muted, fontSize = spx(11f), maxLines = 1)
        }
        if (caret) AppIcon(AIcon.Caret, ink, size = 16.dp)
    }
}

@Composable
fun DropdownTile(
    label: String, value: String, options: List<String>, selected: Int,
    active: Boolean = false, modifier: Modifier = Modifier, icon: FIcon? = null, onPick: (Int) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box {
        FilterTile(value, label, active, modifier, icon, caret = true) { open = true }
        if (open) OptionPopup(options, selected, { open = false }) { onPick(it); open = false }
    }
}

/** T-079: chip for an active filter; OK removes the filter. [close] draws the small cross. */
@Composable
fun ActiveChip(text: String, close: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val key = LocalKeyLook.current
    val focus = focusColors()
    val shape = RoundedCornerShape(if (key) DS.RadiusKey else DS.RadiusS)
    val ink = if (f) focus.text else Color.White
    Row(
        modifier.height(touchHeight(dpx(32))).clip(shape)   // T-224a
            .background(if (f) focus.bg else if (key) Surf2 else DS.Overlay2)
            .border(1.dp, if (f) focus.line else if (key) Color.Transparent else DS.Overlay3, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = dpx(12)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text, color = ink, fontSize = spx(13f), maxLines = 1)
        if (close) AppIcon(AIcon.Close, ink, size = 14.dp)
    }
}

internal val belowAnchor = object : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize
    ): IntOffset {
        val x = PopupLogic.x(anchorBounds.left, anchorBounds.right, windowSize.width, popupContentSize.width, layoutDirection == LayoutDirection.Rtl)
        val y = (anchorBounds.bottom + 8).coerceAtMost((windowSize.height - popupContentSize.height).coerceAtLeast(0))
        return IntOffset(x, y)
    }
}

/** Middle of the screen, for a menu that is too large to hang on its button. */
internal val screenCenter = object : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset =
        IntOffset(((windowSize.width - popupContentSize.width) / 2).coerceAtLeast(0), ((windowSize.height - popupContentSize.height) / 2).coerceAtLeast(0))
}

@Composable
fun DropdownPill(
    label: String, value: String, options: List<String>, selected: Int,
    active: Boolean = false, modifier: Modifier = Modifier, icon: FIcon? = null, onPick: (Int) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box {
        // With icon: only icon + value (the setting's name is in the opened menu or recognizable from the icon)
        FilterPill(if (icon != null) value else "$label: $value", active, modifier, icon, caret = true) { open = true }
        if (open) OptionPopup(options, selected, { open = false }) { onPick(it); open = false }
    }
}

/** Menu or list of choices on an element. The cursor starts on [selected]. A question that removes something is an [AskDialog], not a menu. */
@Composable
fun OptionPopup(options: List<String>, selected: Int, onDismiss: () -> Unit, icons: List<AIcon?>? = null, closeOnSide: Boolean = false, onPick: (Int) -> Unit) {
    AppPopup(belowAnchor, onDismiss) {
        val fr = remember { FocusRequester() }
        val state = rememberLazyListState(maxOf(selected - 2, 0))
        LaunchedEffect(Unit) { runCatching { fr.requestFocus() } }
        Column(
            Modifier.width(300.dp).heightIn(max = 340.dp).windowSurface(DS.RadiusKey).padding(8.dp)
                // Playlist lists: Left or Right closes them, like Back (T-077)
                .then(if (closeOnSide) Modifier.onPreviewKeyEvent { e: KeyEvent ->
                    if (e.type == KeyEventType.KeyDown && (e.key == Key.DirectionLeft || e.key == Key.DirectionRight)) { onDismiss(); true } else false
                } else Modifier)
        ) {
            LazyColumn(state = state) {
                itemsIndexed(options) { i, o ->
                    OptionRow(o, i == selected, if (i == maxOf(selected, 0)) Modifier.focusRequester(fr) else Modifier, icons?.getOrNull(i)) { onPick(i) }
                }
            }
        }
    }
}

@Composable
fun OptionRow(text: String, selected: Boolean, modifier: Modifier = Modifier, icon: AIcon? = null, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    // T-113: white surface with dark ink on focus, like every focused row and button (before: highlight frame)
    val focus = focusColors()
    val shape = RoundedCornerShape(DS.RadiusCard)
    Row(
        modifier.fillMaxWidth().clip(shape)
            .background(if (f) focus.bg else Color.Transparent)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .touchTarget()   // T-224a
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(26.dp)) {
            if (selected) AppIcon(AIcon.Check, if (f) focus.text else Accent2, size = 18.dp)
            else if (icon != null) AppIcon(icon, if (f) focus.text else if (icon == AIcon.Star) DS.Gold else Muted, size = 18.dp)
        }
        Text(text, color = if (f) focus.text else Color.White, fontSize = 16.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
    }
}

/** Round plus/minus button. The sign is drawn instead of set as text so it sits exactly centered. */
@Composable
fun StepButton(plus: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val sc by animateFloatAsState(if (f) focusScale(1.1f) else 1f, label = "step")
    val colors = controlColors(f, primary = false)
    Box(
        modifier.size(touchHeight(38.dp)).focusZoom { sc }   // T-224a
            .clip(CircleShape)
            .background(colors.bg)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val ink = colors.text
        Canvas(Modifier.size(16.dp)) {
            val w = 2.4.dp.toPx()
            val c = size.minDimension / 2f
            drawLine(ink, Offset(0f, c), Offset(size.width, c), strokeWidth = w, cap = StrokeCap.Round)
            if (plus) drawLine(ink, Offset(c, 0f), Offset(c, size.height), strokeWidth = w, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun StepRow(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, color = Color.White, fontSize = 16.sp, modifier = Modifier.width(150.dp))
        StepButton(false, modifier) { onMinus() }
        Text(value, color = Accent2, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.widthIn(min = 40.dp))
        StepButton(true) { onPlus() }
    }
}

