package com.ipvio.stream

/**
 * T-754: saved filters of the Sports Hub: a name for a choice in the sport filter, and optionally the tab it opens. Pure, no Android imports,
 * covered by JVM tests. Stored as text under the key `filters` of `ipvio_sportset`, one line per filter:
 * switches, sports, id of the tab and name, separated by tabs. The name stands last, so it may contain every other character.
 */
object SportSavedFilterLogic {
    const val MAX = 8
    const val MAX_NAME = 40

    /**
     * What is chosen in the sport filter. [sports] empty = all. [mine] is the switch "On my channels" as the user set it; "In my languages"
     * ([lang]) includes it, see [onMine].
     */
    data class Choice(val sports: Set<String> = emptySet(), val favOnly: Boolean = false, val mine: Boolean = false, val lang: Boolean = false) {
        val onMine: Boolean get() = mine || lang
        val empty: Boolean get() = sports.isEmpty() && !favOnly && !onMine
        /** Do both show the same games? The switch "On my channels" makes no difference while [lang] is on. */
        fun same(o: Choice): Boolean = sports == o.sports && favOnly == o.favOnly && onMine == o.onMine && lang == o.lang
    }

    /** [tab] = the tab the filter opens; null = it applies on the tab that is open. */
    data class Saved(val name: String, val choice: Choice, val tab: SportHubLogic.Tab? = null)

    /** What "Save this filter" can do now. */
    enum class State { CAN, EMPTY, SAVED, FULL }

    /** A name on one line without tabs, at most [MAX_NAME] characters. */
    fun cleanName(name: String): String =
        name.map { if (it.isISOControl() || it.isWhitespace()) ' ' else it }.joinToString("").replace(Regex(" {2,}"), " ").trim().take(MAX_NAME).trim()

    /** [name], or with a number behind it when another filter has it already ([except] = the filter that gets the name). */
    fun freeName(name: String, list: List<Saved>, except: Int = -1): String {
        val taken = list.filterIndexed { i, _ -> i != except }.map { it.name.lowercase() }
        val base = cleanName(name)
        if (base.lowercase() !in taken) return base
        return (2..MAX + 1).map { n -> base.take(MAX_NAME - 1 - n.toString().length).trim() + " $n" }.first { it.lowercase() !in taken }
    }

    /** Two or three sports in one text ("Soccer, Tennis"); one, none or more stay as they are and are counted by the label. */
    fun sportNames(names: List<String>): List<String> = if (names.size in 2..3) listOf(names.joinToString(", ")) else names

    fun encode(list: List<Saved>): String = list.take(MAX).joinToString("\n") { s ->
        val c = s.choice
        listOf(
            (if (c.favOnly) "f" else "") + (if (c.mine) "m" else "") + (if (c.lang) "l" else ""),
            c.sports.sorted().joinToString(","), s.tab?.id.orEmpty(), cleanName(s.name)
        ).joinToString("\t")
    }

    /**
     * The stored filters. Left out: damaged lines, lines without a name or a choice, and lines whose sports are all unknown (they would show
     * every sport). Of a line with known and unknown sports the known ones stay. An unknown tab is no tab.
     * A name that comes twice gets a number, as when saving: the list on screen needs every name once.
     */
    fun decode(text: String?, known: Collection<String>): List<Saved> = (text ?: "").split('\n').mapNotNull { line ->
        val p = line.trimEnd('\r').split('\t', limit = 4)
        if (p.size < 4) return@mapNotNull null
        val sports = SportHubLogic.decodeSports(p[1], known)
        if (sports.isEmpty() && p[1].isNotBlank()) return@mapNotNull null
        val choice = Choice(sports, 'f' in p[0], 'm' in p[0], 'l' in p[0])
        val name = cleanName(p[3])
        if (name.isEmpty() || choice.empty) null else Saved(name, choice, SportHubLogic.Tab.entries.firstOrNull { it.id == p[2] })
    }.fold(emptyList()) { list, s -> put(list, s) }

    /** The tab [s] opens; null = the open one stays. A tab that is switched off is not opened. */
    fun opens(s: Saved, hidden: Set<Int>): SportHubLogic.Tab? = s.tab?.takeIf { it.index !in hidden }

    /**
     * Index of the filter that is on, or -1: the choice is the same and its tab is open. A filter with its tab goes before one without.
     * One whose tab is switched off counts as without a tab, as it is applied that way ([opens]).
     */
    fun active(list: List<Saved>, now: Choice, tab: SportHubLogic.Tab, hidden: Set<Int>): Int {
        if (now.empty) return -1
        val same = list.indices.filter { list[it].choice.same(now) }
        return same.firstOrNull { opens(list[it], hidden) == tab } ?: same.firstOrNull { opens(list[it], hidden) == null } ?: -1
    }

    fun state(list: List<Saved>, now: Choice, active: Int): State = when {
        now.empty -> State.EMPTY
        active >= 0 -> State.SAVED
        list.size >= MAX -> State.FULL
        else -> State.CAN
    }

    /** The list with [s] behind the others, or in the place of number [at]. The name is made free; a blank one or a full list changes nothing. */
    fun put(list: List<Saved>, s: Saved, at: Int? = null): List<Saved> {
        val next = s.copy(name = freeName(s.name, list, at ?: -1))
        return when {
            next.name.isEmpty() || next.choice.empty -> list
            at != null -> list.mapIndexed { i, x -> if (i == at) next else x }
            list.size >= MAX -> list
            else -> list + next
        }
    }

    fun rename(list: List<Saved>, at: Int, name: String): List<Saved> = list.getOrNull(at)?.let { put(list, it.copy(name = name), at) } ?: list

    fun remove(list: List<Saved>, at: Int): List<Saved> = list.filterIndexed { i, _ -> i != at }
}
