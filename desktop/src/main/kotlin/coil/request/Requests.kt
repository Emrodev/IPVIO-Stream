package coil.request

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import coil3.PlatformContext

enum class CachePolicy(internal val c3: coil3.request.CachePolicy) {
    ENABLED(coil3.request.CachePolicy.ENABLED), READ_ONLY(coil3.request.CachePolicy.READ_ONLY),
    WRITE_ONLY(coil3.request.CachePolicy.WRITE_ONLY), DISABLED(coil3.request.CachePolicy.DISABLED)
}

class ImageRequest internal constructor(internal val c3: coil3.request.ImageRequest) {
    override fun equals(other: Any?) = other is ImageRequest && other.c3 == c3
    override fun hashCode() = c3.hashCode()

    @Suppress("UNUSED_PARAMETER")
    class Builder(c: Context) {
        private val b = coil3.request.ImageRequest.Builder(PlatformContext.INSTANCE)
        fun data(d: Any?) = apply { b.data(d) }
        fun size(w: Int, h: Int) = apply { b.size(w, h) }
        fun memoryCacheKey(k: String?) = apply { b.memoryCacheKey(k) }
        fun diskCacheKey(k: String?) = apply { b.diskCacheKey(k) }
        fun memoryCachePolicy(p: CachePolicy) = apply { b.memoryCachePolicy(p.c3) }
        /** Android's kinds of picture memory; Skia has one, always readable, at 32 bit. */
        fun allowHardware(on: Boolean) = this
        fun allowRgb565(on: Boolean) = this
        fun bitmapConfig(c: Bitmap.Config) = this
        fun build() = ImageRequest(b.build())
    }
}

sealed interface ImageResult { val drawable: Drawable? }
class SuccessResult(override val drawable: Drawable) : ImageResult
class ErrorResult(val throwable: Throwable) : ImageResult { override val drawable: Drawable? get() = null }
