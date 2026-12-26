package com.sowel.misfinanzas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.sowel.misfinanzas.data.repository.ThemeMode

// Se fijan todos los roles que Material usa en superficies: los que se omiten salen en lila.
private val LightScheme: ColorScheme = lightColorScheme(
    primary = AccentLight,
    onPrimary = PaperLight,
    primaryContainer = Fill3Light,
    onPrimaryContainer = InkLight,
    inversePrimary = AccentDark,
    secondary = InkSecondaryLight,
    onSecondary = PaperLight,
    secondaryContainer = Fill3Light,
    onSecondaryContainer = InkLight,
    tertiary = AccentLight,
    onTertiary = PaperLight,
    tertiaryContainer = Fill3Light,
    onTertiaryContainer = InkLight,
    background = PaperLight,
    onBackground = InkLight,
    surface = PaperLight,
    onSurface = InkLight,
    surfaceVariant = Fill2Light,
    onSurfaceVariant = InkSecondaryLight,
    surfaceTint = Color.Transparent,
    inverseSurface = InkLight,
    inverseOnSurface = PaperLight,
    error = NegativeLight,
    onError = PaperLight,
    errorContainer = Color(0xFFF8E9E7),
    onErrorContainer = NegativeLight,
    outline = Color(0xFF8A8A90),
    outlineVariant = Color(0x1A000000),
    scrim = Color.Black,
    surfaceBright = PaperLight,
    surfaceDim = Fill3Light,
    surfaceContainerLowest = PaperLight,
    surfaceContainerLow = PaperLight,
    surfaceContainer = Fill1Light,
    surfaceContainerHigh = Fill2Light,
    surfaceContainerHighest = Fill3Light
)

private val DarkScheme: ColorScheme = darkColorScheme(
    primary = AccentDark,
    onPrimary = PaperDark,
    primaryContainer = Fill3Dark,
    onPrimaryContainer = InkDark,
    inversePrimary = AccentLight,
    secondary = InkSecondaryDark,
    onSecondary = PaperDark,
    secondaryContainer = Fill3Dark,
    onSecondaryContainer = InkDark,
    tertiary = AccentDark,
    onTertiary = PaperDark,
    tertiaryContainer = Fill3Dark,
    onTertiaryContainer = InkDark,
    background = PaperDark,
    onBackground = InkDark,
    surface = PaperDark,
    onSurface = InkDark,
    surfaceVariant = Fill2Dark,
    onSurfaceVariant = InkSecondaryDark,
    surfaceTint = Color.Transparent,
    inverseSurface = InkDark,
    inverseOnSurface = PaperDark,
    error = NegativeDark,
    onError = PaperDark,
    errorContainer = Color(0xFF2B1311),
    onErrorContainer = NegativeDark,
    outline = Color(0xFF6E6E75),
    outlineVariant = Color(0x24FFFFFF),
    scrim = Color.Black,
    surfaceBright = Fill3Dark,
    surfaceDim = PaperDark,
    surfaceContainerLowest = PaperDark,
    surfaceContainerLow = Fill1Dark,
    surfaceContainer = Fill1Dark,
    surfaceContainerHigh = Fill2Dark,
    surfaceContainerHighest = Fill3Dark
)

/** Solo hay dos temas; [ThemeMode.SYSTEM] elige entre ellos. */
@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun MisFinanzasTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = themeMode.isDark()
    CompositionLocalProvider(
        LocalFinanceColors provides if (dark) DarkFinance else LightFinance,
        LocalGlassColors provides if (dark) DarkGlass else LightGlass
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            shapes = AppShapes,
            typography = AppTypography,
            content = content
        )
    }
}
