package com.ipvio.stream.desktop.window

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.ipvio.stream.LONG_OK_MS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing

/** Mouse of the Windows app: watches the pointer over the whole window and follows [MouseRules]. */
@Composable
internal fun PointerGlue(window: ComposeWindow, activity: () -> ComponentActivity?, content: @Composable () -> Unit) {
    val scope = rememberCoroutineScope()
    val mouse = remember(window) { Mouse(window, scope) }
    Box(
        Modifier.pointerInput(window) {
            awaitPointerEventScope {
                // Initial pass: before the element under the pointer, so a used wheel or button does not act twice
                while (true) mouse.on(awaitPointerEvent(PointerEventPass.Initial))
            }
        },
        propagateMinConstraints = true,
    ) { content() }
}

private class Mouse(private val window: ComposeWindow, private val scope: CoroutineScope) {
    private val hover = HoverRules()
    private val wheel = WheelRules()
    private var resting: Job? = null
    private var lastClick = 0L
    private var clicks = 0

    @OptIn(ExperimentalComposeUiApi::class)
    fun on(event: PointerEvent) {
        val change = event.changes.firstOrNull() ?: return
        val at = change.position
        when (event.type) {
            PointerEventType.Move -> {
                if (!hover.pointerAt(at.x, at.y)) return
                resting?.cancel()
                resting = scope.launch {
                    delay(HoverRules.REST_MS)
                    focusAt(at)
                }
            }
            PointerEventType.Scroll -> {
                resting?.cancel()
                val row = rowAt(at)
                val area = MouseRules.areaOf(DesktopWindow.picture(), row != null, pageScrollsAt(at))
                val action = wheel.scroll(area, change.scrollDelta.y, change.scrollDelta.x, change.uptimeMillis)
                if (action is MouseAction.ScrollRow) {
                    val step = action.notches * ROW_STEP_DP * window.graphicsConfiguration.defaultTransform.scaleX.toFloat()
                    row?.config?.getOrNull(SemanticsActions.ScrollBy)?.action?.invoke(step, 0f)
                    change.consume()
                } else run(action) { change.consume() }
            }
            PointerEventType.Press -> {
                resting?.cancel()
                val button = when (event.button) {
                    PointerButton.Primary -> MouseButton.PRIMARY
                    PointerButton.Secondary -> MouseButton.SECONDARY
                    PointerButton.Tertiary -> MouseButton.MIDDLE
                    PointerButton.Back -> MouseButton.BACK
                    PointerButton.Forward -> MouseButton.FORWARD
                    else -> return
                }
                clicks = if (change.uptimeMillis - lastClick < DOUBLE_CLICK_MS) clicks + 1 else 1
                lastClick = change.uptimeMillis
                val area = DesktopWindow.picture() ?: PointerArea.LIST
                // The long OK is meant for the element under the pointer, not for the one that had the focus
                if (button == MouseButton.SECONDARY && !focusAt(at)) return
                run(MouseRules.click(button, area, clicks, LONG_OK_MS)) { change.consume() }
            }
        }
    }

    private fun run(action: MouseAction, used: () -> Unit) {
        when (action) {
            MouseAction.Default -> Unit
            MouseAction.Ignore -> used()
            is MouseAction.Keys -> { used(); send(action.steps) }
            is MouseAction.KeysAndFullScreen -> { used(); send(action.steps); DesktopWindow.toggleFullScreen() }
            is MouseAction.ScrollRow -> used()
        }
    }

    /**
     * Never on Compose's own dispatcher: handling a key makes Compose run its queued tasks again, the running one among them,
     * and the app recurses until the stack overflows. The Swing event queue is where real keys come from.
     */
    private fun send(steps: List<RemoteKeyStep>) {
        scope.launch(Dispatchers.Swing) {
            for (s in steps) {
                if (s.delayMs > 0) delay(s.delayMs)
                DesktopWindow.send(s.key, s.down, s.repeatCount)
            }
        }
    }

    /** All elements under [at], outermost first; dialogs and menus (the newest owner) win over the page behind them. */
    @OptIn(ExperimentalComposeUiApi::class, androidx.compose.runtime.tooling.ComposeToolingApi::class)
    private fun pathAt(at: Offset): List<SemanticsNode> {
        fun walk(node: SemanticsNode): List<SemanticsNode>? {
            for (child in node.children.asReversed()) walk(child)?.let { return listOf(node) + it }
            return if (node.boundsInWindow.contains(at)) listOf(node) else null
        }
        for (owner in window.semanticsOwners.toList().asReversed()) {
            val path = walk(owner.unmergedRootSemanticsNode)
            // A layer of which only the bare root lies under the pointer is not the one that is meant
            if (path != null && path.size > 1) return path
        }
        return emptyList()
    }

    /** True when the element under the pointer has the focus now. */
    private fun focusAt(at: Offset): Boolean {
        val node = pathAt(at).lastOrNull { it.config.getOrNull(SemanticsActions.RequestFocus) != null } ?: return false
        if (node.config.getOrNull(SemanticsProperties.Focused) == true) return true
        return node.config[SemanticsActions.RequestFocus].action?.invoke() == true
    }

    private fun rowAt(at: Offset): SemanticsNode? = pathAt(at).lastOrNull {
        (it.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange)?.maxValue?.invoke() ?: 0f) > 0f
    }

    private fun pageScrollsAt(at: Offset): Boolean = pathAt(at).any {
        (it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)?.maxValue?.invoke() ?: 0f) > 0f
    }

    private companion object {
        const val ROW_STEP_DP = 120f
        const val DOUBLE_CLICK_MS = 400L
    }
}
