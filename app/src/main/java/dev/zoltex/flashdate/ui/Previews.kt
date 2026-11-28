package dev.zoltex.flashdate.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.Preview
import dev.zoltex.flashdate.data.Prefs
import dev.zoltex.flashdate.domain.Album
import dev.zoltex.flashdate.domain.GameRecord
import dev.zoltex.flashdate.domain.IndexedPhoto
import dev.zoltex.flashdate.domain.StatsSummary
import dev.zoltex.flashdate.domain.Verdict
import dev.zoltex.flashdate.domain.WheelDate
import dev.zoltex.flashdate.ui.game.GameUi
import dev.zoltex.flashdate.ui.game.Phase
import dev.zoltex.flashdate.ui.screens.AccessDeniedScreen
import dev.zoltex.flashdate.ui.screens.AccessLimitedScreen
import dev.zoltex.flashdate.ui.screens.GameScreen
import dev.zoltex.flashdate.ui.screens.HistoryScreen
import dev.zoltex.flashdate.ui.screens.HomeScreen
import dev.zoltex.flashdate.ui.screens.LanguageScreen
import dev.zoltex.flashdate.ui.screens.OnboardingScreen
import dev.zoltex.flashdate.ui.screens.RevealScreen
import dev.zoltex.flashdate.ui.screens.SettingsScreen
import dev.zoltex.flashdate.ui.screens.StatsScreen
import dev.zoltex.flashdate.ui.screens.TooFewScreen
import dev.zoltex.flashdate.ui.screens.TooRecentScreen
import dev.zoltex.flashdate.ui.theme.French
import dev.zoltex.flashdate.ui.theme.German
import dev.zoltex.flashdate.ui.theme.Language
import dev.zoltex.flashdate.ui.theme.LocalStrings
import java.time.LocalDate
import java.time.LocalDateTime

private val samplePhoto = IndexedPhoto(3, LocalDateTime.of(2019, 8, 14, 18, 30), 4000, 3000, 0, 1, "Camera")

private val guessing = GameUi(
    photo = samplePhoto,
    phase = Phase.GUESS,
    wheel = WheelDate(3, 6, 2020),
    years = 2010..2026,
)

private val afterFirst = guessing.copy(
    phase = Phase.AFTER,
    guesses = listOf(LocalDate.of(2020, 6, 3)),
    verdicts = listOf(Verdict.TOO_LATE),
    pendingScore = 48,
)

private val revealed = guessing.copy(
    phase = Phase.REVEAL,
    guesses = listOf(LocalDate.of(2020, 6, 3), LocalDate.of(2019, 7, 22)),
    verdicts = listOf(Verdict.TOO_LATE, Verdict.TOO_EARLY),
    score = 80,
    keptAttempt = 2,
    gapDays = 23,
)

private val sampleGames = listOf(80 to 2019, 100 to 2016, 42 to 2023, 67 to 2021, 91 to 2014, 23 to 2025, 58 to 2020, 74 to 2018, 100 to 2017, 35 to 2024, 88 to 2015, 61 to 2022)
    .mapIndexed { index, (score, year) ->
        GameRecord(index.toLong(), index.toLong(), LocalDate.of(year, 5, 1), emptyList(), 1, score, 10, 1000L - index)
    }

@Composable
private fun Fr(content: @Composable () -> Unit) = CompositionLocalProvider(LocalStrings provides French, content = content)

@Preview(name = "00 Langue", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun LanguagePreview() = LanguageScreen(Language.EN, {}, {})

@Preview(name = "01 Onboarding", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun OnboardingPreview() = Fr { OnboardingScreen(onAllow = {}) }

@Preview(name = "02 Accueil", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun HomePreview() = Fr { HomeScreen(1284, 80, 64, 1, {}, {}, {}, {}) }

@Preview(name = "03 Partie", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun GamePreview() = Fr { GameScreen(guessing, true, true, {}, {}, {}, {}, {}, {}) }

@Preview(name = "04 Après l'essai 1", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun AfterAttemptPreview() = Fr { GameScreen(afterFirst, true, true, {}, {}, {}, {}, {}, {}) }

@Preview(name = "05 Révélation", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun RevealPreview() = Fr { RevealScreen(revealed, true, false, {}, {}, {}, {}, {}, {}) }

@Preview(name = "06 Partage", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun SharePreview() = Fr { RevealScreen(revealed, true, true, {}, {}, {}, {}, {}, {}) }

@Preview(name = "07 Stats", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun StatsPreview() = Fr {
    StatsScreen(
        StatsSummary(64, 42, 100, 38, listOf(6, 11, 12, 8, 5), listOf(2016 to 71, 2019 to 68, 2022 to 59, 2024 to 52)),
        onBack = {},
    )
}

@Preview(name = "08 Historique", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun HistoryPreview() = Fr { HistoryScreen(sampleGames, 0, {}, {}, {}) }

@Preview(name = "09 Réglages", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun SettingsPreview() = Fr {
    SettingsScreen(
        prefs = Prefs(excludedBuckets = setOf(3, 4), language = Language.FR),
        albums = listOf(Album(1, "Appareil photo", 1284), Album(2, "Vacances 2019", 212), Album(3, "Documents", 96), Album(4, "Travail", 41)),
        confirming = false,
        onBack = {},
        onAlbum = { _, _ -> },
        onMinAge = {},
        onVibrations = {},
        onHints = {},
        onLanguage = {},
        onErase = {},
        onConfirmErase = {},
        onDismissErase = {},
    )
}

@Preview(name = "10 Accès refusé", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun DeniedPreview() = Fr { AccessDeniedScreen(onSettings = {}) }

@Preview(name = "11 Accès limité", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun LimitedPreview() = Fr { AccessLimitedScreen(12, {}, {}) }

@Preview(name = "12 Galerie trop petite", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun TooFewPreview() = Fr { TooFewScreen(6, {}, {}) }

@Preview(name = "13 Photos trop récentes", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun TooRecentPreview() = Fr { TooRecentScreen(1, {}, {}) }

@Preview(name = "14 Photo supprimée", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun PhotoDeletedPreview() = Fr {
    GameScreen(guessing.copy(photo = samplePhoto.copy(id = 2), wheel = WheelDate(15, 6, 2021), toast = true), true, true, {}, {}, {}, {}, {}, {})
}

@Preview(name = "15 Accueil en allemand", widthDp = 360, heightDp = 780, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun GermanHomePreview() = CompositionLocalProvider(LocalStrings provides German) { HomeScreen(1284, 80, 64, 1, {}, {}, {}, {}) }
