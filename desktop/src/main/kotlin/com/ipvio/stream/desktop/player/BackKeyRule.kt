/*
 * Ported in part from VesperTV (https://github.com/NoXqc/VesperTV), lib/services/desktop_back_key.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 * Changed for IPVIO Stream (T-486, 2026-12-23): the steps back are the ones of IPVIO's player.
 */
package com.ipvio.stream.desktop.player

/** Esc and Backspace on a computer keyboard are the remote's Back key. */
object BackKeyRule {
    /** Backspace in a text field edits the text and never leaves the page. */
    fun isBack(escape: Boolean, backspace: Boolean, inTextField: Boolean): Boolean = escape || (backspace && !inTextField)

    /** What is open on the player screen. */
    data class Open(
        val seeking: Boolean = false,
        val panel: Boolean = false,
        val guide: Boolean = false,
        val categories: Boolean = false,
        val channels: Boolean = false,
        val controls: Boolean = false,
        val nextCard: Boolean = false,
        val archive: Boolean = false,
    )

    enum class Step { CANCEL_SEEK, CLOSE_PANEL, GUIDE_BACK, CLOSE_CATEGORIES, CLOSE_CHANNELS, HIDE_CONTROLS, DISMISS_NEXT, BACK_TO_LIVE, LEAVE }

    /** One step per press, in the order of PlayerScreen's "handleBack". */
    fun step(open: Open): Step = when {
        open.seeking -> Step.CANCEL_SEEK
        open.panel -> Step.CLOSE_PANEL
        open.guide -> Step.GUIDE_BACK
        open.categories -> Step.CLOSE_CATEGORIES
        open.channels -> Step.CLOSE_CHANNELS
        open.controls -> Step.HIDE_CONTROLS
        open.nextCard -> Step.DISMISS_NEXT
        open.archive -> Step.BACK_TO_LIVE
        else -> Step.LEAVE
    }
}
