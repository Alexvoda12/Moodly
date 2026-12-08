package ru.moodly.wear

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import ru.moodly.wear.data.Mood
import ru.moodly.wear.data.MoodEntry
import ru.moodly.wear.data.WearMoodRepository
import ru.moodly.wear.data.WearSettingsStore
import ru.moodly.wear.notifications.WearReminderScheduler
import ru.moodly.wear.sync.WearSyncManager
import java.time.LocalDate
import java.time.LocalTime

class WearViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WearMoodRepository(application)
    private val settingsStore = WearSettingsStore(application)
    private val syncManager = runCatching {
        WearSyncManager(application, repository)
    }.getOrNull()

    val entries = repository.entries
    val settings = settingsStore.settings
    val phoneConnected = syncManager?.phoneConnected ?: MutableStateFlow(false)
    val lastSync = syncManager?.lastSync ?: MutableStateFlow(0L)

    init {
        runCatching { syncManager?.start() }
        runCatching {
            WearReminderScheduler.schedule(application, settingsStore.settings.value)
        }
    }

    fun saveEntry(mood: Mood, emotions: List<String>, reasons: List<String>) {
        // Every check-in is a separate moment; adding a second mood on the same day
        // must not overwrite the first one.
        val entry = MoodEntry(
            date = LocalDate.now(),
            moodScore = mood.score,
            emotions = emotions,
            reasons = reasons,
            note = "",
            createdAt = System.currentTimeMillis(),
            time = LocalTime.now()
        )
        repository.upsert(entry)
        syncManager?.publishEntry(entry)
    }

    fun setReminderEnabled(enabled: Boolean) {
        settingsStore.update { it.copy(reminderEnabled = enabled) }
        WearReminderScheduler.schedule(getApplication(), settingsStore.settings.value)
    }

    fun setReminderTime(hour: Int, minute: Int) {
        settingsStore.update { it.copy(reminderHour = hour, reminderMinute = minute) }
        WearReminderScheduler.schedule(getApplication(), settingsStore.settings.value)
    }

    fun showTestReminder() {
        WearReminderScheduler.showTestNotification(getApplication())
    }

    fun syncNow() {
        syncManager?.requestSync()
    }

    fun refreshConnection() {
        syncManager?.refreshConnection()
    }

    override fun onCleared() {
        syncManager?.stop()
        super.onCleared()
    }
}
