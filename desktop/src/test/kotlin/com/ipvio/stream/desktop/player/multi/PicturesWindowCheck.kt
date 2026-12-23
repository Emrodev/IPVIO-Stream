package com.ipvio.stream.desktop.player.multi

import android.content.DesktopContext
import com.ipvio.stream.AppNav
import com.ipvio.stream.DualPrefs
import com.ipvio.stream.Kind
import com.ipvio.stream.desktop.player.PlayerForPhone
import com.ipvio.stream.desktop.player.PlayerController
import com.ipvio.stream.Panel
import com.ipvio.stream.LiveSettings
import com.ipvio.stream.PlaylistStore
import com.ipvio.stream.Profiles
import com.ipvio.stream.RemoteHub
import com.ipvio.stream.desktop.player.DesktopPlayer
import com.ipvio.stream.desktop.platform.AppLauncher
import java.awt.Frame
import java.awt.Robot
import java.awt.event.KeyEvent
import java.awt.image.BufferedImage
import java.io.File
import java.net.InetSocketAddress
import com.sun.net.httpserver.HttpServer
import java.util.concurrent.Executors
import javax.imageio.ImageIO
import kotlin.concurrent.thread
import kotlin.system.exitProcess
import kotlinx.coroutines.runBlocking

/**
 * The process [PicturesWindowTest] starts: the real app shows the multi view, then a live channel with rewind and a
 * second picture, from an endless channel on this machine. Writes what it saw, one "name number" per line, to result.txt.
 * Argument: a folder with live.ts.
 */
fun main(args: Array<String>) {
    val dir = File(args[0])
    val result = File(dir, "result.txt").apply { delete() }
    val server = serveEndless(File(dir, "live.ts"))
    val base = "http://127.0.0.1:" + server.address.port
    Profiles.init(DesktopContext)
    check(runBlocking { PlaylistStore.load(DesktopContext, "$base/list.m3u", save = true, ask = false) }) { "playlist not loaded" }
    LiveSettings.init(DesktopContext)
    LiveSettings.setTimeshift(DesktopContext, true)
    DualPrefs.init(DesktopContext)
    DualPrefs.set(DesktopContext, split = 1)
    thread(isDaemon = true) {
        try {
            var waited = 0
            while (Frame.getFrames().none { it.isShowing } && waited++ < 200) Thread.sleep(200)
            Window(dir, result, Frame.getFrames().first { it.isShowing }).run()
        } catch (e: Throwable) {
            e.printStackTrace()
        }
        AppLauncher.close()
    }
    com.ipvio.stream.desktop.main(emptyArray())
    Thread.sleep(60_000)
    exitProcess(0)
}

private class Window(private val dir: File, private val result: File, private val frame: Frame) {
    private val robot = Robot().apply { autoDelay = 40 }

    private fun note(name: String, value: Int) = result.appendText("$name $value\n")

    private fun key(code: Int, times: Int = 1) = repeat(times) {
        robot.keyPress(code)
        robot.keyRelease(code)
        Thread.sleep(400)
    }

    private fun capture(): BufferedImage = robot.createScreenCapture(frame.bounds)

    private fun shot(name: String): BufferedImage = capture().also { ImageIO.write(it, "png", File(dir, "$name.png")) }

    /** Colour and movement of the left and the right half of the window, so that each of two pictures is seen on its own. */
    private fun halves(name: String) {
        val first = shot(name)
        Thread.sleep(1_500)
        val later = capture()
        for ((side, from) in listOf("left" to 0.1, "right" to 0.6)) {
            note("$name-$side", colourful(first, from, from + 0.3))
            note("$name-$side-moves", changed(first, later, from, from + 0.3))
        }
    }

    private fun waitFor(seconds: Int, done: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + seconds * 1_000L
        while (System.currentTimeMillis() < end) {
            if (done()) return true
            Thread.sleep(200)
        }
        return done()
    }

