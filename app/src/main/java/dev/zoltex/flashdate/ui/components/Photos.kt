package dev.zoltex.flashdate.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import coil3.compose.AsyncImage
import dev.zoltex.flashdate.data.photoUri
import dev.zoltex.flashdate.ui.theme.LocalStrings
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.display

fun dimmedFilter(brightness: Float, saturation: Float = 1f): ColorFilter {
    val matrix = ColorMatrix().apply { setToSaturation(saturation) }
    matrix.timesAssign(
        ColorMatrix(
            floatArrayOf(
                brightness, 0f, 0f, 0f, 0f,
                0f, brightness, 0f, 0f, 0f,
                0f, 0f, brightness, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
    return ColorFilter.colorMatrix(matrix)
}

@Composable
fun PhotoImage(
    photoId: Long?,
    description: String,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null,
    contentScale: ContentScale = ContentScale.Crop,
    onError: () -> Unit = {},
) {
    if (photoId == null || LocalInspectionMode.current) {
        FakePhoto((photoId ?: 0L).toInt(), modifier.semantics { contentDescription = description }, colorFilter)
    } else {
        AsyncImage(
            model = photoUri(photoId),
            contentDescription = description,
            modifier = modifier.background(Neon.Surface),
            contentScale = contentScale,
            colorFilter = colorFilter,
            onError = { onError() },
        )
    }
}

@Composable
fun FakePhoto(seed: Int, modifier: Modifier = Modifier, colorFilter: ColorFilter? = null) {
    Canvas(
        modifier.drawWithContent {
            if (colorFilter == null) {
                drawContent()
            } else {
                drawIntoCanvas { canvas ->
                    canvas.saveLayer(Rect(Offset.Zero, size), Paint().apply { this.colorFilter = colorFilter })
                    drawContent()
                    canvas.restore()
                }
            }
        },
    ) {
        when (Math.floorMod(seed, 4)) {
            0 -> beach()
            1 -> mountains()
            2 -> city()
            else -> meadow()
        }
    }
}

private fun DrawScope.polygon(color: Color, vararg points: Pair<Float, Float>) {
    val path = Path().apply {
        moveTo(points[0].first * size.width, points[0].second * size.height)
        points.drop(1).forEach { lineTo(it.first * size.width, it.second * size.height) }
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.band(color: Color, top: Float, bottom: Float) {
    drawRect(color, Offset(0f, top * size.height), Size(size.width, (bottom - top) * size.height))
}

private fun DrawScope.beach() {
    band(Color(0xFFFFB896), 0f, 0.62f)
    drawCircle(Color(0xFFFFF3D8), size.width * 0.15f, Offset(size.width * 0.5f, size.height * 0.56f))
    band(Color(0xFF2F6E91), 0.6f, 1f)
    polygon(Color(0xFFE8C597), 0f to 0.85f, 0.5f to 0.8f, 1f to 0.86f, 1f to 1f, 0f to 1f)
    drawCircle(Color(0xFF2B1D22), size.width * 0.024f, Offset(size.width * 0.31f, size.height * 0.75f))
    polygon(Color(0xFF2B1D22), 0.29f to 0.77f, 0.33f to 0.77f, 0.33f to 0.84f, 0.29f to 0.84f)
}

private fun DrawScope.mountains() {
    band(Color(0xFFC4E4F8), 0f, 1f)
    polygon(Color(0xFF6F8CA8), 0f to 0.75f, 0.27f to 0.38f, 0.47f to 0.58f, 0.7f to 0.28f, 1f to 0.63f, 1f to 1f, 0f to 1f)
    polygon(Color.White, 0.27f to 0.38f, 0.33f to 0.47f, 0.21f to 0.47f)
    polygon(Color.White, 0.7f to 0.28f, 0.79f to 0.38f, 0.62f to 0.38f)
    band(Color(0xFFF4F8FB), 0.8f, 1f)
    polygon(Color(0xFF24443A), 0.1f to 0.85f, 0.17f to 0.7f, 0.23f to 0.85f)
    polygon(Color(0xFF24443A), 0.2f to 0.88f, 0.28f to 0.68f, 0.35f to 0.88f)
    polygon(Color(0xFF24443A), 0.77f to 0.86f, 0.83f to 0.71f, 0.9f to 0.86f)
}

private fun DrawScope.city() {
    band(Color(0xFF16263D), 0f, 1f)
    drawCircle(Color(0xFFF6E7C1), size.width * 0.07f, Offset(size.width * 0.74f, size.height * 0.2f))
    for (b in 0 until 6) {
        val left = b / 6f
        val top = 1f - (0.38f + ((b * 67) % 110) / 400f)
        polygon(Color(0xFF0B111C), left to top, left + 0.15f to top, left + 0.15f to 1f, left to 1f)
        var row = 0
        var y = top + 0.03f
        while (y < 0.96f) {
            for (c in 0 until 3) {
                if ((b + row * 3 + c * 5) % 4 != 0) {
                    val x = left + 0.023f + c * 0.04f
                    polygon(Color(0xFFFFCF73), x to y, x + 0.02f to y, x + 0.02f to y + 0.022f, x to y + 0.022f)
                }
            }
            row++
            y += 0.055f
        }
    }
}

private fun DrawScope.meadow() {
    band(Color(0xFFD7F0FF), 0f, 1f)
    drawCircle(Color(0xFFFFF6CF), size.width * 0.09f, Offset(size.width * 0.23f, size.height * 0.2f))
    polygon(Color(0xFF8BBE5A), 0f to 0.63f, 0.5f to 0.55f, 1f to 0.63f, 1f to 1f, 0f to 1f)
    polygon(Color(0xFF6B4A32), 0.71f to 0.37f, 0.75f to 0.37f, 0.75f to 0.65f, 0.71f to 0.65f)
    drawCircle(Color(0xFF3F8A4A), size.width * 0.15f, Offset(size.width * 0.73f, size.height * 0.35f))
    polygon(Color(0xFFFF6F8F), 0.23f to 0.83f, 0.63f to 0.75f, 0.77f to 0.88f, 0.33f to 0.96f)
}

@Composable
fun DateStamp(words: List<String>, modifier: Modifier = Modifier, wordOffset: (Int) -> Float = { 0f }, wordAlpha: (Int) -> Float = { 1f }) {
    Row(
        modifier
            .fillMaxWidth()
            .background(Neon.Background)
            .clipToBounds()
            .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        words.forEachIndexed { index, word ->
            BasicText(
                text = word,
                style = display(26.sp),
                maxLines = 1,
                modifier = Modifier.graphicsLayer {
                    translationY = size.height * wordOffset(index)
                    alpha = wordAlpha(index)
                },
            )
        }
    }
}

@Composable
fun FullscreenPhoto(photoId: Long?, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    Box(
        Modifier
            .fillMaxSize()
            .background(Neon.Background)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClose() }) }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 5f)
                    offset = if (scale == 1f) Offset.Zero else offset + pan
                }
            },
    ) {
        PhotoImage(
            photoId = photoId,
            description = LocalStrings.current.fullscreenPhoto,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                },
        )
        IconTap(Glyph.Close, LocalStrings.current.close, onClose, Modifier.align(Alignment.TopStart).statusBarsPadding().padding(8.dp))
    }
}
