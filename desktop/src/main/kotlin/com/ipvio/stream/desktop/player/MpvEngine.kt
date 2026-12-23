package com.ipvio.stream.desktop.player

/**
 * The only way desktop code talks to mpv (T-486, ADR 0013). `engine/` implements it with MediaMP, tests use a fake.
 * Names of options, properties and commands are mpv's own. All calls may come from any thread and do not block on the network.
 */
interface MpvEngine : AutoCloseable {
    /** Sets an mpv option before the first [load]. False when mpv refuses it. */
    fun option(name: String, value: String): Boolean

    /** Opens [url] and replaces what is playing. [options] are mpv's per-file options, for example `user-agent` or `start`. */
    fun load(url: String, options: Map<String, String> = emptyMap())

    /** Runs an mpv command, for example `command("seek", "30", "relative")`. False when mpv refuses it. */
    fun command(vararg args: String): Boolean

    /** Value of a property as mpv prints it, or null when it is not available now. */
    fun property(name: String): String?

    fun setProperty(name: String, value: String): Boolean

    /** Calls [onChange] when the property changes; null = not available. Close the result to stop. */
    fun observe(name: String, onChange: (String?) -> Unit): AutoCloseable

    /** Calls [onEvent] for every playback event. Close the result to stop. */
    fun events(onEvent: (MpvEvent) -> Unit): AutoCloseable

    /** Stops playback and frees mpv. No callback comes after it returns. A second call does nothing. */
    override fun close()
}

sealed interface MpvEvent {
    /** The file is open and its tracks are known. */
    data object FileLoaded : MpvEvent

    /** The picture or sound runs, first start and after a seek. */
    data object PlaybackRestart : MpvEvent

    /** Playback ended. [error] is mpv's error text for [EndReason.ERROR]. */
    data class EndFile(val reason: EndReason, val error: String? = null) : MpvEvent

    /** A line of mpv's log. It can hold an address with a login: never store or show it without removing addresses. */
    data class Log(val level: String, val prefix: String, val text: String) : MpvEvent
}

enum class EndReason { EOF, STOP, QUIT, ERROR, REDIRECT, OTHER }
