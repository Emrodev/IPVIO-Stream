package com.ipvio.stream

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/**
 * T-752: games and shows marked in the Sports Hub as a notification while the app is closed or in the background. In front the card of
 * [SportAlerts] shows them; both take them off the same list ([SportAlerts.takeDue]), so a reminder comes once. Uses the alarm, the receiver
 * and the notification of the Live TV reminders ([Reminders]). Only the active profile counts; a Kids profile has no Sports Hub.
 */
object SportReminderAlarm {
    /** Next to the alarms of [Reminders] (4711) and [PlannedRecordings] (4712). */
    private const val CODE = 4713

    private fun canNotify(c: Context) = c.getSystemService(NotificationManager::class.java)?.areNotificationsEnabled() == true

    /** Sets the alarm for the next reminder, or takes it back when there is none. Main thread. */
    fun schedule(c: Context) {
        SportAlerts.init(c)
        val app = c.applicationContext
        val am = app.getSystemService(AlarmManager::class.java) ?: return
        val pi = PendingIntent.getBroadcast(
            app, CODE, Intent(app, ReminderReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val next = SportReminderLogic.nextAlarm(
            SportAlerts.remindersOn && !Kids.active, SportAlerts.reminders.values, System.currentTimeMillis() / 1000, SportAlerts.leadSec, Reminders.foreground, canNotify(app)
        )
        if (next == null) am.cancel(pi) else Reminders.setAlarm(am, next * 1000L, pi)
    }

    /** Called by the alarm. Without the permission for notifications the reminders stay for the card. */
    fun fire(c: Context) {
        SportAlerts.init(c)
        if (!Reminders.foreground && !Kids.active && canNotify(c)) {
            val now = System.currentTimeMillis() / 1000
            for (r in SportAlerts.takeDue(c, now)) {
                val ch = SportReminderLogic.channelOf(r.key)
                val text = hhmm(r.start) + if (ch != null) " · " + Lang.tr("Antippen öffnet den Sender") else ""
                Reminders.show(c, r.key, Reminders.whenText(r.start, now) + ": " + r.label, text, ch)
            }
        }
        schedule(c)
    }
}
