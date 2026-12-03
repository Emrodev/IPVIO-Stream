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
        private val laterAdditions: Map<String, Long>,
    ) {
        /** A newly added version makes the film recent even when the highest quality was already in the catalogue. */
        fun addedAt(item: Item): Long = laterAdditions[item.id] ?: item.added
    }

    /** Name without quality words, provider tag and language tag; "" when nothing is left. */
    fun baseName(title: String): String =
        LiveBundleLogic.uncachedBaseName(MatchLogic.searchTitle(title))

    internal class Identity(items: List<Item>, cachedId: (Item) -> Int = { 0 }, checkpoint: () -> Unit = {}) {
        private val metadataIds = HashMap<String, Int>()
        private val known = HashMap<String, Int>()
        private val yearless = HashMap<String, Any>()
        private object Ambiguous

        init {
            for ((index, movie) in items.withIndex()) {
                if (index and 255 == 0) checkpoint()
                if (movie.kind != Kind.MOVIE) continue
                val id = if (movie.tmdb > 0) movie.tmdb else cachedId(movie)
                if (id > 0) {
                    if (movie.tmdb <= 0) metadataIds[movie.id] = id
                    if (movie.year == null || movie.movieTitleKey.isEmpty()) continue
                    val key = titleAndYear(movie)
                    val previous = known.putIfAbsent(key, id)
                    if (previous != null && previous != id) known[key] = 0
                } else if (movie.year == null && movie.movieTitleKey.isNotEmpty()) {
                    yearless[movie.movieTitleKey] = Unit
                }
            }
            // A yearless entry can join a single known film of that title. A second candidate makes it ambiguous.
            if (yearless.isNotEmpty()) for ((index, movie) in items.withIndex()) {
                if (index and 255 == 0) checkpoint()
                if (movie.kind != Kind.MOVIE) continue
                val candidate = identifiedKey(movie) ?: continue
                val title = movie.movieTitleKey
                val previous = yearless[title] ?: continue
                if (previous == Unit) yearless[title] = candidate
                else if (previous != candidate) yearless[title] = Ambiguous
            }
        }

        private fun id(movie: Item): Int = if (movie.tmdb > 0) movie.tmdb else metadataIds[movie.id] ?: 0

        fun key(movie: Item): Any {
            identifiedKey(movie)?.let { return it }
            if (movie.movieTitleKey.isEmpty()) return "id:${movie.id}"
            return when (val match = yearless[movie.movieTitleKey]) {
                Ambiguous -> "source:${movie.src}|${movie.movieTitleKey}"
                null, Unit -> "undated:${movie.movieTitleKey}"
                else -> match
            }
        }

        private fun identifiedKey(movie: Item): Any? {
            val id = id(movie)
            if (id > 0) return id
            if (movie.year == null || movie.movieTitleKey.isEmpty()) return null
            val fallback = titleAndYear(movie)
            return when (val id = known[fallback]) {
                null -> fallback
                0 -> "source:${movie.src}|$fallback"
                else -> id
            }
        }

        private fun titleAndYear(movie: Item): String = "${movie.movieTitleKey}|${movie.year}"
    }

    fun bundle(items: List<Item>, preferFirst: Boolean = false, cachedId: (Item) -> Int = { 0 }, checkpoint: () -> Unit = {}): Result {
        val identity = Identity(items, cachedId, checkpoint)
        val positions = HashMap<Any, Int>()
        val out = ArrayList<Item>(items.size)
        val latestByPosition = HashMap<Int, Long>()
        for ((index, i) in items.withIndex()) {
            if (index and 255 == 0) checkpoint()
            if (i.kind != Kind.MOVIE) { out.add(i); continue }
            val position = positions.putIfAbsent(identity.key(i), out.size)
            if (position == null) out.add(i)
            else {
                val current = out[position]
                val latest = maxOf(latestByPosition[position] ?: current.added, i.added)
                if (!preferFirst && LiveBundleLogic.rank(i.title, i.quality) > LiveBundleLogic.rank(current.title, current.quality)) out[position] = i
                if (latest > out[position].added) latestByPosition[position] = latest
                else latestByPosition.remove(position)
            }
        }
        return Result(out, latestByPosition.mapKeys { (position, _) -> out[position].id })
    }
}
