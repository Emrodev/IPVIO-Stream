package com.ipvio.stream.desktop.window

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState
import com.ipvio.stream.ColourKeyLogic
import com.ipvio.stream.Lang
import com.ipvio.stream.RemoteNav
import com.ipvio.stream.desktop.platform.AppLauncher
import com.ipvio.stream.desktop.platform.DesktopPaths
import com.ipvio.stream.desktop.platform.WindowHooks
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import java.awt.Dimension
import java.awt.GraphicsEnvironment
import java.awt.Toolkit
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.io.File
import javax.swing.SwingUtilities
import android.view.KeyEvent as Droid
import java.awt.event.KeyEvent as Awt

/**
 * Window, keyboard and mouse of the Windows app, plugged into [WindowHooks] (T-486, W3). The rules are in the other files
 * of this package; this is only the connection to the window.
 */
object DesktopWindow {
    /** Set by the desktop player: true while it is open. */
    @Volatile var playerOpen: () -> Boolean = { false }

    /** Set by the desktop player: the kind of picture under the pointer while nothing covers it, else null. */
    @Volatile var picture: () -> PointerArea? = { null }

    private var instance: SingleInstance? = null
    private var activity: ComponentActivity? = null
    private var state: WindowState? = null
    private var frameWindow: ComposeWindow? = null
    private val store by lazy { WindowStore(File(dataDir(), "window.properties")) }
    private var memory = WindowMemory()
    private val repeat = KeyRepeat()
    /** Keys whose press was used here: their release must not reach the app either. */
    private val used = HashMap<Int, RemoteKey?>()

    /** Once, before `WindowHooks.beforeStart`. */
    fun install() {
        PlayerCheck.useBundledLibraries()
        PlayerCheck.runIfAsked()
        WindowHooks.beforeStart = {
            instance = SingleInstance.acquire(dataDir()) { SwingUtilities.invokeLater { AppLauncher.toFront(Intent()) } }
            instance != null
        }
        WindowHooks.state = { windowState() }
        WindowHooks.frame = { content -> Frame(content) }
        WindowHooks.key = ::onKey
        MediaKeys.start(::onMediaKey)
        WindowHooks.closing = {
            store.save(memory)
            instance?.close()
        }
    }

    /** Local, not roaming: the window belongs to this PC. */
    private fun dataDir(): File = DesktopPaths.cache.absoluteFile.parentFile

    private fun screens(): List<WindowBounds> = runCatching {
        val env = GraphicsEnvironment.getLocalGraphicsEnvironment()
        val primary = env.defaultScreenDevice
        (listOf(primary) + env.screenDevices.filter { it != primary }).map { device ->
            val c = device.defaultConfiguration
            val b = c.bounds
            val i = Toolkit.getDefaultToolkit().getScreenInsets(c)
            WindowBounds(b.x + i.left, b.y + i.top, b.width - i.left - i.right, b.height - i.top - i.bottom)
        }
    }.getOrDefault(emptyList())

    @Composable
    private fun windowState(): WindowState {
        val plan = remember {
            memory = store.load()
            WindowRules.plan(memory, screens()).also { memory = memory.copy(bounds = it.bounds) }
        }
        return rememberWindowState(
            placement = placementOf(plan.fullScreen, plan.maximized),
            position = WindowPosition(plan.bounds.x.dp, plan.bounds.y.dp),
            size = DpSize(plan.bounds.width.dp, plan.bounds.height.dp),
        ).also { s -> SideEffect { state = s } }
    }

    private fun placementOf(fullScreen: Boolean, maximized: Boolean) = when {
        fullScreen -> WindowPlacement.Fullscreen
        maximized -> WindowPlacement.Maximized
        else -> WindowPlacement.Floating
    }

    fun toggleFullScreen() {
        val s = state ?: return
        memory = WindowRules.toggleFullScreen(memory)
        s.placement = placementOf(memory.fullScreen, memory.maximized)
        val b = memory.bounds
        if (!memory.fullScreen && !memory.maximized && b != null) {
            s.position = WindowPosition(b.x.dp, b.y.dp)
            s.size = DpSize(b.width.dp, b.height.dp)
        }
        store.save(memory)
    }

    @Composable
    private fun FrameWindowScope.Frame(content: @Composable () -> Unit) {
        val app = LocalContext.current as? ComponentActivity
        SideEffect { activity = app; frameWindow = window }
        val changes = remember { androidx.compose.runtime.mutableIntStateOf(0) }
        DisposableEffect(window) {
            window.minimumSize = Dimension(WindowRules.MIN_WIDTH, WindowRules.MIN_HEIGHT)
            val moved = object : ComponentAdapter() {
                override fun componentMoved(e: ComponentEvent) { changes.intValue++ }
                override fun componentResized(e: ComponentEvent) { changes.intValue++ }
            }
            val focus = object : WindowAdapter() {
                override fun windowDeiconified(e: WindowEvent) {
                    if (WindowRules.fullScreenAfterRestore(memory)) state?.placement = WindowPlacement.Fullscreen
                }
                override fun windowGainedFocus(e: WindowEvent) {
                    MediaKeys.focused = true
                }
                override fun windowLostFocus(e: WindowEvent) {
                    MediaKeys.focused = false
                    repeat.reset()
                    used.clear()
                }
            }
            window.addComponentListener(moved)
            window.addWindowListener(focus)
            window.addWindowFocusListener(focus)
            MediaKeys.focused = window.isFocused
            onDispose {
                window.removeComponentListener(moved)
                window.removeWindowListener(focus)
                window.removeWindowFocusListener(focus)
            }
        }
        // Remember a moved or resized window once it rests
        LaunchedEffect(window) {
            snapshotFlow { changes.intValue to state?.placement }.collectLatest {
                delay(600)
                val s = state ?: return@collectLatest
                if (s.placement != WindowPlacement.Fullscreen) memory = memory.copy(fullScreen = false)
                val b = window.bounds
                memory = WindowRules.boundsChanged(
                    memory, WindowBounds(b.x, b.y, b.width, b.height),
                    minimized = s.isMinimized, maximized = s.placement == WindowPlacement.Maximized,
                )
                store.save(memory)
            }
        }
        PointerGlue(window, { activity }, content)
    }

