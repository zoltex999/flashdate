package dev.zoltex.flashdate.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreTest {
    @Test
    fun threeMonthsOldPhotoMissedBySevenDaysScores79() {
        assertEquals(79, Score.of(ageDays = 90, gapDays = 7, attempt = 1))
    }

    @Test
    fun oneYearOldPhotoMissedByThirtyDaysScores58() {
        assertEquals(58, Score.of(ageDays = 365, gapDays = 30, attempt = 1))
    }

    @Test
    fun eightYearsOldPhotoMissedByThirtyDaysScores93() {
        assertEquals(93, Score.of(ageDays = 2920, gapDays = 30, attempt = 1))
    }

    @Test
    fun eightYearsOldPhotoMissedByOneYearScores43() {
        assertEquals(43, Score.of(ageDays = 2920, gapDays = 365, attempt = 1))
    }

    @Test
    fun secondAttemptKeeps85Percent() {
        assertEquals(49, Score.of(ageDays = 365, gapDays = 30, attempt = 2))
    }

    @Test
    fun thirdAttemptKeeps70Percent() {
        assertEquals(41, Score.of(ageDays = 365, gapDays = 30, attempt = 3))
    }

    @Test
    fun penaltiesMatchRules() {
        assertEquals(1.0, Score.penalty(1), 0.0)
        assertEquals(0.85, Score.penalty(2), 0.0)
        assertEquals(0.7, Score.penalty(3), 0.0)
    }

    @Test
    fun exactDateAlwaysScores100() {
        assertEquals(100, Score.of(ageDays = 400, gapDays = 0, attempt = 1))
        assertEquals(100, Score.of(ageDays = 400, gapDays = 0, attempt = 3))
    }

    @Test
    fun toleranceIsBoundedBetween30And730Days() {
        assertEquals(37, Score.of(ageDays = 10, gapDays = 30, attempt = 1))
        assertEquals(37, Score.of(ageDays = 20000, gapDays = 730, attempt = 1))
    }

    @Test
    fun hugeGapFallsToZero() {
        assertEquals(0, Score.of(ageDays = 100, gapDays = 5000, attempt = 1))
    }
}
