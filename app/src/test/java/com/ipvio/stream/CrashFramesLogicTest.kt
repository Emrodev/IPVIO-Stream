package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** T-470: a crash inside a library still names a place in Diagnostics. */
class CrashFramesLogicTest {
    private fun frame(cls: String, file: String, line: Int) = StackTraceElement(cls, "m", file, line)

    @Test
    fun appFramesArePreferred() {
        val trace = arrayOf(frame("androidx.compose.ui.Node", "Node.kt", 10), frame("com.ipvio.stream.Foo", "Foo.kt", 20))
        assertEquals("Foo.kt:20", CrashFramesLogic.line(trace))
    }

    @Test
    fun withoutAppFramesTheTopFramesAreKept() {
        val trace = Array(5) { frame("androidx.compose.ui.Node", "Node.kt", it) }
        assertEquals("Node.kt:0 < Node.kt:1 < Node.kt:2", CrashFramesLogic.line(trace))
    }

    @Test
    fun anEmptyTraceGivesNoText() {
        assertEquals("", CrashFramesLogic.line(emptyArray()))
    }
}
