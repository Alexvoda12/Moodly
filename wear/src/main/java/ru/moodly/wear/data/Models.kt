package ru.moodly.wear.data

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
    val all = listOf(
        "Здоровье", "Сон", "Упражнение", "Пища", "Энергия",
        "Хобби", "Творчество", "Отдых", "Музыка", "Домашнее животное",
        "Личность", "Партнёр", "Семья", "Друзья", "Коллеги", "Свидания",
        "Работа", "Школа", "Дом", "Деньги", "Будущее",
        "Улицы", "Поездка", "Погода", "Новости", "Соцсети",
        "Сложно сказать", "Всё сразу"
    )
}
