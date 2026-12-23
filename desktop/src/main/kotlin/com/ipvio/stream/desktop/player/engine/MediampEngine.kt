package com.ipvio.stream.desktop.player.engine

import com.ipvio.stream.desktop.player.EndReason
import com.ipvio.stream.desktop.player.MpvEngine
import com.ipvio.stream.desktop.player.MpvEvent
import org.openani.mediamp.mpv.EventListener
import org.openani.mediamp.mpv.MPVEvent
import org.openani.mediamp.mpv.MPVFormat
import org.openani.mediamp.mpv.MPVHandle
import org.openani.mediamp.mpv.MPVLogHandler
import org.openani.mediamp.mpv.MPVLogMessage
import org.openani.mediamp.mpv.MpvMediampPlayer
import java.io.File
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.ReentrantLock
import javax.swing.SwingUtilities
import kotlin.coroutines.EmptyCoroutineContext

/**
 * [MpvEngine] on MediaMP 0.6.0 (T-486, W0). MediaMP creates mpv and draws its picture into Compose, see [MpvPicture].
 * MediaMP's own play, pause and state model is not used: commands go straight to mpv, and mpv's events come straight back.
 *
 * Differences from a plain mpv: `config=no`, `idle=yes`, `keep-open=no`, log level `info`. All other options are the caller's.
 *
 * Callbacks run on mpv's event thread, log lines on a thread of their own. They must return quickly and must not wait for the
 * UI thread.
 *
 * @param startOptions mpv options that must be set before mpv starts. Everything else can use [option].
 */
class MediampEngine(startOptions: Map<String, String> = emptyMap()) : MpvEngine {

    private class Observed(val id: Long) {
        val callbacks = CopyOnWriteArrayList<(String?) -> Unit>()
    }

    /** Start options that mpv did not accept. */
    val refusedOptions: List<String>

    internal val player: MpvMediampPlayer
    private val handle: MPVHandle
    private val logId: Long

    private val loadLock = Any()
    private val observed = HashMap<String, Observed>()
    private var nextObserverId = FIRST_OBSERVER_ID
    private val listeners = CopyOnWriteArrayList<(MpvEvent) -> Unit>()

    private val closed = AtomicBoolean(false)
    private val eventGate = ReentrantLock()
    private val logGate = ReentrantLock()
    private val teardownThread = CompletableFuture<Thread?>()

    init {
        val refused = mutableListOf<String>()
        player = MpvMediampPlayer(
            context = Any(),
            parentCoroutineContext = EmptyCoroutineContext,
            configureOptions = { mpv ->
                mpv.option("msg-level", "all=info")
                startOptions.forEach { (name, value) -> if (!mpv.option(name, value)) refused += name }
            },
        )
        refusedOptions = refused
        handle = player.impl as MPVHandle
        logId = MediampInternals.handleId(handle)
        // MediaMP watches 16 properties for its own state model, some of them on every picture
        handle.unobserveProperty(0L)
        handle.setEventListener(Listener())
        // MediaMP sets keep-open=always after the start. Then mpv never reports the end of a file
        handle.option("keep-open", startOptions["keep-open"] ?: "no")
        engines[logId] = this
    }

    override fun option(name: String, value: String): Boolean = whenOpen(false) { handle.option(name, value) }

    override fun load(url: String, options: Map<String, String>) {
        val accepted = whenOpen(true) {
            synchronized(loadLock) {
                MediampInternals.prepareVideoOutput(player)
                handle.command(*EngineLogic.loadCommand(url, options).toTypedArray())
            }.also {
                // Off the UI thread the window can appear between the two calls above; this look afterwards cannot miss it
                if (!SwingUtilities.isEventDispatchThread()) MediampInternals.recheckVideoOutput(player)
            }
        }
        if (!accepted) emit(MpvEvent.EndFile(EndReason.ERROR, "mpv refused the address or an option"))
    }

    override fun command(vararg args: String): Boolean = whenOpen(false) { handle.command(*args) }

    override fun property(name: String): String? = whenOpen(null) { handle.getPropertyString(name) }

    override fun setProperty(name: String, value: String): Boolean =
        whenOpen(false) { handle.setPropertyString(name, value) }

    override fun observe(name: String, onChange: (String?) -> Unit): AutoCloseable {
        val first: Boolean
        synchronized(observed) {
            val entry = observed[name]
            first = entry == null
            val target = entry ?: Observed(nextObserverId++).also { observed[name] = it }
            target.callbacks += onChange
            // mpv answers the first observer with the value of now
            if (first) whenOpen(false) { handle.observeProperty(name, MPVFormat.MPV_FORMAT_STRING, target.id) }
        }
        if (!first) dispatch(eventGate) { onChange(property(name)) }
        return AutoCloseable {
            synchronized(observed) {
                val entry = observed[name] ?: return@AutoCloseable
                if (entry.callbacks.remove(onChange) && entry.callbacks.isEmpty()) {
                    observed.remove(name)
                    whenOpen(false) { handle.unobserveProperty(entry.id) }
                }
            }
        }
    }

