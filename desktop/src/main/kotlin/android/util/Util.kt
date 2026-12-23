package android.util

import com.ipvio.stream.desktop.platform.AppLog

object Log {
    const val DEBUG = 3
    @JvmStatic fun d(tag: String, m: String): Int = AppLog.line('D', tag, m)
    @JvmStatic fun i(tag: String, m: String): Int = AppLog.line('I', tag, m)
    @JvmStatic fun w(tag: String, m: String): Int = AppLog.line('W', tag, m)
    @JvmStatic fun w(tag: String, m: String, t: Throwable?): Int = AppLog.line('W', tag, m + (t?.let { " " + it.javaClass.simpleName } ?: ""))
    @JvmStatic fun e(tag: String, m: String): Int = AppLog.line('E', tag, m)
    @JvmStatic fun e(tag: String, m: String, t: Throwable?): Int = AppLog.line('E', tag, m + (t?.let { " " + it.javaClass.simpleName } ?: ""))
}

object Base64 {
    const val DEFAULT = 0
    const val NO_PADDING = 1
    const val NO_WRAP = 2
    const val URL_SAFE = 8

    /** Accepts line breaks, missing padding and, with [URL_SAFE], the other alphabet. Throws IllegalArgumentException for bad text, as on Android. */
    @JvmStatic fun decode(s: String, flags: Int): ByteArray {
        val clean = s.filterNot { it == '\n' || it == '\r' || it == ' ' || it == '\t' }.trimEnd('=')
        return (if (flags and URL_SAFE != 0) java.util.Base64.getUrlDecoder() else java.util.Base64.getDecoder()).decode(clean)
    }

    @JvmStatic fun encodeToString(b: ByteArray, flags: Int): String {
        var e = if (flags and URL_SAFE != 0) java.util.Base64.getUrlEncoder() else java.util.Base64.getEncoder()
        if (flags and NO_PADDING != 0) e = e.withoutPadding()
        val s = e.encodeToString(b)
        return if (flags and NO_WRAP != 0) s else s.chunked(76).joinToString("") { it + "\n" }
    }
}

class DisplayMetrics { @JvmField var density: Float = 1f; @JvmField var widthPixels: Int = 1920; @JvmField var heightPixels: Int = 1080 }

fun interface Printer { fun println(x: String?) }

/** Same rules as Android's: the entry used longest ago goes first; [sizeOf] is 1 per entry unless overridden. */
open class LruCache<K : Any, V : Any>(private var max: Int) {
    private val map = LinkedHashMap<K, V>(16, .75f, true)
    private var used = 0
    protected open fun sizeOf(key: K, value: V): Int = 1
    @Synchronized fun get(key: K): V? = map[key]
    @Synchronized fun put(key: K, value: V): V? {
        used += sizeOf(key, value)
        val old = map.put(key, value)
        if (old != null) used -= sizeOf(key, old)
        trim(max)
        return old
    }
    @Synchronized fun remove(key: K): V? = map.remove(key)?.also { used -= sizeOf(key, it) }
    @Synchronized fun evictAll() = trim(-1)
    @Synchronized fun resize(n: Int) { max = n; trim(n) }
    @Synchronized fun maxSize(): Int = max
    @Synchronized fun size(): Int = used
    @Synchronized fun snapshot(): Map<K, V> = LinkedHashMap(map)
    private fun trim(limit: Int) {
        val it = map.entries.iterator()
        while (used > limit && it.hasNext()) { val e = it.next(); used -= sizeOf(e.key, e.value); it.remove() }
    }
}

object Xml {
    @JvmStatic fun newPullParser(): org.xmlpull.v1.XmlPullParser = com.ipvio.stream.desktop.platform.StaxPullParser()
}
