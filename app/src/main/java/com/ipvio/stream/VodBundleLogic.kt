package com.ipvio.stream

/**
 * Movies that a provider offers several times in different qualities ("Dune", "Dune 4K", "NF - Dune FHD") become one
 * entry with the best picture; the other versions stay reachable on the detail page. Pure logic.
 *
 * Provider TMDB IDs take priority. Without an ID, use a normalized title and year.
 */
object VodBundleLogic {
    class Result(
        /** One entry per movie: the best version, in the order of the first appearance. */
        val list: List<Item>,
        /** Id of the shown entry → all versions, best first (only where there is more than one). */
        val variants: Map<String, List<Item>>,
    ) {
        /** A newly added version makes the film recent even when the highest quality was already in the catalogue. */
        fun addedAt(item: Item): Long = variants[item.id]?.maxOf { it.added } ?: item.added
    }

    /** Name without quality words, provider tag and language tag; "" when nothing is left. */
    fun baseName(title: String): String =
        LiveBundleLogic.baseName(MatchLogic.searchTitle(title))

    internal class Identity(items: List<Item>) {
        private val known = HashMap<String, Int>()

        init {
            for (movie in items) {
                if (movie.kind != Kind.MOVIE || movie.tmdb <= 0 || movie.year == null || movie.movieTitleKey.isEmpty()) continue
                val key = titleAndYear(movie)
                val previous = known.putIfAbsent(key, movie.tmdb)
                if (previous != null && previous != movie.tmdb) known[key] = 0
            }
        }

        fun key(movie: Item): Any {
            if (movie.tmdb > 0) return movie.tmdb
            if (movie.movieTitleKey.isEmpty()) return "id:${movie.id}"
            // An unknown year cannot establish a cross-playlist match.
            if (movie.year == null) return "source:${movie.src}|${movie.movieTitleKey}"
            val fallback = titleAndYear(movie)
            return when (val id = known[fallback]) {
                null -> fallback
                0 -> "source:${movie.src}|$fallback"
                else -> id
            }
        }

        private fun titleAndYear(movie: Item): String = "${movie.movieTitleKey}|${movie.year}"
    }

    fun bundle(items: List<Item>, preferFirst: Boolean = false): Result {
        val identity = Identity(items)
        val positions = HashMap<Any, Int>()
        val out = ArrayList<Item>(items.size)
        val versions = HashMap<Int, MutableList<Item>>()
        for (i in items) {
            if (i.kind != Kind.MOVIE) { out.add(i); continue }
            val position = positions.putIfAbsent(identity.key(i), out.size)
            if (position == null) out.add(i)
            else versions.getOrPut(position) { arrayListOf(out[position]) }.add(i)
        }
        val variants = HashMap<String, List<Item>>()
        for ((position, group) in versions) {
            val ordered = group.sortedByDescending { LiveBundleLogic.rank(it.title, it.quality) }
            if (!preferFirst) out[position] = ordered.first()
            variants[out[position].id] = ordered
        }
        return Result(out, variants)
    }
}
