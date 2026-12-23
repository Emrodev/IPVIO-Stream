package android.os

import java.lang.management.ManagementFactory
import java.util.Locale

interface Parcelable

class Bundle(private val map: MutableMap<String, Any?> = LinkedHashMap()) {
    fun get(k: String): Any? = map[k]
    fun getString(k: String): String? = map[k] as? String
    fun getInt(k: String, d: Int = 0): Int = map[k] as? Int ?: d
    fun containsKey(k: String): Boolean = map.containsKey(k)
    fun keySet(): Set<String> = map.keys
}

object Build {
    /** Shown in Diagnostics, in the crash text and as the name of this device in backups. */
    @JvmField val MANUFACTURER: String = System.getProperty("os.name") ?: "Windows"
    @JvmField val MODEL: String = System.getenv("COMPUTERNAME")?.ifBlank { null } ?: "PC"

    object VERSION {
        /** The API level the app targets: the shared code then takes its newest paths. */
        const val SDK_INT = 36
        @JvmField val RELEASE: String = System.getProperty("os.version") ?: "?"
    }

    object VERSION_CODES {
        const val M = 23
        const val N = 24
        const val O = 26
        const val P = 28
        const val Q = 29
        const val R = 30
        const val S = 31
        const val TIRAMISU = 33
    }
}

/** Time since a point before the start of the app, monotonic. The offset keeps early values far from 0, which code uses for "never". */
object SystemClock {
    private const val OFFSET_MS = 3_600_000L
    private val base = System.nanoTime()
    internal fun atStart(): Long = OFFSET_MS - ManagementFactory.getRuntimeMXBean().uptime + (System.nanoTime() - base) / 1_000_000

    @JvmStatic fun elapsedRealtime(): Long = OFFSET_MS + (System.nanoTime() - base) / 1_000_000
    @JvmStatic fun uptimeMillis(): Long = elapsedRealtime()
    @JvmStatic fun currentThreadTimeMillis(): Long = ManagementFactory.getThreadMXBean().let { if (it.isCurrentThreadCpuTimeSupported) it.currentThreadCpuTime / 1_000_000 else 0L }
}

object Process {
    const val THREAD_PRIORITY_DEFAULT = 0
    const val THREAD_PRIORITY_BACKGROUND = 10
    const val THREAD_PRIORITY_LOWEST = 19

    private val started by lazy { SystemClock.atStart() }
    fun getStartUptimeMillis(): Long = started
    fun getStartElapsedRealtime(): Long = started
    fun getElapsedCpuTime(): Long = ProcessHandle.current().info().totalCpuDuration().map { it.toMillis() }.orElse(0L)
    fun myPid(): Int = ProcessHandle.current().pid().toInt()
    @Suppress("DEPRECATION")
    fun myTid(): Int = Thread.currentThread().id.toInt()

    /** Android's nice value of a thread, kept here because Java only has its own steps from 1 to 10. */
    private val nice = ThreadLocal.withInitial { THREAD_PRIORITY_DEFAULT }

    @Suppress("UNUSED_PARAMETER")
    fun getThreadPriority(tid: Int): Int = nice.get()

    fun setThreadPriority(p: Int) {
        nice.set(p)
        Thread.currentThread().priority = javaPriority(p)
    }

    internal fun javaPriority(nice: Int): Int = when {
        nice >= 15 -> 1
        nice >= 10 -> 2
        nice > 0 -> 4
        nice == 0 -> Thread.NORM_PRIORITY
        else -> 7
    }

    /** Only for the own process: ends the app without questions. */
    fun killProcess(pid: Int) { if (pid == myPid()) Runtime.getRuntime().halt(0) }
}

class LocaleList private constructor(private val l: List<Locale>) {
    operator fun get(i: Int): Locale = l[i]
    fun size(): Int = l.size
    fun isEmpty(): Boolean = l.isEmpty()
    companion object { @JvmStatic fun getDefault(): LocaleList = LocaleList(listOf(Locale.getDefault())) }
}

object Debug {
    /** [totalPss] in KB, as on Android: memory the process holds. */
    class MemoryInfo { var totalPss: Int = 0 }
    fun getMemoryInfo(m: MemoryInfo) {
        val b = ManagementFactory.getMemoryMXBean()
        m.totalPss = ((b.heapMemoryUsage.committed + b.nonHeapMemoryUsage.committed) shr 10).toInt()
    }
    fun getNativeHeapAllocatedSize(): Long = ManagementFactory.getMemoryMXBean().nonHeapMemoryUsage.used

    fun getRuntimeStat(name: String): String? {
        val gc = ManagementFactory.getGarbageCollectorMXBeans()
        return when (name) {
            "art.gc.gc-count" -> gc.sumOf { it.collectionCount.coerceAtLeast(0) }.toString()
            "art.gc.gc-time" -> gc.sumOf { it.collectionTime.coerceAtLeast(0) }.toString()
            else -> null
        }
    }
}

/** Marks for Android's system trace; Windows has no such recorder, so they do nothing. */
object Trace {
    @Suppress("UNUSED_PARAMETER") fun beginSection(name: String) = Unit
    fun endSection() = Unit
}
