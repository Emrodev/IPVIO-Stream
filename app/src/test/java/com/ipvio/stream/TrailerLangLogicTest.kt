package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-768 (#693): the chosen trailer language, the fallback order and when stored details are asked again. */
class TrailerLangLogicTest {
    private fun v(key: String, lang: String?, type: String = "Trailer", official: Boolean = true) =
        TrailerLogic.Video(key, "YouTube", type, lang, official)

    @Test fun withoutAChoiceTheAppLanguageCounts() {
        assertEquals("it", TrailerLangLogic.wanted("", "it"))
        assertEquals("fr", TrailerLangLogic.wanted("fr", "it"))
        assertEquals("it", TrailerLangLogic.wanted("xx", "it"))
    }

    @Test fun theRequestAsksForTheChosenEnglishAndOriginalLanguage() {
        assertEquals("it,en,ja,null", TrailerLangLogic.videoLanguages("it", "ja"))
        assertEquals("en,null", TrailerLangLogic.videoLanguages("en", "en"))
        assertEquals("it,en,null", TrailerLangLogic.videoLanguages("it", null))
        assertEquals("it,en,null", TrailerLangLogic.videoLanguages("it", "a&b=1"))
    }

    @Test fun chosenThenEnglishThenOriginalThenAnyOther() {
        val all = listOf(v("germanTr001", "de"), v("japaneseT01", "ja"), v("englishTr01", "en"), v("italianTr01", "it"))
        assertEquals("italianTr01", TrailerLogic.pick(all, "it", "ja")!!.key)
        assertEquals("englishTr01", TrailerLogic.pick(all.dropLast(1), "it", "ja")!!.key)
        assertEquals("japaneseT01", TrailerLogic.pick(all.take(2), "it", "ja")!!.key)
        assertEquals("germanTr001", TrailerLogic.pick(all.take(2), "it", null)!!.key)
    }

    @Test fun anOfficialTrailerOfTheLanguageBeatsAFanUpload() {
        assertEquals("italianOff1", TrailerLogic.pick(listOf(v("italianFan1", "it", official = false), v("italianOff1", "it")), "it")!!.key)
    }

    @Test fun aStoredChoiceStandsForItsLanguageOnly() {
        assertTrue(TrailerLangLogic.fits("it", "it", "it", "en", isTv = true, needTrailer = true))
        assertFalse(TrailerLangLogic.fits("it", "fr", "it", "it", isTv = false, needTrailer = false))
    }

    @Test fun anOlderEnglishSeriesTrailerIsAskedAgainOnlyWhenShown() {
        assertFalse(TrailerLangLogic.fits(null, "it", "it", "en", isTv = true, needTrailer = true))
        assertTrue(TrailerLangLogic.fits(null, "it", "it", "en", isTv = true, needTrailer = false))
        assertTrue(TrailerLangLogic.fits(null, "it", "it", "it", isTv = true, needTrailer = true))
        assertTrue(TrailerLangLogic.fits(null, "it", "it", "en", isTv = false, needTrailer = true))
    }

    @Test fun anotherChoiceThanTheAppLanguageAsksOlderEntriesAgain() {
        assertFalse(TrailerLangLogic.fits(null, "fr", "it", "it", isTv = false, needTrailer = false))
    }

    @Test fun subtitlesFollowTheTrailerLanguage() {
        assertEquals("&hl=en&cc_load_policy=1&cc_lang_pref=it", TrailerLogic.langParams("en", true, "it"))
        assertEquals("&hl=en", TrailerLogic.langParams("en", false, "it"))
    }

    @Test fun otherSettingsOfTheDetailsStillDecide() {
        assertFalse(MetaFreshLogic.fresh(extended = true, sameLang = true, checked = true, ageChecked = true, needAge = false, sameTrailer = false))
    }
}
