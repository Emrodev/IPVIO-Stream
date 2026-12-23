package android.app

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.KeyEvent
import android.view.Window
import com.ipvio.stream.desktop.platform.AppLauncher
import com.ipvio.stream.desktop.platform.DesktopNotifications

/** The app window with Android's start and stop calls, which Main.kt makes in the same order as Android. */
open class Activity : ContextWrapper(android.content.DesktopContext) {
    val window = Window()
    var intent: Intent = Intent()
    var requestedOrientation: Int = -1
    val isFinishing: Boolean get() = AppLauncher.closing

    open fun onCreate(savedInstanceState: Bundle?) = Unit
    open fun onStart() = Unit
    open fun onRestart() = Unit
    open fun onResume() = Unit
    open fun onPause() = Unit
    open fun onStop() = Unit
    open fun onDestroy() = Unit
    open fun onNewIntent(intent: Intent) = Unit
    open fun onUserLeaveHint() = Unit
    open fun onWindowFocusChanged(hasFocus: Boolean) = Unit
    open fun onTrimMemory(level: Int) = Unit
    open fun onLowMemory() = Unit
    companion object { const val TRIM_MEMORY_RUNNING_LOW = 10; const val TRIM_MEMORY_BACKGROUND = 40 }
    open fun dispatchKeyEvent(event: KeyEvent): Boolean = window.superDispatchKeyEvent(event)

    fun finish() = AppLauncher.close()
    fun finishAffinity() = AppLauncher.close()
    fun finishAndRemoveTask() = AppLauncher.close()
    fun recreate() = AppLauncher.restart(emptyMap())
    fun runOnUiThread(r: Runnable) { if (Looper.myLooper() == Looper.getMainLooper()) r.run() else Handler(Looper.getMainLooper()).post(r) }
    @Suppress("UNUSED_PARAMETER") fun requestPermissions(names: Array<String>, code: Int) = Unit
}

/** A background part of the app. It lives in the app's process, so it runs as long as the app does. */
abstract class Service : ContextWrapper(android.content.DesktopContext) {
    abstract fun onBind(intent: Intent?): IBinder?
    open fun onCreate() = Unit
    open fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_NOT_STICKY
    open fun onTimeout(startId: Int, fgsType: Int) = Unit
    open fun onDestroy() = Unit
    /** Android shows a lasting note for running background work. The process stays without one here. */
    @Suppress("UNUSED_PARAMETER") fun startForeground(id: Int, n: Notification, type: Int = 0) = Unit
    @Suppress("UNUSED_PARAMETER") fun stopForeground(how: Int) = Unit
    @Suppress("UNUSED_PARAMETER") fun stopForeground(removeNotification: Boolean) = Unit
    fun stopSelf() { stop(Intent().also { it.component = javaClass }) }

    companion object {
        const val START_NOT_STICKY = 2
        const val STOP_FOREGROUND_REMOVE = 1
        private val running = HashMap<Class<*>, Service>()

        internal fun start(i: Intent): ComponentName? {
            val c = i.component ?: return null
            onMain {
                val s = running.getOrPut(c) { (c.getDeclaredConstructor().newInstance() as Service).also { it.onCreate() } }
                s.onStartCommand(i, 0, 1)
            }
            return ComponentName(c.name)
        }
        internal fun stop(i: Intent): Boolean { onMain { running.remove(i.component)?.onDestroy() }; return true }
        private fun onMain(b: () -> Unit) { Handler(Looper.getMainLooper()).post(b) }
    }
}

class PendingIntent private constructor(private val intent: Intent, private val broadcast: Boolean, private val code: Int) {
    fun send() {
        val c = intent.component ?: return
        if (broadcast) (c.getDeclaredConstructor().newInstance() as BroadcastReceiver).onReceive(android.content.DesktopContext, intent)
        else AppLauncher.toFront(intent)
    }
    override fun equals(other: Any?) = other is PendingIntent && other.code == code && other.broadcast == broadcast && other.intent.component == intent.component
    override fun hashCode() = code
    companion object {
        const val FLAG_UPDATE_CURRENT = 0x08000000
        const val FLAG_IMMUTABLE = 0x04000000
        @Suppress("UNUSED_PARAMETER") fun getActivity(c: Context, code: Int, i: Intent, flags: Int) = PendingIntent(i, false, code)
        @Suppress("UNUSED_PARAMETER") fun getBroadcast(c: Context, code: Int, i: Intent, flags: Int) = PendingIntent(i, true, code)
    }
}

