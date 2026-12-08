package ru.moodly.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime

class MoodRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("moodly_store", Context.MODE_PRIVATE)

    private val _entries = MutableStateFlow(readEntries())
    val entries: StateFlow<List<MoodEntry>> = _entries.asStateFlow()

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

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

    fun delete(id: String) {
        val updated = _entries.value.filterNot { it.id == id }
        _entries.value = updated
        writeEntries(updated)
    }

    fun clearAll() {
        _entries.value = emptyList()
        writeEntries(emptyList())
    }

    fun updateSettings(settings: AppSettings) {
        _settings.value = settings
        prefs.edit()
            .putBoolean("reminder_enabled", settings.reminderEnabled)
            .putInt("reminder_hour", settings.reminderHour)
            .putInt("reminder_minute", settings.reminderMinute)
            .apply()
    }

    /**
     * Adds believable example data for the last six weeks. It only fills dates that
     * do not have an entry yet, so it is safe to use after a few real check-ins.
     */
    fun seedDemoData() {
        val existingDates = _entries.value.map { it.date }.toSet()
        val entries = _entries.value.toMutableList()
        val today = LocalDate.now()
        val positive = listOf(
            "Радость", "Спокойствие", "Благодарность", "Уверенность", "Вдохновение",
            "Удовлетворение", "Надежда", "Любопытство", "Гармония", "Воодушевление"
        )
        val difficult = listOf(
            "Тревога", "Усталость", "Раздражение", "Грусть", "Беспокойство",
            "Стресс", "Апатия", "Одиночество", "Смущение", "Подавленность"
        )
        val goodReasons = listOf(
            "Сон", "Упражнение", "Друзья", "Хобби", "Семья", "Улицы", "Музыка", "Отдых"
        )
        val hardReasons = listOf(
            "Работа", "Сон", "Деньги", "Школа", "Погода", "Будущее", "Новости"
        )
        val notesGood = listOf(
            "Хороший день: успел(а) сделать важное и выдохнуть.",
            "Провёл(а) время с близкими — стало тепло.",
            "Много света и движения, внутри спокойно.",
            "Получилось заняться любимым делом.",
            ""
        )
        val notesBad = listOf(
            "Слишком много задач и мало сна.",
            "Тревожно из-за неопределённости.",
            "День был перегружен встречами.",
            "Не хватило тишины и отдыха.",
            ""
        )

        val pattern = intArrayOf(
            4, 3, 5, 2, 4, 4, 3, 5, 4, 2, 3, 4, 5, 3,
            4, 2, 4, 5, 4, 3, 4, 5, 4, 3, 4, 5, 4, 4
        )
        for (daysAgo in 45 downTo 0) {
            val date = today.minusDays(daysAgo.toLong())
            if (date in existingDates) continue
            val day = date.dayOfMonth
            var score = pattern[(day - 1) % pattern.size]
            if (date == today) score = 4
            if (day % 13 == 0) score = 1
            val isGood = score >= 4
            val emotions = if (isGood) {
                listOf(positive[(day * 3) % positive.size], positive[(day * 5 + 2) % positive.size])
                    .distinct()
            } else {
                listOf(difficult[(day * 3) % difficult.size], difficult[(day * 4 + 1) % difficult.size])
                    .distinct()
            }
            val reasons = if (isGood) {
                listOf(goodReasons[(day * 2) % goodReasons.size], goodReasons[(day * 3 + 1) % goodReasons.size])
                    .distinct()
            } else {
                listOf(hardReasons[(day * 2) % hardReasons.size], hardReasons[(day * 3 + 2) % hardReasons.size])
                    .distinct()
            }
            entries += MoodEntry(
                date = date,
                moodScore = score,
                emotions = emotions,
                reasons = reasons,
                note = if (isGood) notesGood[day % notesGood.size] else notesBad[day % notesBad.size],
                createdAt = date.atTime(LocalTime.of(19, 30)).atZone(java.time.ZoneId.systemDefault())
                    .toInstant().toEpochMilli(),
                time = LocalTime.of(19, 30)
            )
        }
        val updated = entries.sortedWith(chronological)
        _entries.value = updated
        writeEntries(updated)
    }

    private fun readEntries(): List<MoodEntry> {
        val raw = prefs.getString("entries", null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val json = array.getJSONObject(i)
                    val date = LocalDate.parse(json.getString("date"))
                    val moodScore = json.getInt("mood")
                    val createdAt = json.optLong("createdAt")
                    val time = runCatching { LocalTime.parse(json.getString("time")) }
                        .getOrDefault(LocalTime.of(20, 0))
                    add(
                        MoodEntry(
                            date = date,
                            moodScore = moodScore,
                            emotions = json.optJSONArray("emotions").toStringList(),
                            reasons = json.optJSONArray("reasons").toStringList(),
                            note = json.optString("note"),
                            createdAt = createdAt,
                            time = time,
                            id = json.optString("id").ifBlank { "legacy-$date" }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun writeEntries(entries: List<MoodEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("date", entry.date.toString())
                    put("mood", entry.moodScore)
                    put("emotions", JSONArray(entry.emotions))
                    put("reasons", JSONArray(entry.reasons))
                    put("note", entry.note)
                    put("createdAt", entry.createdAt)
                    put("time", entry.time.toString())
                }
            )
        }
        prefs.edit().putString("entries", array.toString()).apply()
    }

    private fun readSettings(): AppSettings {
        return AppSettings(
            reminderEnabled = prefs.getBoolean("reminder_enabled", true),
            reminderHour = prefs.getInt("reminder_hour", 20),
            reminderMinute = prefs.getInt("reminder_minute", 0)
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) add(getString(i))
        }
    }
}
