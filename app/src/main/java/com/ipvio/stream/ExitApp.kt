package com.ipvio.stream

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/** Closes the app: the second Back on Home and the "Exit app" button of the settings (T-767). */
internal fun closeApp(ctx: Context) {
    generateSequence(ctx) { (it as? ContextWrapper)?.baseContext }.filterIsInstance<Activity>().firstOrNull()?.finishAffinity()
}
