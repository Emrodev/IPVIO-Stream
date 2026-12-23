package com.ipvio.stream.desktop.platform

import android.content.ActivityNotFoundException
import android.content.Intent
import android.util.Log
import java.awt.Desktop
import java.net.URI

/** Opens web addresses, restarts and closes the app. */
object AppLauncher {
    @Volatile var closing = false
        private set
    /** Set by Main.kt: closes the window in an orderly way. */
    var onClose: () -> Unit = {}
    /** Set by Main.kt: brings the window to the front and hands the intent to the activity. */
    var onFront: (Intent) -> Unit = {}

    const val EXTRA_ARG = "--extra="
    const val AFTER_ARG = "--after="

    fun start(i: Intent) {
        val target = i.component
        when {
            target == com.ipvio.stream.RestartActivity::class.java -> restart(texts(i.getParcelableExtra<Intent>("next")))
            target == com.ipvio.stream.MainActivity::class.java -> toFront(i)
            i.action == Intent.ACTION_VIEW && i.type == null && i.data?.scheme?.lowercase() in setOf("http", "https") -> browse(i.data.toString())
            else -> throw ActivityNotFoundException("nothing on this computer opens it")
        }
    }

    private fun browse(url: String) {
        val d = if (Desktop.isDesktopSupported()) Desktop.getDesktop() else null
        if (d == null || !d.isSupported(Desktop.Action.BROWSE)) throw ActivityNotFoundException("no browser")
        val u = try { URI(url) } catch (e: java.net.URISyntaxException) { throw ActivityNotFoundException("bad address") }
        try { d.browse(u) } catch (e: java.io.IOException) { throw ActivityNotFoundException("no browser") }
    }

    fun toFront(i: Intent) = onFront(i)

    private fun texts(i: Intent?): Map<String, String> =
        i?.extras?.let { b -> b.keySet().mapNotNull { k -> (b.get(k) as? String)?.let { k to it } }.toMap() } ?: emptyMap()

    /** Starts a second process that waits for the end of this one, then closes. Without a start command the app only closes. */
    fun restart(extras: Map<String, String>) {
        val cmd = command()
        if (cmd != null) {
            val args = listOf(AFTER_ARG + ProcessHandle.current().pid()) + extras.map { (k, v) -> "$EXTRA_ARG$k=$v" }
            runCatching { ProcessBuilder(cmd + args).inheritIO().start() }.onFailure { Log.w("App", "restart failed: " + it.javaClass.simpleName) }
        }
        close()
    }

    /** The installed `.exe` tells its own path; in development it is the Java command with the same class path. */
    private fun command(): List<String>? {
        System.getProperty("jpackage.app-path")?.let { return listOf(it) }
        val exe = ProcessHandle.current().info().command()
        if (!exe.isPresent) return null
        val jvm = java.lang.management.ManagementFactory.getRuntimeMXBean().inputArguments
        return listOf(exe.get()) + jvm + listOf("-cp", System.getProperty("java.class.path"), "com.ipvio.stream.desktop.MainKt")
    }

    fun close() { if (!closing) { closing = true; onClose() } }

    /** Waits (at most [ms]) until the app that asked for the restart has ended: both would write the same files. */
    fun waitForOld(args: List<String>, ms: Long = 15_000) {
        val pid = args.firstOrNull { it.startsWith(AFTER_ARG) }?.removePrefix(AFTER_ARG)?.toLongOrNull() ?: return
        ProcessHandle.of(pid).ifPresent { runCatching { it.onExit().get(ms, java.util.concurrent.TimeUnit.MILLISECONDS) } }
    }

    fun intentOf(args: List<String>): Intent = Intent().also { i ->
        for (a in args) if (a.startsWith(EXTRA_ARG)) a.removePrefix(EXTRA_ARG).let { if ('=' in it) i.putExtra(it.substringBefore('='), it.substringAfter('=')) }
    }
}
