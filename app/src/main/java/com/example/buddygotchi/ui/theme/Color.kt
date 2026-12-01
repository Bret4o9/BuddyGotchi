package com.example.buddygotchi.ui.theme

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color

object AppThemeState {
    val isLightModeState = mutableStateOf(false)
}

// Explicit Dark Mode constants
val NothingDarkBlack = Color(0xFF000000)
val NothingDarkBg = Color(0xFF080808)
val NothingDarkCard = Color(0xFF141414)
val NothingDarkVariant = Color(0xFF1E1E1E)
val NothingDarkBorderColor = Color(0xFF333333)
val NothingDarkTextPrimary = Color(0xFFF5F5F5)
val NothingDarkTextSecondary = Color(0xFFB5B5B5)
val NothingDarkTextTertiary = Color(0xFF949494)
val NothingDarkRedDim = Color(0xFF3B0C0E)

// Explicit Light Mode constants (inverted Nothing OS monochrome aesthetic)
val NothingLightWhite = Color(0xFFFFFFFF)
val NothingLightBg = Color(0xFFF4F4F4)
val NothingLightCard = Color(0xFFFFFFFF)
val NothingLightVariant = Color(0xFFE9E9E9)
val NothingLightBorderColor = Color(0xFFCCCCCC)
val NothingLightTextPrimary = Color(0xFF0A0A0A)
val NothingLightTextSecondary = Color(0xFF4A4A4A)
val NothingLightTextTertiary = Color(0xFF6B6B6B)
val NothingLightRedDim = Color(0xFFFFD8D9)

// Reactive Nothing OS Palette (automatically inverts between Dark Mode and Light Mode)
val NothingBlack: Color
    get() = if (AppThemeState.isLightModeState.value) NothingLightWhite else NothingDarkBlack

val NothingDarkBackground: Color
    get() = if (AppThemeState.isLightModeState.value) NothingLightBg else NothingDarkBg

val NothingCardSurface: Color
    get() = if (AppThemeState.isLightModeState.value) NothingLightCard else NothingDarkCard

val NothingSurfaceVariant: Color
    get() = if (AppThemeState.isLightModeState.value) NothingLightVariant else NothingDarkVariant

val NothingBorder: Color
    get() = if (AppThemeState.isLightModeState.value) NothingLightBorderColor else NothingDarkBorderColor

val NothingWhite: Color
    get() = if (AppThemeState.isLightModeState.value) NothingLightTextPrimary else NothingDarkTextPrimary

val NothingTextSecondary: Color
    get() = if (AppThemeState.isLightModeState.value) NothingLightTextSecondary else NothingDarkTextSecondary

val NothingTextTertiary: Color
    get() = if (AppThemeState.isLightModeState.value) NothingLightTextTertiary else NothingDarkTextTertiary

// Nothing Signature Red Accent (preserved across both Dark & Light modes)
val NothingRed = Color(0xFFE5252A)

val NothingRedDim: Color
    get() = if (AppThemeState.isLightModeState.value) NothingLightRedDim else NothingDarkRedDim

val NothingRedGlow = Color(0x33E5252A)
