package com.sowel.misfinanzas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.sowel.misfinanzas.data.repository.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = Color.White,
    primaryContainer = AccentPrimaryVariant,
    secondary = PositiveGreen,
    error = NegativeRed,
    tertiary = YieldGold,
    background = BackgroundDeep,
    onBackground = TextPrimary,
    surface = BackgroundElevated,
    onSurface = TextPrimary,
    surfaceVariant = BackgroundElevated,
    onSurfaceVariant = TextSecondary,
    outlineVariant = OutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = AccentPrimary,
    onPrimary = Color.White,
    primaryContainer = AccentPrimaryVariant,
    secondary = PositiveGreenLight,
    error = NegativeRedLight,
    tertiary = YieldGoldLight,
    background = BackgroundDeepLight,
    onBackground = TextPrimaryLight,
    surface = BackgroundElevatedLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = BackgroundElevatedLight,
    onSurfaceVariant = TextSecondaryLight,
    outlineVariant = OutlineLight
)

private val GlassColorScheme = darkColorScheme(
    primary = AccentPrimaryVariant,
    onPrimary = Color.White,
    primaryContainer = AccentPrimary,
    secondary = PositiveGreenGlass,
    error = NegativeRedGlass,
    tertiary = YieldGoldGlass,
    background = Color.Transparent,
    onBackground = Color.White,
    surface = Color.Transparent,
    onSurface = Color.White,
    surfaceVariant = GlassSurfaceVariant,
    onSurfaceVariant = GlassOnSurfaceVariant,
    outline = GlassOutline,
    outlineVariant = GlassBorder
)

@Composable
fun MisFinanzasTheme(
    themeMode: ThemeMode = ThemeMode.GLASS,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()

    val style = if (themeMode == ThemeMode.GLASS) AppSurfaceStyle.Glass else AppSurfaceStyle.Flat

    val colorScheme = when (themeMode) {
        ThemeMode.GLASS -> GlassColorScheme
        ThemeMode.DARK -> DarkColorScheme
        ThemeMode.LIGHT -> LightColorScheme
        ThemeMode.SYSTEM -> if (systemDark) DarkColorScheme else LightColorScheme
    }

    val contentColor = if (style == AppSurfaceStyle.Glass) Color.White else colorScheme.onSurface

    CompositionLocalProvider(
        LocalSurfaceStyle provides style,
        LocalGlassContentColor provides contentColor,
        LocalGlassSecondaryColor provides contentColor.copy(alpha = 0.66f)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
