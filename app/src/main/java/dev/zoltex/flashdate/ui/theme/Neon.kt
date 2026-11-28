@file:OptIn(ExperimentalTextApi::class)

package dev.zoltex.flashdate.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import dev.zoltex.flashdate.R

object Neon {
    val Background = Color(0xFF000000)
    val Ink = Color(0xFFFFFFFF)
    val Mute = Color(0xFF808080)
    val Accent = Color(0xFFFF4F8A)
    val OnAccent = Color(0xFF000000)
    val Surface = Color(0xFF141414)
    val Secondary = Color(0xFF161616)
    val SecondaryBorder = Color(0xFF2C2C2C)
    val Divider = Color(0xFF222222)
    val Inactive = Color(0xFF2E2E2E)
    val Danger = Color(0xFFFF453A)
    val IconBox = Color(0xFF151515)
    val HintBox = Color(0xFF1A1A1A)
    val WheelDim = Color(0xFF4A4A4A)
    val Knob = Color(0xFF777777)
    val Grab = Color(0xFF333333)
    val ThumbYear = Color(0xFF888888)
}

val DisplayFont = FontFamily(
    Font(
        R.font.big_shoulders_display_variable,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(FontVariation.weight(900)),
    ),
)

val BodyFont = FontFamily(
    Font(
        R.font.inter_tight_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        R.font.inter_tight_variable,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
    ),
)

private val CenteredLines = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

fun display(size: TextUnit, color: Color = Neon.Ink) = TextStyle(
    color = color,
    fontFamily = DisplayFont,
    fontWeight = FontWeight.Black,
    fontSize = size,
    lineHeight = 1.2.em,
    lineHeightStyle = CenteredLines,
)

fun body(size: TextUnit, color: Color = Neon.Mute, weight: FontWeight = FontWeight.Bold) = TextStyle(
    color = color,
    fontFamily = BodyFont,
    fontWeight = weight,
    fontSize = size,
    lineHeight = 1.35.em,
    lineHeightStyle = CenteredLines,
)
