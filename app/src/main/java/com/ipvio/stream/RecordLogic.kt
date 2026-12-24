package com.ipvio.stream

import java.io.InterruptedIOException
import java.io.OutputStream
import java.io.RandomAccessFile

/**
 * T-575: the copying of a recording from the live buffer ([LiveTap]) into its file, and the rules around it. Pure logic (no Android),
 * covered by RecordLogicTest.
 */
object RecordLogic {
    /** What the copy needs to know about its recording ([Recorder.Rec]); other threads change it while the copy runs. */
    interface State {
        val running: Boolean
        val endAtMs: Long
        var bytes: Long
    }

    /** S7-01: without data the copy looks this often whether the recording is over. */
    const val READ_WAIT_MS = 500L

    /** Copies from byte [from] of [tap] to [out] until the recording is over. null = ended as planned, otherwise the reason. */
    fun copy(tap: LiveTap, from: Long, out: OutputStream, rec: State, now: () -> Long = System::currentTimeMillis): String? {
        val at = longArrayOf(from)
        val raf = arrayOfNulls<RandomAccessFile>(1)
        val idx = longArrayOf(-1)
        val buf = ByteArray(64 * 1024)
        try {
            while (rec.running && now() < rec.endAtMs) {
                val n = try { tap.read(at, buf, 0, buf.size, raf, idx, READ_WAIT_MS) } catch (e: InterruptedIOException) { break }
                if (n < 0) return tap.failure ?: "Verbindung beendet"
                if (n == 0) continue
                out.write(buf, 0, n)
                rec.bytes += n
            }
            return null
        } finally {
            runCatching { raf[0]?.close() }
        }
    }
}
