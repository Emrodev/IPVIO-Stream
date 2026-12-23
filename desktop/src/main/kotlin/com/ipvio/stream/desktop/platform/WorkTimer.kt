package com.ipvio.stream.desktop.platform

import android.content.Context
import android.content.DesktopContext
import android.net.ConnectivityManager
import android.util.Log
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.WorkSpec
import androidx.work.WorkerParameters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Runs the workers of `androidx.work` while the app is open. */
object WorkTimer {
    private const val START_DELAY = 60_000L
    private const val RETRY = 15 * 60_000L
    private const val NO_NETWORK = 60_000L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val jobs = HashMap<String, Job>()
    private val prefs get() = DesktopContext.getSharedPreferences("desktop_work", Context.MODE_PRIVATE)

    /** Wait until the next run. The first run comes soon after work was set up, as on Android. Pure. */
    internal fun waitMs(last: Long, every: Long, now: Long): Long =
        if (last <= 0L || last > now) START_DELAY else (last + every - now).coerceIn(START_DELAY, every.coerceAtLeast(START_DELAY))

    @Synchronized
    fun periodic(name: String, s: WorkSpec, keep: Boolean) {
        if (keep && jobs[name]?.isActive == true) return
        jobs[name]?.cancel()
        jobs[name] = scope.launch {
            while (true) {
                delay(waitMs(prefs.getLong(name, 0L), s.everyMs, System.currentTimeMillis()))
                retry(name, s)
                prefs.edit().putLong(name, System.currentTimeMillis()).apply()
            }
        }
    }

    @Synchronized
    fun once(name: String, s: WorkSpec, keep: Boolean) {
        if (keep && jobs[name]?.isActive == true) return
        jobs[name]?.cancel()
        jobs[name] = scope.launch { retry(name, s) }
    }

    @Synchronized
    fun cancel(name: String) { jobs.remove(name)?.cancel(); prefs.edit().remove(name).apply() }

    /** Runs the worker until it is done. */
    private suspend fun retry(name: String, s: WorkSpec) {
        var attempt = 0
        while (true) when (run(name, s, attempt)) {
            true -> return
            false -> { attempt++; delay(RETRY) }
            null -> delay(NO_NETWORK)
        }
    }

    /** True = done, false = the worker asks for another try, null = no network yet. Windows does not tell Java which networks cost money, so UNMETERED counts as connected. */
    private suspend fun run(name: String, s: WorkSpec, attempt: Int): Boolean? {
        if (s.net != NetworkType.NOT_REQUIRED && ConnectivityManager.activeNetwork == null) return null
        val r = try {
            s.worker.getDeclaredConstructor(Context::class.java, WorkerParameters::class.java).newInstance(DesktopContext, WorkerParameters(s.input, attempt)).doWork()
        } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) {
            Log.w("Work", name + " failed: " + e.javaClass.simpleName); return true
        }
        return r != ListenableWorker.Result.retry()
    }
}
