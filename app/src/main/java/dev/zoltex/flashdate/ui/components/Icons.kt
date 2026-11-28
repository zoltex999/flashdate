package dev.zoltex.flashdate.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.zoltex.flashdate.domain.DateHints
import dev.zoltex.flashdate.domain.Hint
import dev.zoltex.flashdate.ui.theme.Neon

enum class Glyph(val box: Float) {
    Close(24f), Back(24f), Later(24f), Earlier(24f), Check(24f),
    Lock(48f), Few(48f), Clock(48f), Part(48f),
}

@Composable
fun LineIcon(glyph: Glyph, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        scale(size.minDimension / glyph.box, pivot = Offset.Zero) { drawGlyph(glyph, color) }
    }
}

private fun DrawScope.drawGlyph(glyph: Glyph, color: Color) {
    fun line(width: Float, vararg points: Pair<Float, Float>) {
        val path = Path().apply {
            moveTo(points[0].first, points[0].second)
            points.drop(1).forEach { lineTo(it.first, it.second) }
        }
        drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    fun frame(x: Float, y: Float, w: Float, h: Float, r: Float, dash: PathEffect? = null) {
        drawRoundRect(
            color = color,
            topLeft = Offset(x, y),
            size = Size(w, h),
            cornerRadius = CornerRadius(r),
            style = Stroke(3.4f, join = StrokeJoin.Round, pathEffect = dash),
        )
    }

    when (glyph) {
        Glyph.Close -> {
            line(2.6f, 6f to 6f, 18f to 18f)
            line(2.6f, 18f to 6f, 6f to 18f)
        }
        Glyph.Back -> line(2.6f, 15f to 5f, 8f to 12f, 15f to 19f)
        Glyph.Later -> line(3.2f, 6f to 15f, 12f to 9f, 18f to 15f)
        Glyph.Earlier -> line(3.2f, 6f to 9f, 12f to 15f, 18f to 9f)
        Glyph.Check -> line(3.2f, 5f to 12.5f, 9.5f to 17f, 19f to 7.5f)
        Glyph.Lock -> {
            frame(7f, 9f, 34f, 28f, 4f)
            line(3.4f, 7f to 30f, 16f to 21f, 24f to 29f, 29f to 24f, 41f to 36f)
            line(3.4f, 6f to 42f, 42f to 6f)
        }
        Glyph.Few -> {
            frame(6f, 12f, 22f, 26f, 3f)
            frame(20f, 8f, 22f, 26f, 3f, PathEffect.dashPathEffect(floatArrayOf(4f, 4f)))
        }
        Glyph.Clock -> {
            drawCircle(color, 16f, Offset(24f, 25f), style = Stroke(3.4f))
            line(3.4f, 24f to 16f, 24f to 26f, 30f to 30f)
            line(3.4f, 18f to 5f, 30f to 5f)
        }
        Glyph.Part -> {
            val dash = PathEffect.dashPathEffect(floatArrayOf(3f, 4f))
            frame(6f, 6f, 15f, 15f, 3f)
            frame(27f, 6f, 15f, 15f, 3f, dash)
            frame(6f, 27f, 15f, 15f, 3f, dash)
            frame(27f, 27f, 15f, 15f, 3f, dash)
        }
    }
}

private fun Hint.glyph() = when (this) {
    Hint.LATER -> Glyph.Later
    Hint.EARLIER -> Glyph.Earlier
    Hint.OK -> Glyph.Check
}

private fun Hint.spoken() = when (this) {
    Hint.LATER -> "plus tard"
    Hint.EARLIER -> "plus tôt"
    Hint.OK -> "bon"
}

fun DateHints.spoken() = "Jour ${day.spoken()}, mois ${month.spoken()}, année ${year.spoken()}"

@Composable
fun HintChip(hint: Hint, width: Dp, height: Dp, icon: Dp, modifier: Modifier = Modifier) {
    val ok = hint == Hint.OK
    Box(
        modifier
            .size(width, height)
            .clip(RoundedCornerShape(6.dp))
            .background(if (ok) Neon.Accent else Neon.HintBox),
        contentAlignment = Alignment.Center,
    ) {
        LineIcon(hint.glyph(), if (ok) Neon.OnAccent else Neon.Ink, Modifier.size(icon))
    }
}

@Composable
fun HintRow(hints: DateHints, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = hints.spoken() }) {
        listOf(0.8f to hints.day, 1.2f to hints.month, 1f to hints.year).forEach { (weight, hint) ->
            Box(Modifier.weight(weight), contentAlignment = Alignment.Center) {
                HintChip(hint, 30.dp, 24.dp, 15.dp)
            }
        }
    }
}

@Composable
fun HintTrail(trail: List<DateHints>, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        trail.forEachIndexed { index, hints ->
            Row(
                Modifier.clearAndSetSemantics { contentDescription = "Essai ${index + 1} : ${hints.spoken()}" },
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(hints.day, hints.month, hints.year).forEach { HintChip(it, 24.dp, 24.dp, 14.dp) }
            }
        }
    }
}
