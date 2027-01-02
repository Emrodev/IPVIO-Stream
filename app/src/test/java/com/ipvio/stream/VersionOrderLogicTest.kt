package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** T-783: the preferred version order. */
class VersionOrderLogicTest {
    private val default = VersionOrderLogic.DEFAULT

    private fun v(q: String?, label: String = "", lang: String? = null) = Variant("http://x/$q/$label", label, q, lang)
    private fun first(vars: List<Variant>, order: List<String>, cap: Int = 4) = vars[QualityLogic.orderVersions(vars, cap, order).first()]

    @Test fun defaultOrderSortsAsBefore() {
        val vars = listOf(v(null, "HEVC"), v("HD", "WEB"), v("4K"), v("FHD"), v("FHD", "HEVC"), v(null), v("4K", "WEB"))
        for (cap in 1..4) assertEquals(QualityLogic.order(vars.map { it.quality }, cap), QualityLogic.orderVersions(vars, cap, default))
    }

    @Test fun resolutionInTheUsersOrder() {
        val order = listOf("1080p", "4K", "720p", "SD", "HEVC", "WEB")
        val vars = listOf(v("4K"), v("HD"), v("FHD"), v(null))
        assertEquals(listOf(2, 0, 1, 3), QualityLogic.orderVersions(vars, 4, order))
    }

    @Test fun hevcOrWebFirstBeatsResolution() {
        val vars = listOf(v("4K"), v("HD", "HD · FILME HEVC"), v("FHD", "FHD · WEB-DL"))
        assertEquals(vars[1], first(vars, VersionOrderLogic.move(default, "HEVC", 0)))
        assertEquals(vars[2], first(vars, VersionOrderLogic.move(default, "WEB", 0)))
    }

    @Test fun theNextTagBreaksATie() {
        val vars = listOf(v("HD", "HEVC"), v("FHD", "HEVC"))
        assertEquals(vars[1], first(vars, VersionOrderLogic.move(default, "HEVC", 0)))
    }

    @Test fun equalVersionsStayInPlaylistOrder() {
        val vars = listOf(v("FHD", "a"), v("FHD", "b"))
        assertEquals(listOf(0, 1), QualityLogic.orderVersions(vars, 4, VersionOrderLogic.move(default, "SD", 0)))
    }

    @Test fun theLimitStillApplies() {
        val order = VersionOrderLogic.move(default, "HEVC", 0)
        val vars = listOf(v("4K", "HEVC"), v("HD"), v("FHD"))
        assertEquals(listOf(2, 1, 0), QualityLogic.orderVersions(vars, 3, order))
        // only versions above the limit: the smallest is still played
        assertEquals(listOf(1, 0), QualityLogic.orderVersions(listOf(v("4K", "HEVC"), v("FHD")), 2, order))
    }

    @Test fun tagsOfAVersion() {
        assertEquals(listOf("SD"), VersionOrderLogic.tags(null, "Webb Family · HDR"))
        assertEquals(listOf("1080p", "HEVC"), VersionOrderLogic.tags("FHD", "DE | x265"))
        assertEquals(listOf("4K", "HEVC", "WEB"), VersionOrderLogic.tags("4K", "4K H.265 WEBRip"))
        assertEquals(listOf("720p", "WEB"), VersionOrderLogic.tags("HD", "|WEB| FILME"))
    }

    @Test fun storedOrderIsRead() {
        assertEquals(default, VersionOrderLogic.decode(null))
        assertEquals(default, VersionOrderLogic.decode("nonsense"))
        assertEquals(listOf("WEB", "4K", "1080p", "720p", "SD", "HEVC"), VersionOrderLogic.decode("WEB,WEB,8K"))
        val changed = VersionOrderLogic.move(default, "720p", 0)
        assertEquals(changed, VersionOrderLogic.decode(VersionOrderLogic.encode(changed)))
    }

    @Test fun moveKeepsEveryTagAndBackIsTheDefault() {
        val moved = VersionOrderLogic.move(default, "4K", 99)
        assertEquals(listOf("1080p", "720p", "SD", "HEVC", "WEB", "4K"), moved)
        assertEquals(default, VersionOrderLogic.move(moved, "4K", 0))
        assertEquals(default, VersionOrderLogic.move(default, "8K", 0))
    }

    @Test fun languageButtonAndEpisodesUseTheOrderInUse() {
        val vars = listOf(v("4K", "a", "DE"), v("FHD", "b", "DE"), v("HD", "c", "EN"))
        val episode = Episode(1, 1, "Episode 1", vars[0].url, vars)
        try {
            VersionOrderLogic.current = VersionOrderLogic.move(default, "1080p", 0)
            assertEquals(vars[1], PlayLangLogic.best(vars, "DE", null, null, 4) { false })
            assertEquals(vars[1], pickVariant(episode, null, "DE", null, 4))
            // a quality or source chosen by hand still wins
            assertEquals(vars[0], PlayLangLogic.best(vars, "DE", "4K", null, 4) { false })
            assertEquals(vars[0], pickVariant(episode, null, "DE", "a", 4))
        } finally {
            VersionOrderLogic.current = default
        }
    }
}
