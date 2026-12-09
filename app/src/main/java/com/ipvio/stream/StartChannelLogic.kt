package com.ipvio.stream

/**
 * #210 / T-164: the live channel that Live TV starts with at every app start, chosen in Settings.
 * Pure logic, no Android imports, so it can be tested on the JVM.
 */
object StartChannelLogic {
    /** The saved channel if it is still a live channel of the playlist; null when none is chosen or it is gone. */
    fun pick(savedId: String, channels: List<Item>): Item? =
        if (savedId.isEmpty()) null else channels.firstOrNull { it.id == savedId && it.kind == Kind.LIVE }

    /** Index in the settings list: 0 = "None", 1… = the channels in list order. An unknown saved id counts as "None". */
    fun optionIndex(savedId: String, channels: List<Item>): Int {
        if (savedId.isEmpty()) return 0
        val i = channels.indexOfFirst { it.id == savedId && it.kind == Kind.LIVE }
        return if (i < 0) 0 else i + 1
    }
}
