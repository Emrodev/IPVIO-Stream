// The two Media3 names RemoteHub.kt of the app uses, so that file is compiled unchanged (T-486). Nothing else of Media3
// exists in the Windows app.
package androidx.media3.common

/** The running player: the Windows player implements [com.ipvio.stream.RemotePlayer]. */
typealias Player = com.ipvio.stream.RemotePlayer

object C {
    const val TIME_UNSET = Long.MIN_VALUE + 1
}
