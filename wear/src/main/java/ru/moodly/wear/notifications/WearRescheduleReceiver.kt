package ru.moodly.wear.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Alarms do not survive a reboot or a package update, and a timezone or date
 * change moves the wall-clock time they point at. Reschedule in those cases.
 */
class WearRescheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        WearReminderScheduler.schedule(context)
    }
}
