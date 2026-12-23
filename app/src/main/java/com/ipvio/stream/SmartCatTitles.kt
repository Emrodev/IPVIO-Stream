package com.ipvio.stream

import android.content.Context
import kotlinx.coroutines.withContext

/**
 * T-276d: the smart collections with the titles of the playlist, for the rows on Home, Movies and Series and for the categories
 * page. Compares TMDB ids on the device; no request is made here. While the smart categories are off the result is empty and
 * nothing is read.
 */
internal object SmartCatTitles {
    /** Collection key to titles, best known first, in the order of [CollectionRules.GENERAL]; only collections with enough titles. */
    class Lists(val movies: Map<String, List<Item>>, val series: Map<String, List<Item>>) {
        fun of(kind: Kind) = if (kind == Kind.MOVIE) movies else series
        /** Home: movies and series of a collection in one row. */
        val both: Map<String, List<Item>> by lazy {
            CollectionRules.GENERAL.map { it.key }.filter { it in movies || it in series }
                .associateWith { SmartCatLogic.mix(movies[it].orEmpty(), series[it].orEmpty()) }
        }
        val isEmpty: Boolean get() = movies.isEmpty() && series.isEmpty()
    }
    val EMPTY = Lists(emptyMap(), emptyMap())

    /** Everything the result depends on besides the Home data, which is compared as an object. */
    private data class Key(val profile: Int, val settings: Int, val fetch: Int, val noAdult: Boolean)
    private class Entry(val data: Any, val key: Key, val lists: Lists)
    @Volatile private var last: Entry? = null

    /** Movies and series of the playlist with a TMDB id, and all of them; null = not counted (database mode). */
    @Volatile var coverage: Pair<Int, Int>? = null
        private set

    private fun key(fetch: Int, noAdult: Boolean) = Key(Profiles.active, SmartCatSettings.version, fetch, noAdult)

    /** The last result when nothing changed, so a Home screen that is built again shows the rows at once. */
    fun cached(data: Any, fetch: Int, noAdult: Boolean): Lists? = last?.takeIf { it.data === data && it.key == key(fetch, noAdult) }?.lists

    /** [data]: the Home data object [movies] and [series] belong to (its rows without private and, with [noAdult], adult titles). */
    suspend fun get(ctx: Context, data: Any, movies: List<Item>, series: List<Item>, noAdult: Boolean, fetch: Int = SmartCatFetch.version): Lists {
        cached(data, fetch, noAdult)?.let { return it }
        val k = key(fetch, noAdult)
        val s = SmartCatSettings.settings(ctx)
        // Without the consent (e.g. after a restore) nothing of the smart categories is shown (T-276h)
        if (!s.mayLoad(MetaRepo.enabled())) return EMPTY
        return withContext(BgWork.io) { runCatching { build(ctx, s, movies, series, noAdult) }.getOrNull() }?.also { last = Entry(data, k, it) } ?: EMPTY
    }

