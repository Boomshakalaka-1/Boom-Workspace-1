package com.marathoncoach.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CoachOrange,
    onPrimary = TextPrimary,
    primaryContainer = CoachOrangeDark,
    onPrimaryContainer = CoachOrangeLight,
    secondary = CoachPurple,
    onSecondary = TextPrimary,
    secondaryContainer = CoachPurpleDark,
    onSecondaryContainer = CoachPurpleLight,
    tertiary = CoachTeal,
    onTertiary = DarkBackground,
    tertiaryContainer = CoachTealDark,
    onTertiaryContainer = CoachTealLight,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextSecondary,
    error = WallRed,
    onError = TextPrimary
)

@Composable
fun MarathonCoachTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
