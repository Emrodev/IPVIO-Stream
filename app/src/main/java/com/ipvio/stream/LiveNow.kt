package com.ipvio.stream

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.Layout
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/*
 * Round 17b – Live TV in "Cinematic" style (design image 3): background in the color of the highlighted channel with a large,
 * faint logo; on the right, large, what is on now (LIVE, title, description, timeline) and what comes next (T-472: one row each).
 */

/** Background of the live page: color and logo of the highlighted channel, softly cross-faded. */
@Composable
fun LiveBackdrop(ch: Item?, modifier: Modifier = Modifier) {
    // Offscreen: the background (color, two radial gradients, logo, two gradients) is drawn once into a layer and only
    // copied on each frame while the channel list scrolls, instead of filling the full screen six times per frame
    if (DevicePerf.reduceVisuals) { Box(modifier.background(Bg)); return }   // weak device: plain page, no glow and no layer
    Box(modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.background(Bg)) {
        // Own cross-fade instead of Crossfade: Crossfade fades each child with a default layer, which renders every child
        // into an extra full-screen offscreen buffer on each frame of the 700 ms fade. ModulateAlpha applies the alpha to
        // the draw calls directly (no extra buffer). Timing and easing are the same as before.
        val layers = remember { mutableStateListOf<BackdropFade>().apply { if (ch != null) add(BackdropFade(ch, Animatable(1f))) } }
        LaunchedEffect(ch) {
            if (ch == layers.lastOrNull()?.item && ch != null) return@LaunchedEffect
            if (ch == null && layers.isEmpty()) return@LaunchedEffect
            val fresh = ch?.let { BackdropFade(it, Animatable(0f)) }
            if (fresh != null) layers.add(fresh)
            val spec = tween<Float>(if (Look.motion == 0) 0 else 700)
            coroutineScope {
                for (l in layers.toList()) launch { l.alpha.animateTo(if (l === fresh) 1f else 0f, spec) }
            }
            layers.removeAll { it !== fresh }
        }
        for (l in layers) key(l) {
            BackdropTint(l.item, Modifier.fillMaxSize().graphicsLayer { alpha = l.alpha.value; compositingStrategy = CompositingStrategy.ModulateAlpha })
        }
        Box(Modifier.fillMaxSize().background(sideGradient(0f to Bg, 0.3f to Bg.copy(alpha = .9f), 0.55f to Bg.copy(alpha = .35f), 1f to Bg.copy(alpha = .15f))))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.55f to Color.Transparent, 1f to Bg.copy(alpha = .9f))))
    }
}

/** One channel in the backdrop cross-fade (identity matters: the same channel may fade in again while it still fades out). */
private class BackdropFade(val item: Item, val alpha: Animatable<Float, AnimationVector1D>)

/** Color glow and faint logo of one channel (the part of the backdrop that cross-fades). */
@Composable
private fun BackdropTint(c: Item, modifier: Modifier) {
    Box(modifier) {
        val col = colorFor(c)
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(col.copy(alpha = 0.55f), Color.Transparent), radius = 1400f, center = androidx.compose.ui.geometry.Offset(1500f, 380f))))
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(lerp(col, Color.White, 0.2f).copy(alpha = 0.22f), Color.Transparent), radius = 900f, center = androidx.compose.ui.geometry.Offset(1900f, 900f))))
        val lg = Xmltv.logoFor(c)   // T-153: guide logo as fallback
        if (lg != null) AsyncImage(
            lg, null,
            Modifier.align(Alignment.TopEnd).padding(top = dpx(60), end = dpx(80)).size(dpx(360)).graphicsLayer { alpha = 0.12f },
            contentScale = ContentScale.Fit
        )
    }
}

