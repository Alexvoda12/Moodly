package ru.moodly.wear

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import ru.moodly.wear.data.Mood
import ru.moodly.wear.data.MoodEntry
import ru.moodly.wear.data.WearMoodRepository
import ru.moodly.wear.sync.WearSyncManager
import java.time.LocalDate
import java.time.LocalTime

class WearViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WearMoodRepository(application)
    private val syncManager = runCatching {
        WearSyncManager(application, repository)
    }.getOrNull()

    val entries = repository.entries
    val phoneConnected = syncManager?.phoneConnected ?: MutableStateFlow(false)
    val lastSync = syncManager?.lastSync ?: MutableStateFlow(0L)

    init {
        runCatching { syncManager?.start() }
    }

    fun saveEntry(mood: Mood, emotions: List<String>, reasons: List<String>) {
        val today = LocalDate.now()
        val existing = repository.entryFor(today)
        val entry = MoodEntry(
            date = today,
            moodScore = mood.score,
            emotions = emotions.ifEmpty { existing?.emotions ?: emptyList() },
            reasons = reasons.ifEmpty { existing?.reasons ?: emptyList() },
            note = existing?.note ?: "",
            createdAt = System.currentTimeMillis(),
            time = LocalTime.now()
        )
        repository.upsert(entry)
        syncManager?.publishEntry(entry)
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
