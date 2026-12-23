package androidx.activity.compose

import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalFocusManager
import kotlinx.coroutines.launch

fun ComponentActivity.setContent(content: @Composable () -> Unit) { this.content = content }

/** The Back handlers of the window; set by Main.kt. */
val LocalBackDispatcher = compositionLocalOf<OnBackPressedDispatcher?> { null }

/**
 * Runs [onBack] for Back (Esc). The newest one on screen wins. The focus manager tells a dialog apart from the window behind
 * it: every dialog has its own.
 */
@Composable
fun BackHandler(enabled: Boolean = true, onBack: () -> Unit) {
    val d = LocalBackDispatcher.current ?: return
    val layer = LocalFocusManager.current
    val now by rememberUpdatedState(onBack)
    val e = remember(d, layer) { OnBackPressedDispatcher.Entry(layer).also { it.enabled = enabled } }
    SideEffect { e.enabled = enabled; e.run = { now() } }
    DisposableEffect(d, e) { d.add(e); onDispose { d.remove(e) } }
}

class ManagedActivityResultLauncher<I, O> internal constructor(private val go: (I) -> Unit) {
    fun launch(input: I) = go(input)
}

/** Shows the file dialog of Windows and hands over the result on the UI thread. */
@Composable
fun <I, O> rememberLauncherForActivityResult(contract: ActivityResultContract<I, O>, onResult: (O) -> Unit): ManagedActivityResultLauncher<I, O> {
    val scope = rememberCoroutineScope()
    val now by rememberUpdatedState(onResult)
    return remember(contract::class) { ManagedActivityResultLauncher { i -> contract.check(); scope.launch { now(contract.run(i)) } } }
}
