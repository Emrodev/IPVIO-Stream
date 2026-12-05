package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class M3uNameLogicTest {
    @Test fun titleWithCommaKeepsItsFirstPart() {
        val l = """#EXTINF:-1 tvg-id="" tvg-name="Twilight, chapitre 2 : Tentation" tvg-logo="http://x/a.jpg" group-title="FR | Films",Twilight, chapitre 2 : Tentation"""
        assertEquals("Twilight, chapitre 2 : Tentation", M3uNameLogic.name(l))
    }

    @Test fun commaInsideAttributeIsSkipped() {
        val l = """#EXTINF:-1 tvg-name="A, B" group-title="X, Y",Movie"""
        assertEquals("Movie", M3uNameLogic.name(l))
    }

    @Test fun plainLine() {
        assertEquals("Das Erste HD", M3uNameLogic.name("#EXTINF:-1,Das Erste HD"))
        assertEquals("Title", M3uNameLogic.name("#EXTINF:0 group-title=\"G\", Title "))
    }

    @Test fun quotesInTheTitleAreKept() {
        val l = """#EXTINF:-1 group-title="G",The "Best", Movie"""
        assertEquals("The \"Best\", Movie", M3uNameLogic.name(l))
    }

    @Test fun unpairedQuoteFallsBackToTheOldRule() {
        val l = """#EXTINF:-1 tvg-name="broken group-title="G",A, B"""
        assertEquals("B", M3uNameLogic.name(l))
    }

    @Test fun legacyIsTheTextAfterTheLastComma() {
        assertEquals("chapitre 2 : Tentation", M3uNameLogic.legacy("#EXTINF:-1 group-title=\"G\",Twilight, chapitre 2 : Tentation"))
    }
}
