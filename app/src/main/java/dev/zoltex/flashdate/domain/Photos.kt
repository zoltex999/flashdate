package dev.zoltex.flashdate.domain

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

data class IndexedPhoto(
    val id: Long,
    val takenAt: LocalDateTime,
    val width: Int,
    val height: Int,
    val dHash: Long,
    val bucketId: Long,
    val bucketName: String,
) {
    val date: LocalDate get() = takenAt.toLocalDate()
    val pixels: Long get() = width.toLong() * height
}

data class Album(val bucketId: Long, val name: String, val count: Int)

object Curation {
    const val MOMENT_SECONDS = 600L
    const val DUPLICATE_DISTANCE = 8

    fun curate(photos: List<IndexedPhoto>): List<IndexedPhoto> = dropDuplicates(moments(photos))

    fun moments(photos: List<IndexedPhoto>): List<IndexedPhoto> {
        val result = ArrayList<IndexedPhoto>()
        var best: IndexedPhoto? = null
        var previous: LocalDateTime? = null
        for (photo in photos.sortedBy { it.takenAt }) {
            val current = best
            if (current != null && previous != null && Duration.between(previous, photo.takenAt).seconds < MOMENT_SECONDS) {
                if (photo.pixels > current.pixels) best = photo
            } else {
                if (current != null) result += current
                best = photo
            }
            previous = photo.takenAt
        }
        best?.let { result += it }
        return result
    }

    fun dropDuplicates(photos: List<IndexedPhoto>): List<IndexedPhoto> =
        photos.groupBy { it.date }.values.flatMap { day ->
            val kept = ArrayList<IndexedPhoto>()
            for (photo in day.sortedByDescending { it.pixels }) {
                if (kept.none { hamming(it.dHash, photo.dHash) <= DUPLICATE_DISTANCE }) kept += photo
            }
            kept
        }.sortedBy { it.takenAt }

    fun hamming(a: Long, b: Long): Int = java.lang.Long.bitCount(a xor b)

    fun dHash(gray: IntArray): Long {
        require(gray.size == 72)
        var hash = 0L
        for (y in 0 until 8) {
            for (x in 0 until 8) {
                val bit = if (gray[y * 9 + x] > gray[y * 9 + x + 1]) 1L else 0L
                hash = (hash shl 1) or bit
            }
        }
        return hash
    }
}

data class Pool(
    val photos: List<IndexedPhoto>,
    val albums: List<Album>,
    val firstYear: Int,
    val medianYear: Int,
) {
    companion object {
        val EMPTY = Pool(emptyList(), emptyList(), LocalDate.now().year, LocalDate.now().year)

        fun build(photos: List<IndexedPhoto>, minAgeMonths: Int, excluded: Set<Long>, today: LocalDate): Pool {
            val limit = today.minusMonths(minAgeMonths.toLong())
            val old = photos.filter { !it.date.isAfter(limit) }
            val all = Curation.curate(old)
            val albums = all.groupBy { it.bucketId }
                .map { (id, list) -> Album(id, list.first().bucketName, list.size) }
                .sortedByDescending { it.count }
            val pool = if (excluded.isEmpty()) all else Curation.curate(old.filter { it.bucketId !in excluded })
            val years = pool.map { it.date.year }.sorted()
            return Pool(
                photos = pool,
                albums = albums,
                firstYear = years.firstOrNull() ?: today.year,
                medianYear = if (years.isEmpty()) today.year else years[years.size / 2],
            )
        }
    }
}
