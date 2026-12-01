package com.example.buddygotchi.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NothingDarkColorScheme = darkColorScheme(
    primary = NothingRed,
    onPrimary = Color.White,
    primaryContainer = NothingDarkRedDim,
    onPrimaryContainer = Color.White,
    secondary = NothingDarkTextSecondary,
    onSecondary = NothingDarkTextPrimary,
    tertiary = NothingRed,
    onTertiary = Color.White,
    background = NothingDarkBlack,
    onBackground = NothingDarkTextPrimary,
    surface = NothingDarkCard,
    onSurface = NothingDarkTextPrimary,
    surfaceVariant = NothingDarkVariant,
    onSurfaceVariant = NothingDarkTextPrimary,
    outline = NothingDarkTextTertiary,
    outlineVariant = NothingDarkBorderColor
)

private val NothingLightColorScheme = lightColorScheme(
    primary = NothingRed,
    onPrimary = Color.White,
    primaryContainer = NothingLightRedDim,
    onPrimaryContainer = NothingLightTextPrimary,
    secondary = NothingLightTextSecondary,
    onSecondary = NothingLightTextPrimary,
    tertiary = NothingRed,
    onTertiary = Color.White,
    background = NothingLightBg,
    onBackground = NothingLightTextPrimary,
    surface = NothingLightCard,
    onSurface = NothingLightTextPrimary,
    surfaceVariant = NothingLightVariant,
    onSurfaceVariant = NothingLightTextPrimary,
    outline = NothingLightTextTertiary,
    outlineVariant = NothingLightBorderColor
)

@Composable
fun BuddyGotchiTheme(
    darkTheme: Boolean = !AppThemeState.isLightModeState.value,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isLight = !darkTheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = isLight
                controller.isAppearanceLightNavigationBars = isLight
            }
        }
    }

    MaterialTheme(
        colorScheme = if (isLight) NothingLightColorScheme else NothingDarkColorScheme,
        typography = Typography,
        content = content
    )
}
