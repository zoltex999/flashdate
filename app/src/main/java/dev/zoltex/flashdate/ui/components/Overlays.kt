package dev.zoltex.flashdate.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.display

@Composable
fun NeonToast(text: String, visible: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Neon.Accent)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            BasicText(text, style = display(14.sp, Neon.OnAccent), maxLines = 1)
        }
    }
}

@Composable
private fun Scrim(onDismiss: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Neon.Background.copy(alpha = 0.75f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
    )
}

@Composable
fun ConfirmDialog(title: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    Box(Modifier.fillMaxSize()) {
        Scrim(onDismiss)
        Column(
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Neon.Surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BasicText(title, style = display(22.sp).copy(textAlign = TextAlign.Center), modifier = Modifier.fillMaxWidth())
            ButtonGrid(
                listOf(
                    ButtonSpec("ANNULER", ButtonKind.Secondary, onDismiss),
                    ButtonSpec(confirm, ButtonKind.Primary, onConfirm),
                ),
            )
        }
    }
}

@Composable
fun ShareSheet(score: Int, attempts: Int, gapDays: Long, onCopy: () -> Unit, onSend: () -> Unit, onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    Box(Modifier.fillMaxSize()) {
        Scrim(onDismiss)
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(Neon.Surface)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(38.dp, 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Neon.Grab),
            )
            ShareCard(score, attempts, gapDays)
            ButtonGrid(
                listOf(
                    ButtonSpec("COPIER", ButtonKind.Secondary, onCopy),
                    ButtonSpec("ENVOYER", ButtonKind.Primary, onSend),
                ),
            )
        }
    }
}

@Composable
private fun ShareCard(score: Int, attempts: Int, gapDays: Long) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Neon.Accent)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        BasicText(score.toString(), style = display(64.sp, Neon.OnAccent), maxLines = 1)
        Column(horizontalAlignment = Alignment.End) {
            val style = display(15.sp, Neon.OnAccent)
            BasicText("FLASHDATE", style = style, maxLines = 1)
            BasicText(attemptsLabel(attempts).uppercase(), style = style, maxLines = 1)
            BasicText(daysLabel(gapDays).uppercase(), style = style, maxLines = 1)
        }
    }
}

fun attemptsLabel(attempts: Int) = if (attempts > 1) "$attempts essais" else "$attempts essai"

fun daysLabel(days: Long) = if (days > 1) "$days jours" else "$days jour"

fun shareText(score: Int, attempts: Int, gapDays: Long) =
    "Flashdate $score/100 · ${attemptsLabel(attempts)} · ${daysLabel(gapDays)} d'écart"
