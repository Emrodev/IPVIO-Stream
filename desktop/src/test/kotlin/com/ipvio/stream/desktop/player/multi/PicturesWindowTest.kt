package com.ipvio.stream.desktop.player.multi

import java.io.File
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Multi view, second picture and rewind with the app, mpv and a window. Windows only (the picture needs Direct3D); there
 * a missing ffmpeg fails the test, so that it cannot pass without having run. Takes about two minutes.
 * Screenshots and the app's log stay in the folder ipvio-pictures-window of the temporary files.
 */
class PicturesWindowTest {
    @Test
    fun multiViewSecondPictureAndRewindInTheAppWindow() {
        assumeTrue("Windows only", System.getProperty("os.name").startsWith("Windows"))
        val dir = File(System.getProperty("java.io.tmpdir"), "ipvio-pictures-window").apply {
            deleteRecursively()
            mkdirs()
        }
        make(File(dir, "live.ts"), 240)
        val java = File(System.getProperty("java.home"), "bin/java").path
        val log = File(dir, "run.log")
        val home = File(dir, "home")
        val process = ProcessBuilder(
            java, "-Dipvio.home=${home.path}", "-Dipvio.console=true", "com.ipvio.stream.desktop.player.multi.PicturesWindowCheckKt", dir.path,
        ).apply { environment()["CLASSPATH"] = System.getProperty("java.class.path") }.redirectErrorStream(true).redirectOutput(log).start()
        if (!process.waitFor(240, TimeUnit.SECONDS)) {
            process.descendants().forEach { it.destroyForcibly() }
            process.destroyForcibly()
        }
        val seen = File(dir, "result.txt").takeIf { it.isFile }?.readLines().orEmpty()
            .associate { it.substringBefore(' ') to it.substringAfter(' ').toInt() }
        val tail = log.takeIf { it.isFile }?.readLines().orEmpty().takeLast(40).joinToString("\n")
        println("seen: $seen")
        fun expect(what: String, name: String, ok: (Int) -> Boolean) =
            assertTrue("$what ($name): $seen\n$tail", seen[name]?.let(ok) == true)
        fun picture(what: String, name: String) {
            expect("$what: no picture", name) { it >= 20 }
            expect("$what: picture stands still", "$name-moves") { it >= 1 }
        }

        expect("multi view: not two players", "multi-pictures") { it == 2 }
        picture("multi view, first tile", "multi-left")
        picture("multi view, second tile", "multi-right")
        expect("multi view left a player behind", "multi-left-pictures") { it == 0 }

        picture("live channel", "single-left")
        expect("no buffer file while rewind is on", "tap-files") { it >= 1 }
        expect("Space did not pause", "paused") { it == 1 }
        expect("paused picture moves", "paused-left-moves") { it == 0 }
        expect("paused picture moves", "paused-right-moves") { it == 0 }
        expect("paused picture is gone", "paused-left") { it >= 20 }
        picture("after the pause", "resumed-left")
        expect("not behind live after the pause", "resumed-behind") { it >= 3 }
        val resumed = seen["resumed-behind"] ?: 0
        expect("back did not go back", "back-behind") { it >= resumed + 3 }
        expect("not live again", "live-behind") { it <= 3 }
        picture("live again", "live-again-left")

        expect("the picked channel is not the second picture", "dual-is-second") { it == 1 }
        expect("second picture has no player", "dual-pictures") { it == 1 }
        picture("main picture beside the second", "dual-left")
        picture("second picture", "dual-right")
        expect("off left a player behind", "off-pictures") { it == 0 }
        picture("after off", "off-left")
        picture("after off", "off-right")
        expect("the player did not close", "left-player") { it == 1 }
        expect("leaving left a player behind", "left-pictures") { it == 0 }
        expect("no buffer file before the program ends", "end-tap-files") { it >= 1 }
        val left = home.walkTopDown().filter { it.isFile && it.invariantSeparatorsPath.contains("/livetap/") }.toList()
        assertTrue("buffer files after the program ended: ${left.size}\n$tail", left.isEmpty())
    }

    private fun make(file: File, seconds: Int) {
        val command = listOf(
            "ffmpeg", "-hide_banner", "-loglevel", "error", "-y",
            "-f", "lavfi", "-i", "testsrc2=size=480x270:rate=25:duration=$seconds",
            "-f", "lavfi", "-i", "sine=frequency=440:duration=$seconds",
            "-c:v", "libx264", "-preset", "ultrafast", "-g", "25", "-pix_fmt", "yuv420p", "-c:a", "aac", "-f", "mpegts", file.path,
        )
        val done = runCatching { ProcessBuilder(command).inheritIO().start().waitFor(120, TimeUnit.SECONDS) }
        assertTrue("ffmpeg is missing", done.getOrDefault(false) && file.length() > 0)
    }
}
