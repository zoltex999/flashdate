package dev.zoltex.flashdate.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.abs

enum class Hint { LATER, EARLIER, OK }

data class DateHints(val day: Hint, val month: Hint, val year: Hint)

data class WheelDate(val day: Int, val month: Int, val year: Int) {
    fun toDate(): LocalDate = LocalDate.of(year, month, Dates.clampDay(day, month, year))
}

object Dates {
    val MONTHS_SHORT = listOf("JANV.", "FÉVR.", "MARS", "AVR.", "MAI", "JUIN", "JUIL.", "AOÛT", "SEPT.", "OCT.", "NOV.", "DÉC.")
    val MONTHS_LONG = listOf("JANVIER", "FÉVRIER", "MARS", "AVRIL", "MAI", "JUIN", "JUILLET", "AOÛT", "SEPTEMBRE", "OCTOBRE", "NOVEMBRE", "DÉCEMBRE")

    fun daysInMonth(year: Int, month: Int): Int = YearMonth.of(year, month).lengthOfMonth()

    fun clampDay(day: Int, month: Int, year: Int): Int = day.coerceIn(1, daysInMonth(year, month))

    fun gapDays(a: LocalDate, b: LocalDate): Long = abs(ChronoUnit.DAYS.between(a, b))

    fun ageDays(taken: LocalDate, today: LocalDate): Long = ChronoUnit.DAYS.between(taken, today)

    fun hints(guess: LocalDate, truth: LocalDate): DateHints = DateHints(
        day = compare(guess.dayOfMonth, truth.dayOfMonth),
        month = compare(guess.monthValue, truth.monthValue),
        year = compare(guess.year, truth.year),
    )

    fun words(date: LocalDate): List<String> =
        listOf(date.dayOfMonth.toString(), MONTHS_LONG[date.monthValue - 1], date.year.toString())

    private fun compare(guess: Int, truth: Int): Hint = when {
        truth > guess -> Hint.LATER
        truth < guess -> Hint.EARLIER
        else -> Hint.OK
    }
}
