package dev.zoltex.flashdate.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zoltex.flashdate.domain.Verdict
import dev.zoltex.flashdate.ui.theme.LocalStrings
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.display

enum class Glyph(val box: Float) {
    Close(24f), Back(24f), Check(24f),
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

@Composable
fun VerdictLine(verdict: Verdict, modifier: Modifier = Modifier) {
    BasicText(
        text = LocalStrings.current.verdict(verdict),
        style = display(25.sp, Neon.Accent).copy(textAlign = TextAlign.Center),
        maxLines = 1,
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
fun VerdictTrail(verdicts: List<Verdict>, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        verdicts.forEachIndexed { index, verdict ->
            val exact = verdict == Verdict.EXACT
            Box(
                Modifier
                    .height(26.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (exact) Neon.Accent else Neon.HintBox)
                    .padding(horizontal = 9.dp)
                    .clearAndSetSemantics { contentDescription = "${strings.attemptOf(index + 1)} : ${strings.verdict(verdict)}" },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(strings.verdict(verdict), style = display(13.sp, if (exact) Neon.OnAccent else Neon.Ink), maxLines = 1)
            }
        }
    }
}
