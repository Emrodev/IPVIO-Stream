package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.Request

/**
 * Filmweb ratings for the detail page ([FilmwebLogic]). One title at a time, only when its page is open; every answer
 * is kept on the device, also "nothing found", so a title is asked for once.
 */
object Filmweb {
    private const val PREFS = "ipvio_filmweb"
    private const val NONE = "-"
    /** Pause between two titles, so the site is not asked in bursts. */
    private const val GAP_MS = 700L

    private val lock = Mutex()
    @Volatile private var last = 0L
    @Volatile private var mem: MutableMap<String, String>? = null

    /** Changes with every new answer, so the open page shows it. */
    var version by mutableIntStateOf(0)
        private set

    private fun httpGet(url: String): String? = try {
        val req = Request.Builder().url(url).header("Accept", "application/json").header("Accept-Language", "pl-PL,pl;q=0.9").build()
        Net.base.newCall(req).execute().use { r -> if (r.isSuccessful) r.body?.string() else null }
    } catch (e: Exception) {
        null
    }

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun load(c: Context): MutableMap<String, String> = mem ?: synchronized(this) {
        mem ?: java.util.concurrent.ConcurrentHashMap<String, String>().also { m ->
            prefs(c).all.forEach { (k, v) -> if (v is String) m[k] = v }
            mem = m
        }
    }

    private fun key(item: Item, year: Int?) = MatchLogic.norm(MatchLogic.searchTitle(item.title)) + "|" + (year ?: 0)

    /** Known rating of this title, or null (not asked yet, or nothing found). */
    fun cached(c: Context, item: Item, year: Int?): Double? =
        load(c)[key(item, year)]?.takeIf { it != NONE }?.toDoubleOrNull()

    /** True when this title has been asked for already (then no second request). */
    fun known(c: Context, item: Item, year: Int?): Boolean = key(item, year) in load(c)

    /**
     * Fetches the rating of one title. Does nothing when the setting is off, the title has been asked for already or
     * it is a live channel.
     */
    suspend fun fetch(c: Context, item: Item, year: Int?) {
        if (!General.filmwebRatings || item.kind == Kind.LIVE || DemoMode.active) return
        val ctx = c.applicationContext
        val k = key(item, year)
        if (k in load(ctx) || k.startsWith("|")) return
        lock.withLock {
            if (k in load(ctx)) return
            val wait = GAP_MS - (System.currentTimeMillis() - last)
            if (wait > 0) kotlinx.coroutines.delay(wait)
            val tv = item.kind == Kind.SERIES
            val value = withContext(Dispatchers.IO) {
                val hits = FilmwebLogic.hits(httpGet(FilmwebLogic.searchUrl(MatchLogic.searchTitle(item.title))))
                val hit = FilmwebLogic.pick(hits, item.title, year, tv)
                if (hit == null) null else FilmwebLogic.rating(httpGet(FilmwebLogic.ratingUrl(hit.id, FilmwebLogic.isTv(hit.type))))
            }
            last = System.currentTimeMillis()
            val v = value?.toString() ?: NONE
            load(ctx)[k] = v
            prefs(ctx).edit().putString(k, v).apply()
            if (value == null) Diag.note("Filmweb: no rating for " + item.title.take(60))
            version++
        }
    }
}
