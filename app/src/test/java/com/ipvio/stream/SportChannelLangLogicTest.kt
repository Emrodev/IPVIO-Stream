package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SportChannelLangLogicTest {
    private class Ch(val name: String, val lang: String, val own: Boolean = false)

    private fun order(pref: List<String>, vararg hits: Ch) =
        SportChannelLangLogic.order(hits.toList(), { it.own }, { it.lang }, SportChannelLangLogic.preferred(pref)).map { it.name }

    @Test fun preferredLanguagesThenUnknownThenOthers() {
        val pref = LangMergeLogic.pref("de", "en", "de")
        assertEquals(
            listOf("de", "en", "?", "fr", "tr"),
            order(pref, Ch("fr", "fr"), Ch("?", "?"), Ch("en", "en"), Ch("tr", "tr"), Ch("de", "de"))
        )
    }

    @Test fun insideAGroupTheOrderStays() {
        assertEquals(
            listOf("de1", "de2", "?1", "?2", "it", "es"),
            order(listOf("de"), Ch("it", "it"), Ch("de1", "de"), Ch("?1", "?"), Ch("es", "es"), Ch("de2", "de"), Ch("?2", "?"))
        )
    }

    @Test fun chosenByHandStaysFirstInItsOrder() {
        assertEquals(
            listOf("frOwn", "?Own", "de", "en"),
            order(listOf("de"), Ch("frOwn", "fr", own = true), Ch("?Own", "?", own = true), Ch("en", "en"), Ch("de", "de"))
        )
    }

    @Test fun withoutAnyLanguageTheOrderIsUnchanged() {
        assertEquals(listOf("c", "a", "b"), order(listOf("de", "en"), Ch("c", "?"), Ch("a", "?"), Ch("b", "?")))
    }

    @Test fun onlyForeignLanguagesKeepTheirOrder() {
        assertEquals(listOf("tr", "fr", "it"), order(listOf("de"), Ch("tr", "tr"), Ch("fr", "fr"), Ch("it", "it")))
    }

    @Test fun croatianSerbianAndBosnianAreTheBalkanTag() {
        for (code in listOf("hr", "sr", "bs")) assertEquals(code, listOf("yu", "?", "en"), order(listOf(code), Ch("en", "en"), Ch("?", "?"), Ch("yu", "yu")))
        assertEquals(listOf("yu", "de"), SportChannelLangLogic.preferred(listOf("hr", "sr", "de", "bs")))
    }

    @Test fun rankOfALanguage() {
        val p = SportChannelLangLogic.preferred(LangMergeLogic.pref("", "", "de"))
        assertEquals(0, SportChannelLangLogic.rank("de", p))
        assertEquals(1, SportChannelLangLogic.rank(LangTagLogic.UNKNOWN, p))
        assertEquals(2, SportChannelLangLogic.rank("en", p))
        assertEquals(2, SportChannelLangLogic.rank(LangTagLogic.ADULT, p))
    }

    @Test fun theTagsOfChannelNamesAreUnderstood() {
        assertEquals("de", LangTagLogic.of("DE | Sport", "Arena 1", live = true))
        assertEquals("yu", LangTagLogic.of("HR | Sport", "Arena 1", live = true))
    }

    @Test fun aRowNamesOnlyAKnownLanguage() {
        assertEquals("Deutsch", SportChannelLangLogic.label("de"))
        assertEquals("Ex-YU / Balkan", SportChannelLangLogic.label("yu"))
        assertNull(SportChannelLangLogic.label(LangTagLogic.UNKNOWN))
        assertNull(SportChannelLangLogic.label(LangTagLogic.ADULT))
    }
}
