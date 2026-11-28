package dev.zoltex.flashdate.domain

import java.time.LocalDate
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

data class PlayedGame(val photoId: Long, val trueDate: LocalDate)

object Draw {
    fun baseWeight(ageDays: Long): Double = min(ageDays / 90.0, 40.0).coerceAtLeast(0.0).pow(0.6)

    fun weight(photo: IndexedPhoto, today: LocalDate, recent: List<PlayedGame>): Double {
        val previous = recent.firstOrNull()
        if (previous?.photoId == photo.id) return 0.0
        val date = photo.date
        var weight = baseWeight(Dates.ageDays(date, today))
        if (recent.take(10).any { it.trueDate.year == date.year && it.trueDate.monthValue == date.monthValue }) weight *= 0.25
        if (previous != null && previous.trueDate.year == date.year) weight *= 0.5
        if (recent.take(20).any { it.photoId == photo.id }) weight *= 0.3
        return weight
    }

    fun pick(candidates: List<IndexedPhoto>, recent: List<PlayedGame>, today: LocalDate, random: Random): IndexedPhoto? {
        val weights = candidates.map { weight(it, today, recent) }
        val total = weights.sum()
        if (total <= 0.0) return null
        var target = random.nextDouble() * total
        for (i in candidates.indices) {
            target -= weights[i]
            if (target < 0 && weights[i] > 0) return candidates[i]
        }
        return candidates.indices.lastOrNull { weights[it] > 0 }?.let(candidates::get)
    }
}
