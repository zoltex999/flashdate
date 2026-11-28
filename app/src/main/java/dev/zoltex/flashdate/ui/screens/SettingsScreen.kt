package dev.zoltex.flashdate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.zoltex.flashdate.data.Prefs
import dev.zoltex.flashdate.domain.Album
import dev.zoltex.flashdate.ui.components.ConfirmDialog
import dev.zoltex.flashdate.ui.components.DangerButton
import dev.zoltex.flashdate.ui.components.StepSlider
import dev.zoltex.flashdate.ui.components.ToggleRow
import dev.zoltex.flashdate.ui.components.ValueRow
import dev.zoltex.flashdate.ui.theme.LocalStrings
import dev.zoltex.flashdate.ui.theme.Neon

@Composable
fun SettingsScreen(
    prefs: Prefs,
    albums: List<Album>,
    confirming: Boolean,
    onBack: () -> Unit,
    onAlbum: (Long, Boolean) -> Unit,
    onMinAge: (Int) -> Unit,
    onVibrations: (Boolean) -> Unit,
    onHints: (Boolean) -> Unit,
    onLanguage: () -> Unit,
    onErase: () -> Unit,
    onConfirmErase: () -> Unit,
    onDismissErase: () -> Unit,
) {
    val strings = LocalStrings.current
    val ageLabel = strings.ageLabels[prefs.minAgeStep]
    Box(Modifier.fillMaxSize()) {
        Screen {
            TitleBar(strings.settings, onBack)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (albums.isNotEmpty()) {
                    SectionLabel(strings.albums)
                    Group {
                        albums.forEachIndexed { index, album ->
                            if (index > 0) Separator()
                            ToggleRow(
                                title = album.name,
                                detail = groupedNumber(album.count),
                                checked = album.bucketId !in prefs.excludedBuckets,
                                onToggle = { onAlbum(album.bucketId, it) },
                            )
                        }
                    }
                }
                SectionLabel("${strings.minAge} · $ageLabel")
                StepSlider(prefs.minAgeStep, Prefs.MIN_AGE_MONTHS.size, ageLabel, onMinAge)
                Group {
                    ToggleRow(strings.vibrations, prefs.vibrations, onVibrations)
                    Separator()
                    ToggleRow(strings.hints, prefs.hints, onHints)
                    Separator()
                    ValueRow(strings.language, prefs.language.label, onLanguage)
                }
            }
            DangerButton(strings.eraseAll, onErase)
        }
        if (confirming) ConfirmDialog(strings.eraseQuestion, strings.erase, onConfirmErase, onDismissErase)
    }
}

@Composable
private fun Group(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Neon.Surface),
    ) { content() }
}

@Composable
private fun Separator() {
    Box(Modifier.fillMaxWidth().height(1.5.dp).background(Neon.Divider))
}
