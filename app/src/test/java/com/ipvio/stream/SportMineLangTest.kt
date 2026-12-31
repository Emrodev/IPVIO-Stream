package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** T-753: the filter "In my languages": decision per game, label, switches, reset and backup. */
class SportMineLangTest {
    private val now = 1_000_000L
    private val german = SportChannelLangLogic.preferred(listOf("de"))

    private fun known(vararg langs: String, channel: Boolean? = true, own: Boolean = false, complete: Boolean = true, preferred: List<String> = german) =
        SportOnlyMineLogic.languageKnown(channel, own, langs.toSet(), complete, preferred)

    private fun shown(channel: Boolean?, state: Int = 0, start: Long = now + 3600, assigned: Boolean = false, found: Boolean = false, searched: Boolean = false) =
        SportOnlyMineLogic.shown(state, start, now, channel, assigned, found, searched)

    @Test fun aChannelInALanguageOfTheUserIsShown() {
        assertTrue(shown(known("de")))
        assertTrue("one of several is enough", shown(known("fr", "?", "de")))
        assertEquals("counts before the search is complete", true, known("de", complete = false))
        assertEquals(true, known("en", preferred = SportChannelLangLogic.preferred(listOf("de", "en"))))
    }

    @Test fun aForeignChannelIsHidden() {
        assertFalse(shown(known("fr")))
        assertFalse(shown(known("fr", "en"), state = 1, start = now - 3600))
    }

    @Test fun anUnknownLanguageIsNoMatch() {
        assertFalse(shown(known(LangTagLogic.UNKNOWN)))
        assertFalse("also if it stood among the languages", SportChannelLangLogic.matches(LangTagLogic.UNKNOWN, listOf(LangTagLogic.UNKNOWN)))
    }

    @Test fun aChannelChosenByHandAlwaysCounts() {
        assertTrue(shown(known("fr", own = true)))
        assertTrue(shown(known(LangTagLogic.UNKNOWN, own = true)))
        assertTrue("finished", shown(null, state = 2, start = now - 9000, assigned = true, searched = true))
    }

    @Test fun aGameStillSearchedIsShown() {
        assertNull(known(channel = null))
        assertNull("a channel in the user's language can still come", known("fr", complete = false))
        assertTrue(shown(known("fr", complete = false)))
    }

    @Test fun withoutAnyChannelItIsHiddenLikeWithOnMyChannels() {
        assertEquals(false, known(channel = false))
        assertFalse(shown(known(channel = false)))
    }

    @Test fun laterThanTheGuideReachesItIsShown() = assertTrue(shown(known("fr"), start = now + 48 * 3600))

    @Test fun aFinishedGameCountsByItsArchiveShow() {
        val past = now - 3 * 3600
        assertTrue("nobody has searched", shown(null, state = 2, start = past))
        assertTrue(shown(null, state = 2, start = past, found = true, searched = true))
        assertFalse("no show in the user's languages", shown(null, state = 2, start = past, found = false, searched = true))
    }

    @Test fun croatianSerbianAndBosnianUseTheTagOfTheProviders() {
        for (code in listOf("hr", "sr", "bs")) assertEquals(code, true, known("yu", preferred = SportChannelLangLogic.preferred(listOf(code))))
        assertEquals("Deutsch, Ex-YU / Balkan", SportChannelLangLogic.names(SportChannelLangLogic.preferred(listOf("de", "hr", "sr"))))
    }

    private fun label(names: List<String>, fav: Boolean, mine: Boolean, lang: Boolean) =
        SportFilterLogic.filterLabel(names, fav, "All sports", "Sports", "Favorites only", "Favorites", mine, "On my channels", "My channels", lang, "In my languages")

    @Test fun theButtonNamesTheChoice() {
        assertEquals("In my languages", label(emptyList(), fav = false, mine = true, lang = true))
        assertEquals("Football · In my languages", label(listOf("Football"), fav = false, mine = true, lang = true))
        assertEquals("Favorites · In my languages", label(emptyList(), fav = true, mine = false, lang = true))
        assertEquals("On my channels", label(emptyList(), fav = false, mine = true, lang = false))
        assertEquals("All sports", label(emptyList(), fav = false, mine = false, lang = false))
    }

    private val stored = HashMap<String, Boolean>()
    private fun filter(mine: Boolean = false, lang: Boolean = false) =
        HubFilter(emptySet(), false, mine, { stored["mine"] = it }, lang, { stored["mineLang"] = it }) { _, _ -> }

    @Test fun itIncludesOnMyChannels() {
        val f = filter()
        assertFalse(f.active)
        f.pickLang(true)
        assertTrue(f.lang && f.mine && f.active)
        assertEquals("the other switch is not stored", mapOf("mineLang" to true), stored)
        f.pickLang(false)
        assertFalse(f.mine)
    }

    @Test fun onMyChannelsStaysWhenOnlyTheLanguagesGo() {
        val f = filter(mine = true, lang = true)
        f.pickLang(false)
        assertTrue(f.mine)
    }

    @Test fun onMyChannelsOffSwitchesBothOff() {
        val f = filter(lang = true)
        f.pickMine(false)
        assertFalse(f.mine || f.lang)
        assertEquals(false, stored["mineLang"])
    }

    @Test fun resetSwitchesItOff() {
        val f = filter(mine = true, lang = true)
        f.reset()
        assertFalse(f.active)
        assertEquals(mapOf("mine" to false, "mineLang" to false), stored)
        val dir = listOf("src/main/java/com/ipvio/stream", "app/src/main/java/com/ipvio/stream").map(::File).first { it.isDirectory }
        assertTrue("reset of all settings", "SportHubPrefs.setMineLang(ctx, false)" in File(dir, "SettingsReset.kt").readText())
        assertTrue("off by default", "p.getBoolean(\"mineLang\", false)" in File(dir, "SportHubPrefs.kt").readText())
    }

    @Test fun theBackupKnowsItsType() = assertEquals("b", BackupCheckLogic.typeOf("ipvio_sportset", "mineLang"))
}
