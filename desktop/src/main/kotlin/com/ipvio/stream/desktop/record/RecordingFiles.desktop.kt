package com.ipvio.stream

import android.content.Context
import java.io.File

/**
 * T-486: Windows does not delete a file that is still written to. The build sends the calls of [Recorder.delete] here
 * (class RedirectCalls): a running recording is stopped and has closed its file before the files go.
 */
object RecordingFiles {
    @JvmStatic
    fun delete(recorder: Recorder, c: Context, f: Recorder.RecFile) {
        recorder.active.firstOrNull { it.file == f.file }?.let {
            recorder.stop(c, it)
            runCatching { it.thread?.join(3000) }
        }
        runCatching { f.file.delete() }
        runCatching { File(f.file.path.removeSuffix(".ts") + ".json").delete() }
    }
}
