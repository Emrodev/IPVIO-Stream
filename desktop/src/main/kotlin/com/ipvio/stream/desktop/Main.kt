package com.ipvio.stream.desktop

import androidx.activity.compose.LocalBackDispatcher
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.lifecycle.Lifecycle.Event
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ipvio.stream.MainActivity
import com.ipvio.stream.R
import com.ipvio.stream.desktop.platform.AppLauncher
import com.ipvio.stream.desktop.platform.AppLog
import com.ipvio.stream.desktop.platform.AppWindowSize
import com.ipvio.stream.desktop.platform.FilePreferences
import com.ipvio.stream.desktop.platform.KeyLayer
import com.ipvio.stream.desktop.platform.KeyTracker
import com.ipvio.stream.desktop.platform.StayAwake
import com.ipvio.stream.desktop.platform.WindowHooks
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.SwingUtilities
import kotlin.system.exitProcess

/** Start of the Windows app (T-486): the unchanged `MainActivity` of the shared code, in a window. */
fun main(args: Array<String>) {
    val list = args.toList()
    AppLauncher.waitForOld(list)
    com.ipvio.stream.desktop.window.DesktopWindow.install()   // T-486 W3: window, keyboard, mouse
    com.ipvio.stream.desktop.player.DesktopPlayer.install()   // T-486 W2: the player
    if (!WindowHooks.beforeStart(list)) return
    Thread.setDefaultUncaughtExceptionHandler { t, e -> AppLog.line('E', "Crash", t.name + "\n" + e.stackTraceToString()) }

    // Before the first composition: state objects made inside it would not be visible to the threads that onCreate starts
    lateinit var app: MainActivity
    SwingUtilities.invokeAndWait {
        app = MainActivity()
        app.intent = AppLauncher.intentOf(list)
        StayAwake.follow(app.window)
        app.onCreate(null)
    }
    val life = Life(app)
    AppLauncher.onClose = { SwingUtilities.invokeLater { life.end() } }
    app.onBackPressedDispatcher.fallback = AppLauncher::close

    application {
        Window(
            onCloseRequest = AppLauncher::close, state = WindowHooks.state(), title = "IPVIO Stream",
            icon = painterResource(R.drawable.ic_brand_mark)
        ) {
            val px = LocalWindowInfo.current.containerSize
            val conf = remember(px) { AppWindowSize.set(px.width.coerceAtLeast(1), px.height.coerceAtLeast(1)) }
            DisposableEffect(Unit) {
                KeyTracker.install(app) { WindowHooks.key(it) }
                AppLauncher.onFront = { i ->
                    SwingUtilities.invokeLater { window.isMinimized = false; window.toFront(); window.requestFocus(); app.onNewIntent(i) }
                }
                window.addWindowListener(life)
                window.addWindowFocusListener(life)
                onDispose { }
            }
            SideEffect { life.start() }
            LaunchedEffect(Unit) { repeat(5) { withFrameNanos { }; app.window.decorView.viewTreeObserver.drawn() } }
            CompositionLocalProvider(
                LocalContext provides app, LocalView provides app.window.decorView, LocalConfiguration provides conf,
                LocalDensity provides Density(AppWindowSize.density(px.width, px.height), 1f),
                LocalBackDispatcher provides app.onBackPressedDispatcher, LocalLifecycleOwner provides app
            ) { WindowHooks.frame(this) { KeyLayer { app.content?.invoke() } } }
        }
    }
}

/** Calls the start and stop methods in Android's order: a minimized window counts as a stopped app. UI thread only. */
private class Life(private val app: MainActivity) : WindowAdapter() {
    private var created = false
    private var shown = false

    fun start() {
        if (shown) return
        if (created) app.onRestart()
        created = true; shown = true
        app.onStart(); app.lifecycleEvent(Event.ON_START)
        app.onResume(); app.lifecycleEvent(Event.ON_RESUME)
    }

    private fun stop() {
        if (!shown) return
        shown = false
        app.lifecycleEvent(Event.ON_PAUSE); app.onPause()
        app.lifecycleEvent(Event.ON_STOP); app.onStop()
    }

    fun end() {
        runCatching { WindowHooks.closing() }
        runCatching { stop(); app.lifecycleEvent(Event.ON_DESTROY); app.onDestroy() }.onFailure { AppLog.line('E', "App", "close: " + it.stackTraceToString()) }
        FilePreferences.flush()
        exitProcess(0)   // network and database threads would keep the process alive
    }

    override fun windowIconified(e: WindowEvent) = stop()
    override fun windowDeiconified(e: WindowEvent) = start()
    override fun windowGainedFocus(e: WindowEvent) { app.onWindowFocusChanged(true) }
    override fun windowLostFocus(e: WindowEvent) { KeyTracker.reset(); app.onWindowFocusChanged(false) }
}
