package com.ipvio.stream.desktop.window

import com.ipvio.stream.desktop.player.engine.MediampEngine
import java.io.File
import kotlin.system.exitProcess

/**
 * Self-check of the installed app, used by the installer workflow (T-486, W4). With the environment variable
 * `IPVIO_CHECK_PLAYER=<file>` the app starts no window: it loads the native player libraries, writes what it found into
 * the file and ends. Exit code 0 = the player library could be started.
 */
object PlayerCheck {

    fun runIfAsked() {
        val report = System.getenv("IPVIO_CHECK_PLAYER")?.takeIf { it.isNotBlank() } ?: return
        var code = 1
        val lines = try {
            val engine = MediampEngine()
            val found = found(
                engine.property("mpv-version"), engine.property("decoder-list").orEmpty(),
                engine.property("demuxer-lavf-list").orEmpty()
            )
            engine.close()
            code = 0
            found
        } catch (e: Throwable) {   // a missing DLL is an Error, not an Exception
            listOf("error " + e.stackTraceToString())
        }
        File(report).writeText(lines.joinToString("\n", postfix = "\n"))
        exitProcess(code)
    }

    /** The parts that only the own build of the libraries has (tools/windows-native), the same marks its proof uses. */
    fun found(version: String?, decoders: String, demuxers: String): List<String> = listOf(
        "mpv " + (version ?: "unknown"),
        "dvb-subtitles " + ("dvbsub" in decoders),
        "teletext " + ("libzvbi" in decoders),
        "dash " + ("dash" in demuxers)
    )
}
