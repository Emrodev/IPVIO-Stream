package coil

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.ui.graphics.asComposeImageBitmap
import coil.memory.MemoryCache
import coil.request.ImageRequest
import coil.request.ImageResult
import coil.request.ErrorResult
import coil.request.SuccessResult
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import coil3.toBitmap
import com.ipvio.stream.desktop.platform.DesktopPaths
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import okio.Path.Companion.toOkioPath
import java.io.File

/** Coil 2 as the shared code calls it, on Coil 3 (T-486). Coil 2 exists only for Android; `:app` keeps it. */
object Coil {
    @Volatile private var loader: ImageLoader? = null

    fun imageLoader(c: Context): ImageLoader = loader ?: synchronized(this) { loader ?: ImageLoader.Builder(c).build().also { setImageLoader(it) } }

    @OptIn(coil3.annotation.DelicateCoilApi::class)
    fun setImageLoader(l: ImageLoader) { loader = l; SingletonImageLoader.setUnsafe(l.c3) }
}

class ImageLoader internal constructor(internal val c3: coil3.ImageLoader) {
    val memoryCache: MemoryCache? get() = c3.memoryCache?.let { MemoryCache(it) }

    suspend fun execute(r: ImageRequest): ImageResult = when (val x = c3.execute(r.c3)) {
        is coil3.request.SuccessResult -> SuccessResult(BitmapDrawable(Bitmap(x.image.toBitmap().asComposeImageBitmap())))
        is coil3.request.ErrorResult -> ErrorResult(x.throwable)
    }

    @Suppress("UNUSED_PARAMETER")
    class Builder(c: Context) {
        private val b = coil3.ImageLoader.Builder(PlatformContext.INSTANCE)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { com.ipvio.stream.desktop.platform.ImageHttp.client })) }
            .diskCache { disk }

        fun memoryCache(f: () -> MemoryCache?) = apply { b.memoryCache { f()?.c3 } }
        fun crossfade(on: Boolean) = apply { b.crossfade(on) }
        /** 16 bit colours save memory on weak TV boxes; pictures stay at 32 bit here. */
        fun allowRgb565(on: Boolean) = this
        @OptIn(ExperimentalCoroutinesApi::class)
        fun bitmapFactoryMaxParallelism(n: Int) = apply { b.decoderCoroutineContext(Dispatchers.IO.limitedParallelism(n.coerceAtLeast(1))) }
        fun build() = ImageLoader(b.build())
    }

    private companion object {
        /** One disk cache for the whole app: Coil allows only one per folder, and the loader is built again when the device profile changes. */
        val disk by lazy { DiskCache.Builder().directory(File(DesktopPaths.cache, "image_cache").toOkioPath()).maxSizeBytes(250L * 1024 * 1024).build() }
    }
}
