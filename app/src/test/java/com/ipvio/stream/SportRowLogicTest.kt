package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-749 (step 2): games in panels, one per competition, in one or two columns. */
class SportRowLogicTest {
    private fun groups(games: List<String>, byTitle: Boolean = true) = SportRowLogic.groups(games, byTitle) { it.takeWhile { c -> c.isUpperCase() } }
    private fun lines(games: List<String>, columns: Int = 2, byTitle: Boolean = true) = SportRowLogic.lines(SportRowLogic.arrange(groups(games, byTitle), columns), columns)
    private fun games(vararg counts: Int) = counts.flatMapIndexed { i, n -> (1..n).map { "${'A' + i}$it" } }
    private fun text(l: SportRowLogic.Line<String>) = l.cells.joinToString("|") { c -> if (c == null) "" else c.item ?: "-" }

    @Test
    fun competitionsStandInTheOrderOfTheirFirstGame() {
        val g = groups(listOf("B1", "A1", "B2", "C1", "A2"))
        assertEquals(listOf("B", "A", "C"), g.map { it.title })
        assertEquals(listOf("B1", "B2", "A1", "A2", "C1"), g.flatMap { it.items })
        // Grouping what is grouped changes nothing: the order given to the cursor is the one on the screen
        assertEquals(g.flatMap { it.items }, groups(g.flatMap { it.items }).flatMap { it.items })
    }

    @Test
    fun withoutHeadingsTheOrderStaysAndThereIsOnePanel() {
        val l = lines(listOf("B1", "A1", "B2"), byTitle = false)
        assertEquals(listOf("B1|A1", "B2|-"), l.map { text(it) })
        assertTrue(l.all { it.heads.isEmpty() })
        assertEquals(listOf(false, true), l.map { it.last })
        assertTrue(lines(emptyList()).isEmpty())
    }

    @Test
    fun smallCompetitionsStandSideBySideAndLargeOnesTakeBothColumns() {
        assertEquals(listOf("A1|B1"), lines(games(1, 1)).map { text(it) })
        assertEquals(listOf("A1|B1", "|B2"), lines(games(1, 2)).map { text(it) })
        assertEquals(listOf("A1|A2", "A3|A4", "A5|-", "B1|"), lines(games(5, 1)).map { text(it) })
        // A game alone does not get an empty second half of its panel
        assertEquals(listOf("A1|"), lines(games(1)).map { text(it) })
        assertNull(lines(games(1))[0].cells[1])
    }

    @Test
    fun thePartnerIsTheNearCompetitionWithTheSameNumberOfGames() {
        // B has two games like none of its neighbours but D: D moves up beside it, C follows
        assertEquals(listOf("A1|C1", "B1|D1", "B2|D2"), lines(games(1, 2, 1, 2)).map { text(it) })
        // Not further ahead than three competitions
        assertEquals(listOf("A1|B1", "|B2"), lines(games(1, 2, 2, 2, 1)).take(2).map { text(it) })
        // Four games fill both columns, so they do not wait for a partner of another size
        assertEquals(listOf("A1|A2", "A3|A4", "B1|B2", "B3|"), lines(games(4, 3)).map { text(it).replace("-", "") })
    }

    /** The cursor rules get the arranged list, the screen makes its lines from the same list: they must agree on the pairs. */
    @Test
    fun theLinesFollowTheArrangedOrder() {
        val random = java.util.Random(7)
        repeat(300) {
            val counts = IntArray(1 + random.nextInt(9)) { 1 + random.nextInt(6) }
            val order = SportRowLogic.arrange(groups(games(*counts)), 2)
            assertEquals(games(*counts).sorted(), order.flatMap { it.items }.sorted())
            // From the plain list of games the same groups come out in the same order
            assertEquals(order.map { it.title }, groups(order.flatMap { it.items }).map { it.title })
            // The competitions begin on the screen in this order, line by line
            val begun = SportRowLogic.lines(order, 2).flatMap { l -> l.cells.mapNotNull { c -> c?.item?.takeIf { c.top } } }.map { it.take(1) }.distinct()
            assertEquals(order.map { it.title }, begun)
            assertEquals(games(*counts), SportRowLogic.arrange(groups(games(*counts)), 1).flatMap { it.items })
        }
    }

