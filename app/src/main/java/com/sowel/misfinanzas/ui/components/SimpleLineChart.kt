package com.sowel.misfinanzas.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SimpleLineChart(
    points: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color.White
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas

        val maxValue = points.max()
        val minValue = points.min()
        val range = (maxValue - minValue).takeIf { it != 0f } ?: 1f
        val stepX = size.width / (points.size - 1)

        val path = Path()
        points.forEachIndexed { index, value ->
            val x = index * stepX
            val normalizedY = (value - minValue) / range
            val y = size.height - (normalizedY * size.height)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}