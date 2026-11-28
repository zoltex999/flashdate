package dev.zoltex.flashdate.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.abs

enum class Verdict { TOO_EARLY, TOO_LATE, EXACT }

data class WheelDate(val day: Int, val month: Int, val year: Int) {
    fun toDate(): LocalDate = LocalDate.of(year, month, Dates.clampDay(day, month, year))
}

object Dates {
    fun daysInMonth(year: Int, month: Int): Int = YearMonth.of(year, month).lengthOfMonth()

    fun clampDay(day: Int, month: Int, year: Int): Int = day.coerceIn(1, daysInMonth(year, month))

    fun gapDays(a: LocalDate, b: LocalDate): Long = abs(ChronoUnit.DAYS.between(a, b))

    fun ageDays(taken: LocalDate, today: LocalDate): Long = ChronoUnit.DAYS.between(taken, today)

    fun verdict(guess: LocalDate, truth: LocalDate): Verdict = when {
        guess.isBefore(truth) -> Verdict.TOO_EARLY
        guess.isAfter(truth) -> Verdict.TOO_LATE
        else -> Verdict.EXACT
    }
}
