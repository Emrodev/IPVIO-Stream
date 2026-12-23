/*
 * Ported in part from VesperTV (https://github.com/NoXqc/VesperTV), lib/services/desktop_vod_progress.dart and the
 * "resume after cut" rule of lib/screens/desktop_player_screen.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 * Changed for IPVIO Stream (T-486, 2026-12-23): IPVIO's resume and "next episode" rules.
 */
package com.ipvio.stream.desktop.player

import com.ipvio.stream.ProgressSaveLogic

/** Rules around a movie, an episode or an archive show that the player needs on top of IPVIO's ResumeLogic. */
object VodRules {
    /** A stream that ends this long before its length was cut, not finished. Not measured yet. */
    const val CUT_MARGIN_MS = 60_000L
    const val CUT_RETRIES = 3
    const val CUT_WAIT_MS = 2_000L

    /** IPVIO: some servers never report the end, the next episode starts this shortly before it. */
    const val NEAR_END_MS = 700L

    /** IPVIO: the "next episode" card shows from here on. */
    const val NEXT_CARD_MS = 30_000L

    /**
     * mpv reports a dropped connection like a normal end. True = reopen at the position instead of treating it as
     * finished. An unknown length never counts as a cut.
     */
    fun wasCut(positionMs: Long, durationMs: Long, retries: Int): Boolean =
        durationMs > 0 && durationMs - positionMs >= CUT_MARGIN_MS && retries < CUT_RETRIES

    fun nearEnd(positionMs: Long, durationMs: Long, playing: Boolean): Boolean =
        playing && durationMs > 0 && durationMs - positionMs in 0..NEAR_END_MS

    fun showNextCard(hasNext: Boolean, live: Boolean, positionMs: Long, durationMs: Long, dismissed: Boolean): Boolean =
        hasNext && !live && durationMs > 0 && durationMs - positionMs < NEXT_CARD_MS && !dismissed

    /** What happens when a title has ended. */
    enum class End { NEXT_ARCHIVE_SHOW, BACK_TO_LIVE, NEXT_EPISODE, LEAVE, STAY }

    /** The order of PlayerScreen's "onEnded". */
    fun onEnded(archive: Boolean, hasNextArchive: Boolean, live: Boolean, hasNext: Boolean, autoNext: Boolean, nextDismissed: Boolean): End = when {
        archive -> if (hasNextArchive) End.NEXT_ARCHIVE_SHOW else End.BACK_TO_LIVE
        live -> End.STAY
        hasNext && autoNext && !nextDismissed -> End.NEXT_EPISODE
        else -> End.LEAVE
    }
}

/**
 * Decides when the resume position is saved. Nothing is saved for live TV and archive shows, before the picture of the
 * title has started (a loading player reports 0 and would overwrite the stored point), or when nothing moved since the
 * last tick. What is stored, and from which position on, stays IPVIO's WatchStore / EpProgress / ResumeLogic.
 */
class ProgressKeeper(private val save: (positionMs: Long, durationMs: Long) -> Unit) {
    private var url = ""
    private var enabled = false
    private var started = false
    private var savedUrl = ""
    private var savedPos = -1L
    private var savedDur = -1L

    /** A title opens. [resumable] is false for live TV and archive shows. */
    fun open(url: String, resumable: Boolean) {
        this.url = url
        enabled = resumable
        started = false
    }

    /** The picture or sound of the title runs. */
    fun started() {
        started = true
    }

    fun update(positionMs: Long, durationMs: Long, fromTick: Boolean = false) {
        if (!enabled || !started || positionMs <= 0) return
        val duration = durationMs.coerceAtLeast(0)
        if (fromTick && !ProgressSaveLogic.tickSaveNeeded(savedUrl, savedPos, savedDur, url, positionMs, duration)) return
        savedUrl = url
        savedPos = positionMs
        savedDur = duration
        save(positionMs, duration)
    }

    companion object {
        /** IPVIO saves the position every 5 seconds. */
        const val TICK_MS = 5_000L
    }
}
