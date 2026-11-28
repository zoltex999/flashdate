package dev.zoltex.flashdate.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.zoltex.flashdate.data.Flashdate
import dev.zoltex.flashdate.data.Prefs
import dev.zoltex.flashdate.domain.Stats
import dev.zoltex.flashdate.ui.game.GameViewModel
import dev.zoltex.flashdate.ui.game.Phase
import dev.zoltex.flashdate.ui.screens.AccessDeniedScreen
import dev.zoltex.flashdate.ui.screens.AccessLimitedScreen
import dev.zoltex.flashdate.ui.screens.GameScreen
import dev.zoltex.flashdate.ui.screens.HistoryScreen
import dev.zoltex.flashdate.ui.screens.HomeScreen
import dev.zoltex.flashdate.ui.screens.LanguageScreen
import dev.zoltex.flashdate.ui.screens.OnboardingScreen
import dev.zoltex.flashdate.ui.screens.PlayedPhotoScreen
import dev.zoltex.flashdate.ui.screens.RevealScreen
import dev.zoltex.flashdate.ui.screens.SettingsScreen
import dev.zoltex.flashdate.ui.screens.StatsScreen
import dev.zoltex.flashdate.ui.screens.TooFewScreen
import dev.zoltex.flashdate.ui.screens.TooRecentScreen
import dev.zoltex.flashdate.ui.theme.LocalStrings
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.stringsFor
import kotlinx.coroutines.launch

enum class Access { NONE, PARTIAL, FULL }

private const val LANGUAGE = "language"
private const val ONBOARDING = "onboarding"
private const val DENIED = "denied"
private const val LIMITED = "limited"
private const val HOME = "home"
private const val GAME = "game"
private const val STATS = "stats"
private const val HISTORY = "history"
private const val SETTINGS = "settings"
private const val FEW = "few"
private const val RECENT = "recent"
private const val PLAYED = "played/{id}"
private const val MIN_PHOTOS = 15
private val GATES = setOf(LANGUAGE, ONBOARDING, DENIED, LIMITED)

private fun gateFor(access: Access, prefs: Prefs): String? = when {
    !prefs.languageChosen -> LANGUAGE
    access == Access.FULL -> null
    access == Access.PARTIAL -> if (prefs.limitedAccepted) null else LIMITED
    prefs.permissionAsked -> DENIED
    else -> ONBOARDING
}

private fun NavHostController.reset(route: String) = navigate(route) {
    popUpTo(graph.id) { inclusive = true }
    launchSingleTop = true
}

