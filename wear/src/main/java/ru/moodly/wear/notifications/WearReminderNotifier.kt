package ru.moodly.wear.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ru.moodly.wear.MainActivity
import ru.moodly.wear.R

object WearReminderNotifier {
    private const val CHANNEL_ID = "wear_daily_mood_reminder"
    private const val REMINDER_NOTIFICATION_ID = 7430
    private const val TEST_NOTIFICATION_ID = 7431

    fun show(context: Context, test: Boolean) {
        ensureChannel(context)
        if (!WearReminderScheduler.canPostNotifications(context)) return

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_CHECKIN, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            7421,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (test) "Уведомление работает 💜" else "Как ты сегодня?"
        val body = if (test) {
            "В назначенное время Moodly мягко напомнит о себе."
        } else {
            "Удели минуту и отметь настроение, эмоции и их причину."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wear_notification)
            .setColor(0xFF8F7CFF.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                if (test) TEST_NOTIFICATION_ID else REMINDER_NOTIFICATION_ID,
                notification
            )
        } catch (_: SecurityException) {
            // Permission could be revoked between the check and the notify call.
        }
    }

    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.wear_notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.wear_notification_channel_description)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }
}
