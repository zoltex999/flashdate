package dev.zoltex.flashdate.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import kotlin.math.pow
import kotlin.random.Random

class DrawTest {
    private val today = LocalDate.of(2026, 11, 28)

    private fun photo(id: Long, date: LocalDate) = IndexedPhoto(id, date.atTime(12, 0), 4000, 3000, id, 1, "Camera")

    @Test
    fun baseWeightGrowsWithAgeAndCapsAtForty() {
        assertEquals(1.0, Draw.baseWeight(90), 1e-9)
        assertEquals(2.0.pow(0.6), Draw.baseWeight(180), 1e-9)
        assertEquals(40.0.pow(0.6), Draw.baseWeight(3600), 1e-9)
        assertEquals(40.0.pow(0.6), Draw.baseWeight(20000), 1e-9)
    }

    @Test
    fun sameMonthAndYearAsRecentGameIsQuartered() {
        val target = photo(1, LocalDate.of(2020, 3, 10))
        val base = Draw.weight(target, today, emptyList())
        val recent = listOf(PlayedGame(9, LocalDate.of(2018, 1, 1)), PlayedGame(8, LocalDate.of(2020, 3, 25)))
        assertEquals(base * 0.25, Draw.weight(target, today, recent), 1e-9)
    }

    @Test
    fun monthMatchOlderThanTenGamesIsIgnored() {
        val target = photo(1, LocalDate.of(2020, 3, 10))
        val base = Draw.weight(target, today, emptyList())
        val recent = List(10) { PlayedGame(100L + it, LocalDate.of(2015, 1, 1)) } + PlayedGame(8, LocalDate.of(2020, 3, 25))
        assertEquals(base, Draw.weight(target, today, recent), 1e-9)
    }

    @Test
    fun sameYearAsPreviousGameIsHalved() {
        val target = photo(1, LocalDate.of(2020, 3, 10))
        val base = Draw.weight(target, today, emptyList())
        val recent = listOf(PlayedGame(9, LocalDate.of(2020, 11, 2)))
        assertEquals(base * 0.5, Draw.weight(target, today, recent), 1e-9)
    }

    @Test
    fun photoPlayedInLastTwentyGamesIsReduced() {
        val target = photo(1, LocalDate.of(2020, 3, 10))
        val base = Draw.weight(target, today, emptyList())
        val recent = listOf(PlayedGame(9, LocalDate.of(2016, 6, 1))) +
            List(5) { PlayedGame(100L + it, LocalDate.of(2015, 1, 1)) } +
            PlayedGame(1, LocalDate.of(2020, 3, 10))
        assertEquals(base * 0.25 * 0.3, Draw.weight(target, today, recent), 1e-9)
    }

    @Test
    fun previousPhotoHasZeroWeight() {
        val target = photo(1, LocalDate.of(2020, 3, 10))
        assertEquals(0.0, Draw.weight(target, today, listOf(PlayedGame(1, target.date))), 0.0)
    }

    @Test
    fun neverDrawsTheSamePhotoTwiceInARow() {
        val photos = listOf(photo(1, LocalDate.of(2019, 1, 1)), photo(2, LocalDate.of(2021, 7, 1)), photo(3, LocalDate.of(2015, 4, 1)))
        val random = Random(42)
        var recent = emptyList<PlayedGame>()
        repeat(2000) {
            val picked = Draw.pick(photos, recent, today, random)!!
            assertNotEquals(recent.firstOrNull()?.photoId, picked.id)
            recent = (listOf(PlayedGame(picked.id, picked.date)) + recent).take(20)
        }
    }

    @Test
    fun noCandidateWhenOnlyThePreviousPhotoRemains() {
        val only = photo(1, LocalDate.of(2019, 1, 1))
        assertNull(Draw.pick(listOf(only), listOf(PlayedGame(1, only.date)), today, Random(1)))
    }
}