    private fun build(ctx: Context, s: SmartCatPrefsLogic.Settings, movies: List<Item>, series: List<Item>, noAdult: Boolean): Lists {
        val t0 = SpeedLog.now()
        val colls = CollectionRules.GENERAL.filter { s.collOn(it.key) }
        val store = SmartCatStore.get(ctx)
        val marks = SmartCatSettings.marks(ctx)   // T-276h
        val cat = if (PlaylistStore.dbKey != null) PlaylistStore.catalogNow() else null
        val known = if (cat != null) MetaRepo.knownKeys() else emptySet()
        var withId = 0

        fun of(kind: Kind, memory: List<Item>): Map<String, List<Item>> {
            val isTv = kind == Kind.SERIES
            val prefix = kind.name + "|"
            val metas: List<Pair<String, Meta>> = (if (cat != null) known.filter { it.startsWith(prefix) } else memory.map { it.mk })
                .mapNotNull { k -> MetaRepo.cachedKey(k)?.takeIf { it.tmdbId > 0 }?.let { k to it } }
            val ranked = LinkedHashMap<String, List<Int>>()
            for (c in colls) {
                val rule = c.rule(isTv) ?: continue
                ranked[c.key] = if (c.local) SmartCatLogic.localIds(metas, rule, { it.second.tmdbId }, { it.second.genreIds }, { it.second.votes })
                    else store.ids(c.list, isTv)
            }
            val wanted = HashSet<Int>()
            ranked.values.forEach { wanted.addAll(it) }
            // T-276h: titles added by hand to a collection that exists for this type
            val added = colls.filter { it.rule(isTv) != null }
                .associate { it.key to SmartCatPrefsLogic.marked(marks, it.key, SmartCatLogic.Mark.IN).filter { k -> k.startsWith(prefix) }.toSet() }
            val addedAll = added.values.flatten().toSet()
            if (wanted.isEmpty() && addedAll.isEmpty()) return emptyMap()
            // Database mode: memory holds only a part of the playlist, so the titles with these ids are read from the database
            val titles = if (cat == null) memory else {
                val mks = HashSet<String>(cat.mksByTmdb(wanted, kind))
                metas.forEach { (k, m) -> if (m.tmdbId in wanted) mks.add(k) }
                mks.addAll(addedAll)
                HubHide.filter(fromDb(cat, mks, kind, noAdult))   // T-276i: the general collections are part of Movies and Series
            }
            val byTmdb = HashMap<Int, ArrayList<Item>>()
            val byKey = HashMap<String, Item>()
            for (i in titles) {
                if (i.mk in addedAll) byKey[i.mk] = i
                val id = if (i.tmdb > 0) i.tmdb else MetaRepo.cached(i)?.tmdbId ?: 0
                if (id <= 0) continue
                withId++
                if (id in wanted) byTmdb.getOrPut(id) { ArrayList(1) }.add(i)
            }
            val out = LinkedHashMap<String, List<Item>>()
            for (c in colls) {
                if (c.rule(isTv) == null) continue
                val auto = SmartCatLogic.titles(ranked[c.key].orEmpty(), byTmdb) { it.mk }
                val l = SmartCatLogic.marked(auto, added[c.key].orEmpty().mapNotNull { byKey[it] },
                    SmartCatPrefsLogic.marked(marks, c.key, SmartCatLogic.Mark.OUT)) { it.mk }
                if (SmartCatLogic.shown(l.size)) out[c.key] = l
            }
            return out
        }

        val m = of(Kind.MOVIE, movies)
        val t = of(Kind.SERIES, series)
        coverage = if (cat == null && withId > 0) withId to movies.size + series.size else null   // 0: nothing was compared yet
        runCatching { Diag.note("Smart categories: ${m.size} with movies, ${t.size} with series, matched in ${SpeedLog.now() - t0} ms") }
        return Lists(m, t)
    }

    /** The titles [mks] of the database as the lists in memory hold them: without private and, with [noAdult], adult titles. */
    private fun fromDb(cat: Catalog, mks: Collection<String>, kind: Kind, noAdult: Boolean): List<Item> {
        val rows = HomeDbLogic.rows(cat.byMks(mks).filter(PlaylistStore.shownFilter()).filter { it.kind == kind }, kind == Kind.MOVIE,
            { PrivateCats.filter(it) }, LangVersions.pref(), noAdult) { ParentalLogic.isAdult(it.group, it.title) }
        return LangVersions.merge(rows)
    }

    private fun idOf(i: Item): Int = if (i.tmdb > 0) i.tmdb else MetaRepo.cached(i)?.tmdbId?.coerceAtLeast(0) ?: 0

    private fun isAnime(m: Meta?, inList: Boolean): Boolean =
        AnimeHubLogic.isAnime(m?.genreIds.orEmpty(), m?.lang, m?.countries.orEmpty(), inList)

