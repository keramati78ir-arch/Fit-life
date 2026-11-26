package com.example.ui.screens

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.device.HardwareStepSensorManager
import com.example.device.HealthConnectBridge
import com.example.domain.SmartBodyMetrics
import com.example.localization.LocalAppStrings
import com.example.model.MeasurementLog
import com.example.model.UserProfile
import com.example.model.WorkoutLog
import com.example.ui.components.InteractiveWeightTrendChart
import com.example.ui.theme.AmberFlame
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProgressHubScreen(
    profile: UserProfile,
    metrics: SmartBodyMetrics,
    measurements: List<MeasurementLog>,
    workoutLogs: List<WorkoutLog>,
    onLogMeasurement: (MeasurementLog) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian
    val context = LocalContext.current

    var showLogSheet by remember { mutableStateOf(false) }
    var pickedPhotoUri by remember { mutableStateOf("") }

    // Hardware Step Sensor integration
    val stepManager = remember(context) { HardwareStepSensorManager(context) }
    var sessionSteps by remember { mutableIntStateOf(0) }
    var hasActivityPerm by remember { mutableStateOf(stepManager.hasActivityPermission()) }
    val hasHardwareStepSensor = remember { stepManager.hasStepSensor() }

    val activityPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasActivityPerm = granted
        if (!granted) {
            onShowMessage(
                if (isFa) "دسترسی حسگر فعالیت رد شد؛ شمارش قدم غیرفعال است."
                else "Activity permission denied; live step sensor disabled."
            )
        }
    }

    DisposableEffect(hasActivityPerm, hasHardwareStepSensor) {
        if (hasActivityPerm && hasHardwareStepSensor) {
            stepManager.startListening { steps -> sessionSteps = steps }
        }
        onDispose {
            stepManager.stopListening()
        }
    }

    // Android Zero-Permission Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedPhotoUri = uri.toString()
            if (!showLogSheet) {
                onLogMeasurement(
                    MeasurementLog(
                        weightKg = profile.currentWeightKg,
                        heightCm = profile.heightCm,
                        waistCm = profile.waistCm,
                        abdomenCm = profile.abdomenCm,
                        chestCm = profile.chestCm,
                        armCm = profile.armCm,
                        thighCm = profile.thighCm,
                        hipCm = profile.hipCm,
                        notes = if (isFa) "عکس پیشرفت" else "Progress photo",
                        photoUri = uri.toString()
                    )
                )
            }
        }
    }

    val chronological = remember(measurements) {
        measurements.sortedBy { it.recordedAtMs }
    }
    val dateFormatter = remember { SimpleDateFormat("MMM d", Locale.US) }
    val weightValues = remember(chronological, profile.currentWeightKg) {
        if (chronological.isEmpty()) listOf(profile.currentWeightKg)
        else chronological.map { it.weightKg }
    }
    val weightLabels = remember(chronological) {
        if (chronological.isEmpty()) listOf("Today")
        else chronological.map { dateFormatter.format(Date(it.recordedAtMs)) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Action Row: Log Measurements + Pick Private Photo
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showLogSheet = true },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("open_log_measurement_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.logMeasurements, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("pick_progress_photo_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.pickProgressPhoto, maxLines = 1)
                }
            }
        }

        // 2. Smart Body Calculations Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.smartCalculations, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CalcTile(strings.bmi, "${metrics.bmi}", if (isFa) metrics.bmiCategoryFa else metrics.bmiCategoryEn, Modifier.weight(1f))
                        CalcTile(strings.bmr, "${metrics.bmr}", if (isFa) "کالری/روز" else "kcal/day", Modifier.weight(1f))
                        CalcTile(strings.tdee, "${metrics.tdee}", if (isFa) "کالری/روز" else "kcal/day", Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CalcTile(
                            strings.bodyFatEst,
                            metrics.estimatedBodyFatPct?.let { "$it%" } ?: "--",
                            if (isFa) "فرمول علمی" else "U.S. Navy",
                            Modifier.weight(1f)
                        )
                        CalcTile(
                            strings.dailyCalories,
                            "${metrics.dailyCalorieTarget}",
                            "P${metrics.proteinGrams} C${metrics.carbsGrams} F${metrics.fatGrams}",
                            Modifier.weight(1f)
                        )
                        CalcTile(
                            strings.targetTimeline,
                            if (metrics.weeksToTarget == 0) (if (isFa) "رسیده‌اید" else "Reached")
                            else (if (isFa) "~${metrics.weeksToTarget} هفته" else "~${metrics.weeksToTarget}w"),
                            "→ ${metrics.estimatedTargetWeightKg} kg",
                            Modifier.weight(1f)
                        )
                    }
                    val note = if (isFa) metrics.safetyNoteFa else metrics.safetyNoteEn
                    if (note != null) {
                        Text(note, style = MaterialTheme.typography.bodySmall, color = AmberFlame)
                    }
                }
            }
        }

        // 3. Interactive Weight Trend Chart
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isFa) "روند تغییرات وزن (نقاط قابل لمس)" else "Weight Progression Trend (Tap Points)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    InteractiveWeightTrendChart(
                        values = weightValues,
                        labels = weightLabels,
                        unitSuffix = "kg"
                    )
                }
            }
        }

        // 4. Body Measurements Summary
        item {
            val latest = measurements.firstOrNull()
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.stepMeasurements, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MeasureBadge(strings.waistCm, latest?.waistCm ?: profile.waistCm)
                        MeasureBadge(strings.abdomenCm, latest?.abdomenCm ?: profile.abdomenCm)
                        MeasureBadge(strings.chestCm, latest?.chestCm ?: profile.chestCm)
                        MeasureBadge(strings.hipCm, latest?.hipCm ?: profile.hipCm)
                        MeasureBadge(strings.armCm, latest?.armCm ?: profile.armCm)
                        MeasureBadge(strings.thighCm, latest?.thighCm ?: profile.thighCm)
                    }
                }
            }
        }

        // 5. Before & After Private Photo Comparison
        item {
            val photoLogs = chronological.filter { it.photoUri.isNotBlank() }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.beforeAfterCompare, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(strings.privacyPhotoNotice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    if (photoLogs.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isFa) "برای مقایسه قبل و بعد، از دکمه «افزودن تصویر خصوصی» عکس اول و فعلی خود را انتخاب کنید."
                                else "Add baseline and current photos using the private Photo Picker above to compare side-by-side.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        val before = photoLogs.first()
                        val after = photoLogs.last()
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PhotoSlot(
                                title = if (isFa) "قبل (${before.weightKg} kg)" else "Before (${before.weightKg} kg)",
                                uri = before.photoUri,
                                modifier = Modifier.weight(1f)
                            )
                            PhotoSlot(
                                title = if (isFa) "بعد (${after.weightKg} kg)" else "Current (${after.weightKg} kg)",
                                uri = after.photoUri,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 6. Weekly & Monthly Training Reports + Workout Calendar
        item {
            val nowMs = System.currentTimeMillis()
            val sevenDaysMs = 7L * 24 * 60 * 60 * 1000
            val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000
            val weeklyWorkouts = workoutLogs.filter { nowMs - it.completedAtMs <= sevenDaysMs }
            val monthlyWorkouts = workoutLogs.filter { nowMs - it.completedAtMs <= thirtyDaysMs }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.calendar, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CalcTile(
                            if (isFa) "گزارش هفتگی" else "7-Day Report",
                            "${weeklyWorkouts.size}",
                            "${weeklyWorkouts.sumOf { it.caloriesBurned }} kcal",
                            Modifier.weight(1f)
                        )
                        CalcTile(
                            if (isFa) "گزارش ماهانه" else "30-Day Report",
                            "${monthlyWorkouts.size}",
                            "${monthlyWorkouts.sumOf { it.durationMinutes }} min",
                            Modifier.weight(1f)
                        )
                    }

                    // 14-day recent activity dot strip
                    val dayKeyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val activeDays = workoutLogs.map { dayKeyFmt.format(Date(it.completedAtMs)) }.toSet()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (offset in 13 downTo 0) {
                            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
                            val key = dayKeyFmt.format(cal.time)
                            val trained = key in activeDays
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (trained) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cal.get(Calendar.DAY_OF_MONTH).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (trained) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Achievements, Badges & Streaks
        item {
            val badges = listOf(
                Triple("First Sweat", "اولین تمرین", workoutLogs.isNotEmpty()),
                Triple("3-Day Streak", "استمرار ۳ روزه", profile.currentStreak >= 3),
                Triple("500 XP Club", "باشگاه ۵۰۰ امتیاز", profile.xpPoints >= 500),
                Triple("Body Tracker", "ثبت اندازه‌گیری", measurements.size >= 2),
                Triple("Volume Builder", "۱۰ جلسه تمرینی", workoutLogs.size >= 10)
            )
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AmberFlame)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${strings.achievements} · ${profile.xpPoints} XP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        badges.forEach { (en, fa, unlocked) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (unlocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = (if (unlocked) "★ " else "☆ ") + (if (isFa) fa else en),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. Wearables, Health Connect & Hardware Step Counter
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DirectionsWalk, contentDescription = null, tint = CyanPulse)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.healthConnectSensors, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.stepsToday, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = when {
                                    !hasHardwareStepSensor -> if (isFa) "حسگر سخت‌افزاری قدم در این دستگاه موجود نیست" else "No hardware step sensor on device"
                                    !hasActivityPerm -> if (isFa) "نیازمند دسترسی فعالیت" else "Permission required"
                                    else -> if (isFa) "$sessionSteps قدم (زنده)" else "$sessionSteps steps (live)"
                                },
                                style = if (isFa) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = CyanPulse
                            )
                        }
                        if (hasHardwareStepSensor && !hasActivityPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            FilledTonalButton(
                                onClick = { activityPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) },
                                modifier = Modifier.testTag("grant_step_sensor_button")
                            ) {
                                Text(if (isFa) "فعال‌سازی حسگر" else "Enable Sensor")
                            }
                        }
                    }

                    val hcAvailable = remember { HealthConnectBridge.isHealthConnectAvailable(context) }
                    OutlinedButton(
                        onClick = {
                            val opened = HealthConnectBridge.openHealthConnectSettings(context)
                            if (!opened) {
                                onShowMessage(
                                    if (isFa) "برنامه Health Connect روی این دستگاه نصب نیست."
                                    else "Health Connect app is not installed on this device."
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("open_health_connect_button")
                    ) {
                        Icon(Icons.Default.HealthAndSafety, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (hcAvailable) strings.connectHealthConnect
                            else if (isFa) "${strings.connectHealthConnect} (نصب‌نشده)"
                            else "${strings.connectHealthConnect} (Unavailable)"
                        )
                    }
                }
            }
        }
    }

    // Log Measurements Bottom Sheet
    if (showLogSheet) {
        var weight by remember { mutableStateOf(profile.currentWeightKg.toString()) }
        var waist by remember { mutableStateOf(profile.waistCm.toString()) }
        var abdomen by remember { mutableStateOf(profile.abdomenCm.toString()) }
        var chest by remember { mutableStateOf(profile.chestCm.toString()) }
        var hip by remember { mutableStateOf(profile.hipCm.toString()) }
        var arm by remember { mutableStateOf(profile.armCm.toString()) }
        var thigh by remember { mutableStateOf(profile.thighCm.toString()) }
        var notes by remember { mutableStateOf("") }

        ModalBottomSheet(onDismissRequest = { showLogSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.logMeasurements, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureInput(strings.currentWeightKg, weight, { weight = it }, Modifier.weight(1f))
                    MeasureInput(strings.waistCm, waist, { waist = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureInput(strings.abdomenCm, abdomen, { abdomen = it }, Modifier.weight(1f))
                    MeasureInput(strings.chestCm, chest, { chest = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureInput(strings.hipCm, hip, { hip = it }, Modifier.weight(1f))
                    MeasureInput(strings.armCm, arm, { arm = it }, Modifier.weight(1f))
                }
                MeasureInput(strings.thighCm, thigh, { thigh = it }, Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isFa) "یادداشت (اختیاری)" else "Notes (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (pickedPhotoUri.isNotBlank()) "✓ ${strings.pickProgressPhoto}"
                        else strings.pickProgressPhoto
                    )
                }
                Button(
                    onClick = {
                        onLogMeasurement(
                            MeasurementLog(
                                weightKg = weight.toDoubleOrNull() ?: profile.currentWeightKg,
                                heightCm = profile.heightCm,
                                waistCm = waist.toDoubleOrNull() ?: profile.waistCm,
                                abdomenCm = abdomen.toDoubleOrNull() ?: profile.abdomenCm,
                                chestCm = chest.toDoubleOrNull() ?: profile.chestCm,
                                hipCm = hip.toDoubleOrNull() ?: profile.hipCm,
                                armCm = arm.toDoubleOrNull() ?: profile.armCm,
                                thighCm = thigh.toDoubleOrNull() ?: profile.thighCm,
                                notes = notes,
                                photoUri = pickedPhotoUri
                            )
                        )
                        pickedPhotoUri = ""
                        showLogSheet = false
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_measurement_button")
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun CalcTile(label: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun MeasureBadge(label: String, value: Double) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp)) {
        Text(
            text = "$label: ${if (value > 0) "$value" else "--"}",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun PhotoSlot(title: String, uri: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AsyncImage(
            model = uri,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(14.dp))
        )
        Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MeasureInput(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier
    )
}
