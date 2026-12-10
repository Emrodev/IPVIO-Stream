package com.ipvio.stream

// T-222: pure rules of the player optimisation (no Android, covered by PlayerTuningLogicTest).

/**
 * T-222 (F1): the player saves the resume position every 5 seconds. While the picture is paused or stuck at the same place
 * that rewrote the same entry (only with a new time stamp) every time. The tick now saves only when something changed;
 * saves on pause, in the background, before the next episode and on exit are not affected.
 */
object ProgressSaveLogic {
    /** Whether the 5-second tick has to save: another stream, or position or duration moved since the last save. */
    fun tickSaveNeeded(lastUrl: String, lastPosMs: Long, lastDurMs: Long, url: String, posMs: Long, durMs: Long): Boolean =
        url != lastUrl || posMs != lastPosMs || durMs != lastDurMs
}

/**
 * T-222 (F3): buffers of the extra players (muted home preview, second picture, multi view tiles). They had fixed values on
 * every device; on a low-RAM box (tier 0 in [Mem.tier]) their bytes now come on top of the main player's 14 MB only within a
 * cap. Tiers 1 and 2 keep the values they had before. Result: (min ms, max ms, start ms, rebuffer ms, byte limit or -1).
 */
object PreviewBufferLogic {
    private const val MB = 1024 * 1024

    /** Muted live preview of the home screen and the TV guide. */
    fun homePreview(tier: Int): IntArray = intArrayOf(2_500, 8_000, 1_000, 1_500, if (tier <= 0) 4 * MB else 6 * MB)

    /** Second picture: [small] = tile of the multi view; otherwise picture-in-picture or split screen. */
    fun secondStream(tier: Int, small: Boolean): IntArray =
        if (small) intArrayOf(3_000, 12_000, 1_000, 2_000, 4 * MB)
        else intArrayOf(4_000, 15_000, 1_000, 2_000, if (tier <= 0) 6 * MB else -1)
}
