package dev.zoltex.flashdate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zoltex.flashdate.domain.GameRecord
import dev.zoltex.flashdate.domain.Stats
import dev.zoltex.flashdate.domain.StatsSummary
import dev.zoltex.flashdate.ui.components.DateStamp
import dev.zoltex.flashdate.ui.components.Glyph
import dev.zoltex.flashdate.ui.components.IconTap
import dev.zoltex.flashdate.ui.components.PhotoImage
import dev.zoltex.flashdate.ui.components.TextTabs
import dev.zoltex.flashdate.ui.theme.LocalStrings
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.body
import dev.zoltex.flashdate.ui.theme.display

@Composable
fun StatsScreen(summary: StatsSummary, onBack: () -> Unit) {
    val strings = LocalStrings.current
    Screen(Modifier.verticalScroll(rememberScrollState())) {
        TitleBar(strings.stats, onBack)
        BasicText(
            summary.average.toString(),
            style = display(80.sp, Neon.Accent),
            modifier = Modifier.semantics { contentDescription = strings.averageScore(summary.average) },
            maxLines = 1,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Tile(strings.games, summary.games.toString(), Modifier.weight(1f), radius = 10.dp, valueSize = 22)
            Tile(strings.best, summary.best.toString(), Modifier.weight(1f), radius = 10.dp, valueSize = 22)
            Tile(strings.gap, "${summary.medianGap} ${strings.dayUnit}", Modifier.weight(1f), radius = 10.dp, valueSize = 22)
        }
        SectionLabel(strings.scores)
        val most = (summary.buckets.maxOrNull() ?: 0).coerceAtLeast(1)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Stats.BUCKET_LABELS.forEachIndexed { index, label ->
                val value = summary.buckets[index]
                Bar(label, value.toString(), value / most.toFloat(), index < 3)
            }
        }
        SectionLabel(strings.bestYears)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            summary.bestYears.forEach { (year, score) -> Bar(year.toString(), score.toString(), score / 100f, true) }
        }
    }
}

@Composable
private fun Bar(label: String, value: String, fraction: Float, accent: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "$label : $value" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BasicText(label, style = body(11.sp, Neon.Ink), modifier = Modifier.width(44.dp), maxLines = 1)
        Box(Modifier.weight(1f)) {
            if (fraction > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .height(14.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (accent) Neon.Accent else Neon.Inactive),
                )
            }
        }
        BasicText(value, style = body(11.sp, Neon.Ink).copy(textAlign = TextAlign.End), modifier = Modifier.width(26.dp), maxLines = 1)
    }
}

fun sortHistory(games: List<GameRecord>, tab: Int): List<GameRecord> = when (tab) {
    1 -> games.sortedByDescending { it.score }
    2 -> games.sortedByDescending { it.trueDate }
    else -> games.sortedByDescending { it.playedAt }
}

@Composable
fun HistoryScreen(games: List<GameRecord>, tab: Int, onTab: (Int) -> Unit, onOpen: (Long) -> Unit, onBack: () -> Unit) {
    val strings = LocalStrings.current
    Screen {
        TitleBar(strings.history, onBack)
        TextTabs(strings.historyTabs, tab, onTab)
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(sortHistory(games, tab), key = { it.id }) { game -> Thumbnail(game) { onOpen(game.id) } }
        }
    }
}

@Composable
private fun Thumbnail(game: GameRecord, onClick: () -> Unit) {
    val description = LocalStrings.current.scoreAndYear(game.score, game.trueDate.year)
    Box(
        Modifier
            .aspectRatio(3f / 4f)
            .clip(RoundedCornerShape(9.dp))
            .background(Neon.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        PhotoImage(game.photoId, "", Modifier.fillMaxSize())
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Neon.Background)
                .padding(start = 6.dp, end = 6.dp, top = 3.dp, bottom = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(game.score.toString(), style = display(17.sp), maxLines = 1)
            BasicText(game.trueDate.year.toString(), style = display(11.sp, Neon.ThumbYear), maxLines = 1)
        }
    }
}

@Composable
fun PlayedPhotoScreen(game: GameRecord, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val stamp = strings.stampWords(game.trueDate)
    Screen {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTap(Glyph.Close, strings.close, onBack, Modifier.offset(x = (-13).dp))
        }
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Neon.Surface),
        ) {
            PhotoImage(game.photoId, strings.playedPhoto, Modifier.fillMaxSize())
            DateStamp(
                stamp,
                Modifier
                    .align(Alignment.BottomCenter)
                    .clearAndSetSemantics { contentDescription = stamp.joinToString(" ") },
            )
        }
        ScoreLine(game.score, game.score)
    }
}