    /** T-276f/g: the titles of a hub and its categories (collection key to titles, best known first), movies and series apart. */
    class Hub(
        val movies: List<Item>, val series: List<Item>, val movieColls: Map<String, List<Item>>, val seriesColls: Map<String, List<Item>>,
        private val other: (Item) -> Boolean
    ) {
        private val keys: Set<String> = HashSet<String>().also { s -> movies.forEach { s.add(it.mk) }; series.forEach { s.add(it.mk) } }
        /** Is [i] a title of this hub? Also for a title of the history that is not one of the lists (another language version). */
        fun has(i: Item): Boolean = i.kind != Kind.LIVE && (i.mk in keys || other(i))
    }
    private val NO_HUB = Hub(emptyList(), emptyList(), emptyMap(), emptyMap()) { false }

    /** [extra]: what only one hub depends on (the Kids hub: country and age ratings). */
    private class HubEntry(val data: Any, val key: Key, val extra: String, val indexReady: Boolean, val hub: Hub)
    private val lastHub = java.util.concurrent.ConcurrentHashMap<Int, HubEntry>()

    private fun extra(id: Int): String = if (id == MenuLogic.KIDS) SmartCatFetch.country() + "|" + SmartCatFetch.ageVersion else ""

    private fun on(s: SmartCatPrefsLogic.Settings, id: Int): Boolean =
        if (id == MenuLogic.KIDS) s.kidsHub(MetaRepo.enabled()) else s.animeHub(MetaRepo.enabled())

    fun cachedHub(id: Int, data: Any, fetch: Int, noAdult: Boolean): Hub? = lastHub[id]?.takeIf {
        it.data === data && it.key == key(fetch, noAdult) && it.extra == extra(id) && it.indexReady == MetaRepo.indexReady
    }?.hub

    /** The hub of the menu id [id]; null while it is off. The other arguments are those of [get]. */
    suspend fun hub(ctx: Context, id: Int, data: Any, movies: List<Item>, series: List<Item>, noAdult: Boolean, fetch: Int = SmartCatFetch.version): Hub? {
        cachedHub(id, data, fetch, noAdult)?.let { return it }
        val k = key(fetch, noAdult)
        val e = extra(id)
        val indexReady = MetaRepo.indexReady
        val s = SmartCatSettings.settings(ctx)
        if (!on(s, id)) return null
        val built = withContext(BgWork.io) {
            runCatching { if (id == MenuLogic.KIDS) buildKids(ctx, s, movies, series, noAdult) else buildAnime(ctx, s, movies, series, noAdult) }
                .onFailure { Diag.note("Hub $id: matching failed (${it.javaClass.simpleName})") }.getOrNull()
        }
        // A failure shows an empty page instead of a skeleton for ever; it is not kept, so the next visit tries again
        return built?.also { lastHub[id] = HubEntry(data, k, e, indexReady, it) } ?: NO_HUB
    }

