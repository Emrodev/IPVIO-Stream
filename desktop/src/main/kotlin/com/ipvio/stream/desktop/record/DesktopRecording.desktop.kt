package com.ipvio.stream

import android.content.Context
import com.ipvio.stream.desktop.platform.DesktopPaths
import com.sun.jna.platform.win32.Kernel32
import com.sun.jna.platform.win32.WinBase
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * T-486: recording of live TV on Windows. The recording itself is the app's [Recorder] and [LiveTap], unchanged; this is
 * what PlayerScreen does around them, for the Windows player screen.
 */
object DesktopRecording {
    /** [message] is a German key to show over the picture; [reload] = open the running channel again. */
    class Outcome(val message: String, val reload: Boolean)

    /** Only continuous streams over HTTP can be recorded, not playlists (HLS) or files. */
    fun canRecord(url: String): Boolean = TapLogic.tappable(url)

    fun isRecording(channelId: String): Boolean = Recorder.isRecording(channelId)

    /** The notice after switching to another channel while one records, null when nothing else records. */
    fun otherRunningNotice(channelId: String): String? =
        if (Recorder.active.any { it.running && it.channelId != channelId })
            "Aufnahme läuft weiter – dafür braucht dein Anbieter 2 gleichzeitige Verbindungen" else null

    /**
     * The record button: stops the recording of [channel] or starts one. [url] is the address the player plays now,
     * [show] the running programme (the recording ends with it), null = until stopped.
     */
    fun toggle(c: Context, channel: Item, url: String, show: EpgEntry?): Outcome {
        if (Recorder.isRecording(channel.id)) {
            Recorder.stopFor(c, channel.id)
            return Outcome("Aufnahme beendet", reload = true)
        }
        LiveSettings.init(c)
        Recorder.attach(c)
        val tap = if (canRecord(url)) LiveTaps.open(c, url) else null
        // The recording holds the buffer on its own; the hold of this call ends here
        val started = try { tap?.let { Recorder.start(c, channel, show, it) } } finally { tap?.release() }
        if (started != null) keepAwake()
        return if (started != null) Outcome("Aufnahme gestartet", reload = true) else Outcome("Zu wenig freier Speicher", reload = false)
    }

    /** A recording that broke off because the drive ran full. Android ends it silently; here the player says why. */
    fun endedForSpace(r: Recorder.Rec): Boolean = !r.running && r.error != null && (r.file.parentFile?.usableSpace ?: 0L) < LOW_SPACE

    /** The app starts a recording only with at least this much free. */
    private const val LOW_SPACE = 300L * 1024 * 1024

    /** The buffer address when [url] is being recorded, so the player shares that connection. */
    fun relayFor(url: String): String? {
        val rec = Recorder.active.firstOrNull { it.running && it.tap.url == url && !it.tap.closed && it.tap.failure == null } ?: return null
        return TapRelay.addressFor(rec.tap.id)
    }

    private val awake = AtomicBoolean(false)

    /** Windows must not go to sleep while a recording runs (the screen may). The wish belongs to the thread that states it. */
    private fun keepAwake() {
        if (!DesktopPaths.isWindows || !awake.compareAndSet(false, true)) return
        thread(isDaemon = true, name = "record-awake") {
            runCatching {
                Kernel32.INSTANCE.SetThreadExecutionState(WinBase.ES_CONTINUOUS or WinBase.ES_SYSTEM_REQUIRED)
                while (Recorder.active.any { it.running }) Thread.sleep(5000)
                Kernel32.INSTANCE.SetThreadExecutionState(WinBase.ES_CONTINUOUS)
            }
            awake.set(false)
        }
    }
}
