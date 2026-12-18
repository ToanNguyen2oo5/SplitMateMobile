package com.nhom10.splitmate.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class PieSlice(val label: String, val value: Long, val color: Color)

/** Biểu đồ tròn (dạng donut) thể hiện tỷ trọng chi tiêu theo danh mục. */
@Composable
fun CategoryPieChart(slices: List<PieSlice>, size: Dp = 180.dp, thickness: Dp = 36.dp) {
    val total = slices.sumOf { it.value }.toFloat()
    Canvas(modifier = Modifier.size(size)) {
        if (total <= 0f) return@Canvas
        val stroke = thickness.toPx()
        var start = -90f
        slices.forEach { slice ->
            val sweep = slice.value / total * 360f
            drawArc(
                color = slice.color,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2),
                size = androidx.compose.ui.geometry.Size(
                    this.size.width - stroke, this.size.height - stroke
                ),
                style = Stroke(width = stroke),
            )
            start += sweep
        }
    }
}
