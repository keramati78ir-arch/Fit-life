package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val fullName: String = "",
    val age: Int = 28,
    val birthDate: String = "",
    val gender: String = "male",
    val heightCm: Double = 175.0,
    val currentWeightKg: Double = 78.0,
    val targetWeightKg: Double = 72.0,
    val waistCm: Double = 84.0,
    val abdomenCm: Double = 87.0,
    val chestCm: Double = 98.0,
    val hipCm: Double = 96.0,
    val armCm: Double = 34.0,
    val thighCm: Double = 55.0,
    val activityLevel: String = "moderate",
    val experienceLevel: String = "intermediate",
    val fitnessLevel: String = "intermediate",
    val trainingDaysPerWeek: Int = 4,
    val workoutDurationMin: Int = 50,
    val trainingLocation: String = "gym",
    val equipment: List<String> = listOf("Dumbbells", "Barbell", "Bench", "Pull-Up Bar"),
    val medicalConditions: String = "",
    val injuries: String = "",
    val physicalLimitations: String = "",
    val allergies: String = "",
    val dietaryRestrictions: String = "",
    val foodPreferences: String = "",
    val goals: List<String> = listOf("fat_loss", "muscle_building"),
    val preferredLanguage: String = "fa",
    val themeMode: String = "dark",
    val dailyWaterGoalMl: Int = 2800,
    val weeklyCardioGoalMin: Int = 150,
    val voiceCoachEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val xpPoints: Int = 0,
    val currentStreak: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "email" to email.ifBlank { "athlete@fitlife.app" }.take(200),
        "fullName" to fullName.ifBlank { "FitLife Athlete" }.take(120),
        "age" to age.coerceIn(12, 110),
        "birthDate" to birthDate.take(32),
        "gender" to if (gender in listOf("male", "female", "other")) gender else "male",
        "heightCm" to heightCm.coerceIn(80.0, 260.0),
        "currentWeightKg" to currentWeightKg.coerceIn(25.0, 350.0),
        "targetWeightKg" to targetWeightKg.coerceIn(25.0, 350.0),
        "waistCm" to waistCm.coerceIn(0.0, 250.0),
        "abdomenCm" to abdomenCm.coerceIn(0.0, 250.0),
        "chestCm" to chestCm.coerceIn(0.0, 250.0),
        "hipCm" to hipCm.coerceIn(0.0, 250.0),
        "armCm" to armCm.coerceIn(0.0, 120.0),
        "thighCm" to thighCm.coerceIn(0.0, 150.0),
        "activityLevel" to activityLevel.ifBlank { "moderate" }.take(40),
        "experienceLevel" to experienceLevel.ifBlank { "intermediate" }.take(40),
        "fitnessLevel" to fitnessLevel.ifBlank { "intermediate" }.take(40),
        "trainingDaysPerWeek" to trainingDaysPerWeek.coerceIn(1, 7),
        "workoutDurationMin" to workoutDurationMin.coerceIn(10, 240),
        "trainingLocation" to trainingLocation.ifBlank { "gym" }.take(40),
        "equipment" to equipment.take(25),
        "medicalConditions" to medicalConditions.take(500),
        "injuries" to injuries.take(500),
        "physicalLimitations" to physicalLimitations.take(500),
        "allergies" to allergies.take(500),
        "dietaryRestrictions" to dietaryRestrictions.take(500),
        "foodPreferences" to foodPreferences.take(500),
        "goals" to goals.take(12),
        "preferredLanguage" to if (preferredLanguage == "fa") "fa" else "en",
        "themeMode" to if (themeMode in listOf("dark", "light", "system")) themeMode else "dark",
        "dailyWaterGoalMl" to dailyWaterGoalMl.coerceIn(500, 10000),
        "weeklyCardioGoalMin" to weeklyCardioGoalMin.coerceIn(0, 2000),
        "voiceCoachEnabled" to voiceCoachEnabled,
        "notificationsEnabled" to notificationsEnabled,
        "onboardingCompleted" to onboardingCompleted,
        "xpPoints" to xpPoints.coerceIn(0, 1000000),
        "currentStreak" to currentStreak.coerceIn(0, 10000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "email" to email.ifBlank { "athlete@fitlife.app" }.take(200),
        "fullName" to fullName.ifBlank { "FitLife Athlete" }.take(120),
        "age" to age.coerceIn(12, 110),
        "birthDate" to birthDate.take(32),
        "gender" to if (gender in listOf("male", "female", "other")) gender else "male",
        "heightCm" to heightCm.coerceIn(80.0, 260.0),
        "currentWeightKg" to currentWeightKg.coerceIn(25.0, 350.0),
        "targetWeightKg" to targetWeightKg.coerceIn(25.0, 350.0),
        "waistCm" to waistCm.coerceIn(0.0, 250.0),
        "abdomenCm" to abdomenCm.coerceIn(0.0, 250.0),
        "chestCm" to chestCm.coerceIn(0.0, 250.0),
        "hipCm" to hipCm.coerceIn(0.0, 250.0),
        "armCm" to armCm.coerceIn(0.0, 120.0),
        "thighCm" to thighCm.coerceIn(0.0, 150.0),
        "activityLevel" to activityLevel.ifBlank { "moderate" }.take(40),
        "experienceLevel" to experienceLevel.ifBlank { "intermediate" }.take(40),
        "fitnessLevel" to fitnessLevel.ifBlank { "intermediate" }.take(40),
        "trainingDaysPerWeek" to trainingDaysPerWeek.coerceIn(1, 7),
        "workoutDurationMin" to workoutDurationMin.coerceIn(10, 240),
        "trainingLocation" to trainingLocation.ifBlank { "gym" }.take(40),
        "equipment" to equipment.take(25),
        "medicalConditions" to medicalConditions.take(500),
        "injuries" to injuries.take(500),
        "physicalLimitations" to physicalLimitations.take(500),
        "allergies" to allergies.take(500),
        "dietaryRestrictions" to dietaryRestrictions.take(500),
        "foodPreferences" to foodPreferences.take(500),
        "goals" to goals.take(12),
        "preferredLanguage" to if (preferredLanguage == "fa") "fa" else "en",
        "themeMode" to if (themeMode in listOf("dark", "light", "system")) themeMode else "dark",
        "dailyWaterGoalMl" to dailyWaterGoalMl.coerceIn(500, 10000),
        "weeklyCardioGoalMin" to weeklyCardioGoalMin.coerceIn(0, 2000),
        "voiceCoachEnabled" to voiceCoachEnabled,
        "notificationsEnabled" to notificationsEnabled,
        "onboardingCompleted" to onboardingCompleted,
        "xpPoints" to xpPoints.coerceIn(0, 1000000),
        "currentStreak" to currentStreak.coerceIn(0, 10000),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class MeasurementLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val recordedAtMs: Long = 0L,
    val weightKg: Double = 75.0,
    val heightCm: Double = 175.0,
    val waistCm: Double = 0.0,
    val abdomenCm: Double = 0.0,
    val chestCm: Double = 0.0,
    val armCm: Double = 0.0,
    val thighCm: Double = 0.0,
    val hipCm: Double = 0.0,
    val bodyFatPct: Double = 0.0,
    val notes: String = "",
    val photoUri: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "recordedAtMs" to recordedAtMs.coerceAtLeast(1L),
        "weightKg" to weightKg.coerceIn(25.0, 350.0),
        "heightCm" to heightCm.coerceIn(0.0, 260.0),
        "waistCm" to waistCm.coerceIn(0.0, 250.0),
        "abdomenCm" to abdomenCm.coerceIn(0.0, 250.0),
        "chestCm" to chestCm.coerceIn(0.0, 250.0),
        "armCm" to armCm.coerceIn(0.0, 120.0),
        "thighCm" to thighCm.coerceIn(0.0, 150.0),
        "hipCm" to hipCm.coerceIn(0.0, 250.0),
        "bodyFatPct" to bodyFatPct.coerceIn(0.0, 75.0),
        "notes" to notes.take(500),
        "photoUri" to photoUri.take(500),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val planDayId: String = "",
    val title: String = "",
    val category: String = "bodybuilding",
    val durationMinutes: Int = 45,
    val caloriesBurned: Int = 300,
    val completionPercent: Int = 100,
    val completedSets: Int = 12,
    val totalSets: Int = 12,
    val totalVolumeKg: Double = 2400.0,
    val completedAtMs: Long = 0L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "planDayId" to planDayId.take(128),
        "title" to title.ifBlank { "Workout Session" }.take(160),
        "category" to category.ifBlank { "bodybuilding" }.take(64),
        "durationMinutes" to durationMinutes.coerceIn(1, 600),
        "caloriesBurned" to caloriesBurned.coerceIn(0, 10000),
        "completionPercent" to completionPercent.coerceIn(0, 100),
        "completedSets" to completedSets.coerceIn(0, 500),
        "totalSets" to totalSets.coerceIn(0, 500),
        "totalVolumeKg" to totalVolumeKg.coerceIn(0.0, 500000.0),
        "completedAtMs" to completedAtMs.coerceAtLeast(1L),
        "notes" to notes.take(500),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class NutritionLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val mealType: String = "breakfast",
    val mealName: String = "",
    val calories: Int = 0,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
    val waterMl: Int = 0,
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "dateKey" to dateKey.ifBlank { "2026-11-26" }.take(20),
        "mealType" to mealType.ifBlank { "snack" }.take(40),
        "mealName" to mealName.ifBlank { "Meal" }.take(160),
        "calories" to calories.coerceIn(0, 10000),
        "proteinG" to proteinG.coerceIn(0, 1000),
        "carbsG" to carbsG.coerceIn(0, 2000),
        "fatG" to fatG.coerceIn(0, 1000),
        "waterMl" to waterMl.coerceIn(0, 10000),
        "favorite" to favorite,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PlanExercise(
    val exerciseId: String = "",
    val nameEn: String = "",
    val nameFa: String = "",
    val muscleGroup: String = "",
    val sets: Int = 3,
    val reps: String = "10-12",
    val restSeconds: Int = 75
) {
    fun toMap(): Map<String, Any> = mapOf(
        "exerciseId" to exerciseId,
        "nameEn" to nameEn,
        "nameFa" to nameFa,
        "muscleGroup" to muscleGroup,
        "sets" to sets,
        "reps" to reps,
        "restSeconds" to restSeconds
    )
}

@Keep
@IgnoreExtraProperties
data class PlanDay(
    val dayIndex: Int = 0,
    val dayNameEn: String = "",
    val dayNameFa: String = "",
    val focusEn: String = "",
    val focusFa: String = "",
    val restDay: Boolean = false,
    val estimatedCalories: Int = 320,
    val durationMinutes: Int = 45,
    val exercises: List<PlanExercise> = emptyList()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "dayIndex" to dayIndex,
        "dayNameEn" to dayNameEn,
        "dayNameFa" to dayNameFa,
        "focusEn" to focusEn,
        "focusFa" to focusFa,
        "restDay" to restDay,
        "estimatedCalories" to estimatedCalories,
        "durationMinutes" to durationMinutes,
        "exercises" to exercises.map { it.toMap() }
    )
}

