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
    fun eachComponentIsComparedAlone() {
        val truth = LocalDate.of(2019, 8, 14)
        assertEquals(DateHints(Hint.LATER, Hint.OK, Hint.OK), Dates.hints(LocalDate.of(2019, 8, 10), truth))
        assertEquals(DateHints(Hint.EARLIER, Hint.EARLIER, Hint.EARLIER), Dates.hints(LocalDate.of(2020, 9, 20), truth))
        assertEquals(DateHints(Hint.EARLIER, Hint.LATER, Hint.LATER), Dates.hints(LocalDate.of(2018, 1, 30), truth))
        assertEquals(DateHints(Hint.OK, Hint.OK, Hint.OK), Dates.hints(truth, truth))
    }

    @Test
    fun gapIsCountedInCalendarDays() {
        assertEquals(366, Dates.gapDays(LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1)))
        assertEquals(1, Dates.gapDays(LocalDate.of(2024, 3, 1), LocalDate.of(2024, 2, 29)))
    }

    @Test
    fun revealWordsAreUppercaseFrench() {
        assertEquals(listOf("14", "AOÛT", "2019"), Dates.words(LocalDate.of(2019, 8, 14)))
    }
}
