package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The settings overview is one grid: one column per group, footer row below (T-161). */
class SettingsGroupsTest {
    private val all = SettingsGroups.GROUPS.flatMap { it.second } + SettingsGroups.FOOTER + SettingsGroups.DONATE

    @Test fun everyPageAppearsExactlyOnce() {
        assertEquals((0..24).toList(), all.sorted())
    }

    @Test fun groupsFitOneScreenGrid() {
        assertTrue(SettingsGroups.GROUPS.size <= 5)
        assertTrue(SettingsGroups.GROUPS.all { it.second.size <= 4 })
        assertTrue(SettingsGroups.FOOTER.size + 1 <= SettingsGroups.GROUPS.size)
    }

    @Test fun discoverPageIsInTheGrid() {
        assertTrue(SettingsGroups.GROUPS.any { DiscoverSettingsLogic.PAGE in it.second })
    }

    @Test fun firstTileIsTopLeftOfTheGrid() {
        assertEquals(SettingsGroups.FIRST, SettingsGroups.GROUPS.first().second.first())
    }

    // T-376: System first, Appearance last; Backup in System; Diagnostics in the footer; Donate stays apart
    @Test fun groupOrderStartsWithSystemAndEndsWithAppearance() {
        assertEquals(listOf("System", "Konto", "Inhalte", "Wiedergabe", "Aussehen"), SettingsGroups.GROUPS.map { it.first })
    }

    @Test fun backupTileIsInSystem() {
        assertTrue(SettingsNav.BACKUP in SettingsGroups.GROUPS.first { it.first == "System" }.second)
    }

    @Test fun diagnosticsIsInTheFooterAndDonateIsNot() {
        assertTrue(14 in SettingsGroups.FOOTER)
        assertTrue(SettingsGroups.DONATE !in SettingsGroups.FOOTER)
        assertTrue(SettingsGroups.GROUPS.none { SettingsGroups.DONATE in it.second })
    }

    // T-381: Help is the first tile of the footer
    @Test fun helpIsFirstInTheFooter() {
        assertEquals(SettingsNav.HELP, SettingsGroups.FOOTER.first())
    }

    @Test fun firstTileIsGeneral() {
        assertEquals(0, SettingsGroups.FIRST)
    }
}
