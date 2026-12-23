package com.ipvio.stream.desktop.platform

import com.ipvio.stream.BuildConfig
import java.io.File

/** First start of the app and first start of this version. Android knows both from its installer; here a small file keeps them. */
object InstallTimes {
    class Times(val first: Long, val updated: Long)
    private var known: Times? = null

    @Synchronized
    fun get(): Times = known ?: read(File(DesktopPaths.prefs.parentFile, "install.txt"), BuildConfig.VERSION_CODE, System.currentTimeMillis()).also { known = it }

    internal fun read(f: File, code: Int, now: Long): Times {
        val old = runCatching { f.readText().trim().split(' ') }.getOrNull()
        val first = old?.getOrNull(0)?.toLongOrNull() ?: now
        val same = old?.getOrNull(1)?.toIntOrNull() == code
        val updated = if (same) old?.getOrNull(2)?.toLongOrNull() ?: now else now
        if (!same) runCatching { f.writeText("$first $code $updated") }
        return Times(first, updated)
    }
}
