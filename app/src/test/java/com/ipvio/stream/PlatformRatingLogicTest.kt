package com.ipvio.stream

import com.ipvio.stream.PlatformRatingLogic.Platform
import com.ipvio.stream.PlatformRatingLogic.Ref
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-771: ratings of one platform for sorting and filtering. */
class PlatformRatingLogicTest {
    private fun refs(n: Int) = (1..n).map { Ref(false, it, null) }

    @Test fun aPlatformIsOfferedOnlyWithItsKey() {
        assertEquals(emptyList<Platform>(), PlatformRatingLogic.offered(false, false, false))
        assertEquals(listOf(Platform.TMDB), PlatformRatingLogic.offered(true, false, false))
        assertEquals(listOf(Platform.IMDB, Platform.TOMATOES), PlatformRatingLogic.offered(false, true, false))
        assertEquals(Platform.entries - Platform.TMDB, PlatformRatingLogic.offered(false, false, true))
    }

    @Test fun mdbListIsNotAskedForTmdbOrWithoutItsKey() {
        assertTrue(PlatformRatingLogic.asksMdbList(Platform.LETTERBOXD, true))
        assertFalse(PlatformRatingLogic.asksMdbList(Platform.TMDB, true))
        assertFalse(PlatformRatingLogic.asksMdbList(Platform.IMDB, false))
    }

    @Test fun ownRatingsAreReadOn0To100() {
        assertEquals(78, PlatformRatingLogic.ownScore(Platform.IMDB, "7,8", null, null))
        assertEquals(87, PlatformRatingLogic.ownScore(Platform.TOMATOES, null, "87%", null))
        assertEquals(64, PlatformRatingLogic.ownScore(Platform.TMDB, null, null, 6.4))
        assertNull(PlatformRatingLogic.ownScore(Platform.IMDB, "N/A", "87%", 6.4))
        assertNull(PlatformRatingLogic.ownScore(Platform.TRAKT, "7.8", "87%", 6.4))
    }

    @Test fun thresholdsFollowTheScaleOfThePlatform() {
        for (p in Platform.entries) assertEquals(6, PlatformRatingLogic.thresholdLabels(p, "All").size)
        assertEquals("≥ 7", PlatformRatingLogic.thresholdLabels(Platform.IMDB, "All")[3])
        assertEquals("≥ 3.5", PlatformRatingLogic.thresholdLabels(Platform.LETTERBOXD, "All")[3])
        assertEquals("≥ 70", PlatformRatingLogic.thresholdLabels(Platform.METACRITIC, "All")[3])
    }

    @Test fun aStoredLineComesBack() {
        val e = PlatformRatingLogic.Entry(5L, listOf(80, null, null, 74, 76, null, 78))
        assertEquals("m:1" to e, PlatformRatingLogic.decodeLine(PlatformRatingLogic.encodeLine("m:1", e)))
        assertNull(PlatformRatingLogic.decodeLine(PlatformRatingLogic.encodeHeader()))
        assertNull(PlatformRatingLogic.decodeLine("m:1\tx\t1"))
        assertEquals(Platform.entries.size, PlatformRatingLogic.decodeLine("m:1\t5\t80")!!.second.scores.size)
    }

    @Test fun ratedTitlesStayLongerThanUnratedOnes() {
        val day = 24L * 60 * 60 * 1000
        val rated = PlatformRatingLogic.Entry(0, listOf(80))
        val none = PlatformRatingLogic.Entry(0, listOf(null))
        assertTrue(PlatformRatingLogic.fresh(rated, 13 * day))
        assertFalse(PlatformRatingLogic.fresh(rated, 14 * day))
        assertFalse(PlatformRatingLogic.fresh(none, 3 * day))
        assertFalse(PlatformRatingLogic.fresh(rated, -1))
    }

    @Test fun aRefUsesTheTmdbIdFirstAndNeedsOneId() {
        assertEquals("m:5", PlatformRatingLogic.ref(false, 5, "tt0111161")!!.key)
        assertEquals("si:tt0111161", PlatformRatingLogic.ref(true, 0, "tt0111161")!!.key)
        assertNull(PlatformRatingLogic.ref(false, -1, "x"))
    }

