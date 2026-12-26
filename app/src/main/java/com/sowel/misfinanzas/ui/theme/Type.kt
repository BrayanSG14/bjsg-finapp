package com.sowel.misfinanzas.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Cifras tabulares: todos los dígitos ocupan lo mismo, así los importes se alinean en columna y no
 * bailan al cambiar. Va en todos los roles para que ninguna cifra pueda quedarse sin ellas.
 */
private const val TABULAR_FIGURES = "tnum"

private fun role(size: Int, line: Int, weight: FontWeight, tracking: Float) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.em,
    fontFeatureSettings = TABULAR_FIGURES
)

val AppTypography = Typography(
    // Montos
    displayLarge = role(52, 58, FontWeight.Medium, -0.038f),
    displayMedium = role(44, 50, FontWeight.Medium, -0.036f),
    displaySmall = role(36, 42, FontWeight.Medium, -0.032f),
    // Títulos de pantalla y montos secundarios
    headlineLarge = role(32, 38, FontWeight.SemiBold, -0.028f),
    headlineMedium = role(28, 34, FontWeight.SemiBold, -0.024f),
    headlineSmall = role(22, 28, FontWeight.Medium, -0.020f),
    // Títulos de sección y de fila
    titleLarge = role(20, 26, FontWeight.SemiBold, -0.016f),
    titleMedium = role(16, 22, FontWeight.Medium, -0.008f),
    titleSmall = role(15, 20, FontWeight.Medium, -0.006f),
    // Lectura
    bodyLarge = role(16, 23, FontWeight.Normal, -0.006f),
    bodyMedium = role(14, 20, FontWeight.Normal, 0f),
    bodySmall = role(13, 18, FontWeight.Normal, 0f),
    // Controles y datos menores
    labelLarge = role(15, 20, FontWeight.Medium, -0.006f),
    labelMedium = role(13, 17, FontWeight.Medium, 0f),
    labelSmall = role(11, 14, FontWeight.Medium, 0.005f)
)
