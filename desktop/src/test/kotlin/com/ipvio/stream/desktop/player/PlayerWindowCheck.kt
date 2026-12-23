package com.ipvio.stream.desktop.player

import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import android.content.DesktopContext
import com.ipvio.stream.AppNav
import com.ipvio.stream.Kind
import com.ipvio.stream.PlaylistStore
import com.ipvio.stream.Profiles
import com.ipvio.stream.RemoteHub
import com.ipvio.stream.desktop.platform.AppLauncher
import com.ipvio.stream.desktop.window.DesktopWindow
import com.ipvio.stream.desktop.window.ScreenTree
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import java.awt.Frame
import java.awt.Point
import java.awt.Robot
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.awt.image.BufferedImage
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import javax.swing.SwingUtilities
import javax.imageio.ImageIO
import kotlin.concurrent.thread
import kotlin.math.abs
import kotlin.system.exitProcess

private const val DEAD_MOVIE = "/movie/check/check/2.mp4"

/**
 * The process [PlayerWindowTest] starts: the real app plays a live channel and a film from a server on this machine. Takes
 * screenshots of the window and writes, per screenshot, how much of its middle is colourful (the test streams are moving
 * test pictures in strong colours, everything the app draws there is dark or grey), how much of it changes within 1.5 s,
 * whether the second channel was asked for after one press of Page up, and what the buttons of a stuck film do. Argument: a folder with live.ts and movie.mp4.
 */
fun main(args: Array<String>) {
    val dir = File(args[0])
    val result = File(dir, "result.txt").apply { delete() }
    val asked = Asked()
    val server = serve(dir, asked)
    val base = "http://127.0.0.1:" + server.address.port
    Profiles.init(DesktopContext)
    val loaded = runBlocking { PlaylistStore.load(DesktopContext, "$base/list.m3u", save = true, ask = false) }
    check(loaded) { "playlist not loaded" }
    thread(isDaemon = true) {
        try {
            var waited = 0
            while (Frame.getFrames().none { it.isShowing } && waited++ < 200) Thread.sleep(200)
            val frame = Frame.getFrames().first { it.isShowing }
            val robot = Robot().apply { autoDelay = 40 }
            fun shot(name: String) {
                val image = robot.createScreenCapture(frame.bounds)
                ImageIO.write(image, "png", File(dir, "$name.png"))
                result.appendText("$name ${colourful(image)}\n")
            }
            fun moving(name: String) {
                val first = robot.createScreenCapture(frame.bounds)
                Thread.sleep(1500)
                result.appendText("$name ${changed(first, robot.createScreenCapture(frame.bounds))}\n")
            }
            fun key(k: Int) {
                robot.keyPress(k)
                robot.keyRelease(k)
                Thread.sleep(800)
            }
            Thread.sleep(5000)
            frame.toFront()
            frame.requestFocus()
            AppNav.openChannel = PlaylistStore.channels.first { it.kind == Kind.LIVE }.id
            Thread.sleep(10_000)
            // The control bar has hidden itself by now, the middle of the window is picture only
            shot("live")
            moving("live-moves")
            key(KeyEvent.VK_PAGE_UP)
            Thread.sleep(8000)
            shot("zapped")
            moving("zapped-moves")
            result.appendText("second-channel ${if (asked.paths.any { it.endsWith("/2.ts") }) 1 else 0}\n")
            // Back, until the picture is gone: a first press may only close what lies over it
            for (i in 1..3) {
                key(KeyEvent.VK_ESCAPE)
                Thread.sleep(1000)
                if (colourful(robot.createScreenCapture(frame.bounds)) < 20) break
            }
            shot("left")
            RemoteHub.playReq = RemoteHub.Play(PlaylistStore.channels.first { it.kind == Kind.MOVIE }.id, 0, 0)
            Thread.sleep(10_000)
            shot("movie")
            moving("movie-moves")
            stuck(frame as ComposeWindow, robot, asked, result, ::shot, ::key)
        } catch (e: Throwable) {
            e.printStackTrace()
        }
        AppLauncher.close()
    }
    com.ipvio.stream.desktop.main(emptyArray())
    Thread.sleep(60_000)
    exitProcess(0)
}

/**
 * T-489: a film the server does not have. Its buttons are used with the mouse, then with OK on the focused button, and
 * the last one (Back) leaves the player.
 */
