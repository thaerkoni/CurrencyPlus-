package com.currencyplus.converter.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.currencyplus.converter.data.model.AppThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = RoyalMidnightNavy,
    primaryContainer = DarkCardElevated,
    onPrimaryContainer = ChampagneGoldLight,
    secondary = SecondaryText,
    onSecondary = RoyalMidnightNavy,
    background = RoyalMidnightNavy,
    onBackground = PureWhite,
    surface = DarkCardBackground,
    onSurface = PureWhite,
    surfaceVariant = DarkCardElevated,
    onSurfaceVariant = SecondaryText,
    outline = DarkBorder,
    error = NegativeRed,
    onError = PureWhite
)

private val LightColorScheme = lightColorScheme(
    primary = ChampagneGoldDark,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFF3E9D8),
    onPrimaryContainer = RoyalMidnightNavy,
    secondary = LightSecondaryText,
    onSecondary = PureWhite,
    background = LightBackground,
    onBackground = RoyalMidnightNavy,
    surface = PureWhite,
    onSurface = RoyalMidnightNavy,
    surfaceVariant = Color(0xFFEEF2F8),
    onSurfaceVariant = LightSecondaryText,
    outline = LightBorder,
    error = NegativeRed,
    onError = PureWhite
)

@Immutable
data class CurrencyPlusExtendedColors(
    val isDark: Boolean,
    val cardBackground: Color,
    val cardBorder: Color,
    val accentGold: Color,
    val accentGoldSoft: Color,
    val chartLine: Color,
    val chartFillTop: Color,
    val chartGrid: Color,
    val mutedText: Color,
    val positive: Color,
    val negative: Color,
    val warning: Color
)

private val DarkExtended = CurrencyPlusExtendedColors(
    isDark = true,
    cardBackground = DarkCardBackground,
    cardBorder = DarkBorder,
    accentGold = ChampagneGold,
    accentGoldSoft = ChampagneGold.copy(alpha = 0.16f),
    chartLine = ChampagneGold,
    chartFillTop = ChampagneGold.copy(alpha = 0.28f),
    chartGrid = PureWhite.copy(alpha = 0.08f),
    mutedText = SecondaryText,
    positive = PositiveGreen,
    negative = NegativeRed,
    warning = WarningAmber
)

private val LightExtended = CurrencyPlusExtendedColors(
    isDark = false,
    cardBackground = PureWhite,
    cardBorder = LightBorder,
    accentGold = ChampagneGoldDark,
    accentGoldSoft = ChampagneGold.copy(alpha = 0.18f),
    chartLine = Color(0xFFB38B47),
    chartFillTop = ChampagneGold.copy(alpha = 0.26f),
    chartGrid = RoyalMidnightNavy.copy(alpha = 0.09f),
    mutedText = LightSecondaryText,
    positive = PositiveGreen,
    negative = NegativeRed,
    warning = Color(0xFFB87D14)
)

val LocalCurrencyPlusColors = staticCompositionLocalOf { DarkExtended }

object CurrencyPlusThemeDefaults {
    val colors: CurrencyPlusExtendedColors
        @Composable get() = LocalCurrencyPlusColors.current
}

@Composable
fun CurrencyPlusTheme(
    themeMode: AppThemeMode,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val scheme = if (useDark) DarkColorScheme else LightColorScheme
    val extended = if (useDark) DarkExtended else LightExtended

    CompositionLocalProvider(LocalCurrencyPlusColors provides extended) {
        MaterialTheme(
            colorScheme = scheme,
            typography = CurrencyPlusTypography,
            content = content
        )
    }
}
