package com.sowel.misfinanzas.ui.components.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sowel.misfinanzas.ui.theme.Motion
import com.sowel.misfinanzas.ui.theme.Radius
import com.sowel.misfinanzas.ui.theme.glass
import com.sowel.misfinanzas.ui.theme.pressScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.roundToInt

/** Espacio que tapan las piezas flotantes. Se aplica como margen del contenido, no de la pantalla. */
val LocalGlassChromeInsets = compositionLocalOf { PaddingValues(0.dp) }

@Composable
fun ProvideGlassChromeInsets(insets: PaddingValues, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalGlassChromeInsets provides insets, content = content)
}

/**
 * Desenfoque que se desvanece hacia abajo: el contenido se pierde bajo la barra de estado. Usa una
 * máscara y no `HazeProgressive`, que recalcula el blur por píxel en cada cuadro del scroll.
 */
@Composable
fun GlassTopEdge(hazeState: HazeState, modifier: Modifier = Modifier) {
    // El velo es del color del fondo: con el del vidrio quedaría una franja gris sobre el negro puro.
    val background = MaterialTheme.colorScheme.background
    val style = GlassDefaults.hazeStyle(veil = background.copy(alpha = 0.60f))
    Box(
        modifier
            .hazeEffect(state = hazeState, style = style) {
                mask = Brush.verticalGradient(0f to Color.Black, 0.6f to Color.Black, 1f to Color.Transparent)
            }
            .background(
                Brush.verticalGradient(
                    0f to background,
                    0.55f to background.copy(alpha = 0.55f),
                    1f to background.copy(alpha = 0f)
                )
            )
    )
}

/**
 * Aclara el contenido hacia el borde inferior. Es tenue a propósito: el contenido tiene que verse
 * llegar hasta la cápsula y pasar por debajo de su vidrio.
 */
@Composable
fun GlassBottomEdge(modifier: Modifier = Modifier) {
    val background = MaterialTheme.colorScheme.background
    Box(
        modifier.background(
            Brush.verticalGradient(
                0f to background.copy(alpha = 0f),
                0.5f to background.copy(alpha = 0.30f),
                1f to background.copy(alpha = 0.92f)
            )
        )
    )
}

/** Indicador del elemento activo: una segunda lámina, más fina, que se desliza bajo el texto. */
@Composable
private fun GlassThumb(shape: CornerBasedShape, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(shape)
            .background(MaterialTheme.glass.thumb)
            .glassSheen(shape)
            .glassRim(shape, 0.5.dp)
    )
}

/**
 * Selector de una opción entre pocas. Con [hazeState] flota sobre el contenido; sin él se apoya en
 * la página.
 */
