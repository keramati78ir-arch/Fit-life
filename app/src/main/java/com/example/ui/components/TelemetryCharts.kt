package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.roundToInt

@Composable
fun RadialProgressGauge(
    progress: Float,
    centerValue: String,
    centerLabel: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "radial_gauge"
    )
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Box(modifier = modifier.size(132.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val stroke = 11.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -220f,
                sweepAngle = 260f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = accentColor,
                startAngle = -220f,
                sweepAngle = 260f * animated,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerValue,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun InteractiveWeightTrendChart(
    values: List<Double>,
    labels: List<String>,
    unitSuffix: String,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val surfaceColor = MaterialTheme.colorScheme.surface
    var selectedIdx by remember(values) { mutableIntStateOf((values.size - 1).coerceAtLeast(0)) }

    if (values.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth().height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "—",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val safeSelected = selectedIdx.coerceIn(0, values.lastIndex)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = labels.getOrElse(safeSelected) { "" },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${((values[safeSelected] * 10.0).roundToInt() / 10.0)} $unitSuffix",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = primaryColor
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .pointerInput(values) {
                    detectTapGestures { offset ->
                        if (values.size > 1) {
                            val step = size.width.toFloat() / (values.size - 1)
                            val idx = (offset.x / step).roundToInt().coerceIn(0, values.lastIndex)
                            selectedIdx = idx
                        }
                    }
                }
        ) {
            val padH = 16.dp.toPx()
            val padV = 14.dp.toPx()
            val w = size.width - padH * 2
            val h = size.height - padV * 2

            val minVal = (values.minOrNull() ?: 0.0) - 1.5
            val maxVal = (values.maxOrNull() ?: 100.0) + 1.5
            val range = (maxVal - minVal).coerceAtLeast(1.0)

            // Horizontal reference lines
            for (i in 0..3) {
                val y = padV + (h / 3f) * i
                drawLine(gridColor, Offset(padH, y), Offset(padH + w, y), strokeWidth = 1.dp.toPx())
            }

            val points = values.mapIndexed { idx, v ->
                val x = if (values.size == 1) padH + w / 2f else padH + (w * idx / (values.size - 1).toFloat())
                val y = padV + h - (((v - minVal) / range).toFloat() * h)
                Offset(x, y)
            }

            if (points.size > 1) {
                val fillPath = Path().apply {
                    moveTo(points.first().x, padV + h)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(points.last().x, padV + h)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.28f), Color.Transparent),
                        startY = padV,
                        endY = padV + h
                    )
                )

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = linePath,
                    color = primaryColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            points.forEachIndexed { idx, pt ->
                val isSel = idx == safeSelected
                drawCircle(
                    color = if (isSel) primaryColor else surfaceColor,
                    radius = if (isSel) 6.dp.toPx() else 4.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = primaryColor,
                    radius = if (isSel) 6.dp.toPx() else 4.dp.toPx(),
                    center = pt,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun WeeklyActivityBarChart(
    dayLabels: List<String>,
    minutes: List<Int>,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val idleColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    val maxMin = (minutes.maxOrNull() ?: 60).coerceAtLeast(30)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
            val count = minutes.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barW = (slotW * 0.45f).coerceAtMost(24.dp.toPx())

            minutes.forEachIndexed { idx, value ->
                val x = idx * slotW + (slotW - barW) / 2f
                val ratio = (value.toFloat() / maxMin).coerceIn(0f, 1f)
                val barH = (size.height * 0.85f * ratio).coerceAtLeast(8.dp.toPx())
                drawRoundRect(
                    color = idleColor,
                    topLeft = Offset(x, size.height * 0.15f),
                    size = Size(barW, size.height * 0.85f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                if (value > 0) {
                    drawRoundRect(
                        color = if (idx == minutes.lastIndex) CyanPulse else barColor,
                        topLeft = Offset(x, size.height - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            dayLabels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
