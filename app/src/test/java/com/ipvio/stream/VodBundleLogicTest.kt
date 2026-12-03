package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class VodBundleLogicTest {
    private fun m(id: String, t: String, y: Int?, q: String? = null, added: Long = 0) =
        Item(id, Kind.MOVIE, t, y, "http://x/$id", null, "g", quality = q, added = added)

    @Test fun sameMovieDifferentQualities_bestFirst() {
        val movies = listOf(m("1", "Dune", 2021), m("2", "NF - Dune 4K", 2021, "4K"), m("3", "Dune FHD", 2021, "FHD"))
        val r = VodBundleLogic.bundle(movies)
        assertEquals(listOf("2"), r.list.map { it.id })
        assertEquals(listOf("2", "1", "3"), MovieSourceIndex.build(movies).alternatives(r.list.single()).map { it.id })
    }

    @Test fun differentYearsAndTitlesStayApart() {
        val r = VodBundleLogic.bundle(listOf(m("1", "Dune", 2021), m("2", "Dune", 1984), m("3", "Dune: Part Two", 2024)))
        assertEquals(listOf("1", "2", "3"), r.list.map { it.id })
        assertEquals(r.list.map { it.added }, r.list.map(r::addedAt))
    }

    @Test fun recentlyAddedRowShowsTheBestQualityAtTheNewestVariantsDate() {
        val uhd = m("uhd", "Dune", 2021, "4K", added = 10)
        val hd = m("hd", "Dune", 2021, "HD", added = 30)
        val other = m("other", "Arrival", 2016, added = 20)
        val movies = listOf(uhd, other, hd)

        val bundle = VodBundle.of(movies)
        val row = RecentSortLogic.newestN(bundle.list, 2, bundle::addedAt)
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

    @Test fun conflictingIdsStaySeparateAndYearlessCopiesGroupAcrossPlaylists() {
        val one = m("one", "Title", 2020).copy(tmdb = 1)
        val two = m("two", "Title 4K", 2020).copy(tmdb = 2, src = 1)
        val ambiguous = m("unknown", "Title HD", 2020).copy(src = 2)
        val yearless = m("yearless", "Other", null)
        val otherSource = m("other", "Other", null).copy(src = 1)
        val all = listOf(one, two, ambiguous, yearless, otherSource)
        assertEquals(listOf(one, two, ambiguous, yearless), VodBundleLogic.bundle(all).list)
        val index = MovieSourceIndex.build(all)
        assertEquals(listOf(ambiguous), index.alternatives(ambiguous))
        assertEquals(listOf(yearless, otherSource), index.alternatives(yearless))
    }

    @Test fun christmasEntryWithoutYearJoinsItsOnlyDatedVersion() {
        val dated = m("dated", "The Christmas Switch", 2014, "4K")
        val missing = m("missing", "The Christmas Switch FHD", null, "FHD").copy(src = 1)
        val films = listOf(missing, dated)
        assertEquals(listOf(dated), VodBundleLogic.bundle(SeasonLogic.xmas(films)).list)
        assertEquals(listOf(dated, missing), MovieSourceIndex.build(films).alternatives(dated))
    }

    @Test fun missingYearDoesNotJoinOneOfTwoFilmsWithTheSameName() {
        val earlier = m("earlier", "Christmas in Love", 2004)
        val later = m("later", "Christmas in Love", 2018)
        val missing = m("missing", "Christmas in Love FHD", null, "FHD").copy(src = 1)
        val films = listOf(earlier, missing, later)
        assertEquals(films, VodBundleLogic.bundle(films).list)
        assertEquals(listOf(missing), MovieSourceIndex.build(films).alternatives(missing))
    }

    @Test fun christmasAliasesShareCachedTmdbIdAndKeepProviderIdPriority() {
        val palacePl = m("palace-pl", "Gwiazdka w pałacu", null, "FHD")
        val palaceEn = m("palace-en", "Christmas at the Palace", 2018, "4K").copy(src = 1)
        val dogPl = m("dog-pl", "O psie, który uratował święta", null, "FHD")
        val dogEn = m("dog-en", "The Dog Who Saved Christmas", 2009, "4K").copy(src = 1)
        val other = m("other", "Christmas in Love", 2018).copy(tmdb = 3)
        val films = SeasonLogic.xmas(listOf(palacePl, palaceEn, dogPl, dogEn, other))
        val cachedId: (Item) -> Int = { if (it.id.startsWith("dog")) 2 else 1 }
        assertEquals(listOf(palaceEn, dogEn, other), VodBundleLogic.bundle(films, cachedId = cachedId).list)
        val index = MovieSourceIndex.build(films, cachedId = cachedId)
        assertEquals(listOf(palaceEn, palacePl), index.alternatives(palaceEn))
        assertEquals(index.alternatives(palaceEn), MovieSourcesLogic.scan(palaceEn, films, cachedId))
        assertEquals(listOf(dogEn, dogPl), index.alternatives(dogEn))
    }

    @Test(expected = java.util.concurrent.CancellationException::class)
    fun cancelledGroupingStopsDuringIdentityConstruction() {
        VodBundleLogic.bundle(listOf(m("1", "Dune", 2021)), checkpoint = {
            throw java.util.concurrent.CancellationException()
        })
    }
}
