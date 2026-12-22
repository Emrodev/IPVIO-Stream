package com.ipvio.stream

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Redesign ("key look", docs/redesign/STATUS.md): solid keys with 9 dp corners, focus = deep accent colour with light text.
 * Pages move to it one by one. The shared controls read this switch; with false they look exactly as before.
 */
val LocalKeyLook = compositionLocalOf { false }

/** Fill of a focused element in the key look: the accent, dark enough for white text ([ThemeMath.focusFillRgb]). */
val KeyFocusFill: Color get() = Color(ThemeMath.focusFillRgb(Accent1.toArgb() and 0xFFFFFF) or (0xFF shl 24))

/** Colours of a focused control: key look (light text stays light) or the white focus of the other pages. */
@Composable
fun focusColors(): ButtonColors =
    if (LocalKeyLook.current) ButtonColors(KeyFocusFill, Color.White, Accent2) else ButtonColors(DS.FocusFill, DS.FocusInk, DS.FocusFill)

/** Darker lower edge that makes a filled surface look like a key. Put it after the background. Flat on a weak device. */
fun Modifier.keyEdge(): Modifier = if (DevicePerf.reduceVisuals) this else drawBehind {
    val h = DS.KeyEdge.toPx()
    drawRect(DS.KeyShade, Offset(0f, size.height - h), Size(size.width, h))
}

/** Clip to [shape], with a shadow only while [lifted] (never with motion off or on a weak device). */
fun Modifier.keyClip(shape: Shape, lifted: () -> Boolean): Modifier = graphicsLayer {
    shadowElevation = if (lifted() && Look.motion != 0) DS.KeyLift.toPx() else 0f
    this.shape = shape
    clip = true
}

/** Switches the content below to the key look, on every device (T-394). [on] = false for pages that have not moved yet. */
@Composable
fun KeyLookScope(on: Boolean = true, content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalKeyLook provides on, content = content)

/** Glass capsule that carries several buttons (header icons, tabs, "Show all"); tinted with the page colour so it reads on bright pictures. Flat and opaque on a weak device. */
fun Modifier.keyGlass(shape: Shape): Modifier =
    if (DevicePerf.reduceVisuals) clip(shape).background(Surf2)
    else clip(shape).background(Tok.Glass.copy(alpha = 0.55f)).background(Brush.verticalGradient(listOf(DS.KeyGlassTop, DS.KeyGlassBottom))).border(DS.Line, DS.Hairline, shape)

/** Fill of a sunken field (search): darker than the page. */
val KeyWell: Color get() = lerp(Look.bg, Color.Black, 0.5f)

/** Colours of a button in the key look: main action = accent with a white ring on focus, the others a filled key. */
fun keyButtonColors(focused: Boolean, primary: Boolean): ButtonColors = when {
    primary -> ButtonColors(Accent1, OnAccent, if (focused) Color.White else Color.Transparent)
    focused -> ButtonColors(KeyFocusFill, Color.White, Accent2)
    else -> ButtonColors(Surf2, Color.White)
}

/** [keyButtonColors] on a page in the key look, else the glass and white focus of the other pages. */
@Composable
fun controlColors(focused: Boolean, primary: Boolean): ButtonColors =
    if (LocalKeyLook.current) keyButtonColors(focused, primary) else buttonColors(focused, primary)

/** Text of a category row in the key look: no surface at rest, the chosen one in the accent colour. */
fun keyCategoryInk(focused: Boolean, selected: Boolean): Color = if (focused) Color.White else if (selected) Accent2 else Tok.TextMid

/** The other cards of the row with the cursor step back (not on a weak device). */
fun dimsRow(rowFocused: Boolean, focused: Boolean): Boolean = rowFocused && !focused && !DevicePerf.reduceVisuals

/** Fill of a tile or row that is a surface (channel tile, channel row): solid at rest, focus colour with light text on focus. */
fun keySurface(focused: Boolean): Color = if (focused) KeyFocusFill else Surf

/** Progress bar with a track; white on the focus fill. */
@Composable
fun KeyProgress(frac: Float, focused: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(DS.RadiusPillPercent)
    Box(modifier.fillMaxWidth().height(DS.KeyProgress).clip(shape).background(DS.KeyTrack)) {
        Box(Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).fillMaxHeight().background(if (focused) Color.White else Accent2))
    }
}