    private fun tapFiles(): Int = File(System.getProperty("ipvio.home")).walkTopDown()
        .count { it.isFile && it.invariantSeparatorsPath.contains("/livetap/") }

    fun run() {
        Thread.sleep(4_000)
        frame.toFront()
        frame.requestFocus()
        multiView()
        live()
    }

    private fun multiView() {
        // Into the menu, down to Live TV
        key(KeyEvent.VK_LEFT, 4)
        key(KeyEvent.VK_DOWN)
        key(KeyEvent.VK_ENTER)
        Thread.sleep(2_500)
        // The category column has the focus, on its first row: Home, TV guide, Search channels, Multi view
        key(KeyEvent.VK_DOWN, 3)
        shot("live-tab")
        key(KeyEvent.VK_ENTER)
        Thread.sleep(8_000)
        note("multi-pictures", DesktopPlayer.pictureCount)
        halves("multi")
        key(KeyEvent.VK_ESCAPE)
        Thread.sleep(2_500)
        note("multi-left-pictures", DesktopPlayer.pictureCount)
        shot("multi-left")
    }

    /** The running player, as the phone remote sees it. */
    private fun player(): PlayerController? = (RemoteHub.player as? PlayerForPhone)?.c

    private fun live() {
        val channels = PlaylistStore.channels.filter { it.kind == Kind.LIVE }
        AppNav.openChannel = channels.first().id
        check(waitFor(20) { player()?.shiftable == true }) { "no player with rewind" }
        // Some seconds in the buffer, and the control bar has hidden itself
        Thread.sleep(12_000)
        val c = player()!!
        halves("single")
        note("tap-files", tapFiles())
        rewind(c)
        second(c, channels[1].id)
    }

    private fun rewind(c: PlayerController) {
        key(KeyEvent.VK_SPACE)
        Thread.sleep(1_500)
        note("paused", if (c.paused) 1 else 0)
        halves("paused")
        Thread.sleep(3_000)
        key(KeyEvent.VK_SPACE)
        Thread.sleep(2_000)
        note("resumed-behind", c.behindSec.toInt())
        halves("resumed")
        // The control bar: the focus starts on "back", "Back to live" is four keys to the right
        if (!c.controls) key(KeyEvent.VK_ENTER)
        key(KeyEvent.VK_ENTER)
        Thread.sleep(1_500)
        note("back-behind", c.behindSec.toInt())
        shot("rewound")
        if (!c.controls) key(KeyEvent.VK_ENTER)
        key(KeyEvent.VK_RIGHT, 4)
        shot("to-live")
        key(KeyEvent.VK_ENTER)
        Thread.sleep(4_000)
        note("live-behind", c.behindSec.toInt())
        halves("live-again")
    }

    private fun second(c: PlayerController, other: String) {
        // Back to the first key of the bar, then to its last one, the settings
        c.controls = false
        c.closeAllPanels()
        Thread.sleep(800)
        key(KeyEvent.VK_ENTER)
        key(KeyEvent.VK_RIGHT, 8)
        key(KeyEvent.VK_ENTER)
        // Settings: audio, audio delay, picture format, extra picture
        key(KeyEvent.VK_DOWN, 3)
        shot("menu")
        key(KeyEvent.VK_ENTER)
        Thread.sleep(1_000)
        key(KeyEvent.VK_DOWN)
        shot("pick")
        key(KeyEvent.VK_ENTER)
        Thread.sleep(8_000)
        note("dual-is-second", if (c.dual.second?.id == other) 1 else 0)
        note("dual-pictures", DesktopPlayer.pictureCount)
        halves("dual")
        // Its own menu (sound, layout, swap, off), reached over the row "extra picture" that was chosen before
        c.openPanel(Panel.MENU)
        Thread.sleep(800)
        key(KeyEvent.VK_ENTER)
        key(KeyEvent.VK_DOWN, 3)
        shot("second-menu")
        key(KeyEvent.VK_ENTER)
        Thread.sleep(2_000)
        note("off-pictures", DesktopPlayer.pictureCount)
        repeat(2) { if (c.panel != Panel.NONE) key(KeyEvent.VK_ESCAPE) }
        Thread.sleep(2_000)
        halves("off")
        // Leaving the player with a second picture open
        c.dual.second = PlaylistStore.channels.first { it.id == other }
        check(waitFor(10) { DesktopPlayer.pictureCount == 1 }) { "no second picture" }
        Thread.sleep(3_000)
        var presses = 0
        while (player() != null && presses++ < 4) {
            key(KeyEvent.VK_ESCAPE)
            Thread.sleep(800)
        }
        note("left-player", if (player() == null) 1 else 0)
        note("left-pictures", DesktopPlayer.pictureCount)
        // The program ends while a channel plays through the buffer
        AppNav.openChannel = other
        check(waitFor(20) { player()?.shiftable == true }) { "no player the second time" }
        Thread.sleep(5_000)
        note("end-tap-files", tapFiles())
    }
}

