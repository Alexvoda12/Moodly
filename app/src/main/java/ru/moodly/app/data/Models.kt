package ru.moodly.app.data

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class Mood(val score: Int, val title: String, val shortTitle: String, val description: String) {
    GREAT(5, "Отлично!", "Отлично", "Прилив сил и радости"),
    GOOD(4, "Хорошо", "Хорошо", "Спокойно и приятно"),
    OKAY(3, "Неплохо", "Неплохо", "Ровно, без ярких эмоций"),
    BAD(2, "Плохое", "Плохо", "Тяжело и тревожно"),
    AWFUL(1, "Ужасное", "Ужасно", "Совсем нет сил");

    companion object {
        fun fromScore(score: Int): Mood = entries.firstOrNull { it.score == score } ?: OKAY
    }
}

data class MoodEntry(
    val date: LocalDate,
    val moodScore: Int,
    val emotions: List<String>,
    val reasons: List<String>,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val time: LocalTime = LocalTime.now(),
    val id: String = UUID.randomUUID().toString()
) {
    val mood: Mood get() = Mood.fromScore(moodScore)
}

data class AppSettings(
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0
)

object Emotions {
    val all = listOf(
        "Спокойствие", "Гармония", "Расслабленность", "Равнодушие", "Облегчение",
        "Удовлетворение", "Умиротворение", "Радость", "Надежда", "Изумление",
        "Уверенность", "Счастье", "Страсть", "Энтузиазм", "Воодушевление",
        "Смелость", "Гордость", "Любопытство", "Благодарность", "Вдохновение",
        "Грусть", "Злость", "Раздражение", "Беспокойство", "Испуг", "Отвращение",
        "Ревность", "Вина", "Смущение", "Разочарование", "Стресс", "Безысходность",
        "Одиночество", "Усталость", "Подавленность", "Тревога", "Апатия", "Скука"
    )
}

object Reasons {
    val groups = listOf(
        "Благополучие" to listOf("Здоровье", "Сон", "Упражнение", "Пища", "Энергия"),
        "Радости" to listOf("Хобби", "Творчество", "Отдых", "Музыка", "Домашнее животное"),
        "Люди" to listOf("Личность", "Партнёр", "Семья", "Друзья", "Коллеги", "Свидания"),
        "Жизнь" to listOf("Работа", "Школа", "Дом", "Деньги", "Будущее"),
        "Вокруг" to listOf("Улицы", "Поездка", "Погода", "Новости", "Соцсети"),
        "Другое" to listOf("Сложно сказать", "Всё сразу")
    )

    val all: List<String> = groups.flatMap { it.second }
}
