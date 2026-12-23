package com.ipvio.stream.desktop.player.engine

import org.openani.mediamp.mpv.JvmMpvMediampPlayer
import org.openani.mediamp.mpv.MPVHandle
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method

/**
 * The three places of MediaMP 0.6.0 that the engine needs and that MediaMP keeps to itself. MediampInternalsTest checks that
 * they exist, so an update of MediaMP that moves them fails in the tests and not on the user's PC.
 */
internal object MediampInternals {
    private val prepareVideoOutput: Method =
        JvmMpvMediampPlayer::class.java.getDeclaredMethod("prepareVideoOutputForLoad").apply { isAccessible = true }

    private val renderContextReady: Method =
        JvmMpvMediampPlayer::class.java.getDeclaredMethod("renderContextBecameReady").apply { isAccessible = true }

    // Kotlin adds the module name to the name of an internal getter
    private val handleId: Method =
        MPVHandle::class.java.declaredMethods.single { it.name.startsWith("getPtr$") && it.parameterCount == 0 }
            .apply { isAccessible = true }

    /**
     * Call right before `loadfile`. When no window shows the player yet, mpv would switch the video track off for the whole
     * file. MediaMP then sets `vo=null`, and the picture comes as soon as the window is there.
     */
    fun prepareVideoOutput(player: JvmMpvMediampPlayer) {
        call(prepareVideoOutput, player)
    }

    /** Asks MediaMP to look again whether the window is there; it does so later on the UI thread. */
    fun recheckVideoOutput(player: JvmMpvMediampPlayer) {
        call(renderContextReady, player)
    }

    /** The number that MediaMP puts on the log lines of this player. */
    fun handleId(handle: MPVHandle): Long = call(handleId, handle) as Long

    /** Reflection wraps the error of the called method; callers want the error itself. */
    private fun call(method: Method, target: Any): Any? = try {
        method.invoke(target)
    } catch (e: InvocationTargetException) {
        throw e.targetException
    }
}
