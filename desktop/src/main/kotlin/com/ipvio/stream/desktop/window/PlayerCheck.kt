package com.ipvio.stream.desktop.window

import com.ipvio.stream.BuildConfig
import com.ipvio.stream.desktop.player.DesktopPlayer
import com.ipvio.stream.desktop.player.EndReason
import com.ipvio.stream.desktop.player.MpvEvent
import com.ipvio.stream.desktop.player.MpvSetup
import com.ipvio.stream.desktop.player.engine.MediampEngine
import java.io.File
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * The player libraries of the installed app (T-486, W4), and its self-check for the installer workflow. With the environment variable
 * `IPVIO_CHECK_PLAYER=<file>` the app starts no window: it loads the native player libraries, writes what it found into
 * the file and ends. Exit code 0 = the player library could be started.
 */
object PlayerCheck {
    private const val TLS_WAIT_MS = 30_000L

    /** Where the installer puts the unpacked libraries; the player looks in the same place ([DesktopPlayer]). */
    private fun libraryFolder(): File? =
        DesktopPlayer.libraryFolder(null, System.getProperty("compose.application.resources.dir"))

    fun runIfAsked() {
        val report = System.getenv("IPVIO_CHECK_PLAYER")?.takeIf { it.isNotBlank() } ?: return
        var code = 1
        val lines = try {
            libraryFolder()?.let(MediampEngine::useLibraries)
            val engine = MediampEngine()
            val found = found(engine.property("mpv-version"), engine.property("demuxer-lavf-list").orEmpty(), libraryFolder())
            val tls = checkTls(engine, File(report).absoluteFile.parentFile)
            engine.close()
            code = 0
            found + tls
        } catch (e: Throwable) {   // a missing DLL is an Error, not an Exception
            listOf("error " + e.stackTraceToString())
        }
        File(report).writeText(lines.joinToString("\n", postfix = "\n"))
        exitProcess(code)
    }

    /**
     * With `IPVIO_CHECK_TLS="<trusted address> <untrusted address>"`: opens both the way the player does ([MpvSetup],
     * the same certificate list) and says what mpv did with them.
     */
    private fun checkTls(engine: MediampEngine, folder: File): List<String> {
        val addresses = System.getenv("IPVIO_CHECK_TLS")?.split(' ')?.filter { it.isNotBlank() } ?: return emptyList()
        if (addresses.size != 2) return listOf("tls-error two addresses expected")
        DesktopPlayer.trust(folder)
        val events = LinkedBlockingQueue<MpvEvent>()
        val log = ConcurrentLinkedQueue<String>()
        val listening = engine.events { e -> if (e is MpvEvent.Log) log.add(e.prefix + ": " + e.text.trim()) else events.add(e) }
        MpvSetup.configure(engine)
        engine.option("ao", "null")   // a runner has no sound card
        fun open(address: String): String {
            engine.command("stop")
            Thread.sleep(500)
            events.clear()
            MpvSetup.open(engine, MpvSetup.request(address, emptyList(), BuildConfig.VERSION_NAME))
            val end = System.nanoTime() + TLS_WAIT_MS * 1_000_000
            while (true) {
                val event = events.poll(end - System.nanoTime(), TimeUnit.NANOSECONDS) ?: return "no-answer"
                return result(event) ?: continue
            }
        }
        var trusted = open(addresses[0])
        if (trusted != "loaded") trusted = open(addresses[0])   // one more try for a hiccup
        val untrusted = open(addresses[1])
        listening.close()
        val lines = listOf("tls-trusted $trusted", "tls-untrusted $untrusted")
        // Only the check's own addresses on this machine are in these lines
        return if (lines == listOf("tls-trusted loaded", "tls-untrusted refused")) lines else lines + log.toList().takeLast(40)
    }

    /** What an event says about an opened address; null = nothing yet. */
    fun result(event: MpvEvent): String? = when {
        event == MpvEvent.FileLoaded -> "loaded"
        event is MpvEvent.EndFile && event.reason == EndReason.ERROR -> "refused"
        else -> null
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
