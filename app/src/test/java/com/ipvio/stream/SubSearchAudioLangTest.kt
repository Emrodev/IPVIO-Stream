package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** Language order of the online subtitle search: setting, app language, playing audio, English. Synthetic data, no network. */
class SubSearchAudioLangTest {
    @Test
    fun appEnglishWithGermanAudioSearchesGermanToo() {
        assertEquals(listOf("en", "de"), SubSearchLogic.langs("", "en", "de"))
    }

    @Test
    fun appLanguagePreferredOverAudio() {
        assertEquals(listOf("fr", "de", "en"), SubSearchLogic.langs("", "fr", "de"))
        assertEquals(listOf("de", "fr", "en"), SubSearchLogic.langs("de", "fr", "fr"))
    }

    @Test
    fun unknownAudioIsIgnored() {
        assertEquals(listOf("en"), SubSearchLogic.langs("", "en", ""))
        assertEquals(listOf("en", "de"), SubSearchLogic.langs("", "en"))
    }

    @Test
    fun queryPassesAudioLanguageOn() {
        val q = SubSearchLogic.query("Film", 0, 0, 0, "", "en", "de")
        assertEquals(listOf("en", "de"), q.langs)
    }
}
