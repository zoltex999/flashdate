package dev.zoltex.flashdate.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class CurationTest {
    private fun photo(id: Long, at: LocalDateTime, width: Int = 4000, hash: Long = id * 0x0F0F0F0F0F0FL) =
        IndexedPhoto(id, at, width, 3000, hash, 1, "Camera")

    private val noon = LocalDateTime.of(2020, 5, 10, 12, 0)

    @Test
    fun photosLessThanTenMinutesApartFormOneMoment() {
        val photos = listOf(photo(1, noon), photo(2, noon.plusMinutes(5)), photo(3, noon.plusMinutes(14)))
        assertEquals(1, Curation.moments(photos).size)
    }

    @Test
    fun tenMinutesApartStartsANewMoment() {
        val photos = listOf(photo(1, noon), photo(2, noon.plusMinutes(10)))
        assertEquals(listOf(1L, 2L), Curation.moments(photos).map { it.id })
    }

    @Test
    fun momentKeepsHighestResolution() {
        val photos = listOf(photo(1, noon, 2000), photo(2, noon.plusMinutes(2), 6000), photo(3, noon.plusMinutes(4), 3000))
        assertEquals(listOf(2L), Curation.moments(photos).map { it.id })
    }

    @Test
    fun hammingCountsDifferentBits() {
        assertEquals(0, Curation.hamming(0x1234L, 0x1234L))
        assertEquals(8, Curation.hamming(0L, 0xFFL))
        assertEquals(64, Curation.hamming(0L, -1L))
    }

    @Test
    fun nearDuplicatesOfSameDayAreDropped() {
        val a = photo(1, noon, 4000, 0L)
        val b = photo(2, noon.plusHours(2), 5000, 0xFFL)
        assertEquals(listOf(2L), Curation.dropDuplicates(listOf(a, b)).map { it.id })
    }

    @Test
    fun distanceNineIsNotADuplicate() {
        val a = photo(1, noon, 4000, 0L)
        val b = photo(2, noon.plusHours(2), 5000, 0x1FFL)
        assertEquals(2, Curation.dropDuplicates(listOf(a, b)).size)
    }

    @Test
    fun identicalHashesOnDifferentDaysAreKept() {
        val a = photo(1, noon, 4000, 0L)
        val b = photo(2, noon.plusDays(1), 4000, 0L)
        assertEquals(2, Curation.dropDuplicates(listOf(a, b)).size)
    }

    @Test
    fun dHashComparesHorizontalNeighbours() {
        val falling = IntArray(72) { 255 - (it % 9) * 20 }
        val rising = IntArray(72) { (it % 9) * 20 }
        assertEquals(-1L, Curation.dHash(falling))
        assertEquals(0L, Curation.dHash(rising))
    }
}
