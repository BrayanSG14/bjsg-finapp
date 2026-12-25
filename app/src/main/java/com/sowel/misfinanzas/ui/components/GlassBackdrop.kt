package com.sowel.misfinanzas.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot

@Stable
class Backdrop internal constructor(
    internal val layer: GraphicsLayer
) {
    internal var origin by mutableStateOf(Offset.Zero)
    internal var version by mutableIntStateOf(0)
    internal var isRecording: Boolean = false
    internal var hasContent: Boolean = false
}

@Composable
fun rememberBackdrop(): Backdrop {
    val layer = rememberGraphicsLayer()
    return remember(layer) { Backdrop(layer) }
}

val LocalGlassBackdrop = staticCompositionLocalOf<Backdrop?> { null }

val LocalGlassChromeBackdrop = staticCompositionLocalOf<Backdrop?> { null }

@Composable
fun ProvideGlassBackdrops(
    surfaceBackdrop: Backdrop?,
    chromeBackdrop: Backdrop? = surfaceBackdrop,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalGlassBackdrop provides surfaceBackdrop,
        LocalGlassChromeBackdrop provides chromeBackdrop,
        content = content
    )
}

fun Modifier.backdropSource(backdrop: Backdrop): Modifier = this
    .onGloballyPositioned { backdrop.origin = it.positionInRoot() }
    .drawWithContent {
        if (backdrop.isRecording) {
            drawContent()
            return@drawWithContent
        }
        backdrop.isRecording = true
        try {
            backdrop.layer.record { this@drawWithContent.drawContent() }
            backdrop.hasContent = true
        } finally {
            backdrop.isRecording = false
        }
        drawLayer(backdrop.layer)
        backdrop.version++
    }

internal fun DrawScope.drawBackdropAligned(
    backdrop: Backdrop,
    selfOrigin: Offset,
    pad: Float
) {
    if (backdrop.isRecording || !backdrop.hasContent) return
    val dx = selfOrigin.x - backdrop.origin.x
    val dy = selfOrigin.y - backdrop.origin.y
    translate(left = -dx + pad, top = -dy + pad) {
        drawLayer(backdrop.layer)
    }
}


