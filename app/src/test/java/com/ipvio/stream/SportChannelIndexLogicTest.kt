package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SportChannelIndexLogicTest {
    /** The full scan used before T-322 (SportData.channelsFor with SportData.matchesAt, start time unknown). */
    private fun fullScan(names: List<String>, home: List<String>, away: List<String>): List<Int> =
        names.indices.filter { SportMatchLogic.both(SportMatchLogic.norm(names[it]), home, away) }

    private fun keys(name: String, short: String) = SportMatchLogic.keys(name, short)

    private val teams = listOf(
        "Bayern Munich" to "Bayern", "FC Cologne" to "Köln", "Manchester United" to "Man Utd", "Tottenham Hotspur" to "Spurs",
        "Borussia Dortmund" to "Dortmund", "Paris Saint-Germain" to "PSG", "Real Madrid" to "Real Madrid", "Atlético Madrid" to "Atlético",
        "Inter Milan" to "Inter", "AC Milan" to "Milan", "Olympique Lyonnais" to "Lyon", "Galatasaray" to "Galatasaray",
        "Fenerbahçe" to "Fenerbahce", "Red Star Belgrade" to "Crvena Zvezda", "Los Angeles Lakers" to "Lakers", "Boston Celtics" to "Celtics"
    )

    private val names = listOf(
        "DE: DAZN 1 HD", "DAZN 3: Arsenal – Spurs", "Sky Sport Bundesliga 2: 1. FC Köln - Bayern München", "Sky Sport Bundesliga 3: Dortmund vs Bayern",
        "UK: Sky Sports Premier League", "Man Utd v Tottenham (Event 4)", "beIN Sports 1: PSG – Lyon", "ES: Real Madrid vs Atletico de Madrid",
        "IT: Inter Mailand - AC Mailand", "TR: Galatasaray Istanbul - Fenerbahce Istanbul", "NBA 01: Lakers @ Celtics", "",
        "   ", "Muenchen vs Koeln", "BAYERN – KÖLN (multi)", "Eurosport 2", "Roter Stern Belgrad v Real Madrid", "Paris SG - Olympique Lyon"
    )

    @Test fun sameResultAsTheFullScanForEveryPairOfTeams() {
        val ix = SportChannelIndex(names)
        for ((hn, hs) in teams) for ((an, ash) in teams) {
            if (hn == an) continue
            val h = keys(hn, hs)
            val a = keys(an, ash)
            assertEquals("$hn – $an", fullScan(names, h, a), ix.matching(h, a))
        }
    }

    @Test fun knownChannelsAreFoundInListOrder() {
        val ix = SportChannelIndex(names)
        val h = keys("Bayern Munich", "Bayern")
        val a = keys("FC Cologne", "Köln")
        val r = ix.matching(h, a)
        assertEquals(listOf(2, 14), r)   // "Muenchen vs Koeln" (13) does not match in the full scan either: "munchen" alone is no Bayern key
        assertEquals(r.sorted(), r)
    }

    @Test fun sameResultOnALargeGeneratedList() {
        val words = listOf(
            "sky", "sport", "dazn", "hd", "fhd", "uhd", "de", "uk", "event", "vs", "v", "-", "–", ":", "|", "1", "2", "3", "bundesliga",
            "bayern", "munchen", "münchen", "köln", "koln", "cologne", "dortmund", "bvb", "man", "utd", "united", "manchester", "spurs",
            "tottenham", "psg", "paris", "sg", "lyon", "real", "madrid", "atletico", "atlético", "inter", "milan", "mailand", "ac",
            "lakers", "celtics", "los", "angeles", "boston", "galatasaray", "fenerbahçe", "istanbul", "roter", "stern", "belgrad"
        )
        val rnd = Random(322)
        val big = List(3000) { List(1 + rnd.nextInt(7)) { words[rnd.nextInt(words.size)] }.joinToString(" ") }
        val ix = SportChannelIndex(big)
        var hits = 0
        for ((hn, hs) in teams) for ((an, ash) in teams.shuffled(rnd).take(5)) {
            if (hn == an) continue
            val h = keys(hn, hs)
            val a = keys(an, ash)
            val expected = fullScan(big, h, a)
            hits += expected.size
            assertEquals("$hn – $an", expected, ix.matching(h, a))
        }
        assertTrue("the generated list must hold matches, else the comparison proves nothing (hits=$hits)", hits > 50)
    }

    @Test fun noKeysOrNoChannelsMeanNoMatch() {
        assertTrue(SportChannelIndex(names).matching(emptyList(), keys("Bayern Munich", "Bayern")).isEmpty())
        assertTrue(SportChannelIndex(emptyList()).matching(keys("Bayern Munich", "Bayern"), keys("FC Cologne", "Köln")).isEmpty())
    }

    @Test fun foldingIsTheSameAsTheFullScan() {
        val ix = SportChannelIndex(names)
        assertEquals(names.size, ix.size)
        for (i in names.indices) assertEquals(SportMatchLogic.norm(names[i]), ix.folded[i])
    }

    @Test fun firstWordOfAKey() {
        assertEquals("bayern", SportChannelIndexLogic.firstWord("bayern munchen"))
        assertEquals("koln", SportChannelIndexLogic.firstWord("koln"))
        assertEquals("x", SportChannelIndexLogic.firstWord(" x"))
        assertNull(SportChannelIndexLogic.firstWord(""))
    }
}
