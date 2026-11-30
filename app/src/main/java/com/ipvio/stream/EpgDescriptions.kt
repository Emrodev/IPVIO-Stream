package com.ipvio.stream

import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile

/** A description kept on disk so the schedule can hold thousands of short previews in memory. */
class EpgDescription internal constructor(private val file: File, private val offset: Long, private val length: Int) {
    internal fun read(): String? = try {
        RandomAccessFile(file, "r").use { input ->
            input.seek(offset)
            val bytes = ByteArray(length)
            input.readFully(bytes)
            bytes.toString(Charsets.UTF_8)
        }
    } catch (_: IOException) {
        null
    }
}

internal class EpgDescriptions private constructor(private val temporary: File) : Closeable {
    private val file = File(temporary.parentFile, temporary.nameWithoutExtension + ".bin")
    private val output = temporary.outputStream().buffered()
    private var position = 0L
    private var writable = true

    fun write(description: String): EpgDescription? {
        if (!writable || description.length > MAX_DESCRIPTION_BYTES) return null
        val bytes = description.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_DESCRIPTION_BYTES || position + bytes.size > MAX_CACHE_BYTES) return null
        return try {
            val reference = EpgDescription(file, position, bytes.size)
            output.write(bytes)
            position += bytes.size
            reference
        } catch (_: IOException) {
            writable = false
            null
        }
    }

    /** Publish the completed file and keep the preceding generation for open programme details. */
    fun publish() {
        try {
            output.close()
            if (writable && position > 0 && temporary.renameTo(file)) {
                file.parentFile?.listFiles { old -> old.extension == "bin" && old != file }
                    ?.sortedByDescending(File::lastModified)?.drop(1)?.forEach { it.delete() }
            }
        } catch (_: IOException) {
            // Programme details can still use the short text if the app cache is unavailable.
        }
    }

    override fun close() {
        runCatching { output.close() }
        temporary.delete()
    }

    companion object {
        private const val MAX_DESCRIPTION_BYTES = 64 * 1024
        private const val MAX_CACHE_BYTES = 32L * 1024 * 1024

        fun create(cacheDir: File): EpgDescriptions? = try {
            val dir = File(cacheDir, "epg-descriptions").apply { mkdirs() }
            val cutoff = System.currentTimeMillis() - 86_400_000L
            dir.listFiles { it.extension == "part" && it.lastModified() < cutoff }?.forEach { it.delete() }
            EpgDescriptions(File.createTempFile("epg-", ".part", dir))
        } catch (_: IOException) {
            null
        }
    }
}
