package com.ipvio.stream

/**
 * T-576 (S7-06): a Stalker portal gives the address of a channel only when asked. Until its answer comes, the player still holds the
 * address and the live buffer of the channel before. Pure logic (no Android), covered by PlayedAddressLogicTest.
 */
object PlayedAddressLogic {
    /** Whether what the player holds belongs to the title [url]; [resolvedFor] is the title its address was fetched for. */
    fun fits(url: String, resolvedFor: String): Boolean = url.isNotEmpty() && url == resolvedFor
}
