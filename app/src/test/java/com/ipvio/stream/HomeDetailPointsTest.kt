package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** T-629 (#526): small points on Home and the detail pages. */
class HomeDetailPointsTest {
    @Test fun anUnknownLanguageIsNotNamedOnTheMainButton() {
        assertEquals("Resume · 12 min", PlayLangLogic.leadLabel("Resume · 12 min", LangTagLogic.UNKNOWN, "Untagged"))
        assertEquals("Play · Deutsch", PlayLangLogic.leadLabel("Play", "de", "Deutsch"))
    }

    @Test fun oneLanguageTooManyGetsItsButton() {
        val langs = listOf("de", "en", "fr", "es", "it", "tr", "pl")
        val max = PlayLangLogic.split(langs).first.size
        assertEquals(max + 1, PlayLangLogic.split(langs.take(max + 1)).first.size)
        assertEquals(emptyList<String>(), PlayLangLogic.split(langs.take(max + 1)).second)
        assertEquals(max, PlayLangLogic.split(langs.take(max + 2)).first.size)
    }
}
