package android.graphics

import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import java.io.OutputStream

/** A picture in memory: the same Skia picture that Compose draws. */
class Bitmap internal constructor(internal val image: ImageBitmap) {
    enum class Config { ARGB_8888, RGB_565, HARDWARE }
    enum class CompressFormat { JPEG, PNG }

    val width: Int get() = image.width
    val height: Int get() = image.height
    val allocationByteCount: Int get() = image.asSkiaBitmap().computeByteSize()

    /** The graphics card gets the picture when it is drawn first, so the "hardware" copy is the picture itself. */
    @Suppress("UNUSED_PARAMETER") fun copy(c: Config, mutable: Boolean): Bitmap? = this
    fun prepareToDraw() = image.prepareToDraw()
    /** The garbage collector frees the memory; a copy may still show the same picture. */
    fun recycle() = Unit

    fun compress(f: CompressFormat, quality: Int, out: OutputStream): Boolean {
        val d = Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(if (f == CompressFormat.PNG) EncodedImageFormat.PNG else EncodedImageFormat.JPEG, quality) ?: return false
        out.write(d.bytes)
        return true
    }
}
