package ru.moodly.wear.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ru.moodly.wear.data.WearMoodRepository
import java.time.LocalDate

class WearReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_REMIND) return

        val alreadyCheckedIn = runCatching {
            WearMoodRepository(context).entryFor(LocalDate.now()) != null
        }.getOrDefault(false)

        if (!alreadyCheckedIn) {
            WearReminderNotifier.show(context, test = false)
        }
        // The alarm is one-shot, so queue tomorrow's reminder after each firing.
        WearReminderScheduler.schedule(context)
    }

    companion object {
        const val ACTION_REMIND = "ru.moodly.wear.action.REMIND"
    }
}
