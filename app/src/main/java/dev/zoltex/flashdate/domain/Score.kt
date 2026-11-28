package dev.zoltex.flashdate.domain

import java.time.LocalDate
import kotlin.math.exp
import kotlin.math.roundToInt

object Score {
    const val PROXIMITY_MAX = 70.0
    const val YEAR_BONUS = 20
    const val MONTH_BONUS = 10

    fun proximity(ageDays: Long, gapDays: Long): Double {
        val tolerance = (ageDays * 0.3).coerceIn(60.0, 1460.0)
        return PROXIMITY_MAX * exp(-gapDays / tolerance)
    }

    fun bonus(truth: LocalDate, guess: LocalDate): Int =
        (if (truth.year == guess.year) YEAR_BONUS else 0) + (if (truth.month == guess.month) MONTH_BONUS else 0)

    fun penalty(attempt: Int): Double = when (attempt) {
        1 -> 1.0
        2 -> 0.85
        else -> 0.7
    }

    fun of(truth: LocalDate, guess: LocalDate, ageDays: Long, attempt: Int): Int {
        if (truth == guess) return 100
        val raw = proximity(ageDays, Dates.gapDays(truth, guess)) + bonus(truth, guess)
        return (raw * penalty(attempt)).roundToInt().coerceIn(0, 99)
    }
}
