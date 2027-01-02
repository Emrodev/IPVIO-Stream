package com.ipvio.stream

import com.ipvio.stream.ConferenceLogic.Limit
import com.ipvio.stream.ConferenceLogic.Reason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-746: rules of the conference. */
class ConferenceLogicTest {
    private class Game(val key: String, val running: Boolean = true, val fav: Boolean = false, val pop: Int = 5, val start: Long = 0, val ch: List<Ch> = emptyList())
    private class Ch(val id: String, val url: String = "url-$id")

    private val a = Ch("a")
    private val b = Ch("b")

    private fun assign(vararg games: Game) = ConferenceLogic.assign(games.toList(), { it.ch }, { it.id }, { it.url })
    private fun channels(vararg games: Game) = assign(*games).map { it.game.key + ":" + it.channel?.id }

    @Test fun onlyRunningGamesFavouritesThenPopularityThenStart() {
        val games = listOf(
            Game("later", pop = 1, start = 20), Game("over", running = false, fav = true), Game("small", pop = 9),
            Game("fav", fav = true, pop = 50), Game("early", pop = 1, start = 10)
        )
        val order = ConferenceLogic.order(games, { it.running }, { it.fav }, { it.pop }, { it.start })
        assertEquals(listOf("fav", "early", "later", "small"), order.map { it.key })
    }

    @Test fun everyGameGetsItsFirstFreeChannel() =
        assertEquals(listOf("1:a", "2:b"), channels(Game("1", ch = listOf(a, b)), Game("2", ch = listOf(a, b))))

    @Test fun theSameChannelIsNeverUsedTwice() {
        assertEquals(listOf("1:a", "2:null"), channels(Game("1", ch = listOf(a)), Game("2", ch = listOf(a))))
        assertEquals("same address under another id", listOf("1:a", "2:null"),
            channels(Game("1", ch = listOf(a)), Game("2", ch = listOf(Ch("copy", a.url)))))
    }

    @Test fun aGameWithoutChannelIsNotListed() = assertEquals(listOf("2:a"), channels(Game("1"), Game("2", ch = listOf(a))))

    @Test fun offeredOnlyWithTwoChannelsOfTheirOwn() {
        assertFalse(ConferenceLogic.offered(assign(Game("1", ch = listOf(a)))))
        assertFalse(ConferenceLogic.offered(assign(Game("1", ch = listOf(a)), Game("2"))))
        assertFalse(ConferenceLogic.offered(assign(Game("1", ch = listOf(a)), Game("2", ch = listOf(a)))))
        assertTrue(ConferenceLogic.offered(assign(Game("1", ch = listOf(a)), Game("2", ch = listOf(b)))))
    }

    @Test fun theSuggestionSkipsTakenChannelsAndKeepsTheLimit() {
        val x = assign(Game("1", ch = listOf(a)), Game("2", ch = listOf(a)), Game("3", ch = listOf(b)), Game("4", ch = listOf(Ch("c"))))
        assertEquals(listOf("1", "3"), ConferenceLogic.suggested(x, 2).map { it.key })
        assertEquals(listOf("1", "3", "4"), ConferenceLogic.suggested(x, 4).map { it.key })
        assertTrue(ConferenceLogic.suggested(x, 0).isEmpty())
        assertNull(x[1].channel)
    }

    @Test fun unknownConnectionsLeaveTheDeviceLimit() {
        assertEquals(Limit(4, Reason.FOUR), ConferenceLogic.limit(0, 0, weak = false))
        assertEquals(Limit(2, Reason.WEAK_DEVICE), ConferenceLogic.limit(0, 0, weak = true))
        assertEquals(Limit(4, Reason.FOUR), ConferenceLogic.limit(0, 1, weak = false))
    }

    @Test fun knownConnectionsAreNeverExceeded() {
        assertEquals(Limit(0, Reason.LOGIN_TOO_FEW), ConferenceLogic.limit(1, 0, weak = false))
        assertEquals(Limit(2, Reason.LOGIN), ConferenceLogic.limit(2, 0, weak = false))
        assertEquals(Limit(3, Reason.LOGIN), ConferenceLogic.limit(3, 0, weak = false))
        assertEquals(Limit(4, Reason.FOUR), ConferenceLogic.limit(4, 0, weak = false))
        assertEquals(Limit(4, Reason.FOUR), ConferenceLogic.limit(10, 0, weak = false))
        assertEquals(Limit(2, Reason.WEAK_DEVICE), ConferenceLogic.limit(4, 0, weak = true))
        assertEquals(Limit(2, Reason.WEAK_DEVICE), ConferenceLogic.limit(2, 0, weak = true))
    }

    @Test fun aRecordingUsesAConnection() {
        assertEquals(Limit(3, Reason.LOGIN), ConferenceLogic.limit(4, 1, weak = false))
        assertEquals(Limit(0, Reason.LOGIN_TOO_FEW), ConferenceLogic.limit(2, 1, weak = false))
        assertEquals(Limit(0, Reason.LOGIN_TOO_FEW), ConferenceLogic.limit(1, 2, weak = true))
    }

    @Test fun tryAnywayOpensTwo() {
        assertEquals(Limit(2, Reason.LOGIN_TOO_FEW), ConferenceLogic.limit(1, 0, weak = false, tryAnyway = true))
        assertEquals("changes nothing when there are enough", Limit(3, Reason.LOGIN), ConferenceLogic.limit(3, 0, weak = false, tryAnyway = true))
    }

    @Test fun tickingKeepsTheOrderAndTheLimit() {
        assertEquals(listOf("1", "2"), ConferenceLogic.toggle(listOf("1"), "2", 2, free = true))
        assertEquals("full", listOf("1", "2"), ConferenceLogic.toggle(listOf("1", "2"), "3", 2, free = true))
        assertEquals("no free channel", listOf("1"), ConferenceLogic.toggle(listOf("1"), "2", 4, free = false))
        assertEquals("removing always works", listOf("2"), ConferenceLogic.toggle(listOf("1", "2"), "1", 2, free = false))
    }
}
