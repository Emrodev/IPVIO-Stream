package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-774: texts of the "Exit app" switch and the room of the button in the menu bar. */
class DictT774Test {
    private val rows = DictT774.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() =
        assertEquals(listOf(EXIT_SIDEBAR, EXIT_SIDEBAR_SUB, EXIT_PLACE, "Unten"), rows.map { it[0] })

    @Test fun theSettingsSearchLeadsToTheTabOfTheSwitch() {
        val hit = SETTING_HITS.single { it.label == EXIT_SIDEBAR }
        assertEquals(0, hit.page)
        assertEquals(SettingsTabLogic.CONTROLS, hit.row)
    }

    private fun column(n: Int, s: SidebarFitLogic.Step) = n * s.itemH + (n - 1) * s.gap

    @Test fun theColumnStillFitsWithTheButtonAtEitherEnd() {
        for (n in 1..14) for (h in 700..1200 step 10) {
            val s = SidebarFitLogic.choose(h.toFloat(), n, 1)
            if (SidebarFitLogic.needed(n, s, 1) > h) continue
            val phone = s.itemH + SidebarFitLogic.FOOTER_PAD
            val above = SidebarFitLogic.topSpace(h.toFloat(), n, s, exitTop = true)
            assertTrue(above >= SidebarFitLogic.HEADER + s.itemH + s.gap)
            assertTrue(above + column(n, s) + phone <= h)
            val below = SidebarFitLogic.topSpace(h.toFloat(), n, s, exitBottom = true)
            assertTrue(below >= SidebarFitLogic.HEADER)
            assertTrue(below + column(n, s) + phone + s.itemH + s.gap <= h)
        }
    }

    @Test fun withoutTheButtonNothingMoves() {
        val s = SidebarFitLogic.STEPS.first()
        assertEquals(SidebarFitLogic.topSpace(1080f, 6, s), SidebarFitLogic.topSpace(1080f, 6, s, exitTop = false, exitBottom = false), 0f)
        assertEquals(SidebarFitLogic.needed(12, s), SidebarFitLogic.needed(12, s, 0), 0f)
    }
}
