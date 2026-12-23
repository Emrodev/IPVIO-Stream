package com.ipvio.stream

import android.util.Base64
import com.ipvio.stream.desktop.platform.DesktopPaths
import com.sun.jna.platform.win32.Crypt32Util

/**
 * Desktop version of `Secrets.kt`: logins are encrypted by Windows (DPAPI) for the signed-in Windows user. A copy of the file
 * is useless for another user or on another computer. No own key is stored. Without DPAPI (development on Linux) [encrypt]
 * returns null and [plainFallback] is set, like on an Android device without a key store.
 */
object Secrets {
    @Volatile var plainFallback = false
    private const val PREFIX = "dp1:"

    fun encrypt(plain: String): String? {
        if (!DesktopPaths.isWindows) { plainFallback = true; return null }
        return try {
            PREFIX + Base64.encodeToString(Crypt32Util.cryptProtectData(plain.toByteArray(Charsets.UTF_8), FLAGS), Base64.NO_WRAP)
        } catch (e: Throwable) { plainFallback = true; null }
    }

    fun decrypt(token: String): String? {
        if (!token.startsWith(PREFIX) || !DesktopPaths.isWindows) return null
        return try { String(Crypt32Util.cryptUnprotectData(Base64.decode(token.removePrefix(PREFIX), Base64.NO_WRAP), FLAGS), Charsets.UTF_8) } catch (e: Throwable) { null }
    }

    /** CRYPTPROTECT_UI_FORBIDDEN: never ask the user, fail instead. */
    private const val FLAGS = 1
}
