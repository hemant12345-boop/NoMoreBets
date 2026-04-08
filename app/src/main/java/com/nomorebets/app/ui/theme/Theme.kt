package com.nomorebets.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Orange40,
    onPrimary = White,
    primaryContainer = OrangeLight,
    onPrimaryContainer = Orange40,
    secondary = Amber40,
    onSecondary = White,
    background = OrangeSurface,
    onBackground = Grey10,
    surface = White,
    onSurface = Grey10,
    surfaceVariant = Grey90,
    onSurfaceVariant = Grey60,
    error = ErrorRed,
)

private val DarkColorScheme = darkColorScheme(
    primary = Orange80,
    onPrimary = Grey10,
    primaryContainer = Orange40,
    onPrimaryContainer = OrangeLight,
    secondary = Amber80,
    onSecondary = Grey10,
    background = Grey20,
    onBackground = White,
    surface = Grey20,
    onSurface = White,
    surfaceVariant = Grey10,
    onSurfaceVariant = Grey90,
    error = ErrorRed,
)

@Composable
fun NoMoreBetsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}