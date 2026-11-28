package dev.zoltex.flashdate.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zoltex.flashdate.ui.theme.LocalStrings
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.body
import dev.zoltex.flashdate.ui.theme.display
import kotlin.math.roundToInt

enum class ButtonKind { Primary, Secondary }

data class ButtonSpec(val text: String, val kind: ButtonKind, val onClick: () -> Unit)

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    height: Dp = 48.dp,
    fontSize: TextUnit = 18.sp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, tween(110), label = "press")
    val shape = RoundedCornerShape(16.dp)
    val primary = kind == ButtonKind.Primary
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(if (primary) Neon.Accent else Neon.Secondary)
            .then(if (primary) Modifier else Modifier.border(1.5.dp, Neon.SecondaryBorder, shape))
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = display(fontSize, if (primary) Neon.OnAccent else Neon.Ink).copy(textAlign = TextAlign.Center),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = fontSize, stepSize = 0.5.sp),
        )
    }
}

@Composable
fun ButtonGrid(buttons: List<ButtonSpec>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        buttons.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { NeonButton(it.text, it.onClick, Modifier.weight(1f), it.kind) }
            }
        }
    }
}

@Composable
fun DangerButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = display(18.sp, Neon.Danger),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 18.sp, stepSize = 0.5.sp),
        )
    }
}

@Composable
fun IconTap(glyph: Glyph, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        LineIcon(glyph, Neon.Ink, Modifier.size(22.dp))
    }
}

@Composable
fun NeonToggle(checked: Boolean, modifier: Modifier = Modifier) {
    val knob by animateDpAsState(if (checked) 19.dp else 3.dp, tween(160), label = "knob")
    Box(
        modifier
            .size(38.dp, 22.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (checked) Neon.Accent else Neon.Inactive),
    ) {
        Box(
            Modifier
                .offset { IntOffset(knob.roundToPx(), 3.dp.roundToPx()) }
                .size(16.dp)
                .clip(CircleShape)
                .background(if (checked) Neon.OnAccent else Neon.Knob),
        )
    }
}

@Composable
fun ToggleRow(title: String, checked: Boolean, onToggle: (Boolean) -> Unit, modifier: Modifier = Modifier, detail: String? = null) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f)) {
            BasicText(title, style = body(13.sp, Neon.Ink), maxLines = 1)
            if (detail != null) BasicText(detail, style = body(11.sp))
        }
        NeonToggle(checked)
    }
}

@Composable
fun ValueRow(title: String, value: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(title, style = body(13.sp, Neon.Ink), modifier = Modifier.weight(1f), maxLines = 1)
        BasicText(value, style = display(14.sp, Neon.Accent), maxLines = 1)
    }
}

@Composable
fun StepSlider(step: Int, steps: Int, label: String, onStep: (Int) -> Unit, modifier: Modifier = Modifier) {
    val fraction by animateFloatAsState(step / (steps - 1f), tween(160), label = "slider")
    val title = LocalStrings.current.minAge
    Canvas(
        modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 8.dp)
            .pointerInput(steps) {
                detectTapGestures { onStep(nearestStep(it.x, size.width.toFloat(), steps)) }
            }
            .pointerInput(steps) {
                detectHorizontalDragGestures { change, _ -> onStep(nearestStep(change.position.x, size.width.toFloat(), steps)) }
            }
            .semantics {
                contentDescription = title
                stateDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(step.toFloat(), 0f..(steps - 1f), steps - 2)
                setProgress { value ->
                    onStep(value.roundToInt().coerceIn(0, steps - 1))
                    true
                }
            },
    ) {
        val track = 6.dp.toPx()
        val radius = 11.dp.toPx()
        val y = size.height / 2
        val x = size.width * fraction
        drawRoundRect(Neon.Inactive, Offset(0f, y - track / 2), Size(size.width, track), CornerRadius(track / 2))
        drawRoundRect(Neon.Accent, Offset(0f, y - track / 2), Size(x, track), CornerRadius(track / 2))
        drawCircle(Neon.Accent, radius, Offset(x, y))
    }
}

private fun nearestStep(x: Float, width: Float, steps: Int): Int =
    ((x / width) * (steps - 1)).roundToInt().coerceIn(0, steps - 1)

@Composable
fun TextTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .drawBehind {
                val line = 1.5.dp.toPx()
                drawRect(Neon.Divider, Offset(0f, size.height - line), Size(size.width, line))
            },
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val on = index == selected
            Box(
                Modifier
                    .heightIn(min = 48.dp)
                    .selectable(selected = on, role = Role.Tab, onClick = { onSelect(index) })
                    .drawBehind {
                        if (on) {
                            val line = 2.5.dp.toPx()
                            drawRect(Neon.Accent, Offset(0f, size.height - line), Size(size.width, line))
                        }
                    },
                contentAlignment = Alignment.BottomStart,
            ) {
                BasicText(label, style = display(14.sp, if (on) Neon.Ink else Neon.Mute), modifier = Modifier.padding(bottom = 7.dp), maxLines = 1)
            }
        }
    }
}

@Composable
fun Pips(on: Int, modifier: Modifier = Modifier) {
    val description = LocalStrings.current.attemptOf(on)
    Row(
        modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(3) { index ->
            Box(
                Modifier
                    .size(22.dp, 5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (index < on) Neon.Accent else Neon.Inactive),
            )
        }
    }
}
