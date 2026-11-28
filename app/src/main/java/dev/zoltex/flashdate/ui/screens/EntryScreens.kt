package dev.zoltex.flashdate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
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
import dev.zoltex.flashdate.ui.theme.Language
import dev.zoltex.flashdate.ui.theme.LocalStrings
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.body
import dev.zoltex.flashdate.ui.theme.display
import dev.zoltex.flashdate.ui.theme.stringsFor

private val PhotoShape = RoundedCornerShape(18.dp)

@Composable
fun LanguageScreen(selected: Language, onSelect: (Language) -> Unit, onContinue: () -> Unit) {
    val strings = stringsFor(selected)
    Screen {
        Spacer(Modifier.height(40.dp))
        BasicText(strings.languageTitle, style = display(54.sp), modifier = Modifier.semantics { heading() }, maxLines = 1)
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Language.entries.forEach { language ->
                LanguageOption(language, language == selected) { onSelect(language) }
            }
        }
        Spacer(Modifier.weight(1f))
        NeonButton(strings.continueLabel, onContinue)
    }
}

@Composable
private fun LanguageOption(language: Language, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(if (selected) Neon.Accent else Neon.Secondary)
            .then(if (selected) Modifier else Modifier.border(1.5.dp, Neon.SecondaryBorder, shape))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            language.label,
            style = display(22.sp, if (selected) Neon.OnAccent else Neon.Ink),
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        if (selected) LineIcon(Glyph.Check, Neon.OnAccent, Modifier.size(20.dp))
    }
}

@Composable
fun OnboardingScreen(onAllow: () -> Unit) {
    val strings = LocalStrings.current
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
            strings.tagline.forEach { BasicText(it, style = display(54.sp), maxLines = 1) }
        }
        Spacer(Modifier.weight(1f))
        NeonButton(strings.allow, onAllow)
    }
}

@Composable
private fun BoxScope.FanCard(seed: Int, x: Dp, y: Dp, angle: Float, front: Boolean) {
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
    val strings = LocalStrings.current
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
                .clearAndSetSemantics { contentDescription = strings.photoCount(count) },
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
                BasicText(strings.photos, style = display(16.sp), maxLines = 1)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tile(strings.last, lastScore?.toString() ?: "–", Modifier.weight(1f))
            Tile(strings.average, average?.toString() ?: "–", Modifier.weight(1f))
        }
        NeonButton(strings.play, onPlay, height = 64.dp, fontSize = 26.sp)
        ButtonGrid(
            listOf(
                ButtonSpec(strings.stats, ButtonKind.Secondary, onStats),
                ButtonSpec(strings.history, ButtonKind.Secondary, onHistory),
                ButtonSpec(strings.settings, ButtonKind.Secondary, onSettings),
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
fun AccessDeniedScreen(onSettings: () -> Unit) {
    val strings = LocalStrings.current
    StateScreen(Glyph.Lock, strings.noAccess, listOf(ButtonSpec(strings.settings, ButtonKind.Primary, onSettings)))
}

@Composable
fun AccessLimitedScreen(count: Int, onContinue: () -> Unit, onAllow: () -> Unit) {
    val strings = LocalStrings.current
    StateScreen(
        Glyph.Part,
        strings.allowedPhotos(count),
        listOf(ButtonSpec(strings.continueLabel, ButtonKind.Secondary, onContinue), ButtonSpec(strings.allow, ButtonKind.Primary, onAllow)),
    )
}

@Composable
fun TooFewScreen(count: Int, onSettings: () -> Unit, onRetry: () -> Unit) {
    val strings = LocalStrings.current
    StateScreen(
        Glyph.Few,
        strings.photosOf15(count),
        listOf(ButtonSpec(strings.settings, ButtonKind.Secondary, onSettings), ButtonSpec(strings.tryAgain, ButtonKind.Primary, onRetry)),
    )
}

@Composable
fun TooRecentScreen(currentStep: Int, onKeep: () -> Unit, onOneMonth: () -> Unit) {
    val strings = LocalStrings.current
    StateScreen(
        Glyph.Clock,
        strings.tooRecent,
        listOf(
            ButtonSpec(strings.ageLabels[currentStep], ButtonKind.Secondary, onKeep),
            ButtonSpec(strings.ageLabels[0], ButtonKind.Primary, onOneMonth),
        ),
    )
}
