package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.local.ThemeMode

@Immutable
data class XExtendedColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val elevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val accent: Color,
    val accentContainer: Color,
    val likePink: Color,
    val repostGreen: Color,
    val verifiedGold: Color,
    val isDark: Boolean,
    val mode: ThemeMode
)

private val LightsOutExtended = XExtendedColors(
    background = LightsOutBackground,
    surface = LightsOutSurface,
    surfaceVariant = LightsOutSurfaceVariant,
    elevated = LightsOutElevated,
    textPrimary = LightsOutTextPrimary,
    textSecondary = LightsOutTextSecondary,
    divider = LightsOutDivider,
    accent = XBlue,
    accentContainer = XBlueContainerDark,
    likePink = XLikePink,
    repostGreen = XRepostGreen,
    verifiedGold = XVerifiedGold,
    isDark = true,
    mode = ThemeMode.LIGHTS_OUT
)

private val DimExtended = XExtendedColors(
    background = DimBackground,
    surface = DimSurface,
    surfaceVariant = DimSurfaceVariant,
    elevated = DimElevated,
    textPrimary = DimTextPrimary,
    textSecondary = DimTextSecondary,
    divider = DimDivider,
    accent = XBlue,
    accentContainer = XBlueContainerDark,
    likePink = XLikePink,
    repostGreen = XRepostGreen,
    verifiedGold = XVerifiedGold,
    isDark = true,
    mode = ThemeMode.DIM
)

private val LightExtended = XExtendedColors(
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    elevated = LightElevated,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    divider = LightDivider,
    accent = XBlue,
    accentContainer = XBlueContainerLight,
    likePink = XLikePink,
    repostGreen = XRepostGreen,
    verifiedGold = XVerifiedGold,
    isDark = false,
    mode = ThemeMode.LIGHT
)

val LocalXColors = staticCompositionLocalOf { LightsOutExtended }

object XTheme {
    val colors: XExtendedColors
        @Composable get() = LocalXColors.current
}

private val LightsOutScheme = darkColorScheme(
    primary = XBlue,
    onPrimary = Color.White,
    primaryContainer = XBlueContainerDark,
    onPrimaryContainer = Color(0xFFD6EEFF),
    secondary = XRepostGreen,
    onSecondary = Color.White,
    tertiary = XLikePink,
    background = LightsOutBackground,
    onBackground = LightsOutTextPrimary,
    surface = LightsOutSurface,
    onSurface = LightsOutTextPrimary,
    surfaceVariant = LightsOutSurfaceVariant,
    onSurfaceVariant = LightsOutTextSecondary,
    outline = LightsOutDivider,
    outlineVariant = LightsOutDivider,
    error = XErrorRed,
    onError = Color.White
)

private val DimScheme = darkColorScheme(
    primary = XBlue,
    onPrimary = Color.White,
    primaryContainer = XBlueContainerDark,
    onPrimaryContainer = Color(0xFFD6EEFF),
    secondary = XRepostGreen,
    onSecondary = Color.White,
    tertiary = XLikePink,
    background = DimBackground,
    onBackground = DimTextPrimary,
    surface = DimSurface,
    onSurface = DimTextPrimary,
    surfaceVariant = DimSurfaceVariant,
    onSurfaceVariant = DimTextSecondary,
    outline = DimDivider,
    outlineVariant = DimDivider,
    error = XErrorRed,
    onError = Color.White
)

private val LightScheme = lightColorScheme(
    primary = XBlue,
    onPrimary = Color.White,
    primaryContainer = XBlueContainerLight,
    onPrimaryContainer = Color(0xFF0A4E7A),
    secondary = XRepostGreen,
    onSecondary = Color.White,
    tertiary = XLikePink,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightDivider,
    outlineVariant = LightDivider,
    error = XErrorRed,
    onError = Color.White
)

@Composable
fun LocalXTheme(
    themeMode: ThemeMode = ThemeMode.LIGHTS_OUT,
    content: @Composable () -> Unit
) {
    val extended = when (themeMode) {
        ThemeMode.LIGHTS_OUT -> LightsOutExtended
        ThemeMode.DIM -> DimExtended
        ThemeMode.LIGHT -> LightExtended
    }
    val scheme = when (themeMode) {
        ThemeMode.LIGHTS_OUT -> LightsOutScheme
        ThemeMode.DIM -> DimScheme
        ThemeMode.LIGHT -> LightScheme
    }

    CompositionLocalProvider(LocalXColors provides extended) {
        MaterialTheme(
            colorScheme = scheme,
            typography = LocalXTypography,
            content = content
        )
    }
}
