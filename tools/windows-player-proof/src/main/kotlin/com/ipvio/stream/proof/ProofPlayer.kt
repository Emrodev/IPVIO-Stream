package com.ipvio.stream.proof

import com.ipvio.stream.desktop.player.EndReason
import com.ipvio.stream.desktop.player.MpvEvent
import com.ipvio.stream.desktop.player.engine.MediampEngine
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Collections

data class Track(val type: String, val id: String, val label: String, val selected: Boolean)

/** What mpv says about the picture now. Null = mpv has no value. */
data class PlaybackInfo(
    val videoCodec: String? = null,
    val hardware: String? = null,
    val width: String? = null,
    val height: String? = null,
    val pixels: String? = null,
    val fps: String? = null,
    val measuredFps: String? = null,
    val interlaced: String? = null,
    val deinterlacing: String? = null,
    val droppedByOutput: String? = null,
    val droppedByDecoder: String? = null,
    val audioCodec: String? = null,
    val avSync: String? = null,
    val position: String? = null,
    val cacheSeconds: String? = null,
) {
    /** `hwdec-current` is "no" for software decoding and has no value before the decoder runs. */
    val hardwareText get() = when (hardware) { null -> "?"; "no" -> "no (software)"; else -> hardware }

    /**
     * mpv's `deinterlace-active` also says "yes" when the filter could not be made. The proof is the picture rate:
     * a working deinterlacer makes one picture from each half picture, so 25 pictures become 50.
     */
    val deinterlaceWorks: Boolean get() {
        val source = fps?.toDoubleOrNull() ?: return false
        val shown = measuredFps?.toDoubleOrNull() ?: return false
        return deinterlacing == "yes" && shown > source * 1.5
    }

    /** mpv describes the picture after the filter, and there it is no longer interlaced. */
    val sourceInterlaced get() = if (deinterlaceWorks) "yes" else interlaced
    private val deinterlaceText get() = when {
        deinterlacing == null -> "?"
        deinterlacing != "yes" -> deinterlacing
        deinterlaceWorks -> "yes"
        else -> "asked for, but the picture rate is not doubled"
    }

    fun line() = "decoder ${videoCodec ?: "-"} | hardware $hardwareText | ${width ?: "?"}x${height ?: "?"} ${pixels ?: ""} | " +
        "${short(fps)} fps (measured ${short(measuredFps)}) | interlaced ${sourceInterlaced ?: "?"}, deinterlacing $deinterlaceText | " +
        "dropped ${droppedByOutput ?: "0"} output, ${droppedByDecoder ?: "0"} decoder | audio ${audioCodec ?: "-"} | " +
        "A/V ${short(avSync)} s | buffer ${short(cacheSeconds)} s"

    private fun short(number: String?) = number?.toDoubleOrNull()?.let { "%.2f".format(java.util.Locale.ROOT, it) } ?: "-"
}

class ProofPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val engine = MediampEngine(
        // The settings VesperTV uses for live TV on Windows (plan, section 5), so memory and start time are realistic
        mapOf(
            "cache" to "yes",
            "demuxer-max-bytes" to "256MiB",
            "demuxer-max-back-bytes" to "32MiB",
            "network-timeout" to "30",
            // The app's default name (PlaylistUaLogic.VLC): some providers refuse a player they do not know
            "user-agent" to "VLC/3.0.21 LibVLC/3.0.21",
            "deinterlace" to "auto",
            "hwdec-codecs" to "all",
            "sub-create-cc-track" to "yes",
        ),
    )

    private val infoState = MutableStateFlow(PlaybackInfo())
    val info: StateFlow<PlaybackInfo> = infoState
    private val trackState = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = trackState
    private val messageState = MutableStateFlow("Choose a sample or enter an address.")
    val message: StateFlow<String> = messageState

    /** Notes for the report. Every line goes through [withoutAddresses]. */
    private val notes = Collections.synchronizedList(mutableListOf<String>())

    @Volatile private var opened: CompletableDeferred<String?>? = null
    @Volatile private var loadedAt = 0L
    @Volatile var rendering: String = "unknown"
        private set

    init {
        if (engine.refusedOptions.isNotEmpty()) note("options refused by mpv: ${engine.refusedOptions}")
        engine.events { event ->
            when (event) {
                MpvEvent.FileLoaded -> scope.launch { readTracks() }
                MpvEvent.PlaybackRestart -> {
                    val waiting = opened
                    if (waiting != null && !waiting.isCompleted) {
                        messageState.value = "Playing, first picture after ${millisSinceLoad()} ms"
                        waiting.complete(null)
                    }
                }
                is MpvEvent.EndFile -> if (event.reason == EndReason.ERROR || event.reason == EndReason.EOF) {
                    val text = event.error ?: "the stream ended"
                    messageState.value = "Stopped: $text"
                    note("ended: $text")
                    opened?.complete(text)
                }
                is MpvEvent.Log -> {
                    if (event.prefix == "mediamp" && event.text.startsWith("rendering ")) rendering = event.text
                    if (event.level in setOf("fatal", "error", "warn")) note("${event.level} ${event.prefix}: ${event.text}")
                }
            }
        }
        engine.observe("track-list") { scope.launch { readTracks() } }
        scope.launch {
            while (isActive) {
                infoState.value = readInfo()
                delay(500)
            }
        }
    }

    fun millisSinceLoad(): Long = (System.nanoTime() - loadedAt) / 1_000_000

    fun note(text: String) {
        synchronized(notes) {
            if (notes.size < MAX_NOTES) notes += withoutAddresses(text)
        }
    }

    fun notes(): List<String> = synchronized(notes) { notes.toList() }

    /** Opens [address]. The result completes with null when the first picture is there, or with the error. */
    fun open(address: String, loop: Boolean, subtitles: Boolean): CompletableDeferred<String?> {
        opened?.complete("replaced by the next channel")
        val result = CompletableDeferred<String?>()
        opened = result
        loadedAt = System.nanoTime()
        messageState.value = "Opening"
        engine.load(address, buildMap {
            if (loop) put("loop-file", "inf")
            put("sid", if (subtitles) "auto" else "no")
            // mpv lists closed captions as a second track of nearly every stream; the language picks the real one
            if (subtitles) put("slang", "eng")
        })
        return result
    }

    suspend fun openAndWait(address: String, loop: Boolean, subtitles: Boolean, timeoutMs: Long): String? {
        val result = open(address, loop, subtitles)
        return withTimeoutOrNull(timeoutMs) { result.await() ?: "" }.let { if (it == null) "no picture after $timeoutMs ms" else it.ifEmpty { null } }
    }

    fun stop() {
        engine.command("stop")
        messageState.value = "Stopped"
    }

    fun select(track: Track) {
        engine.setProperty(if (track.type == "audio") "aid" else "sid", if (track.type == "sub" && track.selected) "no" else track.id)
        scope.launch {
            delay(200)
            readTracks()
        }
    }

    private fun readTracks() {
        val count = engine.property("track-list/count")?.toIntOrNull() ?: 0
        trackState.value = (0 until count).mapNotNull { index ->
            fun value(name: String) = engine.property("track-list/$index/$name")
            val type = value("type")?.takeIf { it == "audio" || it == "sub" } ?: return@mapNotNull null
            Track(type, value("id") ?: return@mapNotNull null, listOfNotNull(value("lang"), value("title"), value("codec")).joinToString(" "), value("selected") == "yes")
        }
    }

    suspend fun readInfoNow(): PlaybackInfo = withContext(Dispatchers.Default) { readInfo() }

    private fun readInfo() = PlaybackInfo(
        videoCodec = engine.property("video-format"),
        hardware = engine.property("hwdec-current"),
        width = engine.property("video-params/w"),
        height = engine.property("video-params/h"),
        pixels = engine.property("video-params/hw-pixelformat") ?: engine.property("video-params/pixelformat"),
        fps = engine.property("container-fps"),
        measuredFps = engine.property("estimated-vf-fps"),
        interlaced = engine.property("video-frame-info/interlaced"),
        deinterlacing = engine.property("deinterlace-active"),
        droppedByOutput = engine.property("frame-drop-count"),
        droppedByDecoder = engine.property("decoder-frame-drop-count"),
        audioCodec = engine.property("audio-codec-name"),
        avSync = engine.property("avsync"),
        position = engine.property("time-pos"),
        cacheSeconds = engine.property("demuxer-cache-duration"),
    )

    /** Ends the player. Call it off the UI thread. True when mpv was freed in time. */
    fun closeAndWait(): Boolean {
        scope.cancel()
        engine.close()
        return engine.awaitClosed(10_000)
    }

    companion object {
        private const val MAX_NOTES = 400
        private val ADDRESS = Regex("""[a-zA-Z][a-zA-Z0-9+.\-]*://[^\s'"]+""")
        private val WINDOWS_PATH = Regex("""\b[a-zA-Z]:[\\/][^'"|<>\r\n]+""")
        private val HOST = Regex("""\b(?:[a-zA-Z0-9-]+\.)+[a-zA-Z]{2,}(?::\d+)?\b|\b\d{1,3}(?:\.\d{1,3}){3}(?::\d+)?\b""")

        /** Removes addresses, host names, IP addresses and file paths. A report may be sent to other people. */
        fun withoutAddresses(text: String): String =
            text.replace(ADDRESS, "[address]").replace(WINDOWS_PATH, "[file]").replace(HOST, "[host]")
    }
}
