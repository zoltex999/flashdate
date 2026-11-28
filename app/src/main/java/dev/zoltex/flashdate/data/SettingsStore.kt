package dev.zoltex.flashdate.data

import android.content.Context
import androidx.core.content.edit
import dev.zoltex.flashdate.ui.theme.Language
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Prefs(
    val minAgeStep: Int = 1,
    val vibrations: Boolean = true,
    val hints: Boolean = true,
    val excludedBuckets: Set<Long> = emptySet(),
    val permissionAsked: Boolean = false,
    val limitedAccepted: Boolean = false,
    val language: Language = Language.EN,
    val languageChosen: Boolean = false,
) {
    val minAgeMonths: Int get() = MIN_AGE_MONTHS[minAgeStep]

    companion object {
        val MIN_AGE_MONTHS = listOf(1, 3, 6, 12, 24)

        fun from(stored: Map<String, *>) = Prefs(
            minAgeStep = (stored["minAgeStep"] as? Int ?: 1).coerceIn(0, MIN_AGE_MONTHS.lastIndex),
            vibrations = stored["vibrations"] as? Boolean ?: true,
            hints = stored["hints"] as? Boolean ?: true,
            excludedBuckets = (stored["excludedBuckets"] as? Set<*>).orEmpty().mapNotNull { (it as? String)?.toLongOrNull() }.toSet(),
            permissionAsked = stored["asked"] as? Boolean ?: false,
            limitedAccepted = stored["limitedAccepted"] as? Boolean ?: false,
            language = Language.entries.firstOrNull { it.name == stored["language"] } ?: Language.EN,
            languageChosen = stored["languageChosen"] as? Boolean ?: false,
        )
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
            putBoolean("asked", next.permissionAsked)
            putBoolean("limitedAccepted", next.limitedAccepted)
            putString("language", next.language.name)
            putBoolean("languageChosen", next.languageChosen)
        }
        _state.value = next
    }

    fun reset() = update {
        Prefs(permissionAsked = it.permissionAsked, limitedAccepted = it.limitedAccepted, language = it.language, languageChosen = it.languageChosen)
    }

    private fun read() = Prefs.from(prefs.all)
}
