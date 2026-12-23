package android.content.res

import android.os.LocaleList
import android.util.DisplayMetrics

/** Size of the app window in dp. [com.ipvio.stream.desktop.platform.AppWindowSize] keeps it up to date. */
class Configuration(@JvmField val screenWidthDp: Int, @JvmField val screenHeightDp: Int) {
    @JvmField val smallestScreenWidthDp: Int = minOf(screenWidthDp, screenHeightDp)
    @JvmField val orientation: Int = if (screenWidthDp >= screenHeightDp) ORIENTATION_LANDSCAPE else ORIENTATION_PORTRAIT
    val locales: LocaleList get() = LocaleList.getDefault()

    companion object {
        const val ORIENTATION_PORTRAIT = 1
        const val ORIENTATION_LANDSCAPE = 2
    }
}

class Resources private constructor() {
    @Volatile var configuration: Configuration = Configuration(960, 540)
    @Volatile var displayMetrics: DisplayMetrics = DisplayMetrics()

    companion object {
        @JvmField val system = Resources()
        @JvmStatic fun getSystem(): Resources = system
    }
}
