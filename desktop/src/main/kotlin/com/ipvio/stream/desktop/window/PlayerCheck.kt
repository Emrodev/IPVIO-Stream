package com.ipvio.stream.desktop.window

import com.ipvio.stream.desktop.player.engine.MediampEngine
import java.io.File
import kotlin.system.exitProcess

/**
 * The player libraries of the installed app (T-486, W4), and its self-check for the installer workflow. With the environment variable
 * `IPVIO_CHECK_PLAYER=<file>` the app starts no window: it loads the native player libraries, writes what it found into
 * the file and ends. Exit code 0 = the player library could be started.
 */
object PlayerCheck {

    /** The installer puts the unpacked libraries next to the program. Call before the first engine. */
    fun useBundledLibraries() {
        val folder = libraryFolder() ?: return
        if (!folder.list().isNullOrEmpty()) MediampEngine.useLibraries(folder)
    }

    private fun libraryFolder(): File? = System.getProperty("compose.application.resources.dir")?.let { File(it, "mpv") }

    fun runIfAsked() {
        val report = System.getenv("IPVIO_CHECK_PLAYER")?.takeIf { it.isNotBlank() } ?: return
        var code = 1
        val lines = try {
            val engine = MediampEngine()
            val found = found(engine.property("mpv-version"), engine.property("demuxer-lavf-list").orEmpty(), libraryFolder())
            engine.close()
            code = 0
            found
        } catch (e: Throwable) {   // a missing DLL is an Error, not an Exception
            listOf("error " + e.stackTraceToString())
        }
        File(report).writeText(lines.joinToString("\n", postfix = "\n"))
        exitProcess(code)
    }

    /**
     * The parts that only the own build of the libraries has (tools/windows-native). mpv's `decoder-list` leaves out
     * subtitle decoders, so those are looked up in FFmpeg's decoder library, as W0's proof program does it.
     */
    fun found(version: String?, demuxers: String, libraries: File?): List<String> {
        val decoders = libraries?.listFiles().orEmpty().filter { "avcodec" in it.name }
            .map { it.readBytes().toString(Charsets.ISO_8859_1) }
        // As W0's SelfCheck: the byte before a name can belong to a table, only a letter, digit or "_" means another name
        fun has(registered: String): Boolean {
            val pattern = Regex("(?<![A-Za-z0-9_])$registered\u0000")
            return decoders.any { pattern.containsMatchIn(it) }
        }
        return listOf(
            "mpv " + (version ?: "unknown"),
            "dvb-subtitles " + has("dvbsub"),
            "teletext " + has("libzvbi_teletextdec"),
            "dash " + ("dash" in demuxers)
        )
    }
}
