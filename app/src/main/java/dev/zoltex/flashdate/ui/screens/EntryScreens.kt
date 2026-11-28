package dev.zoltex.flashdate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import dev.zoltex.flashdate.ui.components.ButtonGrid
import dev.zoltex.flashdate.ui.components.ButtonKind
import dev.zoltex.flashdate.ui.components.ButtonSpec
import dev.zoltex.flashdate.ui.components.FakePhoto
import dev.zoltex.flashdate.ui.components.Glyph
import dev.zoltex.flashdate.ui.components.LineIcon
import dev.zoltex.flashdate.ui.components.NeonButton
import dev.zoltex.flashdate.ui.components.PhotoImage
import dev.zoltex.flashdate.ui.components.dimmedFilter
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.body
import dev.zoltex.flashdate.ui.theme.display

private val PhotoShape = RoundedCornerShape(18.dp)

@Composable
fun OnboardingScreen(onAllow: () -> Unit) {
    Screen {
        Box(
            Modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(top = 16.dp)
                .clearAndSetSemantics {},
        ) {
            FanCard(seed = 0, x = (-64).dp, y = 42.dp, angle = -12f, front = false)
            FanCard(seed = 2, x = 64.dp, y = 42.dp, angle = 11f, front = false)
            FanCard(seed = 1, x = 0.dp, y = 24.dp, angle = 0f, front = true)
        }
        Column(
            Modifier.semantics(mergeDescendants = true) { heading() },
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("DEVINE", "QUAND", "C'ÉTAIT").forEach { BasicText(it, style = display(54.sp), maxLines = 1) }
        }
        Spacer(Modifier.weight(1f))
        NeonButton("AUTORISER", onAllow)
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.FanCard(seed: Int, x: Dp, y: Dp, angle: Float, front: Boolean) {
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .zIndex(if (front) 2f else 0f)
            .offset(x = x, y = y)
            .rotate(angle)
            .size(132.dp, 176.dp)
            .clip(PhotoShape)
            .border(3.dp, Neon.Background, PhotoShape),
    ) {
        FakePhoto(seed, Modifier.fillMaxSize())
    }
}

@Composable
fun HomeScreen(
    count: Int,
    lastScore: Int?,
    average: Int?,
    heroPhotoId: Long?,
    onPlay: () -> Unit,
    onStats: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
) {
    Screen {
        BasicText(
            "FLASHDATE",
            style = display(22.sp),
            modifier = Modifier.heightIn(min = 28.dp).semantics { heading() },
            maxLines = 1,
        )
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(PhotoShape)
                .background(Neon.Surface)
                .clearAndSetSemantics { contentDescription = "$count photos" },
            contentAlignment = Alignment.Center,
        ) {
            if (heroPhotoId != null) {
                PhotoImage(
                    photoId = heroPhotoId,
                    description = "",
                    colorFilter = dimmedFilter(0.55f),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.18f
                            scaleY = 1.18f
                        }
                        .blur(12.dp),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BasicText(groupedNumber(count), style = display(64.sp), maxLines = 1)
                BasicText("PHOTOS", style = display(16.sp), maxLines = 1)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tile("Dernière", lastScore?.toString() ?: "–", Modifier.weight(1f))
            Tile("Moyenne", average?.toString() ?: "–", Modifier.weight(1f))
        }
        NeonButton("JOUER", onPlay, height = 64.dp, fontSize = 26.sp)
        ButtonGrid(
            listOf(
                ButtonSpec("STATS", ButtonKind.Secondary, onStats),
                ButtonSpec("HISTORIQUE", ButtonKind.Secondary, onHistory),
                ButtonSpec("RÉGLAGES", ButtonKind.Secondary, onSettings),
            ),
        )
    }
}

@Composable
fun Tile(label: String, value: String, modifier: Modifier = Modifier, radius: Dp = 16.dp, valueSize: Int = 30) {
    Column(
        modifier
            .clip(RoundedCornerShape(radius))
            .background(Neon.Surface)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        BasicText(label, style = body(11.sp), maxLines = 1)
        BasicText(value, style = display(valueSize.sp), maxLines = 1)
    }
}

@Composable
fun StateScreen(glyph: Glyph, title: String, buttons: List<ButtonSpec>) {
    Screen {
        Box(
            Modifier
                .padding(top = 56.dp, bottom = 10.dp)
                .align(Alignment.CenterHorizontally)
                .size(90.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Neon.IconBox)
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            LineIcon(glyph, Neon.Accent, Modifier.size(44.dp))
        }
        BasicText(
            title,
            style = display(22.sp).copy(textAlign = TextAlign.Center),
            modifier = Modifier.fillMaxWidth().semantics { heading() },
        )
        Spacer(Modifier.weight(1f))
        ButtonGrid(buttons)
    }
}

@Composable
fun AccessDeniedScreen(onSettings: () -> Unit) =
    StateScreen(Glyph.Lock, "PAS D'ACCÈS AUX PHOTOS", listOf(ButtonSpec("RÉGLAGES", ButtonKind.Primary, onSettings)))

@Composable
fun AccessLimitedScreen(count: Int, onContinue: () -> Unit, onAllow: () -> Unit) = StateScreen(
    Glyph.Part,
    "$count PHOTOS AUTORISÉES",
    listOf(ButtonSpec("CONTINUER", ButtonKind.Secondary, onContinue), ButtonSpec("AUTORISER", ButtonKind.Primary, onAllow)),
)

@Composable
fun TooFewScreen(count: Int, onSettings: () -> Unit, onRetry: () -> Unit) = StateScreen(
    Glyph.Few,
    "$count PHOTOS SUR 15",
    listOf(ButtonSpec("RÉGLAGES", ButtonKind.Secondary, onSettings), ButtonSpec("RÉESSAYER", ButtonKind.Primary, onRetry)),
)

@Composable
fun TooRecentScreen(currentLabel: String, onKeep: () -> Unit, onOneMonth: () -> Unit) = StateScreen(
    Glyph.Clock,
    "PHOTOS TROP RÉCENTES",
    listOf(ButtonSpec(currentLabel, ButtonKind.Secondary, onKeep), ButtonSpec("1 MOIS", ButtonKind.Primary, onOneMonth)),
)
