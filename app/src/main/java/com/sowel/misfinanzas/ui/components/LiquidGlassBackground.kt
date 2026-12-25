package com.sowel.misfinanzas.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.ui.theme.AppSurfaceStyle
import com.sowel.misfinanzas.ui.theme.LocalSurfaceStyle

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    @DrawableRes imageRes: Int = R.drawable.wallpaper9,
    scrimAlpha: Float = 0.18f,
    content: @Composable BoxScope.() -> Unit = {}
) {
    if (LocalSurfaceStyle.current == AppSurfaceStyle.Flat) {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.background),
            content = content
        )
        return
    }

    Box(modifier = modifier) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    if (scrimAlpha > 0f) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.00f to Color(0xFF001428).copy(alpha = scrimAlpha * 1.5f),
                                0.28f to Color.Transparent,
                                0.72f to Color.Transparent,
                                1.00f to Color(0xFF001428).copy(alpha = scrimAlpha * 1.2f)
                            )
                        )
                    }
                }
        )
        content()
    }
}