    private fun buildAnime(ctx: Context, s: SmartCatPrefsLogic.Settings, movies: List<Item>, series: List<Item>, noAdult: Boolean): Hub {
        val t0 = SpeedLog.now()
        val store = SmartCatStore.get(ctx)
        val cat = if (PlaylistStore.dbKey != null) PlaylistStore.catalogNow() else null
        val known = if (cat != null) MetaRepo.knownKeys() else emptySet()
        val colls = CollectionRules.ANIME.filter { s.collOn(it.key) }
        val marks = SmartCatSettings.marks(ctx)
        val inn = SmartCatPrefsLogic.marked(marks, SmartCatPrefsLogic.T_ANIME, SmartCatLogic.Mark.IN)
        val out_ = SmartCatPrefsLogic.marked(marks, SmartCatPrefsLogic.T_ANIME, SmartCatLogic.Mark.OUT)

        fun of(kind: Kind, memory: List<Item>): Triple<List<Item>, Map<String, List<Item>>, Set<Int>> {
            val isTv = kind == Kind.SERIES
            val list = store.ids(CollectionRules.ANIME_LIST, isTv).toHashSet()
            val titles = if (cat == null) memory else {
                val mks = HashSet<String>(cat.mksByTmdb(list, kind))
                val prefix = kind.name + "|"
                for (k in known) if (k.startsWith(prefix)) MetaRepo.cachedKey(k)?.let { if (isAnime(it, it.tmdbId in list)) mks.add(k) }
                inn.forEach { if (it.startsWith(prefix)) mks.add(it) }
                fromDb(cat, mks, kind, noAdult)
            }
            // T-276h: a removed title also takes its other language versions with it
            val outIds = titles.filter { it.mk in out_ }.mapTo(HashSet()) { idOf(it) }.also { it.remove(0) }
            val anime = ArrayList<Item>()
            val metas = ArrayList<Pair<Int, Meta>>()
            val byTmdb = HashMap<Int, ArrayList<Item>>()
            for (i in titles) {
                val id = idOf(i)
                val m = MetaRepo.cached(i)
                if (i.mk in out_ || id in outIds) continue
                if (i.mk !in inn && !isAnime(m, id > 0 && id in list)) continue
                anime.add(i)
                if (id <= 0) continue
                byTmdb.getOrPut(id) { ArrayList(1) }.add(i)
                if (m != null) metas.add(id to m)
            }
            val out = LinkedHashMap<String, List<Item>>()
            for (c in colls) {
                val rule = c.rule(isTv) ?: continue
                val ids = if (c.local) SmartCatLogic.localIds(metas, rule, { it.first }, { it.second.genreIds }, { it.second.votes })
                    else store.ids(c.list, isTv)
                SmartCatLogic.titles(ids, byTmdb) { it.mk }.let { if (it.isNotEmpty()) out[c.key] = it }
            }
            return Triple(anime, out, list)
        }

        val m = of(Kind.MOVIE, movies)
        val t = of(Kind.SERIES, series)
        runCatching { Diag.note("Anime hub: ${m.first.size} movies, ${t.first.size} series, matched in ${SpeedLog.now() - t0} ms") }
        val movieList = m.third
        val seriesList = t.third
        return Hub(m.first, t.first, m.second, t.second) { i ->
            i.mk !in out_ && isAnime(MetaRepo.cached(i), idOf(i).let { it > 0 && it in if (i.kind == Kind.SERIES) seriesList else movieList })
        }
    }

