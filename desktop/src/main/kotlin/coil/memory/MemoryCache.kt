package coil.memory

import android.content.Context

class MemoryCache internal constructor(internal val c3: coil3.memory.MemoryCache) {
    val size: Int get() = c3.size.toInt()
    val maxSize: Int get() = c3.maxSize.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    fun clear() = c3.clear()

    /** [maxSizePercent] is a share of the app's own memory limit, as on Android. Coil 3 would take a share of the computer's memory. */
    @Suppress("UNUSED_PARAMETER")
    class Builder(c: Context) {
        private var bytes = Runtime.getRuntime().maxMemory() / 5
        fun maxSizePercent(p: Double) = apply { bytes = (Runtime.getRuntime().maxMemory() * p).toLong() }
        fun build() = MemoryCache(coil3.memory.MemoryCache.Builder().maxSizeBytes(bytes).build())
    }
}
