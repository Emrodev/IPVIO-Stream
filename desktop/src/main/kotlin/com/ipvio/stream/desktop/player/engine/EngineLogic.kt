package com.ipvio.stream.desktop.player.engine

import com.ipvio.stream.desktop.player.EndReason

/** Rules of [MediampEngine] without mpv, Compose or Windows, so JVM tests cover them. */
internal object EngineLogic {
    /**
     * mpv's per-file options as one text. Every value is written as `%length%value` with the length in bytes, so commas,
     * colons, quotes and spaces in a User-Agent or header need no other escaping.
     */
    fun fileOptions(options: Map<String, String>): String =
        options.entries.joinToString(",") { (name, value) -> "$name=%${value.toByteArray(Charsets.UTF_8).size}%$value" }

    /** The arguments of mpv's `loadfile`. The index -1 is only a placeholder that mpv wants before the options. */
    fun loadCommand(url: String, options: Map<String, String>): List<String> =
        if (options.isEmpty()) listOf("loadfile", url, "replace")
        else listOf("loadfile", url, "replace", "-1", fileOptions(options))

    /** `mpv_end_file_reason` of mpv's client.h. */
    fun endReason(reason: Int): EndReason = when (reason) {
        0 -> EndReason.EOF
        2 -> EndReason.STOP
        3 -> EndReason.QUIT
        4 -> EndReason.ERROR
        5 -> EndReason.REDIRECT
        else -> EndReason.OTHER
    }

    /** mpv's own error text for the codes that can end a file. */
    fun errorText(code: Int): String = when (code) {
        -3 -> "core not initialized"
        -13 -> "loading failed"
        -14 -> "audio output initialization failed"
        -15 -> "video output initialization failed"
        -16 -> "no audio or video data played"
        -17 -> "unrecognized file format"
        -18 -> "not supported"
        -20 -> "something happened"
        else -> "error $code"
    }

    /** The name of an `mpv_log_level`, as mpv's `msg-level` option writes it. */
    fun logLevel(level: Int): String = when {
        level <= 10 -> "fatal"
        level <= 20 -> "error"
        level <= 30 -> "warn"
        level <= 40 -> "info"
        level <= 50 -> "v"
        level <= 60 -> "debug"
        else -> "trace"
    }
}
