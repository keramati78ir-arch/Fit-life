package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.VertexMode
import androidx.compose.ui.graphics.Vertices
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.model.ExercisePoseType
import com.example.ui.theme.CyanPulse
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private data class Vec3(val x: Float, val y: Float, val z: Float)

private operator fun Vec3.plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
private operator fun Vec3.minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
private operator fun Vec3.times(s: Float) = Vec3(x * s, y * s, z * s)
private fun Vec3.dot(o: Vec3) = x * o.x + y * o.y + z * o.z
private fun Vec3.cross(o: Vec3) = Vec3(
    y * o.z - z * o.y,
    z * o.x - x * o.z,
    x * o.y - y * o.x
)

private fun Vec3.normalized(): Vec3 {
    val len = sqrt(x * x + y * y + z * z)
    return if (len < 1e-5f) Vec3(0f, 1f, 0f) else Vec3(x / len, y / len, z / len)
}

private fun lerpVec3(a: Vec3, b: Vec3, t: Float) = Vec3(
    a.x + (b.x - a.x) * t,
    a.y + (b.y - a.y) * t,
    a.z + (b.z - a.z) * t
)

private enum class MuscleZone {
    NONE, CHEST, BACK, SHOULDERS, BICEPS, TRICEPS, FOREARMS,
    ABS, OBLIQUES, QUADS, HAMSTRINGS, GLUTES, CALVES
}

private enum class SurfaceMaterial {
    SKIN, HAIR, SHORTS, SHOE, SHOE_SOLE, EQUIPMENT_METAL, EQUIPMENT_PAD, EQUIPMENT_PLATE
}

private data class MeshVertex3D(
    val pos: Vec3,
    val normal: Vec3,
    val material: SurfaceMaterial,
    val zone: MuscleZone,
    val fiberFactor: Float = 1f
)

private data class Triangle3D(
    val p0: Offset,
    val p1: Offset,
    val p2: Offset,
    val c0: Color,
    val c1: Color,
    val c2: Color,
    val avgDepth: Float
)

