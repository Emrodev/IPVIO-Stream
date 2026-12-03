package com.ipvio.stream

import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Group catalogue cards without doing a full category pass on the UI thread. */
@Composable
internal fun bundledMovieCards(items: List<Item>, preferFirst: Boolean = false): List<Item> {
    if (!General.bundleVod || items.size <= 1 || !remember(items) { items.any { it.kind == Kind.MOVIE } }) return items
    val result = produceState<Pair<List<Item>, List<Item>>?>(null, items, preferFirst) {
        value = items to withContext(VodBundle.worker) { VodBundle.bundle(items, preferFirst) { ensureActive() }.list }
    }.value
    return result?.takeIf { it.first == items }?.second.orEmpty()
}

/** Movie groups for the catalogue and the recent row. */
object VodBundle {
    internal val worker = Dispatchers.Default.limitedParallelism(1)
    private class Cached(val source: List<Item>, val result: VodBundleLogic.Result)
    @Volatile private var browse: Cached? = null

    /** Bundled catalogue, computed off the main thread. */
    fun of(items: List<Item>, checkpoint: () -> Unit = {}): VodBundleLogic.Result {
        browse?.takeIf { it.source === items }?.let { return it.result }
        val n = bundle(items, checkpoint = checkpoint)
        checkpoint()
        browse = Cached(items, n)
        return n
    }

    internal fun bundle(items: List<Item>, preferFirst: Boolean = false, checkpoint: () -> Unit = {}): VodBundleLogic.Result =
        VodBundleLogic.bundle(items, preferFirst, MetaRepo::cachedMovieTmdbId, checkpoint)

    internal fun clear() { browse = null }

}
