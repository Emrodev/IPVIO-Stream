package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the source of a change that needs a device to run: Show the restore note also when the activity was restored after process death. */
class RestoreNoteAfterRestartSourceTest {
    private fun src(name: String) =
        java.io.File("src/main/java/com/ipvio/stream/$name").readText().split(Regex("\\s+")).joinToString(" ")

    @Test fun theFixStaysInPlace() {
        assertTrue("if (AppNav.restoreNote == null) intent?.getStringExtra(BackupFlowLogic.EXTRA_NOTE)" in src("MainActivity.kt"))
        assertFalse("if (savedInstanceState == null) intent?.getStringExtra(BackupFlowLogic.EXTRA_NOTE)" in src("MainActivity.kt"))
    }
}
