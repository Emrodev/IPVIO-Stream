package com.ipvio.stream

/** T-749: rules of the frame around the tabs of the Sports Hub (pure logic, no Android imports, covered by JVM tests). */
object SportFrameLogic {
    /** Least room (dp) for the tools of a tab beside title, filter and keys; with less they stand in a line of their own. */
    const val MIN_TOOLS = 300f

    /** Widest sport filter (dp); its name changes with the choice, so the line is planned with the widest one. */
    const val FILTER_MAX = 190f

    /** Room between two parts of line 1 (dp). */
    const val GAP = 6f

    /** Icon keys at the end of line 1: search (T-755), Customize and quick settings. */
    const val KEYS = 3

    /**
     * What line 1 holds: the [title] (it only goes when the keys need its room), [numbers] behind it, the [tools] of the tab (otherwise they stand below the tabs), and the
     * sport filter as an icon only ([compact]).
     */
    data class Line(val numbers: Boolean, val tools: Boolean, val compact: Boolean, val title: Boolean = true)

    /**
     * T-749: plan of line 1 for a content width of [width] dp. Only widths that do not change while the hub is used go in ([title],
     * the widest [numbers], one icon key), never the open tab or the chosen sport, so nothing moves between the lines on the way.
     * Order: the numbers go first, then the tools move below the tabs, last the filter loses its text and the title goes. [text] = text size of the device
     * (1 = normal): with larger text the filter and the tools need more room.
     */
    fun line(width: Float, title: Float, numbers: Float, key: Float, text: Float = 1f): Line {
        val keys = KEYS * (key + GAP)
        val grow = text.coerceAtLeast(1f); val tools = MIN_TOOLS * grow
        val fixed = title + GAP + FILTER_MAX * grow + keys
        return when {
            width >= fixed + numbers + GAP + tools -> Line(numbers = true, tools = true, compact = false)
            width >= fixed + tools -> Line(numbers = false, tools = true, compact = false)
            width >= fixed + numbers + GAP -> Line(numbers = true, tools = false, compact = false)
            width >= fixed -> Line(numbers = false, tools = false, compact = false)
            else -> Line(numbers = width >= title + numbers + 2 * GAP + key + keys, tools = false, compact = true, title = width >= title + GAP + key + keys)
        }
    }

    /** Parts of the hub the cursor moves between with Up and Down. [KEYS] = sport filter, search, Customize and quick settings. */
    enum class Zone { KEYS, TOOLS, TABS, CONTENT }

    /** Where Up leads; null = nothing above. [tools] = the open tab has tools, [below] = they stand below the tabs. */
    fun up(from: Zone, tools: Boolean, below: Boolean): Zone? = when (from) {
        Zone.CONTENT -> if (tools && below) Zone.TOOLS else Zone.TABS
        Zone.TOOLS -> if (below) Zone.TABS else null
        Zone.TABS -> if (tools && !below) Zone.TOOLS else Zone.KEYS
        else -> null
    }

    /** Where Down leads; null = the list itself goes on. */
    fun down(from: Zone, tools: Boolean, below: Boolean): Zone? = when (from) {
        Zone.KEYS -> Zone.TABS
        Zone.TOOLS -> if (below) Zone.CONTENT else Zone.TABS
        Zone.TABS -> if (tools && below) Zone.TOOLS else Zone.CONTENT
        else -> null
    }

    /** Number of running games and of all games of today. */
    data class Numbers(val live: Int, val today: Int)

    /** The numbers of [states] (0 = to come, 1 = running, 2 = finished); null = nothing to say (no game). */
    fun numbers(states: List<Int>): Numbers? = if (states.isEmpty()) null else Numbers(states.count { it == 1 }, states.size)

    /** The red number on "Live"; null at 0. */
    fun badge(n: Numbers?): String? = n?.live?.takeIf { it > 0 }?.let { if (it > 99) "99+" else it.toString() }

    /**
     * Text of a day key [offset] days from today: a word for yesterday, today and tomorrow, otherwise [date], which names the weekday
     * itself (before T-749 the key said it twice).
     */
    fun dayText(offset: Int, yesterday: String, today: String, tomorrow: String, date: String): String = when (SportFilterLogic.dayChipKind(offset)) {
        -1 -> yesterday
        0 -> today
        1 -> tomorrow
        else -> date
    }

    /** Scroll position (px) at which [size] px from [start] are inside a row that shows [room] px from [now]; moves only as far as needed. */
    fun inView(now: Int, room: Int, start: Int, size: Int): Int = when {
        start < now || size > room -> start
        start + size > now + room -> start + size - room
        else -> now
    }

    /**
     * T-756: do the tools of the schedule need two lines? Only the week on a [narrow] touch screen: two choices beside the days would leave room for one
     * day. With a remote it stays one line, so the choice keeps the cursor when it changes the view.
     */
    fun weekInTwoLines(week: Boolean, touch: Boolean, narrow: Boolean): Boolean = week && touch && narrow

    /** The number on the filter icon: chosen sports, "Favorites only" and "On my channels"; null = nothing chosen. */
    fun filterCount(sports: Int, favOnly: Boolean, mine: Boolean): String? =
        (sports + (if (favOnly) 1 else 0) + (if (mine) 1 else 0)).takeIf { it > 0 }?.toString()
}
