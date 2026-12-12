package com.ipvio.stream

/**
 * T-233: which titles the genre detection ([Classifier]) still has to work on, and the counts it reports. Pure logic,
 * no Android imports.
 *
 * A title is finished in one step: genres (search) and countries (details) together. Before, the countries came in a
 * second pass that only started after the whole first pass, so on a large list it rarely ran (6,638 of 10,725 titles had
 * no country five days after install).
 */
object ClassifierLogic {
    /** State of one title in the TMDB cache. */
    enum class State { NEW, NOT_FOUND, NO_COUNTRY, DONE }

    /**
     * [hasMeta] = a TMDB entry exists, [missed] = stored as "not found", [countriesEmpty] = the entry has no country yet
     * ("--" counts as a country: TMDB has none).
     */
    fun state(hasMeta: Boolean, missed: Boolean, countriesEmpty: Boolean): State = when {
        hasMeta && countriesEmpty -> State.NO_COUNTRY
        hasMeta -> State.DONE
        missed -> State.NOT_FOUND
        else -> State.NEW
    }

    /** Whether the pass has to touch the title: new titles and titles that still lack a country. */
    fun needsWork(s: State): Boolean = s == State.NEW || s == State.NO_COUNTRY

    data class Counts(val total: Int, val done: Int, val noCountry: Int, val notFound: Int, val new: Int)

    fun counts(states: List<State>): Counts = Counts(
        total = states.size,
        done = states.count { it == State.DONE },
        noCountry = states.count { it == State.NO_COUNTRY },
        notFound = states.count { it == State.NOT_FOUND },
        new = states.count { it == State.NEW },
    )

    /** One line for Settings > Diagnostics and the log; [requests] = TMDB requests sent by the pass. */
    fun line(stage: String, c: Counts, requests: Int? = null, ms: Long? = null): String =
        "Genre detection $stage: ${c.total} titles, ${c.done} done, ${c.new} without genres, ${c.noCountry} without country, " +
            "${c.notFound} not found" + (requests?.let { ", $it TMDB requests" } ?: "") + (ms?.let { ", ${it / 1000} s" } ?: "")
}
