// The download states of Media3, which the download list of the app (DownloadUi.kt) compares with (T-486).
package androidx.media3.exoplayer.offline

import com.ipvio.stream.desktop.download.DownloadStates

object Download {
    const val STATE_QUEUED = DownloadStates.QUEUED
    const val STATE_STOPPED = DownloadStates.PAUSED
    const val STATE_DOWNLOADING = DownloadStates.DOWNLOADING
    const val STATE_COMPLETED = DownloadStates.DONE
    const val STATE_FAILED = DownloadStates.FAILED
}
