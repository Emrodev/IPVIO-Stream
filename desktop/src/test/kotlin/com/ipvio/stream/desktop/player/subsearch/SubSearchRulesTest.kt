package com.ipvio.stream.desktop.player.subsearch

import com.ipvio.stream.PhoneRemote
import com.ipvio.stream.PlayReq
import org.junit.Assert.assertEquals
import org.junit.Test

class SubSearchRulesTest {
    @Test
    fun aSubtitleIsKeptPerTitleOrEpisodeAsForThePhone() {
        assertEquals("m1", SubSearchRules.key("m1", 0, 0))
        assertEquals("s1#S2E3", SubSearchRules.key("s1", 2, 3))
        assertEquals("s1", SubSearchRules.key("s1", 2, 0))
        for ((season, episode) in listOf(0 to 0, 2 to 3, 2 to 0, 0 to 3)) {
            val req = PlayReq("t", "http://x/1.mkv", "s1", false, 0L, 0, season, episode)
            assertEquals(PhoneRemote.subKey(req), SubSearchRules.key("s1", season, episode))
        }
    }

    @Test
    fun theKeptSubtitleStaysOffAfterSubtitlesWereSwitchedOff() {
        assertEquals(true, SubSearchRules.switchOn(null))
        assertEquals(true, SubSearchRules.switchOn(null to "de"))
        assertEquals(false, SubSearchRules.switchOn("en" to null))
    }
}