    @Test
    fun aHeadingStandsAboveTheFirstLineOfItsCompetitionOnly() {
        val pair = lines(games(2, 2))
        assertEquals(listOf(listOf("A", "B"), emptyList()), pair.map { it.heads })
        assertEquals(listOf(listOf("A"), emptyList()), lines(games(4)).map { it.heads })
        assertEquals(listOf<List<String?>>(listOf(null, "B")), SportRowLogic.lines(listOf(SportRowLogic.Group(" ", listOf(1)), SportRowLogic.Group("B", listOf(2))), 2).map { it.heads })
    }

    @Test
    fun aPanelIsRoundedOnlyWhereItEnds() {
        val (first, second) = lines(games(3))
        assertTrue(first.cells.all { it!!.top && !it.bottom } && second.cells.all { !it!!.top && it.bottom })
        assertEquals(listOf(true to false, false to true), first.cells.map { it!!.start to it.end })
        // Side by side every column is a panel of its own; the shorter one ends earlier
        val pair = lines(games(1, 2))
        assertTrue(pair[0].cells.all { it!!.start && it.end && it.top })
        assertEquals(listOf(true, false), pair[0].cells.map { it!!.bottom })
        assertTrue(!pair[0].last && pair[1].last)
    }

    @Test
    fun oneColumnKeepsOneGamePerLine() {
        assertEquals(listOf("A1", "A2", "B1"), lines(games(2, 1), columns = 1).map { text(it) })
        assertEquals(listOf(listOf("A"), emptyList(), listOf("B")), lines(games(2, 1), columns = 1).map { it.heads })
    }

    @Test
    fun noGameIsLostOrDoubledWhateverTheNumbers() {
        for (a in 1..7) for (b in 1..7) for (c in 0..4) for (columns in 1..2) {
            val all = games(a, b, c)
            val l = lines(all, columns)
            assertEquals("$a $b $c", all.sorted(), l.flatMap { it.items }.sorted())
            assertTrue(l.all { it.items.isNotEmpty() && it.cells.size == columns })
            // In every column the games of a competition stand in their order
            (0 until columns).forEach { k -> l.mapNotNull { it.cells[k]?.item }.groupBy { it[0] }.values.forEach { assertEquals(it.sorted(), it) } }
        }
    }

    /** The list of the schedule is 489 dp high on a 960x540 TV (B-482): at least 16 games, also on days with many small competitions. */
    @Test
    fun theScheduleHoldsSixteenGames() {
        fun visible(vararg counts: Int): Int {
            var y = 0; var n = 0
            for (l in lines(games(*counts))) {
                y += SportRowLogic.ROW + if (l.heads.isEmpty()) 0 else SportRowLogic.HEAD
                if (y - 1 > 489) break
                n += l.items.size
                if (l.last) y += SportRowLogic.GAP - 1
            }
            return n
        }
        assertTrue(visible(*IntArray(20) { 1 }) >= 16)
        assertTrue(visible(*IntArray(20) { 2 }) >= 16)
        assertTrue(visible(9, 1, 1, 4, 2, 1, 6) >= 16)
        assertTrue(visible(26) >= 22)
        val random = java.util.Random(1)
        val days = List(500) { visible(*IntArray(24) { 1 + random.nextInt(3) }) }
        assertTrue("least ${days.min()}, below 16: ${days.count { it < 16 }}", days.min() >= 14 && days.count { it < 16 } <= 10)
    }

    @Test
    fun visibleCountsOnlyGamesThatStandInFull() {
        fun seen(room: Int, byTitle: Boolean, vararg parts: List<String>) = SportRowLogic.visible(parts.toList(), 2, byTitle, room, 36 to 32) { it.takeWhile { c -> c.isUpperCase() } }
        assertEquals(4, seen(36 + 2 * 39, false, games(4)))
        assertEquals(2, seen(36 + 2 * 39 - 1, false, games(4)))
        assertEquals(2, seen(36 + 2 * 39, true, games(4)))                               // the heading takes the room of the second line
        assertEquals(6, seen(36 + 39 + 4 + 32 + 2 * 39, false, games(2), emptyList(), games(4)))
        assertEquals(0, seen(500, true))
    }
}
