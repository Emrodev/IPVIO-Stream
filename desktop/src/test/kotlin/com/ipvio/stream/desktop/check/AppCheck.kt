package com.ipvio.stream.desktop.check

import android.content.DesktopContext
import com.ipvio.stream.AppNav
import com.ipvio.stream.ContentFocus
import com.ipvio.stream.Diag
import com.ipvio.stream.Kind
import com.ipvio.stream.MenuLogic
import com.ipvio.stream.PlaylistStore
import com.ipvio.stream.Profiles
import com.ipvio.stream.StalkerLogic
import com.ipvio.stream.desktop.platform.AppLauncher
import com.ipvio.stream.desktop.platform.FilePreferences
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import java.awt.Frame
import java.awt.Robot
import java.awt.event.KeyEvent
import java.io.File
import java.util.concurrent.TimeUnit
import javax.imageio.ImageIO
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/**
 * Check of the whole app in a real window (`./gradlew :desktop:appCheck`), without a real provider. Every step is a process of
 * its own, so "still there after a restart" is a real restart. Screenshots and the result go to `build/app-check`.
 *
 * 1. For M3U, Xtream and Stalker: load the playlist from [FakeProvider], load it again over the first copy, end.
 * 2. Provider switched off: start the app; the same titles have to be there.
 * 3. Start the app and open Home, Live TV, Movies, Series and Settings with arrow keys, Enter and Esc.
 */
fun main(args: Array<String>) {
    if (args.isEmpty()) exitProcess(parent())
    val ok = try { child(args[0], args[1], File(args[2])) } catch (e: Throwable) { e.printStackTrace(); false }
    FilePreferences.flush()
    exitProcess(if (ok) 0 else 1)
}

private fun parent(): Int {
    val out = File(System.getProperty("check.out")).apply { deleteRecursively(); mkdirs() }
    val results = ArrayList<Pair<String, Boolean>>()
    FakeProvider().use { p ->
        val (h, u, w) = p.xtreamLogin
        val lists = listOf("m3u" to p.m3u, "xtream" to PlaylistStore.xtreamUrl(h, u, w)!!, "stalker" to StalkerLogic.source(p.base + "/c/", p.mac)!!.encode())
        fun step(name: String, home: String, mode: String, arg: String = "-") { results += name to run(name, File(out, home), out, mode, arg) }
        step("first start", "empty", "first")
        for ((n, url) in lists) {
            p.online = true
            step("$n: load", n, "load", url)
            p.online = false
            step("$n: after a restart, provider off", n, "again")
        }
        p.online = true
        step("sections by keys", "m3u", "sections")
    }
    val text = results.joinToString("\n") { (n, ok) -> (if (ok) "ok      " else "FAILED  ") + n }
    println("\n$text"); File(out, "result.txt").writeText(text + "\n")
    return if (results.all { it.second }) 0 else 1
}

private fun run(name: String, home: File, out: File, mode: String, arg: String): Boolean {
    println("--- $name")
    val java = ProcessHandle.current().info().command().get()
    val log = File(out, name.replace(Regex("[^A-Za-z0-9]+"), "-") + ".log")
    val p = ProcessBuilder(java, "-Dipvio.home=${home.path}", "-Dipvio.console=true", "-cp", System.getProperty("java.class.path"),
        "com.ipvio.stream.desktop.check.AppCheckKt", mode, arg, out.path).redirectErrorStream(true).redirectOutput(log).start()
    val done = p.waitFor(150, TimeUnit.SECONDS)
    if (!done) { p.descendants().forEach { it.destroyForcibly() }; p.destroyForcibly(); println("no end after 150 s") }
    log.readLines().filter { it.startsWith("CHECK") }.forEach(::println)
    return done && p.exitValue() == 0
}

private fun say(s: String) = println("CHECK $s")

private fun child(mode: String, arg: String, out: File): Boolean = when (mode) {
    "load" -> load(arg)
    "first" -> app(out) { shot("first-start"); PlaylistStore.channels.isEmpty() }
    "again" -> app(out) { waitFor(40) { counts() == WANTED }; say("titles " + counts()); counts() == WANTED }
    else -> app(out) { waitFor(40) { counts() == WANTED }; sections(this) }
}

private val WANTED = Triple(FakeProvider.LIVE, FakeProvider.MOVIES, FakeProvider.SERIES)
private fun counts() = PlaylistStore.channels.let { l -> Triple(l.count { it.kind == Kind.LIVE }, l.count { it.kind == Kind.MOVIE }, l.count { it.kind == Kind.SERIES }) }

