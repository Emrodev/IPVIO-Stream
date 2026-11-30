package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FilmwebLogicTest {
    private val body = """[{"id":628,"title":"Matrix","year":1999,"type":"film"},{"id":476848,"title":"Gra o tron","year":2011,"type":"serial"}]"""

    @Test fun pick_needsTheSameNameKindAndYear() {
        val hits = FilmwebLogic.hits(body)
        assertEquals(2, hits.size)
        assertEquals(628, FilmwebLogic.pick(hits, "PL: Matrix", 1999, false)?.id)
        assertEquals(476848, FilmwebLogic.pick(hits, "Gra o tron", null, true)?.id)
        assertNull("wrong year", FilmwebLogic.pick(hits, "Matrix", 2021, false))
        assertNull("movie asked, only a series fits", FilmwebLogic.pick(hits, "Gra o tron", 2011, false))
        assertNull("other title", FilmwebLogic.pick(hits, "Incepcja", 2010, false))
    }

    @Test fun rating_isRoundedToOneDecimal() {
        assertEquals(7.6, FilmwebLogic.rating("""{"rate":7.63,"count":12}""")!!, 0.001)
        assertNull(FilmwebLogic.rating("""{"count":0}"""))
        assertNull(FilmwebLogic.rating(null))
    }

    @Test fun liveSearch_usesMatchedTitleAndChecksMissingYears() {
        val hits = FilmwebLogic.hits("""{"searchHits":[
            {"id":531081,"type":"film","matchedTitle":"Matrix"},
            {"id":628,"type":"film","matchedTitle":"Matrix"},
            {"id":151046,"type":"serial","matchedTitle":"Matrix"}
        ]}""")
        val years = mapOf(531081 to 2000, 628 to 1999, 151046 to 1993)
        assertEquals("Matrix", FilmwebLogic.searchTitle("PL: Matrix (1999)"))
        assertEquals(1999, FilmwebLogic.infoYear("""{"title":"Matrix","year":1999}"""))
        assertEquals(628, FilmwebLogic.pick(hits, "PL: Matrix (1999)", 1999, false) { years[it.id] }?.id)
        assertNull(FilmwebLogic.pick(hits, "Matrix", 2021, false) { years[it.id] })
        assertNull(FilmwebLogic.pick(hits, "Matrix", 1999, false))
    }

    @Test fun seriesRating_usesFilmEndpointAndIgnoresNonTitles() {
        val hits = FilmwebLogic.hits("""{"searchHits":[
            {"id":18,"type":"world","matchedTitle":"Game of Thrones"},
            {"id":476848,"type":"serial","matchedTitle":"Game of Thrones"}
        ]}""")
        val series = FilmwebLogic.pick(hits, "Game of Thrones", null, true)!!
        assertEquals(476848, series.id)
        assertNull(FilmwebLogic.pick(hits, "Game of Thrones", null, false))
        assertEquals("https://www.filmweb.pl/api/v1/serial/476848/info", FilmwebLogic.infoUrl(series.id, true))
        assertEquals("https://www.filmweb.pl/api/v1/film/476848/rating", FilmwebLogic.ratingUrl(series.id))
        assertEquals("https://www.filmweb.pl/api/v1/film/628/rating", FilmwebLogic.ratingUrl(628))
    }
}
