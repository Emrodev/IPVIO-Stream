package com.ipvio.stream.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

/** Start of the Windows app (T-486). For now an empty window; the app UI follows with the compatibility layer. */
fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "IPVIO Stream") {}
}
