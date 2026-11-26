package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.model.ExercisePoseType

@Composable
fun ExercisePoseAnimationCard(
    poseType: ExercisePoseType,
    startLabel: String,
    endLabel: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "exercise_pose")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pose_phase"
    )
    val accent = MaterialTheme.colorScheme.primary
    val bodyColor = MaterialTheme.colorScheme.onSurface
    val floorColor = MaterialTheme.colorScheme.outline

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val floorY = h * 0.84f
            val stroke = 5.dp.toPx()

            // Floor line
            drawLine(floorColor, Offset(w * 0.1f, floorY), Offset(w * 0.9f, floorY), strokeWidth = 2.dp.toPx())

            val cx = w * 0.5f
            when (poseType) {
                ExercisePoseType.PRESS -> {
                    // Lying/seated press biomechanics
                    val barY = h * (0.52f - phase * 0.25f)
                    drawLine(bodyColor, Offset(cx - w * 0.2f, h * 0.65f), Offset(cx + w * 0.2f, h * 0.65f), stroke, StrokeCap.Round)
                    drawCircle(bodyColor, radius = 10.dp.toPx(), center = Offset(cx - w * 0.24f, h * 0.60f))
                    // Arms pressing bar
                    drawLine(accent, Offset(cx - w * 0.08f, h * 0.64f), Offset(cx - w * 0.08f, barY), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(cx + w * 0.08f, h * 0.64f), Offset(cx + w * 0.08f, barY), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(cx - w * 0.18f, barY), Offset(cx + w * 0.18f, barY), 6.dp.toPx(), StrokeCap.Round)
                }
                ExercisePoseType.SQUAT -> {
                    val hipY = h * (0.48f + phase * 0.18f)
                    val kneeX = cx + w * (0.04f + phase * 0.06f)
                    val kneeY = h * (0.66f + phase * 0.04f)
                    // Legs
                    drawLine(bodyColor, Offset(cx, hipY), Offset(kneeX, kneeY), stroke, StrokeCap.Round)
                    drawLine(bodyColor, Offset(kneeX, kneeY), Offset(cx, floorY), stroke, StrokeCap.Round)
                    // Torso & head
                    val shoulderX = cx - w * (0.02f + phase * 0.04f)
                    val shoulderY = hipY - h * 0.22f
                    drawLine(accent, Offset(cx, hipY), Offset(shoulderX, shoulderY), stroke, StrokeCap.Round)
                    drawCircle(bodyColor, radius = 10.dp.toPx(), center = Offset(shoulderX, shoulderY - 14.dp.toPx()))
                }
                ExercisePoseType.HINGE -> {
                    val lean = phase * w * 0.15f
                    val hipY = h * 0.54f
                    drawLine(bodyColor, Offset(cx, hipY), Offset(cx, floorY), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(cx, hipY), Offset(cx + lean, hipY - h * 0.25f + phase * h * 0.14f), stroke, StrokeCap.Round)
                    drawCircle(bodyColor, radius = 10.dp.toPx(), center = Offset(cx + lean, hipY - h * 0.30f + phase * h * 0.14f))
                }
                ExercisePoseType.CURL, ExercisePoseType.RAISE -> {
                    val elbowY = h * 0.44f
                    val shoulderY = h * 0.30f
                    drawLine(bodyColor, Offset(cx, h * 0.55f), Offset(cx, floorY), stroke, StrokeCap.Round)
                    drawLine(bodyColor, Offset(cx, shoulderY), Offset(cx, h * 0.55f), stroke, StrokeCap.Round)
                    drawCircle(bodyColor, radius = 10.dp.toPx(), center = Offset(cx, shoulderY - 14.dp.toPx()))
                    val handX = cx + w * (0.08f + (if (poseType == ExercisePoseType.RAISE) phase * 0.16f else 0.06f))
                    val handY = if (poseType == ExercisePoseType.RAISE) {
                        h * (0.52f - phase * 0.24f)
                    } else {
                        h * (0.56f - phase * 0.24f)
                    }
                    drawLine(accent, Offset(cx, shoulderY), Offset(cx + w * 0.04f, elbowY), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(cx + w * 0.04f, elbowY), Offset(handX, handY), stroke, StrokeCap.Round)
                    drawCircle(accent, radius = 6.dp.toPx(), center = Offset(handX, handY))
                }
                ExercisePoseType.ROW -> {
                    val pull = phase * h * 0.14f
                    drawLine(bodyColor, Offset(cx - w * 0.15f, h * 0.50f), Offset(cx + w * 0.12f, h * 0.40f), stroke, StrokeCap.Round)
                    drawLine(bodyColor, Offset(cx - w * 0.15f, h * 0.50f), Offset(cx - w * 0.18f, floorY), stroke, StrokeCap.Round)
                    drawCircle(bodyColor, radius = 10.dp.toPx(), center = Offset(cx + w * 0.16f, h * 0.36f))
                    drawLine(accent, Offset(cx + w * 0.08f, h * 0.42f), Offset(cx + w * 0.08f, h * 0.72f - pull), stroke, StrokeCap.Round)
                    drawCircle(accent, radius = 7.dp.toPx(), center = Offset(cx + w * 0.08f, h * 0.72f - pull))
                }
                ExercisePoseType.CORE -> {
                    val lift = phase * h * 0.10f
                    drawLine(accent, Offset(cx - w * 0.24f, floorY - h * 0.10f), Offset(cx + w * 0.22f, floorY - h * 0.12f - lift), stroke, StrokeCap.Round)
                    drawCircle(bodyColor, radius = 9.dp.toPx(), center = Offset(cx - w * 0.27f, floorY - h * 0.14f))
                }
                ExercisePoseType.CARDIO -> {
                    val jumpY = phase * h * 0.14f
                    drawLine(bodyColor, Offset(cx, h * 0.34f - jumpY), Offset(cx, h * 0.56f - jumpY), stroke, StrokeCap.Round)
                    drawCircle(bodyColor, radius = 10.dp.toPx(), center = Offset(cx, h * 0.26f - jumpY))
                    drawLine(accent, Offset(cx, h * 0.36f - jumpY), Offset(cx - w * 0.12f, h * (0.48f - phase * 0.25f)), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(cx, h * 0.36f - jumpY), Offset(cx + w * 0.12f, h * (0.48f - phase * 0.25f)), stroke, StrokeCap.Round)
                    drawLine(bodyColor, Offset(cx, h * 0.56f - jumpY), Offset(cx - w * (0.04f + phase * 0.08f), floorY - jumpY * 0.5f), stroke, StrokeCap.Round)
                    drawLine(bodyColor, Offset(cx, h * 0.56f - jumpY), Offset(cx + w * (0.04f + phase * 0.08f), floorY - jumpY * 0.5f), stroke, StrokeCap.Round)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (phase < 0.5f) "● $startLabel" else "○ $startLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (phase < 0.5f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (phase >= 0.5f) "● $endLabel" else "○ $endLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (phase >= 0.5f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
