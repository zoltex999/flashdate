package dev.zoltex.flashdate.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zoltex.flashdate.data.Flashdate
import dev.zoltex.flashdate.domain.Dates
import dev.zoltex.flashdate.domain.GameRecord
import dev.zoltex.flashdate.domain.IndexedPhoto
import dev.zoltex.flashdate.domain.Score
import dev.zoltex.flashdate.domain.Verdict
import dev.zoltex.flashdate.domain.WheelDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class Phase { LOADING, GUESS, AFTER, REVEAL, EMPTY }

data class GameUi(
    val photo: IndexedPhoto? = null,
    val phase: Phase = Phase.LOADING,
    val guesses: List<LocalDate> = emptyList(),
    val verdicts: List<Verdict> = emptyList(),
    val pendingScore: Int = 0,
    val score: Int = 0,
    val keptAttempt: Int = 0,
    val gapDays: Long = 0,
    val wheel: WheelDate = WheelDate(15, 6, LocalDate.now().year),
    val years: IntRange = LocalDate.now().year..LocalDate.now().year,
    val wheelKey: Int = 0,
    val toast: Boolean = false,
) {
    val pips: Int get() = minOf(guesses.size + 1, 3)
}

class GameViewModel(private val flashdate: Flashdate) : ViewModel() {
    private val _ui = MutableStateFlow(GameUi())
    val ui: StateFlow<GameUi> = _ui.asStateFlow()
    private var busy = false
    private var toastJob: Job? = null

    init {
        start()
    }

    fun start() {
        viewModelScope.launch { load(toast = false) }
    }

    fun onWheel(value: WheelDate) {
        _ui.update { it.copy(wheel = value.copy(day = Dates.clampDay(value.day, value.month, value.year))) }
    }

    fun validate() {
        val state = _ui.value
        val photo = state.photo ?: return
        if (state.phase != Phase.GUESS || busy) return
        busy = true
        viewModelScope.launch {
            try {
                if (!flashdate.isReadable(photo.id)) {
                    replaceMissing(photo.id)
                    return@launch
                }
                val guess = state.wheel.toDate()
                val truth = photo.date
                val attempt = state.guesses.size + 1
                val gap = Dates.gapDays(guess, truth)
                val score = Score.of(truth, guess, Dates.ageDays(truth, LocalDate.now()), attempt)
                val next = state.copy(
                    guesses = state.guesses + guess,
                    verdicts = state.verdicts + Dates.verdict(guess, truth),
                    pendingScore = score,
                )
                if (gap == 0L || attempt == 3) finish(next, attempt) else _ui.value = next.copy(phase = Phase.AFTER)
            } finally {
                busy = false
            }
        }
    }

    fun keep() {
        val state = _ui.value
        if (state.phase != Phase.AFTER || busy) return
        busy = true
        viewModelScope.launch {
            try {
                finish(state, state.guesses.size)
            } finally {
                busy = false
            }
        }
    }

    fun retry() {
        _ui.update { if (it.phase == Phase.AFTER) it.copy(phase = Phase.GUESS) else it }
    }

    fun photoMissing() {
        val state = _ui.value
        val photo = state.photo ?: return
        if (state.phase != Phase.GUESS && state.phase != Phase.AFTER) return
        viewModelScope.launch { replaceMissing(photo.id) }
    }

    private suspend fun replaceMissing(id: Long) {
        flashdate.forget(id)
        load(toast = true)
    }

    private suspend fun load(toast: Boolean) {
        val photo = flashdate.nextPhoto()
        if (photo == null) {
            _ui.update { it.copy(phase = Phase.EMPTY) }
            return
        }
        val pool = flashdate.pool.value
        val thisYear = LocalDate.now().year
        _ui.value = GameUi(
            photo = photo,
            phase = Phase.GUESS,
            wheel = WheelDate(15, 6, pool.medianYear),
            years = minOf(pool.firstYear, photo.date.year)..thisYear,
            wheelKey = _ui.value.wheelKey + 1,
            toast = toast,
        )
        if (toast) {
            toastJob?.cancel()
            toastJob = viewModelScope.launch {
                delay(2600)
                _ui.update { it.copy(toast = false) }
            }
        }
    }

    private suspend fun finish(state: GameUi, kept: Int) {
        val photo = state.photo ?: return
        val gap = Dates.gapDays(state.guesses[kept - 1], photo.date)
        flashdate.save(
            GameRecord(
                id = 0,
                photoId = photo.id,
                trueDate = photo.date,
                guesses = state.guesses,
                keptAttempt = kept,
                score = state.pendingScore,
                gapDays = gap,
                playedAt = System.currentTimeMillis(),
            ),
        )
        _ui.value = state.copy(phase = Phase.REVEAL, score = state.pendingScore, keptAttempt = kept, gapDays = gap)
    }
}
