package com.ipvio.stream

/** Read a schedule from another stream in the same bundle when the selected stream has no upcoming programmes. */
internal suspend fun channelSchedule(
    channel: Item, variants: List<Item>, now: Long,
    local: (Item) -> List<EpgEntry>,
    load: suspend (Item) -> List<EpgEntry>,
): List<EpgEntry> {
    val own = load(channel)
    if (variants.isEmpty() || own.any { it.end > now }) return own

    // Reuse a loaded XMLTV schedule before making further provider requests.
    val otherStreams = variants.filter { it.id != channel.id }.distinctBy { it.id }
    for (variant in otherStreams) {
        val upcoming = local(variant).filter { it.end > now }
        if (upcoming.isNotEmpty()) return own.filter { it.end <= upcoming.first().start } + upcoming
    }
    for (variant in otherStreams) {
        val upcoming = load(variant).filter { it.end > now }
        if (upcoming.isNotEmpty()) return own.filter { it.end <= upcoming.first().start } + upcoming
    }
    return own
}
