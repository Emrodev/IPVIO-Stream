package com.ipvio.stream.desktop.platform

import android.content.res.Configuration
import android.content.res.Resources
import android.util.DisplayMetrics
import android.view.Display
import java.awt.GraphicsEnvironment

/**
 * Size of the picture area. The shared UI is designed for a TV of 960 x 540 dp, so the density follows the window: a window of
 * 1920 x 1080 pixels has density 2, like a TV. Smaller windows show the same picture smaller instead of cutting it.
 */
object AppWindowSize {
    @Volatile var widthPx = 1920
        private set
    @Volatile var heightPx = 1080
        private set

    const val DESIGN_W = 960f
    const val DESIGN_H = 540f

    fun density(w: Int, h: Int): Float = minOf(w / DESIGN_W, h / DESIGN_H).coerceIn(0.5f, 8f)

    fun set(w: Int, h: Int): Configuration {
        widthPx = w; heightPx = h
        val d = density(w, h)
        val c = Configuration(Math.round(w / d), Math.round(h / d))
        Resources.system.configuration = c
        Resources.system.displayMetrics = DisplayMetrics().apply { density = d; widthPixels = w; heightPixels = h }
        return c
    }
}

object Screens {
    fun current(): Display.Mode {
        val m = GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice.displayMode
        return Display.Mode(m.width, m.height, m.refreshRate.takeIf { it > 0 }?.toFloat() ?: 60f)
    }
}