@Keep
@IgnoreExtraProperties
data class WeeklyPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val goalSummary: String = "",
    val days: List<PlanDay> = emptyList(),
    val generatedByAi: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "title" to title.ifBlank { "Weekly Plan" }.take(160),
        "goalSummary" to goalSummary.ifBlank { "Personalized weekly split" }.take(500),
        "days" to days.take(7).map { it.toMap() },
        "generatedByAi" to generatedByAi,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PlannedMeal(
    val mealType: String = "breakfast",
    val nameEn: String = "",
    val nameFa: String = "",
    val calories: Int = 400,
    val proteinG: Int = 30,
    val carbsG: Int = 40,
    val fatG: Int = 12,
    val cookingMinutes: Int = 15,
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val substitutions: List<String> = emptyList()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "mealType" to mealType,
        "nameEn" to nameEn,
        "nameFa" to nameFa,
        "calories" to calories,
        "proteinG" to proteinG,
        "carbsG" to carbsG,
        "fatG" to fatG,
        "cookingMinutes" to cookingMinutes,
        "ingredients" to ingredients,
        "steps" to steps,
        "substitutions" to substitutions
    )
}

@Keep
@IgnoreExtraProperties
data class MealPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dietCategory: String = "balanced",
    val dailyCalories: Int = 2100,
    val proteinG: Int = 150,
    val carbsG: Int = 220,
    val fatG: Int = 65,
    val meals: List<PlannedMeal> = emptyList(),
    val groceryList: List<String> = emptyList(),
    val generatedByAi: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "dietCategory" to dietCategory.ifBlank { "balanced" }.take(80),
        "dailyCalories" to dailyCalories.coerceIn(1000, 8000),
        "proteinG" to proteinG.coerceIn(20, 600),
        "carbsG" to carbsG.coerceIn(20, 1200),
        "fatG" to fatG.coerceIn(15, 500),
        "meals" to meals.take(14).map { it.toMap() },
        "groceryList" to groceryList.take(60),
        "generatedByAi" to generatedByAi,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ReminderConfig(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reminderType: String = "workout",
    val title: String = "",
    val hour: Int = 8,
    val minute: Int = 0,
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "reminderType" to reminderType.ifBlank { "workout" }.take(40),
        "title" to title.ifBlank { "Fitness Reminder" }.take(120),
        "hour" to hour.coerceIn(0, 23),
        "minute" to minute.coerceIn(0, 59),
        "enabled" to enabled,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CoachMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "role" to if (role == "model") "model" else "user",
        "text" to text.ifBlank { "..." }.take(12000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CatalogExercise(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameFa: String = "",
    val muscleGroup: String = "Chest",
    val difficulty: String = "Intermediate",
    val instructionsEn: String = "",
    val instructionsFa: String = "",
    val sets: Int = 3,
    val reps: String = "10-12",
    val restSeconds: Int = 75,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "nameEn" to nameEn.ifBlank { "Exercise" }.take(120),
        "nameFa" to nameFa.ifBlank { "تمرین" }.take(120),
        "muscleGroup" to muscleGroup.ifBlank { "Full Body" }.take(60),
        "difficulty" to difficulty.ifBlank { "Intermediate" }.take(40),
        "instructionsEn" to instructionsEn.ifBlank { "Perform with controlled form." }.take(2000),
        "instructionsFa" to instructionsFa.ifBlank { "حرکت را با فرم صحیح و کنترل‌شده اجرا کنید." }.take(2000),
        "sets" to sets.coerceIn(1, 20),
        "reps" to reps.ifBlank { "10-12" }.take(40),
        "restSeconds" to restSeconds.coerceIn(10, 600),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CatalogProgram(
    @DocumentId val id: String = "",
    val titleEn: String = "",
    val titleFa: String = "",
    val programType: String = "Bodybuilding",
    val level: String = "Intermediate",
    val durationMinutes: Int = 45,
    val estimatedCalories: Int = 350,
    val summaryEn: String = "",
    val summaryFa: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "titleEn" to titleEn.ifBlank { "Program" }.take(160),
        "titleFa" to titleFa.ifBlank { "برنامه" }.take(160),
        "programType" to programType.ifBlank { "Bodybuilding" }.take(60),
        "level" to level.ifBlank { "Intermediate" }.take(40),
        "durationMinutes" to durationMinutes.coerceIn(5, 300),
        "estimatedCalories" to estimatedCalories.coerceIn(10, 5000),
        "summaryEn" to summaryEn.ifBlank { "Structured training program." }.take(2000),
        "summaryFa" to summaryFa.ifBlank { "برنامه تمرینی ساختاریافته." }.take(2000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CatalogMeal(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameFa: String = "",
    val dietCategory: String = "Balanced",
    val mealType: String = "Lunch",
    val calories: Int = 480,
    val proteinG: Int = 38,
    val carbsG: Int = 45,
    val fatG: Int = 14,
    val cookingMinutes: Int = 20,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "nameEn" to nameEn.ifBlank { "Meal" }.take(160),
        "nameFa" to nameFa.ifBlank { "وعده غذایی" }.take(160),
        "dietCategory" to dietCategory.ifBlank { "Balanced" }.take(60),
        "mealType" to mealType.ifBlank { "Lunch" }.take(40),
        "calories" to calories.coerceIn(10, 5000),
        "proteinG" to proteinG.coerceIn(0, 500),
        "carbsG" to carbsG.coerceIn(0, 800),
        "fatG" to fatG.coerceIn(0, 400),
        "cookingMinutes" to cookingMinutes.coerceIn(0, 300),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

// Local Curated Domain Models
enum class ExercisePoseType {
    PRESS, ROW, SQUAT, HINGE, CURL, RAISE, CORE, CARDIO
}

data class ExerciseItem(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val category: String,
    val primaryMusclesEn: String,
    val primaryMusclesFa: String,
    val secondaryMusclesEn: String,
    val secondaryMusclesFa: String,
    val stepsEn: List<String>,
    val stepsFa: List<String>,
    val techniqueEn: String,
    val techniqueFa: String,
    val mistakesEn: List<String>,
    val mistakesFa: List<String>,
    val safetyEn: String,
    val safetyFa: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
    val difficulty: String,
    val alternativeIds: List<String>,
    val poseType: ExercisePoseType,
    @DrawableRes val imageRes: Int
)

data class MuscleRegionInfo(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val isFront: Boolean,
    val roleEn: String,
    val roleFa: String,
    val frequencyEn: String,
    val frequencyFa: String,
    val recoveryEn: String,
    val recoveryFa: String,
    val beginnerFocusEn: String,
    val intermediateFocusEn: String,
    val advancedFocusEn: String
)

data class WarmUpCoolDownItem(
    val id: String,
    val isWarmUp: Boolean,
    val nameEn: String,
    val nameFa: String,
    val durationSec: Int,
    val targetEn: String,
    val targetFa: String,
    val instructionsEn: String,
    val instructionsFa: String,
    val poseType: ExercisePoseType
)

data class FatBurningProgramItem(
    val id: String,
    val categoryEn: String,
    val categoryFa: String,
    val level: String,
    val titleEn: String,
    val titleFa: String,
    val durationMin: Int,
    val estimatedCalories: Int,
    val restSeconds: Int,
    val exerciseIds: List<String>
)

data class CardioActivityItem(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val metValue: Double,
    val recommendedMin: Int,
    val intensityEn: String,
    val intensityFa: String,
    val difficulty: String,
    val hrZonePercent: String,
    val tipsEn: String,
    val tipsFa: String
)

data class AiRecipeResult(
    val name: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val cookingMinutes: Int,
    val ingredients: List<String>,
    val steps: List<String>
)