@Composable
fun FlashdateNav(
    flashdate: Flashdate,
    access: Access,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
) {
    val nav = rememberNavController()
    val prefs by flashdate.settings.state.collectAsState()
    val pool by flashdate.pool.collectAsState()
    val games by flashdate.games.collectAsState()
    val galleryCount by flashdate.indexer.galleryCount.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val start = remember { gateFor(access, prefs) ?: HOME }

    LaunchedEffect(access, prefs.permissionAsked, prefs.limitedAccepted, prefs.languageChosen) {
        val target = gateFor(access, prefs) ?: HOME
        val current = nav.currentDestination?.route ?: return@LaunchedEffect
        if (current != target && (current in GATES || target in GATES)) nav.reset(target)
    }

    fun play() {
        val target = when {
            pool.photos.size >= MIN_PHOTOS -> GAME
            prefs.minAgeMonths > 1 && flashdate.countFor(1) >= MIN_PHOTOS -> RECENT
            else -> FEW
        }
        nav.navigate(target) { launchSingleTop = true }
    }

    val strings = stringsFor(prefs.language)
    CompositionLocalProvider(LocalStrings provides strings) {
    NavHost(
        navController = nav,
        startDestination = start,
        modifier = Modifier.fillMaxSize().background(Neon.Background),
        enterTransition = { fadeIn(tween(180)) },
        exitTransition = { fadeOut(tween(180)) },
    ) {
        composable(LANGUAGE) {
            var selected by rememberSaveable { mutableStateOf(prefs.language) }
            LanguageScreen(
                selected = selected,
                onSelect = { selected = it },
                onContinue = {
                    val firstRun = !prefs.languageChosen
                    flashdate.settings.update { it.copy(language = selected, languageChosen = true) }
                    if (!firstRun) nav.popBackStack()
                },
            )
        }
        composable(ONBOARDING) { OnboardingScreen(onAllow = onRequestPermission) }
        composable(DENIED) { AccessDeniedScreen(onSettings = onOpenAppSettings) }
        composable(LIMITED) {
            AccessLimitedScreen(
                count = galleryCount,
                onContinue = { flashdate.settings.update { it.copy(limitedAccepted = true) } },
                onAllow = onRequestPermission,
            )
        }
        composable(HOME) {
            var hero by rememberSaveable { mutableStateOf<Long?>(null) }
            val average = remember(games) { if (games.isEmpty()) null else Stats.of(games).average }
            if (hero == null && pool.photos.isNotEmpty()) hero = pool.photos.random().id
            HomeScreen(
                count = pool.photos.size,
                lastScore = games.firstOrNull()?.score,
                average = average,
                heroPhotoId = hero,
                onPlay = ::play,
                onStats = { nav.navigate(STATS) },
                onHistory = { nav.navigate(HISTORY) },
                onSettings = { nav.navigate(SETTINGS) },
            )
        }
        composable(GAME) {
            val game: GameViewModel = viewModel { GameViewModel(flashdate) }
            val ui by game.ui.collectAsState()
            var sharing by rememberSaveable { mutableStateOf(false) }
            if (ui.phase == Phase.EMPTY) LaunchedEffect(Unit) { nav.popBackStack() }
            if (ui.phase == Phase.REVEAL) {
                val text = strings.shareText(ui.score, ui.keptAttempt, ui.gapDays)
                RevealScreen(
                    ui = ui,
                    haptics = prefs.vibrations,
                    sharing = sharing,
                    onShare = { sharing = true },
                    onDismissShare = { sharing = false },
                    onCopy = { copyToClipboard(context, text) },
                    onSend = { shareByIntent(context, text) },
                    onHome = { nav.popBackStack() },
                    onReplay = {
                        sharing = false
                        game.start()
                    },
                )
            } else {
                GameScreen(
                    ui = ui,
                    showHints = prefs.hints,
                    haptics = prefs.vibrations,
                    onClose = { nav.popBackStack() },
                    onWheel = game::onWheel,
                    onValidate = game::validate,
                    onKeep = game::keep,
                    onRetry = game::retry,
                    onPhotoError = game::photoMissing,
                )
            }
        }
        composable(STATS) { StatsScreen(remember(games) { Stats.of(games) }, onBack = { nav.popBackStack() }) }
        composable(HISTORY) {
            var tab by rememberSaveable { mutableIntStateOf(0) }
            HistoryScreen(
                games = games,
                tab = tab,
                onTab = { tab = it },
                onOpen = { nav.navigate("played/$it") },
                onBack = { nav.popBackStack() },
            )
        }
        composable(PLAYED, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            val id = entry.arguments?.getLong("id")
            val game = games.firstOrNull { it.id == id }
            if (game == null) LaunchedEffect(Unit) { nav.popBackStack() } else PlayedPhotoScreen(game, onBack = { nav.popBackStack() })
        }
        composable(SETTINGS) {
            var confirming by rememberSaveable { mutableStateOf(false) }
            SettingsScreen(
                prefs = prefs,
                albums = pool.albums,
                confirming = confirming,
                onBack = { nav.popBackStack() },
                onAlbum = { bucket, on ->
                    flashdate.settings.update {
                        it.copy(excludedBuckets = if (on) it.excludedBuckets - bucket else it.excludedBuckets + bucket)
                    }
                },
                onMinAge = { step -> flashdate.settings.update { it.copy(minAgeStep = step) } },
                onVibrations = { on -> flashdate.settings.update { it.copy(vibrations = on) } },
                onHints = { on -> flashdate.settings.update { it.copy(hints = on) } },
                onLanguage = { nav.navigate(LANGUAGE) },
                onErase = { confirming = true },
                onConfirmErase = {
                    confirming = false
                    scope.launch { flashdate.eraseAll() }
                },
                onDismissErase = { confirming = false },
            )
        }
        composable(FEW) {
            var retrying by remember { mutableStateOf(false) }
            if (retrying && pool.photos.size >= MIN_PHOTOS) {
                LaunchedEffect(Unit) { nav.navigate(GAME) { popUpTo(HOME) } }
            }
            TooFewScreen(
                count = pool.photos.size,
                onSettings = { nav.navigate(SETTINGS) },
                onRetry = {
                    retrying = true
                    flashdate.refresh()
                },
            )
        }
        composable(RECENT) {
            var lowering by remember { mutableStateOf(false) }
            val step = remember { prefs.minAgeStep }
            if (lowering && prefs.minAgeMonths == 1 && pool.photos.size >= MIN_PHOTOS) {
                LaunchedEffect(Unit) { nav.navigate(GAME) { popUpTo(HOME) } }
            }
            TooRecentScreen(
                currentStep = step,
                onKeep = { nav.popBackStack() },
                onOneMonth = {
                    lowering = true
                    flashdate.settings.update { it.copy(minAgeStep = 0) }
                },
            )
        }
    }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("Flashdate", text))
}

private fun shareByIntent(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(intent, null))
}
