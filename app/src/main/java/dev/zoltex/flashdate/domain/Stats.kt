package dev.zoltex.flashdate.domain

import java.time.LocalDate
import kotlin.math.roundToInt

data class GameRecord(
    val id: Long,
    val photoId: Long,
    val trueDate: LocalDate,
    val guesses: List<LocalDate>,
    val keptAttempt: Int,
    val score: Int,
    val gapDays: Long,
    val playedAt: Long,
)

data class StatsSummary(
    val average: Int,
    val games: Int,
    val best: Int,
    val medianGap: Long,
    val buckets: List<Int>,
    val bestYears: List<Pair<Int, Int>>,
)

object Stats {
    val BUCKET_LABELS = listOf("90+", "70", "50", "30", "0")

    fun of(games: List<GameRecord>): StatsSummary {
        val buckets = IntArray(5)
        games.forEach { buckets[bucket(it.score)]++ }
        val gaps = games.map { it.gapDays }.sorted()
        val bestYears = games.groupBy { it.trueDate.year }
            .filterValues { it.size >= 2 }
            .map { (year, list) -> year to list.map { it.score }.average().roundToInt() }
            .sortedByDescending { it.second }
            .take(4)
        return StatsSummary(
            average = if (games.isEmpty()) 0 else games.map { it.score }.average().roundToInt(),
            games = games.size,
            best = games.maxOfOrNull { it.score } ?: 0,
            medianGap = if (gaps.isEmpty()) 0 else gaps[gaps.size / 2],
            buckets = buckets.toList(),
            bestYears = bestYears,
        )
    }

    fun bucket(score: Int): Int = when {
        score >= 90 -> 0
        score >= 70 -> 1
        score >= 50 -> 2
        score >= 30 -> 3
        else -> 4
    }
}
