package com.ipvio.stream

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import coil.Coil
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * T-294: the shades over the billboard picture, with the stops of [BillboardLogic]. One class for both ways: they are drawn into the baked
 * bitmap ([BillboardBake]) and, when there is no baked picture (trailer, calm mode, live channel, no picture), live in one draw step.
 */
class BillboardShades(bg: Color, cinema: Boolean, readShade: Boolean, private val dim: Float) {
    /** T-220: reading shade from the left, behind title, meta line and description. */
    private val read: Brush? = if (readShade) Brush.horizontalGradient(*BillboardLogic.READ_SHADE.map { (x, a) -> x to bg.copy(alpha = a) }.toTypedArray()) else null
    private val fade: Brush = verticalBrush(bg, cinema)

    /** [k] scales the two gradients (1 - calm fade; 0 = none), [dimK] the darkening of the search. */
    fun draw(scope: DrawScope, k: Float, dimK: Float = 1f) {
        if (k > 0f) {
            read?.let { scope.drawRect(it, alpha = k) }
            scope.drawRect(fade, alpha = k)
        }
        if (dim > 0f && dimK > 0f) scope.drawRect(Color.Black, alpha = dim * dimK)
    }

    companion object {
        /** The fade from the bottom (stops: [BillboardLogic.verticalFade]); an opacity of 0 is `Color.Transparent`, as before T-294. */
        fun verticalBrush(bg: Color, cinema: Boolean): Brush =
            Brush.verticalGradient(*BillboardLogic.verticalFade(cinema).map { (y, a) -> y to (if (a <= 0f) Color.Transparent else bg.copy(alpha = a)) }.toTypedArray())
    }
}

/**
 * T-294: bakes the billboard picture of a title into one opaque bitmap: theme background, the picture cut like `ContentScale.Crop`
 * (TopEnd, the cinema view Center), reading shade, fade from the bottom and darkening. ARGB_8888 without alpha (RGB565 would show
 * stripes in the gradients). At most [BillboardBakeLogic.MAX_W] x [BillboardBakeLogic.MAX_H]. Four entries stay in an LRU cache; a
 * memory trim empties it ([Mem.trim]).
 */
object BillboardBake {
    private val cache = android.util.LruCache<String, ImageBitmap>(BillboardBakeLogic.CACHE_SIZE)

    /** T-307d: the cache size follows the device setting (resizing evicts the oldest entries when it shrinks). */
    private fun fit(small: Boolean) {
        val n = BillboardBakeLogic.cacheSize(small)
        if (cache.maxSize() != n) cache.resize(n)
    }

    fun peek(key: String): ImageBitmap? = cache.get(key)

    fun clear() { cache.evictAll() }

    /** T-307a: number and bytes of the baked pictures in the cache (Diagnostics line "Memory after Home"). */
    fun count(): Int = cache.size()
    fun bytes(): Long = cache.snapshot().values.sumOf { it.asAndroidBitmap().allocationByteCount.toLong() }

    /** The baked picture for [url], from the cache or made now (decoding by Coil, drawing on the default dispatcher); null if the picture cannot be loaded. */
    suspend fun bake(ctx: Context, url: String, key: String, windowW: Int, windowH: Int, cinema: Boolean, readShade: Boolean, dim: Float, bg: Color): ImageBitmap? {
        cache.get(key)?.let { return it }
        val small = DevicePerf.profile.smallImages   // T-307d
        fit(small)
        val app = ctx.applicationContext
        val req = ImageRequest.Builder(app).data(url)
            .size(BillboardBakeLogic.maxW(small), BillboardBakeLogic.maxH(small))
            .allowHardware(false).allowRgb565(false).bitmapConfig(Bitmap.Config.ARGB_8888)
            .memoryCachePolicy(CachePolicy.DISABLED)   // the bitmap is only a source for the bake; the baked one is cached here
            .build()
        val src = ((Coil.imageLoader(app).execute(req) as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap ?: return null
        val out = withContext(Dispatchers.Default) { bbTrace("bb.bake") { render(src, windowW, windowH, cinema, readShade, dim, bg, small) } }
        cache.put(key, out)
        return out
    }

    private fun render(src: Bitmap, windowW: Int, windowH: Int, cinema: Boolean, readShade: Boolean, dim: Float, bg: Color, small: Boolean): ImageBitmap {
        val size = BillboardBakeLogic.bakeSize(windowW, windowH, src.width, small)
        val crop = BillboardBakeLogic.cropRect(src.width, src.height, size.w, size.h, if (cinema) 0.5f else 1f, if (cinema) 0.5f else 0f)
        val out = ImageBitmap(size.w, size.h, ImageBitmapConfig.Argb8888, hasAlpha = false)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(out), Size(size.w.toFloat(), size.h.toFloat())) {
            drawRect(bg)
            drawImage(src.asImageBitmap(), IntOffset(crop.left, crop.top), IntSize(crop.w, crop.h), IntOffset.Zero, IntSize(size.w, size.h), filterQuality = FilterQuality.Low)
            BillboardShades(bg, cinema, readShade, dim).draw(this, 1f)
        }
        out.asAndroidBitmap().prepareToDraw()
        return out
    }
}

/**
 * T-294: the baked pictures on screen. [cur] is the picture of the shown title (null: none, e.g. a live channel); while a title changes,
 * [prev] is the one before and [t] runs from 0 to 1 (same length and curve as the `Crossfade` before). The old picture stays until the new
 * one is baked: [show] is called only with a finished bitmap.
 */
@Stable
class BakedDeck {
    var cur by mutableStateOf<ImageBitmap?>(null)
        private set
    var prev by mutableStateOf<ImageBitmap?>(null)
        private set
    val t = Animatable(1f)

    suspend fun show(img: ImageBitmap?, fadeMs: Int) {
        if (img === cur) { if (prev != null) finish(); return }
        prev = cur
        cur = img
        if (fadeMs <= 0 || prev == null) { finish(); return }
        t.snapTo(0f)
        t.animateTo(1f, tween(fadeMs))
        prev = null
    }

    /** Ends a fade at once (also one that an interrupted effect left half done). */
    suspend fun finish() {
        t.snapTo(1f)
        prev = null
    }
}

/**
 * T-296: lets the root background know that the billboard paints a rect opaque. [BakedBackdrop] sets [covers] while it is composed; the root
 * background asks it in its draw step. The answer reads Compose states (fade, hole, pictures), so it is right for the frame being drawn.
 */
object BillboardCover {
    @Volatile var covers: ((androidx.compose.ui.geometry.Rect) -> Boolean)? = null
}
