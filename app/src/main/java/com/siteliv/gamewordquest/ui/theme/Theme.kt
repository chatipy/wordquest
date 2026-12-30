package com.siteliv.gamewordquest.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WordQuestColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = BackgroundDark,
    primaryContainer = NeonGreenDark,
    onPrimaryContainer = TextPrimary,
    secondary = CyanAccent,
    onSecondary = BackgroundDark,
    tertiary = YellowGold,
    onTertiary = BackgroundDark,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = GlassSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    error = RoseAccent,
    onError = TextPrimary,
    outline = GlassBorder
)

private val WordQuestShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun WordQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WordQuestColorScheme,
        typography = WordQuestTypography,
        shapes = WordQuestShapes,
        content = content
    )
}
