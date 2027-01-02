package com.ipvio.stream

/**
 * T-285c: the home snapshot. A small file next to the stored list (`pl_<key>.home`, per profile) holds the entries the home
 * page showed last time: the big picture's candidates, the rows, the live channels of the live rows and the titles of the
 * personal rows. At a cold start it is read before the stored list, so the home page shows its rows at the first frame; the
 * full list replaces it a moment later. The home page (tab 0), Movies, Series and Live TV (T-750d) use it, and only until
 * the start-up load returned. Movies and Series show the rows it holds, the category rows follow with the full list. Live TV
 * shows none of its rows: over the snapshot it reads its channels from the database.
 * Pure logic, no Android imports.
 */
object HomeSnapshotLogic {
    /** Most entries the snapshot holds (rows, hero and personal rows together stay far below this). */
    const val MAX_ITEMS = 1500

    /** Entries of the personal rows (history, My list, favorites) taken into the snapshot. */
    const val PERSONAL_ROW = 60

    /** Live channels taken into the snapshot (the live rows show at most 40). */
    const val LIVE_ROW = 40

    /** The snapshot is written this long after the home rows changed (the rows settle first: Top lists, database lists). */
    const val WRITE_DELAY_MS = 5_000L

    /** T-750d: the newest titles of an area the big picture of Movies and Series chooses from; the snapshot holds them too. */
    const val AREA_HERO_ROW = 30

    /** T-285g: the rows built from the snapshot wait at most this long for the stored cover index (then they are shown without it). */
    const val INDEX_WAIT_MS = 300L

    /** T-750c: the longest Home keeps the snapshot while the further shown playlists are read from their stored copies. */
    const val HOLD_MS = 10_000L

    /** T-750c: the pseudo code ("~", as for the content mode) in the header's "hidden" field that marks several shown playlists. */
    const val COMBINATION = "~with:"

    /** T-750c: one shown playlist: the key of its address and the codes it is read with (languages and content choice). */
    class Source(val key: Int, val hidden: Set<String>)

    /**
     * T-750c: the "hidden" field of the file header. One playlist: its codes, as before. Several ([sources], the active one
     * first): the active one's codes plus one mark of exactly this combination, its order and every playlist's codes. A start
     * with another combination, or with one playlist, finds another field and does not use the file; so does an older app.
     */
    fun headerHidden(sources: List<Source>): Set<String> {
        val first = sources.firstOrNull()?.hidden.orEmpty()
        if (sources.size <= 1) return first
        var h = -3750763034362895579L   // FNV-1a, 64 bit
        for (s in sources) for (ch in s.key.toString() + ":" + s.hidden.sorted().joinToString(",") + ";") h = (h xor ch.code.toLong()) * 1099511628211L
        return first + (COMBINATION + java.lang.Long.toHexString(h))
    }

    /**
     * T-750c: the codes the entries are filtered with while the file is read. None with several playlists: each entry was
     * stored already filtered by its own playlist's choice, and the active one's choice must not remove the others' titles.
     */
    fun readFilter(sources: List<Source>): Set<String> = if (sources.size <= 1) sources.firstOrNull()?.hidden.orEmpty() else emptySet()

    /** T-750c: Home waits for the further playlists only when there are some and each has a stored copy. */
    fun holdWanted(storedCopies: List<Boolean>): Boolean = storedCopies.isNotEmpty() && storedCopies.all { it }

    /** File name of the snapshot: profile 0 keeps the plain name, other profiles get the suffix `_p<id>` (as [Profiles]). */
    fun fileName(key: Int, profile: Int): String = "pl_" + key + (if (profile == 0) "" else "_p$profile") + ".home"

    /**
     * True for any snapshot file (T-805: the saved Kids lists too), of every playlist and profile (and what a stopped write left). T-750c: all of them go when a
     * playlist is deleted, a snapshot of several playlists holds titles and addresses of each.
     */
    fun isSnapshotFile(name: String): Boolean = Regex("pl_-?\\d+(_p\\d+)?\\.(home|kids)(\\.tmp)?").matches(name)

    /**
     * True for a snapshot file of profile [profile] (any playlist). A deleted profile's id is given to the next new profile,
     * so its files must go with it: otherwise the new profile shows the old one's personal rows at its first start.
     * Never true for the main profile (0), which cannot be deleted.
     */
    fun isProfileFile(name: String, profile: Int): Boolean =
        profile > 0 && Regex("pl_-?\\d+_p" + profile + "\\.(home|kids)(\\.tmp)?").matches(name)