@Composable
fun <T> GlassSegmentedControl(
    options: List<T>,
    selectedKey: Any?,
    keyOf: (T) -> Any,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    height: Dp = 48.dp
) {
    if (options.isEmpty()) return
    val selectedIndex = options.indexOfFirst { keyOf(it) == selectedKey }
    val thumbIndex by animateFloatAsState(
        targetValue = selectedIndex.coerceAtLeast(0).toFloat(),
        animationSpec = Motion.glide(),
        label = "segmentThumb"
    )

    GlassSurface(modifier = modifier.height(height), hazeState = hazeState) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(4.dp)) {
            val segmentWidth = maxWidth / options.size
            val labels = options.map { label(it) }
            val labelStyle = rememberSharedLabelStyle(labels, segmentWidth - SegmentLabelPadding * 2)
            if (selectedIndex >= 0) {
                GlassThumb(
                    shape = Radius.pill,
                    modifier = Modifier
                        .offset { IntOffset((segmentWidth.toPx() * thumbIndex).roundToInt(), 0) }
                        .width(segmentWidth)
                        .fillMaxHeight()
                )
            }
            Row(Modifier.fillMaxSize().selectableGroup()) {
                options.forEachIndexed { index, option ->
                    val selected = index == selectedIndex
                    val textColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = Motion.fade(),
                        label = "segmentText"
                    )
                    val interactionSource = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .pressScale(interactionSource)
                            .selectable(
                                selected = selected,
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.RadioButton
                            ) { onSelect(option) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labels[index],
                            style = labelStyle,
                            maxLines = 1,
                            softWrap = false,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}

private val SegmentLabelPadding = 4.dp

/**
 * El estilo de los segmentos, reducido lo justo para que quepa el nombre más largo. Con letra grande
 * encogen todos por igual: cada uno con su tamaño parecería una jerarquía.
 */
@Composable
private fun rememberSharedLabelStyle(labels: List<String>, maxWidth: Dp): TextStyle {
    val style = MaterialTheme.typography.labelLarge
    val measurer = rememberTextMeasurer()
    val available = with(LocalDensity.current) { maxWidth.toPx() }
    return remember(labels, style, available) {
        val widest = labels.maxOf { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width }
        // El margen absorbe el redondeo del ancho de cada letra.
        if (widest <= available) style else style.copy(fontSize = style.fontSize * (available / widest * 0.98f))
    }
}

@Immutable
data class GlassNavItem(
    val key: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NavIconSize = 22.dp
private val NavLabelGap = 6.dp

/**
 * Cápsula inferior flotante. Solo la pestaña activa lleva su nombre escrito: al cambiar, la nueva se
 * abre mientras la anterior se cierra y el indicador viaja entre las dos. [selectedKey] null (pantalla
 * secundaria) deja todos los iconos sin seleccionar.
 */
@Composable
fun GlassNavBar(
    items: List<GlassNavItem>,
    selectedKey: String?,
    onSelect: (GlassNavItem) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    // Cuánto está abierta cada pestaña, de 0 a 1. Se lee al medir, así que animar no recompone.
    val openness = items.map { item ->
        key(item.key) {
            animateFloatAsState(
                targetValue = if (item.key == selectedKey) 1f else 0f,
                animationSpec = Motion.glide(),
                visibilityThreshold = 0.001f,
                label = "navItem"
            )
        }
    }

    // La etiqueta no crece con la letra del sistema: dejaría a los otros iconos sin área para tocar.
    // El lector de pantalla lee el nombre de todas, también el de las cerradas.
    val density = LocalDensity.current
    val labelDensity = remember(density) { Density(density.density, density.fontScale.coerceAtMost(1f)) }
    val labelStyle = MaterialTheme.typography.labelMedium
    val textMeasurer = rememberTextMeasurer()
    val labelWidths = remember(items, labelStyle, labelDensity) {
        items.map { textMeasurer.measure(it.label, labelStyle, maxLines = 1, density = labelDensity).size.width }
    }

    GlassSurface(modifier = modifier.height(60.dp), hazeState = hazeState) {
        Layout(
            modifier = Modifier.fillMaxSize().padding(4.dp).selectableGroup(),
            content = {
                GlassThumb(shape = Radius.pill)
                items.forEachIndexed { index, item ->
                    GlassNavButton(
                        item = item,
                        selected = item.key == selectedKey,
                        openness = openness[index],
                        labelDensity = labelDensity,
                        onClick = { onSelect(item) }
                    )
                }
            }
        ) { measurables, constraints ->
            val height = constraints.maxHeight
            val open = openness.map { it.value.coerceAtLeast(0f) }
            val labelSpace = labelWidths.map { (it + NavLabelGap.roundToPx()).toFloat() }
            var taken = 0f
            for (i in items.indices) taken += open[i] * labelSpace[i]
            val closedWidth = (constraints.maxWidth - taken) / items.size

            // Límites de cada pestaña y, ponderados por su apertura, los del indicador.
            val edges = FloatArray(items.size + 1)
            var totalOpen = 0f
            var thumbStart = 0f
            var thumbEnd = 0f
            for (i in items.indices) {
                edges[i + 1] = edges[i] + closedWidth + open[i] * labelSpace[i]
                totalOpen += open[i]
                thumbStart += open[i] * edges[i]
                thumbEnd += open[i] * edges[i + 1]
            }
            if (totalOpen > 0f) {
                thumbStart /= totalOpen
                thumbEnd /= totalOpen
            }

            fun fixed(start: Float, end: Float) =
                Constraints.fixed((end.roundToInt() - start.roundToInt()).coerceAtLeast(0), height)

            val thumb = measurables[0].measure(fixed(thumbStart, thumbEnd))
            val buttons = items.indices.map { measurables[it + 1].measure(fixed(edges[it], edges[it + 1])) }
            layout(constraints.maxWidth, height) {
                thumb.placeRelativeWithLayer(thumbStart.roundToInt(), 0) { alpha = totalOpen.coerceIn(0f, 1f) }
                buttons.forEachIndexed { i, button -> button.placeRelative(edges[i].roundToInt(), 0) }
            }
        }
    }
}

@Composable
private fun GlassNavButton(
    item: GlassNavItem,
    selected: Boolean,
    openness: State<Float>,
    labelDensity: Density,
    onClick: () -> Unit
) {
    val color by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = Motion.fade(),
        label = "navItemColor"
    )
    val interactionSource = remember { MutableInteractionSource() }
    Layout(
        modifier = Modifier
            .pressScale(interactionSource)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { contentDescription = item.label }
            .clipToBounds(),
        content = {
            Icon(
                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(NavIconSize)
            )
            CompositionLocalProvider(LocalDensity provides labelDensity) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = color,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.clearAndSetSemantics {}
                )
            }
        }
    ) { measurables, constraints ->
        val icon = measurables[0].measure(Constraints())
        val label = measurables[1].measure(Constraints())
        val gap = NavLabelGap.roundToPx()
        val open = openness.value.coerceIn(0f, 1f)
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        layout(width, height) {
            val start = ((width - icon.width - open * (gap + label.width)) / 2f).roundToInt()
            icon.placeRelative(start, (height - icon.height) / 2)
            // El nombre aparece cuando ya casi tiene sitio, no mientras se asoma cortado.
            label.placeRelativeWithLayer(start + icon.width + gap, (height - label.height) / 2) {
                alpha = ((open - 0.4f) / 0.6f).coerceIn(0f, 1f)
            }
        }
    }
}
