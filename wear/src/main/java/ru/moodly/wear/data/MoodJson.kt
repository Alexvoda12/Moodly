package ru.moodly.wear.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime

/**
 * The on-watch storage and the Data Layer payload use the same tiny JSON shape as
 * the phone app. Keeping this format identical is what makes sync fast and lossless.
 */
object MoodJson {

    fun entriesToJson(entries: List<MoodEntry>): String {
        val array = JSONArray()
        entries.forEach { array.put(entryToJson(it)) }
        return array.toString()
    }

    fun entryToJson(entry: MoodEntry): JSONObject = JSONObject().apply {
        put("date", entry.date.toString())
        put("mood", entry.moodScore)
        put("emotions", JSONArray(entry.emotions))
        put("reasons", JSONArray(entry.reasons))
        put("note", entry.note)
        put("createdAt", entry.createdAt)
        put("time", entry.time.toString())
    }

    fun parseEntries(raw: String): List<MoodEntry> {
        val array = JSONArray(raw)
        return buildList {
            for (i in 0 until array.length()) {
                runCatching { parseEntry(array.getJSONObject(i)) }
                    .getOrNull()
                    ?.let { add(it) }
            }
        }
    }

    fun parseEntry(raw: String): MoodEntry? =
        runCatching { parseEntry(JSONObject(raw)) }.getOrNull()

    private fun parseEntry(json: JSONObject): MoodEntry = MoodEntry(
        date = LocalDate.parse(json.getString("date")),
        moodScore = json.getInt("mood"),
        emotions = json.optJSONArray("emotions").toStringList(),
        reasons = json.optJSONArray("reasons").toStringList(),
        note = json.optString("note"),
        createdAt = json.optLong("createdAt", 0L),
        time = runCatching { LocalTime.parse(json.optString("time")) }
            .getOrDefault(LocalTime.of(20, 0))
    )

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) add(getString(i))
        }
    }
}
