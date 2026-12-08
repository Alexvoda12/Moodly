package ru.moodly.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ru.moodly.app.data.AppSettings
import ru.moodly.app.data.MoodEntry
import ru.moodly.app.data.MoodRepository
import ru.moodly.app.notifications.ReminderScheduler
import ru.moodly.app.sync.WearSyncManager
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

class MoodlyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MoodRepository(application)
    private val wearSyncManager = runCatching {
        WearSyncManager(application, repository, viewModelScope)
    }.getOrNull()
    val entries = repository.entries
    val settings = repository.settings

    init {
        ReminderScheduler.schedule(application)
        runCatching { wearSyncManager?.start() }
    }

    fun saveEntry(
        date: LocalDate,
        moodScore: Int,
        emotions: List<String>,
        reasons: List<String>,
        note: String,
        entryId: String? = null
    ) {
        val existing = entryId?.let(repository::entryById)
        repository.upsert(
            MoodEntry(
                date = existing?.date ?: date,
                moodScore = moodScore,
                emotions = emotions,
                reasons = reasons,
                note = note.trim(),
                // createdAt doubles as the revision timestamp for sync. A phone edit
                // must become newer than a watch copy, otherwise the watch would win.
                createdAt = System.currentTimeMillis(),
                time = existing?.time ?: LocalTime.now(),
                id = existing?.id ?: UUID.randomUUID().toString()
            )
        )
    }

    fun deleteEntry(id: String) {
        repository.delete(id)
    }

    fun clearAll() {
        repository.clearAll()
    }

    fun seedDemoData() {
        repository.seedDemoData()
    }

    fun setReminderEnabled(enabled: Boolean) {
        repository.updateSettings(settings.value.copy(reminderEnabled = enabled))
        ReminderScheduler.schedule(getApplication())
    }

    fun setReminderTime(hour: Int, minute: Int) {
        repository.updateSettings(
            settings.value.copy(
                reminderHour = hour,
                reminderMinute = minute
            )
        )
        ReminderScheduler.schedule(getApplication())
    }

    fun scheduleReminder() {
        ReminderScheduler.schedule(getApplication())
    }

    fun showTestNotification() {
        ReminderScheduler.showTestNotification(getApplication())
    }

    fun settingsSnapshot(): AppSettings = settings.value

    override fun onCleared() {
        wearSyncManager?.stop()
        super.onCleared()
    }
}
