package com.ipvio.stream.desktop.player

import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * A picture really arrives in the app's window: live channel and film, with the app, mpv and a window. Windows only (the
 * picture needs Direct3D), with ffmpeg; elsewhere skipped. Takes about a minute and a half. Screenshots and the app's log stay in
 * the folder ipvio-player-window of the temporary files.
 */
class PlayerWindowTest {
    @Test
    fun liveAndFilmShowTheirPictureInTheAppWindow() {
        assumeTrue("Windows only", System.getProperty("os.name").startsWith("Windows"))
        val dir = File(System.getProperty("java.io.tmpdir"), "ipvio-player-window").apply {
            deleteRecursively()
            mkdirs()
        }
        make(File(dir, "live.ts"), 40, "-f", "mpegts")
        make(File(dir, "movie.mp4"), 60, "-movflags", "+faststart")
        val java = File(System.getProperty("java.home"), "bin/java").path
        val log = File(dir, "run.log")
        val process = ProcessBuilder(
            java, "-Dipvio.home=${File(dir, "home").path}", "-Dipvio.console=true", "com.ipvio.stream.desktop.player.PlayerWindowCheckKt", dir.path,
        ).apply { environment()["CLASSPATH"] = System.getProperty("java.class.path") }.redirectErrorStream(true).redirectOutput(log).start()
        if (!process.waitFor(150, TimeUnit.SECONDS)) {
            process.descendants().forEach { it.destroyForcibly() }
            process.destroyForcibly()
        }
        val seen = File(dir, "result.txt").takeIf { it.isFile }?.readLines().orEmpty()
            .associate { it.substringBefore(' ') to it.substringAfter(' ').toInt() }
        val tail = log.takeIf { it.isFile }?.readLines().orEmpty().takeLast(40).joinToString("\n")
        assertTrue("live picture missing: $seen\n$tail", (seen["live"] ?: 0) >= 20)
        assertTrue("film picture missing: $seen\n$tail", (seen["movie"] ?: 0) >= 20)
        assertTrue("live picture stands still: $seen\n$tail", (seen["live-moves"] ?: 0) >= 1)
        assertTrue("Page up did not change the channel: $seen\n$tail", seen["second-channel"] == 1)
        assertTrue("no picture after the channel change: $seen\n$tail", (seen["zapped"] ?: 0) >= 20 && (seen["zapped-moves"] ?: 0) >= 1)
        assertTrue("film picture stands still: $seen\n$tail", (seen["movie-moves"] ?: 0) >= 1)
        assertTrue("still a picture after leaving the player: $seen", (seen["left"] ?: 100) < 20)
        assertTrue("a film that is not there offers no button: $seen\n$tail", seen["button"] == 1)
        assertTrue("the mouse did not press Try again: $seen\n$tail", seen["mouse-retry"] == 1)
        assertTrue("OK did not press the focused button: $seen\n$tail", seen["ok-retry"] == 1)
        assertTrue("Back button did not leave the player: $seen\n$tail", seen["back-left"] == 1)
    }

    private fun make(file: File, seconds: Int, vararg container: String) {
        val command = listOf(
            "ffmpeg", "-hide_banner", "-loglevel", "error", "-y",
            "-f", "lavfi", "-i", "testsrc2=size=640x360:rate=25:duration=$seconds",
            "-f", "lavfi", "-i", "sine=frequency=440:duration=$seconds",
            "-c:v", "libx264", "-preset", "ultrafast", "-g", "25", "-pix_fmt", "yuv420p", "-c:a", "aac",
        ) + container + file.path
        val done = runCatching { ProcessBuilder(command).inheritIO().start().waitFor(120, TimeUnit.SECONDS) }
        assumeTrue("ffmpeg is missing", done.getOrDefault(false) && file.length() > 0)
    }
}
