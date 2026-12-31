package io.github.mthanki.nimesha.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.mthanki.nimesha.data.ThemeMode

val LocalNimeshaPalette = staticCompositionLocalOf { DarkNimeshaPalette }

@Composable
fun NimeshaTheme(
    themeMode: ThemeMode,
    redNightMode: Boolean,
    content: @Composable () -> Unit
) {
    val palette = when {
        redNightMode -> RedNightNimeshaPalette
        themeMode == ThemeMode.DARK -> DarkNimeshaPalette
        themeMode == ThemeMode.LIGHT -> LightNimeshaPalette
        isSystemInDarkTheme() -> DarkNimeshaPalette
        else -> LightNimeshaPalette
    }

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            secondary = palette.gold,
            tertiary = palette.vermilion,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.surfaceElevated,
            onPrimary = palette.background,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            secondary = palette.gold,
            tertiary = palette.vermilion,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.surfaceElevated,
            onPrimary = palette.surface,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    }

    CompositionLocalProvider(LocalNimeshaPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
