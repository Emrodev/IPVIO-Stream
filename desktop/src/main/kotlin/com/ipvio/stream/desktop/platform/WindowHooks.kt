package com.ipvio.stream.desktop.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState
import java.awt.event.KeyEvent

/**
 * Meeting point with W3 (`desktop/window`): Main.kt asks these at the right moment. The defaults give a plain window, so the app
 * also runs without that package.
 */
object WindowHooks {
    /** First thing at the start. False = another window of the app is open and was brought to the front; this process ends. */
    var beforeStart: (args: List<String>) -> Boolean = { true }

    /** Size and place of the window, remembered from the last time. */
    var state: @Composable () -> WindowState = { rememberWindowState(size = DpSize(1280.dp, 720.dp)) }

    /** Runs inside the window around the whole app: full screen, mouse rules, hidden pointer. */
    var frame: @Composable FrameWindowScope.(content: @Composable () -> Unit) -> Unit = { it() }

    /** Sees every key first. True = used (for example F11). */
    var key: (KeyEvent) -> Boolean = { false }

    /** The window is closing; store what has to be kept. */
    var closing: () -> Unit = {}
}
