package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-336: Sports Hub Overview rules (loading state, kept featured game, group-cached channel filter). */
class SportOverviewLogicTest {
    private data class G(val key: String, val state: Int)

    @Test fun waitingForBuild_onlyWhenTheModelHadNoGamesAndTheFeedHasSome() {
        assertTrue(SportOverviewLogic.waitingForBuild(0, 35))
        assertFalse(SportOverviewLogic.waitingForBuild(0, 0))    // feed really empty: "No games found today" is right
        assertFalse(SportOverviewLogic.waitingForBuild(12, 35))  // a model with games (maybe filtered to none): shown as is
    }

    @Test fun keptTop_keepsAListedGameThatHasNotEnded() {
        val games = listOf(G("a", 0), G("b", 1), G("c", 2))
        assertEquals(G("b", 1), SportOverviewLogic.keptTop("b", games, { it.key }, { it.state == 2 }))
        assertEquals(G("a", 0), SportOverviewLogic.keptTop("a", games, { it.key }, { it.state == 2 }))
    }

    @Test fun keptTop_noneWhenEndedMissingOrNoPin() {
        val games = listOf(G("a", 0), G("c", 2))
        assertNull(SportOverviewLogic.keptTop("c", games, { it.key }, { it.state == 2 }))
        assertNull(SportOverviewLogic.keptTop("x", games, { it.key }, { it.state == 2 }))
        assertNull(SportOverviewLogic.keptTop(null, games, { it.key }, { it.state == 2 }))
    }

    private data class Ch(val live: Boolean, val group: String, val title: String)

    @Test fun filterByGroup_sameResultAndOrderAsTestingEveryChannel() {
        val re = Regex("""\bsports?\b|dazn""", RegexOption.IGNORE_CASE)
        val groups = listOf("DE| SPORT", "UK| News", "Kids", "ES| Deportes", "", "Sports HD", "Movies")
        val titles = listOf("DAZN 1", "CNN", "Sky Sport 2", "Transport TV", "Arte", "sports extra", "Nick")
        val items = List(5_000) { i -> Ch(i % 11 != 0, groups[i % groups.size], titles[(i / 7) % titles.size] + " $i") }
        val old = items.filter { it.live && (re.containsMatchIn(it.group) || re.containsMatchIn(it.title)) }
        val new = SportOverviewLogic.filterByGroup(items, { it.live }, { it.group }, { it.title }) { re.containsMatchIn(it) }
        assertEquals(old, new)
        assertTrue(new.isNotEmpty())
    }

    @Test fun filterByGroup_testsEachGroupOnce() {
        val items = List(1_000) { Ch(true, "G${it % 4}", "t") }
        val seen = HashMap<String, Int>()
        SportOverviewLogic.filterByGroup(items, { it.live }, { it.group }, { it.title }) { s -> seen.merge(s, 1, Int::plus); false }
        assertEquals(4, seen.filterKeys { it.startsWith("G") }.size)
        assertTrue(seen.filterKeys { it.startsWith("G") }.values.all { it == 1 })
    }

    // ───────── T-390: featured game and order of "Live now" ─────────

    private fun c(g: String, state: Int, fav: Boolean = false, pop: Int = 99, start: Long = 0, solo: Boolean = false, scheduled: Boolean = true) =
        SportOverviewLogic.Candidate(g, state, scheduled, solo, fav, pop, start)

    @Test fun featured_aWatchableGameBeatsAMoreImportantOneWithoutAChannel() =
        assertEquals("small", SportOverviewLogic.featured(listOf(c("top", 1, pop = 0), c("small", 1, pop = 50))) { it == "small" })

    @Test fun featured_runningFavouriteThenTopThenNextFavourite() {
        val all = listOf(c("next", 0, pop = 0, start = 5), c("nextFav", 0, fav = true, start = 9), c("live", 1, pop = 3), c("liveFav", 1, fav = true))
        assertEquals("liveFav", SportOverviewLogic.featured(all) { true })
        assertEquals("live", SportOverviewLogic.featured(all.dropLast(1)) { true })
        assertEquals("nextFav", SportOverviewLogic.featured(all.take(2)) { true })
        assertEquals("next", SportOverviewLogic.featured(all.take(1)) { true })
    }

    @Test fun featured_withoutAnyChannelTheSameOrderOverAllGames() =
        assertEquals("live", SportOverviewLogic.featured(listOf(c("next", 0, pop = 0), c("live", 1, pop = 3))) { false })

    @Test fun featured_postponedGamesAreLeftOutAndTheLatestResultIsLast() {
        assertEquals("late", SportOverviewLogic.featured(listOf(c("off", 0, scheduled = false), c("early", 2, start = 1), c("late", 2, start = 9))) { false })
        assertEquals("race", SportOverviewLogic.featured(listOf(c("race", 1, solo = true), c("done", 2))) { false })
        assertNull(SportOverviewLogic.featured(emptyList<SportOverviewLogic.Candidate<String>>()) { true })
    }

