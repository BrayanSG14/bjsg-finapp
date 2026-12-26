package com.sowel.misfinanzas.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.sowel.misfinanzas.core.money.formatCompactCents

/**
 * Un grupo de barras, una por serie.
 *
 * @property label lo que se escribe debajo.
 * @property description lo que lee TalkBack, con sus importes.
 */
@Immutable
data class BarGroup(val label: String, val description: String, val valuesCents: List<Long>)

private val BarWidth = 8.dp
private val BarGap = 2.dp
private val BarCorner = 3.dp
private val AxisGap = 10.dp
private val LabelGap = 10.dp

/** Lo que no está elegido sigue ahí como contexto. */
private const val CONTEXT_ALPHA = 0.30f

/**
 * Barras finas agrupadas sobre una cuadrícula apenas visible, con el grupo elegido a plena tinta.
 * Tocar una columna, no solo su barra, la elige. [modifier] debe fijar la altura.
 *
 * @param colors un color por serie; la leyenda la pone quien la usa.
 */
@Composable
fun SimpleBarChart(
    groups: List<BarGroup>,
    colors: List<Color>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val labelStyle = MaterialTheme.typography.labelSmall
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val ticks = remember(groups) { axisTicks(groups.maxOfOrNull { it.valuesCents.maxOrNull() ?: 0L } ?: 0L) }
    val tickLabels = remember(ticks, labelStyle, density) {
        ticks.map { measurer.measure(formatCompactCents(it), labelStyle, maxLines = 1) }
    }
    val groupLabels = remember(groups, labelStyle, density) {
        groups.map { measurer.measure(it.label, labelStyle, maxLines = 1) }
    }
    val axisWidth = with(density) {
        val widest = tickLabels.maxOfOrNull { it.size.width } ?: 0
        if (widest == 0) 0.dp else widest.toDp() + AxisGap
    }

    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            if (groups.isEmpty()) return@Canvas
            val labelHeight = groupLabels.maxOf { it.size.height }
            val tickHeight = tickLabels.maxOfOrNull { it.size.height } ?: 0
            // La etiqueta de arriba va centrada en su línea y necesita media altura libre.
            val top = tickHeight / 2f
            val baseline = size.height - labelHeight - LabelGap.toPx()
            val plotWidth = size.width - axisWidth.toPx()
            val plotHeight = baseline - top
            val scaleMax = ticks.lastOrNull()?.toFloat() ?: 1f

            ticks.forEachIndexed { index, tick ->
                val y = baseline - plotHeight * (tick / scaleMax)
                drawLine(scheme.outlineVariant, Offset(0f, y), Offset(plotWidth, y), 0.5.dp.toPx())
                val label = tickLabels[index]
                drawText(
                    label,
                    color = scheme.onSurfaceVariant,
                    topLeft = Offset(size.width - label.size.width, y - label.size.height / 2f)
                )
            }
            if (ticks.isEmpty()) {
                drawLine(scheme.outlineVariant, Offset(0f, baseline), Offset(plotWidth, baseline), 0.5.dp.toPx())
            }

            val slot = plotWidth / groups.size
            val barWidth = BarWidth.toPx()
            val groupWidth = colors.size * barWidth + (colors.size - 1) * BarGap.toPx()
            val stride = labelStride(groupLabels.maxOf { it.size.width }.toFloat(), slot, gap = 6.dp.toPx())
            groups.forEachIndexed { index, group ->
                val selected = index == selectedIndex
                val centre = slot * (index + 0.5f)
                group.valuesCents.forEachIndexed { series, cents ->
                    if (cents <= 0) return@forEachIndexed
                    // Un importe pequeño junto a uno enorme sigue teniendo que verse.
                    val height = (plotHeight * (cents / scaleMax)).coerceAtLeast(2.dp.toPx())
                    val left = centre - groupWidth / 2f + series * (barWidth + BarGap.toPx())
                    val corner = CornerRadius(BarCorner.toPx().coerceAtMost(height))
                    val bar = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(left, baseline - height, left + barWidth, baseline),
                                topLeft = corner,
                                topRight = corner
                            )
                        )
                    }
                    drawPath(bar, colors[series], alpha = if (selected) 1f else CONTEXT_ALPHA)
                }

                // Las que se omiten se cuentan desde la elegida, así su nombre siempre aparece.
                if ((index - selectedIndex) % stride == 0) {
                    val label = groupLabels[index]
                    drawText(
                        label,
                        color = if (selected) scheme.onSurface else scheme.onSurfaceVariant,
                        topLeft = Offset(centre - label.size.width / 2f, size.height - label.size.height)
                    )
                }
            }
        }
        Row(Modifier.fillMaxSize().padding(end = axisWidth).selectableGroup()) {
            groups.forEachIndexed { index, group ->
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = index == selectedIndex,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.RadioButton
                        ) { onSelect(index) }
                        .semantics { contentDescription = group.description }
                )
            }
        }
    }
}
