package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class VodBundleLogicTest {
    private fun m(id: String, t: String, y: Int?, q: String? = null, added: Long = 0) =
        Item(id, Kind.MOVIE, t, y, "http://x/$id", null, "g", quality = q, added = added)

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

    @Test fun recentlyAddedRowShowsTheBestQualityAtTheNewestVariantsDate() {
        val uhd = m("uhd", "Dune", 2021, "4K", added = 10)
        val hd = m("hd", "Dune", 2021, "HD", added = 30)
        val other = m("other", "Arrival", 2016, added = 20)
        val movies = listOf(uhd, other, hd)

        val row = VodBundle.newest(movies, 2)
        assertEquals(listOf(uhd, other), row)
        assertEquals(listOf(uhd, hd), MovieSourceIndex.build(movies).alternatives(uhd))

        val catalogue = VodBundle.of(movies)
        assertEquals(row, RecentSortLogic.newestFirst(catalogue.list, catalogue::addedAt))
    }

    @Test fun combinesTmdbAliasesAndJoinsAnUnambiguousTitleWithoutId() {
        val main = m("a", "The Fugitive 4K", 1993, "4K").copy(tmdb = 5503)
        val translated = m("b", "Ścigany", 1993, "FHD").copy(src = 1, tmdb = 5503, group = "Action")
        val fallback = m("c", "EN - The Fugitive HD", 1993, "HD").copy(src = 2)
        val otherFilm = m("d", "The Fugitive", 1947).copy(src = 1)
        val all = listOf(main, translated, fallback, otherFilm)

        assertEquals(listOf(main, otherFilm), VodBundleLogic.bundle(all).list)
        assertEquals(listOf(translated, otherFilm), VodBundleLogic.bundle(all.filter { it.src == 1 }).list)
        assertEquals(listOf(translated, main, fallback), MovieSourceIndex.build(all).alternatives(translated))
    }

    @Test fun conflictingIdsAndYearlessTitlesStaySeparateAcrossPlaylists() {
        val one = m("one", "Title", 2020).copy(tmdb = 1)
        val two = m("two", "Title 4K", 2020).copy(tmdb = 2, src = 1)
        val ambiguous = m("unknown", "Title HD", 2020).copy(src = 2)
        val yearless = m("yearless", "Other", null)
        val otherSource = m("other", "Other", null).copy(src = 1)
        val all = listOf(one, two, ambiguous, yearless, otherSource)
        assertEquals(all, VodBundleLogic.bundle(all).list)
        assertEquals(listOf(ambiguous), MovieSourceIndex.build(all).alternatives(ambiguous))
    }
}
