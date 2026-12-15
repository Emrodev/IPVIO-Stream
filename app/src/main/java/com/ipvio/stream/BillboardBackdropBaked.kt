package com.ipvio.stream

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/**
 * T-294: the billboard background with a baked picture ([BillboardBake]): one opaque bitmap per title, drawn in one step. Looks like
 * [LegacyBackdrop] (same stops, same crop, same cross-fade length). Without a baked picture the pieces are drawn live in one step
 * ([BillboardShades]):
 *  - a trailer plays under the page (hole in the background, no picture) or the calm mode fades the shades out,
 *  - a live channel (the 72 % box with the still and the preview stays as before) or a title without any picture (placeholder),
 *  - the first picture is still being made (the old one stays until the new one is ready).
 */
@Composable
internal fun BakedBackdrop(item: Item?, modifier: Modifier, dim: Float, trailerOn: Boolean, liveOn: Boolean, calmFade: () -> Float, cinema: Boolean, readShade: Boolean) {
    // While a trailer plays under the page (TrailerPreview), the background leaves a hole and the picture steps aside
    val hole = trailerOn && TrailerHole.rect != null
    val holeNow = rememberUpdatedState(hole)
    val bg = Bg
    val bgArgb = bg.toArgb()
    val ctx = LocalContext.current
    var win by remember { mutableStateOf(IntSize.Zero) }
    val deck = remember { BakedDeck() }
    val shades = remember(bgArgb, cinema, readShade, dim) { BillboardShades(bg, cinema, readShade, dim) }
    val fadeMs = BillboardSettleLogic.fadeMs(Look.motion, 600)

    // The picture of the shown title: waits until the metadata is known (else the poster would be baked first, then the backdrop)
    val picItem = item?.takeIf { it.kind != Kind.LIVE }
    val ms = picItem?.let { rememberMetaState(it) }
    val url = picItem?.let { backdropUrl(it, ms?.meta, cinema) }
    val ready = ms == null || ms.done
    LaunchedEffect(item?.id, url, ready, win, cinema, readShade, dim, bgArgb) {
        if (win.width <= 0 || win.height <= 0) return@LaunchedEffect
        if (picItem == null) { deck.show(null, fadeMs); return@LaunchedEffect }
        if (!ready) { deck.finish(); return@LaunchedEffect }
        if (url == null) { deck.show(null, fadeMs); return@LaunchedEffect }
        val key = BillboardBakeLogic.cacheKey(url, win.width, win.height, cinema, readShade, dim, bgArgb)
        val img = BillboardBake.peek(key) ?: BillboardBake.bake(ctx, url, key, win.width, win.height, cinema, readShade, dim, bg)
        deck.show(img, fadeMs)
    }

    Box(
        modifier.holeBackground(bg).onSizeChanged { win = it }.drawWithContent {
            bbTrace("bb.draw") { drawBackdrop(deck, holeNow.value, shades, calmFade) }
        }
    ) {
        // The cross-fade between two baked pictures: two layers with alpha (the cost of the old Crossfade; T-295 draws it in one step)
        val prev = deck.prev
        if (prev != null) {
            BakedLayer(prev) { if (holeNow.value) 0f else 1f - deck.t.value }
            deck.cur?.let { c -> BakedLayer(c) { if (holeNow.value) 0f else deck.t.value } }
        }
        // Live channel and title without a picture: as before (the shades are drawn over them by the draw step above)
        val childItem = item?.takeIf { it.kind == Kind.LIVE || (ready && url == null) }
        Crossfade(childItem, animationSpec = tween(fadeMs), label = "bbc") { c ->
            if (c != null && c.kind == Kind.LIVE) LiveBackdropBox(c, liveOn)
            else if (c != null) ArtPlaceholder(c, Modifier.fillMaxSize(), showTitle = false)
        }
        // Home screen option: the selected title's trailer after 2 s behind the picture (not for live channels)
        if (trailerOn && item != null && item.kind != Kind.LIVE) {
            val m = rememberFullMeta(item, rememberMeta(item))
            TrailerPreview(m?.trailerKey, active = true, trailerLang = m?.trailerLang,
                // T-107: the trailer uses the whole screen, centred and not cut (largest 16:9 picture that fits)
                modifier = Modifier.align(Alignment.Center).fillMaxSize().aspectRatio(16f / 9f))
        }
    }
}

/** The draw step of [BakedBackdrop]: the baked picture alone, or the live pieces (see there). */
private fun ContentDrawScope.drawBackdrop(deck: BakedDeck, hole: Boolean, shades: BillboardShades, calmFade: () -> Float) {
    val pic = deck.cur
    val fading = deck.prev != null
    if (!hole && pic != null && !fading) {
        drawBaked(pic, 1f)
        drawContent()
        return
    }
    drawContent()
    // live shades: not while a fade between two baked pictures runs (they carry their own shades); while a baked picture
    // fades out to a title without one, the live shades fade in
    val s = if (!hole && pic != null) 0f else if (pic == null && fading) deck.t.value else 1f
    if (s > 0f) shades.draw(this, (1f - calmFade()) * s, s)
}

private fun DrawScope.drawBaked(img: ImageBitmap, alpha: Float) {
    drawImage(
        img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset.Zero, IntSize(size.width.roundToInt(), size.height.roundToInt()),
        alpha = alpha, filterQuality = FilterQuality.Low
    )
}

/** One baked picture with an alpha read while drawing (no recomposition per frame of the fade). */
@Composable
private fun BakedLayer(img: ImageBitmap, alpha: () -> Float) {
    Box(Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha() }.drawBehind { drawBaked(img, 1f) })
}
