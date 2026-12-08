package com.ipvio.stream

/**
 * T-160c: the red, green, yellow and blue keys as shortcuts, pure parts without Android. Each key has one action on a
 * short press and one on hold (8 slots). The choice is stored as one string of 8 action ids separated by ","; a
 * missing, unknown or damaged slot falls back to its default. Used by the TV remote (MainActivity) and the phone page
 * (RemoteHub), so both run the same action.
 */
object ColourKeyLogic {
    /** Actions a colour key can run. [id] is stored, so it never changes. [de] is the German text (translation key). */
    enum class Action(val id: String, val de: String) {
        NONE("none", "Keine"),
        LAST_CHANNEL("last", "Letzter Sender"),
        CONTINUE("cont", "Weiterschauen"),
        SEARCH("search", "Suche"),
        GUIDE("guide", "TV-Programm"),
        FAVORITES("favs", "Favoriten"),
        MY_LIST("mylist", "Meine Liste"),
        HISTORY("hist", "Verlauf"),
        LIVE("live", "Live TV"),
        MOVIES("movies", "Filme"),
        SERIES("series", "Serien"),
        HOME("home", "Startseite"),
        SPORTS("sport", "Sport"),
        MUTE("mute", "Ton aus"),
        PHONE("phone", "Handy-Fernbedienung"),
        SURPRISE("surprise", "Überrasch mich");

        companion object {
            fun of(id: String?): Action? = entries.firstOrNull { it.id == id }
        }
    }

    /** Key names in slot order: red, green, yellow, blue. */
    val COLOURS = listOf("red", "green", "yellow", "blue")

    /** Defaults: slot 2 * colour = press, 2 * colour + 1 = hold. */
    val DEFAULTS: List<Action> = listOf(
        Action.LAST_CHANNEL, Action.CONTINUE,   // red
        Action.FAVORITES, Action.MY_LIST,       // green
        Action.SEARCH, Action.SPORTS,           // yellow
        Action.GUIDE, Action.MUTE               // blue
    )

    const val SLOTS = 8

    /** A press at least this long counts as "hold". */
    const val HOLD_MS = 600L

    fun slot(colour: Int, hold: Boolean): Int = colour * 2 + if (hold) 1 else 0

    /** The 8 actions from the stored string; every unreadable slot takes its default. */
    fun parse(stored: String?): List<Action> {
        val parts = stored?.split(',').orEmpty()
        return List(SLOTS) { i -> Action.of(parts.getOrNull(i)?.trim()) ?: DEFAULTS[i] }
    }

    fun write(actions: List<Action>): String = List(SLOTS) { i -> (actions.getOrNull(i) ?: DEFAULTS[i]).id }.joinToString(",")

    /** [actions] with slot [slot] set to [a]. */
    fun with(actions: List<Action>, slot: Int, a: Action): List<Action> =
        List(SLOTS) { i -> if (i == slot) a else actions.getOrNull(i) ?: DEFAULTS[i] }

    /** Menu area ([MenuLogic] id) an action opens, or null for actions that are not an area. */
    fun tabOf(a: Action): Int? = when (a) {
        Action.HOME -> MenuLogic.HOME
        Action.MOVIES -> 1
        Action.SERIES -> 2
        Action.LIVE -> 3
        Action.SEARCH -> MenuLogic.SEARCH
        Action.FAVORITES -> MenuLogic.FAVS
        Action.MY_LIST -> MenuLogic.MYLIST
        Action.HISTORY -> MenuLogic.VERLAUF
        Action.SPORTS -> MenuLogic.SPORT
        else -> null
    }

    /** Order of the choice list in Settings. */
    val CHOICES: List<Action> = listOf(
        Action.LAST_CHANNEL, Action.CONTINUE, Action.SEARCH, Action.GUIDE, Action.FAVORITES, Action.MY_LIST,
        Action.HISTORY, Action.LIVE, Action.MOVIES, Action.SERIES, Action.HOME, Action.SPORTS, Action.MUTE,
        Action.PHONE, Action.SURPRISE, Action.NONE
    )

    /**
     * Press or hold of one colour key on the TV remote. Remotes either repeat a held key (key down with a repeat count)
     * or send nothing until the key comes up, so both are handled: a hold fires as soon as a repeat arrives after
     * [HOLD_MS]; otherwise the key-up decides by the time held. Press and hold never both fire.
     */
    class Tracker {
        private var colour = -1
        private var downAt = 0L
        private var fired = false

        /** Key down of [c] (0..3); returns true (hold) when the hold fires now, null otherwise. */
        fun down(c: Int, repeatCount: Int, now: Long): Boolean? {
            if (repeatCount == 0 || colour != c) { colour = c; downAt = now; fired = false; return null }
            if (!fired && now - downAt >= HOLD_MS) { fired = true; return true }
            return null
        }

        /** Key up of [c]; returns false (press) or true (hold) when an action fires now, null when the hold already ran. */
        fun up(c: Int, now: Long): Boolean? {
            if (colour != c) return false
            val r = if (fired) null else now - downAt >= HOLD_MS
            colour = -1; fired = false
            return r
        }
    }
}
