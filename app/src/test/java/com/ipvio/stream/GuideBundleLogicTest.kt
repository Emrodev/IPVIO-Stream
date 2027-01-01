package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-764 (#695): the TV guide combines the qualities of one channel like Live TV. */
class GuideBundleLogicTest {
    private fun ch(title: String, group: String = "SPORTS") =
        Item(title, Kind.LIVE, title, null, "http://x/$title", null, group, lang = "de")
    private val sd = ch("ESPN SD")
    private val hd = ch("ESPN HD")
    private val fhd = ch("ESPN FHD")
    private val cnn = ch("CNN HD")
    private val all = listOf(sd, hd, cnn, fhd)
    private fun titles(l: List<Item>) = l.map { it.title }
    private val noArchive: (Item) -> Int = { 0 }

    @Test fun oneRowPerChannelAsInLiveTv() {
        val r = GuideBundleLogic.rows(LiveBundleLogic.bundle(all), "CNN HD", noArchive)
        assertEquals(titles(LiveBundleLogic.bundle(all).list), titles(r.list))
        assertEquals(listOf("ESPN FHD", "CNN HD"), titles(r.list))
        assertTrue(r.programs.isEmpty())
    }

    @Test fun thePlayingQualityTakesThePlaceOfItsRow() {
        val r = GuideBundleLogic.rows(LiveBundleLogic.bundle(all), "ESPN SD", noArchive)
        assertEquals(listOf("ESPN SD", "CNN HD"), titles(r.list))
    }

    @Test fun aListWithoutDuplicatesStaysTheSameObject() {
        val bundled = LiveBundleLogic.bundle(listOf(hd, cnn))
        assertSame(bundled.list, GuideBundleLogic.rows(bundled, "CNN HD", noArchive).list)
    }

    @Test fun aRowWithoutArchiveShowsThatOfTheQualityWithTheLongestOne() {
        val days = mapOf("ESPN SD" to 7, "ESPN HD" to 3)
        val r = GuideBundleLogic.rows(LiveBundleLogic.bundle(all), "CNN HD") { days[it.id] ?: 0 }
        assertEquals("ESPN FHD", r.list[0].title)
        assertEquals(mapOf("ESPN FHD" to sd), r.programs)
    }

    @Test fun aRowWithItsOwnArchiveKeepsIt() {
        val days = mapOf("ESPN FHD" to 1, "ESPN SD" to 7)
        assertTrue(GuideBundleLogic.rows(LiveBundleLogic.bundle(all), "CNN HD") { days[it.id] ?: 0 }.programs.isEmpty())
    }

    @Test fun theCursorFindsTheRowItsChannelWasCombinedInto() {
        val b = LiveBundleLogic.bundle(all)
        assertEquals(0, GuideBundleLogic.rowOf(b.list, b.variants, "ESPN SD"))
        assertEquals(1, GuideBundleLogic.rowOf(b.list, b.variants, "CNN HD"))
        assertEquals(-1, GuideBundleLogic.rowOf(b.list, b.variants, "BBC"))
    }

    @Test fun favoritesAndOwnListsAreNotCombinedAsCurrentList() {
        val favorites = listOf(sd, hd, cnn)
        assertTrue(GuideBundleLogic.handPicked(listOf(hd, sd), listOf(favorites)))
        assertTrue(GuideBundleLogic.handPicked(favorites, listOf(listOf(fhd), favorites)))
        assertFalse(GuideBundleLogic.handPicked(all, listOf(favorites)))
        assertFalse(GuideBundleLogic.handPicked(all, emptyList()))
    }
}
