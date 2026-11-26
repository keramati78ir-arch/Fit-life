package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

private data class MuscleHitBox(
    val muscleId: String,
    val cxFrac: Float,
    val cyFrac: Float,
    val rxFrac: Float,
    val ryFrac: Float
)

@Composable
fun InteractiveMuscleMapCanvas(
    isFront: Boolean,
    selectedMuscleId: String,
    onSelectMuscle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val bodySilhouette = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val muscleIdle = MaterialTheme.colorScheme.surfaceVariant
    val accent = MaterialTheme.colorScheme.primary

    val regions = if (isFront) {
        listOf(
            MuscleHitBox("shoulders", 0.30f, 0.23f, 0.08f, 0.05f),
            MuscleHitBox("shoulders", 0.70f, 0.23f, 0.08f, 0.05f),
            MuscleHitBox("chest", 0.50f, 0.27f, 0.16f, 0.07f),
            MuscleHitBox("biceps", 0.25f, 0.34f, 0.06f, 0.08f),
            MuscleHitBox("biceps", 0.75f, 0.34f, 0.06f, 0.08f),
            MuscleHitBox("forearms", 0.21f, 0.46f, 0.05f, 0.08f),
            MuscleHitBox("forearms", 0.79f, 0.46f, 0.05f, 0.08f),
            MuscleHitBox("abs", 0.50f, 0.40f, 0.09f, 0.10f),
            MuscleHitBox("obliques", 0.37f, 0.41f, 0.05f, 0.08f),
            MuscleHitBox("obliques", 0.63f, 0.41f, 0.05f, 0.08f),
            MuscleHitBox("quadriceps", 0.41f, 0.61f, 0.08f, 0.12f),
            MuscleHitBox("quadriceps", 0.59f, 0.61f, 0.08f, 0.12f),
            MuscleHitBox("calves", 0.40f, 0.82f, 0.06f, 0.09f),
            MuscleHitBox("calves", 0.60f, 0.82f, 0.06f, 0.09f)
        )
    } else {
        listOf(
            MuscleHitBox("shoulders", 0.30f, 0.23f, 0.08f, 0.05f),
            MuscleHitBox("shoulders", 0.70f, 0.23f, 0.08f, 0.05f),
            MuscleHitBox("back", 0.50f, 0.31f, 0.16f, 0.12f),
            MuscleHitBox("triceps", 0.25f, 0.35f, 0.06f, 0.08f),
            MuscleHitBox("triceps", 0.75f, 0.35f, 0.06f, 0.08f),
            MuscleHitBox("forearms", 0.21f, 0.46f, 0.05f, 0.08f),
            MuscleHitBox("forearms", 0.79f, 0.46f, 0.05f, 0.08f),
            MuscleHitBox("glutes", 0.50f, 0.50f, 0.15f, 0.07f),
            MuscleHitBox("hamstrings", 0.41f, 0.64f, 0.08f, 0.11f),
            MuscleHitBox("hamstrings", 0.59f, 0.64f, 0.08f, 0.11f),
            MuscleHitBox("calves", 0.40f, 0.82f, 0.06f, 0.09f),
            MuscleHitBox("calves", 0.60f, 0.82f, 0.06f, 0.09f)
        )
    }

    Box(
        modifier = modifier
            .width(240.dp)
            .height(330.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isFront) {
                    detectTapGestures { tap ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val hit = regions.minByOrNull { r ->
                            val dx = (tap.x - r.cxFrac * w) / (r.rxFrac * w)
                            val dy = (tap.y - r.cyFrac * h) / (r.ryFrac * h)
                            dx * dx + dy * dy
                        }
                        if (hit != null) {
                            val dx = (tap.x - hit.cxFrac * w) / (hit.rxFrac * w)
                            val dy = (tap.y - hit.cyFrac * h) / (hit.ryFrac * h)
                            if (dx * dx + dy * dy <= 2.4f) {
                                onSelectMuscle(hit.muscleId)
                            }
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            // Anatomical base silhouette (head, torso, pelvis, limbs)
            drawCircle(
                color = bodySilhouette,
                radius = w * 0.085f,
                center = Offset(w * 0.50f, h * 0.10f),
                style = Stroke(width = 2.dp.toPx())
            )
            // Neck + Torso frame
            drawRoundRect(
                color = bodySilhouette.copy(alpha = 0.25f),
                topLeft = Offset(w * 0.33f, h * 0.18f),
                size = Size(w * 0.34f, h * 0.34f),
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
            )
            // Legs outline
            drawRoundRect(
                color = bodySilhouette.copy(alpha = 0.2f),
                topLeft = Offset(w * 0.34f, h * 0.51f),
                size = Size(w * 0.14f, h * 0.42f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            drawRoundRect(
                color = bodySilhouette.copy(alpha = 0.2f),
                topLeft = Offset(w * 0.52f, h * 0.51f),
                size = Size(w * 0.14f, h * 0.42f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )

            // Draw tappable muscle anatomy pads
            regions.forEach { region ->
                val isSelected = region.muscleId == selectedMuscleId
                val left = (region.cxFrac - region.rxFrac) * w
                val top = (region.cyFrac - region.ryFrac) * h
                val rectW = region.rxFrac * 2f * w
                val rectH = region.ryFrac * 2f * h

                if (isSelected) {
                    drawRoundRect(
                        color = accent.copy(alpha = 0.25f),
                        topLeft = Offset(left - 4.dp.toPx(), top - 4.dp.toPx()),
                        size = Size(rectW + 8.dp.toPx(), rectH + 8.dp.toPx()),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                    )
                }

                drawRoundRect(
                    color = if (isSelected) accent else muscleIdle,
                    topLeft = Offset(left, top),
                    size = Size(rectW, rectH),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
                drawRoundRect(
                    color = if (isSelected) Color.White.copy(alpha = 0.8f) else bodySilhouette,
                    topLeft = Offset(left, top),
                    size = Size(rectW, rectH),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    style = Stroke(width = if (isSelected) 2.dp.toPx() else 1.dp.toPx())
                )
            }
        }
    }
}
