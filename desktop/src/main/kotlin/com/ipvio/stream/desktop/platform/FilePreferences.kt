package com.ipvio.stream.desktop.platform

import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.WeakHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * One settings store as a JSON file, with the behaviour of Android's `SharedPreferences`: values keep their type, `apply()`
 * is visible at once and written in the background, `commit()` waits for the file, reads never see half an edit.
 *
 * The file is written next to the old one, forced to the disk and moved over it, so a crash leaves the old or the new file.
 * A file that cannot be read is kept as `<name>.damaged` and the store starts empty; that is noted in the log.
 */
class FilePreferences(private val file: File) : SharedPreferences {
    private val lock = Any()
    private val values = LinkedHashMap<String, Any>()
    private val listeners = WeakHashMap<SharedPreferences.OnSharedPreferenceChangeListener, Boolean>()

    /** Counts the edits in memory; [written] is the one that is in the file. */
    private var generation = 0L
    private var written = 0L

    init {
        if (file.isFile) {
            try {
                values.putAll(decode(file.readText()))
            } catch (e: Exception) {
                val kept = File(file.path + ".damaged")
                runCatching { FileMoves.move(file, kept) }
                Log.w("Prefs", "Store " + file.name + " is damaged (" + e.javaClass.simpleName + "), starting empty")
            }
        }
    }

    override val all: MutableMap<String, *> get() = synchronized(lock) { LinkedHashMap(values) }
    override fun contains(key: String?): Boolean = synchronized(lock) { values.containsKey(key) }
    override fun getString(key: String?, defValue: String?): String? = synchronized(lock) { values[key] as String? } ?: defValue
    override fun getInt(key: String?, defValue: Int): Int = synchronized(lock) { values[key] as Int? } ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = synchronized(lock) { values[key] as Long? } ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = synchronized(lock) { values[key] as Float? } ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = synchronized(lock) { values[key] as Boolean? } ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValues: Set<String>?): MutableSet<String>? =
        synchronized(lock) { (values[key] as Set<String>?)?.let { LinkedHashSet(it) } } ?: defValues?.toMutableSet()

    override fun edit(): SharedPreferences.Editor = Edit()

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {
        if (listener != null) synchronized(lock) { listeners[listener] = true }
    }

    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {
        synchronized(lock) { listeners.remove(listener) }
    }

    private inner class Edit : SharedPreferences.Editor {
        private val changes = LinkedHashMap<String, Any?>()
        private var clear = false

        private fun put(key: String?, v: Any?): SharedPreferences.Editor { synchronized(changes) { changes[key.orEmpty()] = v }; return this }
        override fun putString(key: String?, value: String?) = put(key, value)
        override fun putStringSet(key: String?, values: Set<String>?) = put(key, values?.let { LinkedHashSet(it) })
        override fun putInt(key: String?, value: Int) = put(key, value)
        override fun putLong(key: String?, value: Long) = put(key, value)
        override fun putFloat(key: String?, value: Float) = put(key, value)
        override fun putBoolean(key: String?, value: Boolean) = put(key, value)
        override fun remove(key: String?) = put(key, null)
        override fun clear(): SharedPreferences.Editor { synchronized(changes) { clear = true }; return this }

        /** Applies the edit in memory (clear first, then the values, as on Android). Null when nothing changed. */
        private fun toMemory(): Long? {
            val changed = ArrayList<String>()
            val tell: List<SharedPreferences.OnSharedPreferenceChangeListener>
            val gen: Long
            synchronized(lock) {
                synchronized(changes) {
                    if (clear) { changed += values.keys.filter { it !in changes }; values.clear() }
                    for ((k, v) in changes) {
                        if (v == null) { if (values.remove(k) != null || clear) changed += k }
                        else if (values.put(k, v) != v) changed += k
                    }
                    val didClear = clear
                    changes.clear(); clear = false
                    if (changed.isEmpty() && !didClear) return if (written == generation) null else generation
                }
                gen = ++generation
                tell = listeners.keys.toList()
            }
            if (tell.isNotEmpty() && changed.isNotEmpty()) {
                val run = Runnable { for (k in changed.asReversed()) tell.forEach { it.onSharedPreferenceChanged(this@FilePreferences, k) } }
                if (Looper.myLooper() == Looper.getMainLooper()) run.run() else Handler(Looper.getMainLooper()).post(run)
            }
            return gen
        }

        override fun apply() { val g = toMemory() ?: return; writer.execute { write(g) } }

        override fun commit(): Boolean {
            val g = toMemory() ?: return true
            return writer.submit<Boolean> { write(g) }.get()
        }
    }

    /** Runs on [writer] only. Several edits in a row end in one write, because the newest state is taken. */
    private fun write(wanted: Long): Boolean {
        val gen: Long
        val copy: Map<String, Any>
        synchronized(lock) {
            if (written >= wanted) return true
            gen = generation
            copy = LinkedHashMap(values)
        }
        return try {
            val tmp = File(file.path + ".tmp")
            file.parentFile?.mkdirs()
            FileOutputStream(tmp).use { it.write(encode(copy).toByteArray(Charsets.UTF_8)); it.fd.sync() }
            FileMoves.move(tmp, file)
            synchronized(lock) { written = gen }
            true
        } catch (e: Exception) {
            Log.w("Prefs", "Store " + file.name + " was not written (" + e.javaClass.simpleName + ")")
            false
        }
    }

    companion object {
        private val writer = Executors.newSingleThreadExecutor { r -> Thread(r, "prefs-writer").apply { isDaemon = true } }

        /** Waits until every edit so far is in its file (end of the app). False when it took longer than [ms]. */
        fun flush(ms: Long = 5_000): Boolean {
            val done = CountDownLatch(1)
            writer.execute { done.countDown() }
            return done.await(ms, TimeUnit.MILLISECONDS)
        }

        /** Type letter in front of the value, because JSON alone does not tell Int, Long and Float apart. */
        internal fun encode(m: Map<String, Any>): String {
            val o = JSONObject()
            for ((k, v) in m) o.put(k, JSONArray().apply {
                when (v) {
                    is String -> put("s").put(v)
                    is Int -> put("i").put(v)
                    is Long -> put("l").put(v.toString())
                    is Float -> put("f").put(v.toRawBits())
                    is Boolean -> put("b").put(v)
                    is Set<*> -> { put("t"); put(JSONArray(v)) }
                    else -> error("type " + v.javaClass.simpleName)
                }
            })
            return o.toString()
        }

        internal fun decode(text: String): Map<String, Any> {
            val o = JSONObject(text)
            val out = LinkedHashMap<String, Any>()
            for (k in o.keys()) {
                val a = o.getJSONArray(k as String)
                out[k] = when (val t = a.getString(0)) {
                    "s" -> a.getString(1)
                    "i" -> a.getInt(1)
                    "l" -> a.getString(1).toLong()
                    "f" -> Float.fromBits(a.getInt(1))
                    "b" -> a.getBoolean(1)
                    "t" -> a.getJSONArray(1).let { s -> (0 until s.length()).mapTo(LinkedHashSet()) { s.getString(it) } }
                    else -> error("type $t")
                }
            }
            return out
        }
    }
}
