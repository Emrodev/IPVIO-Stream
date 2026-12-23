package com.ipvio.stream.desktop.window

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.net.InetAddress
import java.net.Socket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class SingleInstanceTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun theSecondStartShowsTheFirstAndEnds() {
        val shown = CountDownLatch(1)
        val first = SingleInstance.acquire(tmp.root) { shown.countDown() }
        assertNotNull(first)
        assertNull(SingleInstance.acquire(tmp.root) {})
        assertEquals(true, shown.await(5, TimeUnit.SECONDS))
        first!!.close()
        val next = SingleInstance.acquire(tmp.root) {}
        assertNotNull(next)
        next!!.close()
    }

    @Test fun aRequestWithoutTheTokenDoesNothing() {
        val calls = AtomicInteger()
        val shown = CountDownLatch(1)
        val first = SingleInstance.acquire(tmp.root) { calls.incrementAndGet(); shown.countDown() }!!
        val port = File(tmp.root, "instance.port").readLines()[0].toInt()
        Socket(InetAddress.getLoopbackAddress(), port).use { it.getOutputStream().write("SHOW wrong\n".toByteArray()) }
        // The server handles one request after the other: once the real one arrived, the wrong one is done
        assertNull(SingleInstance.acquire(tmp.root) {})
        assertEquals(true, shown.await(5, TimeUnit.SECONDS))
        assertEquals(1, calls.get())
        first.close()
    }
}
