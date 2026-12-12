package com.ipvio.stream

import com.ipvio.stream.ClassifierLogic.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassifierLogicTest {
    @Test
    fun titleWithoutEntryIsNew() {
        assertEquals(State.NEW, ClassifierLogic.state(hasMeta = false, missed = false, countriesEmpty = false))
    }

    @Test
    fun storedNotFoundIsNotSearchedAgain() {
        val s = ClassifierLogic.state(hasMeta = false, missed = true, countriesEmpty = false)
        assertEquals(State.NOT_FOUND, s)
        assertFalse(ClassifierLogic.needsWork(s))
    }

    @Test
    fun entryWithoutCountryIsWorkedOnInTheSamePass() {
        val s = ClassifierLogic.state(hasMeta = true, missed = false, countriesEmpty = true)
        assertEquals(State.NO_COUNTRY, s)
        assertTrue(ClassifierLogic.needsWork(s))
    }

    @Test
    fun finishedEntryNeedsNoRequest() {
        val s = ClassifierLogic.state(hasMeta = true, missed = false, countriesEmpty = false)
        assertEquals(State.DONE, s)
        assertFalse(ClassifierLogic.needsWork(s))
    }

    @Test
    fun unchangedListHasNothingToDo() {
        val states = List(10_725) { State.DONE } + List(28) { State.NOT_FOUND }
        assertTrue(states.none { ClassifierLogic.needsWork(it) })
    }

    @Test
    fun countsAddUp() {
        val c = ClassifierLogic.counts(listOf(State.NEW, State.DONE, State.DONE, State.NO_COUNTRY, State.NOT_FOUND))
        assertEquals(ClassifierLogic.Counts(total = 5, done = 2, noCountry = 1, notFound = 1, new = 1), c)
    }

    @Test
    fun lineNamesEveryCountAndTheRequests() {
        val c = ClassifierLogic.Counts(total = 10, done = 7, noCountry = 1, notFound = 1, new = 1)
        assertEquals(
            "Genre detection end: 10 titles, 7 done, 1 without genres, 1 without country, 1 not found, 3 TMDB requests, 12 s",
            ClassifierLogic.line("end", c, requests = 3, ms = 12_400)
        )
        assertEquals(
            "Genre detection start: 10 titles, 7 done, 1 without genres, 1 without country, 1 not found",
            ClassifierLogic.line("start", c)
        )
    }

    @Test
    fun entryWhoseDetailsRequestFoundNothingIsNotAskedAgain() {
        val s = ClassifierLogic.state(hasMeta = true, missed = false, countriesEmpty = true, countryUnavailable = true)
        assertEquals(State.COUNTRY_UNAVAILABLE, s)
        assertFalse(ClassifierLogic.needsWork(s))
    }

    @Test
    fun markerIsIgnoredOnceTheEntryHasACountry() {
        val s = ClassifierLogic.state(hasMeta = true, missed = false, countriesEmpty = false, countryUnavailable = true)
        assertEquals(State.DONE, s)
    }

    @Test
    fun onlyADefiniteNothingIsMarked() {
        assertTrue(ClassifierLogic.lookupFailed(404, unusableBody = false))
        assertTrue(ClassifierLogic.lookupFailed(200, unusableBody = true))
        assertFalse(ClassifierLogic.lookupFailed(200, unusableBody = false))
        // no connection, rate limit and server errors are retried at the next start
        assertFalse(ClassifierLogic.lookupFailed(0, unusableBody = true))
        assertFalse(ClassifierLogic.lookupFailed(429, unusableBody = true))
        assertFalse(ClassifierLogic.lookupFailed(503, unusableBody = true))
    }

    @Test
    fun unavailableCountsAreReportedOnlyWhenThereAreSome() {
        val c = ClassifierLogic.counts(listOf(State.DONE, State.COUNTRY_UNAVAILABLE, State.NO_COUNTRY))
        assertEquals(1, c.countryUnavailable)
        assertEquals(1, c.noCountry)
        assertEquals(
            "Genre detection end: 3 titles, 1 done, 0 without genres, 1 without country, 0 not found, 1 country unavailable",
            ClassifierLogic.line("end", c)
        )
    }

    @Test
    fun unavailableTitlesAreNotWorkedOnWhileNoCountryOnesAre() {
        val states = listOf(State.COUNTRY_UNAVAILABLE, State.NO_COUNTRY, State.NEW, State.DONE)
        assertEquals(2, states.count { ClassifierLogic.needsWork(it) })
    }
}
