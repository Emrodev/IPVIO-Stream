package android.provider

import android.content.Context

/** Names of Android's settings pages; opening one throws `ActivityNotFoundException`, which the shared code already handles. */
object Settings {
    const val ACTION_MANAGE_OVERLAY_PERMISSION = "android.settings.action.MANAGE_OVERLAY_PERMISSION"
    const val ACTION_APPLICATION_DETAILS_SETTINGS = "android.settings.APPLICATION_DETAILS_SETTINGS"
    const val ACTION_SETTINGS = "android.settings.SETTINGS"
    /** Windows lets an app bring its own window to the front. */
    @Suppress("UNUSED_PARAMETER") fun canDrawOverlays(c: Context): Boolean = true
}
