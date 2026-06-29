package com.fitness.tracker.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Dark color scheme for night mode
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlueLight,
    secondary = AccentPurple,
    tertiary = AccentPink
)

// Light color scheme (main theme used in the app)
private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    secondary = AccentPurple,
    tertiary = AccentPink,
    background = ScreenBackground,
    surface = SurfaceWhite,
    onPrimary = LightText,
    onSecondary = LightText,
    onTertiary = LightText,
    onBackground = DarkText,
    onSurface = DarkText
)

/**
 * Main theme composable that applies colors, typography, and shapes to the entire app
 * Supports dynamic theming on Android 12+ and respects system dark theme preference
 */
@Composable
fun FitnessTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Disabled by default so the app keeps its branded periwinkle palette
    // instead of inheriting wallpaper-based dynamic colors on Android 12+.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}