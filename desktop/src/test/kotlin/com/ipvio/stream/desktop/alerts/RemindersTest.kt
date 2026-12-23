package com.ipvio.stream.desktop.alerts

import com.ipvio.stream.DesktopReminders
import com.ipvio.stream.Reminder
import com.ipvio.stream.Reminders
import com.ipvio.stream.SportAlerts
import javax.swing.SwingUtilities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Programme reminders and sports reminders while the app runs, with the app's own code. */
class RemindersTest {
    private val ctx = android.content.DesktopContext
    private fun now() = System.currentTimeMillis() / 1000
    private fun <T> ui(f: () -> T): T {
        var r: Result<T>? = null
        SwingUtilities.invokeAndWait { r = runCatching(f) }
        return r!!.getOrThrow()
    }

    @Test fun `a due programme reminder rings once and waits for the card in the window`() {
        val r = Reminder("test-channel", "Test", "A show", now() - 5, now() + 600)
        val before = DesktopReminders.rang
        ui { Reminders.toggle(ctx, r) }
        try {
            val until = System.currentTimeMillis() + 5000
            while (DesktopReminders.rang == before && System.currentTimeMillis() < until) Thread.sleep(20)
            Thread.sleep(700)
            assertEquals("one ring, no loop", before + 1, DesktopReminders.rang)
            assertTrue("still open for the card", ui { Reminders.pending(now()).any { it.key == r.key } })
        } finally {
            ui { Reminders.toggle(ctx, r) }
        }
    }

    @Test fun `a sports reminder shows as the popup of the app`() {
        ui { SportAlerts.init(ctx); SportAlerts.setRemindersOn(ctx, true) }
        ui { assertTrue(SportAlerts.toggleReminder(ctx, "test|1", now() + 60, "A – B")) }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            scope.launch { SportAlerts.run(ctx) }
            val until = System.currentTimeMillis() + 8000
            while (SportAlerts.current == null && System.currentTimeMillis() < until) Thread.sleep(20)
            assertTrue(SportAlerts.current?.text.orEmpty(), SportAlerts.current?.text.orEmpty().startsWith("A – B"))
        } finally {
            scope.cancel()
        }
    }
}
