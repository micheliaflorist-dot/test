package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VantaraGold,
    onPrimary = VantaraNavyDark,
    primaryContainer = VantaraGoldContainer,
    onPrimaryContainer = VantaraGoldLight,
    secondary = VantaraBlueAccent,
    onSecondary = VantaraNavyDark,
    background = VantaraNavyDark,
    onBackground = TextPrimaryDark,
    surface = VantaraNavySurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = VantaraNavyCard,
    onSurfaceVariant = TextSecondaryDark,
    outline = Color(0xFF334155),
    error = StatusRejected
)

private val LightColorScheme = lightColorScheme(
    primary = VantaraNavyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = VantaraGoldLight,
    secondary = VantaraGoldDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = Color(0xFFCBD5E1),
    error = StatusRejected
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent luxury corporate palette
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
