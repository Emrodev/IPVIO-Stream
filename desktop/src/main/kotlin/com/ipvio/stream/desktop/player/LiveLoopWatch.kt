/*
 * Ported to Kotlin from VesperTV (https://github.com/NoXqc/VesperTV), lib/services/live_loop_watch.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 * Changed for IPVIO Stream (T-486, 2026-12-23): detection only, without VesperTV's message and restart spacing.
 */
package com.ipvio.stream.desktop.player

/**
 * A live channel whose provider plays the same seconds over and over: the picture stands at every seam. Nothing in the
 * app can stop that; this notices it, so it can be told apart from a fault of the player.
 *
 * A loop = [freezes] freezes within [windowMs], about evenly spaced (the longest step at most half as long again as the
 * shortest, none shorter than [shortestStepMs]).
 */
class LiveLoopWatch(
    private val freezes: Int = 4,
    private val windowMs: Long = 120_000L,
    private val shortestStepMs: Long = 10_000L,
) {
    private var channel: String? = null
    private val at = ArrayList<Long>()
    private var told = false

    var looping = false
        private set

    /** The picture of [channel] froze (call once per freeze). True = it loops and this is the first time it is said. */
    fun froze(channel: String, now: Long): Boolean {
        if (channel != this.channel) {
            this.channel = channel
            told = false
            forget()
        }
        val last = at.lastOrNull()
        if (last != null && now - last > windowMs) forget()
        at.add(now)
        if (at.size > freezes) at.removeAt(0)
        if (!looping && evenlySpaced()) looping = true
        if (!looping || told) return false
        told = true
        return true
    }

    private fun forget() {
        at.clear()
        looping = false
    }

    private fun evenlySpaced(): Boolean {
        if (at.size < freezes || at.last() - at.first() > windowMs) return false
        val steps = at.zipWithNext { a, b -> b - a }
        val shortest = steps.min()
        return shortest >= shortestStepMs && steps.max() <= shortest * 3 / 2
    }
}
