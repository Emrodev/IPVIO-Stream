package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ipvio.stream.SmartCatFetchLogic.Act
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * T-276c: loads the TMDB lists of the smart categories into [SmartCatStore], one request at a time at background priority. It
 * pauses while something plays and while the viewer presses keys. Every page is stored at once, so after the app was closed or
 * the connection was lost the next start goes on with the next page.
 *
 * Nothing is requested, and the database is not even created, until the smart categories are on **and** the user agreed
 * ([SmartCatPrefsLogic.Settings.mayLoad]). The question is in `SmartCatSettingsBlock.kt`.
 */
object SmartCatFetch {
    private val scope = CoroutineScope(SupervisorJob() + BgWork.io + BgWork.guard)
    private var job: Job? = null

    var running by mutableStateOf(false)
        private set
    /** Pages loaded in this pass. */
    var pages by mutableIntStateOf(0)
        private set
    /** Steps when stored lists changed, so the rows are built again. */
    var version by mutableIntStateOf(0)
        private set

    /** Starts or continues the loading with the current settings. A running pass ends first. Also call it after a change of the settings. [refresh]: load complete lists again. */
    @Synchronized
    fun restart(ctx: Context, refresh: Boolean = false) {
        val app = ctx.applicationContext
        val old = job
        job = scope.launch {
            old?.cancelAndJoin()
            val s = SmartCatSettings.settings(app)
            if (s.mayLoad(MetaRepo.enabled())) run(SmartCatStore.get(app), s.lists(), refresh)
        }
    }

    /** Ends a running pass; what is stored stays. */
    @Synchronized
    fun stop() { job?.cancel() }

    private suspend fun run(store: SmartCatStore, lists: List<CollectionRules.Coll>, refresh: Boolean) {
        val t0 = System.currentTimeMillis()
        val skip = HashSet<Pair<String, Boolean>>()
        pages = 0
        running = true
        try {
            store.prune()
            if (refresh) store.expire()
            val light = DevicePerf.profile.reduceVisuals || DevicePerf.profile.genreDelayMs >= DevicePerfLogic.GENRE_DELAY_LIGHT_MS
            var attempt = 1
            while (true) {
                while (AppNav.playing) delay(2_000)
                Calm.await(CalmLogic.QUIET_MS, CalmLogic.PAUSE_MAX_MS)
                val step = SmartCatLogic.next(store.states(), System.currentTimeMillis(), lists, skip) ?: break
                val coll = lists.first { it.key == step.key }
                val rule = coll.rule(step.isTv)
                val path = rule?.let { CollectionRules.discoverPath(it, step.isTv, step.page) }
                if (rule == null || path == null) { skip += step.key to step.isTv; continue }
                when (val a = SmartCatFetchLogic.act(MetaRepo.discoverPage(path), rule, attempt)) {
                    is Act.Save -> {
                        store.savePage(coll, step.isTv, step.page, a.totalPages, a.ids, System.currentTimeMillis())
                        attempt = 1
                        if (++pages % SmartCatFetchLogic.PAGES_PER_STEP == 0) version++
                        delay(CalmLogic.genrePauseMs(light))
                    }
                    is Act.Wait -> { attempt++; delay(a.ms) }
                    Act.SkipList -> { attempt = 1; skip += step.key to step.isTv }
                    Act.Stop -> break
                }
            }
            if (pages > 0 || skip.isNotEmpty()) note(SmartCatFetchLogic.line("end", pages, skip.size, System.currentTimeMillis() - t0))
        } finally {
            if (pages > 0) version++
            running = false
        }
    }

    private fun note(line: String) { runCatching { Diag.note(line) } }
}
