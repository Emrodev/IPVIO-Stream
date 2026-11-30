package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class LiveBundleLogicTest {
    @Test fun qualityGroupsAndStreamsKeepTheBestVariantFirst() {
        val raw = channel("raw", "TVN24 RAW", "Informacyjne HD/RAW").copy(quality = "HD")
        val hd = channel("hd", "TVN24 HD", "Informacyjne HD/RAW").copy(quality = "4K")
        val uhd = channel("uhd", "TVN24 UHD", "Informacyjne UHD")
        val other = channel("bis", "TVN24 BIS HD", "Informacyjne UHD")
        val groups = CatBundleLogic.merge(listOf(raw, hd, uhd, other).groupBy { it.group })
        assertEquals(listOf("Informacyjne"), groups.keys.toList())

        val bundled = LiveBundleLogic.bundle(groups.getValue("Informacyjne"))
        assertEquals(listOf(uhd, other), bundled.list)
        assertEquals(listOf("UHD", "HD", "RAW"), bundled.variants.getValue(uhd.id).map(LiveBundleLogic::variantLabel))
        assertEquals("TVN24", LiveBundleLogic.displayName("TVN24 [UHD]"))
        assertEquals(listOf(raw, other), LiveBundleLogic.withVariant(bundled.list, uhd, raw))
    }

    private fun channel(id: String, title: String, group: String): Item =
        Item(id, Kind.LIVE, title, null, "https://example.org/live/$id", null, group)
}
