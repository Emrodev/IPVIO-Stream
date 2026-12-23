package com.ipvio.stream.desktop.player

import com.ipvio.stream.desktop.player.engine.MediampEngine

/**
 * The one mpv of all tests on a real mpv, as the app has one: ffmpeg's log lines, the only source of the HTTP status,
 * reach only one mpv instance of a process, and a later one does not reliably get them. Closed when the test run ends.
 * On Windows mpv must load: the tests fail there instead of being skipped, so that they cannot pass without having run.
 */
internal object RealMpv {
    val engine: Result<MediampEngine> by lazy {
        runCatching { MediampEngine(mapOf("ao" to "null", "vo" to "null")) }.onFailure {
            if (System.getProperty("os.name").startsWith("Windows")) throw AssertionError("mpv must load on Windows", it)
        }.onSuccess { made ->
            Runtime.getRuntime().addShutdownHook(Thread {
                made.close()
                made.awaitClosed(10_000)
            })
        }
    }
}