    /**
     * The entries to store: every [picked] entry once (first [max] ids). Entries that are not in [all] (rows read from the
     * database in the database mode) come first, the others keep the order of [all]: the rows of the home page are built
     * again from this list, and "newest" and the big picture read from its end.
     */
    fun <T> subset(all: List<T>, picked: List<T>, id: (T) -> String, max: Int = MAX_ITEMS): List<T> {
        val want = LinkedHashMap<String, T>()
        for (p in picked) {
            if (want.size >= max) break
            want.putIfAbsent(id(p), p)
        }
        val inList = HashSet<String>()
        val tail = ArrayList<T>(want.size)
        for (a in all) {
            val k = id(a)
            if (k in want && inList.add(k)) tail.add(a)
        }
        val out = ArrayList<T>(want.size)
        for ((k, v) in want) if (k !in inList) out.add(v)
        out.addAll(tail)
        return out
    }

    /** Signature of the stored ids and of the header's "hidden" field (T-750c): the file is written again only when it changes. */
    fun sig(ids: List<String>, header: Set<String> = emptySet()): Long {
        var s = ids.size.toLong()
        for (i in ids) s = s * 31 + i.hashCode()
        for (c in header.sorted()) s = s * 31 + c.hashCode()
        return s
    }

    /** T-750d: Movies (tab 1) and Series (tab 2). */
    fun isAreaTab(tab: Int): Boolean = tab == 1 || tab == 2

    /**
     * The page works over the snapshot: on the home tab, on Movies, Series and Live TV (T-750d), while the start-up load of the saved playlist is
     * pending and the list is not there yet, and not while a heavy load (loading screen), a language or content question, or an
     * error has to be shown instead. T-750d: on Live TV not while the stored list is parsed again ([reparsing]): there are no
     * early channels then, so the loading screen with its progress stays. Movies and Series do not use it while a playlist is
     * chosen for them ([areaFiltered]): the snapshot is not filtered by playlist.
     */
    fun use(
        tab: Int, listEmpty: Boolean, startupPending: Boolean, hasSnap: Boolean, heavyLoading: Boolean, asking: Boolean, hasError: Boolean,
        reparsing: Boolean = false, areaFiltered: Boolean = false
    ): Boolean =
        (tab == 0 || tab == LIVE_TAB || (isAreaTab(tab) && !areaFiltered)) && listEmpty && startupPending && hasSnap &&
            (!heavyLoading || (reparsing && tab != LIVE_TAB)) && !asking && !hasError

    /**
     * The snapshot is written only without a sublist and without a playlist selection of the area: the start reads it for
     * exactly that case. T-750c: also with several playlists shown (before, one only); [PlaylistStore] writes it only when the
     * list holds every one of them.
     */
    fun writeAllowed(sublist: Boolean, areaFiltered: Boolean): Boolean = !sublist && !areaFiltered

    /**
     * T-338: the snapshot is kept up to date whatever tab is open: the start after a playlist load must not depend on the home
     * page having been visited. Written once the full list is shown ([partial] false, list not empty) and only for the case
     * [writeAllowed] names. The tab is not a condition any more (before, tab 0 only).
     */
    fun writeWanted(listEmpty: Boolean, partial: Boolean, sublist: Boolean, areaFiltered: Boolean): Boolean =
        !listEmpty && !partial && writeAllowed(sublist, areaFiltered)

    /**
     * T-338: the candidates of the big picture on the home page (tab 0): trending titles, then the newest movies and series.
     * One function for the page and for the snapshot, so a snapshot written on another tab holds the same entries the home page
     * would show. [trend], [rowMovies] and [rowSeries] are the lists as the home page has them. T-734: another choice and order
     * every [day] ([HeroPickLogic]); before, always the first trending titles of the playlist.
     */
    fun <T> heroCandidates(trend: List<T>, rowMovies: List<T>, rowSeries: List<T>, day: Long, id: (T) -> String): List<T> =
        HeroPickLogic.candidates(trend, rowMovies.takeLast(25) + rowSeries.takeLast(15), day, id)

    /**
     * The skeleton shows while the home rows are built ([StartupLogic.homeComputing]) and on the other tabs while the rows on
     * screen still come from the snapshot (they hold only part of the playlist). T-750d: not on Movies or Series when the
     * snapshot holds titles of that page ([areaRows]), and not on Live TV once its channels are read ([liveEarly]).
     */
    fun computing(listEmpty: Boolean, rowsEmpty: Boolean, partial: Boolean, tab: Int, liveEarly: Boolean = false, areaRows: Boolean = false): Boolean =
        StartupLogic.homeComputing(listEmpty, rowsEmpty) ||
            (partial && tab != 0 && !(tab == LIVE_TAB && liveEarly) && !(isAreaTab(tab) && areaRows))

