package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class VodBundleLogicTest {
    private fun m(id: String, t: String, y: Int?, q: String? = null) = Item(id, Kind.MOVIE, t, y, "http://x/$id", null, "g", quality = q)

    @Test fun sameMovieDifferentQualities_bestFirst() {
        val r = VodBundleLogic.bundle(listOf(m("1", "Dune", 2021), m("2", "NF - Dune 4K", 2021, "4K"), m("3", "Dune FHD", 2021, "FHD")))
        assertEquals(listOf("2"), r.list.map { it.id })
        assertEquals(listOf("2", "3", "1"), r.variants["2"]!!.map { it.id })
    }

    @Test fun differentYearsAndTitlesStayApart() {
        val r = VodBundleLogic.bundle(listOf(m("1", "Dune", 2021), m("2", "Dune", 1984), m("3", "Dune: Part Two", 2024)))
        assertEquals(listOf("1", "2", "3"), r.list.map { it.id })
        assertEquals(0, r.variants.size)
    }
}