/** What is on the highlighted channel: large, with timeline and the next shows. */
@Composable
fun LiveNowPanel(ch: Item?, modifier: Modifier = Modifier, compact: Boolean = false) {
    if (ch == null) return
    // T-472: the panel takes the whole height it is given, so the list of coming shows knows how many rows fit
    Crossfade(ch, animationSpec = tween(if (Look.motion == 0) 0 else 400), label = "liveNow", modifier = if (compact) modifier else modifier.fillMaxSize()) { c ->
        // null = still loading (cached data is shown right away); parsing off the main thread
        val loaded by produceState(Epg.peek(c), c.id) { if (value == null) value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { Epg.now(c) } }
        val epg = loaded ?: emptyList()
        val nowE = Epg.current(epg)
        Column(if (compact) Modifier.fillMaxWidth() else Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(dpx(if (compact) 8 else 18))) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(14))) {
                LiveBadge()
                Text(raw = true, text = c.title + (nowE?.let { "  ·  " + hhmm(it.start) + " – " + hhmm(it.end) } ?: ""),
                    color = Tok.TextMid, fontSize = spx(if (compact) 16 else 20), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            // Compact (channel search): smaller title and a short description so the input field above the keyboard has room
            Text(raw = true, text = nowE?.title ?: c.title, color = Tok.TextHi,
                fontSize = spx(if (compact) 34 else 48), lineHeight = spx(if (compact) 36 else 52),
                fontWeight = FontWeight.ExtraBold, letterSpacing = (if (compact) -0.5 else -1.2).sp,
                maxLines = if (compact) 1 else 2, overflow = TextOverflow.Ellipsis)
            nowE?.desc?.takeIf { it.isNotBlank() }?.let {
                Text(raw = true, text = it, color = Tok.TextMid, fontSize = spx(if (compact) 16 else 21), lineHeight = spx(if (compact) 22 else 30),
                    maxLines = if (compact) 2 else 3, overflow = TextOverflow.Ellipsis)
            }
            if (nowE != null) {
                val frac = ((System.currentTimeMillis() / 1000 - nowE.start).toFloat() / (nowE.end - nowE.start).coerceAtLeast(1)).coerceIn(0f, 1f)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(16))) {
                    Text(raw = true, text = hhmm(nowE.start), color = Muted, fontSize = spx(17))
                    // T-114 (DESIGN.md 4.2): 3 dp line, no track
                    KeyProgress(frac, false, Modifier.weight(1f))
                    Text(raw = true, text = hhmm(nowE.end), color = Muted, fontSize = spx(17))
                }
            }
            // T-472: only from the data already loaded, never a request of its own
            if (!compact) UpcomingList(epg, nowE, Modifier.weight(1f).fillMaxWidth().padding(top = dpx(8), bottom = dpx(24)))
            if (loaded != null && nowE == null && epg.isEmpty()) Text("Für diesen Sender gibt es kein Programm.", color = Muted, fontSize = spx(18))
        }
    }
}

/** One coming show, with its texts already formatted. [day] is set on the first show of another day. */
private class UpcomingRow(val time: String, val title: String, val day: String?)

/**
 * T-472: the coming shows as flat rows one below the other, the start time on the left, the first marked "Danach". Only as
 * many rows as fit completely are placed, so no row is ever cut off. Not focusable, like the two cards before.
 */
@Composable
private fun UpcomingList(epg: List<EpgEntry>, nowE: EpgEntry?, modifier: Modifier) {
    val rows = remember(epg, nowE, General.timeFmt, General.sys24, General.tzId) {
        val now = System.currentTimeMillis() / 1000
        val shows = UpcomingLogic.shows(epg, nowE, now)
        val days = UpcomingLogic.dayHeads(dayLabel(now), shows.map { dayLabel(it.start) })
        shows.mapIndexed { i, e -> UpcomingRow(hhmm(e.start), e.title, days[i]) }
    }
    if (rows.isEmpty()) return
    // One width for all start times, so the titles stand below each other (12-hour clock and large text included)
    val timeStyle = TextStyle(fontSize = spx(17), fontWeight = FontWeight.Bold, fontFamily = General.fontFamily(), fontFeatureSettings = "tnum")
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val timeWidth = remember(rows, timeStyle, density) { with(density) { rows.maxOf { measurer.measure(it.time, timeStyle, maxLines = 1).size.width }.toDp() } }
    FittingColumn(modifier, dpx(6)) {
        rows.forEachIndexed { i, r ->
            Column {
                if (r.day != null) Text(raw = true, text = r.day, color = Muted, fontSize = spx(14), fontWeight = FontWeight.Bold, maxLines = 1,
                    modifier = Modifier.padding(start = dpx(18), top = dpx(4), bottom = dpx(4)))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(DS.RadiusKey)).background(Surf).padding(horizontal = dpx(18), vertical = dpx(11)),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(18))
                ) {
                    Text(raw = true, text = r.time, color = if (i == 0) Accent2 else Muted, fontSize = spx(17), fontWeight = FontWeight.Bold,
                        style = TNUM, maxLines = 1, softWrap = false, modifier = Modifier.width(timeWidth))
                    Text(raw = true, text = r.title, color = Tok.TextHi, fontSize = spx(20), fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (i == 0) Text("Danach", color = Accent2, fontSize = spx(15), fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

/** A column that places its children from the top only as long as each one fits completely. */
@Composable
private fun FittingColumn(modifier: Modifier, gap: Dp, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val space = gap.roundToPx()
        val free = constraints.copy(minWidth = constraints.maxWidth, minHeight = 0, maxHeight = Constraints.Infinity)
        val placed = measurables.map { it.measure(free) }
        val count = UpcomingLogic.fit(placed.map { it.height }, space, constraints.maxHeight)
        layout(constraints.maxWidth, constraints.maxHeight) {
            var y = 0
            for (i in 0 until count) { placed[i].placeRelative(0, y); y += placed[i].height + space }
        }
    }
}

/** "LIVE" with a pulsing dot (calm without animations). T-114 (DESIGN.md 4.2): outline badge in the live red instead of a red block. */
@Composable
fun LiveBadge() {
    KeySign("LIVE", fill = DS.SignLive, ink = Color.White)   // still, nothing redraws
}
