package android.content

import android.net.Uri
import java.io.File
import java.io.InputStream
import java.io.OutputStream

/** Reads and writes the files the user picked in the file dialog (`file:` addresses). */
object ContentResolver {
    fun openInputStream(uri: Uri): InputStream? = file(uri).inputStream()
    @Suppress("UNUSED_PARAMETER")
    fun openOutputStream(uri: Uri, mode: String = "w"): OutputStream? = file(uri).outputStream()
    private fun file(uri: Uri): File {
        require(uri.scheme == "file") { "only files" }
        return uri.toFile()
    }
}
