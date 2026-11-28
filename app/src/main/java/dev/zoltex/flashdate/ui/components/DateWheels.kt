package dev.zoltex.flashdate.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import dev.zoltex.flashdate.domain.Dates
import dev.zoltex.flashdate.domain.WheelDate
import dev.zoltex.flashdate.ui.theme.LocalStrings
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.display
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.math.abs

private val ROW = 44.dp
private const val VISIBLE = 5
private const val LOOPS = 1000

@Composable
fun DateWheels(
    value: WheelDate,
    years: IntRange,
    resetKey: Int,
    haptics: Boolean,
    onChange: (WheelDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val days = Dates.daysInMonth(value.year, value.month)
    val yearList = remember(years) { years.toList() }
    val current by rememberUpdatedState(value)
    Box(modifier.fillMaxWidth().height(ROW * VISIBLE)) {
        Row(Modifier.fillMaxWidth().fillMaxHeight()) {
            key(resetKey, days) {
                Wheel(
                    labels = remember(days) { (1..days).map(Int::toString) },
                    selected = value.day - 1,
                    loop = true,
                    description = strings.day,
                    haptics = haptics,
                    onSelected = { onChange(current.copy(day = it + 1)) },
                    modifier = Modifier.weight(0.8f),
                )
            }
            key(resetKey) {
                Wheel(
                    labels = strings.monthsShort,
                    selected = value.month - 1,
                    loop = true,
                    description = strings.month,
                    haptics = haptics,
                    onSelected = { month ->
                        val next = current.copy(month = month + 1)
                        onChange(next.copy(day = Dates.clampDay(next.day, next.month, next.year)))
                    },
                    modifier = Modifier.weight(1.2f),
                )
            }
            key(resetKey, yearList) {
                Wheel(
                    labels = remember(yearList) { yearList.map(Int::toString) },
                    selected = (value.year - years.first).coerceIn(0, yearList.lastIndex),
                    loop = false,
                    description = strings.year,
                    haptics = haptics,
                    onSelected = { index ->
                        val next = current.copy(year = yearList[index])
                        onChange(next.copy(day = Dates.clampDay(next.day, next.month, next.year)))
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        SelectionLine(Modifier.align(Alignment.TopStart).offset(y = ROW * 2 - 1.dp))
        SelectionLine(Modifier.align(Alignment.TopStart).offset(y = ROW * 3 - 1.dp))
    }
}

@Composable
private fun SelectionLine(modifier: Modifier) {
    Box(modifier.fillMaxWidth().height(2.dp).background(Neon.Accent))
}

@Composable
private fun Wheel(
    labels: List<String>,
    selected: Int,
    loop: Boolean,
    description: String,
    haptics: Boolean,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val count = labels.size
    val total = if (loop) count * LOOPS else count
    val state = rememberLazyListState(if (loop) count * (LOOPS / 2) + selected else selected)
    val fling = rememberSnapFlingBehavior(state, SnapPosition.Center)
    val centered by remember { derivedStateOf { centeredIndex(state.layoutInfo) ?: state.firstVisibleItemIndex } }
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val report by rememberUpdatedState(onSelected)
    val buzz by rememberUpdatedState(haptics)

    LaunchedEffect(state) {
        snapshotFlow { centered }
            .distinctUntilChanged()
            .drop(1)
            .collect { if (buzz) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress }
            .distinctUntilChanged()
            .drop(1)
            .filter { !it }
            .collect {
                if (buzz) view.settle()
                report(centered % count)
            }
    }

    fun step(delta: Int): Boolean {
        val target = (centered + delta).coerceIn(0, total - 1)
        scope.launch {
            state.animateScrollToItem(target)
            report(target % count)
        }
        return true
    }

    LazyColumn(
        state = state,
        flingBehavior = fling,
        contentPadding = PaddingValues(vertical = ROW * 2),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxHeight()
            .clearAndSetSemantics {
                contentDescription = description
                stateDescription = labels[centered % count]
                customActions = listOf(
                    CustomAccessibilityAction(strings.nextValue) { step(1) },
                    CustomAccessibilityAction(strings.previousValue) { step(-1) },
                )
            },
    ) {
        items(total) { index ->
            WheelItem(labels[index % count], index, index == centered, state)
        }
    }
}

@Composable
private fun WheelItem(label: String, index: Int, isCenter: Boolean, state: LazyListState) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(ROW)
            .graphicsLayer {
                val info = state.layoutInfo
                val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return@graphicsLayer
                val center = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                val distance = ((item.offset + item.size / 2f) - center) / item.size
                val far = abs(distance).coerceAtMost(2.5f)
                val shrink = lerp(1f, 22f / 30f, far.coerceAtMost(1f))
                scaleX = shrink
                scaleY = shrink
                rotationX = -distance.coerceIn(-2.5f, 2.5f) * 16f
                alpha = 1f - far * 0.3f
                cameraDistance = 12f * density
            },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = display(30.sp, if (isCenter) Neon.Ink else Neon.WheelDim), maxLines = 1, softWrap = false)
    }
}

private fun centeredIndex(info: LazyListLayoutInfo): Int? {
    val center = (info.viewportStartOffset + info.viewportEndOffset) / 2f
    return info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2f - center) }?.index
}

private fun View.settle() {
    performHapticFeedback(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.VIRTUAL_KEY,
    )
}
