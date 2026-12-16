package com.lassehartmann.sleeperagent.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import com.lassehartmann.sleeperagent.R

object NothingColors {
    val Black = Color(0xFF000000)
    val Surface = Color(0xFF161618)
    val Border = Color(0xFF2B2B2E)
    val TextPrimary = Color(0xFFF5F5F5)
    val TextSecondary = Color(0xFF8E8E93)
    val Red = Color(0xFFD71921)
}

@OptIn(ExperimentalTextApi::class)
val DotMatrixFontFamily = FontFamily(
    Font(
        resId = R.font.doto,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(600),
            FontVariation.Setting("ROND", 100f),
        ),
    ),
    Font(
        resId = R.font.doto,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800),
            FontVariation.Setting("ROND", 100f),
        ),
    ),
)

private val NothingWearColorScheme = ColorScheme(
    primary = NothingColors.Red,
    onPrimary = NothingColors.TextPrimary,
    surfaceContainer = NothingColors.Surface,
    surfaceContainerLow = NothingColors.Black,
    surfaceContainerHigh = NothingColors.Surface,
    background = NothingColors.Black,
    onBackground = NothingColors.TextPrimary,
    onSurface = NothingColors.TextPrimary,
    onSurfaceVariant = NothingColors.TextSecondary,
    outline = NothingColors.Border,
    outlineVariant = NothingColors.Border,
)

@Composable
fun NothingWearTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NothingWearColorScheme,
        content = content,
    )
}
