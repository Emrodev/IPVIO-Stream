package com.ipvio.stream

/**
 * Find the other sources of a movie using the same identity as the catalogue.
 */
object MovieSourcesLogic {
    /** The movie itself first, then the other entries with its key in playlist order. One pass over [all] (the rule since 1.0). */
    fun scan(item: Item, all: List<Item>): List<Item> {
        if (item.kind != Kind.MOVIE) return listOf(item)
        val identity = VodBundleLogic.Identity(all)
        val key = identity.key(item)
        return listOf(item) + all.filter { it.kind == Kind.MOVIE && it.id != item.id && identity.key(it) == key }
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
    private val hashes: IntArray, private val movies: Array<Item?>, val metadataVersion: Int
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
        fun build(all: List<Item>, metadataVersion: Int = 0, cachedId: (Item) -> Int = { 0 }): MovieSourceIndex {
            var n = 0
            for (x in all) if (x.kind == Kind.MOVIE) n++
            val hashes = IntArray(n)
            val movies = arrayOfNulls<Item>(n)
            val identity = VodBundleLogic.Identity(all, cachedId)
            var j = 0
            for (x in all) {
                if (x.kind != Kind.MOVIE || j >= n) continue
                hashes[j] = identity.key(x).hashCode()
                movies[j] = x
                j++
            }
            return MovieSourceIndex(all, identity, hashes, movies, metadataVersion)
        }
    }
}