/** Alarms while the app runs. A closed app is not started for an alarm; due reminders show at the next start. */
object AlarmManager {
    const val RTC_WAKEUP = 0
    private val handler = Handler(Looper.getMainLooper())
    private val set = HashMap<PendingIntent, Runnable>()

    fun canScheduleExactAlarms(): Boolean = true
    fun setAndAllowWhileIdle(type: Int, at: Long, p: PendingIntent) = setExactAndAllowWhileIdle(type, at, p)

    @Suppress("UNUSED_PARAMETER")
    @Synchronized
    fun setExactAndAllowWhileIdle(type: Int, at: Long, p: PendingIntent) {
        cancel(p)
        val r = object : Runnable {
            override fun run() {
                val left = at - System.currentTimeMillis()
                // In steps, so a computer that slept rings soon after waking up
                if (left > 0) { handler.postDelayed(this, left.coerceAtMost(30_000L)); return }
                synchronized(AlarmManager) { set.remove(p) }
                p.send()
            }
        }
        set[p] = r
        handler.post(r)
    }

    @Synchronized fun cancel(p: PendingIntent) { set.remove(p)?.let { handler.removeCallbacks(it) } }
}

class NotificationChannel(val id: String, val name: CharSequence, val importance: Int)

class Notification internal constructor(val title: String, val text: String, val open: PendingIntent?) {
    @Suppress("UNUSED_PARAMETER")
    class Builder(c: Context, channel: String = "") {
        private var title = ""; private var text = ""; private var open: PendingIntent? = null
        fun setContentTitle(t: CharSequence?) = apply { title = t?.toString().orEmpty() }
        fun setContentText(t: CharSequence?) = apply { text = t?.toString().orEmpty() }
        fun setContentIntent(p: PendingIntent?) = apply { open = p }
        fun setSmallIcon(id: Int) = this
        fun setAutoCancel(on: Boolean) = this
        fun setOngoing(on: Boolean) = this
        fun setPriority(p: Int) = this
        fun setCategory(c: String?) = this
        fun build() = Notification(title, text, open)
    }
    companion object { const val PRIORITY_HIGH = 1; const val CATEGORY_REMINDER = "reminder" }
}

object NotificationManager {
    const val IMPORTANCE_LOW = 2
    const val IMPORTANCE_DEFAULT = 3
    const val IMPORTANCE_HIGH = 4
    @Suppress("UNUSED_PARAMETER") fun createNotificationChannel(c: NotificationChannel) = Unit
    @Suppress("UNUSED_PARAMETER") fun notify(id: Int, n: Notification) = DesktopNotifications.show(n)
}

object ActivityManager {
    class MemoryInfo { @JvmField var availMem = 0L; @JvmField var totalMem = 0L; @JvmField var lowMemory = false; @JvmField var threshold = 0L }
    private val os get() = java.lang.management.ManagementFactory.getOperatingSystemMXBean() as com.sun.management.OperatingSystemMXBean
    val isLowRamDevice: Boolean get() = false
    /** Android's limit for the heap of a normal app, in MB. */
    val memoryClass: Int get() = (Runtime.getRuntime().maxMemory() shr 20).toInt()
    val largeMemoryClass: Int get() = memoryClass
    /** Windows does not tell an app why it ended earlier. */
    @Suppress("UNUSED_PARAMETER")
    fun getHistoricalProcessExitReasons(pkg: String, pid: Int, max: Int): List<ApplicationExitInfo> = emptyList()
    fun getMemoryInfo(m: MemoryInfo) {
        m.totalMem = os.totalMemorySize
        m.availMem = os.freeMemorySize
        m.threshold = m.totalMem / 20
        m.lowMemory = m.availMem < m.threshold
    }
}

class ApplicationExitInfo(val timestamp: Long, val reason: Int, val status: Int, val importance: Int, val pss: Long)
