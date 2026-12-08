package ru.moodly.app.data

import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import kotlin.math.roundToInt

object Stats {

    fun currentStreak(entries: List<MoodEntry>, today: LocalDate = LocalDate.now()): Int {
        val dates = entries.map { it.date }.toSet()
        var cursor = if (today in dates) today else today.minusDays(1)
        var count = 0
        while (cursor in dates) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    fun forMonth(entries: List<MoodEntry>, month: YearMonth): List<MoodEntry> =
        entries
            .filter { YearMonth.from(it.date) == month }
            .sortedWith(compareBy<MoodEntry> { it.date }.thenBy { it.time })

    fun average(entries: List<MoodEntry>): Float {
        if (entries.isEmpty()) return 0f
        return entries.sumOf { it.moodScore }.toFloat() / entries.size
    }

    fun averageText(entries: List<MoodEntry>): String {
        if (entries.isEmpty()) return "—"
        return String.format(Locale.getDefault(), "%.1f", average(entries))
    }

    fun averageMood(entries: List<MoodEntry>): Mood? {
        if (entries.isEmpty()) return null
        return Mood.fromScore(average(entries).roundToInt().coerceIn(1, 5))
    }

    fun countItems(items: List<String>): List<Pair<String, Int>> {
        if (items.isEmpty()) return emptyList()
        return items.groupingBy { it }.eachCount()
            .entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map { it.key to it.value }
    }

    fun topItems(entries: List<MoodEntry>, selector: (MoodEntry) -> List<String>, limit: Int = 5): List<Pair<String, Int>> =
        countItems(entries.flatMap(selector)).take(limit)

    fun topReasons(entries: List<MoodEntry>, limit: Int = 5): List<Pair<String, Int>> =
        countItems(entries.flatMap { it.reasons }).take(limit)

    fun topEmotions(entries: List<MoodEntry>, limit: Int = 5): List<Pair<String, Int>> =
        countItems(entries.flatMap { it.emotions }).take(limit)

    /**
     * Keeps every option, but puts the ones the user picks most often first.
     * Options with the same count keep their original catalogue order.
     */
    fun orderByFrequency(
        all: List<String>,
        entries: List<MoodEntry>,
        selector: (MoodEntry) -> List<String>
    ): List<String> {
        if (entries.isEmpty()) return all
        val counts = entries.flatMap(selector).groupingBy { it }.eachCount()
        return all.sortedWith(
            compareByDescending<String> { counts[it] ?: 0 }
                .thenBy { all.indexOf(it) }
        )
    }
}