@Composable
fun ExercisePoseAnimationCard(
    poseType: ExercisePoseType,
    startLabel: String,
    endLabel: String,
    modifier: Modifier = Modifier,
    muscleCategory: String = "",
    exerciseId: String = ""
) {
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian

    val catNorm = muscleCategory.lowercase()
    val defaultYaw = remember(catNorm, exerciseId) {
        when {
            catNorm.contains("back") || catNorm.contains("hamstring") ||
                catNorm.contains("glute") || catNorm.contains("tricep") -> 142f
            else -> 34f
        }
    }
    var yawDeg by remember(exerciseId, catNorm) { mutableFloatStateOf(defaultYaw) }
    var pitchDeg by remember(exerciseId, catNorm) { mutableFloatStateOf(12f) }
    var isPlaying by remember { mutableStateOf(true) }

    val transition = rememberInfiniteTransition(label = "exercise_3d_human")
    val animPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pose_phase_3d_human"
    )
    val phase = if (isPlaying) animPhase else 0.72f

    val primaryGlowColor = MaterialTheme.colorScheme.primary
    val secondaryGlowColor = CyanPulse
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    val (primaryZones, secondaryZones) = remember(muscleCategory, poseType, exerciseId) {
        resolveTargetMuscles(muscleCategory, poseType, exerciseId)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (phase < 0.5f) "● $startLabel" else "○ $startLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (phase < 0.5f) primaryGlowColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (phase >= 0.5f) "● $endLabel" else "○ $endLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (phase >= 0.5f) primaryGlowColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewInAr,
                            contentDescription = null,
                            tint = primaryGlowColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isFa) "آناتومی سه‌بعدی" else "3D Anatomy",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) strings.pause else strings.resume,
                        tint = primaryGlowColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Interactive 3D Human Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        yawDeg = (yawDeg + dragAmount.x * 0.55f) % 360f
                        pitchDeg = (pitchDeg - dragAmount.y * 0.35f).coerceIn(-25f, 52f)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val scale = minOf(w, h) * 0.44f
                val cx = w * 0.5f
                val cy = h * 0.52f

                val yawRad = (yawDeg * PI / 180.0).toFloat()
                val pitchRad = (pitchDeg * PI / 180.0).toFloat()
                val cosY = cos(yawRad)
                val sinY = sin(yawRad)
                val cosP = cos(pitchRad)
                val sinP = sin(pitchRad)

                fun rotateCam(v: Vec3): Vec3 {
                    val x1 = v.x * cosY + v.z * sinY
                    val z1 = -v.x * sinY + v.z * cosY
                    val y2 = v.y * cosP - z1 * sinP
                    val z2 = v.y * sinP + z1 * cosP
                    return Vec3(x1, y2, z2)
                }

                fun project(camPt: Vec3): Offset {
                    val camDist = 3.5f
                    val persp = camDist / (camDist - camPt.z).coerceAtLeast(1.1f)
                    return Offset(
                        x = cx + camPt.x * scale * persp,
                        y = cy - camPt.y * scale * persp
                    )
                }

                // 1. 3D Floor Reference Grid
                val floorY = -0.95f
                val gridExtent = 1.15f
                val steps = 4
                for (i in -steps..steps) {
                    val v = i * (gridExtent / steps)
                    drawLine(
                        gridColor,
                        project(rotateCam(Vec3(v, floorY, -gridExtent))),
                        project(rotateCam(Vec3(v, floorY, gridExtent))),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        gridColor,
                        project(rotateCam(Vec3(-gridExtent, floorY, v))),
                        project(rotateCam(Vec3(gridExtent, floorY, v))),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // 2. Soft studio shadow underneath the athlete
                val rig = buildPoseRig3D(poseType, muscleCategory, exerciseId, phase)
                val shadowCenter = project(rotateCam(Vec3(rig.pelvis.x, floorY + 0.005f, rig.pelvis.z)))
                drawOval(
                    color = Color.Black.copy(alpha = 0.24f),
                    topLeft = Offset(shadowCenter.x - scale * 0.34f, shadowCenter.y - scale * 0.11f),
                    size = androidx.compose.ui.geometry.Size(scale * 0.68f, scale * 0.22f)
                )

                // 3. Build 3D Sculpted Human Mesh + Equipment Triangles
                val rawTris = mutableListOf<Array<MeshVertex3D>>()
                buildHumanAthleteMesh(rig, floorY, rawTris)

                val keyLight = Vec3(-0.42f, 0.68f, 0.60f).normalized()
                val fillLight = Vec3(0.55f, 0.15f, 0.45f).normalized()
                val skinLight = Color(0xFFDFB99F)
                val skinShadow = Color(0xFF7A5340)
                val hairLight = Color(0xFF2E2725)
                val hairShadow = Color(0xFF141110)
                val shortsLight = Color(0xFF2F3644)
                val shortsShadow = Color(0xFF161A22)
                val shoeLight = Color(0xFF2B313D)
                val shoeShadow = Color(0xFF14171E)
                val soleLight = Color(0xFFE7ECF2)
                val soleShadow = Color(0xFF9AA3B2)
                val pulse = 0.65f + 0.35f * phase

                fun shadeVertex(v: MeshVertex3D): Pair<Vec3, Color> {
                    val cPos = rotateCam(v.pos)
                    val cNorm = rotateCam(v.normal).normalized()

                    val ndotl = max(0f, cNorm.dot(keyLight))
                    val nfill = max(0f, cNorm.dot(fillLight))
                    val rim = (1f - abs(cNorm.z)).coerceIn(0f, 1f).pow(2.4f)
                    val shadeT = (0.28f + 0.62f * ndotl + 0.18f * nfill).coerceIn(0f, 1f)

                    val (baseCol, isGlowTarget) = when {
                        v.zone != MuscleZone.NONE && v.zone in primaryZones -> {
                            val litSkin = lerp(skinShadow, skinLight, shadeT)
                            val glowing = lerp(litSkin, primaryGlowColor, (0.76f * pulse + 0.16f) * v.fiberFactor)
                            val shadedGlow = lerp(glowing * 0.55f, glowing, 0.35f + 0.65f * shadeT)
                            shadedGlow to true
                        }
                        v.zone != MuscleZone.NONE && v.zone in secondaryZones -> {
                            val litSkin = lerp(skinShadow, skinLight, shadeT)
                            val glowing = lerp(litSkin, secondaryGlowColor, (0.62f + 0.16f * phase) * v.fiberFactor)
                            val shadedGlow = lerp(glowing * 0.6f, glowing, 0.35f + 0.65f * shadeT)
                            shadedGlow to true
                        }
                        v.material == SurfaceMaterial.HAIR -> lerp(hairShadow, hairLight, shadeT) to false
                        v.material == SurfaceMaterial.SHORTS -> lerp(shortsShadow, shortsLight, shadeT) to false
                        v.material == SurfaceMaterial.SHOE -> lerp(shoeShadow, shoeLight, shadeT) to false
                        v.material == SurfaceMaterial.SHOE_SOLE -> lerp(soleShadow, soleLight, shadeT) to false
                        v.material == SurfaceMaterial.EQUIPMENT_METAL ->
                            lerp(Color(0xFF565E6B), Color(0xFFB5BECC), shadeT) to false
                        v.material == SurfaceMaterial.EQUIPMENT_PAD ->
                            lerp(Color(0xFF1A1E26), Color(0xFF333A48), shadeT) to false
                        v.material == SurfaceMaterial.EQUIPMENT_PLATE ->
                            lerp(Color(0xFF222731), Color(0xFF475063), shadeT) to false
                        else -> lerp(skinShadow, skinLight, shadeT) to false
                    }

                    val finalCol = if (isGlowTarget) {
                        lerp(baseCol, Color.White, rim * 0.22f)
                    } else {
                        lerp(baseCol, Color.White, rim * 0.12f)
                    }
                    return cPos to finalCol
                }

                val projectedTris = ArrayList<Triangle3D>(rawTris.size)
                for (tri in rawTris) {
                    val (c0Pos, col0) = shadeVertex(tri[0])
                    val (c1Pos, col1) = shadeVertex(tri[1])
                    val (c2Pos, col2) = shadeVertex(tri[2])
                    val p0 = project(c0Pos)
                    val p1 = project(c1Pos)
                    val p2 = project(c2Pos)
                    projectedTris += Triangle3D(
                        p0 = p0,
                        p1 = p1,
                        p2 = p2,
                        c0 = col0,
                        c1 = col1,
                        c2 = col2,
                        avgDepth = (c0Pos.z + c1Pos.z + c2Pos.z) / 3f
                    )
                }

                // Back-to-front Painter's sort
                projectedTris.sortBy { it.avgDepth }

                if (projectedTris.isNotEmpty()) {
                    val positions = ArrayList<Offset>(projectedTris.size * 3)
                    val colors = ArrayList<Color>(projectedTris.size * 3)
                    val texCoords = ArrayList<Offset>(projectedTris.size * 3)
                    val indices = ArrayList<Int>(projectedTris.size * 3)
                    var idx = 0
                    for (t in projectedTris) {
                        positions.add(t.p0); positions.add(t.p1); positions.add(t.p2)
                        colors.add(t.c0); colors.add(t.c1); colors.add(t.c2)
                        texCoords.add(Offset.Zero); texCoords.add(Offset.Zero); texCoords.add(Offset.Zero)
                        indices.add(idx); indices.add(idx + 1); indices.add(idx + 2)
                        idx += 3
                    }
                    val mesh = Vertices(
                        vertexMode = VertexMode.Triangles,
                        positions = positions,
                        textureCoordinates = texCoords,
                        colors = colors,
                        indices = indices
                    )
                    val paint = Paint().apply {
                        color = Color.White
                        isAntiAlias = true
                    }
                    drawIntoCanvas { canvas ->
                        canvas.drawVertices(mesh, BlendMode.Modulate, paint)
                    }
                }
            }

            // Muscle Activation Legend Overlay
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(
                        color = primaryGlowColor,
                        label = if (isFa) "عضله اصلی" else "Primary"
                    )
                    LegendDot(
                        color = secondaryGlowColor,
                        label = if (isFa) "کمکی" else "Secondary"
                    )
                }
            }

            // Drag Orbit Hint
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
            ) {
                Text(
                    text = if (isFa) "برای چرخش بکشید ↻" else "Drag to rotate ↻",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Camera Angle Presets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Triple("3D", if (isFa) "سه‌بعدی ۴۵°" else "3D 45°", 34f to 12f),
                Triple("Front", if (isFa) "روبرو" else "Front", 0f to 8f),
                Triple("Side", if (isFa) "کنار" else "Side", 90f to 8f),
                Triple("Back", if (isFa) "پشت" else "Back", 180f to 10f)
            ).forEach { (_, label, angles) ->
                val selected = abs(((yawDeg - angles.first + 540f) % 360f) - 180f) < 15f
                FilterChip(
                    selected = selected,
                    onClick = {
                        yawDeg = angles.first
                        pitchDeg = angles.second
                    },
                    label = { Text(label, maxLines = 1) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private operator fun Color.times(scale: Float): Color = Color(
    red = (red * scale).coerceIn(0f, 1f),
    green = (green * scale).coerceIn(0f, 1f),
    blue = (blue * scale).coerceIn(0f, 1f),
    alpha = alpha
)

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
    }
}

// ============================================================================
// 3D SCULPTED ANATOMICAL HUMAN MESH BUILDER
// ============================================================================

private fun buildOrthonormalFrame(axis: Vec3, forwardHint: Vec3): Pair<Vec3, Vec3> {
    val up = axis.normalized()
    var right = forwardHint.cross(up)
    if (right.dot(right) < 1e-5f) {
        val alt = if (abs(up.y) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(1f, 0f, 0f)
        right = alt.cross(up)
    }
    val rNorm = right.normalized()
    val fNorm = up.cross(rNorm).normalized()
    return rNorm to fNorm
}

private fun addLoftedTube(
    outTris: MutableList<Array<MeshVertex3D>>,
    rings: List<List<MeshVertex3D>>,
    capStartCenter: MeshVertex3D? = null,
    capEndCenter: MeshVertex3D? = null
) {
    if (rings.size < 2) return
    val segs = rings[0].size
    for (r in 0 until rings.size - 1) {
        val rowA = rings[r]
        val rowB = rings[r + 1]
        for (s in 0 until segs) {
            val sNext = (s + 1) % segs
            val a0 = rowA[s]
            val a1 = rowA[sNext]
            val b0 = rowB[s]
            val b1 = rowB[sNext]
            outTris.add(arrayOf(a0, a1, b1))
            outTris.add(arrayOf(a0, b1, b0))
        }
    }
    if (capStartCenter != null) {
        val row = rings.first()
        for (s in 0 until segs) {
            val sNext = (s + 1) % segs
            outTris.add(arrayOf(capStartCenter, row[sNext], row[s]))
        }
    }
    if (capEndCenter != null) {
        val row = rings.last()
        for (s in 0 until segs) {
            val sNext = (s + 1) % segs
            outTris.add(arrayOf(capEndCenter, row[s], row[sNext]))
        }
    }
}

private fun buildHumanAthleteMesh(
    rig: PoseRig3D,
    floorY: Float,
    outTris: MutableList<Array<MeshVertex3D>>
) {
    val bodyUp = (rig.neck - rig.pelvis).normalized()
    val torsoForward = rig.torsoForward.normalized()
    val torsoRight = torsoForward.cross(bodyUp).normalized()

    // ------------------------------------------------------------------------
    // 1. SCULPTED ANATOMICAL TORSO (Pelvis -> Waist -> Ribcage -> Chest/Lats -> Traps)
    // ------------------------------------------------------------------------
    val torsoSegs = 16
    data class TorsoSlice(val t: Float, val rx: Float, val rzFront: Float, val rzBack: Float, val zShift: Float)
    val torsoSlices = listOf(
        TorsoSlice(0.00f, 0.145f, 0.088f, 0.118f, -0.01f), // Pelvis / Glutes
        TorsoSlice(0.14f, 0.152f, 0.095f, 0.122f, -0.01f), // Upper Glute / Hip crest
        TorsoSlice(0.30f, 0.132f, 0.092f, 0.085f, 0.005f), // Narrow Waist / Lower Abs
        TorsoSlice(0.48f, 0.146f, 0.102f, 0.092f, 0.01f),  // Mid Abs / Obliques
        TorsoSlice(0.64f, 0.172f, 0.116f, 0.106f, 0.015f), // Lower Pecs / Lats
        TorsoSlice(0.78f, 0.194f, 0.126f, 0.112f, 0.012f), // Upper Chest / Broad Lats
        TorsoSlice(0.90f, 0.186f, 0.102f, 0.098f, 0.00f),  // Clavicle / Traps
        TorsoSlice(1.00f, 0.068f, 0.064f, 0.064f, 0.00f)   // Neck Collar
    )

    val torsoRings = torsoSlices.map { sl ->
        val center = lerpVec3(rig.pelvis, rig.neck, sl.t) + torsoForward * sl.zShift
        (0 until torsoSegs).map { s ->
            val theta = (s.toFloat() / torsoSegs) * (2f * PI.toFloat())
            val cosT = cos(theta) // +1 front, -1 back
            val sinT = sin(theta) // +1 right, -1 left
            val isFront = cosT >= 0f
            var rz = if (isFront) sl.rzFront else sl.rzBack
            var rx = sl.rx

            // Anatomical pectoral bulge & sternum crease
            if (isFront && sl.t in 0.60f..0.88f) {
                val pecWave = sin((abs(sinT) * PI).toFloat()).coerceAtLeast(0f)
                rz += pecWave * 0.016f
                if (abs(sinT) < 0.18f) rz -= 0.010f
            }
            // Spine furrow on the back
            if (!isFront && sl.t in 0.25f..0.88f && abs(sinT) < 0.25f) {
                rz -= (1f - abs(sinT) / 0.25f) * 0.012f
            }
            // Subtle obliques pinch at waist
            if (sl.t in 0.24f..0.46f && abs(sinT) > 0.7f) {
                rx -= 0.006f
            }

            val radialOffset = torsoRight * (sinT * rx) + torsoForward * (cosT * rz)
            val pos = center + radialOffset
            val normal = radialOffset.normalized()

            val (mat, zone, fiber) = when {
                // Shorts cover lower pelvis unless Glutes are highlighted
                sl.t <= 0.18f -> {
                    if (!isFront && cosT < -0.25f) {
                        Triple(SurfaceMaterial.SHORTS, MuscleZone.GLUTES, 0.85f + 0.15f * abs(sinT))
                    } else {
                        Triple(SurfaceMaterial.SHORTS, MuscleZone.NONE, 1f)
                    }
                }
                // Upper chest pectorals
                isFront && cosT > 0.30f && sl.t in 0.56f..0.88f -> {
                    val sternumSplit = if (abs(sinT) < 0.14f) 0.58f else 1f
                    Triple(SurfaceMaterial.SKIN, MuscleZone.CHEST, sternumSplit)
                }
                // Six-pack Rectus Abdominis
                isFront && cosT > 0.45f && abs(sinT) < 0.58f && sl.t in 0.20f..0.58f -> {
                    val abGroove = 0.78f + 0.22f * abs(sin(sl.t * 28f))
                    val centerGroove = if (abs(sinT) < 0.10f) 0.68f else 1f
                    Triple(SurfaceMaterial.SKIN, MuscleZone.ABS, abGroove * centerGroove)
                }
                // Obliques on sides
                abs(sinT) >= 0.55f && sl.t in 0.20f..0.64f ->
                    Triple(SurfaceMaterial.SKIN, MuscleZone.OBLIQUES, 0.92f)
                // Back (Lats & Traps)
                !isFront && cosT < -0.15f && sl.t in 0.36f..0.94f -> {
                    val spineSplit = if (abs(sinT) < 0.14f) 0.65f else 1f
                    Triple(SurfaceMaterial.SKIN, MuscleZone.BACK, spineSplit)
                }
                // Clavicle/Traps top collar
                sl.t > 0.88f && !isFront -> Triple(SurfaceMaterial.SKIN, MuscleZone.BACK, 0.85f)
                else -> Triple(SurfaceMaterial.SKIN, MuscleZone.NONE, 1f)
            }
            MeshVertex3D(pos, normal, mat, zone, fiber)
        }
    }
    addLoftedTube(
        outTris,
        torsoRings,
        capStartCenter = MeshVertex3D(rig.pelvis, bodyUp * -1f, SurfaceMaterial.SHORTS, MuscleZone.NONE),
        capEndCenter = MeshVertex3D(rig.neck, bodyUp, SurfaceMaterial.SKIN, MuscleZone.NONE)
    )

    // ------------------------------------------------------------------------
    // 2. HUMAN NECK, JAWLINE, FACE PROFILE & HAIR CAP
    // ------------------------------------------------------------------------
    val headAxis = (rig.head - rig.neck).normalized()
    val headLen = sqrt((rig.head - rig.neck).dot(rig.head - rig.neck)).coerceAtLeast(0.18f)
    val neckBase = rig.neck - headAxis * 0.02f
    val headTop = rig.neck + headAxis * (headLen + 0.11f)
    val (headRight, headFwd) = buildOrthonormalFrame(headAxis, torsoForward)
    val headSegs = 14

    data class HeadSlice(val t: Float, val rx: Float, val rzFront: Float, val rzBack: Float, val fwdShift: Float, val isHairOnly: Boolean = false)
    val headSlices = listOf(
        HeadSlice(0.00f, 0.060f, 0.055f, 0.058f, 0.00f),   // Neck base
        HeadSlice(0.24f, 0.052f, 0.050f, 0.054f, 0.005f),  // Mid neck
        HeadSlice(0.38f, 0.062f, 0.088f, 0.065f, 0.015f),  // Chin & jawline
        HeadSlice(0.55f, 0.072f, 0.086f, 0.082f, 0.012f),  // Cheekbones & nose level
        HeadSlice(0.72f, 0.075f, 0.082f, 0.088f, 0.005f),  // Brow & temples
        HeadSlice(0.88f, 0.066f, 0.072f, 0.078f, -0.004f, isHairOnly = true), // Upper cranium
        HeadSlice(1.00f, 0.024f, 0.024f, 0.026f, -0.005f, isHairOnly = true)  // Crown
    )

    val headRings = headSlices.map { hs ->
        val c = lerpVec3(neckBase, headTop, hs.t) + headFwd * hs.fwdShift
        (0 until headSegs).map { s ->
            val theta = (s.toFloat() / headSegs) * (2f * PI.toFloat())
            val cosT = cos(theta)
            val sinT = sin(theta)
            var rz = if (cosT >= 0f) hs.rzFront else hs.rzBack
            // Sculpted nose ridge in front profile
            if (hs.t in 0.48f..0.64f && cosT > 0.88f) {
                rz += (cosT - 0.88f) * 0.16f
            }
            val radial = headRight * (sinT * hs.rx) + headFwd * (cosT * rz)
            val pos = c + radial
            val normal = (radial + headAxis * ((hs.t - 0.65f).coerceAtLeast(0f) * 0.08f)).normalized()
            val isHair = hs.isHairOnly || (hs.t >= 0.62f && cosT < 0.25f) || (hs.t >= 0.76f)
            MeshVertex3D(pos, normal, if (isHair) SurfaceMaterial.HAIR else SurfaceMaterial.SKIN, MuscleZone.NONE)
        }
    }
    addLoftedTube(
        outTris,
        headRings,
        capEndCenter = MeshVertex3D(headTop + headAxis * 0.012f, headAxis, SurfaceMaterial.HAIR, MuscleZone.NONE)
    )

    // ------------------------------------------------------------------------
    // 3. HUMAN ARMS (Deltoid Cap -> Bicep/Tricep -> Tapered Forearm -> Fist/Hand)
    // ------------------------------------------------------------------------
    fun buildHumanArm(shoulder: Vec3, elbow: Vec3, wrist: Vec3) {
        // Shoulder-to-neck trapezius/deltoid bridge so shoulder has no robotic socket gap
        val collarAttach = lerpVec3(rig.neck, shoulder, 0.42f)
        buildLimbSegment(
            outTris = outTris,
            pStart = collarAttach,
            pEnd = shoulder,
            forwardHint = torsoForward,
            segs = 10,
            capEnds = true,
            profile = listOf(
                Triple(0.0f, 0.056f, 0.052f),
                Triple(0.55f, 0.068f, 0.064f),
                Triple(1.0f, 0.064f, 0.062f)
            )
        ) { t, cosT, _ ->
            val zone = if (t > 0.35f) MuscleZone.SHOULDERS else if (cosT < -0.2f) MuscleZone.BACK else MuscleZone.CHEST
            Triple(SurfaceMaterial.SKIN, zone, 0.92f)
        }

        // Upper Arm: Deltoid cap -> Biceps (front) / Triceps (back) -> Tapered Elbow
        buildLimbSegment(
            outTris = outTris,
            pStart = shoulder,
            pEnd = elbow,
            forwardHint = torsoForward,
            segs = 12,
            capEnds = true,
            profile = listOf(
                Triple(0.00f, 0.064f, 0.064f), // Deltoid top
                Triple(0.24f, 0.060f, 0.062f), // Lower deltoid
                Triple(0.54f, 0.054f, 0.059f), // Bicep/Tricep peak
                Triple(0.84f, 0.044f, 0.046f), // Distal taper
                Triple(1.00f, 0.040f, 0.040f)  // Natural elbow
            )
        ) { t, cosT, _ ->
            val zone = when {
                t < 0.28f -> MuscleZone.SHOULDERS
                cosT >= 0.05f -> MuscleZone.BICEPS
                else -> MuscleZone.TRICEPS
            }
            Triple(SurfaceMaterial.SKIN, zone, 0.95f)
        }

        // Forearm: Elbow -> Brachioradialis belly -> Tapered Wrist
        buildLimbSegment(
            outTris = outTris,
            pStart = elbow,
            pEnd = wrist,
            forwardHint = torsoForward,
            segs = 10,
            capEnds = true,
            profile = listOf(
                Triple(0.00f, 0.040f, 0.040f), // Elbow blend
                Triple(0.25f, 0.046f, 0.045f), // Forearm belly
                Triple(0.65f, 0.036f, 0.035f), // Mid forearm taper
                Triple(1.00f, 0.028f, 0.026f)  // Slim wrist
            )
        ) { _, _, _ ->
            Triple(SurfaceMaterial.SKIN, MuscleZone.FOREARMS, 0.95f)
        }

        // Sculpted Human Hand / Fist extending from Wrist
        val armDir = (wrist - elbow).normalized()
        val handEnd = wrist + armDir * 0.082f
        buildLimbSegment(
            outTris = outTris,
            pStart = wrist,
            pEnd = handEnd,
            forwardHint = torsoForward,
            segs = 10,
            capEnds = true,
            profile = listOf(
                Triple(0.00f, 0.028f, 0.024f),
                Triple(0.45f, 0.036f, 0.028f), // Palm / knuckles
                Triple(1.00f, 0.024f, 0.020f)  // Curled fingers
            )
        ) { _, _, _ ->
            Triple(SurfaceMaterial.SKIN, MuscleZone.NONE, 1f)
        }
    }

    buildHumanArm(rig.shoulderL, rig.elbowL, rig.wristL)
    buildHumanArm(rig.shoulderR, rig.elbowR, rig.wristR)

    // ------------------------------------------------------------------------
    // 4. HUMAN LEGS (Glutes/Hip -> Quads/Hamstrings -> Knee -> Calves -> Sneakers)
    // ------------------------------------------------------------------------
    fun buildHumanLeg(hip: Vec3, knee: Vec3, ankle: Vec3) {
        val legFwd = torsoForward
        // Thigh: Hip -> Quad/Hamstring belly -> Natural Knee
        buildLimbSegment(
            outTris = outTris,
            pStart = hip,
            pEnd = knee,
            forwardHint = legFwd,
            segs = 12,
            capEnds = true,
            profile = listOf(
                Triple(0.00f, 0.088f, 0.092f), // Upper hip/glute
                Triple(0.28f, 0.084f, 0.088f), // Upper thigh (shorts hem)
                Triple(0.58f, 0.074f, 0.078f), // Mid quad / hamstring sweep
                Triple(0.86f, 0.058f, 0.060f), // Lower thigh taper
                Triple(1.00f, 0.052f, 0.054f)  // Natural knee
            )
        ) { t, cosT, _ ->
            val zone = when {
                t < 0.24f && cosT < -0.25f -> MuscleZone.GLUTES
                cosT >= 0.0f -> MuscleZone.QUADS
                else -> MuscleZone.HAMSTRINGS
            }
            val mat = if (t <= 0.30f) SurfaceMaterial.SHORTS else SurfaceMaterial.SKIN
            Triple(mat, zone, 0.94f)
        }

        // Lower Leg: Knee -> Gastrocnemius Calf belly -> Slim Ankle
        buildLimbSegment(
            outTris = outTris,
            pStart = knee,
            pEnd = ankle,
            forwardHint = legFwd,
            segs = 10,
            capEnds = true,
            profile = listOf(
                Triple(0.00f, 0.051f, 0.052f), // Knee blend
                Triple(0.28f, 0.055f, 0.060f), // Calf muscle belly
                Triple(0.65f, 0.042f, 0.044f), // Lower calf taper
                Triple(1.00f, 0.031f, 0.032f)  // Slim ankle
            )
        ) { t, cosT, _ ->
            val zone = if (t in 0.14f..0.72f && cosT < 0.35f) MuscleZone.CALVES else MuscleZone.NONE
            Triple(SurfaceMaterial.SKIN, zone, 0.95f)
        }

        // Athletic Training Shoe planted naturally at ankle -> toe
        val footDir = Vec3(torsoForward.x, 0f, torsoForward.z).let {
            if (it.dot(it) < 1e-4f) Vec3(0f, 0f, 1f) else it.normalized()
        }
        val heel = ankle - footDir * 0.045f + Vec3(0f, -0.025f, 0f)
        val toe = ankle + footDir * 0.135f + Vec3(0f, -0.025f, 0f)
        buildLimbSegment(
            outTris = outTris,
            pStart = heel,
            pEnd = toe,
            forwardHint = Vec3(0f, 1f, 0f),
            segs = 10,
            capEnds = true,
            profile = listOf(
                Triple(0.00f, 0.036f, 0.038f),
                Triple(0.40f, 0.042f, 0.036f),
                Triple(0.82f, 0.040f, 0.025f),
                Triple(1.00f, 0.026f, 0.016f)
            )
        ) { _, cosT, _ ->
            // cosT < -0.35 corresponds to bottom sole facing -Y
            val mat = if (cosT < -0.30f) SurfaceMaterial.SHOE_SOLE else SurfaceMaterial.SHOE
            Triple(mat, MuscleZone.NONE, 1f)
        }
    }

    buildHumanLeg(rig.hipL, rig.kneeL, rig.ankleL)
    buildHumanLeg(rig.hipR, rig.kneeR, rig.ankleR)

    // ------------------------------------------------------------------------
    // 5. 3D GYM EQUIPMENT (Padded Bench, Barbell + Weight Plates, Dumbbells)
    // ------------------------------------------------------------------------
    rig.benchPoints?.let { (b1, b2) ->
        // Padded bench top
        buildLimbSegment(
            outTris = outTris,
            pStart = b1,
            pEnd = b2,
            forwardHint = Vec3(0f, 1f, 0f),
            segs = 8,
            capEnds = true,
            profile = listOf(
                Triple(0f, 0.11f, 0.045f),
                Triple(0.5f, 0.11f, 0.045f),
                Triple(1f, 0.11f, 0.045f)
            )
        ) { _, _, _ -> Triple(SurfaceMaterial.EQUIPMENT_PAD, MuscleZone.NONE, 1f) }

        // Front & back steel support legs
        listOf(b1, b2).forEach { post ->
            buildLimbSegment(
                outTris = outTris,
                pStart = post,
                pEnd = Vec3(post.x, floorY, post.z),
                forwardHint = Vec3(0f, 0f, 1f),
                segs = 6,
                capEnds = true,
                profile = listOf(Triple(0f, 0.024f, 0.024f), Triple(1f, 0.024f, 0.024f))
            ) { _, _, _ -> Triple(SurfaceMaterial.EQUIPMENT_METAL, MuscleZone.NONE, 1f) }
        }
    }

    rig.barbellEnds?.let { (barL, barR) ->
        // Steel bar
        buildLimbSegment(
            outTris = outTris,
            pStart = barL,
            pEnd = barR,
            forwardHint = Vec3(0f, 1f, 0f),
            segs = 8,
            capEnds = true,
            profile = listOf(Triple(0f, 0.015f, 0.015f), Triple(1f, 0.015f, 0.015f))
        ) { _, _, _ -> Triple(SurfaceMaterial.EQUIPMENT_METAL, MuscleZone.NONE, 1f) }

        // 3D Weight Plates on both ends
        val dir = (barR - barL).normalized()
        listOf(
            (barL + dir * 0.03f) to (barL + dir * 0.075f),
            (barR - dir * 0.075f) to (barR - dir * 0.03f)
        ).forEach { (pA, pB) ->
            buildLimbSegment(
                outTris = outTris,
                pStart = pA,
                pEnd = pB,
                forwardHint = Vec3(0f, 1f, 0f),
                segs = 12,
                capEnds = true,
                profile = listOf(Triple(0f, 0.105f, 0.105f), Triple(1f, 0.105f, 0.105f))
            ) { _, _, _ -> Triple(SurfaceMaterial.EQUIPMENT_PLATE, MuscleZone.NONE, 1f) }
        }
    }

    rig.dumbbells.forEach { dCenter ->
        val dAxis = torsoRight * 0.085f
        val dStart = dCenter - dAxis
        val dEnd = dCenter + dAxis
        // Handle
        buildLimbSegment(
            outTris = outTris,
            pStart = dStart,
            pEnd = dEnd,
            forwardHint = Vec3(0f, 1f, 0f),
            segs = 6,
            capEnds = true,
            profile = listOf(Triple(0f, 0.014f, 0.014f), Triple(1f, 0.014f, 0.014f))
        ) { _, _, _ -> Triple(SurfaceMaterial.EQUIPMENT_METAL, MuscleZone.NONE, 1f) }
        // Dumbbell end bells
        listOf(
            dStart to (dStart + dAxis * 0.42f),
            (dEnd - dAxis * 0.42f) to dEnd
        ).forEach { (bA, bB) ->
            buildLimbSegment(
                outTris = outTris,
                pStart = bA,
                pEnd = bB,
                forwardHint = Vec3(0f, 1f, 0f),
                segs = 8,
                capEnds = true,
                profile = listOf(Triple(0f, 0.052f, 0.052f), Triple(1f, 0.052f, 0.052f))
            ) { _, _, _ -> Triple(SurfaceMaterial.EQUIPMENT_PLATE, MuscleZone.NONE, 1f) }
        }
    }
}

private inline fun buildLimbSegment(
    outTris: MutableList<Array<MeshVertex3D>>,
    pStart: Vec3,
    pEnd: Vec3,
    forwardHint: Vec3,
    segs: Int,
    capEnds: Boolean = false,
    profile: List<Triple<Float, Float, Float>>, // (t, rx, rz)
    styleAt: (t: Float, cosT: Float, sinT: Float) -> Triple<SurfaceMaterial, MuscleZone, Float>
) {
    val axis = pEnd - pStart
    if (axis.dot(axis) < 1e-6f) return
    val (right, fwd) = buildOrthonormalFrame(axis, forwardHint)
    val up = axis.normalized()

    val rings = profile.map { (t, rx, rz) ->
        val center = lerpVec3(pStart, pEnd, t)
        (0 until segs).map { s ->
            val theta = (s.toFloat() / segs) * (2f * PI.toFloat())
            val cosT = cos(theta)
            val sinT = sin(theta)
            val radial = right * (sinT * rx) + fwd * (cosT * rz)
            val pos = center + radial
            val normal = radial.normalized()
            val (mat, zone, fiber) = styleAt(t, cosT, sinT)
            MeshVertex3D(pos, normal, mat, zone, fiber)
        }
    }

    val capStart = if (capEnds) {
        val (mat, zone, fiber) = styleAt(0f, 0f, 0f)
        MeshVertex3D(pStart, up * -1f, mat, zone, fiber)
    } else null

    val capEnd = if (capEnds) {
        val (mat, zone, fiber) = styleAt(1f, 0f, 0f)
        MeshVertex3D(pEnd, up, mat, zone, fiber)
    } else null

    addLoftedTube(outTris, rings, capStart, capEnd)
}

// ============================================================================
// BIOMECHANICAL POSE & TARGET MUSCLE RESOLVER
// ============================================================================

private data class PoseRig3D(
    val head: Vec3,
    val neck: Vec3,
    val pelvis: Vec3,
    val torsoForward: Vec3,
    val shoulderL: Vec3,
    val shoulderR: Vec3,
    val elbowL: Vec3,
    val elbowR: Vec3,
    val wristL: Vec3,
    val wristR: Vec3,
    val hipL: Vec3,
    val hipR: Vec3,
    val kneeL: Vec3,
    val kneeR: Vec3,
    val ankleL: Vec3,
    val ankleR: Vec3,
    val benchPoints: Pair<Vec3, Vec3>? = null,
    val barbellEnds: Pair<Vec3, Vec3>? = null,
    val dumbbells: List<Vec3> = emptyList()
)

private fun resolveTargetMuscles(
    category: String,
    poseType: ExercisePoseType,
    exerciseId: String
): Pair<Set<MuscleZone>, Set<MuscleZone>> {
    val cat = category.lowercase()
    return when {
        cat.contains("chest") -> setOf(MuscleZone.CHEST) to setOf(MuscleZone.SHOULDERS, MuscleZone.TRICEPS)
        cat.contains("back") -> setOf(MuscleZone.BACK) to setOf(MuscleZone.BICEPS, MuscleZone.FOREARMS)
        cat.contains("shoulder") -> setOf(MuscleZone.SHOULDERS) to setOf(MuscleZone.TRICEPS, MuscleZone.BACK)
        cat.contains("bicep") -> setOf(MuscleZone.BICEPS) to setOf(MuscleZone.FOREARMS)
        cat.contains("tricep") -> setOf(MuscleZone.TRICEPS) to setOf(MuscleZone.SHOULDERS, MuscleZone.CHEST)
        cat.contains("forearm") -> setOf(MuscleZone.FOREARMS) to setOf(MuscleZone.BICEPS)
        cat.contains("abs") -> setOf(MuscleZone.ABS) to setOf(MuscleZone.OBLIQUES)
        cat.contains("oblique") -> setOf(MuscleZone.OBLIQUES) to setOf(MuscleZone.ABS)
        cat.contains("quad") -> setOf(MuscleZone.QUADS) to setOf(MuscleZone.GLUTES, MuscleZone.CALVES)
        cat.contains("hamstring") -> setOf(MuscleZone.HAMSTRINGS) to setOf(MuscleZone.GLUTES, MuscleZone.BACK)
        cat.contains("glute") -> setOf(MuscleZone.GLUTES) to setOf(MuscleZone.HAMSTRINGS, MuscleZone.QUADS)
        cat.contains("cal") -> setOf(MuscleZone.CALVES) to setOf(MuscleZone.QUADS)
        cat.contains("full") -> setOf(MuscleZone.QUADS, MuscleZone.CHEST, MuscleZone.BACK) to setOf(MuscleZone.SHOULDERS, MuscleZone.ABS, MuscleZone.GLUTES)
        exerciseId.contains("pushup") -> setOf(MuscleZone.CHEST) to setOf(MuscleZone.TRICEPS, MuscleZone.SHOULDERS)
        poseType == ExercisePoseType.PRESS -> setOf(MuscleZone.CHEST, MuscleZone.SHOULDERS) to setOf(MuscleZone.TRICEPS)
        poseType == ExercisePoseType.ROW -> setOf(MuscleZone.BACK) to setOf(MuscleZone.BICEPS)
        poseType == ExercisePoseType.SQUAT -> setOf(MuscleZone.QUADS, MuscleZone.GLUTES) to setOf(MuscleZone.HAMSTRINGS, MuscleZone.ABS)
        poseType == ExercisePoseType.HINGE -> setOf(MuscleZone.HAMSTRINGS, MuscleZone.GLUTES) to setOf(MuscleZone.BACK)
        poseType == ExercisePoseType.CURL -> setOf(MuscleZone.BICEPS) to setOf(MuscleZone.FOREARMS)
        poseType == ExercisePoseType.RAISE -> setOf(MuscleZone.SHOULDERS) to setOf(MuscleZone.BACK)
        poseType == ExercisePoseType.CORE -> setOf(MuscleZone.ABS, MuscleZone.OBLIQUES) to setOf(MuscleZone.GLUTES)
        else -> setOf(MuscleZone.QUADS, MuscleZone.CALVES, MuscleZone.ABS) to setOf(MuscleZone.SHOULDERS)
    }
}

private fun buildPoseRig3D(
    poseType: ExercisePoseType,
    category: String,
    exerciseId: String,
    phase: Float
): PoseRig3D {
    val cat = category.lowercase()
    val isTricepsPushdown = exerciseId.contains("pushdown")
    val isTricepsOverhead = !isTricepsPushdown && (cat.contains("tricep") || exerciseId.contains("tricep"))
    val isShoulderPress = (cat.contains("shoulder") || exerciseId.contains("ohp")) && poseType == ExercisePoseType.PRESS
    val isPushup = exerciseId.contains("pushup")
    val isPulldownOrPullup = exerciseId.contains("pulldown") || exerciseId.contains("pullup")
    val isLunge = exerciseId.contains("lunge")
    val isHipThrust = exerciseId.contains("thrust")
    val isPlank = exerciseId.contains("plank")

    return when {
        // Bench Press / Incline Dumbbell Press (Supine on Bench)
        poseType == ExercisePoseType.PRESS && !isShoulderPress && !isTricepsOverhead && !isPushup -> {
            val isDb = exerciseId.contains("incline") || exerciseId.contains("db")
            val benchY = -0.35f
            val lift = phase * 0.42f
            val neck = Vec3(0f, benchY + (if (isDb) 0.14f else 0f), -0.32f)
            val pelvis = Vec3(0f, benchY, 0.22f)
            val shoulderL = Vec3(-0.21f, neck.y, -0.28f)
            val shoulderR = Vec3(0.21f, neck.y, -0.28f)
            val wristY = neck.y + 0.16f + lift
            val elbowY = neck.y + 0.03f + lift * 0.65f
            val wristL = Vec3(-0.26f, wristY, -0.24f)
            val wristR = Vec3(0.26f, wristY, -0.24f)
            PoseRig3D(
                head = Vec3(0f, neck.y + 0.09f, -0.52f),
                neck = neck,
                pelvis = pelvis,
                torsoForward = Vec3(0f, 1f, 0.18f),
                shoulderL = shoulderL,
                shoulderR = shoulderR,
                elbowL = Vec3(-0.33f, elbowY, -0.18f),
                elbowR = Vec3(0.33f, elbowY, -0.18f),
                wristL = wristL,
                wristR = wristR,
                hipL = Vec3(-0.12f, benchY, 0.24f),
                hipR = Vec3(0.12f, benchY, 0.24f),
                kneeL = Vec3(-0.17f, benchY - 0.14f, 0.56f),
                kneeR = Vec3(0.17f, benchY - 0.14f, 0.56f),
                ankleL = Vec3(-0.17f, -0.92f, 0.56f),
                ankleR = Vec3(0.17f, -0.92f, 0.56f),
                benchPoints = Vec3(0f, neck.y - 0.06f, -0.55f) to Vec3(0f, benchY - 0.06f, 0.32f),
                barbellEnds = if (!isDb) (Vec3(-0.56f, wristY, -0.24f) to Vec3(0.56f, wristY, -0.24f)) else null,
                dumbbells = if (isDb) listOf(wristL, wristR) else emptyList()
            )
        }

        // Push-Up / Plank
        isPushup || isPlank -> {
            val drop = if (isPlank) 0f else (1f - phase) * 0.20f
            val neck = Vec3(0f, -0.40f + drop, -0.35f)
            val pelvis = Vec3(0f, -0.56f + drop * 0.55f, 0.18f)
            PoseRig3D(
                head = Vec3(0f, -0.31f + drop, -0.53f),
                neck = neck,
                pelvis = pelvis,
                torsoForward = Vec3(0f, -1f, 0f),
                shoulderL = Vec3(-0.21f, -0.42f + drop, -0.33f),
                shoulderR = Vec3(0.21f, -0.42f + drop, -0.33f),
                elbowL = if (isPlank) Vec3(-0.22f, -0.88f, -0.34f) else Vec3(-0.31f, -0.66f + drop * 0.45f, -0.28f),
                elbowR = if (isPlank) Vec3(0.22f, -0.88f, -0.34f) else Vec3(0.31f, -0.66f + drop * 0.45f, -0.28f),
                wristL = Vec3(-0.24f, -0.91f, if (isPlank) -0.52f else -0.34f),
                wristR = Vec3(0.24f, -0.91f, if (isPlank) -0.52f else -0.34f),
                hipL = Vec3(-0.12f, -0.57f + drop * 0.5f, 0.20f),
                hipR = Vec3(0.12f, -0.57f + drop * 0.5f, 0.20f),
                kneeL = Vec3(-0.13f, -0.74f + drop * 0.2f, 0.52f),
                kneeR = Vec3(0.13f, -0.74f + drop * 0.2f, 0.52f),
                ankleL = Vec3(-0.13f, -0.92f, 0.84f),
                ankleR = Vec3(0.13f, -0.92f, 0.84f)
            )
        }

        // Overhead Shoulder Press or Triceps Overhead Extension
        isShoulderPress || isTricepsOverhead -> {
            val press = phase * 0.36f
            val neck = Vec3(0f, 0.42f, 0f)
            val wristY = if (isTricepsOverhead) 0.44f + press * 0.85f else 0.44f + press
            val elbowY = if (isTricepsOverhead) 0.56f else 0.34f + press * 0.72f
            val wristL = Vec3(if (isTricepsOverhead) -0.10f else -0.26f, wristY, if (isTricepsOverhead) -0.02f else 0.08f)
            val wristR = Vec3(if (isTricepsOverhead) 0.10f else 0.26f, wristY, if (isTricepsOverhead) -0.02f else 0.08f)
            PoseRig3D(
                head = Vec3(0f, 0.59f, 0.02f),
                neck = neck,
                pelvis = Vec3(0f, -0.08f, 0f),
                torsoForward = Vec3(0f, 0f, 1f),
                shoulderL = Vec3(-0.21f, 0.38f, 0f),
                shoulderR = Vec3(0.21f, 0.38f, 0f),
                elbowL = Vec3(-0.24f, elbowY, 0.06f),
                elbowR = Vec3(0.24f, elbowY, 0.06f),
                wristL = wristL,
                wristR = wristR,
                hipL = Vec3(-0.12f, -0.10f, 0f),
                hipR = Vec3(0.12f, -0.10f, 0f),
                kneeL = Vec3(-0.14f, -0.50f, 0.03f),
                kneeR = Vec3(0.14f, -0.50f, 0.03f),
                ankleL = Vec3(-0.14f, -0.92f, 0f),
                ankleR = Vec3(0.14f, -0.92f, 0f),
                barbellEnds = if (isShoulderPress) (Vec3(-0.54f, wristY, 0.08f) to Vec3(0.54f, wristY, 0.08f)) else null,
                dumbbells = if (isTricepsOverhead) listOf(wristL, wristR) else emptyList()
            )
        }

        // Triceps Cable Pushdown (Standing, elbows tucked, pressing down)
        isTricepsPushdown -> {
            val push = phase * 2.0f
            val elbowL = Vec3(-0.23f, 0.13f, 0.06f)
            val elbowR = Vec3(0.23f, 0.13f, 0.06f)
            val foreLen = 0.27f
            val angleFromUp = 0.55f + push
            val wristL = Vec3(-0.21f, elbowL.y + cos(angleFromUp) * foreLen, elbowL.z + sin(angleFromUp) * foreLen)
            val wristR = Vec3(0.21f, elbowR.y + cos(angleFromUp) * foreLen, elbowR.z + sin(angleFromUp) * foreLen)
            PoseRig3D(
                head = Vec3(0f, 0.59f, 0.02f),
                neck = Vec3(0f, 0.42f, 0f),
                pelvis = Vec3(0f, -0.08f, 0f),
                torsoForward = Vec3(0f, 0f, 1f),
                shoulderL = Vec3(-0.21f, 0.38f, 0f),
                shoulderR = Vec3(0.21f, 0.38f, 0f),
                elbowL = elbowL,
                elbowR = elbowR,
                wristL = wristL,
                wristR = wristR,
                hipL = Vec3(-0.12f, -0.10f, 0f),
                hipR = Vec3(0.12f, -0.10f, 0f),
                kneeL = Vec3(-0.14f, -0.50f, 0.03f),
                kneeR = Vec3(0.14f, -0.50f, 0.03f),
                ankleL = Vec3(-0.14f, -0.92f, 0f),
                ankleR = Vec3(0.14f, -0.92f, 0f),
                barbellEnds = (wristL - Vec3(0.12f, 0f, 0f)) to (wristR + Vec3(0.12f, 0f, 0f))
            )
        }

        // Lat Pulldown / Pull-Up (Overhead Wide-Grip Pull)
        isPulldownOrPullup -> {
            val pull = phase * 0.44f
            val neck = Vec3(0f, 0.40f, 0f)
            val wristY = 0.86f - pull
            val elbowY = 0.62f - pull * 1.05f
            val wristL = Vec3(-0.32f, wristY, 0.06f)
            val wristR = Vec3(0.32f, wristY, 0.06f)
            PoseRig3D(
                head = Vec3(0f, 0.57f, 0.02f),
                neck = neck,
                pelvis = Vec3(0f, -0.10f, 0f),
                torsoForward = Vec3(0f, 0.1f, 0.99f),
                shoulderL = Vec3(-0.21f, 0.37f, 0f),
                shoulderR = Vec3(0.21f, 0.37f, 0f),
                elbowL = Vec3(-0.34f, elbowY, 0.02f),
                elbowR = Vec3(0.34f, elbowY, 0.02f),
                wristL = wristL,
                wristR = wristR,
                hipL = Vec3(-0.12f, -0.12f, 0f),
                hipR = Vec3(0.12f, -0.12f, 0f),
                kneeL = Vec3(-0.15f, -0.52f, 0.04f),
                kneeR = Vec3(0.15f, -0.52f, 0.04f),
                ankleL = Vec3(-0.15f, -0.92f, 0f),
                ankleR = Vec3(0.15f, -0.92f, 0f),
                barbellEnds = Vec3(-0.56f, wristY, 0.06f) to Vec3(0.56f, wristY, 0.06f)
            )
        }

        // Bent-Over Row (Back & Biceps)
        poseType == ExercisePoseType.ROW -> {
            val pull = phase * 0.28f
            val pelvis = Vec3(0f, -0.06f, -0.14f)
            val neck = Vec3(0f, 0.26f, 0.26f)
            val shoulderL = Vec3(-0.21f, 0.24f, 0.25f)
            val shoulderR = Vec3(0.21f, 0.24f, 0.25f)
            val elbowL = Vec3(-0.27f, 0.04f + pull * 0.9f, 0.14f - pull * 0.45f)
            val elbowR = Vec3(0.27f, 0.04f + pull * 0.9f, 0.14f - pull * 0.45f)
            val wristL = Vec3(-0.24f, -0.28f + pull, 0.24f - pull * 0.22f)
            val wristR = Vec3(0.24f, -0.28f + pull, 0.24f - pull * 0.22f)
            PoseRig3D(
                head = Vec3(0f, 0.36f, 0.40f),
                neck = neck,
                pelvis = pelvis,
                torsoForward = Vec3(0f, -0.62f, 0.78f),
                shoulderL = shoulderL,
                shoulderR = shoulderR,
                elbowL = elbowL,
                elbowR = elbowR,
                wristL = wristL,
                wristR = wristR,
                hipL = Vec3(-0.12f, -0.09f, -0.14f),
                hipR = Vec3(0.12f, -0.09f, -0.14f),
                kneeL = Vec3(-0.15f, -0.50f, 0.06f),
                kneeR = Vec3(0.15f, -0.50f, 0.06f),
                ankleL = Vec3(-0.15f, -0.92f, 0f),
                ankleR = Vec3(0.15f, -0.92f, 0f),
                dumbbells = listOf(wristL, wristR)
            )
        }

        // Lunge (Split-Stance Quadriceps & Glutes)
        isLunge -> {
            val drop = phase * 0.28f
            val pelvis = Vec3(0f, -0.10f - drop, 0f)
            val neck = Vec3(0f, 0.40f - drop, 0.03f)
            val shoulderL = Vec3(-0.21f, neck.y - 0.03f, 0.03f)
            val shoulderR = Vec3(0.21f, neck.y - 0.03f, 0.03f)
            val wristL = Vec3(-0.25f, pelvis.y - 0.06f, 0.06f)
            val wristR = Vec3(0.25f, pelvis.y - 0.06f, 0.06f)
            PoseRig3D(
                head = Vec3(0f, neck.y + 0.17f, 0.04f),
                neck = neck,
                pelvis = pelvis,
                torsoForward = Vec3(0f, 0f, 1f),
                shoulderL = shoulderL,
                shoulderR = shoulderR,
                elbowL = lerpVec3(shoulderL, wristL, 0.5f),
                elbowR = lerpVec3(shoulderR, wristR, 0.5f),
                wristL = wristL,
                wristR = wristR,
                hipL = Vec3(-0.12f, pelvis.y, 0f),
                hipR = Vec3(0.12f, pelvis.y, 0f),
                kneeL = Vec3(-0.14f, -0.48f - drop * 0.45f, 0.32f),
                kneeR = Vec3(0.14f, -0.54f - drop * 0.85f, -0.14f),
                ankleL = Vec3(-0.14f, -0.92f, 0.34f),
                ankleR = Vec3(0.14f, -0.92f, -0.44f),
                dumbbells = listOf(wristL, wristR)
            )
        }

        // Barbell Back Squat
        poseType == ExercisePoseType.SQUAT -> {
            val depth = phase * 0.36f
            val hipZ = -depth * 0.45f
            val pelvis = Vec3(0f, -0.08f - depth, hipZ)
            val neck = Vec3(0f, 0.42f - depth * 0.92f, hipZ + depth * 0.35f)
            val shoulderL = Vec3(-0.21f, neck.y - 0.02f, neck.z)
            val shoulderR = Vec3(0.21f, neck.y - 0.02f, neck.z)
            PoseRig3D(
                head = Vec3(0f, neck.y + 0.17f, neck.z + 0.04f),
                neck = neck,
                pelvis = pelvis,
                torsoForward = Vec3(0f, 0.22f, 0.97f),
                shoulderL = shoulderL,
                shoulderR = shoulderR,
                elbowL = Vec3(-0.33f, neck.y - 0.14f, neck.z - 0.04f),
                elbowR = Vec3(0.33f, neck.y - 0.14f, neck.z - 0.04f),
                wristL = Vec3(-0.33f, neck.y + 0.03f, neck.z - 0.06f),
                wristR = Vec3(0.33f, neck.y + 0.03f, neck.z - 0.06f),
                hipL = Vec3(-0.13f, pelvis.y, pelvis.z),
                hipR = Vec3(0.13f, pelvis.y, pelvis.z),
                kneeL = Vec3(-0.20f - depth * 0.12f, -0.50f - depth * 0.28f, 0.12f + depth * 0.38f),
                kneeR = Vec3(0.20f + depth * 0.12f, -0.50f - depth * 0.28f, 0.12f + depth * 0.38f),
                ankleL = Vec3(-0.18f, -0.92f, 0f),
                ankleR = Vec3(0.18f, -0.92f, 0f),
                barbellEnds = Vec3(-0.62f, neck.y + 0.03f, neck.z - 0.06f) to Vec3(0.62f, neck.y + 0.03f, neck.z - 0.06f)
            )
        }

        // Barbell Hip Thrust (Glutes)
        isHipThrust -> {
            val thrust = phase * 0.26f
            val neck = Vec3(0f, -0.34f, -0.30f)
            val pelvis = Vec3(0f, -0.60f + thrust, 0.16f)
            PoseRig3D(
                head = Vec3(0f, -0.22f, -0.45f),
                neck = neck,
                pelvis = pelvis,
                torsoForward = Vec3(0f, 0.92f, 0.38f),
                shoulderL = Vec3(-0.20f, -0.35f, -0.28f),
                shoulderR = Vec3(0.20f, -0.35f, -0.28f),
                elbowL = Vec3(-0.26f, -0.46f + thrust * 0.4f, -0.06f),
                elbowR = Vec3(0.26f, -0.46f + thrust * 0.4f, -0.06f),
                wristL = Vec3(-0.24f, pelvis.y + 0.08f, 0.14f),
                wristR = Vec3(0.24f, pelvis.y + 0.08f, 0.14f),
                hipL = Vec3(-0.12f, pelvis.y, pelvis.z),
                hipR = Vec3(0.12f, pelvis.y, pelvis.z),
                kneeL = Vec3(-0.16f, -0.52f, 0.48f),
                kneeR = Vec3(0.16f, -0.52f, 0.48f),
                ankleL = Vec3(-0.16f, -0.92f, 0.50f),
                ankleR = Vec3(0.16f, -0.92f, 0.50f),
                benchPoints = Vec3(0f, -0.44f, -0.48f) to Vec3(0f, -0.44f, -0.24f),
                barbellEnds = Vec3(-0.54f, pelvis.y + 0.08f, 0.14f) to Vec3(0.54f, pelvis.y + 0.08f, 0.14f)
            )
        }

        // Romanian Deadlift / Hip Hinge (Hamstrings & Glutes)
        poseType == ExercisePoseType.HINGE -> {
            val hinge = phase
            val pelvis = Vec3(0f, -0.08f, -0.18f * hinge)
            val neck = Vec3(0f, 0.42f - 0.36f * hinge, 0.36f * hinge)
            val shoulderL = Vec3(-0.21f, neck.y - 0.02f, neck.z)
            val shoulderR = Vec3(0.21f, neck.y - 0.02f, neck.z)
            val wristL = Vec3(-0.19f, neck.y - 0.44f, neck.z + 0.04f)
            val wristR = Vec3(0.19f, neck.y - 0.44f, neck.z + 0.04f)
            PoseRig3D(
                head = Vec3(0f, neck.y + 0.14f - 0.05f * hinge, neck.z + 0.12f * hinge),
                neck = neck,
                pelvis = pelvis,
                torsoForward = Vec3(0f, -0.55f * hinge, 1f - 0.2f * hinge),
                shoulderL = shoulderL,
                shoulderR = shoulderR,
                elbowL = lerpVec3(shoulderL, wristL, 0.5f),
                elbowR = lerpVec3(shoulderR, wristR, 0.5f),
                wristL = wristL,
                wristR = wristR,
                hipL = Vec3(-0.12f, pelvis.y, pelvis.z),
                hipR = Vec3(0.12f, pelvis.y, pelvis.z),
                kneeL = Vec3(-0.14f, -0.50f, 0.04f),
                kneeR = Vec3(0.14f, -0.50f, 0.04f),
                ankleL = Vec3(-0.14f, -0.92f, 0f),
                ankleR = Vec3(0.14f, -0.92f, 0f),
                barbellEnds = Vec3(-0.54f, wristL.y, wristL.z) to Vec3(0.54f, wristR.y, wristR.z)
            )
        }

        // Biceps / Forearms Curl
        poseType == ExercisePoseType.CURL -> {
            val angle = phase * 2.15f
            val elbowL = Vec3(-0.24f, 0.12f, 0.03f)
            val elbowR = Vec3(0.24f, 0.12f, 0.03f)
            val foreLen = 0.27f
            val wristL = Vec3(-0.24f, elbowL.y - cos(angle) * foreLen, elbowL.z + sin(angle) * foreLen)
            val wristR = Vec3(0.24f, elbowR.y - cos(angle) * foreLen, elbowR.z + sin(angle) * foreLen)
            PoseRig3D(
                head = Vec3(0f, 0.59f, 0.02f),
                neck = Vec3(0f, 0.42f, 0f),
                pelvis = Vec3(0f, -0.08f, 0f),
                torsoForward = Vec3(0f, 0f, 1f),
                shoulderL = Vec3(-0.21f, 0.38f, 0f),
                shoulderR = Vec3(0.21f, 0.38f, 0f),
                elbowL = elbowL,
                elbowR = elbowR,
                wristL = wristL,
                wristR = wristR,
                hipL = Vec3(-0.12f, -0.10f, 0f),
                hipR = Vec3(0.12f, -0.10f, 0f),
                kneeL = Vec3(-0.14f, -0.50f, 0.03f),
                kneeR = Vec3(0.14f, -0.50f, 0.03f),
                ankleL = Vec3(-0.14f, -0.92f, 0f),
                ankleR = Vec3(0.14f, -0.92f, 0f),
                dumbbells = listOf(wristL, wristR)
            )
        }

        // Lateral Shoulder Raise or Calf Raise
        poseType == ExercisePoseType.RAISE -> {
            val isCalf = cat.contains("cal") || exerciseId.contains("calv")
            val liftArm = if (isCalf) 0f else phase * 1.45f
            val heelLift = if (isCalf) phase * 0.10f else 0f
            val elbowL = Vec3(-0.23f - sin(liftArm) * 0.26f, 0.38f - cos(liftArm) * 0.26f + heelLift, 0.05f)
            val elbowR = Vec3(0.23f + sin(liftArm) * 0.26f, 0.38f - cos(liftArm) * 0.26f + heelLift, 0.05f)
            val wristL = Vec3(-0.23f - sin(liftArm) * 0.50f, 0.38f - cos(liftArm) * 0.50f + heelLift, 0.09f)
            val wristR = Vec3(0.23f + sin(liftArm) * 0.50f, 0.38f - cos(liftArm) * 0.50f + heelLift, 0.09f)
            PoseRig3D(
                head = Vec3(0f, 0.59f + heelLift, 0.02f),
                neck = Vec3(0f, 0.42f + heelLift, 0f),
                pelvis = Vec3(0f, -0.08f + heelLift, 0f),
                torsoForward = Vec3(0f, 0f, 1f),
                shoulderL = Vec3(-0.21f, 0.38f + heelLift, 0f),
                shoulderR = Vec3(0.21f, 0.38f + heelLift, 0f),
                elbowL = elbowL,
                elbowR = elbowR,
                wristL = wristL,
                wristR = wristR,
                hipL = Vec3(-0.12f, -0.10f + heelLift, 0f),
                hipR = Vec3(0.12f, -0.10f + heelLift, 0f),
                kneeL = Vec3(-0.14f, -0.50f + heelLift, 0.03f),
                kneeR = Vec3(0.14f, -0.50f + heelLift, 0.03f),
                ankleL = Vec3(-0.14f, -0.92f + heelLift, 0f),
                ankleR = Vec3(0.14f, -0.92f + heelLift, 0f),
                dumbbells = listOf(wristL, wristR)
            )
        }

        // Core / Abs / Obliques Crunch & Twist
        poseType == ExercisePoseType.CORE -> {
            val crunch = phase * 0.24f
            val twist = (phase - 0.5f) * (if (cat.contains("oblique") || exerciseId.contains("twist")) 0.28f else 0f)
            val pelvis = Vec3(0f, -0.78f, 0f)
            val neck = Vec3(twist, -0.45f + crunch, -0.34f + crunch * 0.45f)
            PoseRig3D(
                head = Vec3(twist * 1.15f, -0.30f + crunch, -0.42f + crunch * 0.45f),
                neck = neck,
                pelvis = pelvis,
                torsoForward = Vec3(0f, 0.8f, 0.6f),
                shoulderL = Vec3(-0.21f + twist, neck.y - 0.02f, neck.z),
                shoulderR = Vec3(0.21f + twist, neck.y - 0.02f, neck.z),
                elbowL = Vec3(-0.23f + twist, neck.y - 0.08f, neck.z + 0.14f),
                elbowR = Vec3(0.23f + twist, neck.y - 0.08f, neck.z + 0.14f),
                wristL = Vec3(-0.15f + twist, neck.y - 0.02f, neck.z + 0.27f),
                wristR = Vec3(0.15f + twist, neck.y - 0.02f, neck.z + 0.27f),
                hipL = Vec3(-0.12f, pelvis.y, 0.02f),
                hipR = Vec3(0.12f, pelvis.y, 0.02f),
                kneeL = Vec3(-0.15f, -0.48f + crunch * 0.5f, 0.24f - crunch * 0.2f),
                kneeR = Vec3(0.15f, -0.48f + crunch * 0.5f, 0.24f - crunch * 0.2f),
                ankleL = Vec3(-0.15f, -0.82f + crunch * 0.9f, 0.44f - crunch * 0.3f),
                ankleR = Vec3(0.15f, -0.82f + crunch * 0.9f, 0.44f - crunch * 0.3f)
            )
        }

        // Full Body / Cardio Dynamic Athletic Jack
        else -> {
            val jump = phase * 0.16f
            val spread = phase * 0.20f
            val armUp = phase * 2.5f
            PoseRig3D(
                head = Vec3(0f, 0.59f + jump, 0.02f),
                neck = Vec3(0f, 0.42f + jump, 0f),
                pelvis = Vec3(0f, -0.08f + jump, 0f),
                torsoForward = Vec3(0f, 0f, 1f),
                shoulderL = Vec3(-0.21f, 0.38f + jump, 0f),
                shoulderR = Vec3(0.21f, 0.38f + jump, 0f),
                elbowL = Vec3(-0.23f - sin(armUp) * 0.25f, 0.38f + jump - cos(armUp) * 0.25f, 0.05f),
                elbowR = Vec3(0.23f + sin(armUp) * 0.25f, 0.38f + jump - cos(armUp) * 0.25f, 0.05f),
                wristL = Vec3(-0.23f - sin(armUp) * 0.48f, 0.38f + jump - cos(armUp) * 0.48f, 0.08f),
                wristR = Vec3(0.23f + sin(armUp) * 0.48f, 0.38f + jump - cos(armUp) * 0.48f, 0.08f),
                hipL = Vec3(-0.12f, -0.10f + jump, 0f),
                hipR = Vec3(0.12f, -0.10f + jump, 0f),
                kneeL = Vec3(-0.14f - spread * 0.55f, -0.50f + jump * 0.7f, 0.04f),
                kneeR = Vec3(0.14f + spread * 0.55f, -0.50f + jump * 0.7f, 0.04f),
                ankleL = Vec3(-0.14f - spread, -0.92f + jump * 0.4f, 0f),
                ankleR = Vec3(0.14f + spread, -0.92f + jump * 0.4f, 0f)
            )
        }
    }
}
