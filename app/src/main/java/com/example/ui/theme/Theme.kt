package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val SteamColorScheme = darkColorScheme(
    primary = SteamBlueLight,
    onPrimary = SteamDarkBg,
    primaryContainer = SteamSurfaceLight,
    onPrimaryContainer = SteamTextWhite,
    secondary = SteamGreenHighlight,
    onSecondary = SteamDarkBg,
    secondaryContainer = SteamGreenDark,
    onSecondaryContainer = SteamGreenHighlight,
    tertiary = SteamAccent,
    onTertiary = SteamTextWhite,
    background = SteamDarkBg,
    onBackground = SteamTextWhite,
    surface = SteamHeaderBg,
    onSurface = SteamTextWhite,
    surfaceVariant = SteamSurface,
    onSurfaceVariant = SteamTextMuted,
    outline = SteamBorder,
    error = CyberGlitchRed,
    onError = SteamTextWhite
)

@Composable
fun GamingDnaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = SteamDarkBg.toArgb()
            window.navigationBarColor = SteamDarkBg.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = SteamColorScheme,
        typography = Typography,
        content = content
    )
}
