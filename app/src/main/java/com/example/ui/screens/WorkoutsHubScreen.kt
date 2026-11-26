package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FitLifeCatalog
import com.example.domain.BodyMetricsCalculator
import com.example.localization.LocalAppStrings
import com.example.model.CatalogExercise
import com.example.model.ExerciseItem
import com.example.model.PlanDay
import com.example.model.PlanExercise
import com.example.model.UserProfile
import com.example.model.WeeklyPlan
import com.example.ui.components.ExercisePoseAnimationCard
import com.example.ui.components.InteractiveMuscleMapCanvas
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.ActiveWorkoutState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkoutsHubScreen(
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    profile: UserProfile,
    weeklyPlan: WeeklyPlan,
    aiWeeklyLoading: Boolean,
    catalogExercises: List<CatalogExercise>,
    voiceCoachEnabled: Boolean,
    onToggleVoiceCoach: (Boolean) -> Unit,
    onGenerateAiPlan: () -> Unit,
    onSwapExercise: (Int, Int, String) -> Unit,
    onStartDayWorkout: (PlanDay) -> Unit,
    onStartCustomWorkout: (String, String, List<PlanExercise>, Int) -> Unit,
    onLogCardio: (String, Int, Int) -> Unit,
    onSpeakText: (String) -> Unit,
    onOpenAiCoach: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian
    val tabs = listOf(
        strings.weeklyPlanner,
        strings.bodybuilding,
        strings.muscleMap,
        strings.fatBurning,
        strings.cardio,
        strings.warmUpCoolDown
    )

    var selectedExercise by remember { mutableStateOf<ExerciseItem?>(null) }
    var swapTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) } // dayIndex, exPosition

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab.coerceIn(0, tabs.lastIndex),
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedSubTab == idx,
                    onClick = { onSelectSubTab(idx) },
                    text = { Text(label) },
                    modifier = Modifier.testTag("workouts_tab_$idx")
                )
            }
        }

        when (selectedSubTab) {
            // 0: Weekly AI Workout Planner
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(weeklyPlan.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                        Text(weeklyPlan.goalSummary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Button(
                                        onClick = onGenerateAiPlan,
                                        enabled = !aiWeeklyLoading,
                                        modifier = Modifier.testTag("generate_ai_weekly_plan_button")
                                    ) {
                                        if (aiWeeklyLoading) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                        } else {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(strings.generateAiPlan)
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(strings.voiceCoach, style = MaterialTheme.typography.bodyLarge)
                                    }
                                    Switch(checked = voiceCoachEnabled, onCheckedChange = onToggleVoiceCoach)
                                }
                                OutlinedButton(
                                    onClick = onOpenAiCoach,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("workouts_ask_ai_coach_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.askCoachAboutRoutine, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    items(weeklyPlan.days.sortedBy { it.dayIndex }) { day ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isFa) day.dayNameFa else day.dayNameEn,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (isFa) day.focusFa else day.focusEn,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${day.durationMinutes} min · ~${day.estimatedCalories} kcal",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(onClick = { onStartDayWorkout(day) }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.startWorkout)
                                    }
                                }

                                day.exercises.forEachIndexed { exIdx, ex ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(if (isFa) ex.nameFa else ex.nameEn, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                                Text("${ex.sets} × ${ex.reps} · Rest ${ex.restSeconds}s", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            TextButton(onClick = { swapTarget = day.dayIndex to exIdx }) {
                                                Icon(Icons.Default.SwapHoriz, contentDescription = strings.swapExercise, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(strings.swapExercise)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 1: Bodybuilding 13-Category Exercise Library
            1 -> {
                var selectedCategory by remember { mutableStateOf("All") }
                val allExercises = remember(catalogExercises) {
                    val customMapped = catalogExercises.map {
                        ExerciseItem(
                            id = it.id,
                            nameEn = it.nameEn,
                            nameFa = it.nameFa,
                            category = it.muscleGroup,
                            primaryMusclesEn = it.muscleGroup,
                            primaryMusclesFa = it.muscleGroup,
                            secondaryMusclesEn = "Stabilizers",
                            secondaryMusclesFa = "عضلات کمکی",
                            stepsEn = listOf(it.instructionsEn),
                            stepsFa = listOf(it.instructionsFa),
                            techniqueEn = it.instructionsEn,
                            techniqueFa = it.instructionsFa,
                            mistakesEn = listOf("Avoid rushing tempo"),
                            mistakesFa = listOf("از اجرای عجولانه پرهیز کنید"),
                            safetyEn = "Control eccentric phase safely.",
                            safetyFa = "فاز پایین آوردن وزنه را با کنترل اجرا کنید.",
                            sets = it.sets,
                            reps = it.reps,
                            restSeconds = it.restSeconds,
                            difficulty = it.difficulty,
                            alternativeIds = emptyList(),
                            poseType = com.example.model.ExercisePoseType.PRESS,
                            imageRes = R.drawable.img_workout_strength
                        )
                    }
                    FitLifeCatalog.exercises + customMapped
                }
                val filtered = if (selectedCategory == "All") allExercises else allExercises.filter { it.category.equals(selectedCategory, ignoreCase = true) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == "All",
                                    onClick = { selectedCategory = "All" },
                                    label = { Text(if (isFa) "همه" else "All") }
                                )
                            }
                            items(FitLifeCatalog.muscleCategories) { (en, fa) ->
                                FilterChip(
                                    selected = selectedCategory == en,
                                    onClick = { selectedCategory = en },
                                    label = { Text(if (isFa) fa else en) }
                                )
                            }
                        }
                    }

                    items(filtered, key = { it.id }) { ex ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selectedExercise = ex },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = ex.imageRes),
                                    contentDescription = ex.nameEn,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isFa) ex.nameFa else ex.nameEn,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "3D",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        "${ex.category} · ${ex.difficulty} · ${ex.sets}×${ex.reps}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        if (isFa) ex.primaryMusclesFa else ex.primaryMusclesEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2: Interactive Human Body Muscle Map
            2 -> {
                var isFront by remember { mutableStateOf(true) }
                var selectedMuscleId by remember { mutableStateOf("chest") }
                val muscleInfo = FitLifeCatalog.muscleRegions.find { it.id == selectedMuscleId }
                    ?: FitLifeCatalog.muscleRegions.first()
                val relatedExercises = FitLifeCatalog.exercises.filter {
                    it.category.equals(selectedMuscleId, ignoreCase = true)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = isFront,
                            onClick = {
                                isFront = true
                                selectedMuscleId = "chest"
                            },
                            label = { Text(strings.frontView) }
                        )
                        FilterChip(
                            selected = !isFront,
                            onClick = {
                                isFront = false
                                selectedMuscleId = "back"
                            },
                            label = { Text(strings.backView) }
                        )
                    }

                    InteractiveMuscleMapCanvas(
                        isFront = isFront,
                        selectedMuscleId = selectedMuscleId,
                        onSelectMuscle = { selectedMuscleId = it }
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (isFa) muscleInfo.nameFa else muscleInfo.nameEn,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(if (isFa) muscleInfo.roleFa else muscleInfo.roleEn, style = MaterialTheme.typography.bodyLarge)
                            Text("${strings.recommendedFrequency}: ${if (isFa) muscleInfo.frequencyFa else muscleInfo.frequencyEn}", style = MaterialTheme.typography.labelLarge)
                            Text("${strings.recoveryGuidance}: ${if (isFa) muscleInfo.recoveryFa else muscleInfo.recoveryEn}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Beginner: ${muscleInfo.beginnerFocusEn}", style = MaterialTheme.typography.bodyMedium)
                            Text("Intermediate: ${muscleInfo.intermediateFocusEn}", style = MaterialTheme.typography.bodyMedium)
                            Text("Advanced: ${muscleInfo.advancedFocusEn}", style = MaterialTheme.typography.bodyMedium)

                            if (relatedExercises.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                relatedExercises.forEach { ex ->
                                    OutlinedButton(
                                        onClick = { selectedExercise = ex },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (isFa) ex.nameFa else ex.nameEn)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3: Fat-Burning Programs
            3 -> {
                var selectedLevel by remember { mutableStateOf("All") }
                val list = if (selectedLevel == "All") FitLifeCatalog.fatBurningPrograms
                else FitLifeCatalog.fatBurningPrograms.filter { it.level.equals(selectedLevel, ignoreCase = true) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Triple("All", "All", "همه"),
                                Triple("Beginner", "Beginner", "مبتدی"),
                                Triple("Intermediate", "Intermediate", "متوسط"),
                                Triple("Advanced", "Advanced", "پیشرفته")
                            ).forEach { (key, en, fa) ->
                                FilterChip(
                                    selected = selectedLevel == key,
                                    onClick = { selectedLevel = key },
                                    label = { Text(if (isFa) fa else en) }
                                )
                            }
                        }
                    }
                    items(list, key = { it.id }) { prog ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_workout_cardio),
                                    contentDescription = prog.titleEn,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(68.dp).clip(RoundedCornerShape(12.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (isFa) prog.categoryFa else prog.categoryEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(if (isFa) prog.titleFa else prog.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${prog.level} · ${prog.durationMin} min · ~${prog.estimatedCalories} kcal · Rest ${prog.restSeconds}s", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(onClick = {
                                    val planEx = prog.exerciseIds.mapNotNull { id ->
                                        FitLifeCatalog.exercises.find { it.id == id }
                                    }.map { ex ->
                                        PlanExercise(ex.id, ex.nameEn, ex.nameFa, ex.category, 3, ex.reps, prog.restSeconds)
                                    }
                                    onStartCustomWorkout(if (isFa) prog.titleFa else prog.titleEn, "fat_burning", planEx, prog.estimatedCalories)
                                }) {
                                    Text(strings.startWorkout)
                                }
                            }
                        }
                    }
                }
            }

            // 4: Cardio Training System
            4 -> {
                val maxHr = (220 - profile.age.coerceIn(14, 90))
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (isFa) "هدف کاردیو هفتگی: ${profile.weeklyCardioGoalMin} دقیقه · حداکثر ضربان تخمینی: $maxHr bpm"
                                    else "Weekly Cardio Goal: ${profile.weeklyCardioGoalMin} min · Est. Max HR: $maxHr bpm",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    items(FitLifeCatalog.cardioActivities, key = { it.id }) { act ->
                        val estKcal = BodyMetricsCalculator.calculateCardioCalories(act.metValue, profile.currentWeightKg, act.recommendedMin)
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(if (isFa) act.nameFa else act.nameEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${act.recommendedMin} ${if (isFa) "دقیقه" else "min"} · ${if (isFa) act.intensityFa else act.intensityEn}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                    OutlinedButton(onClick = {
                                        onLogCardio(if (isFa) act.nameFa else act.nameEn, act.recommendedMin, estKcal)
                                    }) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isFa) "ثبت +$estKcal" else "Log +$estKcal")
                                    }
                                }
                                Text(
                                    text = if (isFa) "ناحیه ضربان قلب: ${act.hrZonePercent} · کالری تخمینی: $estKcal کیلوکالری"
                                    else "HR Guidance: ${act.hrZonePercent} · Est. Burn: $estKcal kcal",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(if (isFa) act.tipsFa else act.tipsEn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // 5: Warm-Up & Cool-Down Studio
            else -> {
                var showWarmUp by remember { mutableStateOf(true) }
                val itemsList = if (showWarmUp) FitLifeCatalog.warmUpMovements else FitLifeCatalog.coolDownMovements

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(selected = showWarmUp, onClick = { showWarmUp = true }, label = { Text(strings.warmUp) })
                            FilterChip(selected = !showWarmUp, onClick = { showWarmUp = false }, label = { Text(strings.coolDown) })
                        }
                    }
                    items(itemsList, key = { it.id }) { move ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isFa) move.nameFa else move.nameEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${move.durationSec}s · ${if (isFa) move.targetFa else move.targetEn}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                ExercisePoseAnimationCard(
                                    poseType = move.poseType,
                                    startLabel = strings.startPosition,
                                    endLabel = strings.endPosition,
                                    muscleCategory = move.targetEn,
                                    exerciseId = move.id
                                )
                                Text(if (isFa) move.instructionsFa else move.instructionsEn, style = MaterialTheme.typography.bodyMedium)
                                OutlinedButton(onClick = {
                                    onSpeakText("${if (isFa) move.nameFa else move.nameEn}. ${if (isFa) move.instructionsFa else move.instructionsEn}")
                                }) {
                                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.voiceCoach)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Exercise Detail Bottom Sheet
    selectedExercise?.let { ex ->
        ModalBottomSheet(onDismissRequest = { selectedExercise = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(if (isFa) ex.nameFa else ex.nameEn, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("${ex.nameEn} / ${ex.nameFa}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)

                ExercisePoseAnimationCard(
                    poseType = ex.poseType,
                    startLabel = strings.startPosition,
                    endLabel = strings.endPosition,
                    muscleCategory = ex.category,
                    exerciseId = ex.id
                )

                Text("${strings.primaryMuscles}: ${if (isFa) ex.primaryMusclesFa else ex.primaryMusclesEn}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text("${strings.secondaryMuscles}: ${if (isFa) ex.secondaryMusclesFa else ex.secondaryMusclesEn}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${ex.sets} sets × ${ex.reps} · Rest ${ex.restSeconds}s · ${ex.difficulty}", style = MaterialTheme.typography.labelLarge)

                Text(strings.instructions, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                (if (isFa) ex.stepsFa else ex.stepsEn).forEachIndexed { idx, s ->
                    Text("${idx + 1}. $s", style = MaterialTheme.typography.bodyMedium)
                }

                Text(strings.technique, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(if (isFa) ex.techniqueFa else ex.techniqueEn, style = MaterialTheme.typography.bodyMedium)

                Text(strings.commonMistakes, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                (if (isFa) ex.mistakesFa else ex.mistakesEn).forEach { m ->
                    Text("• $m", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }

                Text(strings.safetyTips, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(if (isFa) ex.safetyFa else ex.safetyEn, style = MaterialTheme.typography.bodyMedium)

                if (ex.alternativeIds.isNotEmpty()) {
                    Text(strings.alternatives, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ex.alternativeIds.mapNotNull { id -> FitLifeCatalog.exercises.find { it.id == id } }.forEach { alt ->
                            FilterChip(
                                selected = false,
                                onClick = { selectedExercise = alt },
                                label = { Text(if (isFa) alt.nameFa else alt.nameEn) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Swap Exercise Bottom Sheet
    swapTarget?.let { (dayIdx, exPos) ->
        ModalBottomSheet(onDismissRequest = { swapTarget = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.swapExercise, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FitLifeCatalog.exercises, key = { it.id }) { candidate ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                                onSwapExercise(dayIdx, exPos, candidate.id)
                                swapTarget = null
                            },
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isFa) candidate.nameFa else candidate.nameEn, style = MaterialTheme.typography.bodyLarge)
                                Text(candidate.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutPlayerScreen(
    session: ActiveWorkoutState,
    voiceCoachEnabled: Boolean,
    onTogglePause: () -> Unit,
    onSkipRest: () -> Unit,
    onSelectExercise: (Int) -> Unit,
    onToggleSetComplete: (Int, Int) -> Unit,
    onUpdateSetWeightReps: (Int, Int, Double, Int) -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
    onSpeakCue: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian
    val currentEx = session.exercises.getOrNull(session.currentExerciseIndex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(session.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onDiscard) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel)
                    }
                },
                actions = {
                    IconButton(onClick = onTogglePause) {
                        Icon(if (session.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = strings.pause)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(Locale.US, "%02d:%02d", session.elapsedSeconds / 60, session.elapsedSeconds % 60),
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text("${session.completionPercent}% (${session.completedSets}/${session.totalSets} sets)", style = MaterialTheme.typography.titleMedium)
            }
            LinearProgressIndicator(progress = { session.completionPercent / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp))

            if (session.restSecondsRemaining > 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${strings.restTimer}: ${session.restSecondsRemaining}s", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = onSkipRest) { Text(strings.skipRest) }
                    }
                }
            }

            // Exercise selector strip
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(session.exercises.size) { idx ->
                    val ex = session.exercises[idx]
                    FilterChip(
                        selected = idx == session.currentExerciseIndex,
                        onClick = { onSelectExercise(idx) },
                        label = { Text("${idx + 1}. ${if (isFa) ex.planExercise.nameFa else ex.planExercise.nameEn}") }
                    )
                }
            }

            if (currentEx != null) {
                val catalogMatch = FitLifeCatalog.exercises.find { it.id == currentEx.planExercise.exerciseId }
                ExercisePoseAnimationCard(
                    poseType = catalogMatch?.poseType ?: com.example.model.ExercisePoseType.PRESS,
                    startLabel = strings.startPosition,
                    endLabel = strings.endPosition,
                    muscleCategory = catalogMatch?.category ?: currentEx.planExercise.muscleGroup,
                    exerciseId = currentEx.planExercise.exerciseId
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFa) currentEx.planExercise.nameFa else currentEx.planExercise.nameEn,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (voiceCoachEnabled) {
                        IconButton(onClick = {
                            onSpeakCue("${if (isFa) currentEx.planExercise.nameFa else currentEx.planExercise.nameEn}, ${currentEx.planExercise.sets} sets, ${currentEx.planExercise.reps}")
                        }) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = strings.voiceCoach, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                currentEx.sets.forEachIndexed { setIdx, setState ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (setState.completed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (isFa) "ست ${setState.setNumber}" else "Set ${setState.setNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = { onUpdateSetWeightReps(session.currentExerciseIndex, setIdx, (setState.weightKg - 2.5).coerceAtLeast(0.0), setState.repsDone) },
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) { Text("-2.5") }
                                Text("${setState.weightKg}kg", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily))
                                OutlinedButton(
                                    onClick = { onUpdateSetWeightReps(session.currentExerciseIndex, setIdx, setState.weightKg + 2.5, setState.repsDone) },
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) { Text("+2.5") }
                            }
                            Button(
                                onClick = { onToggleSetComplete(session.currentExerciseIndex, setIdx) },
                                modifier = Modifier.testTag("complete_set_btn_$setIdx")
                            ) {
                                Text(if (setState.completed) "✓" else strings.completeSet)
                            }
                        }
                    }
                }

                if (session.currentExerciseIndex < session.exercises.lastIndex) {
                    OutlinedButton(
                        onClick = { onSelectExercise(session.currentExerciseIndex + 1) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.next)
                    }
                }
            }

            Button(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("finish_workout_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(strings.finishWorkout, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
