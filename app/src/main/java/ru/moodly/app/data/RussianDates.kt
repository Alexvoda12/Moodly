package ru.moodly.app.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

object RussianDates {
    val monthsNominative = listOf(
        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )
    val monthsGenitive = listOf(
        "января", "февраля", "марта", "апреля", "мая", "июня",
        "июля", "августа", "сентября", "октября", "ноября", "декабря"
    )
    val weekdaysShort = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    val weekdaysNominative = listOf(
        "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"
    )

    fun monthTitle(month: YearMonth): String = "${monthsNominative[month.monthValue - 1]} ${month.year}"

    fun monthWithYear(month: YearMonth): String =
        "${monthsNominative[month.monthValue - 1].lowercase()} ${month.year}"

    fun dayMonth(date: LocalDate): String = "${date.dayOfMonth} ${monthsGenitive[date.monthValue - 1]}"

    fun dayMonthWithWeekday(date: LocalDate): String =
        "${weekdaysShort[date.dayOfWeek.value - 1]}, ${date.dayOfMonth} ${monthsGenitive[date.monthValue - 1]}"

    fun weekdayName(date: LocalDate): String =
        weekdaysNominative[date.dayOfWeek.value - 1]

    fun todayHeader(date: LocalDate): String =
        "${weekdayName(date).uppercase()}, ${date.dayOfMonth} ${monthsGenitive[date.monthValue - 1].uppercase()}"

    fun relativeDay(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
        today -> "Сегодня"
        today.minusDays(1) -> "Вчера"
        today.minusDays(2) -> "Позавчера"
        else -> dayMonth(date)
    }

    fun weekDates(date: LocalDate): List<LocalDate> {
        val monday = date.minusDays((date.dayOfWeek.value - 1).toLong())
        return (0L..6L).map { monday.plusDays(it) }
    }

    fun daysInMonth(month: YearMonth): List<LocalDate> =
        (1..month.lengthOfMonth()).map { month.atDay(it) }

    fun leadingEmptyDays(month: YearMonth): Int =
        month.atDay(1).dayOfWeek.value - 1

    fun pluralDays(count: Int): String = plural(count, "день", "дня", "дней")

    fun pluralEntries(count: Int): String = plural(count, "отметка", "отметки", "отметок")

    fun pluralCheckins(count: Int): String = plural(count, "check-in", "check-in", "check-in")

    fun plural(count: Int, one: String, few: String, many: String): String {
        val n = kotlin.math.abs(count) % 100
        if (n in 11..14) return many
        return when (n % 10) {
            1 -> one
            2, 3, 4 -> few
            else -> many
        }
    }

    fun dayLetter(day: DayOfWeek): String = weekdaysShort[day.value - 1].take(1)
}
