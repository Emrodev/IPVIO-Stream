package com.ipvio.stream.desktop.platform

import java.io.File
import java.time.LocalDateTime

/**
 * Log of the Windows app: `%LOCALAPPDATA%\IPVIO Stream\cache\log.txt`, one older file is kept. Addresses are shortened to the
 * host, because playlist and stream addresses carry the login.
 */
object AppLog {
    private const val MAX = 1_000_000L
    private val url = Regex("""([a-zA-Z][a-zA-Z0-9+.-]*://)(?:[^/\s@]*@)?([^/\s?#:"']+)[^\s"']*""")

    internal fun clean(s: String): String = url.replace(s) { it.groupValues[1] + it.groupValues[2] + "/…" }

    @Synchronized
    fun line(level: Char, tag: String, m: String): Int {
        val t = LocalDateTime.now().toString().take(23) + " " + level + " " + tag + ": " + clean(m)
        if (System.getProperty("ipvio.console") == "true") println(t)
        runCatching {
            val f = File(DesktopPaths.cache, "log.txt")
            if (f.length() > MAX) FileMoves.move(f, File(f.path + ".1"))
            f.appendText(t + "\n")
        }
        return t.length
    }
}
