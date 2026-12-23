package android.os

import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import javax.swing.SwingUtilities

/** A thread that runs posted work in order. The main one is the UI thread of Compose (the AWT event thread). */
class Looper internal constructor(internal val run: (Runnable) -> Unit, private val isMine: () -> Boolean, internal val quitNow: () -> Unit = {}) {
    val thread: Thread get() = if (isMine()) Thread.currentThread() else error("only on its own thread")
    val isCurrentThread: Boolean get() = isMine()
    fun quitSafely() = quitNow()
    /** Only the test builds of the app measure the main thread this way; here nothing is reported. */
    @Suppress("UNUSED_PARAMETER") fun setMessageLogging(p: android.util.Printer?) = Unit

    companion object {
        private val main = Looper({ SwingUtilities.invokeLater(it) }, { SwingUtilities.isEventDispatchThread() })
        internal val own = ThreadLocal<Looper?>()
        @JvmStatic fun getMainLooper(): Looper = main
        @JvmStatic fun myLooper(): Looper? = if (SwingUtilities.isEventDispatchThread()) main else own.get()
    }
}

open class Handler(private val looper: Looper) {
    private val waiting = LinkedHashMap<Entry, ScheduledFuture<*>?>()
    private class Entry(val r: Runnable) { @Volatile var gone = false }

    fun post(r: Runnable): Boolean = postDelayed(r, 0)
    fun post(r: () -> Unit): Boolean = postDelayed(Runnable(r), 0)

    fun postDelayed(r: Runnable, delayMs: Long): Boolean {
        val e = Entry(r)
        synchronized(waiting) { waiting[e] = null }
        val go = Runnable { looper.run { val live = synchronized(waiting) { waiting.remove(e); !e.gone }; if (live) e.r.run() } }
        if (delayMs <= 0) go.run()
        else synchronized(waiting) { waiting[e] = timer.schedule(go, delayMs, TimeUnit.MILLISECONDS) }
        return true
    }
    fun postDelayed(delayMs: Long, r: () -> Unit): Boolean = postDelayed(Runnable(r), delayMs)

    fun removeCallbacks(r: Runnable) = drop { it.r === r }
    /** Only `null` (everything) is used by the app; posts here carry no token. */
    fun removeCallbacksAndMessages(token: Any?) { if (token == null) drop { true } }

    private fun drop(which: (Entry) -> Boolean) = synchronized(waiting) {
        waiting.keys.filter(which).forEach { it.gone = true; waiting.remove(it)?.cancel(false) }
    }

    private companion object {
        val timer = Executors.newSingleThreadScheduledExecutor { r -> Thread(r, "handler-timer").apply { isDaemon = true } }
    }
}

class HandlerThread(name: String) {
    @Volatile private var mine: Thread? = null
    private val pool = Executors.newSingleThreadExecutor { r -> Thread(r, name).apply { isDaemon = true; mine = this } }
    val looper: Looper = Looper({ pool.execute(it) }, { Thread.currentThread() === mine }, { pool.shutdown() })
    fun start() = pool.execute { Looper.own.set(looper) }
    fun quitSafely(): Boolean { looper.quitSafely(); return true }
}
