package com.ipvio.stream.proof

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.jetbrains.skiko.Version
import java.util.Locale

class ProofState(val player: ProofPlayer) {
    var address by mutableStateOf("")
    var panelVisible by mutableStateOf(true)
    var changing by mutableStateOf(false)
    var channels by mutableStateOf<List<String>>(emptyList())
    var hardware by mutableStateOf(true)
    var deinterlace by mutableStateOf(true)
    var sound by mutableStateOf(true)
    val memoryLog = mutableStateListOf<String>()

    /** How even Compose draws: frames per second and the longest gap in the last second. */
    var windowFps by mutableStateOf(0)
    var longestGapMs by mutableStateOf(0.0)
    var renderApi: String = "unknown"

    fun play(sample: Sample) {
        player.note("open sample ${sample.label}")
        player.open(Samples.address(sample), loop = true, subtitles = sample.subtitles)
    }

    fun play(address: String) {
        player.note("open own address")
        player.open(address, loop = false, subtitles = false)
    }

    /** The channels for the change test: the loaded list, else the samples. */
    fun changeList(): List<Channel> =
        channels.map { Channel(it) }.ifEmpty { Samples.available.map { Channel(Samples.address(it), loop = true, subtitles = it.subtitles) } }

    /** Reads from Windows and from mpv; call it off the UI thread. */
    fun report(info: PlaybackInfo): String = buildString {
        appendLine("IPVIO Stream player proof, report without addresses")
        appendLine("System: ${ProcessMemory.windowsVersion()}, Java ${System.getProperty("java.version")}")
        appendLine("Graphics: ${ProcessMemory.graphicsCards()}")
        appendLine("Compose draws with $renderApi (Skiko ${Version.skiko}); video: ${player.rendering}")
        appendLine("mpv ${player.engine.property("mpv-version")}, FFmpeg ${player.engine.property("ffmpeg-version")}")
        appendLine("Now: ${info.line()}")
        appendLine("Window: $windowFps fps, longest gap %.0f ms".format(Locale.ROOT, longestGapMs))
        appendLine("Memory: ${ProcessMemory.sample()}")
        if (memoryLog.isNotEmpty()) {
            appendLine()
            appendLine("Channel changes")
            memoryLog.toList().forEach { appendLine("  $it") }
        }
        appendLine()
        appendLine("Notes")
        player.notes().forEach { appendLine("  $it") }
    }.let(ProofPlayer::withoutAddresses)
}
