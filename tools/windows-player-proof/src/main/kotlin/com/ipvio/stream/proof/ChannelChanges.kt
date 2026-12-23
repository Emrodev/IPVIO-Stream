package com.ipvio.stream.proof

import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Changes the channel many times and logs the memory. A leak shows as a growing figure in the pauses: early, in the middle and
 * at the end playback stops, Java cleans up, and the first and the last figure are compared. mpv keeps some memory of the last
 * clip, so with a short list all pauses come after the same clip. While playing, the figure moves with mpv's buffer.
 */
class ChannelChanges(private val player: ProofPlayer, private val line: (String) -> Unit) {

    data class Result(val changes: Int, val failed: Int, val restEarly: MemorySample, val restEnd: MemorySample) {
        val growthMb get() = restEnd.privateMb - restEarly.privateMb
    }

    suspend fun run(channels: List<Channel>, changes: Int, stayMs: Long, active: () -> Boolean): Result? {
        require(channels.isNotEmpty())
        line("Channel changes: $changes, ${channels.size} channels")
        line("Before: ${ProcessMemory.sample()}")
        line("Graphics memory before: ${ProcessMemory.graphicsMemory()}")
        var failed = 0
        var early: MemorySample? = null
        val warmUp = restAfter(minOf(10, changes / 2), changes, channels.size)
        val middle = restAfter(changes / 2, changes, channels.size)
        for (number in 1..changes) {
            if (!active()) return null.also { line("Stopped by hand after ${number - 1} changes") }
            val channel = channels[(number - 1) % channels.size]
            val error = player.openAndWait(channel.address, channel.loop, channel.subtitles, 15_000)
            val time = player.millisSinceLoad()
            if (error != null) failed++
            delay(stayMs)
            val memory = ProcessMemory.sample()
            line("%2d  %-5s %6d ms  %s".format(Locale.ROOT, number, if (error == null) "ok" else "ERROR", time, memory) + (error?.let { "  " + ProofPlayer.withoutAddresses(it) } ?: ""))
            if (number == warmUp) early = atRest("after change $number")
            else if (number == middle && number < changes) atRest("after change $number")
        }
        val end = atRest("at the end")
        line("Graphics memory at the end: ${ProcessMemory.graphicsMemory()}")
        return Result(changes, failed, early ?: end, end).also {
            line("Result: ${it.changes - it.failed} of $changes opened, memory at rest %+.0f MB between change $warmUp and the end".format(Locale.ROOT, it.growthMb))
        }
    }

    /** The first change from [from] on that plays the same clip as the last change; [from] itself when the list is too long for that. */
    private fun restAfter(from: Int, changes: Int, channels: Int): Int =
        (from until changes).firstOrNull { (changes - it) % channels == 0 } ?: from

    private suspend fun atRest(name: String): MemorySample {
        player.stop()
        delay(2_000)
        System.gc()
        delay(1_000)
        return ProcessMemory.sample().also { line("At rest $name: $it") }
    }
}

data class Channel(val address: String, val loop: Boolean = false, val subtitles: Boolean = false)
