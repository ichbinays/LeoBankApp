package com.example.leobank.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class AppThemeMode {
    SYSTEM, LIGHT, DARK
}

@Immutable
data class LeoColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val actionButton: Color,
    val actionButtonIcon: Color,
    val banner: Color,
    val navBar: Color,
    val navBarActiveIcon: Color,
    val navBarInactiveIcon: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val cardPreviewBg: Color,
    val cardPreviewBorder: Color,
    val accent: Color,
    val toggleActive: Color,
    val cardInputBorder: Color,
    val cardInputBg: Color,
    val divider: Color,
    val iconTileBg: Color,
    val homeTopGradient: List<Color>,
    val savingsTopGradient: List<Color>,
    val investTopGradient: List<Color>,
    val edvTopGradient: List<Color>,
    val transferTopGradient: List<Color>,
    val topUpTopGradient: List<Color>,
    val paymentsTopGradient: List<Color>
)

val DarkLeoColors = LeoColors(
    isDark = true,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    actionButton = DarkActionButton,
    actionButtonIcon = DarkActionButtonIcon,
    banner = DarkBanner,
    navBar = DarkNavBar,
    navBarActiveIcon = DarkNavBarActiveIcon,
    navBarInactiveIcon = DarkNavBarInactiveIcon,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textMuted = DarkTextDisabled,
    cardPreviewBg = DarkCardPreviewBg,
    cardPreviewBorder = DarkCardPreviewBorder,
    accent = DarkAccentPurple,
    toggleActive = DarkAccentPurple,
    cardInputBorder = DarkAccentPurple,
    cardInputBg = DarkCardPreviewBg,
    divider = DarkBorderColor,
    iconTileBg = DarkSurfaceVariant,
    homeTopGradient = listOf(DarkBackground, DarkBackground),
    savingsTopGradient = listOf(DarkBackground, DarkBackground),
    investTopGradient = listOf(DarkBackground, DarkBackground),
    edvTopGradient = listOf(DarkBackground, DarkBackground),
    transferTopGradient = listOf(DarkBackground, DarkBackground),
    topUpTopGradient = listOf(DarkBackground, DarkBackground),
    paymentsTopGradient = listOf(DarkBackground, DarkBackground)
)

val LightLeoColors = LeoColors(
    isDark = false,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    actionButton = LightActionButton,
    actionButtonIcon = LightActionButtonIcon,
    banner = LightBanner,
    navBar = LightNavBar,
    navBarActiveIcon = LightNavBarActiveIcon,
    navBarInactiveIcon = LightNavBarInactiveIcon,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextDisabled,
    cardPreviewBg = LightCardPreviewBg,
    cardPreviewBorder = LightCardPreviewBorder,
    accent = LightAccentBlack,
    toggleActive = LightAccentBlack,
    cardInputBorder = Color(0xFF1C1C1E),
    cardInputBg = Color(0xFF1C1C1E),
    divider = Color(0xFFE5E5EA),
    iconTileBg = Color(0xFFF2F2F7),
    homeTopGradient = listOf(LightHomeGradientTop, LightHomeGradientBottom),
    savingsTopGradient = listOf(LightSavingsGradientTop, LightSavingsGradientBottom),
    investTopGradient = listOf(LightInvestGradientTop, LightInvestGradientBottom),
    edvTopGradient = listOf(LightEdvGradientTop, LightEdvGradientBottom),
    transferTopGradient = listOf(LightTransferGradientTop, LightTransferGradientBottom),
    topUpTopGradient = listOf(LightTopUpGradientTop, LightTopUpGradientBottom),
    paymentsTopGradient = listOf(LightPaymentsGradientTop, LightPaymentsGradientBottom)
)

val LocalLeoColors = staticCompositionLocalOf { DarkLeoColors }

object LeoTheme {
    val colors: LeoColors
        @Composable
        @ReadOnlyComposable
        get() = LocalLeoColors.current
}

private val LeoDarkColorScheme = darkColorScheme(
    primary = DarkAccentPurple,
    onPrimary = Color.Black,
    secondary = DarkAccentPurpleLink,
    onSecondary = Color.Black,
    tertiary = DarkSuccessTeal,
    onTertiary = Color.Black,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkTextSecondary,
    error = DarkAlertBadge,
    onError = Color.White
)

private val LeoLightColorScheme = lightColorScheme(
    primary = LightAccentBlack,
    onPrimary = Color.White,
    secondary = DarkAccentPurpleLink,
    onSecondary = Color.White,
    tertiary = LightSuccessRed,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    error = LightSuccessRed,
    onError = Color.White
)

@Composable
fun LeoBankTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val leoColors = if (darkTheme) DarkLeoColors else LightLeoColors
    val colorScheme = if (darkTheme) LeoDarkColorScheme else LeoLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalLeoColors provides leoColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
