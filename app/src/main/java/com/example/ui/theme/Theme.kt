package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val WeirColorScheme = darkColorScheme(
    primary = WeirViolet,
    onPrimary = WeirBackground,
    primaryContainer = WeirVioletDark,
    onPrimaryContainer = WeirVioletLight,
    secondary = WeirMint,
    onSecondary = WeirBackground,
    secondaryContainer = WeirBadgeAgent,
    onSecondaryContainer = WeirMint,
    tertiary = WeirCyan,
    onTertiary = WeirBackground,
    background = WeirBackground,
    onBackground = WeirTextPrimary,
    surface = WeirSurface,
    onSurface = WeirTextPrimary,
    surfaceVariant = WeirSurfaceVariant,
    onSurfaceVariant = WeirTextSecondary,
    outline = WeirBorder,
    outlineVariant = WeirBorderBright,
    error = WeirRose,
    onError = WeirBackground
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = WeirBackground.toArgb()
            window.navigationBarColor = WeirBackground.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = WeirColorScheme,
        typography = Typography,
        content = content
    )
}
