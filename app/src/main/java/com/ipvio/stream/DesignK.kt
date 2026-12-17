package com.ipvio.stream

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Scale of the design (user's images, 1658 px wide). All measurements of the home screen, movies/series, sidebar and header
 * are given in "design pixels" and converted to the real screen width – so the app looks on every device
 * exactly like the design (same proportions), independent of the "Display size" setting.
 */
object Design {
    const val WIDTH = 1658f
    /** dp per design pixel; set in MainActivity from the screen width (1130 dp → 0.68). */
    var k by mutableFloatStateOf(0.68f)
}

/** Design pixels → dp. */
fun dpx(v: Number): Dp = (v.toFloat() * Design.k).dp

/** Design pixels → sp (font size). */
fun spx(v: Number): TextUnit = typeSize(v.toFloat()).sp

/**
 * Legibility from 3 m (round 17): small design sizes do not become arbitrarily small. Below about 19 design pixels the
 * text stays at least 13 sp (or 85% of the design value if smaller); large titles follow the design exactly.
 */
fun typeSize(v: Float): Float = maxOf(v * Design.k, minOf(v * 0.85f, 13f))

/**
 * T-321k: the Sports Hub draft is measured on a 960 dp wide screen (1280 px / 1.33). The real screen is wider (Fire TV 1080p: about 1440 dp),
 * so literal `dp` and `sp` values taken from the draft came out about one third too small (real screenshot, 17 Dec 2026). [hd] and [hs] turn a
 * draft dp / sp value into the same proportion on the real screen width (like [dpx], but based on the 960 dp draft, not on the 1658 px design).
 */
/** Draft dp (960 dp wide screen) → dp on this screen. */
fun hd(v: Number): Dp = (v.toFloat() * HubScaleLogic.factor(Design.k)).dp

/** Draft sp (960 dp wide screen) → sp on this screen (no clamping: the draft sizes are already readable). */
fun hs(v: Number): TextUnit = (v.toFloat() * HubScaleLogic.factor(Design.k)).sp
