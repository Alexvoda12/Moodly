package ru.moodly.wear.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class WearSettings(
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0
)

class WearSettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<WearSettings> = _settings.asStateFlow()

    fun update(transform: (WearSettings) -> WearSettings) {
        val updated = transform(_settings.value).normalized()
        _settings.value = updated
        prefs.edit()
            .putBoolean(KEY_ENABLED, updated.reminderEnabled)
            .putInt(KEY_HOUR, updated.reminderHour)
            .putInt(KEY_MINUTE, updated.reminderMinute)
            .apply()
    }

    private fun read(): WearSettings = WearSettings(
        reminderEnabled = prefs.getBoolean(KEY_ENABLED, true),
        reminderHour = prefs.getInt(KEY_HOUR, 20),
        reminderMinute = prefs.getInt(KEY_MINUTE, 0)
    ).normalized()

    private fun WearSettings.normalized(): WearSettings = copy(
        reminderHour = reminderHour.coerceIn(0, 23),
        reminderMinute = reminderMinute.coerceIn(0, 59)
    )

    companion object {
        const val PREFS_NAME = "moodly_watch_settings"
        private const val KEY_ENABLED = "reminder_enabled"
        private const val KEY_HOUR = "reminder_hour"
        private const val KEY_MINUTE = "reminder_minute"

        fun read(context: Context): WearSettings =
            WearSettingsStore(context).settings.value
    }
}
