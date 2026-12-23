package com.ipvio.stream.desktop.window

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsNode

/**
 * What is on screen, read from Compose's semantics (what a screen reader gets). This is how mouse and keyboard reach the
 * elements of the shared screens without a change there. Compose marks the access as meant for tools: check it on every
 * update of Compose Multiplatform. UI thread only.
 */
internal object ScreenTree {
    /** All elements under [at], outermost first; dialogs and menus (the newest owner) win over the page behind them. */
    fun pathAt(window: ComposeWindow, at: Offset): List<SemanticsNode> {
        fun walk(node: SemanticsNode): List<SemanticsNode>? {
            for (child in node.children.asReversed()) walk(child)?.let { return listOf(node) + it }
            return if (node.boundsInWindow.contains(at)) listOf(node) else null
        }
        for (root in roots(window).asReversed()) {
            val path = walk(root)
            // A layer of which only the bare root lies under the pointer is not the one that is meant
            if (path != null && path.size > 1) return path
        }
        return emptyList()
    }

    /** The elements of the newest layer (the open dialog, else the page); merged, so a button carries its text. */
    fun topElements(window: ComposeWindow): List<SemanticsNode> {
        val out = ArrayList<SemanticsNode>()
        fun walk(node: SemanticsNode) {
            out.add(node)
            node.children.forEach(::walk)
        }
        roots(window, merged = true).lastOrNull()?.let(::walk)
        return out
    }

    @OptIn(ExperimentalComposeUiApi::class, androidx.compose.runtime.tooling.ComposeToolingApi::class)
    private fun roots(window: ComposeWindow, merged: Boolean = false): List<SemanticsNode> =
        window.semanticsOwners.map { if (merged) it.rootSemanticsNode else it.unmergedRootSemanticsNode }
}
