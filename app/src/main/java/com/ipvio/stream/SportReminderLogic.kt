package com.ipvio.stream

/**
 * T-262f (decision D5): reminders for single games and broadcasts of the Sports Hub. Pure, no Android imports, covered by JVM tests.
 * A reminder is a key (a game "league|id", or a TV guide show "ch|channelId|start"), the start in seconds and a label.
 * It is stored as one new key (`reminders`) in the existing alert preferences, one line per reminder (key, start, label separated by a tab).
 */
object SportReminderLogic {
    class Reminder(val key: String, val start: Long, val label: String)

    /** T-758: how many minutes before the start a reminder can come (key `lead` of the alert file). */
    val LEADS = listOf(5, 10, 15, 30)
    const val DEFAULT_LEAD = 10
    /** The stored lead; a missing or unknown value (old installs, a foreign backup) means [DEFAULT_LEAD]. */
    fun lead(stored: Int?): Int = stored?.takeIf { it in LEADS } ?: DEFAULT_LEAD
    /** A reminder that was not shown within this time after the start (app was closed) is dropped without a message. */
    const val STALE_SEC = 1800L
    /** At most this many reminders are kept; of the earlier ones, those that start first are dropped when it grows beyond. */
    const val MAX = 40

    private fun clean(s: String) = s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ')

    fun encode(list: Collection<Reminder>): String = list.joinToString("\n") { clean(it.key) + "\t" + it.start + "\t" + clean(it.label) }

    /** Reads the stored text; lines that are damaged (missing parts, no number, empty key) are skipped, the first line of a key wins. */
    fun decode(s: String?): List<Reminder> {
        if (s.isNullOrBlank()) return emptyList()
        val out = LinkedHashMap<String, Reminder>()
        for (line in s.split("\n")) {
            val p = line.split("\t")
            if (p.size < 3) continue
            val start = p[1].trim().toLongOrNull() ?: continue
            if (p[0].isBlank() || start <= 0) continue
            if (p[0] !in out) out[p[0]] = Reminder(p[0], start, p.drop(2).joinToString(" "))
        }
        return out.values.toList()
    }

    fun has(list: Collection<Reminder>, key: String): Boolean = list.any { it.key == key }

    /** Adds the reminder, or removes it when the key is already there. Keeps at most [MAX]: the earliest starts go first, never [r] itself (T-593). */
    fun toggle(list: List<Reminder>, r: Reminder): List<Reminder> {
        if (has(list, r.key)) return list.filter { it.key != r.key }
        return if (list.size < MAX) list + r else (list.sortedBy { it.start }.takeLast(MAX - 1) + r).sortedBy { it.start }
    }

    /** Reminders to show now: the start is at most [leadSec] away (or already past, but not stale). */
    fun due(list: Collection<Reminder>, now: Long, leadSec: Long): List<Reminder> = list.filter { it.start - now <= leadSec && now - it.start <= STALE_SEC }.sortedBy { it.start }

    /**
     * T-262h: the "Reminder for games you marked" switch. Off = nothing is shown. The reminders stay stored and show again once the switch is on,
     * unless they have become stale meanwhile ([stale] is not affected by the switch, so old ones are still dropped).
     */
    fun dueIf(on: Boolean, list: Collection<Reminder>, now: Long, leadSec: Long): List<Reminder> = if (on) due(list, now, leadSec) else emptyList()

    /** "Your team plays soon": a game that has not started and is at most [leadSec] away. */
    fun soon(start: Long, now: Long, leadSec: Long): Boolean = start - now in 0..leadSec

    /** Reminders that are too old to show any more. */
    fun stale(list: Collection<Reminder>, now: Long): List<Reminder> = list.filter { now - it.start > STALE_SEC }

    /** While the app is in front its card takes a due reminder; an alarm for it comes this much later, in case the app is left first. */
    const val IN_FRONT_SEC = 60L

    /**
     * T-758: when the next alarm is due (seconds), or null. [on]: the switch for marked games. [inFront]: the card of the app takes
     * due reminders. [canNotify] = false: a due reminder waits for the card, an alarm for it would come again and again.
     */
    fun nextAlarm(on: Boolean, list: Collection<Reminder>, now: Long, leadSec: Long, inFront: Boolean, canNotify: Boolean): Long? {
        if (!on) return null
        val later = list.filter { it.start - leadSec > now }.minOfOrNull { it.start - leadSec }
        if (!canNotify || due(list, now, leadSec).isEmpty()) return later
        return if (inFront) minOf(now + IN_FRONT_SEC, later ?: Long.MAX_VALUE) else now
    }

    /** What is left once the [due] ones were shown and the stale ones dropped, so that a reminder comes once. */
    fun rest(list: Collection<Reminder>, due: Collection<Reminder>, now: Long): List<Reminder> {
        val gone = (due + stale(list, now)).mapTo(HashSet()) { it.key }
        return list.filter { it.key !in gone }
    }

    /** The channel id in the key of a show, null for a game. */
    fun channelOf(key: String): String? =
        if (key.startsWith("ch|")) key.removePrefix("ch|").substringBeforeLast('|', "").ifBlank { null } else null

    /** Key of a TV guide show (channel id and start). */
    fun broadcastKey(channelId: String, start: Long): String = "ch|$channelId|$start"
}
