package ru.moodly.wear.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import ru.moodly.wear.data.WearSettings
import ru.moodly.wear.data.WearSettingsStore
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object WearReminderScheduler {
    private const val REQUEST_CODE = 7411

    fun schedule(context: Context) {
        schedule(context, WearSettingsStore.read(context))
    }

    fun schedule(context: Context, settings: WearSettings) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(appContext)

        if (!settings.reminderEnabled) {
            alarmManager.cancel(pi)
            return
        }

        val now = LocalDateTime.now()
        var next = LocalDateTime.of(
            LocalDate.now(),
            LocalTime.of(settings.reminderHour, settings.reminderMinute)
        )
        if (!next.isAfter(now)) next = next.plusDays(1)
        val millis = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !alarmManager.canScheduleExactAlarms()
            ) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
            }
        } catch (_: SecurityException) {
            // Exact alarms can be revoked by the system; a slightly inexact reminder
            // is still better than no reminder at all.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context.applicationContext))
    }

    fun showTestNotification(context: Context) {
        WearReminderNotifier.show(context.applicationContext, test = true)
    }

    fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return true
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WearReminderReceiver::class.java).apply {
            action = WearReminderReceiver.ACTION_REMIND
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
