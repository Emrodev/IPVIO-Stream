package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class CatBundleLogicTest {
    private fun c(id: String) = Item(id, Kind.LIVE, "ch$id", null, "u$id", null, "g")

    @Test fun categoriesThatDifferOnlyByQualityBecomeOne() {
        val m = linkedMapOf(
            "PL| KANAŁY TVN PLAYER HD" to listOf(c("1"), c("2")),
            "PL| KANAŁY TVN PLAYER UHD" to listOf(c("3")),
            "PL| SPORTOWE" to listOf(c("4")),
        )
        val r = CatBundleLogic.merge(m)
        assertEquals(listOf("PL| KANAŁY TVN PLAYER", "PL| SPORTOWE"), r.keys.toList())
        assertEquals(3, r["PL| KANAŁY TVN PLAYER"]!!.size)
    }

    @Test fun qualityWordsGoEvenWhenACategoryStandsAlone() {
        val r = CatBundleLogic.merge(linkedMapOf("PL| FILMOWE HD/RAW" to listOf(c("1")), "PL| POLSKIE RAW vIP" to listOf(c("2"))))
        assertEquals(listOf("PL| FILMOWE", "PL| POLSKIE"), r.keys.toList())
    }
}
