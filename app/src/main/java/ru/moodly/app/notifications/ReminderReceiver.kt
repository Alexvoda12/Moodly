package ru.moodly.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_REMIND) return
        ReminderNotifier.show(context, test = false)
        ReminderScheduler.schedule(context)
    }

    companion object {
        const val ACTION_REMIND = "ru.moodly.app.ACTION_DAILY_REMIND"
    }
}
