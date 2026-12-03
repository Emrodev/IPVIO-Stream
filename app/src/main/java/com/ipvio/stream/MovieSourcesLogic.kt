package com.ipvio.stream

/**
 * Find the other sources of a movie using the same identity as the catalogue.
 */
object MovieSourcesLogic {
    /** Narrow the working set before building identity maps when the full index would be too costly. */
    fun scan(item: Item, all: List<Item>, cachedId: (Item) -> Int = { 0 }, checkpoint: () -> Unit = {}): List<Item> {
        if (item.kind != Kind.MOVIE) return listOf(item)
        fun id(movie: Item) = if (movie.tmdb > 0) movie.tmdb else cachedId(movie)
        val title = item.movieTitleKey
        val ids = HashSet<Int>()
        id(item).takeIf { it > 0 }?.let(ids::add)
        for ((index, movie) in all.withIndex()) {
            if (index and 255 == 0) checkpoint()
            if (movie.kind == Kind.MOVIE && movie.movieTitleKey == title) id(movie).takeIf { it > 0 }?.let(ids::add)
        }
        val titles = hashSetOf(title)
        if (ids.isNotEmpty()) for ((index, movie) in all.withIndex()) {
            if (index and 255 == 0) checkpoint()
            if (movie.kind == Kind.MOVIE && id(movie) in ids) titles.add(movie.movieTitleKey)
        }
        val candidates = all.filterIndexed { index, movie ->
            if (index and 255 == 0) checkpoint()
            movie.kind == Kind.MOVIE && movie.movieTitleKey in titles
        }
        val identity = VodBundleLogic.Identity(candidates, cachedId, checkpoint)
        val key = identity.key(item)
        return listOf(item) + candidates.filter { it.id != item.id && identity.key(it) == key }
    }

}

/**
 * T-069c: the movies of the loaded playlists with a hash per key, built once in the background.
 * [alternatives] compares numbers instead of texts for every title, so pressing Play no longer runs a text comparison over
 * the whole playlist on the main thread. Same result and order as [MovieSourcesLogic.scan]. Memory: one number and one
 * reference per movie (about 1 MB for 150,000 movies). [all] must not be changed after the build (it never is: every load,
 * filter or change makes a new list).
 */
class MovieSourceIndex private constructor(
    val all: List<Item>, private val identity: VodBundleLogic.Identity,
    private val hashes: IntArray, private val movies: Array<Item?>
) {
    fun alternatives(item: Item): List<Item> {
        if (item.kind != Kind.MOVIE) return listOf(item)
        val key = identity.key(item)
        val hash = key.hashCode()
        val same = ArrayList<Item>(4)
        same.add(item)
        for (j in hashes.indices) {
            if (hashes[j] != hash) continue
            val x = movies[j] ?: continue
            if (x.id != item.id && identity.key(x) == key) same.add(x)
        }
        return same
    }

    companion object {
        fun build(all: List<Item>, cachedId: (Item) -> Int = { 0 }, checkpoint: () -> Unit = {}): MovieSourceIndex {
            var n = 0
            for (x in all) if (x.kind == Kind.MOVIE) n++
            val hashes = IntArray(n)
            val movies = arrayOfNulls<Item>(n)
            val identity = VodBundleLogic.Identity(all, cachedId, checkpoint)
            var j = 0
            for ((index, x) in all.withIndex()) {
                if (index and 255 == 0) checkpoint()
                if (x.kind != Kind.MOVIE || j >= n) continue
                hashes[j] = identity.key(x).hashCode()
                movies[j] = x
                j++
            }
            return MovieSourceIndex(all, identity, hashes, movies)
        }
    }
}
