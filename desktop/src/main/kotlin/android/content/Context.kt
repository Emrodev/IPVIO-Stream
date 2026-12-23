package android.content

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.Service
import android.content.pm.PackageManager
import android.content.res.Resources
import android.media.AudioManager
import android.net.ConnectivityManager
import android.view.WindowManager
import com.ipvio.stream.desktop.platform.AppLauncher
import com.ipvio.stream.desktop.platform.DesktopPaths
import com.ipvio.stream.desktop.platform.FilePreferences
import java.io.File

/** The part of Android's `Context` the shared code uses, on the folders of [DesktopPaths]. There is one application context. */
abstract class Context {
    open val applicationContext: Context get() = DesktopContext
    open val packageName: String get() = "com.ipvio.stream"
    open val filesDir: File get() = DesktopPaths.files
    open val cacheDir: File get() = DesktopPaths.cache
    open val resources: Resources get() = Resources.system
    open val packageManager: PackageManager get() = PackageManager
    open val contentResolver: ContentResolver get() = ContentResolver

    fun getExternalFilesDir(type: String?): File? = getExternalFilesDirs(type).first()

    /** One place; Windows has no inserted storage that belongs to the app. */
    fun getExternalFilesDirs(type: String?): Array<File> =
        arrayOf((if (type == null) DesktopPaths.external else File(DesktopPaths.external, type)).also { it.mkdirs() })

    @Suppress("UNUSED_PARAMETER")
    open fun getSharedPreferences(name: String, mode: Int): SharedPreferences = stores.computeIfAbsent(name) {
        FilePreferences(File(DesktopPaths.prefs, "$it.json"))
    }

    fun getSystemService(name: String): Any? = when (name) {
        ACTIVITY_SERVICE -> ActivityManager
        ALARM_SERVICE -> AlarmManager
        NOTIFICATION_SERVICE -> NotificationManager
        CONNECTIVITY_SERVICE -> ConnectivityManager
        WINDOW_SERVICE -> WindowManager.system
        CLIPBOARD_SERVICE -> ClipboardManager
        AUDIO_SERVICE -> AudioManager
        else -> null
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> getSystemService(c: Class<T>): T? = when (c) {
        ActivityManager::class.java -> ActivityManager
        AlarmManager::class.java -> AlarmManager
        NotificationManager::class.java -> NotificationManager
        ConnectivityManager::class.java -> ConnectivityManager
        WindowManager::class.java -> WindowManager.system
        ClipboardManager::class.java -> ClipboardManager
        AudioManager::class.java -> AudioManager
        else -> null
    } as T?

    /** Windows asks for no permissions the app needs. */
    @Suppress("UNUSED_PARAMETER")
    fun checkSelfPermission(name: String): Int = PackageManager.PERMISSION_GRANTED

    /** Opens web addresses and restarts the app; everything else throws, as Android does without a matching app. */
    open fun startActivity(intent: Intent) = AppLauncher.start(intent)

    fun startService(intent: Intent): ComponentName? = Service.start(intent)
    fun startForegroundService(intent: Intent): ComponentName? = Service.start(intent)
    fun stopService(intent: Intent): Boolean = Service.stop(intent)

    companion object {
        const val MODE_PRIVATE = 0
        const val ACTIVITY_SERVICE = "activity"
        const val ALARM_SERVICE = "alarm"
        const val NOTIFICATION_SERVICE = "notification"
        const val CONNECTIVITY_SERVICE = "connectivity"
        const val WINDOW_SERVICE = "window"
        const val CLIPBOARD_SERVICE = "clipboard"
        const val AUDIO_SERVICE = "audio"

        /** One object per store for the whole app, like Android: every caller sees every change at once. */
        private val stores = java.util.concurrent.ConcurrentHashMap<String, SharedPreferences>()
    }
}

/** The application context. */
object DesktopContext : Context()

open class ContextWrapper(val baseContext: Context) : Context()

class ComponentName(val className: String)

class ActivityNotFoundException(message: String) : RuntimeException(message)

abstract class BroadcastReceiver {
    abstract fun onReceive(c: Context, i: Intent)
}
