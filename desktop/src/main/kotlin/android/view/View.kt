package android.view

import android.graphics.drawable.Drawable
import com.ipvio.stream.desktop.platform.AppWindowSize

/** Key codes and events in Android's terms. The events come from [com.ipvio.stream.desktop.platform.KeyTracker] or the phone remote. */
class KeyEvent(
    val downTime: Long, val eventTime: Long, val action: Int, val keyCode: Int, val repeatCount: Int,
    val metaState: Int = 0, val deviceId: Int = 0, val scanCode: Int = 0, val flags: Int = 0, val source: Int = 0
) {
    val isLongPress: Boolean get() = repeatCount == 1

    companion object {
        const val ACTION_DOWN = 0
        const val ACTION_UP = 1
        const val KEYCODE_UNKNOWN = 0
        const val KEYCODE_BACK = 4
        const val KEYCODE_0 = 7
        const val KEYCODE_9 = 16
        const val KEYCODE_DPAD_UP = 19
        const val KEYCODE_DPAD_DOWN = 20
        const val KEYCODE_DPAD_LEFT = 21
        const val KEYCODE_DPAD_RIGHT = 22
        const val KEYCODE_DPAD_CENTER = 23
        const val KEYCODE_SPACE = 62
        const val KEYCODE_ENTER = 66
        const val KEYCODE_DEL = 67
        const val KEYCODE_MENU = 82
        const val KEYCODE_MEDIA_PLAY_PAUSE = 85
        const val KEYCODE_PAGE_UP = 92
        const val KEYCODE_PAGE_DOWN = 93
        const val KEYCODE_ESCAPE = 111
        const val KEYCODE_NUMPAD_0 = 144
        const val KEYCODE_NUMPAD_9 = 153
        const val KEYCODE_NUMPAD_ENTER = 160
        const val KEYCODE_CHANNEL_UP = 166
        const val KEYCODE_CHANNEL_DOWN = 167
        const val KEYCODE_PROG_RED = 183
        const val KEYCODE_PROG_GREEN = 184
        const val KEYCODE_PROG_YELLOW = 185
        const val KEYCODE_PROG_BLUE = 186
    }
}

object KeyCharacterMap { const val VIRTUAL_KEYBOARD = -1 }
object InputDevice { const val SOURCE_KEYBOARD = 0x101; const val SOURCE_DPAD = 0x201 }

interface ViewParent

/** The picture area of the app window: only its size is real. */
open class View : ViewParent {
    val width: Int get() = AppWindowSize.widthPx
    val height: Int get() = AppWindowSize.heightPx
    val rootView: View get() = this
    open val parent: ViewParent? get() = null
    var background: Drawable? = null
    val viewTreeObserver = ViewTreeObserver()
    fun post(r: Runnable): Boolean = android.os.Handler(android.os.Looper.getMainLooper()).post(r)
}

/** Main.kt calls [drawn] for every picture of the window. */
class ViewTreeObserver {
    fun interface OnDrawListener { fun onDraw() }
    private val l = java.util.concurrent.CopyOnWriteArraySet<OnDrawListener>()
    fun addOnDrawListener(x: OnDrawListener) { l.add(x) }
    fun removeOnDrawListener(x: OnDrawListener) { l.remove(x) }
    fun drawn() = l.forEach { it.onDraw() }
}

/** Android measures every picture; Compose on the desktop does not hand out such numbers, so the listener never hears any. */
class FrameMetrics private constructor() {
    @Suppress("UNUSED_PARAMETER") fun getMetric(id: Int): Long = -1L
    companion object { const val TOTAL_DURATION = 8 }
}

class Window {
    fun interface OnFrameMetricsAvailableListener { fun onFrameMetricsAvailable(w: Window, m: FrameMetrics, dropped: Int) }
    @Suppress("UNUSED_PARAMETER") fun addOnFrameMetricsAvailableListener(l: OnFrameMetricsAvailableListener, h: android.os.Handler) = Unit
    @Suppress("UNUSED_PARAMETER") fun removeOnFrameMetricsAvailableListener(l: OnFrameMetricsAvailableListener) = Unit

    val decorView = View()
    var attributes = WindowManager.LayoutParams()
        set(v) { field = v; changed() }

    /** Called with the flags after every change; the screen saver blocker listens. */
    @Volatile var onFlags: ((Int) -> Unit)? = null
    private fun changed() { onFlags?.invoke(attributes.flags) }

    fun addFlags(f: Int) { attributes.flags = attributes.flags or f; changed() }
    fun clearFlags(f: Int) { attributes.flags = attributes.flags and f.inv(); changed() }

    /** Dialogs draw their own dark layer on the desktop, there is no system one. */
    @Suppress("UNUSED_PARAMETER") fun setDimAmount(v: Float) = Unit
    @Suppress("UNUSED_PARAMETER") fun setBackgroundDrawable(d: Drawable?) = Unit
    @Suppress("UNUSED_PARAMETER") fun setSoftInputMode(mode: Int) = Unit

    /** Sends a key to the window as if it came from the keyboard. False when nothing used it. */
    fun superDispatchKeyEvent(e: KeyEvent): Boolean = com.ipvio.stream.desktop.platform.KeyTracker.send(e)
}

class WindowManager private constructor() {
    class LayoutParams {
        @JvmField var flags = 0
        @JvmField var softInputMode = 0
        @JvmField var layoutInDisplayCutoutMode = 0
        companion object {
            const val FLAG_KEEP_SCREEN_ON = 0x80
            const val SOFT_INPUT_ADJUST_RESIZE = 0x10
            const val SOFT_INPUT_ADJUST_PAN = 0x20
            const val SOFT_INPUT_ADJUST_NOTHING = 0x30
            const val SOFT_INPUT_STATE_ALWAYS_HIDDEN = 3
            const val LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES = 1
        }
    }
    val defaultDisplay: Display get() = Display()
    companion object { val system = WindowManager() }
}

/** The screen the window is on. */
class Display {
    class Mode(val physicalWidth: Int, val physicalHeight: Int, val refreshRate: Float)
    val mode: Mode get() = com.ipvio.stream.desktop.platform.Screens.current()
    val supportedModes: Array<Mode> get() = arrayOf(mode)
}

/** One call per picture at the speed of the screen, on the UI thread. */
class Choreographer private constructor() {
    fun interface FrameCallback { fun doFrame(frameTimeNanos: Long) }
    fun postFrameCallback(c: FrameCallback) {
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ c.doFrame(System.nanoTime()) }, 16)
    }
    companion object { private val one = Choreographer(); @JvmStatic fun getInstance(): Choreographer = one }
}
