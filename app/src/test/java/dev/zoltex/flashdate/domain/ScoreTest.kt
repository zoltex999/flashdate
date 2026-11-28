package dev.zoltex.flashdate.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreTest {
    private fun date(text: String) = LocalDate.parse(text)

    @Test
    fun threeMonthsOldPhotoMissedBySevenDaysInSameMonthScores92() {
        assertEquals(92, Score.of(date("2026-08-14"), date("2026-08-21"), ageDays = 90, attempt = 1))
    }

    @Test
    fun oneYearOldPhotoMissedByThirtyDaysInSameMonthScores83() {
        assertEquals(83, Score.of(date("2025-08-01"), date("2025-08-31"), ageDays = 365, attempt = 1))
    }

    @Test
    fun oneYearOldPhotoMissedByThirtyDaysInOtherMonthScores73() {
        assertEquals(73, Score.of(date("2025-07-20"), date("2025-08-19"), ageDays = 365, attempt = 1))
    }

    @Test
    fun eightYearsOldPhotoMissedByThirtyDays() {
        assertEquals(98, Score.of(date("2018-08-01"), date("2018-08-31"), ageDays = 2920, attempt = 1))
        assertEquals(88, Score.of(date("2018-07-20"), date("2018-08-19"), ageDays = 2920, attempt = 1))
    }

    @Test
    fun eightYearsOldPhotoMissedByOneYear() {
        assertEquals(56, Score.of(date("2018-08-14"), date("2019-08-14"), ageDays = 2920, attempt = 1))
        assertEquals(46, Score.of(date("2019-03-01"), date("2020-02-29"), ageDays = 2920, attempt = 1))
    }

    @Test
    fun monthAndYearBonusesAreIndependent() {
        assertEquals(10, Score.bonus(date("2019-08-14"), date("2023-08-01")))
        assertEquals(20, Score.bonus(date("2019-08-14"), date("2019-02-01")))
        assertEquals(30, Score.bonus(date("2019-08-14"), date("2019-08-30")))
        assertEquals(0, Score.bonus(date("2019-08-14"), date("2021-03-14")))
    }

    @Test
    fun laterAttemptsKeepPenalizedShare() {
        assertEquals(71, Score.of(date("2025-08-01"), date("2025-08-31"), ageDays = 365, attempt = 2))
        assertEquals(58, Score.of(date("2025-08-01"), date("2025-08-31"), ageDays = 365, attempt = 3))
    }

    @Test
    fun penaltiesMatchRules() {
        assertEquals(1.0, Score.penalty(1), 0.0)
        assertEquals(0.85, Score.penalty(2), 0.0)
        assertEquals(0.7, Score.penalty(3), 0.0)
    }

    @Test
    fun exactDateAlwaysScores100() {
        assertEquals(100, Score.of(date("2024-05-03"), date("2024-05-03"), ageDays = 400, attempt = 1))
        assertEquals(100, Score.of(date("2024-05-03"), date("2024-05-03"), ageDays = 400, attempt = 3))
    }

    @Test
    fun nearMissNeverReaches100() {
        assertEquals(99, Score.of(date("2018-08-14"), date("2018-08-15"), ageDays = 2920, attempt = 1))
    }

    @Test
    fun toleranceIsBoundedBetween60And1460Days() {
        assertEquals(42.46, Score.proximity(ageDays = 10, gapDays = 30), 0.01)
        assertEquals(25.75, Score.proximity(ageDays = 20000, gapDays = 1460), 0.01)
    }

    @Test
    fun farOffGuessScoresAlmostNothing() {
        assertEquals(2, Score.of(date("2025-01-10"), date("2026-02-14"), ageDays = 365, attempt = 1))
    }
}