    /** The Live TV tab of the menu (T-289). */
    const val LIVE_TAB = 3

    /**
     * T-289: Live TV reads its channels from the playlist database (the same list the start would read) while only the home
     * snapshot is there: only on the Live TV tab, only over the snapshot, only when the database is readable.
     */
    fun liveEarlyWanted(partial: Boolean, tab: Int, dbReady: Boolean): Boolean = partial && tab == LIVE_TAB && dbReady

    /**
     * T-750d: how long Live TV keeps the channels it read early: while the tab is open and only the snapshot is there, and after
     * that while the full list holds the same channels ([same]). So genre rows, bundled channels and the cursor do not change
     * when the list arrives. Leaving the tab lets them go.
     */
    fun keepEarlyLive(tab: Int, partial: Boolean, same: Boolean): Boolean = tab == LIVE_TAB && (partial || same)

    /**
     * T-750a: why the rows of a start came from the snapshot or not. [text] goes into the log as it is: no names, no addresses.
     * The read at the start reports [USED] when the snapshot is ready to be shown.
     */
    enum class StartReason(val text: String) {
        USED("used"),
        PROFILE_QUESTION("profile question"),
        SIMPLE_MODE("simple mode"),
        SUBLIST("sublist"),
        OTHER_CHOICE("other playlists, language or content choice"),
        NO_SNAPSHOT("no snapshot yet"),
        NOT_READABLE("not readable"),
        NO_STORED_LIST("no usable stored list"),
        OTHER_START_PAGE("other start page"),
        NOT_READ("not read"),
        NOT_SHOWN("read but not shown")
    }

    /**
     * T-750a: the one reason of a start. [shown]: rows built from the snapshot were on screen. [read]: what the read at the start
     * found, null when nothing was read. [asked]: "Who's watching?" or the PIN question came first. [simple]: simple mode, which
     * has its own home screen. [startTab]: the page the app opened (0 = Home, 1 to 3 = Movies, Series, Live TV).
     */
    fun startReason(shown: Boolean, read: StartReason?, asked: Boolean, simple: Boolean, startTab: Int): StartReason = when {
        shown -> StartReason.USED
        read == null && asked -> StartReason.PROFILE_QUESTION
        simple -> StartReason.SIMPLE_MODE
        read == null -> StartReason.NOT_READ
        read != StartReason.USED -> read
        startTab !in 0..LIVE_TAB -> StartReason.OTHER_START_PAGE   // T-750d: Home, Movies, Series and Live TV use it
        else -> StartReason.NOT_SHOWN
    }

    /** T-750a: the line of a start in Settings > Diagnostics > Log. */
    fun startLine(reason: StartReason): String =
        if (reason == StartReason.USED) "Start: home snapshot used" else "Start: home snapshot not used: " + reason.text

    /** What the user chose on a snapshot row: it runs once the full list is there (by id; nothing when the title is gone). */
    enum class Action { OPEN, PLAY, RESUME }

    class Pending(val action: Action, val id: String)

    /** T-287: where a click on a snapshot row goes. */
    enum class Route {
        /** The full list is there: open as before. */
        NOW,
        /** Only the snapshot is there and the playlist database is readable: look the title up by id in the database. */
        DATABASE,
        /** Only the snapshot is there and no database: keep the click until the full list is there (T-285c). */
        HOLD
    }

    /** T-287: the route of a click ([partial] = the rows on screen come from the snapshot, [dbReady] = the database can be read). */
    fun route(partial: Boolean, dbReady: Boolean): Route = when {
        !partial -> Route.NOW
        dbReady -> Route.DATABASE
        else -> Route.HOLD
    }

    /** T-287: what happens after the database lookup of a held click. */
    enum class Outcome {
        /** The title was found (parental control, private categories and language choice already applied): open it. */
        OPEN,
        /** Not found, not shown, or the lookup failed: the click stays held for the full list (or ends with nothing there). */
        HOLD
    }

    fun afterLookup(found: Boolean): Outcome = if (found) Outcome.OPEN else Outcome.HOLD

    /**
     * T-287: "Show all" and the other lists open on a snapshot page only when their titles come from the database: the request
     * names a database list ([pagedFromDb]) and the database is readable. A list built from the snapshot rows would show only
     * those rows, so it stays closed until the full list is there.
     */
    fun browseAllowed(partial: Boolean, dbReady: Boolean, pagedFromDb: Boolean): Boolean = !partial || (dbReady && pagedFromDb)

    /** T-287: the categories page lists the categories of the database; with only the snapshot it needs the database. */
    fun categoriesAllowed(partial: Boolean, dbReady: Boolean): Boolean = !partial || dbReady
}
