package com.ipvio.stream.desktop.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.ipvio.stream.Diag
import com.ipvio.stream.PlayerMessage
import com.ipvio.stream.desktop.platform.WindowHooks
import com.ipvio.stream.PlayerSlot
import com.ipvio.stream.desktop.player.engine.MediampEngine
import java.io.File

/** Puts the player into the app (T-486, W2) and keeps the one mpv of the program. */
object DesktopPlayer {
    /** Folder with the unpacked mpv libraries, next to the program; null = MediaMP unpacks them from its jar. */
    fun libraryFolder(override: String?, resources: String?): File? =
        sequenceOf(override?.let(::File), resources?.let { File(it, "mpv") }).filterNotNull().firstOrNull { it.isDirectory }

    /**
     * One engine for the whole run: ffmpeg's log lines, the only source of the HTTP status, reach only one mpv instance of a
     * process. Null when mpv cannot be loaded.
     */
    private val engine: MediampEngine? by lazy {
        try {
            libraryFolder(System.getProperty("ipvio.mpv"), System.getProperty("compose.application.resources.dir"))
                ?.let(MediampEngine::useLibraries)
            MediampEngine()
        } catch (e: Throwable) {
            // A missing library is an Error, not an Exception
            Diag.note("DesktopPlayer: mpv could not be started (" + e.javaClass.simpleName + ")")
            null
        }
    }

    private var started = false

    /** Call once at the start of the program, after the window package: its closing step stays. */
    fun install() {
        PlayerSlot.screen = { req, zapList, liveAll, seriesItem, onBack ->
            val mpv = engine
            if (mpv != null) {
                started = true
                DesktopPlayerScreen(req, zapList, liveAll, seriesItem, onBack, mpv)
            } else {
                BackHandler(onBack = onBack)
                Box(Modifier.fillMaxSize().background(Color.Black), Alignment.Center) { PlayerMessage("Wiedergabe nicht möglich.", big = true) }
            }
        }
        val before = WindowHooks.closing
        WindowHooks.closing = {
            before()
            if (started) engine?.close()
        }
    }
}
