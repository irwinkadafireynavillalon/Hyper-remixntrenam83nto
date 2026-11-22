package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = ObsidianDark,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = GoldBright,
    secondary = SilverPrimary,
    onSecondary = ObsidianDark,
    secondaryContainer = SilverContainerDark,
    onSecondaryContainer = SilverBright,
    tertiary = GoldBright,
    onTertiary = ObsidianDark,
    background = ObsidianDark,
    onBackground = SilverText,
    surface = ObsidianSurface,
    onSurface = SilverText,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = SilverPrimary,
    outline = GoldBorder,
    outlineVariant = SilverBorder
)

private val LightColorScheme = lightColorScheme(
    primary = GoldDark,
    onPrimary = PlatinumSurface,
    primaryContainer = GoldContainerLight,
    onPrimaryContainer = GoldDark,
    secondary = SilverDark,
    onSecondary = PlatinumSurface,
    secondaryContainer = SilverContainerLight,
    onSecondaryContainer = ObsidianDark,
    tertiary = GoldPrimary,
    onTertiary = PlatinumSurface,
    background = PlatinumLight,
    onBackground = ObsidianDark,
    surface = PlatinumSurface,
    onSurface = ObsidianDark,
    surfaceVariant = PlatinumCard,
    onSurfaceVariant = SilverDark,
    outline = GoldDark,
    outlineVariant = PlatinumBorder
)

@Composable
fun HyperAOTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
