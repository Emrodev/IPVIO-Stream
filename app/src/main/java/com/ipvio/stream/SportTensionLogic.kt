package com.ipvio.stream

/**
 * T-745 (step 1): which running games stand under "Exciting now": a close score in the final phase. No Android imports (`SportTensionLogicTest`).
 * What cannot be read (clock, period, score) means "not exciting", never a guess.
 */
object SportTensionLogic {
    /** Final phase and close score per sport: [last] = number of the last regular period (baseball: the first inning that counts), [gap] = the largest difference that is close. */
    enum class Rule(val last: Int, val gap: Int) {
        SOCCER(2, 1), BASKETBALL(4, 6), COLLEGE_BASKETBALL(2, 6), FOOTBALL(4, 8), HOCKEY(3, 1), BASEBALL(8, 1)
    }

    /**
     * Only competitions whose running answers were recorded take part (table "Recorded answers" in `docs/tasks/T-745-exciting-now.md`). An entry is
     * the path of a competition, or the first part of it for all of a sport ("soccer"). Switching one on = one entry and a test with its recorded texts.
     */
    val RECORDED: Set<String> = setOf("basketball/nba", "basketball/mens-college-basketball", "hockey/nhl", "football/nfl", "football/college-football", "soccer")

    /** The same for overtime (soccer: extra time and penalties): recorded for the NFL only. */
    val OVERTIME_RECORDED: Set<String> = setOf("football/nfl")

    private const val FINAL_SECONDS = 300
    private const val FINAL_MINUTE = 75

    /** The rule of a competition, whether it is switched on or not; null = the sport has none. */
    fun ruleOf(sport: String, path: String): Rule? = when (sport) {
        "soccer" -> Rule.SOCCER
        "basketball" -> if (path == "basketball/mens-college-basketball") Rule.COLLEGE_BASKETBALL else Rule.BASKETBALL
        "nfl" -> Rule.FOOTBALL
        "nhl" -> Rule.HOCKEY
        "mlb" -> Rule.BASEBALL
        else -> null
    }

    fun listed(path: String, list: Set<String>): Boolean = path in list || path.substringBefore('/') in list

    /** Is this running game exciting? Its competition has to be [RECORDED]. */
    fun exciting(sport: String, path: String, period: Int, clock: String, detail: String, home: String?, away: String?): Boolean {
        val rule = ruleOf(sport, path)?.takeIf { listed(path, RECORDED) } ?: return false
        return tense(rule, period, clock, detail, gap(home, away) ?: return false, listed(path, OVERTIME_RECORDED))
    }

    /** The rule itself. [overtime] = the texts of its overtime are known. During a break [period] is the one that just ended, so a break before the last period never counts. */
    fun tense(rule: Rule, period: Int, clock: String, detail: String, gap: Int, overtime: Boolean): Boolean {
        if (gap > rule.gap) return false
        if (rule == Rule.BASEBALL) return period >= rule.last
        if (period > rule.last) return overtime
        if (period < rule.last) return false
        if (rule == Rule.SOCCER) return (minute(clock) ?: return false) >= FINAL_MINUTE
        val left = secondsLeft(clock) ?: return false
        // The regular time is over: decided, unless it is level and goes on
        if (left == 0 || detail.startsWith("End of")) return gap == 0
        return left <= FINAL_SECONDS
    }

    /** Difference of two scores, null when one is not a number. */
    fun gap(home: String?, away: String?): Int? {
        val h = home?.trim()?.toIntOrNull() ?: return null
        val a = away?.trim()?.toIntOrNull() ?: return null
        return kotlin.math.abs(h - a)
    }

    private val MINUTES = Regex("(\\d{1,2}):([0-5]\\d)")
    private val SECONDS = Regex("([0-5]?\\d)\\.(\\d)")
    private val MINUTE = Regex("(\\d{1,3})'(\\+\\d{1,2}'?)?")

    /** Seconds left of a clock that runs down: "4:46", or "0.1" below one minute (a started second counts as one). */
    fun secondsLeft(clock: String): Int? {
        val c = clock.trim()
        MINUTES.matchEntire(c)?.let { return it.groupValues[1].toInt() * 60 + it.groupValues[2].toInt() }
        return SECONDS.matchEntire(c)?.let { it.groupValues[1].toInt() + if (it.groupValues[2] == "0") 0 else 1 }
    }

    /** Minute of a soccer game, whose clock counts up: "77'", stoppage time as the minute it belongs to ("90'+1'" = 90). */
    fun minute(clock: String): Int? = MINUTE.matchEntire(clock.trim())?.groupValues?.get(1)?.toIntOrNull()

    /** [games] in the order of the part: favorites, games with a channel, popularity (lower is more popular), the smallest gap. */
    fun <G> order(games: List<G>, fav: (G) -> Boolean, hasChannel: (G) -> Boolean, popularity: (G) -> Int, gap: (G) -> Int): List<G> =
        games.sortedWith(compareBy({ if (fav(it)) 0 else 1 }, { if (hasChannel(it)) 0 else 1 }, { popularity(it) }, { gap(it) }))
}
