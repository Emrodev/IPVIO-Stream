package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

/** T-787: the saved Kids list. */
class KidsSnapshotLogicTest {
    private val mark = SmartCatPrefsLogic.MarkKey("kids", "MOVIE|a")

    private fun parts(
        profile: Int = 1, age: Int = 6, unrated: Boolean = false, allowed: Boolean = true, live: List<String> = listOf("1", "2"),
        marks: Map<Any, String> = mapOf(mark to "OUT"), country: String = "US", private: Set<String> = setOf("a", "b"),
        parental: Boolean = false, sources: List<Any> = listOf(listOf(7, setOf("de", "tr")))
    ): List<Any?> = listOf(profile, age, unrated, allowed, live, marks, country, private, parental, sources)

    @Test fun theSameSettingsGiveTheSameHeader() {
        assertEquals(KidsSnapshotLogic.header(parts()), KidsSnapshotLogic.header(parts(private = linkedSetOf("b", "a"), sources = listOf(listOf(7, linkedSetOf("tr", "de"))))))
    }

    @Test fun everySettingThatDecidesAboutTitlesChangesTheHeader() {
        val base = KidsSnapshotLogic.header(parts())
        listOf(
            parts(profile = 2), parts(age = 0), parts(unrated = true), parts(allowed = false), parts(live = listOf("1")),
            parts(marks = emptyMap()), parts(marks = mapOf(mark to "IN")), parts(country = "DE"), parts(private = setOf("a")),
            parts(parental = true), parts(sources = listOf(listOf(7, setOf("de")))), parts(sources = listOf(listOf(8, setOf("de", "tr"))))
        ).forEach { assertNotEquals(it.toString(), base, KidsSnapshotLogic.header(it)) }
    }

    @Test fun theHeaderSurvivesTheFile() {
        val url = "http://example.invalid/list"
        val items = listOf(
            Item("m", Kind.MOVIE, "Movie", 2000, "http://example.invalid/m", null, "Action"),
            Item("l", Kind.LIVE, "Channel", null, "http://example.invalid/l", null, "News")
        )
        val header = KidsSnapshotLogic.header(parts())
        val out = ByteArrayOutputStream()
        PlaylistCacheIO.write(out, url, items, emptyList(), emptyMap(), hidden = header)
        val read = PlaylistCacheIO.read(out.toByteArray().inputStream(), url, emptySet())!!
        assertEquals(header, read.hidden)
        assertEquals(listOf("m", "l"), read.items.map { it.id })
    }

    @Test fun onlyAFullyBuiltListReplacesTheSavedOne() {
        assertTrue(KidsSnapshotLogic.isFinal(listEmpty = false, loading = false, indexReady = true, failed = false))
        assertFalse(KidsSnapshotLogic.isFinal(listEmpty = true, loading = false, indexReady = true, failed = false))
        assertFalse(KidsSnapshotLogic.isFinal(listEmpty = false, loading = true, indexReady = true, failed = false))
        assertFalse(KidsSnapshotLogic.isFinal(listEmpty = false, loading = false, indexReady = false, failed = false))
        assertFalse(KidsSnapshotLogic.isFinal(listEmpty = false, loading = false, indexReady = true, failed = true))
    }

    @Test fun aSeriesOrAPortalTitleWaitsForThePlaylist() {
        assertTrue(KidsSnapshotLogic.opensAtOnce(series = false, url = "https://example.invalid/movie/1.mp4"))
        assertFalse(KidsSnapshotLogic.opensAtOnce(series = true, url = "http://example.invalid/series/1"))
        assertFalse(KidsSnapshotLogic.opensAtOnce(series = false, url = ""))
        assertFalse(KidsSnapshotLogic.opensAtOnce(series = false, url = "ffrt http://localhost/ch/1"))
    }

    @Test fun aCellKeepsItsKeyWhenTitlesComeInBeforeIt() {
        assertEquals(listOf("a#0", "b#0", "a#1"), KidsSnapshotLogic.keys(listOf("a", "b", "a")))
        assertEquals(listOf("new#0", "a#0", "b#0"), KidsSnapshotLogic.keys(listOf("new", "a", "b")))
    }

    @Test fun theFileGoesWithItsPlaylistAndItsProfile() {
        val name = KidsSnapshotLogic.fileName(-42, 3)
        assertTrue(HomeSnapshotLogic.isSnapshotFile(name))
        assertTrue(HomeSnapshotLogic.isSnapshotFile("$name.tmp"))
        assertTrue(HomeSnapshotLogic.isProfileFile(name, 3))
        assertFalse(HomeSnapshotLogic.isProfileFile(name, 1))
        assertFalse(HomeSnapshotLogic.isSnapshotFile("pl_-42.gz"))
    }
}
