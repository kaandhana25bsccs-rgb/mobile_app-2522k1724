package com.griefguide.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = SoftLavender,
    onPrimary = WarmOffWhite,
    primaryContainer = SoftLavenderLight,
    onPrimaryContainer = SoftLavenderDark,
    secondary = MutedBlue,
    onSecondary = WarmOffWhite,
    secondaryContainer = MutedBlueLight,
    onSecondaryContainer = MutedBlueDark,
    tertiary = SageGreen,
    onTertiary = WarmOffWhite,
    tertiaryContainer = SageGreenLight,
    onTertiaryContainer = SageGreenDark,
    background = WarmCream,
    onBackground = GentleCharcoal,
    surface = WarmOffWhite,
    onSurface = GentleCharcoal,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedSlate,
    outline = SoftOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftLavenderLight,
    onPrimary = SoftLavenderDark,
    primaryContainer = SoftLavenderDark,
    onPrimaryContainer = SoftLavenderLight,
    secondary = MutedBlueLight,
    onSecondary = MutedBlueDark,
    secondaryContainer = MutedBlueDark,
    onSecondaryContainer = MutedBlueLight,
    tertiary = SageGreenLight,
    onTertiary = SageGreenDark,
    tertiaryContainer = SageGreenDark,
    onTertiaryContainer = SageGreenLight,
    background = TwilightBackground,
    onBackground = TwilightText,
    surface = TwilightSurface,
    onSurface = TwilightText,
    surfaceVariant = TwilightSurfaceVariant,
    onSurfaceVariant = TwilightTextMuted,
    outline = TwilightOutline
)

@Composable
fun GriefGuideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GriefGuideTypography,
        shapes = GriefGuideShapes,
        content = content
    )
}
