package com.ipvio.stream

/** T-659: the playlist choice ([AreaSource.version]) and the shown playlists a categories page was built from. */
data class CatStamp(val areaVersion: Int, val sources: List<String>)

/** T-659: when the categories page has to be built again. Pure logic, no Android imports, covered by JVM tests. */
object CatRebuildLogic {
    /**
     * The request was built for another playlist choice or other shown playlists. false for a request without a stamp, and while
     * no playlist is shown (the list is being replaced): the page keeps what it has until the new one is there.
     */
    fun stale(builtFor: CatStamp?, areaVersion: Int, sources: List<String>): Boolean =
        builtFor != null && sources.isNotEmpty() && builtFor != CatStamp(areaVersion, sources)
}
