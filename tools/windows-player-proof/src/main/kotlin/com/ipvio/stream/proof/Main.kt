package com.ipvio.stream.proof

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.ipvio.stream.desktop.player.engine.MediampEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.system.exitProcess

/** `--check <folder>` runs the automatic check of the workflow, see [SelfCheck]. */
fun main(args: Array<String>) {
    val checkFolder = args.indexOf("--check").takeIf { it >= 0 }?.let { File(args[it + 1]) }
    val libraries = File(Samples.programFiles, "mpv")
    if (libraries.isDirectory) MediampEngine.useLibraries(libraries)

    var exitCode = 0
    application(exitProcessOnExit = false) {
        val player = remember { ProofPlayer() }
        val state = remember { ProofState(player) }
        val scope = rememberCoroutineScope()
        val windowState = rememberWindowState(width = 1280.dp, height = 760.dp)
        var closing by remember { mutableStateOf(false) }

        fun close() {
            if (closing) return
            closing = true
            scope.launch {
                val freed = withContext(Dispatchers.IO) { player.closeAndWait() }
                if (!freed) exitCode = 3
                exitApplication()
            }
        }

        fun toggleFullScreen() {
            windowState.placement =
                if (windowState.placement == WindowPlacement.Fullscreen) WindowPlacement.Floating else WindowPlacement.Fullscreen
        }

        Window(
            onCloseRequest = ::close,
            state = windowState,
            title = "IPVIO Stream - player proof",
            onPreviewKeyEvent = { event ->
                when {
                    event.type != KeyEventType.KeyDown -> false
                    event.key == Key.F11 -> true.also { toggleFullScreen() }
                    event.key == Key.Escape && windowState.placement == WindowPlacement.Fullscreen -> true.also { toggleFullScreen() }
                    else -> false
                }
            },
        ) {
            ProofScreen(state, window, ::toggleFullScreen)
            if (checkFolder != null) {
                LaunchedEffect(Unit) {
                    exitCode = SelfCheck(state, window, windowState, checkFolder).run()
                    close()
                }
            }
        }
    }
    // mpv is freed here. Threads of libraries must not keep the process alive
    exitProcess(exitCode)
}
