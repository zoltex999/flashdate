package dev.zoltex.flashdate.data

import android.content.Context
import androidx.room.Room
import dev.zoltex.flashdate.domain.Draw
import dev.zoltex.flashdate.domain.GameRecord
import dev.zoltex.flashdate.domain.IndexedPhoto
import dev.zoltex.flashdate.domain.PlayedGame
import dev.zoltex.flashdate.domain.Pool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.random.Random

class Flashdate(context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val database = Room.databaseBuilder(context, FlashdateDatabase::class.java, "flashdate.db").build()
    val settings = SettingsStore(context)
    val indexer = MediaIndexer(context, database.photos())

    private val indexed: StateFlow<List<IndexedPhoto>> = database.photos().observeEligible()
        .map { rows -> rows.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    val pool: StateFlow<Pool> = combine(indexed, settings.state) { photos, prefs -> photos to prefs }
        .conflate()
        .map { (photos, prefs) -> Pool.build(photos, prefs.minAgeMonths, prefs.excludedBuckets, LocalDate.now()) }
        .stateIn(scope, SharingStarted.Eagerly, Pool.EMPTY)

    val games: StateFlow<List<GameRecord>> = database.games().observeAll()
        .map { rows -> rows.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    init {
        indexer.watch(scope)
    }

    fun refresh() {
        scope.launch { indexer.sync() }
    }

    fun countFor(months: Int): Int =
        Pool.build(indexed.value, months, settings.state.value.excludedBuckets, LocalDate.now()).photos.size

    suspend fun nextPhoto(): IndexedPhoto? = withContext(Dispatchers.Default) {
        val recent = database.games().recent().map { PlayedGame(it.photoId, LocalDate.ofEpochDay(it.trueDate)) }
        val today = LocalDate.now()
        var candidates = pool.value.photos
        var photo = Draw.pick(candidates, recent, today, Random.Default)
        while (photo != null && !isReadable(photo.id)) {
            val missing = photo.id
            forget(missing)
            candidates = candidates.filter { it.id != missing }
            photo = Draw.pick(candidates, recent, today, Random.Default)
        }
        photo
    }

    suspend fun isReadable(id: Long): Boolean = withContext(Dispatchers.IO) { indexer.isReadable(id) }

    suspend fun forget(id: Long) = database.photos().delete(listOf(id))

    suspend fun save(game: GameRecord) = database.games().insert(game.toEntity())

    suspend fun eraseAll() {
        database.games().clear()
        settings.reset()
    }
}
