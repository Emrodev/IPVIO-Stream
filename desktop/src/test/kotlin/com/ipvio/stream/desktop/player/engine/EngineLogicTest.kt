package com.ipvio.stream.desktop.player.engine

import com.ipvio.stream.desktop.player.EndReason
import org.junit.Assert.assertEquals
import org.junit.Test

class EngineLogicTest {
    @Test
    fun loadWithoutOptionsHasNoIndex() {
        assertEquals(listOf("loadfile", "http://example.invalid/1.ts", "replace"), EngineLogic.loadCommand("http://example.invalid/1.ts", emptyMap()))
    }

    @Test
    fun loadPutsTheOptionsBehindThePlaceholderIndex() {
        assertEquals(
            listOf("loadfile", "a.ts", "replace", "-1", "start=%2%30"),
            EngineLogic.loadCommand("a.ts", mapOf("start" to "30")),
        )
    }

    @Test
    fun separatorsInAValueNeedNoEscaping() {
        val agent = "Dalvik/2.1.0 (Linux; U; Android 14), a=\"b\":c"
        assertEquals("user-agent=%${agent.length}%$agent,start=%1%5", EngineLogic.fileOptions(linkedMapOf("user-agent" to agent, "start" to "5")))
    }

    @Test
    fun lengthCountsBytesNotLetters() {
        assertEquals("force-media-title=%5%Café", EngineLogic.fileOptions(mapOf("force-media-title" to "Café")))
    }

    @Test
    fun endReasonsFollowMpv() {
        assertEquals(
            listOf(EndReason.EOF, EndReason.OTHER, EndReason.STOP, EndReason.QUIT, EndReason.ERROR, EndReason.REDIRECT, EndReason.OTHER),
            (0..6).map(EngineLogic::endReason),
        )
    }

    @Test
    fun errorsHaveMpvsText() {
        assertEquals("loading failed", EngineLogic.errorText(-13))
        assertEquals("unrecognized file format", EngineLogic.errorText(-17))
        assertEquals("error -99", EngineLogic.errorText(-99))
    }

    @Test
    fun logLevelsHaveMpvsNames() {
        assertEquals(listOf("fatal", "error", "warn", "info", "v", "debug", "trace"), listOf(10, 20, 30, 40, 50, 60, 70).map(EngineLogic::logLevel))
    }
}
