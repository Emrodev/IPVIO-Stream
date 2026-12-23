package com.ipvio.stream

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SportFeedLogicTest {
    @Test fun answersCloseTogetherArePublishedOnceAndALaterOneAgain() = runBlocking {
        val signals = Channel<Unit>(Channel.CONFLATED)
        var data = 0
        val shown = ArrayList<Int>()
        val job = launch { SportFeedLogic.publishCollected(signals, 100) { shown.add(data) } }
        repeat(5) { data++; signals.trySend(Unit) }
        delay(400)
        assertEquals(listOf(5), shown)
        data++; signals.trySend(Unit)
        delay(400)
        assertEquals(listOf(5, 6), shown)
        signals.close()
        job.join()
    }
}
