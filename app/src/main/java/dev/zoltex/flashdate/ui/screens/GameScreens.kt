package dev.zoltex.flashdate.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zoltex.flashdate.domain.WheelDate
import dev.zoltex.flashdate.ui.components.ButtonGrid
import dev.zoltex.flashdate.ui.components.ButtonKind
import dev.zoltex.flashdate.ui.components.ButtonSpec
import dev.zoltex.flashdate.ui.components.DateStamp
import dev.zoltex.flashdate.ui.components.DateWheels
import dev.zoltex.flashdate.ui.components.FullscreenPhoto
import dev.zoltex.flashdate.ui.components.Glyph
import dev.zoltex.flashdate.ui.components.IconTap
import dev.zoltex.flashdate.ui.components.NeonButton
import dev.zoltex.flashdate.ui.components.NeonToast
import dev.zoltex.flashdate.ui.components.PhotoImage
import dev.zoltex.flashdate.ui.components.Pips
import dev.zoltex.flashdate.ui.components.ShareSheet
import dev.zoltex.flashdate.ui.components.VerdictLine
import dev.zoltex.flashdate.ui.components.VerdictTrail
import dev.zoltex.flashdate.ui.components.dimmedFilter
import dev.zoltex.flashdate.ui.game.GameUi
import dev.zoltex.flashdate.ui.game.Phase
import dev.zoltex.flashdate.ui.theme.LocalStrings
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.display
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val PhotoShape = RoundedCornerShape(18.dp)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GameScreen(
    ui: GameUi,
    showHints: Boolean,
    haptics: Boolean,
    onClose: () -> Unit,
    onWheel: (WheelDate) -> Unit,
    onValidate: () -> Unit,
    onKeep: () -> Unit,
    onRetry: () -> Unit,
    onPhotoError: () -> Unit,
) {
    val strings = LocalStrings.current
    var zoomed by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Neon.Background)) {
        Screen {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconTap(Glyph.Close, strings.quitGame, onClose, Modifier.offset(x = (-13).dp))
                Box(Modifier.weight(1f))
                Pips(ui.pips)
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(PhotoShape)
                    .background(Neon.Surface)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { if (ui.photo != null) zoomed = true },
                        onLongClickLabel = strings.zoomPhoto,
                    ),
            ) {
                if (ui.photo != null) {
                    PhotoImage(
                        photoId = ui.photo.id,
                        description = strings.photoToDate,
                        modifier = Modifier.fillMaxSize(),
                        onError = onPhotoError,
                    )
                }
            }
            DateWheels(
                value = ui.wheel,
                years = ui.years,
                resetKey = ui.wheelKey,
                haptics = haptics,
                onChange = onWheel,
            )
            if (ui.phase == Phase.AFTER) {
                if (showHints) ui.verdicts.lastOrNull()?.let { VerdictLine(it) }
                ButtonGrid(
                    listOf(
                        ButtonSpec(strings.keep(ui.pending), ButtonKind.Secondary, onKeep),
                        ButtonSpec(strings.retry, ButtonKind.Primary, onRetry),
                    ),
                )
            } else {
                NeonButton(strings.validate, onValidate)
            }
        }
        NeonToast(
            text = strings.photoDeleted,
            visible = ui.toast,
            modifier = Modifier.statusBarsPadding().padding(start = 12.dp, end = 12.dp, top = 6.dp),
        )
        if (zoomed) FullscreenPhoto(ui.photo?.id) { zoomed = false }
    }
}

@Composable
fun RevealScreen(
    ui: GameUi,
    haptics: Boolean,
    sharing: Boolean,
    onShare: () -> Unit,
    onDismissShare: () -> Unit,
    onCopy: () -> Unit,
    onSend: () -> Unit,
    onHome: () -> Unit,
    onReplay: () -> Unit,
) {
    val photo = ui.photo ?: return
    val strings = LocalStrings.current
    val still = LocalInspectionMode.current
    val view = LocalView.current
    val buzz by rememberUpdatedState(haptics)
    val develop = remember(photo.id) { Animatable(if (still) 1f else 0f) }
    val words = remember(photo.id) { List(3) { Animatable(if (still) 1f else 0f) } }
    val counter = remember(photo.id) { Animatable(if (still) ui.score.toFloat() else 0f) }

    LaunchedEffect(photo.id) {
        if (!still) {
            launch { develop.animateTo(1f, tween(900, easing = LinearOutSlowInEasing)) }
            words.forEachIndexed { index, word ->
                launch {
                    delay(400L + index * 120L)
                    word.animateTo(1f, tween(450, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)))
                }
            }
            launch {
                delay(300)
                counter.animateTo(ui.score.toFloat(), tween(600, easing = LinearEasing))
            }
        }
    }
    LaunchedEffect(photo.id) {
        snapshotFlow { (counter.value / 10).toInt() }
            .distinctUntilChanged()
            .drop(1)
            .collect { if (buzz) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    }

    Box(Modifier.fillMaxSize().background(Neon.Background)) {
        Screen {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(PhotoShape)
                    .background(Neon.Surface),
            ) {
                val progress = develop.value
                val stamp = strings.stampWords(photo.date)
                PhotoImage(
                    photoId = photo.id,
                    description = strings.revealedPhoto,
                    modifier = Modifier.fillMaxSize(),
                    colorFilter = if (progress < 1f) dimmedFilter(0.2f + 0.8f * progress, progress) else null,
                )
                DateStamp(
                    words = stamp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .graphicsLayer { alpha = (words[0].value * 3f).coerceAtMost(1f) }
                        .clearAndSetSemantics { contentDescription = stamp.joinToString(" ") },
                    wordOffset = { 1.1f * (1f - words[it].value) },
                    wordAlpha = { words[it].value },
                )
            }
            ScoreLine(counter.value.roundToInt(), ui.score)
            VerdictTrail(ui.verdicts)
            ButtonGrid(
                listOf(
                    ButtonSpec(strings.share, ButtonKind.Secondary, onShare),
                    ButtonSpec(strings.home, ButtonKind.Secondary, onHome),
                    ButtonSpec(strings.replay, ButtonKind.Primary, onReplay),
                ),
            )
        }
        if (sharing) ShareSheet(ui.score, ui.keptAttempt, ui.gapDays, onCopy, onSend, onDismissShare)
    }
}

@Composable
fun ScoreLine(shown: Int, final: Int, modifier: Modifier = Modifier) {
    val description = LocalStrings.current.scoreOutOf(final)
    Row(
        modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    ) {
        BasicText(shown.toString(), style = display(84.sp, Neon.Accent), modifier = Modifier.alignByBaseline(), maxLines = 1)
        BasicText("/100", style = display(22.sp, Neon.Mute), modifier = Modifier.alignByBaseline(), maxLines = 1)
    }
}
