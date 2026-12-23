package com.ipvio.stream.desktop.window

import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Properties

/**
 * Keeps [WindowMemory] in a small file of this PC (not part of the app's settings, so it never travels with a backup).
 * The file is written to a temporary file first and then renamed, so a power cut cannot leave half a file.
 */
class WindowStore(private val file: File) {

    fun load(): WindowMemory {
        if (!file.isFile) return WindowMemory()
        return runCatching {
            val p = Properties()
            file.inputStream().use { p.load(it) }
            decode(p)
        }.getOrDefault(WindowMemory())
    }

    /** False when the file could not be written; the app goes on with the values in memory. */
    fun save(memory: WindowMemory): Boolean = runCatching {
        val dir = file.absoluteFile.parentFile
        Files.createDirectories(dir.toPath())
        val tmp = File(dir, file.name + ".tmp")
        tmp.outputStream().use { encode(memory).store(it, null) }
        try {
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }.isSuccess

    private fun encode(m: WindowMemory): Properties = Properties().apply {
        setProperty(FULL_SCREEN, m.fullScreen.toString())
        setProperty(MAXIMIZED, m.maximized.toString())
        m.bounds?.let { setProperty(BOUNDS, "${it.x},${it.y},${it.width},${it.height}") }
    }

    private fun decode(p: Properties): WindowMemory {
        val v = p.getProperty(BOUNDS)?.split(',')?.map { it.trim().toIntOrNull() }
        val bounds = if (v != null && v.size == 4 && v.none { it == null }) WindowBounds(v[0]!!, v[1]!!, v[2]!!, v[3]!!) else null
        return WindowMemory(
            fullScreen = p.getProperty(FULL_SCREEN) != "false",
            maximized = p.getProperty(MAXIMIZED) == "true",
            bounds = bounds,
        )
    }

    private companion object {
        const val FULL_SCREEN = "full_screen"
        const val MAXIMIZED = "maximized"
        const val BOUNDS = "bounds"
    }
}
