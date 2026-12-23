package android.content

import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection

class ClipData private constructor(private val text: CharSequence?) {
    class Item(val text: CharSequence?)
    val itemCount: Int get() = 1
    fun getItemAt(i: Int): Item = if (i == 0) Item(text) else throw IndexOutOfBoundsException("$i")
    companion object {
        @Suppress("UNUSED_PARAMETER")
        fun newPlainText(label: CharSequence?, text: CharSequence?): ClipData = ClipData(text)
    }
}

/** The clipboard of Windows, text only. */
object ClipboardManager {
    private val board get() = Toolkit.getDefaultToolkit().systemClipboard

    val primaryClip: ClipData?
        get() = runCatching { board.getData(DataFlavor.stringFlavor) as? String }.getOrNull()?.let { ClipData.newPlainText(null, it) }

    fun setPrimaryClip(c: ClipData) { c.getItemAt(0).text?.let { board.setContents(StringSelection(it.toString()), null) } }
}
