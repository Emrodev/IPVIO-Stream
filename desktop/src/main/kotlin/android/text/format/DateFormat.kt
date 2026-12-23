package android.text.format

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Locale

object DateFormat {
    /** The time format of the Windows region setting. */
    @Suppress("UNUSED_PARAMETER")
    @JvmStatic fun is24HourFormat(c: Context): Boolean =
        (java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT, Locale.getDefault(Locale.Category.FORMAT)) as? SimpleDateFormat)?.toPattern()?.let { 'H' in it || 'k' in it } ?: true
}
