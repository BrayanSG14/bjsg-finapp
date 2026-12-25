package com.sowel.misfinanzas.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sowel.misfinanzas.data.repository.ThemeMode
import com.sowel.misfinanzas.ui.theme.AppSurfaceStyle
import com.sowel.misfinanzas.ui.theme.LocalSurfaceStyle
import com.sowel.misfinanzas.ui.theme.MisFinanzasTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@Composable
fun GlassCard(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = GlassDefaults.cardShape,
    tint: Color = Color.White,
    material: GlassMaterial = GlassDefaults.clearMaterial,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    lightAngleDeg: Float = 45f,
    refraction: Boolean = true,
    animatedSheen: Boolean = false,
    chrome: Boolean = false,
    contentShadow: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    GlassSurface(
        hazeState = hazeState,
        modifier = modifier,
        shape = shape,
        material = material,
        tint = tint,
        lightAngleDeg = lightAngleDeg,
        refraction = refraction,
        animatedSheen = animatedSheen,
        chrome = chrome,
        onClick = onClick
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            if (contentShadow) {
                GlassContentShadow { content() }
            } else {
                content()
            }
        }
    }
}

@Composable
fun GlassContentShadow(
    content: @Composable () -> Unit
) {
    val isGlass = LocalSurfaceStyle.current == AppSurfaceStyle.Glass
    val base = LocalTextStyle.current
    val styled = remember(base, isGlass) {
        if (!isGlass || base.shadow != null) {
            base
        } else {
            base.copy(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.55f),
                    offset = Offset(0f, 1f),
                    blurRadius = 6f
                )
            )
        }
    }
    CompositionLocalProvider(LocalTextStyle provides styled, content = content)
}

@Preview(showBackground = true, name = "GlassCard - modo Vidrio")
@Composable
private fun GlassCardGlassPreview() {
    GlassCardPreviewContent(ThemeMode.GLASS)
}

@Preview(showBackground = true, name = "GlassCard - modo Claro")
@Composable
private fun GlassCardLightPreview() {
    GlassCardPreviewContent(ThemeMode.LIGHT)
}

@Preview(showBackground = true, name = "GlassCard - modo Oscuro")
@Composable
private fun GlassCardDarkPreview() {
    GlassCardPreviewContent(ThemeMode.DARK)
}

@Composable
private fun GlassCardPreviewContent(themeMode: ThemeMode) {
    val hazeState = remember { HazeState() }
    val backdrop = rememberBackdrop()

    MisFinanzasTheme(themeMode = themeMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            LiquidGlassBackground(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState)
                    .backdropSource(backdrop)
            )

            ProvideGlassBackdrops(surfaceBackdrop = backdrop, chromeBackdrop = null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        hazeState = hazeState,
                        modifier = Modifier.fillMaxWidth(),
                        material = GlassDefaults.clearMaterial,
                        contentPadding = PaddingValues(28.dp),
                        onClick = {}
                    ) {
                        Column {
                            Text(
                                text = "PATRIMONIO TOTAL",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$ 15,500.00",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
