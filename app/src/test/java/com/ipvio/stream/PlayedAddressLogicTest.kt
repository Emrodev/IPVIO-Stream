package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayedAddressLogicTest {
    private val a = "stalker://1/live/a"
    private val b = "stalker://1/live/b"
    private val addressA = "http://server.example.invalid/a.ts?token=1"

    @Test fun afterAZapTheChannelBeforeDoesNotFit() {
        assertTrue(PlayedAddressLogic.fits(a, resolvedFor = a))
        assertFalse(PlayedAddressLogic.fits(b, resolvedFor = a))
    }

    @Test fun backOnTheFirstChannelBeforeThePortalAnsweredFitsAgain() = assertTrue(PlayedAddressLogic.fits(a, resolvedFor = a))

    @Test fun nothingFitsBeforeTheFirstAddress() {
        assertFalse(PlayedAddressLogic.fits(a, resolvedFor = ""))
        assertFalse(PlayedAddressLogic.fits("", resolvedFor = ""))
    }
}