/** Shade under a caption in a small picture: a gradient that starts at [from]; on a weak device one plain strip from [strip] down. */
fun Modifier.captionShade(from: Float, strip: Float, end: Color): Modifier =
    if (DevicePerf.reduceVisuals) drawBehind { val y = size.height * strip; drawRect(DS.Scrim, Offset(0f, y), Size(size.width, size.height - y)) }
    else background(Brush.verticalGradient(from to Color.Transparent, 1f to end))

/** Strength of a key: the one main action, an action (filled), a switch such as "My list" (outline only). */
enum class KeyRole { MAIN, ACTION, SWITCH }

/**
 * Button of the detail pages in the key look. [KeyRole.MAIN] shows icon and text. The others show the icon only; [label] appears
 * below while the button has the focus. The line for it is always reserved, so nothing moves. [showText] keeps the text visible
 * (for example a download percentage). Without a cursor (phone, tablet) every button keeps its text ([DetailTouchLogic.iconOnly]). [on] = the switch is on: icon in the accent colour.
 */
@Composable
fun KeyButton(
    text: String, icon: AIcon, role: KeyRole, modifier: Modifier, h: Int, on: Boolean, label: String, showText: Boolean, onClick: () -> Unit
) {
    var f by remember { mutableStateOf(false) }
    val pulse = rememberPulse()
    val s by animateFloatAsState(if (f) focusScale(1.06f) else 1f, focusTween(), label = "key")
    val main = role == KeyRole.MAIN
    val shape = RoundedCornerShape(DS.RadiusKey)
    val touch = isTouch()
    val wide = main || showText || !DetailTouchLogic.iconOnly(touch)
    val height = touchHeight(dpx(h))
    val ink = if (main) OnAccent else Color.White
    val fill = when {
        main -> Accent1
        f -> KeyFocusFill
        role == KeyRole.ACTION -> Surf2
        else -> Bg.copy(alpha = 0.78f)
    }
    val spoken = Lang.tr(label)
    Box(Modifier.padding(bottom = if (touch) 0.dp else dpx(KEY_LABEL_LINE))) {
        Row(
            modifier.focusZoom { s * pulse.scale }.focusRing(f && main, DS.RadiusKey).height(height)
                .then(if (wide) Modifier else Modifier.width(dpx(h * 1.25f)))
                .keyClip(shape) { f }
                .background(fill)
                .then(if (role == KeyRole.SWITCH && !f) Modifier else Modifier.keyEdge())
                .then(if (main) Modifier else if (f) Modifier.border(DS.Line, Accent2, shape) else if (role == KeyRole.SWITCH) Modifier.border(DS.Line, DS.GlassLine, shape) else Modifier)
                .onFocusChanged { f = it.isFocused }
                .trackFocus()
                .semantics { if (!wide) contentDescription = spoken }
                .clickable(onClick = { pulse.pulse(); onClick() })
                .padding(horizontal = if (wide) maxOf(dpx(h * 0.42f), touchDp(14)) else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dpx(h * 0.22f), Alignment.CenterHorizontally)
        ) {
            AppIcon(icon, if (on && !f) Accent2 else ink, size = touchIcon(dpx(h * 0.44f)))
            if (wide) Text(text, color = ink, fontSize = if (touch) maxOf(typeSize(h * 0.36f), 13f / LocalUiFactor.current).sp else spx(h * 0.36f), fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
        // Zero size for the layout: a long label may run past the button, the row does not move
        if (f && !wide) Box(
            Modifier.layout { m, _ ->
                val p = m.measure(Constraints())
                layout(0, 0) { p.place(0, dpx(h + 7).roundToPx()) }
            }.clip(RoundedCornerShape(DS.RadiusBadge)).background(Tok.Glass).padding(end = dpx(6))
        ) { Text(label, color = Tok.TextHi, fontSize = spx(16), fontWeight = FontWeight.SemiBold, maxLines = 1) }
    }
}

/** Design pixels under a key that are reserved for its label. */
private const val KEY_LABEL_LINE = 30
