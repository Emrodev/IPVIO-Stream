package com.ipvio.stream

import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Group catalogue cards without doing a full category pass on the UI thread. */
@Composable
internal fun bundledMovieCards(items: List<Item>, preferFirst: Boolean = false): List<Item> {
    if (!General.bundleVod || items.size <= 1 || !remember(items) { items.any { it.kind == Kind.MOVIE } }) return items
    val result = produceState<Pair<List<Item>, List<Item>>?>(null, items, preferFirst) {
        value = items to withContext(Dispatchers.Default) { VodBundle.bundle(items, preferFirst).list }
    }.value
    return result?.takeIf { it.first == items }?.second.orEmpty()
}

/** Movie groups for the catalogue and the recent row. */
object VodBundle {
    private class Cached(val source: List<Item>, val metadataVersion: Int, val result: VodBundleLogic.Result)
    @Volatile private var browse: Cached? = null

    /** Bundled catalogue, computed off the main thread. */
    fun of(items: List<Item>): VodBundleLogic.Result {
        val metadataVersion = Classifier.version
        browse?.takeIf { it.source === items && it.metadataVersion == metadataVersion }?.let { return it.result }
        val n = bundle(items)
        browse = Cached(items, metadataVersion, n)
        return n
    }

    internal fun bundle(items: List<Item>, preferFirst: Boolean = false): VodBundleLogic.Result =
        VodBundleLogic.bundle(items, preferFirst, MetaRepo::cachedMovieTmdbId)

    /** Group before applying the row limit. */
    fun newest(items: List<Item>, limit: Int): List<Item> {
        val bundle = of(items)
        return RecentSortLogic.newestN(bundle.list, limit, bundle::addedAt)
    }
}
