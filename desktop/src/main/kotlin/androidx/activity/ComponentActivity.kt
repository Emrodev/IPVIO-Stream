package androidx.activity

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry

open class ComponentActivity : Activity(), LifecycleOwner {
    private val registry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = registry
    fun lifecycleEvent(e: Lifecycle.Event) = registry.handleLifecycleEvent(e)
    val onBackPressedDispatcher = OnBackPressedDispatcher()

    /** What [androidx.activity.compose.setContent] was given; the window in Main.kt shows it. */
    var content by mutableStateOf<(@Composable () -> Unit)?>(null)
        internal set
}

/** The newest enabled handler gets Back; without one the app closes like the last screen on Android. */
class OnBackPressedDispatcher {
    class Entry(val layer: Any?) { @Volatile var enabled = true; var run: () -> Unit = {} }
    private val stack = ArrayList<Entry>()

    /** Called when nobody wants Back. */
    var fallback: () -> Unit = {}

    @Synchronized fun add(e: Entry) { stack.add(e) }
    @Synchronized fun remove(e: Entry) { stack.remove(e) }
    /** The handler that would get Back now. */
    @Synchronized fun top(): Entry? = stack.lastOrNull { it.enabled }

    fun onBackPressed() { val e = top(); if (e != null) e.run() else fallback() }
}
