package com.ipvio.stream

import android.content.Context
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/** T-805: reads and writes the saved Kids list ([KidsSnapshotLogic]). All of it off the main thread. */
internal object KidsSnapshot {
    class Lists(val movies: List<Item>, val series: List<Item>, val live: List<Item>)

    @Volatile private var written = 0L

    private fun file(c: Context, url: String, profile: Int) =
        File(c.filesDir, KidsSnapshotLogic.fileName(PlaylistStore.key(url), profile))

    /**
     * Everything that decides which titles the Kids screen may show: age, the "unrated" switch, the consent, the picked
     * channels, titles taken out or added by hand, private categories, and the shown playlists with their language and
     * content choice.
     */
    fun header(c: Context, profile: Int): Set<String> {
        val url = PlaylistStore.savedUrl(c).orEmpty()
        val sources = (listOf(url) + PlaylistStore.extraUrls(c)).map {
            listOf(PlaylistStore.key(it), PlaylistMode.withMode(c, it, LangFilter.hidden, AppSettings.mergeSeasons))
        }
        return KidsSnapshotLogic.header(
            listOf(
                profile, Kids.age(c, profile), Kids.unrated(c, profile), Kids.ratingsAllowed(c, profile), Kids.liveIds(c, profile),
                SmartCatSettings.marks(c), SmartCatFetch.country(), PrivateCats.keys, PrivateCats.parental, sources
            )
        )
    }

    /** The saved list, null without one or when it was made with other settings. A damaged file is deleted. */
    fun read(c: Context, profile: Int, header: Set<String>): Lists? {
        val url = PlaylistStore.savedUrl(c) ?: return null
        val f = file(c, url, profile)
        if (!f.exists()) return null
        return try {
            val t0 = SpeedLog.now()
            val r = BufferedInputStream(FileInputStream(f), 1 shl 16).use { PlaylistCacheIO.read(it, url, emptySet()) }
            if (r == null || r.hidden != header) return null
            // The filters that do not depend on the loaded list are applied again
            val items = r.items.filterNot { ParentalLogic.isAdult(it) || PrivateCats.isPrivate(it) }
            SpeedLog.since("S7", "kids list read", t0, items.size)
            Lists(items.filter { it.kind == Kind.MOVIE }, items.filter { it.kind == Kind.SERIES }, items.filter { it.kind == Kind.LIVE })
        } catch (e: Throwable) {
            runCatching { f.delete() }
            null
        }
    }

    /**
     * Saves [lists], made with [header]. An empty list deletes the file: what was allowed before must not come back at the
     * next start.
     */
    fun write(c: Context, profile: Int, header: Set<String>, lists: Lists) {
        val url = PlaylistStore.savedUrl(c) ?: return
        if (profile != Profiles.active) return
        val f = file(c, url, profile)
        try {
            val all = lists.movies.take(KidsSnapshotLogic.MAX_ITEMS) + lists.series.take(KidsSnapshotLogic.MAX_ITEMS) +
                lists.live.take(KidsSnapshotLogic.MAX_ITEMS)
            if (all.isEmpty()) {
                written = 0L
                f.delete()
                return
            }
            val sig = HomeSnapshotLogic.sig(all.map { it.id + "\n" + it.url }, header)
            if (sig == written && f.exists()) return
            val t = File(f.path + ".tmp")
            BufferedOutputStream(FileOutputStream(t), 1 shl 16).use { PlaylistCacheIO.write(it, url, all, emptyList(), emptyMap(), hidden = header) }
            if (!StoredFileLogic.replace(t, f, sync = false)) return
            written = sig
        } catch (e: Exception) {
            Diag.note("Kids list not saved: " + e.javaClass.simpleName)
        }
    }
}
