package com.ipvio.stream

import java.text.Normalizer
import java.util.Locale

/**
 * T-769 (#676), T-777: the channels a user gave to a team for good. No Android imports (`SportTeamLinkLogicTest`).
 */
object SportTeamLinkLogic {
    /** The linked channel. No stream address is stored: it holds the login of the playlist, and the link is part of the backup. */
    data class Link(val channelId: String, val name: String, val group: String)

    private val MARKS = Regex("\\p{Mn}+")
    /** Words of a channel name that say nothing about which channel it is. */
    private val QUALITY = setOf("sd", "hd", "fhd", "uhd", "4k", "8k", "hevc", "h264", "h265", "raw", "720p", "1080p", "2160p", "50fps", "60fps")
    /** Words of a club name that channel names often leave out. */
    private val CLUB = setOf("fc", "afc", "cf", "sc", "ac")

    /** Lower case words of [s] without accents and punctuation; letters of every script stay. */
    fun words(s: String): List<String> {
        val plain = MARKS.replace(Normalizer.normalize(s, Normalizer.Form.NFKD), "").lowercase(Locale.ROOT)
        val out = ArrayList<String>()
        val word = StringBuilder()
        for (c in plain) {
            if (c.isLetterOrDigit()) word.append(c)
            else if (word.isNotEmpty()) { out.add(word.toString()); word.setLength(0) }
        }
        if (word.isNotEmpty()) out.add(word.toString())
        return out
    }

    private fun channelWords(title: String): List<String> = words(title).filter { it !in QUALITY }

    /** One link per team and sport: a club plays in several competitions, and two sports can have a team of the same name. */
    fun teamKey(sport: String, team: String): String = sport + "|" + words(team).joinToString(" ")

    /**
     * One line per link: team key, channel id, channel name, category, separated by tabs. A team with several channels has several
     * lines; a single line is the format of the versions with one channel per team.
     */
    fun encode(links: Map<String, List<Link>>): String = links.entries.flatMap { (k, list) -> list.map { k to it } }.joinToString("\n") { (k, l) ->
        listOf(k, l.channelId, l.name, l.group).joinToString("\t") { it.replace('\t', ' ').replace('\n', ' ') }
    }

    /** Damaged lines are left out. */
    fun decode(text: String): Map<String, List<Link>> {
        val out = LinkedHashMap<String, ArrayList<Link>>()
        for (line in text.split("\n")) {
            val x = line.split("\t")
            if (x.size >= 4 && x[0].isNotBlank() && x[1].isNotBlank()) out.getOrPut(x[0]) { ArrayList() }.add(Link(x[1], x[2], x[3]))
        }
        return out
    }

    /**
     * OK on [channel] in the window: takes it away when one of [links] stands for it, else adds it at the end. [found] = the id of the
     * playlist channel each link was resolved to. Links whose channel is missing stay.
     */
    fun toggle(links: List<Link>, found: Map<Link, String?>, channel: Link): List<Link> {
        val mine = links.filter { found[it] == channel.channelId || (it.channelId == channel.channelId && it.name == channel.name) }
        return if (mine.isEmpty()) links + channel else links - mine.toSet()
    }

    /**
     * The linked channel in [channels], or null when the playlist has it no longer. A reload can change the id, and a provider can
     * give an old id to another channel, so the name counts as much as the id:
     * 1. same id and same name, 2. same name in the same category, 3. same name anywhere,
     * 4. same id and same category, when one name holds all words of the other ("Fulham" and "UK: Fulham FC").
     * Names are compared without quality words; the exact name wins over an equal one.
     */
    fun <T> resolve(link: Link, channels: List<T>, id: (T) -> String, title: (T) -> String, group: (T) -> String): T? {
        val name = channelWords(link.name)
        var best: T? = null
        var rank = Int.MAX_VALUE
        for (c in channels) {
            val sameId = id(c) == link.channelId
            val exact = title(c) == link.name
            val same = exact || (name.isNotEmpty() && channelWords(title(c)) == name)
            val r = when {
                sameId && same -> 0
                same && group(c) == link.group -> if (exact) 1 else 2
                same -> if (exact) 3 else 4
                sameId && group(c) == link.group && holds(channelWords(title(c)), name) -> 5
                else -> continue
            }
            if (r == 0) return c
            if (r < rank) { rank = r; best = c }
        }
        return best
    }

    private fun holds(a: List<String>, b: List<String>): Boolean =
        a.isNotEmpty() && b.isNotEmpty() && (a.containsAll(b) || b.containsAll(a))

    /**
     * Channels whose name holds the name of the team (full or short, "Fulham FC" = "Fulham"), the ones named exactly like it first.
     * Only a suggestion: nothing is linked without the user.
     */
    fun <T> suggest(team: String, short: String, channels: List<T>, title: (T) -> String, max: Int = 20): List<T> {
        val names = listOf(team, short).map { n -> words(n).filter { it !in CLUB }.toSet() }.filter { it.isNotEmpty() }.distinct()
        if (names.isEmpty()) return emptyList()
        val exact = ArrayList<T>()
        val part = ArrayList<T>()
        for (c in channels) {
            val w = channelWords(title(c)).filter { it !in CLUB }.toSet()
            if (names.any { it == w }) exact.add(c) else if (part.size < max && names.any { w.containsAll(it) }) part.add(c)
        }
        return (exact + part).take(max)
    }
}
