package com.ipvio.stream

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * T-391: the loading sign of the app: four keys, one lit after the other. It moves in steps and reads the step only while drawing, so nothing
 * is recomposed. With "Motion: off" and on a weak device it stands still; with a known [fraction] the keys then fill up. Put a number or a word next to it.
 */
@Composable
fun KeyLoader(modifier: Modifier = Modifier, h: Dp = 36.dp, fraction: Float? = null) {
    val every = LoadKeysLogic.stepMs(LoopAnimLogic.mode(Look.motion, DevicePerf.profile.smallImages))
    val step = remember { mutableIntStateOf(0) }
    LaunchedEffect(every) { if (every != null) while (true) { delay(every); step.intValue = (step.intValue + 1) % LoadKeysLogic.KEYS } }
    DisposableEffect(every) {
        if (every != null) LoopAnimCount.active.incrementAndGet()
        onDispose { if (every != null) LoopAnimCount.active.decrementAndGet() }
    }
    val on = Accent1
    val off = Surf2
    val flat = DevicePerf.reduceVisuals
    val range = if (fraction == null) ProgressBarRangeInfo.Indeterminate else ProgressBarRangeInfo(fraction.coerceIn(0f, 1f), 0f..1f)
    Canvas(modifier.size(h * KEYS_WIDTH, h).semantics { progressBarRangeInfo = range }) {
        val lift = size.height * 0.08f
        val gap = size.height * 0.17f
        val w = (size.width - gap * (LoadKeysLogic.KEYS - 1)) / LoadKeysLogic.KEYS
        val r = CornerRadius(size.height * 0.17f)
        val edge = if (flat) 0f else size.height * 0.07f
        repeat(LoadKeysLogic.KEYS) { i ->
            val lit = LoadKeysLogic.lit(i, step.intValue, every != null, fraction)
            val at = Offset(i * (w + gap), if (lit) 0f else lift)
            val key = Size(w, size.height - lift)
            val fill = if (lit) on else off
            drawRoundRect(fill, at, key, r)
            if (edge > 0f) {
                drawRoundRect(DS.KeyShade, at, key, r)
                drawRoundRect(fill, at, Size(w, key.height - edge), r)
            }
        }
    }
}

private const val KEYS_WIDTH = 3.4f

/** A short wait inside a page: the sign and one word ("Loading", "Searching"). [text] is a German key. */
@Composable
internal fun LoadingLine(text: String, modifier: Modifier = Modifier) =
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        KeyLoader(h = 20.dp)
        Text(text, color = Tok.TextMid, fontSize = DS.TextBody)
    }
