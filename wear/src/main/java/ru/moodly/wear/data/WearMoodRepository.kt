package ru.moodly.wear.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class WearMoodRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("moodly_store", Context.MODE_PRIVATE)

    private val _entries = MutableStateFlow(readEntries())
    val entries: StateFlow<List<MoodEntry>> = _entries.asStateFlow()

    private val chronological =
        compareBy<MoodEntry> { it.date }.thenBy { it.time }.thenBy { it.createdAt }

    fun entriesFor(date: LocalDate): List<MoodEntry> =
        _entries.value.filter { it.date == date }.sortedWith(chronological)

    /** The latest check-in for a date. Used by the reminder and quick summaries. */
    fun entryFor(date: LocalDate): MoodEntry? = entriesFor(date).lastOrNull()

    fun entryById(id: String): MoodEntry? = _entries.value.firstOrNull { it.id == id }

    fun upsert(entry: MoodEntry) {
        val updated = _entries.value
            .filterNot { it.id == entry.id }
            .plus(entry)
            .sortedWith(chronological)
        _entries.value = updated
        writeEntries(updated)
    }

    /**
     * Merges a snapshot from the phone. Entry ids are the identity, and the newest
     * createdAt wins. Empty details in the newest entry are filled from the older
     * copy so a quick watch check-in does not erase phone notes.
     */
    fun mergeFromPhone(incoming: List<MoodEntry>) {
        if (incoming.isEmpty()) return
        val merged = _entries.value.associateBy { it.id }.toMutableMap()
        incoming.forEach { remote ->
            val local = merged[remote.id]
            if (local == null) {
                merged[remote.id] = remote
            } else {
                val newer = if (remote.createdAt >= local.createdAt) remote else local
                val older = if (newer === remote) local else remote
                merged[remote.id] = newer.copy(
                    emotions = newer.emotions.ifEmpty { older.emotions },
                    reasons = newer.reasons.ifEmpty { older.reasons },
                    note = newer.note.ifBlank { older.note }
                )
            }
        }
        val updated = merged.values.sortedWith(chronological)
        if (updated != _entries.value) {
            _entries.value = updated
            writeEntries(updated)
        }
    }

    fun clearAll() {
        _entries.value = emptyList()
        writeEntries(emptyList())
    }

    private fun readEntries(): List<MoodEntry> {
        val raw = prefs.getString("entries", null) ?: return emptyList()
        return runCatching { MoodJson.parseEntries(raw) }.getOrDefault(emptyList())
    }

    private fun writeEntries(entries: List<MoodEntry>) {
        prefs.edit().putString("entries", MoodJson.entriesToJson(entries)).apply()
    }
}