    @Test fun oneRequestHoldsOneKindAndOneIdType() {
        val todo = listOf(Ref(false, 1, null), Ref(true, 2, null), Ref(false, 0, "tt0111161"), Ref(false, 3, null))
        assertEquals(listOf("m:1", "m:3"), PlatformRatingLogic.batches(todo, 200).map { it.key })
        assertEquals(200, PlatformRatingLogic.batches(refs(450), 200).size)
    }

    @Test fun theBodyHoldsNumbersForTmdbAndTextForImdb() {
        assertEquals("""{"ids":[1,2]}""", PlatformRatingLogic.batchBody(refs(2)))
        assertEquals("""{"ids":["tt0111161"]}""", PlatformRatingLogic.batchBody(listOf(Ref(false, 0, "tt0111161"))))
    }

    @Test fun theAddressNeedsAKeyAndCleansIt() {
        assertNull(PlatformRatingLogic.batchUrl(true, false, " "))
        assertEquals("https://api.mdblist.com/tmdb/show/?apikey=abc", PlatformRatingLogic.batchUrl(true, true, "a&b/c"))
    }

    @Test fun aBatchAnswerGivesTheScoresOfTheAskedTitles() {
        val body = """[{"ids":{"tmdb":1},"ratings":[{"source":"imdb","value":8.2,"score":82},{"source":"letterboxd","value":4.1,"score":null},
            {"source":"popcorn","value":91},{"source":"mdblist","score":85},{"source":"trakt","value":null,"score":null}]},
            {"ids":{"tmdb":2},"ratings":[]},{"ids":{"tmdb":99},"ratings":[]}]"""
        val got = PlatformRatingLogic.parseBatch(body, refs(3))!!
        assertEquals(setOf("m:1", "m:2"), got.keys)
        val one = PlatformRatingLogic.Entry(0, got.getValue("m:1"))
        assertEquals(82, one.score(Platform.IMDB))
        assertEquals(82, one.score(Platform.LETTERBOXD))
        assertEquals(91, one.score(Platform.AUDIENCE))
        assertNull(one.score(Platform.TRAKT))
        assertFalse(PlatformRatingLogic.Entry(0, got.getValue("m:2")).rated)
        assertNull(PlatformRatingLogic.parseBatch("""{"error":"x"}""", refs(1)))
        assertNull(PlatformRatingLogic.parseBatch("""[{"id":1}]""", refs(1)))
        assertEquals(emptyMap<String, List<Int?>>(), PlatformRatingLogic.parseBatch("[]", refs(1)))
    }

    @Test fun anAnswerCutToTenIsRecognised() {
        val asked = refs(50)
        assertTrue(PlatformRatingLogic.cutToSmall(asked, asked.take(10).map { it.key }.toSet()))
        assertFalse(PlatformRatingLogic.cutToSmall(asked, asked.takeLast(10).map { it.key }.toSet()))
        assertFalse(PlatformRatingLogic.cutToSmall(asked, asked.take(11).map { it.key }.toSet()))
        assertFalse(PlatformRatingLogic.cutToSmall(refs(10), refs(10).map { it.key }.toSet()))
    }

    @Test fun theDailyBudgetStartsAgainOnANewDay() {
        assertEquals(PlatformRatingLogic.DAILY_REQUESTS, PlatformRatingLogic.left(1, 300, 2))
        assertEquals(0, PlatformRatingLogic.left(2, 300, 2))
        assertEquals(299, PlatformRatingLogic.left(2, 1, 2))
    }

    @Test fun theMinimumLeavesOutTitlesWithoutTheRating() {
        assertTrue(PlatformRatingLogic.atLeast(70, 7.0))
        assertFalse(PlatformRatingLogic.atLeast(69, 7.0))
        assertFalse(PlatformRatingLogic.atLeast(null, 5.0))
        assertTrue(PlatformRatingLogic.atLeast(null, 0.0))
    }
}
