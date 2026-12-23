package com.ipvio.stream.desktop.platform

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties

/** The page and the dialogs above it, newest last. Each has its own focus; keys belong to the newest. */
internal object KeyLayers {
    class Layer(val focus: FocusManager) { var hasFocus = false }
    private val open = ArrayList<Layer>()
    val top: Layer? get() = open.lastOrNull()
    /** A dialog or a menu is open above the page. */
    val above: Boolean get() = open.size > 1
    fun add(l: Layer) { open.add(l) }
    fun remove(l: Layer) { open.remove(l) }
}

/** Marks [content] as one layer of [KeyLayers]. */
@Composable
internal fun KeyLayer(content: @Composable () -> Unit) {
    val fm = LocalFocusManager.current
    val l = remember(fm) { KeyLayers.Layer(fm) }
    DisposableEffect(l) { KeyLayers.add(l); onDispose { KeyLayers.remove(l) } }
    Box(Modifier.onFocusChanged { l.hasFocus = it.hasFocus }, propagateMinConstraints = true) { content() }
}

// The build sends the calls of the shared code to these two instead of Compose's own (class RedirectCalls in build.gradle.kts);
// parameters and order have to stay the same as in androidx.compose.ui.window.

@Composable
fun Dialog(onDismissRequest: () -> Unit, properties: DialogProperties = DialogProperties(), content: @Composable () -> Unit) =
    androidx.compose.ui.window.Dialog(onDismissRequest, properties) { KeyLayer(content) }

@Composable
fun Popup(popupPositionProvider: PopupPositionProvider, onDismissRequest: (() -> Unit)? = null, properties: PopupProperties = PopupProperties(), content: @Composable () -> Unit) =
    androidx.compose.ui.window.Popup(popupPositionProvider, onDismissRequest, properties) { KeyLayer(content) }
