package com.sowel.misfinanzas.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.sowel.misfinanzas.core.money.formatCompactCents

private val DotRadius = 4.dp
private val DotRing = 2.dp
private val AxisGap = 10.dp

/**
 * Línea fina de evolución entre su máximo y su mínimo, que se leen a la derecha. Un punto marca el
 * valor actual. [modifier] debe fijar la altura.
 *
 * @param pointsCents del más antiguo al más reciente.
 */
@Composable
fun SimpleLineChart(
    pointsCents: List<Long>,
    startLabel: String,
    endLabel: String,
    modifier: Modifier = Modifier
) {
    if (pointsCents.size < 2) return
    val scheme = MaterialTheme.colorScheme
    val labelStyle = MaterialTheme.typography.labelSmall
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val high = pointsCents.max()
    val low = pointsCents.min()
    // Con saldo constante las dos etiquetas dirían lo mismo.
    val levels = remember(high, low, labelStyle, density) {
        listOf(high, low).distinct().map { it to measurer.measure(formatCompactCents(it), labelStyle, maxLines = 1) }
    }

    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().weight(1f)) {
            val axisWidth = levels.maxOf { it.second.size.width } + AxisGap.toPx()
            val reach = (DotRadius + DotRing).toPx()
            val inset = maxOf(reach, levels.maxOf { it.second.size.height } / 2f)
            val width = size.width - axisWidth - reach
            val height = size.height - inset * 2
            val step = width / (pointsCents.size - 1)

            fun yOf(cents: Long): Float {
                // Sin variación la línea va al centro, no pegada al suelo.
                val level = if (high == low) 0.5f else (cents - low).toFloat() / (high - low)
                return inset + height * (1f - level)
            }

            levels.forEach { (cents, label) ->
                val y = yOf(cents)
                drawLine(scheme.outlineVariant, Offset(0f, y), Offset(size.width - axisWidth, y), 0.5.dp.toPx())
                drawText(
                    label,
                    color = scheme.onSurfaceVariant,
                    topLeft = Offset(size.width - label.size.width, y - label.size.height / 2f)
                )
            }

            val line = Path().apply {
                pointsCents.forEachIndexed { index, cents ->
                    if (index == 0) moveTo(0f, yOf(cents)) else lineTo(index * step, yOf(cents))
                }
            }
            val area = Path().apply {
                addPath(line)
                lineTo(width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(
                area,
                Brush.verticalGradient(
                    0f to scheme.onSurface.copy(alpha = 0.08f),
                    1f to scheme.onSurface.copy(alpha = 0f)
                )
            )
            drawPath(
                line,
                scheme.onSurface,
                style = Stroke(1.75.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val end = Offset(width, yOf(pointsCents.last()))
            drawCircle(scheme.background, radius = reach, center = end)
            drawCircle(scheme.onSurface, radius = DotRadius.toPx(), center = end)
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(startLabel, style = labelStyle, color = scheme.onSurfaceVariant)
            Text(endLabel, style = labelStyle, color = scheme.onSurfaceVariant)
        }
    }
}
