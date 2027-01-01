package com.ipvio.stream

import kotlin.math.abs

/**
 * T-749 (step 2): how the games of a list stand in panels: one panel per competition with its name as the heading, in one or two columns.
 * No Android imports (`SportRowLogicTest`).
 */
object SportRowLogic {
    /** Heights in dp: a row with its thin line, a heading, the gap between two panels. */
    const val ROW = 39
    const val HEAD = 16
    const val GAP = 4
    /** T-749 (step 4): height of a game in one line, with its thin line. */
    const val ROW_LINE = 31

    /** Columns of a list: what the user [chose] (0 = automatic: two, and one when a game needs the whole width, [wide]); a [narrow] screen has room for one only. */
    fun columns(chose: Int, narrow: Boolean, wide: Boolean): Int = if (narrow) 1 else if (chose > 0) chose else if (wide) 1 else 2

    /** T-749 (step 4), grouped by time: by kick-off; a list of finished games only keeps the newest first. */
    fun <T> byTime(items: List<T>, ended: (T) -> Boolean, start: (T) -> Long): List<T> = if (items.all(ended)) items else items.sortedBy(start)

    /** How many of the next competitions are looked at for the place beside one. */
    const val AHEAD = 3

    /** Games of one competition; a blank [title] = no heading. */
    class Group<T>(val title: String, val items: List<T>)

    /**
     * Place in a panel; [item] null = the panel goes on here without a game (odd number of games). [bottom] = last row of the panel in this
     * column, [start] and [end] = the panel ends at this side.
     */
    class Cell<T>(val item: T?, val top: Boolean, val bottom: Boolean, val start: Boolean, val end: Boolean)

    /** One line of the list, a cell per column (null = no panel there). [heads] = headings above it, empty = none. [last] = below it the next panel begins. */
    class Line<T>(val cells: List<Cell<T>?>, val heads: List<String?>, val last: Boolean) {
        val items: List<T> get() = cells.mapNotNull { it?.item }
    }

    /**
     * The competitions of [items] in the order of their first game; the games of one keep their order, so a list by time stays one inside every
     * competition. [byTitle] false = one group in the given order, without a heading.
     */
    fun <T> groups(items: List<T>, byTitle: Boolean, titleOf: (T) -> String): List<Group<T>> =
        if (items.isEmpty()) emptyList()
        else if (!byTitle) listOf(Group("", items))
        else items.groupBy { titleOf(it).trim() }.map { (t, l) -> Group(t, l) }

    /**
     * T-749 (step 3): how many games of [parts], one below the other in [columns] columns, stand in full in [room] dp. [headings] = height of
     * the headings of the parts, the first one and the others; [byTitle] and [titleOf] as in [groups].
     */
    fun <T> visible(parts: List<List<T>>, columns: Int, byTitle: Boolean, room: Int, headings: Pair<Int, Int>, titleOf: (T) -> String): Int =
        inFull(parts, columns, byTitle, room, headings, titleOf).size

    /** The games [visible] counts; one that stands in two parts is in it twice (T-745). */
    fun <T> inFull(parts: List<List<T>>, columns: Int, byTitle: Boolean, room: Int, headings: Pair<Int, Int>, titleOf: (T) -> String): List<T> {
        var left = room
        val out = ArrayList<T>()
        parts.filter { it.isNotEmpty() }.forEachIndexed { i, part ->
            left -= if (i == 0) headings.first else headings.second
            for (line in lines(arrange(groups(part, byTitle, titleOf), columns), columns)) {
                left -= ROW + if (line.heads.isEmpty()) 0 else HEAD
                if (left < 0) return out
                out.addAll(line.items)
                if (line.last) left -= GAP
            }
        }
        return out
    }

    /**
     * May competitions with [a] and [b] games stand side by side? Only when that needs no more height than one after the other. Four games fill
     * both columns of their own panel without a gap, so they take a partner of the same size only.
     */
    fun sideBySide(a: Int, b: Int): Boolean =
        (a == b || a < 4 || a % 2 == 1) && HEAD + GAP + maxOf(a, b) * ROW <= 2 * (HEAD + GAP) + ((a + 1) / 2 + (b + 1) / 2) * ROW

    /**
     * [groups] in the order of the screen, for [lines]. With two columns the neighbour of a competition is the one of the next [AHEAD] whose
     * number of games is nearest, because unequal neighbours leave a gap: a competition can stand up to two places earlier than its first game.
     * Once per list: a second time can move another one.
     */
    fun <T> arrange(groups: List<Group<T>>, columns: Int): List<Group<T>> {
        if (columns < 2) return groups
        val left = ArrayDeque(groups)
        val out = ArrayList<Group<T>>()
        while (left.isNotEmpty()) {
            val a = left.removeFirst()
            out.add(a)
            left.take(AHEAD).filter { sideBySide(a.items.size, it.items.size) }.minByOrNull { abs(a.items.size - it.items.size) }?.let { left.remove(it); out.add(it) }
        }
        return out
    }

    /**
     * [groups] as lines of [columns] columns. Two neighbours that may stand [sideBySide] do, else a competition takes both columns. After [arrange]
     * these are the pairs it chose: a competition it left alone may not stand beside the next one either. Nothing is lost or moved.
     */
    fun <T> lines(groups: List<Group<T>>, columns: Int): List<Line<T>> {
        val out = ArrayList<Line<T>>()
        var i = 0
        while (i < groups.size) {
            val a = groups[i++]
            val b = groups.getOrNull(i)?.takeIf { columns >= 2 && sideBySide(a.items.size, it.items.size) }
            if (b != null) {
                i++
                val n = maxOf(a.items.size, b.items.size)
                for (r in 0 until n) out.add(Line(listOf(column(a, r), column(b, r)), if (r == 0) heads(a.title, b.title) else emptyList(), r == n - 1))
                continue
            }
            // One game alone fills one column, the other one stays empty
            val per = maxOf(1, columns)
            val wide = if (a.items.size == 1) 1 else per
            val rows = a.items.chunked(wide)
            rows.forEachIndexed { r, row ->
                val cells = List(per) { k -> if (k >= wide) null else Cell(row.getOrNull(k), r == 0, r == rows.lastIndex, k == 0, k == wide - 1) }
                out.add(Line(cells, if (r == 0) heads(a.title) else emptyList(), r == rows.lastIndex))
            }
        }
        return out
    }

    private fun <T> column(g: Group<T>, r: Int): Cell<T>? =
        g.items.getOrNull(r)?.let { Cell(it, r == 0, r == g.items.lastIndex, start = true, end = true) }

    private fun heads(vararg titles: String): List<String?> =
        if (titles.all { it.isBlank() }) emptyList() else titles.map { t -> t.takeIf { it.isNotBlank() } }
}
