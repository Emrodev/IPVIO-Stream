package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-376b: tabs of the Backup page, the Drive status line, "Back up now" and the password of a Drive restore. */
class BackupFlowLogicTest {
    @Test
    fun driveTabIsLeftOutWithoutGoogleClient() {
        assertEquals(listOf(BackupFlowLogic.Way.PHONE, BackupFlowLogic.Way.FILE), BackupFlowLogic.ways(false))
        assertEquals(listOf("Handy (WLAN)", "Datei"), BackupFlowLogic.tabNames(false))
    }

    @Test
    fun threeTabsWithGoogleClient() {
        assertEquals(listOf(BackupFlowLogic.Way.DRIVE, BackupFlowLogic.Way.PHONE, BackupFlowLogic.Way.FILE), BackupFlowLogic.ways(true))
        assertEquals(listOf("Google Drive", "Handy (WLAN)", "Datei"), BackupFlowLogic.tabNames(true))
    }

    @Test
    fun statusLineFollowsThePassword() {
        assertEquals(BackupFlowLogic.DRIVE_WITH_PLAYLISTS, BackupFlowLogic.driveStatusLine(true))
        assertEquals(BackupFlowLogic.DRIVE_WITHOUT_PLAYLISTS, BackupFlowLogic.driveStatusLine(false))
    }

    @Test
    fun backupNowAsksOnlyWithoutValidPassword() {
        assertEquals(BackupFlowLogic.BackupNow.WITH_PLAYLISTS, BackupFlowLogic.backupNow(true))
        assertEquals(BackupFlowLogic.BackupNow.ASK, BackupFlowLogic.backupNow(false))
    }

    @Test
    fun restoreCardAsksForPasswordOnlyWhenNeeded() {
        assertFalse(BackupFlowLogic.restoreNeedsPassword(hasSecure = false, knownPasswordValid = false, wrongOnce = false))
        assertFalse(BackupFlowLogic.restoreNeedsPassword(hasSecure = true, knownPasswordValid = true, wrongOnce = false))
        assertTrue(BackupFlowLogic.restoreNeedsPassword(hasSecure = true, knownPasswordValid = false, wrongOnce = false))
        assertTrue(BackupFlowLogic.restoreNeedsPassword(hasSecure = true, knownPasswordValid = true, wrongOnce = true))
    }

    @Test
    fun restorePasswordPrefersTheKnownOneUntilItFails() {
        assertEquals("knownpass1", BackupFlowLogic.restorePassword("knownpass1", "typed-pass", false))
        assertEquals("typed-pass", BackupFlowLogic.restorePassword("knownpass1", "typed-pass", true))
        assertEquals("typed-pass", BackupFlowLogic.restorePassword("", "typed-pass", false))
        assertEquals("typed-pass", BackupFlowLogic.restorePassword("short", "typed-pass", false))
    }

    @Test
    fun restoreNeedsLongPasswordOnlyForEncryptedPlaylists() {
        assertTrue(BackupFlowLogic.restoreCanProceed(hasSecure = false, playlistsChosen = true, password = ""))
        assertTrue(BackupFlowLogic.restoreCanProceed(hasSecure = true, playlistsChosen = false, password = ""))
        assertFalse(BackupFlowLogic.restoreCanProceed(hasSecure = true, playlistsChosen = true, password = "short"))
        assertTrue(BackupFlowLogic.restoreCanProceed(hasSecure = true, playlistsChosen = true, password = "long-enough"))
    }
}