    @Test fun liveNowShowsWatchableGamesFirstAndKeepsTheOrder() =
        assertEquals(listOf("b", "d", "a", "c"), SportOverviewLogic.watchableFirst(listOf("a", "b", "c", "d")) { it == "b" || it == "d" })

    // ───────── T-749 (step 3): every game once ─────────

    private val all = SportHubLogic.SECTIONS
    private fun once(order: List<SportHubLogic.Section>, top: String?, yours: List<String>, live: List<String>, next: List<String>, finals: List<String>, withYours: Boolean = true) =
        SportOverviewLogic.once(order, top, withYours, yours, live, next, finals) { it }

    @Test fun once_aLaterPartLeavesOutWhatStandsAboveAndFillsUp() {
        val live = (1..9).map { "l$it" }
        val next = (1..12).map { "n$it" }
        val finals = (1..12).map { "f$it" }
        val p = once(all, "l1", listOf("l1", "n1", "f1", "f2"), live, next, finals)
        assertEquals(listOf("n1", "f1", "f2"), p.yours)
        assertEquals(live.subList(1, 7), p.live)
        assertEquals(next.subList(1, 9), p.upcoming)
        assertEquals(finals.subList(2, 10), p.finals)
        assertTrue(p.moreLive)
        assertEquals(9, p.running)
        assertFalse(once(all, "l1", emptyList(), live.take(7), next, finals).moreLive)
    }

    @Test fun once_followsTheOrderOfTheUserAndKeepsTheFeaturedGameForItsCard() {
        val order = listOf(SportHubLogic.Section.LIVE, SportHubLogic.Section.FEATURED, SportHubLogic.Section.UPCOMING)
        val p = once(order, "l1", listOf("l1", "l2", "n1"), listOf("l1", "l2"), listOf("n1", "n2"), listOf("f1"))
        assertEquals(listOf("l2"), p.live)
        assertEquals("l1", p.top)
        assertEquals(listOf("n1"), p.yours)
        assertEquals(listOf("n2"), p.upcoming)
        assertEquals(emptyList<String>(), p.finals)   // switched off
    }

    @Test fun once_aHiddenPartKeepsNothingBack() {
        val p = once(all - SportHubLogic.Section.FEATURED, "l1", listOf("l1"), listOf("l1", "l2"), emptyList(), emptyList())
        assertNull(p.top)
        assertNull(p.yours)
        assertEquals(listOf("l1", "l2"), p.live)
        assertEquals(listOf("n1"), once(all, "l1", listOf("n1"), listOf("l1"), listOf("n1"), emptyList(), withYours = false).upcoming)
    }

    @Test fun once_todayForYouGoesWhenItsGamesStandElsewhereAndStaysWhenThereAreNone() {
        assertNull(once(all, "l1", listOf("l1"), listOf("l1"), emptyList(), emptyList()).yours)
        assertEquals(emptyList<String>(), once(all, "l1", emptyList(), listOf("l1"), emptyList(), emptyList()).yours)
    }

    @Test fun soon_threeHoursAtLeastEightAtMostTwenty() {
        val h = 3600L
        fun soon(starts: List<Long>) = SportOverviewLogic.soon(starts, 0L) { it }
        assertEquals(8, soon((1..12).map { 5 * h + it }).size)
        assertEquals(10, soon((1..10).map { h + it } + (1..5).map { 5 * h + it }).size)
        assertEquals(20, soon((1..40).map { it.toLong() }).size)
        assertEquals(2, soon(listOf(h, 9 * h)).size)
    }

    private fun title(g: String) = g.substringBefore('-')
    /** Different games in sight on the overview of a day, and whether the competitions are headings. */
    private fun sight(yours: Int, live: List<String>, next: List<String>, finals: List<String>): Pair<Int, Boolean> {
        val p = once(all, "top", (1..yours).map { "y$it" }, live, next, finals)
        val heads = SportOverviewLogic.headingsFit(p.lists(all), p.beside, ::title)
        return SportOverviewLogic.inSight(p.lists(all), p.beside, heads, ::title) to heads
    }

    /** B-482: at least 14 different games on 960x540 in the size "Compact", whatever the competitions are. Heights measured in the pictures. */
    @Test fun atLeastFourteenGamesFitOnTheOverview() {
        // Every competition has one game: about 13 before this step, doubles counted
        fun single(p: String, n: Int) = (1..n).map { "$p$it-1" }
        for (y in 0..3) for (l in 0..8) sight(y, single("L", l), single("N", 20), single("F", 20)).first.let { n -> assertTrue("$y of the user, $l running: $n", n >= 14) }
        val r = java.util.Random(7)
        repeat(2000) {
            val comps = 1 + r.nextInt(14)
            fun games(p: String, n: Int) = (1..n).map { i -> "C${r.nextInt(comps)}-$p$i" }
            val day = listOf(games("l", r.nextInt(10)), games("n", 8 + r.nextInt(20)), games("f", 8 + r.nextInt(20)))
            val n = sight(r.nextInt(4), day[0], day[1], day[2]).first
            assertTrue("$day: $n", n >= 14)
        }
    }

