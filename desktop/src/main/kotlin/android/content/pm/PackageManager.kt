package android.content.pm

import android.content.Intent
import com.ipvio.stream.BuildConfig
import com.ipvio.stream.MainActivity
import com.ipvio.stream.desktop.platform.InstallTimes

class PackageInfo(
    @JvmField val packageName: String, @JvmField val versionName: String?, val longVersionCode: Long,
    @JvmField val firstInstallTime: Long, @JvmField val lastUpdateTime: Long
) {
    val versionCode: Int get() = longVersionCode.toInt()
}

/** Answers about this app only. */
object PackageManager {
    const val PERMISSION_GRANTED = 0
    const val PERMISSION_DENIED = -1
    const val FEATURE_LEANBACK = "android.software.leanback"
    const val FEATURE_TOUCHSCREEN = "android.hardware.touchscreen"

    /**
     * Neither a TV with its home screen rows nor a touch device: the shared code then shows its layout for the remote, which is
     * the one for arrow keys.
     */
    @Suppress("UNUSED_PARAMETER")
    fun hasSystemFeature(name: String): Boolean = false

    @Suppress("UNUSED_PARAMETER")
    fun getPackageInfo(name: String, flags: Int): PackageInfo {
        val t = InstallTimes.get()
        return PackageInfo(name, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE.toLong(), t.first, t.updated)
    }

    @Suppress("UNUSED_PARAMETER")
    fun getLaunchIntentForPackage(name: String): Intent? = Intent().apply { component = MainActivity::class.java }

    /** There are no Android pages (system settings and so on) that could answer. */
    @Suppress("UNUSED_PARAMETER")
    fun resolveActivity(intent: Intent, flags: Int): ResolveInfo? = null

    /** The Windows app never installs APK files. */
    fun canRequestPackageInstalls(): Boolean = false
}

class ResolveInfo(@JvmField val activityInfo: ActivityInfo?)

class ActivityInfo(@JvmField val packageName: String, @JvmField val name: String) { companion object {
    const val SCREEN_ORIENTATION_UNSPECIFIED = -1
    const val SCREEN_ORIENTATION_SENSOR_LANDSCAPE = 6
} }

object ServiceInfo {
    const val FOREGROUND_SERVICE_TYPE_DATA_SYNC = 1
}
