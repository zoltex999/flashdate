package dev.zoltex.flashdate.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DatesTest {
    @Test
    fun dayIsClampedToMonthLength() {
        assertEquals(30, Dates.clampDay(31, 4, 2021))
        assertEquals(15, Dates.clampDay(15, 6, 2021))
        assertEquals(31, Dates.clampDay(31, 12, 2021))
    }

    @Test
    fun februaryFollowsLeapYears() {
        assertEquals(29, Dates.clampDay(31, 2, 2024))
        assertEquals(28, Dates.clampDay(31, 2, 2023))
        assertEquals(28, Dates.clampDay(30, 2, 1900))
        assertEquals(29, Dates.clampDay(30, 2, 2000))
    }

    @Test
    fun wheelDateBuildsClampedDate() {
        assertEquals(LocalDate.of(2023, 2, 28), WheelDate(31, 2, 2023).toDate())
    }

    @Test
    fun verdictComparesTheWholeDate() {
        val truth = LocalDate.of(2019, 8, 14)
        assertEquals(Verdict.TOO_EARLY, Dates.verdict(LocalDate.of(2019, 8, 13), truth))
        assertEquals(Verdict.TOO_EARLY, Dates.verdict(LocalDate.of(2018, 12, 31), truth))
        assertEquals(Verdict.TOO_LATE, Dates.verdict(LocalDate.of(2019, 8, 15), truth))
        assertEquals(Verdict.TOO_LATE, Dates.verdict(LocalDate.of(2019, 9, 1), truth))
        assertEquals(Verdict.EXACT, Dates.verdict(truth, truth))
    }

    @Test
    fun earlierDayButLaterMonthIsTooLate() {
        assertEquals(Verdict.TOO_LATE, Dates.verdict(LocalDate.of(2019, 9, 2), LocalDate.of(2019, 8, 14)))
    }

    @Test
    fun gapIsCountedInCalendarDays() {
        assertEquals(366, Dates.gapDays(LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1)))
        assertEquals(1, Dates.gapDays(LocalDate.of(2024, 3, 1), LocalDate.of(2024, 2, 29)))
    }
}
