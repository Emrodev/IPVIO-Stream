package com.ipvio.stream

import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.nio.file.Files
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread

/** T-575: the copying of a recording out of the live buffer. The buffer is filled by the test, without a connection. */
class RecordLogicTest {
    private class Rec(@Volatile override var endAtMs: Long = Long.MAX_VALUE) : RecordLogic.State {
        @Volatile override var running = true
        @Volatile override var bytes = 0L
    }

    private val taps = ArrayList<LiveTap>()
    @After fun tidy() { taps.forEach { it.close() } }

    private fun tap(max: Long = 1L shl 40) =
        LiveTap(1, "http://127.0.0.1/1.ts", Files.createTempDirectory("tap").toFile(), max, "VLC").also { taps.add(it) }

    private fun data(n: Int, seed: Int = 1) = ByteArray(n) { (it * 31 + seed).toByte() }

    /** Runs [work] in its own thread; the result, or a failure when it does not come back within [ms]. */
    private fun <T> within(ms: Long, work: () -> T): T {
        val r = AtomicReference<Result<T>>()
        val t = thread(isDaemon = true) { r.set(runCatching(work)) }
        t.join(ms)
        assertFalse("still running after $ms ms", t.isAlive)
        return r.get().getOrThrow()
    }

    @Test fun aRecordingWithoutDataEndsAtItsEndTime() {
        val tap = tap()
        val old = data(1000)
        tap.append(old, old.size)
        val out = ByteArrayOutputStream()
        val rec = Rec(System.currentTimeMillis() + 300)
        assertNull(within(3_000) { RecordLogic.copy(tap, 0, out, rec) })
        assertArrayEquals(old, out.toByteArray())
        assertEquals(1000L, rec.bytes)
    }

    @Test fun aRecordingWithoutDataEndsWhenItIsStopped() {
        val rec = Rec()
        thread(isDaemon = true) { Thread.sleep(200); rec.running = false }
        assertNull(within(3_000) { RecordLogic.copy(tap(), 0, ByteArrayOutputStream(), rec) })
    }

    @Test fun aReadWithoutALimitWaitsForData() {
        val tap = tap()
        val got = AtomicReference<Int>()
        val t = thread(isDaemon = true) { got.set(tap.read(longArrayOf(0), ByteArray(100), 0, 100, arrayOfNulls(1), longArrayOf(-1))) }
        t.join(1_500)
        assertTrue("the player's read came back without data", t.isAlive)
        tap.append(data(10), 10)
        t.join(1_000)
        assertEquals(10, got.get())
    }

    @Test fun aReadWithALimitReturnsNothingAfterIt() {
        val tap = tap()
        val since = System.nanoTime()
        val n = within(3_000) { tap.read(longArrayOf(0), ByteArray(100), 0, 100, arrayOfNulls(1), longArrayOf(-1), 200) }
        assertEquals(0, n)
        assertTrue((System.nanoTime() - since) / 1_000_000 >= 190)
    }
}
