package com.ipvio.stream.desktop.platform

import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

/**
 * File moves with Android's meaning: an existing target is replaced. `java.io.File.renameTo` refuses that on Windows, and the
 * app relies on it for playlists, the TV guide and the databases. The build redirects every `File.renameTo` call of the shared
 * code to [renameTo] (class `RedirectCalls` in desktop/build.gradle.kts).
 */
object FileMoves {
    private const val TRIES = 6
    private const val WAIT_MS = 40L

    @JvmStatic
    fun renameTo(from: File, to: File): Boolean = try {
        move(from, to); true
    } catch (e: IOException) {
        false
    }

    /** Replaces [to] by [from]. On Windows a virus scanner or the search index can hold a new file for a moment, so it tries again. */
    fun move(from: File, to: File) {
        var last: IOException? = null
        repeat(TRIES) { n ->
            try {
                try {
                    Files.move(from.toPath(), to.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
                } catch (e: AtomicMoveNotSupportedException) {
                    Files.move(from.toPath(), to.toPath(), REPLACE_EXISTING)
                }
                return
            } catch (e: java.nio.file.NoSuchFileException) {
                throw e
            } catch (e: IOException) {
                last = e
                if (n < TRIES - 1) Thread.sleep(WAIT_MS * (n + 1))
            }
        }
        throw last!!
    }
}
