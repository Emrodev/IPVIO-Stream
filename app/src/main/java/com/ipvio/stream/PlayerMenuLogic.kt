package com.ipvio.stream

/**
 * T-393: what stands where in the player menu "Settings" (pure logic, no Android, tests in `PlayerMenuLogicTest`).
 *
 * The first level holds at most [MAX_TOP] rows, the ones used while watching first (sound and subtitles, picture format). Everything else
 * is one level deeper under "More", the settings of a running second picture are under "Extra picture". No entry of the former single
 * list (about 20 rows) is gone. The numbers are the ids `PlayerScreen` acts on.
 */
object PlayerMenuLogic {
    const val STEP = 0
    const val SUB_STYLE = 1
    const val QUALITY = 2
    const val SPEED = 3
    const val ASPECT = 4
    const val AUTO_NEXT = 5
    const val BAR_END_TIME = 6
    const val EXTERNAL = 7
    const val SLEEP = 8
    const val LAST_CHANNEL = 9
    const val CLOCK = 10
    const val TECH = 11
    const val SKIP_OUTRO = 13
    const val END_TIME = 14
    /** Second picture: pick a channel, or open its own menu while it runs. */
    const val SECOND = 20
    const val SECOND_LAYOUT = 21
    const val SECOND_SOUND = 22
    const val SECOND_SWAP = 23
    const val SECOND_SIZE = 24
    const val SECOND_CORNER = 25
    const val SECOND_OFF = 26
    const val SUB_DELAY = 30
    const val AV_DELAY = 31
    const val TRACKS = 40
    const val MORE = 41

    const val MAX_TOP = 7

    /** First level. [live] = a live channel (not the archive), [lastChannel] = there is a channel to go back to. */
    fun top(live: Boolean, lastChannel: Boolean): List<Int> = buildList {
        add(TRACKS)
        add(ASPECT)
        add(QUALITY)
        if (live) add(SECOND) else add(SPEED)
        add(SLEEP)
        if (live && lastChannel) add(LAST_CHANNEL)
        add(MORE)
    }

    /** Second level "More". [series] = the title has more than one episode. */
    fun more(live: Boolean, series: Boolean): List<Int> = buildList {
        if (series) { add(AUTO_NEXT); add(SKIP_OUTRO) }
        add(SUB_STYLE)
        add(SUB_DELAY)
        add(AV_DELAY)
        add(STEP)
        if (live) add(SPEED)
        add(BAR_END_TIME)
        add(CLOCK)
        add(END_TIME)
        add(TECH)
        add(EXTERNAL)
    }

    /**
     * T-420: the menu "Settings" of a live channel, one level, only what makes sense there. [subtitles] = the channel has
     * subtitle tracks, [quality] = there is a choice of sources or picture tracks, [seekable] = the picture can be wound
     * back (time shift or archive), [speed] = the speed can be changed (time shift, or it is not normal at the moment).
     */
    fun live(subtitles: Boolean, quality: Boolean, lastChannel: Boolean, seekable: Boolean, speed: Boolean): List<Int> = buildList {
        add(TRACKS)
        if (subtitles) { add(SUB_STYLE); add(SUB_DELAY) }
        add(AV_DELAY)
        add(ASPECT)
        if (quality) add(QUALITY)
        add(SECOND)
        add(SLEEP)
        if (lastChannel) add(LAST_CHANNEL)
        if (speed) add(SPEED)
        if (seekable) add(STEP)
        add(CLOCK)
        add(TECH)
        add(EXTERNAL)
    }

    /** Menu of a running second picture. Size and corner only for the small window. */
    fun second(split: Boolean): List<Int> = buildList {
        add(SECOND_SOUND)
        add(SECOND_LAYOUT)
        if (!split) { add(SECOND_SIZE); add(SECOND_CORNER) }
        add(SECOND_SWAP)
        add(SECOND_OFF)
    }

    /** Rows that are a plain switch: they show the switch instead of a word. */
    fun isSwitch(id: Int): Boolean = id == AUTO_NEXT || id == SKIP_OUTRO || id == BAR_END_TIME || id == TECH

    /** A value that means "not in use" is shown quietly, every other one in the accent colour. [value] is the German text. */
    fun isActive(value: String): Boolean = value != "Aus" && value != "0 s"
}

/** T-393: small decisions about the bar of the player (pure logic). */
object PlayerBarLogic {
    /**
     * Left edge of the name below a button: centred under it, but never closer than [margin] to an edge of the screen. All values in pixels,
     * [buttonX] and the result count from the left edge of the screen.
     */
    fun labelX(buttonX: Float, buttonW: Int, labelW: Int, screenW: Int, margin: Int): Float {
        val x = buttonX + (buttonW - labelW) / 2f
        val max = (screenW - margin - labelW).toFloat()
        return if (max <= margin) margin.toFloat() else x.coerceIn(margin.toFloat(), max)
    }
}
