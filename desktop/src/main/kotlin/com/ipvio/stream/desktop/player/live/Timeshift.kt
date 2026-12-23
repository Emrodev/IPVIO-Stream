package com.ipvio.stream.desktop.player.live

import android.content.Context
import com.ipvio.stream.LiveSettings
import com.ipvio.stream.LiveTap
import com.ipvio.stream.LiveTaps
import com.ipvio.stream.TapLogic
import java.io.File

/**
 * Pause and rewind live TV on Windows (T-486, W5b): `LiveTimeshift.kt` for mpv. The buffer is the app's own [LiveTap]
 * (Settings > Live TV: on or off, size in MB on the drive), shared with a recording, so there is one connection to the
 * provider. mpv's own cache is not used for this: it is lost on every reconnect and a recording could not share it.
 *
 * One per player; [close] when the player is left.
 */
class Timeshift(private val ctx: Context, private val recording: (url: String) -> Boolean) : AutoCloseable {
    private var tap: LiveTap? = null
    private var baseMs = 0L
    private var from: Long? = null

    /** A channel whose buffer the provider refused plays without one. */
    private var direct: String? = null
    private val clock = PlayedClock()

    /** Set when the drive has no room for a buffer; read with [takeNoSpace]. */
    private var noSpace = false

    /** The picture runs through the buffer: it can be paused for long and rewound. */
    val active: Boolean get() = tap?.closed == false

    /**
     * What mpv opens for [url], null = the address itself. Called for every load of the player: a live channel at its live
     * picture, or at the place chosen with [seekBy]; anything else gives the buffer up.
     */
    @Synchronized
    fun address(url: String, live: Boolean): String? {
        if (url != direct) direct = null
        LiveSettings.init(ctx)
        if (!live || direct != null || !TimeshiftRules.wanted(LiveSettings.timeshift, TapLogic.tappable(url), recording(url))) {
            stop()
            return null
        }
        var buffer = tap
        if (buffer != null && (buffer.url != url || buffer.closed)) {
            stop()
            buffer = null
        }
        if (buffer?.failure != null) {
            // For example a rejected login: the player asks the provider itself and can say what the answer was
            direct = url
            stop()
            return null
        }
        if (buffer == null) {
            cleanAtExit(ctx.cacheDir)
            buffer = LiveTaps.open(ctx, url)
            if (buffer == null) {
                noSpace = true
                return null
            }
            tap = buffer
            from = null
        }
        val at = from ?: liveByte(buffer)
        from = null
        baseMs = buffer.index.msAt(at)
        clock.reset()
        return TimeshiftRelay.addressFor(buffer.id, at)
    }

    /** The player got no data any more and opens the channel again: the provider connection is built anew. */
    @Synchronized
    fun kick() {
        tap?.takeIf { it.failure == null }?.kick()
    }

    /** Moves by [deltaMs] (negative = back). True = the player has to open the channel again. */
    @Synchronized
    fun seekBy(deltaMs: Long): Boolean {
        val buffer = tap?.takeIf { !it.closed } ?: return false
        val target = TimeshiftRules.target(positionMs(), deltaMs, buffer.oldestMs(), buffer.nowMs())
        from = if (target == null) liveByte(buffer) else buffer.index.byteAt(target)
        return true
    }

    /** To the live picture. True = the player has to open the channel again. */
    @Synchronized
    fun goLive(): Boolean {
        val buffer = tap?.takeIf { !it.closed } ?: return false
        from = liveByte(buffer)
        return true
    }

    /** mpv's position in the running picture, told on every tick of the screen. */
    fun sample(positionMs: Long) = clock.sample(positionMs)

    private fun positionMs(): Long = baseMs + clock.playedMs

    /** Distance to the live picture. */
    fun behindMs(): Long = tap?.let { (it.nowMs() - positionMs()).coerceAtLeast(0) } ?: 0L

    fun takeNoSpace(): Boolean = noSpace.also { noSpace = false }

    /** Gives the buffer up; a running recording keeps it. */
    @Synchronized
    fun stop() {
        val buffer = tap ?: return
        tap = null
        from = null
        buffer.release()
    }

    override fun close() = stop()

    private fun liveByte(buffer: LiveTap): Long =
        if (buffer.index.size() == 0) buffer.start else buffer.index.byteAt(TimeshiftRules.liveMs(buffer.oldestMs(), buffer.nowMs()))

    private companion object {
        @Volatile private var hooked = false

        /** A buffer deletes its folder on a thread that the end of the program may cut off: what is left goes then. */
        fun cleanAtExit(cache: File) {
            if (hooked) return
            hooked = true
            Runtime.getRuntime().addShutdownHook(Thread {
                LiveTaps.all().forEach { it.close() }
                val folder = File(cache, "livetap")
                var tries = 0
                // On Windows a file that is still being written cannot be deleted at once
                while (folder.exists() && !folder.deleteRecursively() && tries++ < 20) Thread.sleep(100)
            })
        }
    }
}
