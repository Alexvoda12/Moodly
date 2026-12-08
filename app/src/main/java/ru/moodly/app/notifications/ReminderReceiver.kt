package ru.moodly.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ru.moodly.app.data.MoodRepository
import java.time.LocalDate

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_REMIND) return

        val alreadyCheckedIn = runCatching {
            MoodRepository(context).entryFor(LocalDate.now()) != null
        }.getOrDefault(false)

        if (!alreadyCheckedIn) {
            ReminderNotifier.show(context, test = false)
        }
        ReminderScheduler.schedule(context)
    }

    companion object {
        const val ACTION_REMIND = "ru.moodly.app.ACTION_DAILY_REMIND"
    }
}
