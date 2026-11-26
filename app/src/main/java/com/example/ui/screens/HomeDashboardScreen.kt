package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.SmartBodyMetrics
import com.example.localization.LocalAppStrings
import com.example.model.MealPlan
import com.example.model.NutritionLog
import com.example.model.PlanDay
import com.example.model.UserProfile
import com.example.model.WeeklyPlan
import com.example.model.WorkoutLog
import com.example.ui.components.RadialProgressGauge
import com.example.ui.components.WeeklyActivityBarChart
import com.example.ui.theme.AmberFlame
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    profile: UserProfile,
    metrics: SmartBodyMetrics,
    weeklyPlan: WeeklyPlan,
    mealPlan: MealPlan,
    workoutLogs: List<WorkoutLog>,
    nutritionLogs: List<NutritionLog>,
    onStartWorkout: (PlanDay) -> Unit,
    onAddWater: (Int) -> Unit,
    onOpenWorkoutsSection: (Int) -> Unit,
    onOpenNutritionTab: () -> Unit,
    onOpenAiCoach: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian
    val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val todayNutrition = nutritionLogs.filter { it.dateKey == todayKey }
    val caloriesConsumed = todayNutrition.sumOf { it.calories }
    val waterConsumedMl = todayNutrition.sumOf { it.waterMl }

    // Determine today's day index (Saturday = 0 .. Friday = 6)
    val cal = Calendar.getInstance()
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sun=1..Sat=7
    val satZeroIndex = (dayOfWeek % 7) // Sat=0, Sun=1, Mon=2..Fri=6
    val todayPlanDay = weeklyPlan.days.firstOrNull { it.dayIndex == satZeroIndex }
        ?: weeklyPlan.days.firstOrNull()

    val recentBurned = workoutLogs.take(1).sumOf { it.caloriesBurned }
    val estBurnedToday = if (recentBurned > 0) recentBurned else (todayPlanDay?.estimatedCalories ?: 320)
    val latestCompletion = workoutLogs.firstOrNull()?.completionPercent ?: 0

    // Weekly activity minutes per day (last 7 days)
    val dayLabels = if (isFa) listOf("ش", "ی", "د", "س", "چ", "پ", "ج") else listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")
    val weeklyMinutes = weeklyPlan.days.sortedBy { it.dayIndex }.mapIndexed { idx, day ->
        val logged = workoutLogs.filter { it.planDayId == "day_$idx" }.sumOf { it.durationMinutes }
        if (logged > 0) logged else if (day.restDay) 15 else day.durationMinutes / 2
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Welcome Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_training),
                        contentDescription = strings.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.fillMaxSize().padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${strings.welcomeBack}, ${profile.fullName.ifBlank { "Athlete" }}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (isFa) "🔥 ${profile.currentStreak} روز استمرار · ${profile.xpPoints} امتیاز"
                                    else "🔥 ${profile.currentStreak}d streak · ${profile.xpPoints} XP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${metrics.progressPercent}%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            MetricPill(strings.currentWeight, "${profile.currentWeightKg} kg")
                            MetricPill(strings.targetWeight, "${profile.targetWeightKg} kg")
                            MetricPill(strings.bmi, "${metrics.bmi}")
                        }
                    }
                }
            }
        }

        // 2. Today's Workout Card
        if (todayPlanDay != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("home_todays_workout_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.todaysWorkout,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (isFa) todayPlanDay.focusFa else todayPlanDay.focusEn,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isFa) "${todayPlanDay.durationMinutes} دقیقه · ~${todayPlanDay.estimatedCalories} کالری · ${todayPlanDay.exercises.size} حرکت"
                                    else "${todayPlanDay.durationMinutes} min · ~${todayPlanDay.estimatedCalories} kcal · ${todayPlanDay.exercises.size} exercises",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onStartWorkout(todayPlanDay) },
                                modifier = Modifier.testTag("home_start_workout_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.startWorkout)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (latestCompletion / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                        )
                        Text(
                            text = "${strings.workoutCompletion}: $latestCompletion%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Calories & Hydration Telemetry Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f).clickable { onOpenNutritionTab() },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RadialProgressGauge(
                            progress = caloriesConsumed / metrics.dailyCalorieTarget.toFloat().coerceAtLeast(1f),
                            centerValue = "$caloriesConsumed",
                            centerLabel = "/ ${metrics.dailyCalorieTarget} kcal"
                        )
                        Text(strings.calorieIntake, style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "${strings.calorieBurned}: $estBurnedToday kcal",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberFlame
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RadialProgressGauge(
                            progress = waterConsumedMl / profile.dailyWaterGoalMl.toFloat().coerceAtLeast(1f),
                            centerValue = "${waterConsumedMl}",
                            centerLabel = "/ ${profile.dailyWaterGoalMl} ml",
                            accentColor = CyanPulse
                        )
                        Text(strings.waterIntake, style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(
                                onClick = { onAddWater(250) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("home_add_water_button")
                            ) {
                                Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(14.dp), tint = CyanPulse)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+250", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // 4. Today's Meal Plan Preview
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenNutritionTab() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_nutrition_bowl),
                        contentDescription = strings.todaysMealPlan,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(68.dp).clip(RoundedCornerShape(14.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.todaysMealPlan, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        val firstMeal = mealPlan.meals.firstOrNull()
                        Text(
                            text = if (firstMeal != null) (if (isFa) firstMeal.nameFa else firstMeal.nameEn) else (if (isFa) "برنامه متعادل" else "Balanced Plan"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "P ${metrics.proteinGrams}g · C ${metrics.carbsGrams}g · F ${metrics.fatGrams}g",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // 5. Weekly Activity Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.weeklyActivity, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    WeeklyActivityBarChart(dayLabels = dayLabels, minutes = weeklyMinutes)
                }
            }
        }

        // 6. Quick Access Training & AI Grid
        item {
            Text(strings.quickAccess, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile(Icons.Default.FitnessCenter, strings.bodybuilding, Modifier.weight(1f).testTag("quick_bodybuilding")) { onOpenWorkoutsSection(1) }
                    QuickTile(Icons.Default.LocalFireDepartment, strings.fatBurning, Modifier.weight(1f).testTag("quick_fatburning")) { onOpenWorkoutsSection(3) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile(Icons.Default.DirectionsRun, strings.cardio, Modifier.weight(1f).testTag("quick_cardio")) { onOpenWorkoutsSection(4) }
                    QuickTile(Icons.Default.Psychology, strings.aiCoach, Modifier.weight(1f).testTag("quick_ai_coach")) { onOpenAiCoach() }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile(Icons.Default.AccessibilityNew, strings.muscleMap, Modifier.weight(1f).testTag("quick_muscle_map")) { onOpenWorkoutsSection(2) }
                    QuickTile(Icons.Default.SelfImprovement, strings.warmUpCoolDown, Modifier.weight(1f).testTag("quick_warmup")) { onOpenWorkoutsSection(5) }
                }
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(64.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(8.dp).size(20.dp))
            }
            Text(label, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        }
    }
}
