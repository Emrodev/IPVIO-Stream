package androidx.activity.result.contract

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import com.ipvio.stream.desktop.platform.FileDialogs

abstract class ActivityResultContract<I, O> {
    /** Throws ActivityNotFoundException when Windows has nothing for it, before anything is shown. */
    internal open fun check() = Unit
    internal abstract suspend fun run(input: I): O
}

object ActivityResultContracts {
    class OpenDocument : ActivityResultContract<Array<String>, Uri?>() {
        override suspend fun run(input: Array<String>): Uri? = FileDialogs.open()?.let { Uri.fromFile(it) }
    }

    @Suppress("UNUSED_PARAMETER")
    class CreateDocument(mimeType: String) : ActivityResultContract<String, Uri?>() {
        override suspend fun run(input: String): Uri? = FileDialogs.save(input)?.let { Uri.fromFile(it) }
    }

    /** Voice input and the VPN question of Android. Neither exists here and the buttons for them are hidden. */
    class StartActivityForResult : ActivityResultContract<Intent, androidx.activity.result.ActivityResult>() {
        override fun check() = throw ActivityNotFoundException("not on the desktop")
        override suspend fun run(input: Intent) = throw ActivityNotFoundException("not on the desktop")
    }
}