private fun load(url: String): Boolean = runBlocking {
    val c = DesktopContext
    Profiles.init(c)
    // Twice: the second time replaces files that exist and may be open, which Windows treats differently from Android
    (1..2).all { n ->
        val ok = withTimeoutOrNull(60_000) { PlaylistStore.load(c, url, save = true, ask = false) } == true
        say("load $n: $ok, titles ${counts()}" + (PlaylistStore.error?.let { ", $it" } ?: ""))
        // The app's own notes tell why (they reach the list on the main thread)
        if (!ok) { Thread.sleep(500); Diag.history.takeLast(12).forEach { say("  " + it.second) } }
        ok && counts() == WANTED
    }
}

private fun waitFor(seconds: Int, f: () -> Boolean): Boolean {
    val end = System.currentTimeMillis() + seconds * 1000L
    while (System.currentTimeMillis() < end) { if (f()) return true; Thread.sleep(200) }
    return f()
}

private class Window(val out: File, val frame: Frame) {
    val robot = Robot().apply { autoDelay = 40 }
    fun key(vararg codes: Int) { for (k in codes) { robot.keyPress(k); robot.keyRelease(k); Thread.sleep(350) } }
    fun shot(name: String) { Thread.sleep(700); ImageIO.write(robot.createScreenCapture(frame.bounds), "png", File(out, "$name.png")) }
}

/** Starts the real app in this process, runs [f] next to it and closes the app like a click on the X. */
private fun app(out: File, f: Window.() -> Boolean): Boolean {
    var ok = false
    thread(name = "check") {
        try {
            check(waitFor(40) { Frame.getFrames().any { it.isShowing } }) { "no window" }
            val w = Window(out, Frame.getFrames().first { it.isShowing })
            Thread.sleep(4000)
            w.frame.toFront(); w.frame.requestFocus()
            say("window ${w.frame.width}x${w.frame.height}, focused ${w.frame.isFocused}")
            ok = w.f()
        } catch (e: Throwable) { e.printStackTrace(); say("failed: $e") }
        result = ok
        AppLauncher.close()
    }
    // main ends the process itself; its exit code is replaced by the result of the check
    Runtime.getRuntime().addShutdownHook(Thread { Runtime.getRuntime().halt(if (result) 0 else 1) })
    com.ipvio.stream.desktop.main(emptyArray())
    Thread.sleep(Long.MAX_VALUE)
    return ok
}
@Volatile private var result = false

/** Menu entries that are shown from the start, top to bottom, down to Settings. */
private val MENU = listOf(MenuLogic.HOME, 3, 1, MenuLogic.SERIES, MenuLogic.SPORT, MenuLogic.FAVS, MenuLogic.MYLIST, MenuLogic.VERLAUF, MenuLogic.DOWNLOADS, MenuLogic.SETTINGS)

private fun sections(w: Window): Boolean {
    var from = MenuLogic.HOME
    val byMenu = listOf("live-tv" to 3, "movies" to 1, "series" to MenuLogic.SERIES, "settings" to MenuLogic.SETTINGS).map { (name, tab) ->
        // Left into the menu, where the open area has the focus, then down to the wanted one
        repeat(4) { w.key(KeyEvent.VK_LEFT) }
        repeat(MENU.indexOf(tab) - MENU.indexOf(from)) { w.key(KeyEvent.VK_DOWN) }
        AppNav.focusTab = -1
        ContentFocus.tab = -1
        w.key(KeyEvent.VK_ENTER)
        // The menu notes its entry in focusTab until the page has taken the focus; the pages with content note themselves
        val ok = waitFor(5) { AppNav.focusTab == tab || ContentFocus.tab == tab }
        from = tab
        Thread.sleep(2000)
        w.shot("section-$name")
        say("$name: " + (if (ok) "open" else "not open, content ${ContentFocus.tab}"))
        ok
    }.all { it }
    // Back: first into the menu, then to the start page
    ContentFocus.tab = -1
    var presses = 0
    while (presses < 4 && ContentFocus.tab != MenuLogic.HOME) { w.key(KeyEvent.VK_ESCAPE); presses++; Thread.sleep(700) }
    val home = ContentFocus.tab == MenuLogic.HOME
    w.shot("section-home")
    say("home by Esc: " + (if (home) "open after $presses" else "not open, content ${ContentFocus.tab}"))
    return byMenu && home
}
