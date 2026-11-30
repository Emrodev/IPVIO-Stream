package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FilmwebLogicTest {
    @Test fun sameTitleWithUnknownYearHasSeparateMovieAndSeriesRatings() {
        val movie = FilmwebLogic.cacheKey(Kind.MOVIE, "Limitless", null)
        val series = FilmwebLogic.cacheKey(Kind.SERIES, "Limitless", null)
        val ratings = mapOf(movie to 7.4, series to 7.9)
        assertEquals(7.4, ratings[movie]!!, 0.001)
        assertEquals(7.9, ratings[series]!!, 0.001)
        assertEquals(movie, FilmwebLogic.cacheKey(Kind.MOVIE, "PL: Limitless", null))
    }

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

    @Test fun preview_parsesPublicMovieAndSeriesFields() {
        assertEquals("https://www.filmweb.pl/api/v1/film/476848/preview", FilmwebLogic.previewUrl(476848))
        val movie = FilmwebLogic.preview("""{"id":628,"year":1999,"duration":136,
            "plotOrDescriptionSynopsis":"Polish synopsis","plot":{"synopsis":"Other synopsis"},
            "genres":[{"name":{"text":"Akcja"}}],"directors":[{"name":"Lilly Wachowski"}],
            "mainCast":[{"name":"Keanu Reeves"}],"poster":{"path":"/06/28/628/7685907_1.${'$'}.jpg"},
            "coverPhoto":{"photo":{"sourcePath":"/06/28/628/406064_4.${'$'}.jpg"}}}""", 628)!!
        assertEquals("Polish synopsis", movie.overview)
        assertEquals(1999, movie.year)
        assertEquals(136, movie.runtime)
        assertEquals(listOf("Akcja"), movie.genres)
        assertEquals(listOf("Lilly Wachowski"), movie.directors)
        assertEquals(listOf("Keanu Reeves"), movie.cast)
        assertEquals("https://fwcdn.pl/fph/06/28/628/406064_4.1.jpg", movie.backdrop)
        assertEquals("https://fwcdn.pl/fpo/06/28/628/7685907_1.3.jpg", movie.poster)
    }

    @Test fun preview_requiresMatchedIdAndAcceptsOnlyFilmwebImagePaths() {
        val series = """{"id":476848,"plot":{"synopsis":"Series synopsis"},"duration":0,
            "poster":{"path":"https://example.org/image.jpg"},
            "coverPhoto":{"photo":{"sourcePath":"/01/../../image.${'$'}.jpg"},
                "mobilePath":"/68/48/476848/14548.${'$'}.jpg"}}"""
        assertNull(FilmwebLogic.preview(series, 628))
        assertNull(FilmwebLogic.preview("invalid response", 476848))
        val preview = FilmwebLogic.preview(series, 476848)!!
        assertEquals("Series synopsis", preview.overview)
        assertEquals("https://fwcdn.pl/fcp/68/48/476848/14548.1.jpg", preview.backdrop)
        assertNull(preview.poster)
        assertNull(preview.runtime)
    }

    @Test fun preview_fallsBackPerFieldAndKeepsTmdbScoreAlongsideFilmweb() {
        val tmdb = Meta(603, false, "tmdb-poster", "tmdb-backdrop", "TMDB synopsis", 8.2, "1999",
            genres = listOf("Action"), runtime = 136, imdbRating = "8.7", trailerKey = "youtube")
        val filmweb = FilmwebLogic.Preview("Polish synopsis", "fw-backdrop", "fw-poster", null, null,
            emptyList(), emptyList(), emptyList())
        val visible = filmwebPreviewMeta(filmweb, tmdb, false)
        assertEquals(tmdb.copy(overview = "Polish synopsis"), visible)
        assertEquals(tmdb, filmwebPreviewMeta(null, tmdb, false))
        assertNull(filmwebPreviewMeta(filmweb, null, false)?.rating)
        assertEquals(8.2, previewStarRating(visible, showTmdb = true)!!, 0.001)
        assertNull(previewStarRating(visible, showTmdb = false))
        assertEquals(listOf("fw-backdrop", "tmdb-backdrop", "fw-poster", "tmdb-poster"),
            previewArtwork(filmweb, tmdb.backdrop, tmdb.poster))
        assertEquals(listOf("tmdb-backdrop", "tmdb-poster"), previewArtwork(null, tmdb.backdrop, tmdb.poster))
    }

    @Test fun trailerPages_keepPublicTrailersAndRemoveDuplicates() {
        val html = """<a href="/video/Zwiastun/Matrix+Zwiastun+nr+1-11514">Trailer</a>
            <a href="/video/Zwiastun/Matrix+Zwiastun+nr+1-11514#komentarze">Comments</a>
            <a href="/video/Zwiastun/Gra+o+tron+polski%2C-49393">Another trailer</a>
            <a href="/video/Reportaz/Example-459">Report</a>
            <a href="https://example.org/video/Zwiastun/Example-100">External</a>"""
        assertEquals(listOf("https://www.filmweb.pl/video/Zwiastun/Matrix+Zwiastun+nr+1-11514",
            "https://www.filmweb.pl/video/Zwiastun/Gra+o+tron+polski%2C-49393"), FilmwebLogic.trailerPages(html))
        assertEquals("https://www.filmweb.pl/film/Matrix-1999-628/video",
            FilmwebLogic.videosUrl(FilmwebLogic.Hit(628, "Matrix", null, "film"), 1999, false))
    }

    @Test fun trailerMedia_readsThePublicMp4FromOpenGraph() {
        val video = "https://fwcdn.pl/video/2/43202/transcoded_43202_360p_mp4.mp4"
        val html = """<meta property="og:image" content="$video">
            <meta content='https://fwcdn.pl.example/video/2/t.mp4' property='og:video'>
            <meta content="$video" property="og:video:secure_url">"""
        assertEquals(video, FilmwebLogic.trailerMedia(html))
        assertNull(FilmwebLogic.trailerMedia("""<meta property="og:video" content="http://fwcdn.pl/video/t.mp4">"""))
        assertNull(FilmwebLogic.trailerMedia("""<meta property="og:image" content="$video">"""))
    }
}
