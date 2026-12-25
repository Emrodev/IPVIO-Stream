package com.ipvio.stream

/**
 * T-235 (#104, #108): User-Agent for the player's stream requests. The player used to send none, so streams went out
 * with the Android default ("Dalvik/…") while the playlist was loaded with the VLC value; providers that accept only
 * the playlist's identifier answered every stream with 403. Now a stream gets the value of the playlist on the same
 * host: the VLC value, the app identifier when that playlist opted in (#90), the MAG value for a Stalker portal.
 * Other hosts (CDNs, local files) get the VLC default. Pure logic, no Android, testable.
 */
object PlayerUaLogic {

    /** A shown playlist: its stored address, whether it opted into the app identifier, and its own identifier (#507). */
    data class Source(val url: String, val native: Boolean, val custom: String = "")

    private val HOST = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://(?:[^/?#@]*@)?([^/:?#\\[\\]]+)")

    /** Host of an address in lower case, also for a stored Stalker login ("stalker:<portal>#mac=…"); null if none. */
    fun hostOf(url: String): String? {
        val u = url.trim()
        val plain = if (StalkerLogic.isSource(u)) u.substring("stalker:".length).substringBefore('#') else u
        return HOST.find(plain)?.groupValues?.get(1)?.lowercase()?.takeIf { it.isNotEmpty() }
    }

    /**
     * [sources] plus the backup servers of each server group ([groups]: `[main, backup1, …]`, as HostFailover keeps them).
     * After a failover the stream runs on a backup host; it gets the identifier of the playlist on the group's main server.
     */
    fun withBackups(sources: List<Source>, groups: List<List<String>>): List<Source> {
        val extra = groups.flatMap { g ->
            val main = g.firstOrNull()?.let { hostOf(it) } ?: return@flatMap emptyList()
            val src = sources.firstOrNull { hostOf(it.url) == main } ?: return@flatMap emptyList()
            g.drop(1).map { Source(it, src.native, src.custom) }
        }
        return sources + extra
    }

    /** User-Agent for one stream request [streamUrl], given the shown playlists [sources] (first match wins). */
    fun forStream(streamUrl: String, sources: List<Source>, appVersion: String): String {
        val host = hostOf(streamUrl) ?: return PlaylistUaLogic.VLC
        // T-628: an M3U list often streams from other hosts than its own. They get the own identifier when the shown
        // playlists name exactly one; with two different ones it is not clear whose stream it is.
        val src = sources.firstOrNull { hostOf(it.url) == host }
            ?: return sources.map { it.custom }.filter { it.isNotEmpty() }.distinct().singleOrNull() ?: PlaylistUaLogic.VLC
        if (StalkerLogic.isSource(src.url)) return StalkerLogic.UA
        return PlaylistUaLogic.pick(src.native, appVersion, src.custom)
    }
}
