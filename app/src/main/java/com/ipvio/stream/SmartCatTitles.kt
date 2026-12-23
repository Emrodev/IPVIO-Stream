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
        if (!s.active(MetaRepo.enabled())) return EMPTY
        return withContext(BgWork.io) { runCatching { build(ctx, s, movies, series, noAdult) }.getOrNull() }?.also { last = Entry(data, k, it) } ?: EMPTY
    }

    private fun build(ctx: Context, s: SmartCatPrefsLogic.Settings, movies: List<Item>, series: List<Item>, noAdult: Boolean): Lists {
        val t0 = SpeedLog.now()
        val colls = CollectionRules.GENERAL.filter { s.collOn(it.key) }
        // Without consent there are no lists, and the database file must not be created
        val store = if (s.consent) SmartCatStore.get(ctx) else null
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
                    else store?.ids(c.list, isTv).orEmpty()
            }
            val wanted = HashSet<Int>()
            ranked.values.forEach { wanted.addAll(it) }
            if (wanted.isEmpty()) return emptyMap()
            // Database mode: memory holds only a part of the playlist, so the titles with these ids are read from the database
            val titles = if (cat == null) memory else {
                val mks = HashSet<String>(cat.mksByTmdb(wanted, kind))
                metas.forEach { (k, m) -> if (m.tmdbId in wanted) mks.add(k) }
                fromDb(cat, mks, kind, noAdult)
            }
            val byTmdb = HashMap<Int, ArrayList<Item>>()
            for (i in titles) {
                val id = if (i.tmdb > 0) i.tmdb else MetaRepo.cached(i)?.tmdbId ?: 0
                if (id <= 0) continue
                withId++
                if (id in wanted) byTmdb.getOrPut(id) { ArrayList(1) }.add(i)
            }
            val out = LinkedHashMap<String, List<Item>>()
            for ((key, ids) in ranked) SmartCatLogic.titles(ids, byTmdb) { it.mk }.let { if (SmartCatLogic.shown(it.size)) out[key] = it }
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

    /** T-276f: the titles of the Anime hub and its categories (collection key to titles, best known first), movies and series apart. */
    class Anime(
        val movies: List<Item>, val series: List<Item>, val movieColls: Map<String, List<Item>>, val seriesColls: Map<String, List<Item>>,
        private val movieList: Set<Int>, private val seriesList: Set<Int>
    ) {
        private val keys: Set<String> = HashSet<String>().also { s -> movies.forEach { s.add(it.mk) }; series.forEach { s.add(it.mk) } }
        /** Is [i] an anime? Also for a title of the history that is not one of the lists (another language version). */
        fun has(i: Item): Boolean = i.kind != Kind.LIVE && (i.mk in keys ||
            isAnime(MetaRepo.cached(i), idOf(i).let { it > 0 && it in if (i.kind == Kind.SERIES) seriesList else movieList }))
    }

    private class AnimeEntry(val data: Any, val key: Key, val indexReady: Boolean, val anime: Anime)
    @Volatile private var lastAnime: AnimeEntry? = null

    fun cachedAnime(data: Any, fetch: Int, noAdult: Boolean): Anime? =
        lastAnime?.takeIf { it.data === data && it.key == key(fetch, noAdult) && it.indexReady == MetaRepo.indexReady }?.anime

    /** Null while the Anime hub is off. The arguments are those of [get]. */
    suspend fun anime(ctx: Context, data: Any, movies: List<Item>, series: List<Item>, noAdult: Boolean, fetch: Int = SmartCatFetch.version): Anime? {
        cachedAnime(data, fetch, noAdult)?.let { return it }
        val k = key(fetch, noAdult)
        val indexReady = MetaRepo.indexReady
        val s = SmartCatSettings.settings(ctx)
        if (!s.animeHub(MetaRepo.enabled())) return null
        val built = withContext(BgWork.io) {
            runCatching { buildAnime(ctx, s, movies, series, noAdult) }.onFailure { Diag.note("Anime hub: matching failed (${it.javaClass.simpleName})") }.getOrNull()
        }
        // A failure shows an empty page instead of a skeleton for ever; it is not kept, so the next visit tries again
        return built?.also { lastAnime = AnimeEntry(data, k, indexReady, it) }
            ?: Anime(emptyList(), emptyList(), emptyMap(), emptyMap(), emptySet(), emptySet())
    }

    private fun buildAnime(ctx: Context, s: SmartCatPrefsLogic.Settings, movies: List<Item>, series: List<Item>, noAdult: Boolean): Anime {
        val t0 = SpeedLog.now()
        val store = SmartCatStore.get(ctx)
        val cat = if (PlaylistStore.dbKey != null) PlaylistStore.catalogNow() else null
        val known = if (cat != null) MetaRepo.knownKeys() else emptySet()
        val colls = CollectionRules.ANIME.filter { s.collOn(it.key) }

        fun of(kind: Kind, memory: List<Item>): Triple<List<Item>, Map<String, List<Item>>, Set<Int>> {
            val isTv = kind == Kind.SERIES
            val list = store.ids(CollectionRules.ANIME_LIST, isTv).toHashSet()
            val titles = if (cat == null) memory else {
                val mks = HashSet<String>(cat.mksByTmdb(list, kind))
                val prefix = kind.name + "|"
                for (k in known) if (k.startsWith(prefix)) MetaRepo.cachedKey(k)?.let { if (isAnime(it, it.tmdbId in list)) mks.add(k) }
                fromDb(cat, mks, kind, noAdult)
            }
            val anime = ArrayList<Item>()
            val metas = ArrayList<Pair<Int, Meta>>()
            val byTmdb = HashMap<Int, ArrayList<Item>>()
            for (i in titles) {
                val id = idOf(i)
                val m = MetaRepo.cached(i)
                if (!isAnime(m, id > 0 && id in list)) continue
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
        return Anime(m.first, t.first, m.second, t.second, m.third, t.third)
    }

    /** Named rows of today: another part of the collections every day, all of them when there are at most [n]. */
    fun today(lists: Map<String, List<Item>>, n: Int, now: Long = System.currentTimeMillis()): List<Pair<String, List<Item>>> {
        val day = (now + java.util.TimeZone.getDefault().getOffset(now)) / 86_400_000L
        return SmartCatLogic.dailyRows(lists.keys.toList(), day, n).map { SmartCatTexts.name(it) to lists.getValue(it) }
    }
}
