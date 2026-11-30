package com.ipvio.stream

import android.content.Context
import android.os.SystemClock
import android.util.LruCache
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Filmweb ratings for a visible title ([FilmwebLogic]). Only one title is looked up at a time. Successful ratings
 * are saved. Missing results are retried on a later visit after a short cooldown.
 */
object Filmweb {
    private const val PREFS = "ipvio_filmweb"
    /** Pause between two titles, so the site is not asked in bursts. */
    private const val GAP_MS = 700L
    private const val RETRY_MS = 60_000L

    private val lock = Mutex()
    private val retryAfter = LruCache<String, Long>(128)
    @Volatile private var last = 0L
    @Volatile private var mem: MutableMap<String, String>? = null

    /** Changes with every new answer, so the open page shows it. */
    var version by mutableIntStateOf(0)
        private set

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun load(c: Context): MutableMap<String, String> = mem ?: synchronized(this) {
        mem ?: java.util.concurrent.ConcurrentHashMap<String, String>().also { m ->
            prefs(c).all.forEach { (k, v) -> if (v is String) m[k] = v }
            mem = m
        }
    }

    /** Known rating of this title, or null (not asked yet, or nothing found). */
    fun cached(c: Context, item: Item, year: Int?): Double? =
        FilmwebLogic.cacheKey(item.kind, item.title, year)?.let { load(c)[it]?.toDoubleOrNull() }

    /**
     * Fetches the rating of one title. Does nothing when the setting is off, the title has a cached rating or
     * it is a live channel.
     */
    suspend fun fetch(c: Context, item: Item, year: Int?) {
        if (!General.filmwebRatings || item.kind == Kind.LIVE || DemoMode.active) return
        val k = FilmwebLogic.cacheKey(item.kind, item.title, year) ?: return
        val ctx = c.applicationContext
        val saved = load(ctx)
        if (saved[k]?.toDoubleOrNull() != null) return
        lock.withLock {
            val now = SystemClock.elapsedRealtime()
            if (saved[k]?.toDoubleOrNull() != null || now < (retryAfter[k] ?: 0L)) return
            val wait = GAP_MS - (now - last)
            if (wait > 0) kotlinx.coroutines.delay(wait)
            val value = FilmwebCatalog.rating(item, year)
            last = SystemClock.elapsedRealtime()
            if (value == null) {
                retryAfter.put(k, last + RETRY_MS)
                Diag.note("Filmweb: no rating for " + item.title.take(60))
                return
            }
            val v = value.toString()
            saved[k] = v
            prefs(ctx).edit().putString(k, v).apply()
            version++
        }
    }
}
