package dev.zoltex.flashdate.domain

import kotlin.math.exp
import kotlin.math.roundToInt

object Score {
    fun base(ageDays: Long, gapDays: Long): Int {
        val tolerance = (ageDays * 0.15).coerceIn(30.0, 730.0)
        return (100 * exp(-gapDays / tolerance)).roundToInt()
    }

    fun penalty(attempt: Int): Double = when (attempt) {
        1 -> 1.0
        2 -> 0.85
        else -> 0.7
    }

    fun of(ageDays: Long, gapDays: Long, attempt: Int): Int {
        if (gapDays == 0L) return 100
        return (base(ageDays, gapDays) * penalty(attempt)).roundToInt().coerceIn(0, 100)
    }
}
