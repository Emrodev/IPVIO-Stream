package com.ipvio.stream.proof

import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.awt.Rectangle
import java.awt.Robot
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

/**
 * The check of the workflow: plays every sample, asks mpv what it plays, takes pictures of the window and changes the channel.
 * A runner has no graphics card, so it says nothing about hardware decoding or a smooth picture. Exit code 0 = all passed.
 */
class SelfCheck(
    private val state: ProofState,
    private val window: ComposeWindow,
    private val windowState: WindowState,
    private val folder: File,
) {
    private val player = state.player
    private val lines = mutableListOf<String>()
    private var failed = 0

    private fun check(name: String, passed: Boolean, detail: String = "") {
        if (!passed) failed++
        log("${if (passed) "PASS" else "FAIL"}  $name${if (detail.isEmpty()) "" else "  ($detail)"}")
    }

    private fun log(line: String) {
        lines += line
        println(line)
        File(folder, "result.txt").writeText(lines.joinToString("\n") + "\n")
    }

    suspend fun run(): Int {
        folder.mkdirs()
        window.isAlwaysOnTop = true
        delay(2_000)
        runCatching { steps() }.onFailure { check("no error in the check itself", false, it.stackTraceToString()) }
        File(folder, "report.txt").writeText(withContext(Dispatchers.IO) { state.report(player.readInfoNow()) })
        log(if (failed == 0) "All checks passed" else "$failed checks failed")
        return if (failed == 0) 0 else 1
    }

    private suspend fun steps() {
        parts()
        val samples = Samples.available
        check("samples are in the program", samples.size == 7, samples.joinToString { it.label })
        for (sample in samples) playOne(sample)
        controlsAbovePicture()
        fullScreen()
        val log = File(folder, "channel-changes.txt")
        val result = withContext(Dispatchers.Default) {
            ChannelChanges(player) { log.appendText(it + "\n") }.run(state.changeList(), CHANGES, 500) { true }
        }
        check("$CHANGES channel changes", result != null && result.failed == 0, "failed ${result?.failed}")
        // A runner draws and decodes in software, so the limit is wide; the figures are in channel-changes.txt
        check("memory at rest grows less than 80 MB", result != null && result.growthMb < 80, "%.0f MB".format(java.util.Locale.ROOT, result?.growthMb))
    }

    /**
     * Parts that need a stream nobody can make with ffmpeg. mpv lists only picture and sound decoders, so this looks for the names
     * that FFmpeg registers, in the libraries of the program.
     */
    private fun parts() {
        val full = System.getProperty("proof.full") == "true"
        val libraries = File(Samples.programFiles, "mpv").listFiles().orEmpty()
        for ((name, library, registered) in listOf(
            Triple("DVB subtitles", "avcodec", "dvbsub"),
            Triple("teletext", "avcodec", "libzvbi_teletextdec"),
            Triple("closed captions", "avcodec", "cc_dec"),
            Triple("S/PDIF", "avformat", "spdif"),
            Triple("the software deinterlacer", "avfilter", "bwdif"),
        )) {
            // The byte before a name can belong to a table, so only a letter, a digit or "_" there means that it is another name
            val pattern = Regex("(?<![A-Za-z0-9_])$registered\u0000")
            val found = libraries.any { library in it.name && pattern.containsMatchIn(it.readBytes().toString(Charsets.ISO_8859_1)) }
            if (full) check("library has $name", found) else log("INFO  library has $name: $found")
        }
    }

    private suspend fun playOne(sample: Sample) {
        val error = player.openAndWait(Samples.address(sample), loop = true, subtitles = sample.subtitles, timeoutMs = 30_000)
        val time = player.millisSinceLoad()
        delay(5_000)
        val info = player.readInfoNow()
        log("INFO  ${sample.label}: first picture ${time} ms, ${info.line()}")
        state.panelVisible = false
        delay(700)
        val picture = shot("sample-${sample.path.substringBefore('/').substringBefore('.')}")
        state.panelVisible = true
        check("${sample.label}: opens", error == null, error.orEmpty())
        check("${sample.label}: position moves", (info.position?.toDoubleOrNull() ?: 0.0) > 0.5, "position ${info.position}")
        // After a failed start the last picture of the stream before stays on the screen
        check("${sample.label}: picture in the window", error == null && colours(picture) > 50, "${colours(picture)} colours")
        if (sample.interlaced) {
            check("${sample.label}: seen as interlaced", info.sourceInterlaced == "yes", "${info.sourceInterlaced}")
            check("${sample.label}: deinterlacer works", info.deinterlaceWorks, "${info.fps} pictures per second become ${info.measuredFps}")
        }
        if (sample.subtitles) {
            val selected = player.tracks.value.any { it.type == "sub" && it.selected }
            check("${sample.label}: track chosen", selected, player.tracks.value.joinToString { it.label })
            check("${sample.label}: drawn into the picture", colours(picture) > 50 && subtitleBox(picture) > 30, "${subtitleBox(picture)} % black in the place of the text box")
        }
    }

    private suspend fun controlsAbovePicture() {
        state.panelVisible = true
        delay(1_000)
        val image = shot("controls-above-picture")
        // The accent colour of the panel's active buttons must be on the screen together with the picture
        val accent = count(image) { r, g, b -> r in 0x3F..0x5F && g in 0xB3..0xD3 && b in 0xE7..0xFF }
        check("controls lie above the picture", accent > 500 && colours(image) > 50, "$accent accent pixels")
    }

    private suspend fun fullScreen() {
        val before = window.size
        windowState.placement = WindowPlacement.Fullscreen
        delay(3_000)
        shot("full-screen")
        check("full screen fills the display", window.width >= window.graphicsConfiguration.bounds.width, "${window.size}")
        windowState.placement = WindowPlacement.Floating
        delay(2_000)
        check("back to a window", window.width <= before.width + 20, "${window.size}")
    }

    private fun shot(name: String): BufferedImage {
        val place = window.contentPane.locationOnScreen
        val image = Robot().createScreenCapture(Rectangle(place.x, place.y, window.contentPane.width, window.contentPane.height))
        ImageIO.write(image, "png", File(folder, "$name.png"))
        return image
    }

    private fun colours(image: BufferedImage): Int {
        val seen = HashSet<Int>()
        for (y in 0 until image.height step 7) for (x in 0 until image.width step 7) seen += image.getRGB(x, y) and 0xF0F0F0
        return seen.size
    }

    /** The text of both subtitle samples stands in a black box; the test picture has no black there. Result in percent. */
    private fun subtitleBox(image: BufferedImage): Int {
        val scale = minOf(image.width / 1280.0, image.height / 720.0)
        val left = (image.width - 1280 * scale) / 2
        val top = (image.height - 720 * scale) / 2
        var black = 0
        var all = 0
        for (y in 636..652) for (x in 360..920) {
            val rgb = image.getRGB((left + x * scale).toInt().coerceIn(0, image.width - 1), (top + y * scale).toInt().coerceIn(0, image.height - 1))
            all++
            if ((rgb shr 16 and 0xFF) < 40 && (rgb shr 8 and 0xFF) < 40 && (rgb and 0xFF) < 40) black++
        }
        return 100 * black / all
    }

    private inline fun count(image: BufferedImage, match: (Int, Int, Int) -> Boolean): Int {
        var found = 0
        for (y in 0 until image.height) for (x in 0 until image.width) {
            val rgb = image.getRGB(x, y)
            if (match(rgb shr 16 and 0xFF, rgb shr 8 and 0xFF, rgb and 0xFF)) found++
        }
        return found
    }

    private companion object {
        /** More than the button in the program does: a slow leak shows only in a long run. */
        const val CHANGES = 200
    }
}
