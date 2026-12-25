package com.sowel.misfinanzas.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AppSurfaceStyle { Glass, Flat }

val LocalSurfaceStyle = staticCompositionLocalOf { AppSurfaceStyle.Flat }

val LocalGlassContentColor = staticCompositionLocalOf { Color.White }

val LocalGlassSecondaryColor = staticCompositionLocalOf { Color.White.copy(alpha = 0.66f) }

