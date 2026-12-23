package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The settings overview is one grid: one column per group (T-161), Help, Reset all, Donate and About as small buttons (T-475, T-481). */
class SettingsGroupsTest {
    private val all = SettingsGroups.GROUPS.flatMap { it.second } + SettingsGroups.FOOTER

    @Test fun everyPageAppearsExactlyOnce() {
        assertEquals((0..24).toList(), all.sorted())
    }

    @Test fun groupsFitOneScreenGrid() {
        assertTrue(SettingsGroups.GROUPS.size <= 5)
        // only the first column has a fifth tile, so the small buttons fit beside it
        assertTrue(SettingsGroups.GROUPS.first().second.size <= 5)
        assertTrue(SettingsGroups.GROUPS.drop(1).all { it.second.size <= 4 })
    }

    @Test fun discoverPageIsInTheGrid() {
        assertTrue(SettingsGroups.GROUPS.any { DiscoverSettingsLogic.PAGE in it.second })
    }

    @Test fun firstTileIsTopLeftOfTheGrid() {
        assertEquals(SettingsGroups.FIRST, SettingsGroups.GROUPS.first().second.first())
    }

    // T-376: System first, Appearance last; Backup in System. T-475: Diagnostics is a tile, Reset all, Donate and About are not
    @Test fun groupOrderStartsWithSystemAndEndsWithAppearance() {
        assertEquals(listOf("System", "Konto", "Inhalte", "Wiedergabe", "Aussehen"), SettingsGroups.GROUPS.map { it.first })
    }

    @Test fun backupTileIsInSystem() {
        assertTrue(SettingsNav.BACKUP in SettingsGroups.GROUPS.first { it.first == "System" }.second)
    }

    @Test fun diagnosticsIsATile() {
        assertTrue(14 in SettingsGroups.GROUPS.first().second)
    }

    @Test fun resetDonateAndAboutAreSmallButtons() {
        assertEquals(listOf(SettingsNav.HELP, SettingsGroups.RESET, SettingsGroups.DONATE, 19), SettingsGroups.FOOTER)
        assertTrue(SettingsGroups.GROUPS.none { g -> g.second.any { it in SettingsGroups.FOOTER } })
    }

    // T-481: Help is the first small button, so the row does not start with "Reset all"
    @Test fun helpIsFirstInTheFooter() {
        assertEquals(SettingsNav.HELP, SettingsGroups.FOOTER.first())
    }

    @Test fun firstTileIsGeneral() {
        assertEquals(0, SettingsGroups.FIRST)
    }
}
