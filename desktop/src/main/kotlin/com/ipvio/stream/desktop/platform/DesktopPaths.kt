package com.ipvio.stream.desktop.platform

import java.io.File

/**
 * Where the Windows app keeps its data (T-486): settings, playlists and databases in %APPDATA%, everything that can be made
 * again in %LOCALAPPDATA%. The system property `ipvio.home` puts both below one folder (tests, development).
 */
object DesktopPaths {
    const val APP_DIR = "IPVIO Stream"

    /** [home] = the override, [env] = environment variable by name, [userHome] = the user's folder. Pure, for tests. */
    fun roots(home: String?, windows: Boolean, env: (String) -> String?, userHome: String): Pair<File, File> = when {
        !home.isNullOrBlank() -> File(home, "roaming") to File(home, "local")
        windows -> File(env("APPDATA")?.ifBlank { null } ?: "$userHome\\AppData\\Roaming", APP_DIR) to
            File(env("LOCALAPPDATA")?.ifBlank { null } ?: "$userHome\\AppData\\Local", APP_DIR)
        // Not a release target; for development on Linux
        else -> File(env("XDG_CONFIG_HOME")?.ifBlank { null } ?: "$userHome/.config", "ipvio-stream") to
            File(env("XDG_CACHE_HOME")?.ifBlank { null } ?: "$userHome/.cache", "ipvio-stream")
    }

    val isWindows: Boolean = System.getProperty("os.name").orEmpty().startsWith("Windows", ignoreCase = true)

    private val both by lazy { roots(System.getProperty("ipvio.home"), isWindows, System::getenv, System.getProperty("user.home")) }

    /** Settings, one file per store. */
    val prefs: File get() = made(File(both.first, "prefs"))
    /** Android's `filesDir`. */
    val files: File get() = made(File(both.first, "files"))
    /** Android's `cacheDir`. */
    val cache: File get() = made(File(both.second, "cache"))
    /** Big user files such as recordings; not in the roaming profile. */
    val external: File get() = made(File(both.second, "data"))

    private fun made(f: File): File { f.mkdirs(); return f }
}
