package com.ipvio.stream.proof

import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.Structure
import com.sun.jna.ptr.IntByReference
import java.io.File
import java.util.concurrent.TimeUnit

private const val MB = 1024.0 * 1024.0

/** What this process uses now, in MB. [privateMb] is the figure that grows with a leak; -1 = unknown. */
data class MemorySample(val privateMb: Double, val workingSetMb: Double, val javaHeapMb: Double, val handles: Int, val threads: Int) {
    override fun toString() =
        "private %.0f MB, working set %.0f MB, Java heap %.0f MB, handles %d, threads %d"
            .format(java.util.Locale.ROOT, privateMb, workingSetMb, javaHeapMb, handles, threads)
}

object ProcessMemory {
    val onWindows: Boolean = System.getProperty("os.name").startsWith("Windows")

    @Structure.FieldOrder(
        "cb", "pageFaultCount", "peakWorkingSetSize", "workingSetSize", "quotaPeakPagedPoolUsage", "quotaPagedPoolUsage",
        "quotaPeakNonPagedPoolUsage", "quotaNonPagedPoolUsage", "pagefileUsage", "peakPagefileUsage", "privateUsage",
    )
    internal class Counters : Structure() {
        @JvmField var cb = 0
        @JvmField var pageFaultCount = 0
        @JvmField var peakWorkingSetSize = 0L
        @JvmField var workingSetSize = 0L
        @JvmField var quotaPeakPagedPoolUsage = 0L
        @JvmField var quotaPagedPoolUsage = 0L
        @JvmField var quotaPeakNonPagedPoolUsage = 0L
        @JvmField var quotaNonPagedPoolUsage = 0L
        @JvmField var pagefileUsage = 0L
        @JvmField var peakPagefileUsage = 0L
        @JvmField var privateUsage = 0L
    }

    @Suppress("FunctionName")
    internal interface Kernel32 : com.sun.jna.Library {
        fun GetCurrentProcess(): Pointer
        fun K32GetProcessMemoryInfo(process: Pointer, counters: Counters, size: Int): Boolean
        fun GetProcessHandleCount(process: Pointer, count: IntByReference): Boolean
    }

    private val kernel32 by lazy { Native.load("kernel32", Kernel32::class.java) }

    fun sample(): MemorySample {
        val runtime = Runtime.getRuntime()
        val heap = (runtime.totalMemory() - runtime.freeMemory()) / MB
        val threads = Thread.activeCount()
        if (!onWindows) {
            val rss = runCatching {
                File("/proc/self/status").readLines().first { it.startsWith("VmRSS") }.filter(Char::isDigit).toLong() / 1024.0
            }.getOrDefault(-1.0)
            return MemorySample(rss, rss, heap, File("/proc/self/fd").list()?.size ?: -1, threads)
        }
        val counters = Counters().apply { cb = size() }
        val process = kernel32.GetCurrentProcess()
        if (!kernel32.K32GetProcessMemoryInfo(process, counters, counters.size())) return MemorySample(-1.0, -1.0, heap, -1, threads)
        val handles = IntByReference()
        kernel32.GetProcessHandleCount(process, handles)
        return MemorySample(counters.privateUsage / MB, counters.workingSetSize / MB, heap, handles.value, threads)
    }

    /** Memory on the graphics card, from Windows' own counters. Takes a second or two. */
    fun graphicsMemory(): String = powershell(
        "Get-CimInstance Win32_PerfFormattedData_GPUPerformanceCounters_GPUProcessMemory | " +
            "Where-Object { \$_.Name -like 'pid_${ProcessHandle.current().pid()}_*' } | " +
            "ForEach-Object { '{0:N0} MB dedicated, {1:N0} MB shared' -f (\$_.DedicatedUsage/1MB), (\$_.SharedUsage/1MB) }",
    ).ifEmpty { "unknown" }

    fun graphicsCards(): String =
        powershell("Get-CimInstance Win32_VideoController | ForEach-Object { \$_.Name + ' (driver ' + \$_.DriverVersion + ')' }")
            .ifEmpty { "unknown" }

    fun windowsVersion(): String =
        powershell("(Get-CimInstance Win32_OperatingSystem | ForEach-Object { \$_.Caption + ' ' + \$_.Version })")
            .ifEmpty { System.getProperty("os.name") + " " + System.getProperty("os.version") }

    private fun powershell(command: String): String {
        if (!onWindows) return ""
        return runCatching {
            val process = ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-Command", command)
                .redirectErrorStream(true).start()
            process.outputStream.close()
            if (!process.waitFor(20, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                return ""
            }
            process.inputStream.bufferedReader().readText().trim().lines().joinToString("; ") { it.trim() }
        }.getOrDefault("")
    }
}