    override fun events(onEvent: (MpvEvent) -> Unit): AutoCloseable {
        listeners += onEvent
        return AutoCloseable { listeners -= onEvent }
    }

    /**
     * Stops the callbacks and starts freeing mpv. Freeing needs the UI thread for a moment, so it goes on after this call.
     * Before the program ends, wait for it with [awaitClosed].
     */
    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        engines.remove(logId)
        // Let a running callback finish. The limit is for a callback that waits for the thread that closes
        for (gate in listOf(eventGate, logGate)) {
            if (gate.tryLock(CALLBACK_WAIT_MS, TimeUnit.MILLISECONDS)) gate.unlock()
        }
        val closePlayer = Runnable {
            val before = teardownThreads()
            runCatching { player.close() }
            teardownThread.complete((teardownThreads() - before).firstOrNull())
        }
        if (SwingUtilities.isEventDispatchThread()) closePlayer.run() else SwingUtilities.invokeLater(closePlayer)
    }

    /** Waits until mpv is freed after [close]. False after [timeoutMs]. Never call it on the UI thread: freeing needs that thread. */
    fun awaitClosed(timeoutMs: Long): Boolean {
        check(!SwingUtilities.isEventDispatchThread()) { "awaitClosed needs the UI thread free" }
        val end = System.nanoTime() + timeoutMs * 1_000_000
        val thread = runCatching { teardownThread.get(timeoutMs, TimeUnit.MILLISECONDS) }.getOrElse { return false } ?: return true
        thread.join(((end - System.nanoTime()) / 1_000_000).coerceAtLeast(1))
        return !thread.isAlive
    }

    private fun teardownThreads(): Set<Thread> =
        Thread.getAllStackTraces().keys.filterTo(HashSet()) { it.name == TEARDOWN_THREAD }

    /** MediaMP throws when its handle is gone; a call that comes too late has no effect here. */
    private inline fun <T> whenOpen(otherwise: T, action: () -> T): T {
        if (closed.get()) return otherwise
        return try {
            action()
        } catch (e: IllegalStateException) {
            if (closed.get()) otherwise else throw e
        }
    }

    private inline fun dispatch(gate: ReentrantLock, action: () -> Unit) {
        gate.lock()
        try {
            if (!closed.get()) action()
        } finally {
            gate.unlock()
        }
    }

    private fun emit(event: MpvEvent) = dispatch(eventGate) { listeners.forEach { it(event) } }

    private fun changed(name: String, value: String?) {
        val callbacks = synchronized(observed) { observed[name]?.callbacks } ?: return
        dispatch(eventGate) { callbacks.forEach { it(value) } }
    }

    private inner class Listener : EventListener {
        override fun onPropertyChange(name: String, value: String) = changed(name, value)

        // No value: the property is not available. Read again, because a late message of MediaMP's own observers looks the same
        override fun onPropertyChange(name: String) = changed(name, property(name))

        // Only MediaMP's own observers ask for these types
        override fun onPropertyChange(name: String, value: Boolean) = Unit
        override fun onPropertyChange(name: String, value: Long) = Unit
        override fun onPropertyChange(name: String, value: Double) = Unit

        override fun onEvent(event: Int) {
            when (event) {
                MPVEvent.FILE_LOADED -> emit(MpvEvent.FileLoaded)
                MPVEvent.PLAYBACK_RESTART -> emit(MpvEvent.PlaybackRestart)
            }
        }

        override fun onStartFile(playlistEntryId: Long) = Unit

        override fun onEndFile(reason: Int, mpvError: Int, playlistEntryId: Long) {
            val end = EngineLogic.endReason(reason)
            emit(MpvEvent.EndFile(end, if (end == EndReason.ERROR) EngineLogic.errorText(mpvError) else null))
        }
    }

    private fun logged(message: MPVLogMessage) = dispatch(logGate) {
        val event = MpvEvent.Log(EngineLogic.logLevel(message.level), message.prefix, message.line)
        listeners.forEach { it(event) }
    }

    companion object {
        /** MediaMP uses 0 for its own observers. */
        private const val FIRST_OBSERVER_ID = 1000L
        private const val CALLBACK_WAIT_MS = 500L
        private const val TEARDOWN_THREAD = "mediamp-mpv-teardown"

        private val engines = ConcurrentHashMap<Long, MediampEngine>()

        init {
            // One handler for all players. Without it MediaMP prints warnings, and those can hold addresses
            MPVHandle.setLogHandler(MPVLogHandler { engines[it.instanceHandle]?.logged(it) })
        }

        /**
         * Loads mpv from [folder], which holds the unpacked native libraries. Call it once, before the first engine. Without
         * it MediaMP unpacks its jar into a new temporary folder on every start, and Windows cannot delete that folder.
         */
        fun useLibraries(folder: File) = MpvMediampPlayer.prepareLibraries(folder.absolutePath, extractRuntimeLibrary = false)
    }
}
