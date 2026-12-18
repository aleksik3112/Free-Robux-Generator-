package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

enum class AccentTheme(val id: String, val label: String) {
    EMERALD("emerald", "Emerald Mint"),
    COBALT("cobalt", "Cyber Cobalt"),
    GOLD("gold", "Amber Gold"),
}

private val BloxShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private data class AccentPalette(
    val primary: androidx.compose.ui.graphics.Color,
    val onPrimary: androidx.compose.ui.graphics.Color,
    val primaryContainer: androidx.compose.ui.graphics.Color,
    val onPrimaryContainer: androidx.compose.ui.graphics.Color,
    val secondary: androidx.compose.ui.graphics.Color,
    val onSecondary: androidx.compose.ui.graphics.Color,
    val secondaryContainer: androidx.compose.ui.graphics.Color,
    val onSecondaryContainer: androidx.compose.ui.graphics.Color,
)

private fun buildLightScheme(accent: AccentTheme): ColorScheme {
    val palette = when (accent) {
        AccentTheme.EMERALD -> AccentPalette(
            EmeraldPrimaryLight, EmeraldOnPrimaryLight, EmeraldContainerLight, EmeraldOnContainerLight,
            CobaltPrimaryLight, CobaltOnPrimaryLight, CobaltContainerLight, CobaltOnContainerLight,
        )
        AccentTheme.COBALT -> AccentPalette(
            CobaltPrimaryLight, CobaltOnPrimaryLight, CobaltContainerLight, CobaltOnContainerLight,
            EmeraldPrimaryLight, EmeraldOnPrimaryLight, EmeraldContainerLight, EmeraldOnContainerLight,
        )
        AccentTheme.GOLD -> AccentPalette(
            GoldPrimaryLight, GoldOnPrimaryLight, GoldContainerLight, GoldOnContainerLight,
            CobaltPrimaryLight, CobaltOnPrimaryLight, CobaltContainerLight, CobaltOnContainerLight,
        )
    }
    return lightColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.primaryContainer,
        onPrimaryContainer = palette.onPrimaryContainer,
        secondary = palette.secondary,
        onSecondary = palette.onSecondary,
        secondaryContainer = palette.secondaryContainer,
        onSecondaryContainer = palette.onSecondaryContainer,
        tertiary = GoldPrimaryLight,
        onTertiary = GoldOnPrimaryLight,
        tertiaryContainer = GoldContainerLight,
        onTertiaryContainer = GoldOnContainerLight,
        background = LightBackground,
        onBackground = LightOnBackground,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = LightOnSurfaceVariant,
        surfaceContainerLowest = LightSurface,
        surfaceContainerLow = LightSurfaceContainerLow,
        surfaceContainer = LightSurfaceVariant,
        surfaceContainerHigh = LightSurfaceContainerHigh,
        surfaceContainerHighest = LightOutlineVariant,
        outline = LightOutline,
        outlineVariant = LightOutlineVariant,
        error = ErrorCoral,
        errorContainer = ErrorContainerLight,
    )
}

private fun buildDarkScheme(accent: AccentTheme): ColorScheme {
    val palette = when (accent) {
        AccentTheme.EMERALD -> AccentPalette(
            EmeraldPrimaryDark, EmeraldOnPrimaryDark, EmeraldContainerDark, EmeraldOnContainerDark,
            CobaltPrimaryDark, CobaltOnPrimaryDark, CobaltContainerDark, CobaltOnContainerDark,
        )
        AccentTheme.COBALT -> AccentPalette(
            CobaltPrimaryDark, CobaltOnPrimaryDark, CobaltContainerDark, CobaltOnContainerDark,
            EmeraldPrimaryDark, EmeraldOnPrimaryDark, EmeraldContainerDark, EmeraldOnContainerDark,
        )
        AccentTheme.GOLD -> AccentPalette(
            GoldPrimaryDark, GoldOnPrimaryDark, GoldContainerDark, GoldOnContainerDark,
            CobaltPrimaryDark, CobaltOnPrimaryDark, CobaltContainerDark, CobaltOnContainerDark,
        )
    }
    return darkColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.primaryContainer,
        onPrimaryContainer = palette.onPrimaryContainer,
        secondary = palette.secondary,
        onSecondary = palette.onSecondary,
        secondaryContainer = palette.secondaryContainer,
        onSecondaryContainer = palette.onSecondaryContainer,
        tertiary = GoldPrimaryDark,
        onTertiary = GoldOnPrimaryDark,
        tertiaryContainer = GoldContainerDark,
        onTertiaryContainer = GoldOnContainerDark,
        background = DarkBackground,
        onBackground = DarkOnBackground,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkOnSurfaceVariant,
        surfaceContainerLowest = DarkBackground,
        surfaceContainerLow = DarkSurfaceContainerLow,
        surfaceContainer = DarkSurface,
        surfaceContainerHigh = DarkSurfaceContainerHigh,
        surfaceContainerHighest = DarkSurfaceVariant,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVariant,
        error = ErrorCoral,
        errorContainer = ErrorContainerDark,
    )
}

@Composable
fun BloxPointsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentTheme: AccentTheme = AccentTheme.EMERALD,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) buildDarkScheme(accentTheme) else buildLightScheme(accentTheme)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = BloxTypography,
        shapes = BloxShapes,
        content = content,
    )
}
