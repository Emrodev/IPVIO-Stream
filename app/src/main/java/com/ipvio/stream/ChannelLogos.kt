package com.ipvio.stream

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.Request
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * T-703 (#619): own channel logos and, when switched on (off by default), logos of the open collection iptv-org/database.
 * Only then anything is loaded from it. Stored in "ipvio_logos"; the list of the collection is a cache file.
 */
object ChannelLogos {
    private const val PREFS = "ipvio_logos"
    private const val FILE = "channel_logos.txt"
    private const val API = "https://iptv-org.github.io/api/"
    private const val MAX_AGE_MS = 7 * 86_400_000L

    var mode by mutableIntStateOf(LogoLogic.OFF)
        private set
    @Volatile private var own: Map<String, String> = emptyMap()
    /** The channel whose own logo is being asked for; null = no dialog. */
    var asking by mutableStateOf<List<Item>?>(null)

    @Volatile private var index: LogoLogic.Index? = null
    private class Found(val url: String?)
    private val memo = ConcurrentHashMap<String, Found>()
    private val scope = CoroutineScope(SupervisorJob() + BgWork.io + BgWork.guard)
    @Volatile private var loading = false
    private var inited = false

    @Synchronized fun init(c: Context) {
        if (inited) return
        inited = true
        val p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        mode = p.getInt("mode", LogoLogic.OFF).coerceIn(LogoLogic.OFF, LogoLogic.ALL)
        own = LogoLogic.decodeOwn(p.getString("own", ""))
        if (mode != LogoLogic.OFF) load(c.applicationContext)
    }

    fun setMode(c: Context, v: Int) {
        init(c)
        mode = v
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("mode", v).apply()
        if (v != LogoLogic.OFF) load(c.applicationContext)
        Xmltv.guideChanged()
    }

    fun ownFor(item: Item): String? = own[item.id]

    /** Sets (or with a blank address removes) the own logo of [items], a channel and its quality variants. */
    fun setOwn(c: Context, items: List<Item>, url: String) {
        init(c)
        val next = HashMap(own)
        for (i in items) if (url.isBlank()) next.remove(i.id) else next[i.id] = url
        own = next
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("own", LogoLogic.encodeOwn(next)).apply()
        Xmltv.guideChanged()
    }

    /** The logo of the Live TV channel [item]; [current] is the playlist's or the guide's. Cheap, safe in composition. */
    fun apply(item: Item, current: String?): String? = LogoLogic.pick(mode, own[item.id], current) {
        val i = index ?: return@pick null
        memo.getOrPut(item.id) { Found(i.find(item.tvgId, item.title)) }.url
    }

    /** Reads the stored list, then loads a new one when it is missing or a week old. */
    private fun load(c: Context) {
        if (loading) return
        loading = true
        scope.launch {
            try {
                val file = File(c.cacheDir, FILE)
                if (index == null && file.exists()) use(file)
                if (!file.exists() || System.currentTimeMillis() - file.lastModified() > MAX_AGE_MS) {
                    if (download(file)) use(file)
                }
            } catch (e: Exception) {
                Diag.note("Logos: not loaded (${e.javaClass.simpleName})")
            } catch (e: OutOfMemoryError) {
                Diag.note("Logos: not loaded (memory)")
            } finally {
                loading = false
            }
        }
    }

    private fun use(file: File) {
        val entries = file.bufferedReader().useLines { lines -> lines.mapNotNull { LogoLogic.decodeIndex(it) }.toList() }
        index = LogoLogic.Index(entries)
        memo.clear()
        Xmltv.guideChanged()
    }

    private fun <T> fetch(name: String, read: (JsonReader) -> T): T =
        Net.base.newCall(Request.Builder().url(API + name).build()).execute().use { r ->
            if (!r.isSuccessful) throw java.io.IOException("HTTP ${r.code}")
            JsonReader(r.body!!.charStream()).use(read)
        }

    /** The next object as name → value; lists become their string members, everything else is skipped. */
    private fun flat(j: JsonReader): Map<String, Any> {
        val out = HashMap<String, Any>()
        j.beginObject()
        while (j.hasNext()) {
            val n = j.nextName()
            when (j.peek()) {
                JsonToken.STRING, JsonToken.NUMBER -> out[n] = j.nextString()
                JsonToken.BOOLEAN -> out[n] = j.nextBoolean()
                JsonToken.BEGIN_ARRAY -> {
                    val l = ArrayList<String>()
                    j.beginArray()
                    while (j.hasNext()) if (j.peek() == JsonToken.STRING) l.add(j.nextString()) else j.skipValue()
                    j.endArray()
                    out[n] = l
                }
                else -> j.skipValue()
            }
        }
        j.endObject()
        return out
    }

    private fun download(file: File): Boolean {
        val logos = fetch("logos.json") { j ->
            val m = HashMap<String, LogoLogic.Logo>()
            j.beginArray()
            while (j.hasNext()) {
                val o = flat(j)
                val id = o["channel"] as? String ?: continue
                val url = o["url"] as? String ?: continue
                // a logo of one regional feed counts only when the channel has no general one
                val logo = LogoLogic.Logo(url, o["in_use"] != false && o["feed"] == null, o["format"] as? String ?: "",
                    (o["width"] as? String)?.toDoubleOrNull()?.toInt() ?: 0)
                LogoLogic.choose(listOfNotNull(m[id], logo))?.let { m[id] = it }
            }
            j.endArray()
            m
        }
        if (logos.isEmpty()) return false
        val tmp = File(file.path + ".tmp")
        var n = 0
        fetch("channels.json") { j ->
            tmp.bufferedWriter().use { w ->
                j.beginArray()
                while (j.hasNext()) {
                    val o = flat(j)
                    val id = o["id"] as? String ?: continue
                    val logo = logos[id] ?: continue
                    val names = listOfNotNull(o["name"] as? String) + (o["alt_names"] as? List<*>).orEmpty().filterIsInstance<String>()
                    val country = (o["country"] as? String).orEmpty().lowercase().let { if (it == "uk") "gb" else it }
                    w.write(LogoLogic.encodeIndex(LogoLogic.Entry(id, country, logo.url, names)))
                    w.write("\n")
                    n++
                }
                j.endArray()
            }
        }
        if (n == 0) { tmp.delete(); return false }
        if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
        return true
    }
}
