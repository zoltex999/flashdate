package dev.zoltex.flashdate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zoltex.flashdate.ui.components.Glyph
import dev.zoltex.flashdate.ui.components.IconTap
import dev.zoltex.flashdate.ui.theme.LocalStrings
import dev.zoltex.flashdate.ui.theme.Neon
import dev.zoltex.flashdate.ui.theme.display

val PhotoShape = RoundedCornerShape(18.dp)

@Composable
fun Screen(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxSize()
            .background(Neon.Background)
            .systemBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

@Composable
fun TitleBar(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconTap(Glyph.Back, LocalStrings.current.back, onBack, Modifier.offset(x = (-13).dp))
        BasicText(title, style = display(22.sp), modifier = Modifier.offset(x = (-13).dp).semantics { heading() }, maxLines = 1)
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    BasicText(text, style = display(13.sp, Neon.Mute), modifier = modifier.padding(top = 4.dp).semantics { heading() }, maxLines = 1)
}

fun groupedNumber(value: Int): String = value.toString().reversed().chunked(3).joinToString(" ").reversed()
