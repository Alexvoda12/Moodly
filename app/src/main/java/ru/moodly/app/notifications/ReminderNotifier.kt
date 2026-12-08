package ru.moodly.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ru.moodly.app.MainActivity
import ru.moodly.app.R

object ReminderNotifier {
    private const val CHANNEL_ID = "daily_mood_reminder"

    fun show(context: Context, test: Boolean) {
        ensureChannel(context)
        if (!ReminderScheduler.canPostNotifications(context)) return

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_CHECKIN, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            7201,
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
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF8F7CFF.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setOnlyAlertOnce(true)
            // The watch posts its own local reminder, so mirroring the phone one
            // would produce two identical notifications on the wrist.
            .setLocalOnly(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(if (test) 7301 else 7300, notification)
        } catch (_: SecurityException) {
            // The permission can be revoked between the check and notify().
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_description)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }
}
