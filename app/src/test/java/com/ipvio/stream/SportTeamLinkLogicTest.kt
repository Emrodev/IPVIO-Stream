package com.ipvio.stream

import com.ipvio.stream.SportTeamLinkLogic.Link
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SportTeamLinkLogicTest {
    private class Ch(val id: String, val title: String, val group: String = "EPL")

    private val link = Link("7", "Fulham HD", "EPL")
    private fun find(vararg c: Ch, of: Link = link) = SportTeamLinkLogic.resolve(of, c.toList(), { it.id }, { it.title }, { it.group })?.id

    @Test fun theSameChannelIsFound() = assertEquals("7", find(Ch("1", "Fulham HD"), Ch("7", "Fulham HD")))

    @Test fun aNewIdIsFoundByName() = assertEquals("9", find(Ch("1", "Arsenal HD"), Ch("9", "Fulham HD")))

    @Test fun aReusedIdDoesNotOpenAnotherChannel() {
        assertEquals("9", find(Ch("7", "Arsenal HD"), Ch("9", "Fulham FHD")))
        assertNull(find(Ch("7", "Arsenal HD")))
    }

    @Test fun aRenamedChannelIsFoundByIdAndCategory() {
        assertEquals("7", find(Ch("7", "UK: Fulham")))
        assertNull(find(Ch("7", "UK: Fulham", "Movies")))
    }

    @Test fun theSameCategoryAndTheExactNameComeFirst() {
        assertEquals("3", find(Ch("2", "Fulham HD", "Other"), Ch("3", "Fulham SD")))
        assertEquals("3", find(Ch("2", "Fulham SD"), Ch("3", "Fulham HD")))
    }

    @Test fun aNameOfQualityWordsMatchesOnlyItself() {
        val hd = Link("7", "4K", "EPL")
        assertNull(find(Ch("1", "HD"), of = hd))
        assertEquals("2", find(Ch("2", "4K"), of = hd))
    }

    @Test fun oneKeyPerTeamAndSport() {
        assertEquals(SportTeamLinkLogic.teamKey("soccer", "Atlético Madrid"), SportTeamLinkLogic.teamKey("soccer", "Atletico  Madrid"))
        assertEquals("basketball|barcelona", SportTeamLinkLogic.teamKey("basketball", "Barcelona"))
    }

    @Test fun storedTextComesBackAndDamagedLinesAreLeftOut() {
        val links = mapOf("soccer|fulham" to link, "soccer|arsenal" to Link("1", "Tab\there", ""))
        val back = SportTeamLinkLogic.decode(SportTeamLinkLogic.encode(links) + "\nbroken\n\t\t\t")
        assertEquals(mapOf("soccer|fulham" to link, "soccer|arsenal" to Link("1", "Tab here", "")), back)
        assertEquals(emptyMap<String, Link>(), SportTeamLinkLogic.decode(""))
    }

    @Test fun channelsNamedLikeTheTeamAreSuggestedExactFirst() {
        val all = listOf("Sky Sports", "EPL: Fulham FHD", "Fulham", "Fulhamstead TV", "Man City HD")
        fun suggest(team: String, short: String) = SportTeamLinkLogic.suggest(team, short, all, { it })
        assertEquals(listOf("Fulham", "EPL: Fulham FHD"), suggest("Fulham FC", "Fulham"))
        assertEquals(listOf("Man City HD"), suggest("Manchester City", "Man City"))
        assertEquals(emptyList<String>(), suggest("", ""))
    }
}