    @Test fun theHeadingsStayWhileFourteenGamesAreInSight() {
        assertFalse(sight(0, (1..6).map { "L$it-1" }, (1..8).map { "N$it-1" }, emptyList()).second)
        fun of(c: String, p: String, n: Int) = (1..n).map { "$c-$p$it" }
        assertEquals(14 to true, sight(3, of("A", "l", 6), of("B", "n", 8), of("B", "f", 8)).let { (n, h) -> minOf(n, 14) to h })
        assertTrue(sight(0, of("A", "l", 1), of("B", "n", 2), emptyList()).second)   // a quiet day: everything is in sight anyway
    }

    // ───────── T-745: "Exciting now" ─────────

    private fun hot(order: List<SportHubLogic.Section>, yours: List<String>, live: List<String>, exciting: List<String>, next: List<String> = (1..12).map { "n$it" }) =
        SportOverviewLogic.once(order, "l1", true, yours, live, next, (1..12).map { "f$it" }, exciting) { it }

    @Test fun exciting_alsoStaysInOnNowAndNowhereElse() {
        val live = (1..6).map { "l$it" }
        val p = hot(all, listOf("l2", "n1", "n2"), live, listOf("l1", "l2", "l4", "l5"))
        assertEquals(listOf("l4", "l5"), p.exciting)   // l1 is the featured game, l2 stands in "Today for you"
        assertEquals(listOf("l3", "l4", "l5", "l6"), p.live)   // the same list as without the part
        assertEquals(hot(all, listOf("l2", "n1", "n2"), live, emptyList()).live, p.live)
        assertEquals(listOf(p.exciting, p.live, p.upcoming, p.again, p.finals), p.lists(all))
    }

    @Test fun exciting_everyOrderOfTheUser() {
        val live = (1..6).map { "l$it" }
        // Behind "On now": the games are there already and stand here all the same
        val behind = listOf(SportHubLogic.Section.LIVE, SportHubLogic.Section.EXCITING, SportHubLogic.Section.FEATURED)
        val p = hot(behind, listOf("l9", "n1"), live + "l9", listOf("l3", "l9"))
        assertEquals(listOf("l3", "l9"), p.exciting)
        assertEquals(listOf("n1"), p.yours)
        assertEquals(live.drop(1) + "l9", p.live)
        assertEquals(emptyList<String>(), hot(all - SportHubLogic.Section.EXCITING, emptyList(), live, listOf("l3")).exciting)
    }

    @Test fun exciting_aGameThatStandsTwiceCountsOnce() {
        val live = listOf("l2", "l3")
        assertEquals(2, SportOverviewLogic.inSight(listOf(live, live), 0, false) { it })
    }

    @Test fun exciting_atMostFourAndOneLineWhenThePageWouldGetTooShort() {
        val live = (1..6).map { "l$it" }
        // Three of the user's games and five more running ones: 13 different games in sight with four, 15 with two
        val user = listOf("y1", "y2", "y3")
        assertEquals(listOf("l2", "l3"), hot(all, user, live, live).exciting)
        // Four more running ones: 14 with four
        assertEquals(4, hot(all, user, live.take(5), live).exciting.size)
        // One column (phone) has no such limit
        assertEquals(4, SportOverviewLogic.once(all, "l1", true, user, live, emptyList(), emptyList(), live, columns = 1) { it }.exciting.size)
        // Hardly any games: everything is in sight anyway, so nothing is held back
        assertEquals(4, SportOverviewLogic.once(all, null, true, emptyList(), live.take(4), emptyList(), emptyList(), live.take(4)) { it }.exciting.size)
    }

    /**
     * B-482 while the part is there: fewer than 14 different games stay in sight when the user has few games today, because the games stand twice
     * (an accepted exception, see the task file). With three games of the user and two more running ones there are always 14.
     */
    @Test fun exciting_gamesInSight() {
        fun seen(y: Int, l: Int, x: Int): Int {
            val live = (1..l).map { "l$it" }
            val p = SportOverviewLogic.once(all, "top", true, (1..y).map { "y$it" }, live, (1..20).map { "n$it" }, (1..20).map { "f$it" }, live.take(x)) { it }
            return SportOverviewLogic.inSight(p.lists(all), p.beside, false) { it }
        }
        for (l in 2..9) for (x in 1..l) assertTrue("$l running, $x exciting", seen(3, l, x) >= 14)
        for (y in 0..3) for (l in 1..9) for (x in 1..l) assertTrue("$y of the user, $l running, $x exciting", seen(y, l, x) >= 10 + y)
    }
}
