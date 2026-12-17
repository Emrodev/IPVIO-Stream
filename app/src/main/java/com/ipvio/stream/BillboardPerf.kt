package com.ipvio.stream

import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * T-292: measurement switch for the billboard drawing (rules in [BillboardPerfLogic]). Debug and bench builds only; in a release
 * build [mask] stays 0 and nothing is read or stored. Read the bits where the new way is chosen: `if (!BbSwitch.off(BillboardPerfLogic.NO_BAKE))`.
 */
object BbSwitch {
    private val allowed = BillboardPerfLogic.allowed(BuildConfig.DEBUG, BuildConfig.BUILD_TYPE)

    /** Current mask (a state, so the screens follow a change made with a new start intent). */
    var mask by mutableIntStateOf(0)
        private set

    /** true when [bit] is set, i.e. the new way behind it is switched off (OWN_LAYER: switched on). */
    fun off(bit: Int): Boolean = BillboardPerfLogic.has(mask, bit)

    /** `am start ... --ei bb_mask <n>` (or `--es`): sets the mask; an intent without the extra changes nothing. */
    fun fromIntent(intent: Intent?) {
        if (!allowed) return
        val v = intent?.extras?.get(BillboardPerfLogic.EXTRA) ?: return
        set(BillboardPerfLogic.parse(v.toString()))
    }

    /** `setprop debug.ipvio.bb <n>`: read once at the start, in the background; an extra of the start intent wins. */
    fun fromProperty(activity: android.app.Activity, intentHadExtra: Boolean) {
        if (!allowed || intentHadExtra) return
        Thread({
            val text = runCatching {
                val p = ProcessBuilder("getprop", BillboardPerfLogic.PROP).redirectErrorStream(true).start()
                p.inputStream.bufferedReader().use { it.readLine() }
            }.getOrNull()
            if (!text.isNullOrBlank()) activity.runOnUiThread { set(BillboardPerfLogic.parse(text)) }
        }, "bb-prop").start()
    }

    /** T-296: called after the mask changed (the activity puts the window background back or takes it off). */
    var onChange: (() -> Unit)? = null

    private fun set(m: Int) {
        if (m == mask) return
        mask = m
        Diag.note(BillboardPerfLogic.describe(m))
        // T-320a: the device script checks this line to see that the mask reached the app (test builds only: [set] is not reached otherwise)
        android.util.Log.i("IPVIO-AUTO", "BBMASK $m")
        onChange?.invoke()
    }

    /** One line in the log with the active mask (next to the `Frames:` lines), written at every start of the activity. */
    fun logMask() { if (allowed) Diag.note(BillboardPerfLogic.describe(mask)) }
}

/**
 * Perfetto section around [block] (`android.os.Trace`, no new dependency). Only for code that does not suspend: begin and end
 * must be on the same thread.
 */
inline fun <T> bbTrace(name: String, block: () -> T): T {
    android.os.Trace.beginSection(name)
    try { return block() } finally { android.os.Trace.endSection() }
}
