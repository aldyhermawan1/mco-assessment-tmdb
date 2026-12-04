package com.hermaone.mcoassessmenttmdb.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = TmdbLightBlue,
    onPrimary = TmdbDarkBlue,
    secondary = TmdbLightGreen,
    onSecondary = TmdbDarkBlue,
    secondaryContainer = Color(0xFF1F4A6E),
    onSecondaryContainer = TmdbLightGreen,
    tertiary = TmdbLightGreen,
    background = TmdbDarkBlue,
    onBackground = Color(0xFFF1F5F9),
    surface = TmdbDarkBlue,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF17334F),
    onSurfaceVariant = Color(0xFFB4C2D1),
    surfaceContainerLowest = Color(0xFF081A2E),
    surfaceContainerLow = Color(0xFF213F5E),
    surfaceContainer = Color(0xFF0A1D33),
    surfaceContainerHigh = Color(0xFF17334F),
    surfaceContainerHighest = Color(0xFF1E3D5C),
    outline = Color(0xFF6F849A),
    outlineVariant = Color(0xFF2C4A68),
)

// The brand light blue is too pale for text on white, so primary is a darker shade of it
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF01708F),
    onPrimary = Color.White,
    secondary = TmdbDarkBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCDEFF9),
    onSecondaryContainer = TmdbDarkBlue,
    tertiary = Color(0xFF2F7A52),
    background = Color.White,
    onBackground = TmdbDarkBlue,
    surface = Color.White,
    onSurface = TmdbDarkBlue,
    surfaceVariant = Color(0xFFE8EFF5),
    onSurfaceVariant = Color(0xFF4A5D73),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF6F9FB),
    surfaceContainer = Color(0xFFF1F6F9),
    surfaceContainerHigh = Color(0xFFE8EFF5),
    surfaceContainerHighest = Color(0xFFDFE9F1),
    outline = Color(0xFF73879B),
    outlineVariant = Color(0xFFCBD7E2),
)

/** TMDB brand colors. Material dynamic color is not used, so the brand shows on every device. */
@Composable
fun MCOAssessmentTMDBTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
