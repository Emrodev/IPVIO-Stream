package com.ipvio.stream.desktop.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

/** The file dialogs of Windows. Null = cancelled. */
object FileDialogs {
    suspend fun open(): File? = ask(FileDialog.LOAD, null)
    suspend fun save(name: String): File? = ask(FileDialog.SAVE, name)

    private suspend fun ask(mode: Int, name: String?): File? = withContext(Dispatchers.Main) {
        val d = FileDialog(Frame.getFrames().firstOrNull { it.isVisible }, "IPVIO Stream", mode)
        if (name != null) d.file = name
        d.isVisible = true   // waits, while the UI thread keeps drawing
        d.file?.let { File(d.directory, it) }
    }
}