/** Share of strongly coloured pixels between the shares [from] and [to] of the width, in percent. */
private fun colourful(image: BufferedImage, from: Double, to: Double): Int {
    var all = 0
    var found = 0
    for (y in image.height * 3 / 10 until image.height * 6 / 10 step 4)
        for (x in (image.width * from).toInt() until (image.width * to).toInt() step 4) {
            val rgb = image.getRGB(x, y)
            val r = (rgb shr 16) and 0xFF
            val g = (rgb shr 8) and 0xFF
            val b = rgb and 0xFF
            all++
            if (maxOf(r, g, b) > 120 && maxOf(r, g, b) - minOf(r, g, b) > 80) found++
        }
    return if (all == 0) 0 else found * 100 / all
}

/** Share of pixels in that part which differ between [a] and [b], in percent, rounded up. */
private fun changed(a: BufferedImage, b: BufferedImage, from: Double, to: Double): Int {
    var all = 0
    var found = 0
    for (y in a.height * 3 / 10 until a.height * 6 / 10 step 4)
        for (x in (a.width * from).toInt() until (a.width * to).toInt() step 4) {
            val one = a.getRGB(x, y)
            val two = b.getRGB(x, y)
            all++
            if (listOf(16, 8, 0).any { kotlin.math.abs(((one shr it) and 0xFF) - ((two shr it) and 0xFF)) > 40 }) found++
        }
    return if (all == 0) 0 else (found * 100 + all - 1) / all
}

/** Two channels that never end and are sent at the speed they play, with the short burst at the start a provider sends. */
private fun serveEndless(file: File): HttpServer {
    val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    val base = "http://127.0.0.1:" + server.address.port
    val show = file.readBytes()
    val perSecond = show.size / 240
    server.executor = Executors.newCachedThreadPool { Thread(it).apply { isDaemon = true } }
    server.createContext("/") { x ->
        val path = x.requestURI.path
        runCatching {
            when {
                path == "/list.m3u" -> {
                    val body = ("#EXTM3U\n#EXTINF:-1 group-title=\"News\",Check Channel 1\n$base/live/check/check/1.ts\n" +
                        "#EXTINF:-1 group-title=\"News\",Check Channel 2\n$base/live/check/check/2.ts\n").toByteArray()
                    x.sendResponseHeaders(200, body.size.toLong())
                    x.responseBody.write(body)
                }
                path.startsWith("/live/") -> {
                    x.sendResponseHeaders(200, 0)
                    var sent = minOf(show.size, perSecond * 3)
                    x.responseBody.write(show, 0, sent)
                    while (sent < show.size) {
                        Thread.sleep(100)
                        val n = minOf(perSecond / 10, show.size - sent)
                        x.responseBody.write(show, sent, n)
                        x.responseBody.flush()
                        sent += n
                    }
                }
                else -> x.sendResponseHeaders(404, -1)
            }
        }
        x.close()
    }
    server.start()
    return server
}
