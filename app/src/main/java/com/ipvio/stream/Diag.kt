package com.ipvio.stream

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Small error log for the diagnostics area. Deliberately stores ONLY short messages:
 * no addresses, no user names, no passwords.
 *
 * T-095: [note] and [report] are called from any thread, also from inside a composition (for example when the sidebar
 * starts the download engine). Writing the observable state there and from a background thread at the same time made
 * Compose stop the app ("Unsupported concurrent change during composition", 1.5.3). The messages are therefore kept in
 * plain fields, and the observable copies below are written only on the main thread, outside any composition.
 */
object Diag {
    var lastError by mutableStateOf<String?>(null)
        private set
    var lastErrorAt by mutableLongStateOf(0L)
        private set
    var errorCount by mutableLongStateOf(0L)
        private set

    /** The last [DiagLogic.MAX] messages with their time, oldest first (before, each message replaced the last one). */
    var history by mutableStateOf<List<Pair<Long, String>>>(emptyList())
        private set

    // Plain values, guarded by this object's lock; the source of the observable copies above
    private var log: List<Pair<Long, String>> = emptyList()
    private var err: String? = null
    private var errAt = 0L
    private var errCount = 0L
    private var posted = false
    private val main by lazy { Handler(Looper.getMainLooper()) }

    /** A neutral line for the log in Settings > Diagnostics (timings and the like): not counted as an error. */
    @Synchronized
    fun note(msg: String) {
        log = DiagLogic.append(log, System.currentTimeMillis(), msg)
        publish()
    }

    @Synchronized
    fun report(msg: String) {
        val now = System.currentTimeMillis()
        err = msg.take(160)
        errAt = now
        errCount++
        log = DiagLogic.append(log, now, msg)
        publish()
    }

    /** Copies the plain values into the observable state on the main thread (one pending copy at a time). */
    private fun publish() {
        if (posted) return
        posted = true
        main.post {
            synchronized(this) {
                posted = false
                history = log
                lastError = err
                lastErrorAt = errAt
                errorCount = errCount
            }
        }
    }
}
