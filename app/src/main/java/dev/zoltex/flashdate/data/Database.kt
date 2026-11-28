package dev.zoltex.flashdate.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import dev.zoltex.flashdate.domain.GameRecord
import dev.zoltex.flashdate.domain.IndexedPhoto
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey val id: Long,
    val modified: Long,
    val eligible: Boolean,
    val takenAt: Long,
    val width: Int,
    val height: Int,
    val dHash: Long,
    val bucketId: Long,
    val bucketName: String,
)

data class PhotoStamp(val id: Long, val modified: Long)

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val photoId: Long,
    val trueDate: Long,
    val guesses: String,
    val keptAttempt: Int,
    val score: Int,
    val gapDays: Long,
    val playedAt: Long,
)

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photos WHERE eligible = 1")
    fun observeEligible(): Flow<List<PhotoEntity>>

    @Query("SELECT id, modified FROM photos")
    suspend fun stamps(): List<PhotoStamp>

    @Upsert
    suspend fun upsert(photos: List<PhotoEntity>)

    @Query("DELETE FROM photos WHERE id IN (:ids)")
    suspend fun delete(ids: List<Long>)
}

@Dao
interface GameDao {
    @Insert
    suspend fun insert(game: GameEntity)

    @Query("SELECT * FROM games ORDER BY playedAt DESC")
    fun observeAll(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games ORDER BY playedAt DESC LIMIT 20")
    suspend fun recent(): List<GameEntity>

    @Query("DELETE FROM games")
    suspend fun clear()
}

@Database(entities = [PhotoEntity::class, GameEntity::class], version = 1, exportSchema = false)
abstract class FlashdateDatabase : RoomDatabase() {
    abstract fun photos(): PhotoDao
    abstract fun games(): GameDao
}

fun PhotoEntity.toDomain() = IndexedPhoto(
    id = id,
    takenAt = LocalDateTime.ofEpochSecond(takenAt, 0, ZoneOffset.UTC),
    width = width,
    height = height,
    dHash = dHash,
    bucketId = bucketId,
    bucketName = bucketName,
)

fun GameEntity.toDomain() = GameRecord(
    id = id,
    photoId = photoId,
    trueDate = LocalDate.ofEpochDay(trueDate),
    guesses = guesses.split(",").filter { it.isNotEmpty() }.map { LocalDate.ofEpochDay(it.toLong()) },
    keptAttempt = keptAttempt,
    score = score,
    gapDays = gapDays,
    playedAt = playedAt,
)

fun GameRecord.toEntity() = GameEntity(
    photoId = photoId,
    trueDate = trueDate.toEpochDay(),
    guesses = guesses.joinToString(",") { it.toEpochDay().toString() },
    keptAttempt = keptAttempt,
    score = score,
    gapDays = gapDays,
    playedAt = playedAt,
)
