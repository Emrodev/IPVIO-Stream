/*
 * Ported to Kotlin from VesperTV (https://github.com/NoXqc/VesperTV), lib/services/mpv_live_cushion.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 * Changed for IPVIO Stream (T-486, 2026-12-23): switched on by IPVIO's buffer level.
 */
package com.ipvio.stream.desktop.player

import com.ipvio.stream.BufferLogic

/**
 * IPTV servers send live streams in bursts and only at real-time speed once they are at the live picture, so a small
 * reserve never grows by itself. While the lowest buffer of the last minute is under [LOW_S], the channel plays at
 * [SPEED] (mpv keeps the pitch); once the whole minute stayed above [OK_S], normal speed again. A stall counts as an
 * empty buffer, a pause is not sampled. Never with audio passthrough.
 *
 * Values from VesperTV (mpv 0.36); not measured yet on 0.41.
 * The caller calls [tick] once a second.
 */
class MpvLiveCushion(private val engine: MpvEngine, private val log: (String) -> Unit = {}) {
    private val samples = ArrayDeque<Double>()
    private var on = false

    var slow = false
        private set

    /** A channel opened; [on] only for a live one ([wanted]). Every open starts over at normal speed. */
    fun start(on: Boolean) {
        samples.clear()
        this.on = on
        if (slow) {
            slow = false
            engine.setProperty("speed", "1")
        }
    }

    fun tick() {
        if (!on) return
        val spdif = engine.property("audio-spdif")?.trim().orEmpty()
        if (spdif.isNotEmpty() && spdif != "no") {
            if (slow) set(false, "audio passthrough")
            return
        }
        if (engine.property("pause") == "yes") return
        val stalled = engine.property("paused-for-cache") == "yes"
        val buffered = if (stalled) 0.0 else engine.property("demuxer-cache-duration")?.trim()?.toDoubleOrNull() ?: return
        samples.addLast(buffered)
        if (samples.size > WINDOW) samples.removeFirst()
        val lowest = samples.min()
        if (!slow && lowest < LOW_S) set(true, "buffer down to ${lowest.toInt()} s" + if (stalled) " (stalled)" else "")
        else if (slow && samples.size == WINDOW && lowest >= OK_S) set(false, "the last minute stayed above ${lowest.toInt()} s")
    }

    private fun set(slower: Boolean, why: String) {
        slow = slower
        engine.setProperty("speed", if (slower) SPEED_TEXT else "1")
        log("LiveCushion: " + (if (slower) "plays at 96 % to build a reserve" else "back to normal speed") + " ($why)")
    }

    companion object {
        const val SPEED = 0.96
        private const val SPEED_TEXT = "0.96"
        const val LOW_S = 1.5
        const val OK_S = 3.0
        const val WINDOW = 60

        /**
         * IPVIO has no "Gradual" setting. The cushion runs when IPVIO's "Buffer" level asks for more reserve (chosen by
         * hand, or learned after stutter).
         */
        fun wanted(live: Boolean, bufferMode: Int, bufferLearned: Int): Boolean =
            live && BufferLogic.level(bufferMode, bufferLearned) > 0
    }
}
