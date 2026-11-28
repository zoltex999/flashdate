package dev.zoltex.flashdate.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Prefs(
    val minAgeStep: Int = 1,
    val vibrations: Boolean = true,
    val hints: Boolean = true,
    val excludedBuckets: Set<Long> = emptySet(),
    val asked: Boolean = false,
    val limitedAccepted: Boolean = false,
) {
    val minAgeMonths: Int get() = MIN_AGE_MONTHS[minAgeStep]
    val minAgeLabel: String get() = MIN_AGE_LABELS[minAgeStep]

    companion object {
        val MIN_AGE_MONTHS = listOf(1, 3, 6, 12, 24)
        val MIN_AGE_LABELS = listOf("1 MOIS", "3 MOIS", "6 MOIS", "1 AN", "2 ANS")
    }
}

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("flashdate", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state: StateFlow<Prefs> = _state.asStateFlow()

    fun update(transform: (Prefs) -> Prefs) {
        val next = transform(_state.value)
        prefs.edit {
            putInt("minAgeStep", next.minAgeStep)
            putBoolean("vibrations", next.vibrations)
            putBoolean("hints", next.hints)
            putStringSet("excludedBuckets", next.excludedBuckets.map(Long::toString).toSet())
            putBoolean("asked", next.asked)
            putBoolean("limitedAccepted", next.limitedAccepted)
        }

        _state.value = next
    }

    fun reset() = update { Prefs(asked = it.asked, limitedAccepted = it.limitedAccepted) }

    private fun read() = Prefs(
        minAgeStep = prefs.getInt("minAgeStep", 1).coerceIn(0, Prefs.MIN_AGE_MONTHS.lastIndex),
        vibrations = prefs.getBoolean("vibrations", true),
        hints = prefs.getBoolean("hints", true),
        excludedBuckets = prefs.getStringSet("excludedBuckets", emptySet()).orEmpty().mapNotNull(String::toLongOrNull).toSet(),
        asked = prefs.getBoolean("asked", false),
        limitedAccepted = prefs.getBoolean("limitedAccepted", false),
    )
}
