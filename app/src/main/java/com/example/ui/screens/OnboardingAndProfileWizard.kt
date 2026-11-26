package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
    isSaving: Boolean = false,
    statusMessage: String? = null,
    onClearStatus: () -> Unit = {},
    onToggleLanguage: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    onSaveProfile: (UserProfile) -> Unit
) {
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian
    var step by remember { mutableIntStateOf(0) }
    var validationError by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        if (!statusMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusMessage)
            onClearStatus()
        }
    }

    BackHandler(enabled = step > 0) {
        validationError = null
        step--
    }

    // Key form state to userId & edit mode so intermediate emissions don't discard unsaved typing
    var fullName by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.fullName) }
    var ageStr by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.age.toString()) }
    var birthDate by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.birthDate) }
    var gender by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.gender) }
    var heightStr by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.heightCm.toString()) }
    var currentWeightStr by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.currentWeightKg.toString()) }
    var targetWeightStr by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.targetWeightKg.toString()) }

    var waistStr by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(if (initialProfile.waistCm > 0) initialProfile.waistCm.toString() else "82") }
    var abdomenStr by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(if (initialProfile.abdomenCm > 0) initialProfile.abdomenCm.toString() else "85") }
    var chestStr by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(if (initialProfile.chestCm > 0) initialProfile.chestCm.toString() else "98") }
    var hipStr by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(if (initialProfile.hipCm > 0) initialProfile.hipCm.toString() else "96") }
    var armStr by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(if (initialProfile.armCm > 0) initialProfile.armCm.toString() else "34") }
    var thighStr by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(if (initialProfile.thighCm > 0) initialProfile.thighCm.toString() else "55") }

    var activityLevel by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.activityLevel) }
    var experienceLevel by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.experienceLevel) }
    var fitnessLevel by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.fitnessLevel) }
    var trainingDays by remember(initialProfile.userId, isEditingExisting) { mutableIntStateOf(initialProfile.trainingDaysPerWeek) }
    var workoutDuration by remember(initialProfile.userId, isEditingExisting) { mutableIntStateOf(initialProfile.workoutDurationMin) }
    var trainingLocation by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.trainingLocation) }
    var equipment by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.equipment.toSet()) }

    var medicalConditions by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.medicalConditions) }
    var injuries by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.injuries) }
    var physicalLimitations by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.physicalLimitations) }
    var allergies by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.allergies) }
    var dietaryRestrictions by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.dietaryRestrictions) }
    var foodPreferences by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.foodPreferences) }

    var selectedGoals by remember(initialProfile.userId, isEditingExisting) { mutableStateOf(initialProfile.goals.toSet()) }

    val stepTitles = listOf(
        strings.stepBasicInfo,
        strings.stepMeasurements,
        strings.stepTraining,
        strings.stepHealthDiet,
        strings.stepGoals
    )

    fun validateCurrentStep(): Boolean {
        if (step == 0) {
            val ageVal = ageStr.toIntOrNull()
            val heightVal = heightStr.toDoubleOrNull()
            val weightVal = currentWeightStr.toDoubleOrNull()
            val targetVal = targetWeightStr.toDoubleOrNull()
            validationError = when {
                fullName.isBlank() -> if (isFa) "لطفاً نام و نام خانوادگی را وارد کنید." else "Please enter your full name."
                ageVal == null || ageVal !in 12..110 -> if (isFa) "سن باید بین ۱۲ تا ۱۱۰ سال باشد." else "Age must be between 12 and 110."
                heightVal == null || heightVal !in 100.0..240.0 -> if (isFa) "قد باید بین ۱۰۰ تا ۲۴۰ سانتی‌متر باشد." else "Height must be between 100 and 240 cm."
                weightVal == null || weightVal !in 30.0..300.0 -> if (isFa) "وزن فعلی باید بین ۳۰ تا ۳۰۰ کیلوگرم باشد." else "Current weight must be between 30 and 300 kg."
                targetVal == null || targetVal !in 30.0..300.0 -> if (isFa) "وزن هدف باید بین ۳۰ تا ۳۰۰ کیلوگرم باشد." else "Target weight must be between 30 and 300 kg."
                else -> null
            }
            return validationError == null
        }
        if (step == 4 && selectedGoals.isEmpty()) {
            validationError = if (isFa) "حداقل یک هدف ورزشی را انتخاب کنید." else "Please select at least one fitness goal."
            return false
        }
        validationError = null
        return true
    }

    fun buildProfile(): UserProfile = initialProfile.copy(
        fullName = fullName.trim().ifBlank { "FitLife Athlete" },
        age = ageStr.toIntOrNull()?.coerceIn(12, 110) ?: 28,
        birthDate = birthDate.trim(),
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
        medicalConditions = medicalConditions.trim(),
        injuries = injuries.trim(),
        physicalLimitations = physicalLimitations.trim(),
        allergies = allergies.trim(),
        dietaryRestrictions = dietaryRestrictions.trim(),
        foodPreferences = foodPreferences.trim(),
        goals = selectedGoals.ifEmpty { setOf("fat_loss") }.toList()
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                    if (onToggleLanguage != null) {
                        IconButton(
                            onClick = onToggleLanguage,
                            modifier = Modifier.testTag("wizard_language_button")
                        ) {
                            Icon(Icons.Default.Language, contentDescription = strings.switchLanguage)
                        }
                    }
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
                            enabled = !isSaving,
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

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(stepTitles) { idx, title ->
                        FilterChip(
                            selected = step == idx,
                            onClick = {
                                if (idx <= step || validateCurrentStep()) {
                                    validationError = null
                                    step = idx
                                }
                            },
                            label = { Text("${idx + 1}. $title") },
                            modifier = Modifier.testTag("wizard_step_chip_$idx")
                        )
                    }
                }

                validationError?.let { err ->
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                when (step) {
                    0 -> {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; validationError = null },
                            label = { Text(strings.fullName) },
                            modifier = Modifier.fillMaxWidth().testTag("input_full_name"),
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = ageStr,
                                onValueChange = { ageStr = it.filter { ch -> ch.isDigit() }; validationError = null },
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
                                modifier = Modifier.weight(1.4f).testTag("input_birth_date"),
                                singleLine = true
                            )
                        }
                        Text(strings.gender, style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("male" to strings.male, "female" to strings.female, "other" to strings.other).forEach { (key, label) ->
                                FilterChip(
                                    selected = gender == key,
                                    onClick = { gender = key },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("gender_chip_$key")
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = heightStr,
                                onValueChange = { heightStr = it; validationError = null },
                                label = { Text(strings.heightCm) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("input_height_cm"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = currentWeightStr,
                                onValueChange = { currentWeightStr = it; validationError = null },
                                label = { Text(strings.currentWeightKg) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("input_current_weight"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = targetWeightStr,
                                onValueChange = { targetWeightStr = it; validationError = null },
                                label = { Text(strings.targetWeightKg) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("input_target_weight"),
                                singleLine = true
                            )
                        }
                    }

                    1 -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = waistStr, onValueChange = { waistStr = it }, label = { Text(strings.waistCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f).testTag("input_waist_cm"), singleLine = true)
                            OutlinedTextField(value = abdomenStr, onValueChange = { abdomenStr = it }, label = { Text(strings.abdomenCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f).testTag("input_abdomen_cm"), singleLine = true)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = chestStr, onValueChange = { chestStr = it }, label = { Text(strings.chestCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f).testTag("input_chest_cm"), singleLine = true)
                            OutlinedTextField(value = hipStr, onValueChange = { hipStr = it }, label = { Text(strings.hipCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f).testTag("input_hip_cm"), singleLine = true)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = armStr, onValueChange = { armStr = it }, label = { Text(strings.armCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f).testTag("input_arm_cm"), singleLine = true)
                            OutlinedTextField(value = thighStr, onValueChange = { thighStr = it }, label = { Text(strings.thighCm) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f).testTag("input_thigh_cm"), singleLine = true)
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
                        OutlinedTextField(value = medicalConditions, onValueChange = { medicalConditions = it }, label = { Text(strings.medicalConditions) }, modifier = Modifier.fillMaxWidth().testTag("input_medical_conditions"))
                        OutlinedTextField(value = injuries, onValueChange = { injuries = it }, label = { Text(strings.previousInjuries) }, modifier = Modifier.fillMaxWidth().testTag("input_injuries"))
                        OutlinedTextField(value = physicalLimitations, onValueChange = { physicalLimitations = it }, label = { Text(strings.physicalLimitations) }, modifier = Modifier.fillMaxWidth().testTag("input_limitations"))
                        OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text(strings.foodAllergies) }, modifier = Modifier.fillMaxWidth().testTag("input_allergies"))
                        OutlinedTextField(value = dietaryRestrictions, onValueChange = { dietaryRestrictions = it }, label = { Text(strings.dietaryRestrictions) }, modifier = Modifier.fillMaxWidth().testTag("input_diet_restrictions"))
                        OutlinedTextField(value = foodPreferences, onValueChange = { foodPreferences = it }, label = { Text(strings.foodPreferences) }, modifier = Modifier.fillMaxWidth().testTag("input_food_preferences"))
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
                                        validationError = null
                                        selectedGoals = if (id in selectedGoals) selectedGoals - id else selectedGoals + id
                                    },
                                    leadingIcon = if (id in selectedGoals) {
                                        { Icon(Icons.Default.Check, contentDescription = null) }
                                    } else null,
                                    label = { Text(if (isFa) labels.second else labels.first) },
                                    modifier = Modifier.testTag("goal_chip_$id")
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
                            onClick = { validationError = null; step-- },
                            enabled = !isSaving,
                            modifier = Modifier.weight(1f).height(52.dp).testTag("wizard_prev_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.back)
                        }
                    }
                    Button(
                        onClick = {
                            if (!validateCurrentStep()) return@Button
                            if (step < stepTitles.lastIndex) {
                                step++
                            } else {
                                onSaveProfile(buildProfile())
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier.weight(1.4f).height(52.dp).testTag("wizard_next_save_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isSaving && step == stepTitles.lastIndex) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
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