    /**
     * T-276g: the Kids hub. A title is in it only with a TMDB id, a genre of the rule and a stored rating within the setting
     * ([KidsHubLogic.allows]). Adult titles are out whatever the parental setting says. Genres, id and rating are those of the
     * same TMDB record (the one the genre detection found).
     */
    private fun buildKids(ctx: Context, s: SmartCatPrefsLogic.Settings, movies: List<Item>, series: List<Item>, noAdult: Boolean): Hub {
        val t0 = SpeedLog.now()
        val store = SmartCatStore.get(ctx)
        val cat = if (PlaylistStore.dbKey != null) PlaylistStore.catalogNow() else null
        val known = if (cat != null) MetaRepo.knownKeys() else emptySet()
        val country = SmartCatFetch.country()
        val colls = CollectionRules.KIDS.filter { s.collOn(it.key) }
        val marks = SmartCatSettings.marks(ctx)
        val inn = SmartCatPrefsLogic.marked(marks, SmartCatPrefsLogic.T_KIDS, SmartCatLogic.Mark.IN)
        val out_ = SmartCatPrefsLogic.marked(marks, SmartCatPrefsLogic.T_KIDS, SmartCatLogic.Mark.OUT)
        val loaded = store.states().filter { it.key == CollectionRules.ADULT_ANIMATION_LIST && it.pagesDone > 0 }.map { it.isTv }.toSet()

        fun of(kind: Kind, memory: List<Item>): Triple<List<Item>, Map<String, List<Item>>, Set<Int>> {
            val isTv = kind == Kind.SERIES
            val ages = store.ages(isTv, country)
            val adultAnim = store.ids(CollectionRules.ADULT_ANIMATION_LIST, isTv).toHashSet()
            val anime = store.ids(CollectionRules.ANIME_LIST, isTv).toHashSet()
            fun allowed(i: Item, m: Meta?): Boolean = m != null && m.tmdbId > 0 && KidsHubLogic.allows(
                m.genreIds, ages[m.tmdbId], s.kidsAge, s.kidsUnrated,
                m.tmdbId in adultAnim || i.tmdb in adultAnim || ParentalLogic.isAdult(i.group, i.title), isTv in loaded
            )
            val titles = if (cat == null) memory else {
                val prefix = kind.name + "|"
                val mks = HashSet<String>()
                val ids = HashSet<Int>()
                for (k in known) if (k.startsWith(prefix)) MetaRepo.cachedKey(k)?.let {
                    if (it.tmdbId > 0 && KidsHubLogic.allows(it.genreIds, ages[it.tmdbId], s.kidsAge, s.kidsUnrated, it.tmdbId in adultAnim, isTv in loaded)) {
                        mks.add(k); ids.add(it.tmdbId)
                    }
                }
                mks.addAll(cat.mksByTmdb(ids, kind))
                inn.forEach { if (it.startsWith(prefix)) mks.add(it) }
                fromDb(cat, mks, kind, noAdult)
            }
            val outIds = titles.filter { it.mk in out_ }.mapTo(HashSet()) { MetaRepo.cached(it)?.tmdbId ?: 0 }.also { it.remove(0) }
            val kids = ArrayList<Item>()
            val metas = ArrayList<Pair<Int, Meta>>()
            val byTmdb = HashMap<Int, ArrayList<Item>>()
            for (i in titles) {
                val m = MetaRepo.cached(i)
                if (i.mk in out_ || (m != null && m.tmdbId in outIds)) continue
                // T-276h: added by hand wins over genre and age; adult titles stay out all the same
                if (!allowed(i, m) && !(i.mk in inn && !ParentalLogic.isAdult(i.group, i.title))) continue
                kids.add(i)
                if (m == null || m.tmdbId <= 0) continue
                byTmdb.getOrPut(m.tmdbId) { ArrayList(1) }.add(i)
                metas.add(m.tmdbId to m)
            }
            val out = LinkedHashMap<String, List<Item>>()
            for (c in colls) {
                val rule = c.rule(isTv) ?: continue
                val pool = if (c.animeOnly) metas.filter { isAnime(it.second, it.first in anime) } else metas
                val ids = if (c.local) SmartCatLogic.localIds(pool, rule, { it.first }, { it.second.genreIds }, { it.second.votes })
                    else store.ids(c.list, isTv)
                SmartCatLogic.titles(ids, byTmdb) { it.mk }.let { if (it.isNotEmpty()) out[c.key] = it }
            }
            return Triple(kids, out, byTmdb.keys.toHashSet())
        }

        val m = of(Kind.MOVIE, movies)
        val t = of(Kind.SERIES, series)
        runCatching { Diag.note("Kids hub: ${m.first.size} movies, ${t.first.size} series, matched in ${SpeedLog.now() - t0} ms") }
        val movieIds = m.third
        val seriesIds = t.third
        return Hub(m.first, t.first, m.second, t.second) { i ->
            val id = MetaRepo.cached(i)?.tmdbId ?: 0
            i.mk !in out_ && id > 0 && id in (if (i.kind == Kind.SERIES) seriesIds else movieIds) && !ParentalLogic.isAdult(i.group, i.title)
        }
    }

    /** Named rows of today: another part of the collections every day, all of them when there are at most [n]. */
    fun today(lists: Map<String, List<Item>>, n: Int, now: Long = System.currentTimeMillis()): List<Pair<String, List<Item>>> {
        val day = (now + java.util.TimeZone.getDefault().getOffset(now)) / 86_400_000L
        return SmartCatLogic.dailyRows(lists.keys.toList(), day, n).map { SmartCatTexts.name(it) to lists.getValue(it) }
    }
}
