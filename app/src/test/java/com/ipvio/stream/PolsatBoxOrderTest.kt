package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class PolsatBoxOrderTest {
    @Test fun usesFirstSatellitePositionAndMatchesOnlyAvailableStations() {
        val raw = station("raw", "PL| Zoom TV ᴿᴬᵂ")
        val hd = station("hd", "PL: Zoom TV HD")
        val channels = listOf(
            station("tvn24bis", "PL: TVN24 BIS HD"), station("tvn", "TVN FHD"), raw,
            station("hidden", "PL: Polsat News", group = "PL| Hidden UHD"),
            station("tvp", "TVP1"), station("polsat", "Polsat ᵁᴴᴰ 50 FPS"),
            station("tv4", "TV 4 HD"), hd, station("tvpHD", "TVP HD FHD"),
            station("foreign", "DE: Eurosport 1"), station("cnn", "EN: CNN"),
            station("unmatched", "Zoom TV Kino"), station("timeshift", "Polsat +1"),
        )

        val ordered = PolsatBoxOrder.channels(channels, setOf("PL| Hidden"))
        assertEquals(listOf("polsat", "tv4", "tvp", "tvn", "tvn24bis", "hd", "raw", "tvpHD", "cnn"), ordered.map { it.id })
        assertEquals(listOf(hd, raw), LiveBundleLogic.bundle(ordered).variants.getValue(hd.id))
    }

    private fun station(id: String, title: String, group: String = "General"): Item =
        Item(id, Kind.LIVE, title, null, "https://example.org/live/$id", null, group)
}