    /** Sends one remote key the way the phone remote does, through `MainActivity.dispatchKeyEvent`. */
    fun send(key: RemoteKey, down: Boolean, repeatCount: Int = 0) {
        val a = activity ?: return
        val now = android.os.SystemClock.uptimeMillis()
        a.dispatchKeyEvent(Droid(now, now, if (down) Droid.ACTION_DOWN else Droid.ACTION_UP, key.code, repeatCount))
    }

    /** A media key, pressed and released at once. */
    private fun onMediaKey(key: PcKey) {
        val action = Shortcuts.action(key, Modifiers(), KeyContext(textField = false, player = playerOpen()))
        if (action !is KeyAction.Remote) return
        send(action.key, down = true)
        send(action.key, down = false)
    }

    private fun pcKey(vk: Int): PcKey = when (vk) {
        Awt.VK_SPACE -> PcKey.SPACE
        Awt.VK_ENTER -> PcKey.ENTER
        Awt.VK_ESCAPE -> PcKey.ESCAPE
        Awt.VK_BACK_SPACE -> PcKey.BACKSPACE
        Awt.VK_LEFT -> PcKey.LEFT
        Awt.VK_PAGE_UP -> PcKey.PAGE_UP
        Awt.VK_PAGE_DOWN -> PcKey.PAGE_DOWN
        Awt.VK_F -> PcKey.F
        Awt.VK_M -> PcKey.M
        Awt.VK_F11 -> PcKey.F11
        else -> PcKey.OTHER
    }

    /** Typing and Backspace while the app's own keyboard is on screen ([ScreenKeyboard]). */
    private fun typeOnScreen(e: Awt): Boolean {
        if (e.isControlDown || e.isAltDown || e.isMetaDown || e.component?.inputMethodRequests != null) return false
        val erase = e.keyCode == Awt.VK_BACK_SPACE
        val space = e.keyCode == Awt.VK_SPACE
        if (!erase && !space && !e.keyChar.isLetterOrDigit() && e.keyChar != '-') return false
        val window = frameWindow ?: return false
        val keys = ScreenTree.topElements(window).filter { it.config.getOrNull(SemanticsActions.OnClick) != null }
        val labels = keys.map { node -> node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty() }
        if (!ScreenKeyboard.isKeyboard(labels)) return false
        val index = when {
            // The keys without a letter are named by the app in the language of the app
            erase -> keys.indexOfFirst { node ->
                node.config.getOrNull(SemanticsProperties.ContentDescription)?.contains(Lang.tr("Letztes Zeichen löschen")) == true
            }.takeIf { it >= 0 }
            space -> labels.indexOf(Lang.tr("Leer")).takeIf { it >= 0 }
            else -> ScreenKeyboard.keyFor(e.keyChar, labels)
        } ?: return false
        keys[index].config[SemanticsActions.OnClick].action?.invoke()
        return true
    }

    /**
     * Sees every key before `KeyTracker`. Only what differs from the plain remote mapping is used here; arrows, Enter, Esc
     * and digits go on to `KeyTracker`, which already turns them into the remote's keys.
     */
    private fun onKey(e: Awt): Boolean {
        if (e.id == Awt.KEY_TYPED) return false
        if (e.id == Awt.KEY_RELEASED) {
            repeat.up(e.keyCode)
            if (e.keyCode !in used) return false
            used.remove(e.keyCode)?.let { send(it, down = false) }
            return true
        }
        val count = repeat.down(e.keyCode)
        if (typeOnScreen(e)) {
            used[e.keyCode] = null
            return true
        }
        val ctx = KeyContext(textField = e.component?.inputMethodRequests != null, player = playerOpen())
        val mods = Modifiers(ctrl = e.isControlDown || e.isMetaDown || e.isAltGraphDown, alt = e.isAltDown, shift = e.isShiftDown)
        val key = pcKey(e.keyCode)
        return when (val action = Shortcuts.action(key, mods, ctx)) {
            KeyAction.Pass -> false
            KeyAction.ToggleFullScreen -> {
                if (count == 0) toggleFullScreen()
                used[e.keyCode] = null
                true
            }
            KeyAction.ToggleMute -> {
                if (count == 0) activity?.let { RemoteNav.run(it, ColourKeyLogic.Binding(ColourKeyLogic.Action.MUTE)) }
                used[e.keyCode] = null
                true
            }
            is KeyAction.Remote -> {
                // Enter and Esc alone already are OK and Back further down
                if (!mods.alt && (key == PcKey.ENTER || key == PcKey.ESCAPE)) return false
                used[e.keyCode] = action.key
                send(action.key, down = true, repeatCount = count)
                true
            }
        }
    }
}
