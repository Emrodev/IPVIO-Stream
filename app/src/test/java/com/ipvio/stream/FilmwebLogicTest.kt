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

    @Test fun urls() {
        assertEquals("https://www.filmweb.pl/api/v1/film/628/rating", FilmwebLogic.ratingUrl(628, false))
        assertEquals("https://www.filmweb.pl/api/v1/serial/476848/rating", FilmwebLogic.ratingUrl(476848, true))
    }
}
