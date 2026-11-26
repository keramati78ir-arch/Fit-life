package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FitLifeCatalog
import com.example.localization.LocalAppStrings
import com.example.model.UserProfile
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingAndProfileWizard(
    initialProfile: UserProfile,
    isEditingExisting: Boolean,
    onBack: (() -> Unit)? = null,
    onSaveProfile: (UserProfile) -> Unit
) {
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian
    var step by remember { mutableIntStateOf(0) }

    var fullName by remember(initialProfile) { mutableStateOf(initialProfile.fullName) }
    var ageStr by remember(initialProfile) { mutableStateOf(initialProfile.age.toString()) }
    var birthDate by remember(initialProfile) { mutableStateOf(initialProfile.birthDate) }
    var gender by remember(initialProfile) { mutableStateOf(initialProfile.gender) }
    var heightStr by remember(initialProfile) { mutableStateOf(initialProfile.heightCm.toString()) }
    var currentWeightStr by remember(initialProfile) { mutableStateOf(initialProfile.currentWeightKg.toString()) }
    var targetWeightStr by remember(initialProfile) { mutableStateOf(initialProfile.targetWeightKg.toString()) }

    var waistStr by remember(initialProfile) { mutableStateOf(if (initialProfile.waistCm > 0) initialProfile.waistCm.toString() else "82") }
    var abdomenStr by remember(initialProfile) { mutableStateOf(if (initialProfile.abdomenCm > 0) initialProfile.abdomenCm.toString() else "85") }
    var chestStr by remember(initialProfile) { mutableStateOf(if (initialProfile.chestCm > 0) initialProfile.chestCm.toString() else "98") }
    var hipStr by remember(initialProfile) { mutableStateOf(if (initialProfile.hipCm > 0) initialProfile.hipCm.toString() else "96") }
    var armStr by remember(initialProfile) { mutableStateOf(if (initialProfile.armCm > 0) initialProfile.armCm.toString() else "34") }
    var thighStr by remember(initialProfile) { mutableStateOf(if (initialProfile.thighCm > 0) initialProfile.thighCm.toString() else "55") }

    var activityLevel by remember(initialProfile) { mutableStateOf(initialProfile.activityLevel) }
    var experienceLevel by remember(initialProfile) { mutableStateOf(initialProfile.experienceLevel) }
    var fitnessLevel by remember(initialProfile) { mutableStateOf(initialProfile.fitnessLevel) }
    var trainingDays by remember(initialProfile) { mutableIntStateOf(initialProfile.trainingDaysPerWeek) }
    var workoutDuration by remember(initialProfile) { mutableIntStateOf(initialProfile.workoutDurationMin) }
    var trainingLocation by remember(initialProfile) { mutableStateOf(initialProfile.trainingLocation) }
    var equipment by remember(initialProfile) { mutableStateOf(initialProfile.equipment.toSet()) }

    var medicalConditions by remember(initialProfile) { mutableStateOf(initialProfile.medicalConditions) }
    var injuries by remember(initialProfile) { mutableStateOf(initialProfile.injuries) }
    var physicalLimitations by remember(initialProfile) { mutableStateOf(initialProfile.physicalLimitations) }
    var allergies by remember(initialProfile) { mutableStateOf(initialProfile.allergies) }
    var dietaryRestrictions by remember(initialProfile) { mutableStateOf(initialProfile.dietaryRestrictions) }
    var foodPreferences by remember(initialProfile) { mutableStateOf(initialProfile.foodPreferences) }

    var selectedGoals by remember(initialProfile) { mutableStateOf(initialProfile.goals.toSet()) }

    val stepTitles = listOf(
        strings.stepBasicInfo,
        strings.stepMeasurements,
        strings.stepTraining,
        strings.stepHealthDiet,
        strings.stepGoals
    )

    fun buildProfile(): UserProfile = initialProfile.copy(
        fullName = fullName.ifBlank { "FitLife Athlete" },
        age = ageStr.toIntOrNull()?.coerceIn(12, 110) ?: 28,
        birthDate = birthDate,
        gender = gender,
        heightCm = heightStr.toDoubleOrNull()?.coerceIn(100.0, 240.0) ?: 175.0,
        currentWeightKg = currentWeightStr.toDoubleOrNull()?.coerceIn(30.0, 300.0) ?: 75.0,
        targetWeightKg = targetWeightStr.toDoubleOrNull()?.coerceIn(30.0, 300.0) ?: 70.0,
        waistCm = waistStr.toDoubleOrNull() ?: 0.0,
        abdomenCm = abdomenStr.toDoubleOrNull() ?: 0.0,
        chestCm = chestStr.toDoubleOrNull() ?: 0.0,
        hipCm = hipStr.toDoubleOrNull() ?: 0.0,
        armCm = armStr.toDoubleOrNull() ?: 0.0,
        thighCm = thighStr.toDoubleOrNull() ?: 0.0,
        activityLevel = activityLevel,
        experienceLevel = experienceLevel,
        fitnessLevel = fitnessLevel,
        trainingDaysPerWeek = trainingDays,
        workoutDurationMin = workoutDuration,
        trainingLocation = trainingLocation,
        equipment = equipment.toList(),
        medicalConditions = medicalConditions,
        injuries = injuries,
        physicalLimitations = physicalLimitations,
        allergies = allergies,
        dietaryRestrictions = dietaryRestrictions,
        foodPreferences = foodPreferences,
        goals = selectedGoals.ifEmpty { setOf("fat_loss") }.toList()
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditingExisting) strings.editProfile else strings.onboardingTitle,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("wizard_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                        }
                    }
                },
                actions = {
                    if (!isEditingExisting) {
                        OutlinedButton(
                            onClick = {
                                val demo = FitLifeCatalog.demoAthleteProfile(
                                    initialProfile.userId,
                                    initialProfile.email,
                                    fullName.ifBlank { initialProfile.fullName }
                                )
                                onSaveProfile(demo)
                            },
                            modifier = Modifier.padding(end = 8.dp).testTag("load_demo_profile_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                            Text(strings.demoBadge, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (step + 1) / stepTitles.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                )
                Text(
                    text = "${step + 1}/${stepTitles.size} · ${stepTitles[step]}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                when (step) {
                    0 -> {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text(strings.fullName) },
                            modifier = Modifier.fillMaxWidth().testTag("input_full_name"),
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = ageStr,
                                onValueChange = { ageStr = it.filter { ch -> ch.isDigit() } },
                                label = { Text(strings.age) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("input_age"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = birthDate,
                                onValueChange = { birthDate = it },
                                label = { Text(strings.birthDate) },
                                placeholder = { Text("YYYY-MM-DD") },
                                modifier = Modifier.weight(1.4f),
                                singleLine = true
                            )
                        }
                        Text(strings.gender, style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("male" to strings.male, "female" to strings.female, "other" to strings.other).forEach { (key, label) ->
                                FilterChip(
                                    selected = gender == key,
                                    onClick = { gender = key },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = heightStr,
                                onValueChange = { heightStr = it },
                                label = { Text(strings.heightCm) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = currentWeightStr,
                                onValueChange = { currentWeightStr = it },
                                label = { Text(strings.currentWeightKg) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = targetWeightStr,
                                onValueChange = { targetWeightStr = it },
                                label = { Text(strings.targetWeightKg) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                    }

                    1 -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = waistStr, onValueChange = { waistStr = it }, label = { Text(strings.waistCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = abdomenStr, onValueChange = { abdomenStr = it }, label = { Text(strings.abdomenCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = chestStr, onValueChange = { chestStr = it }, label = { Text(strings.chestCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = hipStr, onValueChange = { hipStr = it }, label = { Text(strings.hipCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = armStr, onValueChange = { armStr = it }, label = { Text(strings.armCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = thighStr, onValueChange = { thighStr = it }, label = { Text(strings.thighCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                        }
                    }

                    2 -> {
                        Text(strings.activityLevel, style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Triple("sedentary", "Sedentary", "کم‌تحرک"),
                                Triple("light", "Light", "سبک"),
                                Triple("moderate", "Moderate", "متوسط"),
                                Triple("active", "Active", "پرتحرک"),
                                Triple("athlete", "Athlete", "ورزشکار")
                            ).forEach { (k, labelEn, labelFa) ->
                                FilterChip(selected = activityLevel == k, onClick = { activityLevel = k }, label = { Text(if (isFa) labelFa else labelEn) })
                            }
                        }
                        Text(strings.fitnessLevel, style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Triple("beginner", "Beginner", "مبتدی"),
                                Triple("intermediate", "Intermediate", "متوسط"),
                                Triple("advanced", "Advanced", "پیشرفته")
                            ).forEach { (k, labelEn, labelFa) ->
                                FilterChip(
                                    selected = fitnessLevel == k,
                                    onClick = {
                                        fitnessLevel = k
                                        experienceLevel = k
                                    },
                                    label = { Text(if (isFa) labelFa else labelEn) }
                                )
                            }
                        }
                        Text("${strings.trainingDaysPerWeek}: $trainingDays", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = trainingDays.toFloat(),
                            onValueChange = { trainingDays = it.roundToInt().coerceIn(1, 7) },
                            valueRange = 1f..7f,
                            steps = 5
                        )
                        Text(
                            text = if (isFa) "${strings.workoutDurationMin}: $workoutDuration دقیقه" else "${strings.workoutDurationMin}: $workoutDuration min",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = workoutDuration.toFloat(),
                            onValueChange = { workoutDuration = (it / 5f).roundToInt() * 5 },
                            valueRange = 15f..120f
                        )
                        Text(strings.trainingLocation, style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("gym" to strings.gym, "home" to strings.home, "outdoors" to strings.outdoors).forEach { (k, l) ->
                                FilterChip(selected = trainingLocation == k, onClick = { trainingLocation = k }, label = { Text(l) })
                            }
                        }
                        Text(strings.availableEquipment, style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "Dumbbells" to "دمبل",
                                "Barbell" to "هالتر",
                                "Resistance Bands" to "کش ورزشی",
                                "Kettlebell" to "کتل‌بل",
                                "Pull-Up Bar" to "بارفیکس",
                                "Treadmill" to "تردمیل",
                                "Bench" to "نیمکت",
                                "Bodyweight Only" to "وزن بدن (بدون وسیله)"
                            ).forEach { (itemEn, itemFa) ->
                                FilterChip(
                                    selected = itemEn in equipment,
                                    onClick = {
                                        equipment = if (itemEn in equipment) equipment - itemEn else equipment + itemEn
                                    },
                                    label = { Text(if (isFa) itemFa else itemEn) }
                                )
                            }
                        }
                    }

                    3 -> {
                        OutlinedTextField(value = medicalConditions, onValueChange = { medicalConditions = it }, label = { Text(strings.medicalConditions) }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = injuries, onValueChange = { injuries = it }, label = { Text(strings.previousInjuries) }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = physicalLimitations, onValueChange = { physicalLimitations = it }, label = { Text(strings.physicalLimitations) }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text(strings.foodAllergies) }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = dietaryRestrictions, onValueChange = { dietaryRestrictions = it }, label = { Text(strings.dietaryRestrictions) }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = foodPreferences, onValueChange = { foodPreferences = it }, label = { Text(strings.foodPreferences) }, modifier = Modifier.fillMaxWidth())
                    }

                    4 -> {
                        Text(strings.fitnessGoals, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FitLifeCatalog.allGoalOptions.forEach { (id, labels) ->
                                FilterChip(
                                    selected = id in selectedGoals,
                                    onClick = {
                                        selectedGoals = if (id in selectedGoals) selectedGoals - id else selectedGoals + id
                                    },
                                    leadingIcon = if (id in selectedGoals) {
                                        { Icon(Icons.Default.Check, contentDescription = null) }
                                    } else null,
                                    label = { Text(if (isFa) labels.second else labels.first) }
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                color = MaterialTheme.colorScheme.background
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step-- },
                            modifier = Modifier.weight(1f).height(52.dp).testTag("wizard_prev_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.back)
                        }
                    }
                    Button(
                        onClick = {
                            if (step < stepTitles.lastIndex) {
                                step++
                            } else {
                                onSaveProfile(buildProfile())
                            }
                        },
                        modifier = Modifier.weight(1.4f).height(52.dp).testTag("wizard_next_save_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            if (step < stepTitles.lastIndex) strings.next else strings.saveAndContinue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
