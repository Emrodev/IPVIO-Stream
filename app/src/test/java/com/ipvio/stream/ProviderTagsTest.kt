package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class ProviderTagsTest {
    @Test fun parse_keepsShortTagsOnly() {
        assertEquals(listOf("SKYS", "CNL", "A+"), ProviderTags.parse("skys, CNL,  x, toolongtag, A+"))
    }

    @Test fun ownTags_hiddenAndLeftOutOfTheSearch() {
        ProviderTags.apply("SKYS")
        assertEquals("Dune", LangTagLogic.stripLeadingTag("SKYS - Dune"))
        assertEquals("Dune", MatchLogic.searchTitle("SKYS - Dune"))
        assertEquals("ZZZ - Dune", LangTagLogic.stripLeadingTag("ZZZ - Dune"))
        ProviderTags.apply("")
    }
}