private fun stuck(
    window: ComposeWindow, robot: Robot, asked: Asked, result: File, shot: (String) -> Unit, key: (Int) -> Unit,
) {
    for (i in 1..3) {
        if (!DesktopWindow.playerOpen()) break
        key(KeyEvent.VK_ESCAPE)
        Thread.sleep(1000)
    }
    RemoteHub.playReq = RemoteHub.Play(PlaylistStore.channels.last { it.kind == Kind.MOVIE }.id, 0, 0)
    Thread.sleep(8000)
    shot("stuck")
    var before = asked.dead.get()
    val button = find(window, "Erneut versuchen", "Try again")
    result.appendText("button ${if (button == null) 0 else 1}\n")
    if (button != null) {
        robot.mouseMove(button.x, button.y)
        Thread.sleep(300)
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK)
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK)
        Thread.sleep(6000)
    }
    result.appendText("mouse-retry ${if (asked.dead.get() > before) 1 else 0}\n")
    before = asked.dead.get()
    key(KeyEvent.VK_ENTER)
    Thread.sleep(6000)
    result.appendText("ok-retry ${if (asked.dead.get() > before) 1 else 0}\n")
    key(KeyEvent.VK_RIGHT)
    key(KeyEvent.VK_ENTER)
    Thread.sleep(2000)
    result.appendText("back-left ${if (DesktopWindow.playerOpen()) 0 else 1}\n")
}

/** The middle of the element that shows one of [texts], in screen coordinates. */
private fun find(window: ComposeWindow, vararg texts: String): Point? {
    var at: Point? = null
    SwingUtilities.invokeAndWait {
        val node = ScreenTree.topElements(window).firstOrNull { node ->
            node.config.getOrNull(SemanticsProperties.Text)?.any { it.text in texts } == true
        } ?: return@invokeAndWait
        val scale = window.graphicsConfiguration.defaultTransform.scaleX
        val corner = window.contentPane.locationOnScreen
        val centre = node.boundsInWindow.center
        at = Point(corner.x + (centre.x / scale).toInt(), corner.y + (centre.y / scale).toInt())
    }
    return at
}

/** What the server was asked for; [dead] counts the requests for the film it does not have. */
private class Asked {
    val paths: MutableSet<String> = ConcurrentHashMap.newKeySet()
    val dead = AtomicInteger()
}

/** Share of strongly coloured pixels in the middle of [image], in percent. */
private fun colourful(image: BufferedImage): Int {
    var all = 0
    var found = 0
    for (y in image.height / 4 until image.height * 3 / 4 step 4) for (x in image.width / 4 until image.width * 3 / 4 step 4) {
        val rgb = image.getRGB(x, y)
        val r = (rgb shr 16) and 0xFF
        val g = (rgb shr 8) and 0xFF
        val b = rgb and 0xFF
        all++
        if (maxOf(r, g, b) > 120 && maxOf(r, g, b) - minOf(r, g, b) > 80) found++
    }
    return if (all == 0) 0 else found * 100 / all
}

/** Share of pixels in the middle that differ between [a] and [b], in percent, rounded up. */
private fun changed(a: BufferedImage, b: BufferedImage): Int {
    var all = 0
    var found = 0
    for (y in a.height / 4 until a.height * 3 / 4 step 4) for (x in a.width / 4 until a.width * 3 / 4 step 4) {
        val one = a.getRGB(x, y)
        val two = b.getRGB(x, y)
        all++
        if (listOf(16, 8, 0).any { abs(((one shr it) and 0xFF) - ((two shr it) and 0xFF)) > 40 }) found++
    }
    return if (all == 0) 0 else (found * 100 + all - 1) / all
}

private fun serve(dir: File, asked: Asked): HttpServer {
    val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    val base = "http://127.0.0.1:" + server.address.port
    server.executor = Executors.newCachedThreadPool { Thread(it).apply { isDaemon = true } }
    server.createContext("/") { x ->
        val path = x.requestURI.path
        asked.paths.add(path)
        if (path == DEAD_MOVIE) asked.dead.incrementAndGet()
        val body = when {
            path == "/list.m3u" -> ("#EXTM3U\n#EXTINF:-1 group-title=\"News\",Check Channel 1\n$base/live/check/check/1.ts\n" +
                "#EXTINF:-1 group-title=\"News\",Check Channel 2\n$base/live/check/check/2.ts\n" +
                "#EXTINF:-1 group-title=\"Drama\",Check Movie (2011)\n$base/movie/check/check/1.mp4\n" +
                "#EXTINF:-1 group-title=\"Drama\",Dead Movie (2012)\n$base$DEAD_MOVIE\n").toByteArray()
            path.startsWith("/live/") -> File(dir, "live.ts").readBytes()
            path == DEAD_MOVIE -> null
            path.startsWith("/movie/") -> File(dir, "movie.mp4").readBytes()
            else -> null
        }
        runCatching {
            if (body == null) x.sendResponseHeaders(404, -1) else {
                val from = x.requestHeaders.getFirst("Range")?.removePrefix("bytes=")?.substringBefore('-')?.toIntOrNull() ?: 0
                x.responseHeaders.add("Accept-Ranges", "bytes")
                if (from > 0) x.responseHeaders.add("Content-Range", "bytes $from-${body.size - 1}/${body.size}")
                x.sendResponseHeaders(if (from > 0) 206 else 200, (body.size - from).toLong())
                x.responseBody.write(body, from, body.size - from)
            }
        }
        x.close()
    }
    server.start()
    return server
}
