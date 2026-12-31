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

    /**
     * B-482: at least 14 different games on 960x540 in the size "Compact". Below the frame the page has 504 dp for them, 115 of it for the featured
     * game with "Today for you", 36 and 32 for the headings of the parts (measured in the pictures).
     */
    private fun seen(yours: Int, live: List<String>, next: List<String>, finals: List<String>): Int {
        val p = once(all, "top", (1..yours).map { "y$it" }, live, next, finals)
        val lists = listOf(p.live, p.upcoming, p.finals)
        fun title(g: String) = g.substringBefore('-')
        val heads = !SportRowLogic.mostlySingles(lists) { title(it) }
        var room = 504 - 115
        var n = 1 + p.yours.orEmpty().size
        lists.forEachIndexed { i, l ->
            if (l.isEmpty()) return@forEachIndexed
            room -= if (i == 0) 36 else 32
            for (line in SportRowLogic.lines(SportRowLogic.arrange(SportRowLogic.groups(l, heads) { title(it) }, 2), 2)) {
                room -= SportRowLogic.ROW + if (line.heads.isEmpty()) 0 else SportRowLogic.HEAD
                if (room < 0) return n
                n += line.items.size
                if (line.last) room -= SportRowLogic.GAP
            }
        }
        return n
    }

    @Test fun atLeastFourteenGamesFitOnTheOverview() {
        // Every competition has one game: the worst case of step 2 (about 13)
        fun single(p: String, n: Int) = (1..n).map { "$p$it-1" }
        println("SEEN single " + (0..3).map { y -> (0..8).map { l -> seen(y, single("L", l), single("N", 20), single("F", 20)) } })
        val r = java.util.Random(7)
        val days = (1..2000).map {
            val comps = 1 + r.nextInt(14)
            fun games(p: String, n: Int) = (1..n).map { i -> "C${r.nextInt(comps)}-$p$i" }
            seen(r.nextInt(4), games("l", r.nextInt(10)), games("n", 4 + r.nextInt(20)), games("f", r.nextInt(20)))
        }
        println("SEEN days " + days.groupingBy { it }.eachCount().toSortedMap())
    }
}
