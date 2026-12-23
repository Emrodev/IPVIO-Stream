package com.ipvio.stream.desktop.player

import android.content.DesktopContext
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.ipvio.stream.Diag
import com.ipvio.stream.PlayerMessage
import com.ipvio.stream.desktop.platform.WindowHooks
import com.ipvio.stream.PlayerSlot
import com.ipvio.stream.desktop.player.multi.TilePlayers
import com.ipvio.stream.desktop.player.engine.MediampEngine
import com.ipvio.stream.desktop.window.PlayerCheck
import java.io.File

/** Puts the player into the app (T-486, W2) and keeps the one mpv of the program. */
object DesktopPlayer {
    /** Folder with the unpacked mpv libraries, next to the program; null = MediaMP unpacks them from its jar. */
    fun libraryFolder(override: String?, resources: String?): File? =
        sequenceOf(override?.let(::File), resources?.let { File(it, "mpv") }).filterNotNull().firstOrNull { it.isDirectory }

    /** Writes the certificates mpv checks HTTPS against into [folder]. The installer check calls it too ([PlayerCheck]). */
    fun trust(folder: File) {
        MpvSetup.caFile = TlsTrust.write(File(folder, "player-ca.pem"))?.path
        if (MpvSetup.caFile == null) Diag.note("DesktopPlayer: no certificate list, HTTPS streams will be refused")
    }

    /**
     * One engine for the whole run: ffmpeg's log lines, the only source of the HTTP status, reach only one mpv instance of a
     * process. Null when mpv cannot be loaded.
     */
    private val lazyEngine = lazy {
        try {
            libraryFolder(System.getProperty("ipvio.mpv"), System.getProperty("compose.application.resources.dir"))
                ?.let(MediampEngine::useLibraries)
            trust(DesktopContext.filesDir)
            MediampEngine()
        } catch (e: Throwable) {
            // A missing library is an Error, not an Exception
            Diag.note("DesktopPlayer: mpv could not be started (" + e.javaClass.simpleName + ")")
            null
        }
    }
    private val engine: MediampEngine? get() = lazyEngine.value
    private val preview = PreviewSession { engine }
    private val pictures = TilePlayers {
        try {
            MediampEngine()
        } catch (e: Throwable) {
            Diag.note("DesktopPlayer: mpv could not be started (" + e.javaClass.simpleName + ")")
            null
        }
    }

    /** An mpv for one extra picture. The main one is made first, so that it keeps the HTTP status lines. */
    fun openPicture(max: Int, small: Boolean): MpvEngine? = if (engine == null) null else pictures.open(max, small)

    fun closePicture(mpv: MpvEngine) = pictures.close(mpv)

    val pictureCount: Int get() = pictures.count

    /** No preview until the result is closed: an extra picture is open. */
    fun holdPreview(): AutoCloseable = preview.hold()

    /**
     * T-508 for the recording and rewind buffer: the app's LiveTap repeats a refused request with the identifier the system
     * names in "http.agent". Android sets that itself; Windows has none, so the player's is named there too.
     */
    fun nameDeviceIdentifier() {
        if (System.getProperty("http.agent") == null) System.setProperty("http.agent", DesktopPlayback.ANDROID_UA)
    }

    /** Call once at the start of the program, after the window package: its closing step stays. */
    fun install() {
        nameDeviceIdentifier()
        PlayerSlot.screen = { req, zapList, liveAll, seriesItem, onBack ->
            val mpv = engine
            if (mpv != null) {
                DisposableEffect(Unit) {
                    preview.block(true)
                    onDispose { preview.block(false) }
                }
                DesktopPlayerScreen(req, zapList, liveAll, seriesItem, onBack, mpv)
            } else {
                BackHandler(onBack = onBack)
                Box(Modifier.fillMaxSize().background(Color.Black), Alignment.Center) { PlayerMessage("Wiedergabe nicht möglich.", big = true) }
            }
        }
        PlayerSlot.preview = { item, active, modifier, startDelayMs, onVideo ->
            DesktopPreview(preview, { engine }, item, active, modifier, startDelayMs, onVideo)
        }
        PlayerSlot.stopPreview = { preview.stopAll() }
        val before = WindowHooks.closing
        WindowHooks.closing = {
            before()
            pictures.closeAll()
            if (lazyEngine.isInitialized()) engine?.close()
        }
    }
}
