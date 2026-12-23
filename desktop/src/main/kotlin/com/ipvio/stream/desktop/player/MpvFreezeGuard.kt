/*
 * Ported to Kotlin from VesperTV (https://github.com/NoXqc/VesperTV), lib/services/mpv_freeze_guard.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 * Changed for IPVIO Stream (T-486, 2026-12-23): no own timer, synchronous property reads, shorter log.
 */
package com.ipvio.stream.desktop.player

/** What [MpvFreezeGuard] watches: one open of a live stream. A new [key] starts over. */
data class FreezeTarget(
    val key: String,
    /** A tag of the channel for the log, never the address. */
    val label: String,
    val playing: Boolean,
    val waiting: Boolean,
)

/**
 * Catches a live picture that stops without an error or buffering, by mpv's `time-pos` (with a video track it moves with
 * every frame handed to the screen).
 *
 * A picture stuck for [stuckFor] polls while it plays, after it showed video, with at least a second cached: pause and
 * play once; still stuck after [stuckFor] more polls: one reload, at most [maxReloads] per [reloadWindowMs]. Never while
 * paused, while mpv waits for data, before the first picture, for sound only channels or a picture slower than 1 fps.
 * No new picture for [starvedFor] polls with under a second cached while [starvedBytes] arrived: a reload.
 * No new picture for [noDataFor] polls with under a second cached and under [noDataBytes] arrived: the provider stopped
 * sending ([noData], the reconnect's own waits).
 *
 * VesperTV measured all values on mpv 0.36; not measured yet on 0.41.
 * The caller calls [tick] once a second. Not thread safe.
 */
class MpvFreezeGuard(
    private val target: () -> FreezeTarget?,
    private val read: (String) -> String?,
    private val nudge: () -> Unit,
    private val reload: () -> Unit,
    private val noData: (() -> Unit)? = null,
    private val onLoop: (() -> Unit)? = null,
    private val clock: () -> Long,
    private val log: (String) -> Unit = {},
    private val stuckFor: Int = 3,
    private val starvedFor: Int = 10,
    private val starvedBytes: Long = 2L * 1024 * 1024,
    private val noDataFor: Int = 8,
    private val noDataBytes: Long = 256L * 1024,
    private val maxReloads: Int = 2,
    private val reloadWindowMs: Long = 5 * 60_000L,
) {
    private var key: String? = null
    private var label = ""
    private var lastPos: Double? = null
    private var hadPicture = false
    private var stuck = 0
    private var step = 0
    private var starved = 0
    private var starvedFrom = 0L
    private val reloads = ArrayList<Long>()
    private val said = HashSet<String>()
    private val loop = LiveLoopWatch()

    /** Forgets the stream (channel left, catch-up started, player going away). The reload limit stays. */
    fun stop() = restart(null)

    private fun restart(newKey: String?) {
        key = newKey
        lastPos = null
        hadPicture = false
        stuck = 0
        step = 0
        starved = 0
        said.clear()
    }

    fun tick() {
        val t = target()
        if (t == null) {
            if (key != null) restart(null)
            return
        }
        if (t.key != key) {
            restart(t.key)
            label = t.label
        }
        check(t)
    }

    private fun check(t: FreezeTarget) {
        val pos = number("time-pos")
        if (!t.playing) {
            stuck = 0
            starved = 0
            return
        }
        val last = lastPos
        lastPos = pos
        // Nothing shown yet, reopening, or the first reading
        if (pos == null || last == null) {
            stuck = 0
            starved = 0
            return
        }
        // Any change counts, also a jump back (a server switch restarts the timestamps)
        if (pos != last) {
            if (!hadPicture && (number("video-params/h") ?: 0.0) > 0) hadPicture = true
            stuck = 0
            step = 0
            starved = 0
            said.clear()
            return
        }

        val height = number("video-params/h") ?: 0.0
        val cached = number("demuxer-cache-duration") ?: 0.0
        val pausedForCache = flag("paused-for-cache")
        val coreIdle = flag("core-idle")

        // Stuck waiting while data keeps coming
        if (hadPicture && cached < 1) {
            val fw = forwardBytes()
            if (fw == null) {
                starved = 0
            } else {
                if (starved++ == 0) starvedFrom = fw
                val arrived = (fw - starvedFrom).coerceAtLeast(0)
                val stopped = noData
                if (stopped != null && starved >= noDataFor && arrived < noDataBytes) {
                    starved = 0
                    say("no picture for $noDataFor s and ${arrived / 1024} KB arrived: the stream stopped coming")
                    stopped()
                    return
                }
                if (starved >= starvedFor) {
                    starved = 0
                    if (arrived >= starvedBytes && step < 2) {
                        step = if (tryReload("no picture for $starvedFor s while ${arrived / 1024} KB arrived")) 2 else 3
                        return
                    }
                    say("no picture for $starvedFor s, ${arrived / 1024} KB arrived: left to the reconnect")
                }
            }
        } else {
            starved = 0
        }

        if (t.waiting || pausedForCache || coreIdle) {
            stuck = 0
            sayOnce("waiting", "no new picture while mpv waits for data: left to the reconnect")
            return
        }
        if (!hadPicture || height <= 0 || cached < 1) {
            stuck = 0
            return
        }
        val fps = number("estimated-vf-fps")
        if (fps != null && fps > 0 && fps < 1) {
            stuck = 0
            sayOnce("slow", "a still picture: not acting")
            return
        }
        if (++stuck < stuckFor) return
        stuck = 0
        when (step) {
            0 -> {
                step = 1
                say("picture stuck with ${cached.toInt()} s cached, pause and play")
                if (loop.froze(label, clock())) {
                    say("the provider plays the same part again and again")
                    onLoop?.invoke()
                }
                nudge()
            }
            1 -> step = if (tryReload("still stuck after pause and play")) 2 else 3
            else -> sayOnce("done", "still stuck, waiting for the picture to move")
        }
    }

    private fun tryReload(why: String): Boolean {
        val now = clock()
        reloads.removeAll { now - it > reloadWindowMs }
        if (reloads.size >= maxReloads) {
            say("$why, $maxReloads reloads in ${reloadWindowMs / 60_000} min already, leaving it")
            return false
        }
        reloads.add(now)
        say("$why, reloading (${reloads.size} of $maxReloads)")
        reload()
        lastPos = null
        return true
    }

    private fun say(line: String) = log("LiveFreeze: $line on \"$label\"")

    private fun sayOnce(id: String, line: String) {
        if (said.add(id)) say(line)
    }

    private fun value(name: String): String = runCatching { read(name) }.getOrNull()?.trim().orEmpty()

    private fun number(name: String): Double? = value(name).toDoubleOrNull()

    private fun flag(name: String): Boolean = value(name) == "yes"

    /** `fw-bytes` of mpv's `demuxer-cache-state` (printed as JSON). */
    private fun forwardBytes(): Long? = cacheForwardBytes(value("demuxer-cache-state"))

    companion object {
        private val FW_BYTES = Regex(""""fw-bytes"\s*:\s*(\d+)""")

        fun cacheForwardBytes(state: String?): Long? = state?.let { FW_BYTES.find(it) }?.groupValues?.get(1)?.toLongOrNull()
    }
}
