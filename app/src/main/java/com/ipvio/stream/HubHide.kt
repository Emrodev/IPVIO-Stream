package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.ipvio.stream.SmartCatLogic.Mark
import com.ipvio.stream.SmartCatPrefsLogic as L
import kotlinx.coroutines.withContext

/**
 * T-276i: "hide from Movies, Series, search and Home" of a hub. One question, [hides], that the lists of these places ask; the
 * hubs themselves and the viewer's own rows (continue watching, My List, recently watched, favorites) do not ask it. With
 * both switches off there is no rule, [version] stays as it is and every list is the same as without this.
 */
internal object HubHide {
    @Volatile private var rule: ((Item) -> Boolean)? = null
    private var signature = ""

    /** Steps when the rule changes, so the lists are built again. */
    var version by mutableIntStateOf(0)
        private set
    val active: Boolean get() = rule != null

    fun hides(i: Item): Boolean = rule?.invoke(i) == true
    fun filter(list: List<Item>): List<Item> = rule?.let { r -> list.filterNot(r) } ?: list

    /** Builds the rule for the current profile again when something it depends on changed. */
    suspend fun refresh(ctx: Context) = withContext(BgWork.io) {
        runCatching { build(ctx.applicationContext) }.onFailure { Diag.note("Hub titles: not hidden (${it.javaClass.simpleName})") }
    }

    @Synchronized
    private fun build(ctx: Context) {
        val s = SmartCatSettings.settings(ctx)
        val works = MetaRepo.enabled()
        val anime = s.hidesAnime(works)
        val kids = s.hidesKids(works)
        val country = if (kids) SmartCatFetch.country() else ""
        val sig = if (!anime && !kids) "" else listOf(
            Profiles.active, SmartCatSettings.version, SmartCatFetch.version, SmartCatFetch.ageVersion, MetaRepo.indexReady, country
        ).joinToString("|")
        if (sig == signature) return
        rule = if (sig.isEmpty()) null else make(ctx, s, anime, kids, country)
        signature = sig
        version++
    }

    private fun make(ctx: Context, s: L.Settings, anime: Boolean, kids: Boolean, country: String): (Item) -> Boolean {
        val store = SmartCatStore.get(ctx)
        val marks = SmartCatSettings.marks(ctx)
        fun list(name: String) = listOf(false, true).associateWith { store.ids(name, it).toHashSet() }
        val animeIds = list(CollectionRules.ANIME_LIST)
        val adultIds = if (kids) list(CollectionRules.ADULT_ANIMATION_LIST) else emptyMap()
        val ages = if (kids) listOf(false, true).associateWith { store.ages(it, country) } else emptyMap()
        val loaded = store.states().filter { it.key == CollectionRules.ADULT_ANIMATION_LIST && it.pagesDone > 0 }.map { it.isTv }.toSet()
        val animeIn = L.marked(marks, L.T_ANIME, Mark.IN)
        val animeOut = L.marked(marks, L.T_ANIME, Mark.OUT)
        val kidsIn = L.marked(marks, L.T_KIDS, Mark.IN)
        val kidsOut = L.marked(marks, L.T_KIDS, Mark.OUT)

        fun isAnime(i: Item, m: Meta?, isTv: Boolean): Boolean {
            if (i.mk in animeOut) return false
            if (i.mk in animeIn) return true
            val id = if (i.tmdb > 0) i.tmdb else m?.tmdbId ?: 0
            return AnimeHubLogic.isAnime(m?.genreIds.orEmpty(), m?.lang, m?.countries.orEmpty(), id > 0 && id in animeIds.getValue(isTv))
        }
        fun isKids(i: Item, m: Meta?, isTv: Boolean): Boolean {
            if (i.mk in kidsOut || ParentalLogic.isAdult(i.group, i.title)) return false
            if (i.mk in kidsIn) return true
            if (m == null || m.tmdbId <= 0) return false
            val blocked = m.tmdbId in adultIds.getValue(isTv) || i.tmdb in adultIds.getValue(isTv)
            return KidsHubLogic.allows(m.genreIds, ages.getValue(isTv)[m.tmdbId], s.kidsAge, s.kidsUnrated, blocked, isTv in loaded)
        }
        return { i ->
            if (i.kind == Kind.LIVE) false else {
                val m = MetaRepo.cached(i)
                val isTv = i.kind == Kind.SERIES
                (anime && isAnime(i, m, isTv)) || (kids && isKids(i, m, isTv))
            }
        }
    }
}
