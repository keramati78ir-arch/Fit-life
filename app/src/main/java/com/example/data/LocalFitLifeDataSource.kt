package com.example.data

import android.content.Context
import com.example.model.CatalogExercise
import com.example.model.CatalogMeal
import com.example.model.CatalogProgram
import com.example.model.CoachMessage
import com.example.model.MealPlan
import com.example.model.MeasurementLog
import com.example.model.NutritionLog
import com.example.model.PlanDay
import com.example.model.PlanExercise
import com.example.model.PlannedMeal
import com.example.model.ReminderConfig
import com.example.model.UserProfile
import com.example.model.WeeklyPlan
import com.example.model.WorkoutLog
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Date
import java.util.UUID

private data class LocalUserStoreState(
    val profile: UserProfile? = null,
    val measurements: List<MeasurementLog> = emptyList(),
    val workouts: List<WorkoutLog> = emptyList(),
    val nutrition: List<NutritionLog> = emptyList(),
    val weeklyPlan: WeeklyPlan? = null,
    val mealPlan: MealPlan? = null,
    val reminders: List<ReminderConfig> = emptyList(),
    val coachMessages: List<CoachMessage> = emptyList()
)

class LocalFitLifeDataSource(
    context: Context,
    private val userId: String
) : FitLifeDataSource {

    private val mutex = Mutex()
    private val storageFile: File = resolveSafeUserFile(context, userId)
    private val stateFlow = MutableStateFlow(loadStateFromDisk())

    override suspend fun checkIsAdmin(uid: String): Boolean = false

    override fun observeProfile(userId: String): Flow<UserProfile?> =
        stateFlow.map { it.profile }

    override fun observeMeasurements(userId: String): Flow<List<MeasurementLog>> =
        stateFlow.map { it.measurements.sortedByDescending { item -> item.recordedAtMs } }

    override fun observeWorkoutLogs(userId: String): Flow<List<WorkoutLog>> =
        stateFlow.map { it.workouts.sortedByDescending { item -> item.completedAtMs } }

    override fun observeNutritionLogs(userId: String): Flow<List<NutritionLog>> =
        stateFlow.map { it.nutrition }

    override fun observeWeeklyPlans(userId: String): Flow<List<WeeklyPlan>> =
        stateFlow.map { listOfNotNull(it.weeklyPlan) }

    override fun observeMealPlans(userId: String): Flow<List<MealPlan>> =
        stateFlow.map { listOfNotNull(it.mealPlan) }

    override fun observeReminders(userId: String): Flow<List<ReminderConfig>> =
        stateFlow.map { it.reminders }

    override fun observeCoachMessages(userId: String): Flow<List<CoachMessage>> =
        stateFlow.map { it.coachMessages }

    override fun observeCatalogExercises(): Flow<List<CatalogExercise>> = flowOf(emptyList())
    override fun observeCatalogPrograms(): Flow<List<CatalogProgram>> = flowOf(emptyList())
    override fun observeCatalogMeals(): Flow<List<CatalogMeal>> = flowOf(emptyList())

    override suspend fun fetchAllUsersForAdmin(): Result<List<UserProfile>> =
        Result.success(emptyList())

    override suspend fun saveProfile(profile: UserProfile): Result<Unit> = updateState { current ->
        current.copy(
            profile = profile.copy(
                id = userId,
                userId = userId
            )
        )
    }

    override suspend fun updateLanguageAndTheme(language: String, themeMode: String): Result<Unit> =
        updateState { current ->
            val p = current.profile ?: return@updateState current
            current.copy(
                profile = p.copy(
                    preferredLanguage = if (language == "fa") "fa" else "en",
                    themeMode = if (themeMode in listOf("dark", "light", "system")) themeMode else "dark"
                )
            )
        }

    override suspend fun addMeasurement(log: MeasurementLog): Result<Unit> = updateState { current ->
        val id = log.id.ifBlank { "meas_${UUID.randomUUID()}" }
        current.copy(measurements = current.measurements + log.copy(id = id, userId = userId))
    }

    override suspend fun addWorkoutLog(log: WorkoutLog): Result<Unit> = updateState { current ->
        val id = log.id.ifBlank { "wo_${UUID.randomUUID()}" }
        current.copy(workouts = current.workouts + log.copy(id = id, userId = userId))
    }

    override suspend fun addNutritionLog(log: NutritionLog): Result<Unit> = updateState { current ->
        val id = log.id.ifBlank { "nut_${UUID.randomUUID()}" }
        current.copy(nutrition = current.nutrition + log.copy(id = id, userId = userId))
    }

    override suspend fun toggleNutritionFavorite(logId: String, favorite: Boolean): Result<Unit> =
        updateState { current ->
            current.copy(
                nutrition = current.nutrition.map { item ->
                    if (item.id == logId) item.copy(favorite = favorite) else item
                }
            )
        }

    override suspend fun saveWeeklyPlan(plan: WeeklyPlan): Result<Unit> = updateState { current ->
        current.copy(weeklyPlan = plan.copy(id = "current", userId = userId))
    }

    override suspend fun saveMealPlan(plan: MealPlan): Result<Unit> = updateState { current ->
        current.copy(mealPlan = plan.copy(id = "current", userId = userId))
    }

    override suspend fun saveReminder(reminder: ReminderConfig): Result<Unit> = updateState { current ->
        val id = reminder.id.ifBlank { reminder.reminderType }
        val updatedItem = reminder.copy(id = id, userId = userId)
        val filtered = current.reminders.filterNot { it.id == id || it.reminderType == reminder.reminderType }
        current.copy(reminders = filtered + updatedItem)
    }

    override suspend fun addCoachMessage(role: String, text: String): Result<Unit> = updateState { current ->
        val msg = CoachMessage(
            id = "msg_${UUID.randomUUID()}",
            userId = userId,
            role = if (role == "model") "model" else "user",
            text = text.ifBlank { "..." }.take(12000),
            createdAt = Timestamp(Date())
        )
        current.copy(coachMessages = current.coachMessages + msg)
    }

    override suspend fun clearCoachMessages(): Result<Unit> = updateState { current ->
        current.copy(coachMessages = emptyList())
    }

    override suspend fun adminSaveExercise(exercise: CatalogExercise): Result<Unit> =
        Result.failure(UnsupportedOperationException("Admin catalog requires Google Admin sign-in."))

    override suspend fun adminDeleteExercise(id: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Admin catalog requires Google Admin sign-in."))

    override suspend fun adminSaveProgram(program: CatalogProgram): Result<Unit> =
        Result.failure(UnsupportedOperationException("Admin catalog requires Google Admin sign-in."))

    override suspend fun adminDeleteProgram(id: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Admin catalog requires Google Admin sign-in."))

    override suspend fun adminSaveMeal(meal: CatalogMeal): Result<Unit> =
        Result.failure(UnsupportedOperationException("Admin catalog requires Google Admin sign-in."))

    override suspend fun adminDeleteMeal(id: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Admin catalog requires Google Admin sign-in."))

    override suspend fun exportUserDataJson(userId: String): Result<String> = try {
        val current = stateFlow.value
        val json = serializeState(current)
        json.put("exportedAtMs", System.currentTimeMillis())
        Result.success(json.toString(2))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteAllUserData(userId: String): Result<Unit> = try {
        mutex.withLock {
            withContext(Dispatchers.IO) {
                if (storageFile.exists()) {
                    storageFile.delete()
                }
            }
            stateFlow.value = LocalUserStoreState()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private suspend fun updateState(transform: (LocalUserStoreState) -> LocalUserStoreState): Result<Unit> = try {
        mutex.withLock {
            val next = transform(stateFlow.value)
            withContext(Dispatchers.IO) {
                storageFile.parentFile?.mkdirs()
                storageFile.writeText(serializeState(next).toString())
            }
            stateFlow.value = next
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun loadStateFromDisk(): LocalUserStoreState {
        if (!storageFile.exists()) return LocalUserStoreState()
        return try {
            val root = JSONObject(storageFile.readText())
            deserializeState(root)
        } catch (_: Exception) {
            LocalUserStoreState()
        }
    }

    private fun resolveSafeUserFile(context: Context, rawUserId: String): File {
        val baseDir = File(context.filesDir, "fitlife_users").apply { mkdirs() }
        val safeName = rawUserId.replace(Regex("[^a-zA-Z0-9_.-]"), "_").ifBlank { "local_user" }
        val candidate = File(baseDir, "$safeName.json").canonicalFile
        val baseCanonical = baseDir.canonicalFile
        require(candidate.path.startsWith(baseCanonical.path + File.separator)) {
            "Invalid user storage path."
        }
        return candidate
    }

    private fun serializeState(state: LocalUserStoreState): JSONObject = JSONObject().apply {
        state.profile?.let { p -> put("profile", profileToJson(p)) }
        put("measurements", JSONArray(state.measurements.map { measurementToJson(it) }))
        put("workouts", JSONArray(state.workouts.map { workoutToJson(it) }))
        put("nutrition", JSONArray(state.nutrition.map { nutritionToJson(it) }))
        state.weeklyPlan?.let { put("weeklyPlan", weeklyPlanToJson(it)) }
        state.mealPlan?.let { put("mealPlan", mealPlanToJson(it)) }
        put("reminders", JSONArray(state.reminders.map { reminderToJson(it) }))
        put("coachMessages", JSONArray(state.coachMessages.map { coachMsgToJson(it) }))
    }

    private fun deserializeState(root: JSONObject): LocalUserStoreState {
        val profile = root.optJSONObject("profile")?.let { jsonToProfile(it) }
        val measurementsArr = root.optJSONArray("measurements") ?: JSONArray()
        val measurements = (0 until measurementsArr.length()).mapNotNull {
            measurementsArr.optJSONObject(it)?.let { obj -> jsonToMeasurement(obj) }
        }
        val workoutsArr = root.optJSONArray("workouts") ?: JSONArray()
        val workouts = (0 until workoutsArr.length()).mapNotNull {
            workoutsArr.optJSONObject(it)?.let { obj -> jsonToWorkout(obj) }
        }
        val nutritionArr = root.optJSONArray("nutrition") ?: JSONArray()
        val nutrition = (0 until nutritionArr.length()).mapNotNull {
            nutritionArr.optJSONObject(it)?.let { obj -> jsonToNutrition(obj) }
        }
        val weeklyPlan = root.optJSONObject("weeklyPlan")?.let { jsonToWeeklyPlan(it) }
        val mealPlan = root.optJSONObject("mealPlan")?.let { jsonToMealPlan(it) }
        val remindersArr = root.optJSONArray("reminders") ?: JSONArray()
        val reminders = (0 until remindersArr.length()).mapNotNull {
            remindersArr.optJSONObject(it)?.let { obj -> jsonToReminder(obj) }
        }
        val messagesArr = root.optJSONArray("coachMessages") ?: JSONArray()
        val coachMessages = (0 until messagesArr.length()).mapNotNull {
            messagesArr.optJSONObject(it)?.let { obj -> jsonToCoachMsg(obj) }
        }
        return LocalUserStoreState(
            profile = profile,
            measurements = measurements,
            workouts = workouts,
            nutrition = nutrition,
            weeklyPlan = weeklyPlan,
            mealPlan = mealPlan,
            reminders = reminders,
            coachMessages = coachMessages
        )
    }

    private fun profileToJson(p: UserProfile) = JSONObject().apply {
        put("userId", p.userId)
        put("email", p.email)
        put("fullName", p.fullName)
        put("age", p.age)
        put("birthDate", p.birthDate)
        put("gender", p.gender)
        put("heightCm", p.heightCm)
        put("currentWeightKg", p.currentWeightKg)
        put("targetWeightKg", p.targetWeightKg)
        put("waistCm", p.waistCm)
        put("abdomenCm", p.abdomenCm)
        put("chestCm", p.chestCm)
        put("hipCm", p.hipCm)
        put("armCm", p.armCm)
        put("thighCm", p.thighCm)
        put("activityLevel", p.activityLevel)
        put("experienceLevel", p.experienceLevel)
        put("fitnessLevel", p.fitnessLevel)
        put("trainingDaysPerWeek", p.trainingDaysPerWeek)
        put("workoutDurationMin", p.workoutDurationMin)
        put("trainingLocation", p.trainingLocation)
        put("equipment", JSONArray(p.equipment))
        put("medicalConditions", p.medicalConditions)
        put("injuries", p.injuries)
        put("physicalLimitations", p.physicalLimitations)
        put("allergies", p.allergies)
        put("dietaryRestrictions", p.dietaryRestrictions)
        put("foodPreferences", p.foodPreferences)
        put("goals", JSONArray(p.goals))
        put("preferredLanguage", p.preferredLanguage)
        put("themeMode", p.themeMode)
        put("dailyWaterGoalMl", p.dailyWaterGoalMl)
        put("weeklyCardioGoalMin", p.weeklyCardioGoalMin)
        put("voiceCoachEnabled", p.voiceCoachEnabled)
        put("notificationsEnabled", p.notificationsEnabled)
        put("onboardingCompleted", p.onboardingCompleted)
        put("xpPoints", p.xpPoints)
        put("currentStreak", p.currentStreak)
    }

    private fun jsonToProfile(o: JSONObject) = UserProfile(
        id = userId,
        userId = o.optString("userId", userId),
        email = o.optString("email"),
        fullName = o.optString("fullName"),
        age = o.optInt("age", 28),
        birthDate = o.optString("birthDate"),
        gender = o.optString("gender", "male"),
        heightCm = o.optDouble("heightCm", 175.0),
        currentWeightKg = o.optDouble("currentWeightKg", 78.0),
        targetWeightKg = o.optDouble("targetWeightKg", 72.0),
        waistCm = o.optDouble("waistCm", 84.0),
        abdomenCm = o.optDouble("abdomenCm", 87.0),
        chestCm = o.optDouble("chestCm", 98.0),
        hipCm = o.optDouble("hipCm", 96.0),
        armCm = o.optDouble("armCm", 34.0),
        thighCm = o.optDouble("thighCm", 55.0),
        activityLevel = o.optString("activityLevel", "moderate"),
        experienceLevel = o.optString("experienceLevel", "intermediate"),
        fitnessLevel = o.optString("fitnessLevel", "intermediate"),
        trainingDaysPerWeek = o.optInt("trainingDaysPerWeek", 4),
        workoutDurationMin = o.optInt("workoutDurationMin", 50),
        trainingLocation = o.optString("trainingLocation", "gym"),
        equipment = jsonArrayToStringList(o.optJSONArray("equipment")),
        medicalConditions = o.optString("medicalConditions"),
        injuries = o.optString("injuries"),
        physicalLimitations = o.optString("physicalLimitations"),
        allergies = o.optString("allergies"),
        dietaryRestrictions = o.optString("dietaryRestrictions"),
        foodPreferences = o.optString("foodPreferences"),
        goals = jsonArrayToStringList(o.optJSONArray("goals")),
        preferredLanguage = o.optString("preferredLanguage", "fa"),
        themeMode = o.optString("themeMode", "dark"),
        dailyWaterGoalMl = o.optInt("dailyWaterGoalMl", 2800),
        weeklyCardioGoalMin = o.optInt("weeklyCardioGoalMin", 150),
        voiceCoachEnabled = o.optBoolean("voiceCoachEnabled", true),
        notificationsEnabled = o.optBoolean("notificationsEnabled", true),
        onboardingCompleted = o.optBoolean("onboardingCompleted", false),
        xpPoints = o.optInt("xpPoints", 0),
        currentStreak = o.optInt("currentStreak", 0)
    )

    private fun measurementToJson(m: MeasurementLog) = JSONObject().apply {
        put("id", m.id)
        put("userId", m.userId)
        put("recordedAtMs", m.recordedAtMs)
        put("weightKg", m.weightKg)
        put("heightCm", m.heightCm)
        put("waistCm", m.waistCm)
        put("abdomenCm", m.abdomenCm)
        put("chestCm", m.chestCm)
        put("armCm", m.armCm)
        put("thighCm", m.thighCm)
        put("hipCm", m.hipCm)
        put("bodyFatPct", m.bodyFatPct)
        put("notes", m.notes)
        put("photoUri", m.photoUri)
    }

    private fun jsonToMeasurement(o: JSONObject) = MeasurementLog(
        id = o.optString("id"),
        userId = o.optString("userId", userId),
        recordedAtMs = o.optLong("recordedAtMs"),
        weightKg = o.optDouble("weightKg", 75.0),
        heightCm = o.optDouble("heightCm", 175.0),
        waistCm = o.optDouble("waistCm", 0.0),
        abdomenCm = o.optDouble("abdomenCm", 0.0),
        chestCm = o.optDouble("chestCm", 0.0),
        armCm = o.optDouble("armCm", 0.0),
        thighCm = o.optDouble("thighCm", 0.0),
        hipCm = o.optDouble("hipCm", 0.0),
        bodyFatPct = o.optDouble("bodyFatPct", 0.0),
        notes = o.optString("notes"),
        photoUri = o.optString("photoUri")
    )

    private fun workoutToJson(w: WorkoutLog) = JSONObject().apply {
        put("id", w.id)
        put("userId", w.userId)
        put("planDayId", w.planDayId)
        put("title", w.title)
        put("category", w.category)
        put("durationMinutes", w.durationMinutes)
        put("caloriesBurned", w.caloriesBurned)
        put("completionPercent", w.completionPercent)
        put("completedSets", w.completedSets)
        put("totalSets", w.totalSets)
        put("totalVolumeKg", w.totalVolumeKg)
        put("completedAtMs", w.completedAtMs)
        put("notes", w.notes)
    }

    private fun jsonToWorkout(o: JSONObject) = WorkoutLog(
        id = o.optString("id"),
        userId = o.optString("userId", userId),
        planDayId = o.optString("planDayId"),
        title = o.optString("title"),
        category = o.optString("category", "bodybuilding"),
        durationMinutes = o.optInt("durationMinutes", 45),
        caloriesBurned = o.optInt("caloriesBurned", 300),
        completionPercent = o.optInt("completionPercent", 100),
        completedSets = o.optInt("completedSets", 12),
        totalSets = o.optInt("totalSets", 12),
        totalVolumeKg = o.optDouble("totalVolumeKg", 2400.0),
        completedAtMs = o.optLong("completedAtMs"),
        notes = o.optString("notes")
    )

    private fun nutritionToJson(n: NutritionLog) = JSONObject().apply {
        put("id", n.id)
        put("userId", n.userId)
        put("dateKey", n.dateKey)
        put("mealType", n.mealType)
        put("mealName", n.mealName)
        put("calories", n.calories)
        put("proteinG", n.proteinG)
        put("carbsG", n.carbsG)
        put("fatG", n.fatG)
        put("waterMl", n.waterMl)
        put("favorite", n.favorite)
    }

    private fun jsonToNutrition(o: JSONObject) = NutritionLog(
        id = o.optString("id"),
        userId = o.optString("userId", userId),
        dateKey = o.optString("dateKey"),
        mealType = o.optString("mealType", "breakfast"),
        mealName = o.optString("mealName"),
        calories = o.optInt("calories"),
        proteinG = o.optInt("proteinG"),
        carbsG = o.optInt("carbsG"),
        fatG = o.optInt("fatG"),
        waterMl = o.optInt("waterMl"),
        favorite = o.optBoolean("favorite")
    )

    private fun weeklyPlanToJson(plan: WeeklyPlan) = JSONObject().apply {
        put("id", plan.id)
        put("userId", plan.userId)
        put("title", plan.title)
        put("goalSummary", plan.goalSummary)
        put("generatedByAi", plan.generatedByAi)
        put("days", JSONArray(plan.days.map { d ->
            JSONObject().apply {
                put("dayIndex", d.dayIndex)
                put("dayNameEn", d.dayNameEn)
                put("dayNameFa", d.dayNameFa)
                put("focusEn", d.focusEn)
                put("focusFa", d.focusFa)
                put("restDay", d.restDay)
                put("estimatedCalories", d.estimatedCalories)
                put("durationMinutes", d.durationMinutes)
                put("exercises", JSONArray(d.exercises.map { ex ->
                    JSONObject().apply {
                        put("exerciseId", ex.exerciseId)
                        put("nameEn", ex.nameEn)
                        put("nameFa", ex.nameFa)
                        put("muscleGroup", ex.muscleGroup)
                        put("sets", ex.sets)
                        put("reps", ex.reps)
                        put("restSeconds", ex.restSeconds)
                    }
                }))
            }
        }))
    }

    private fun jsonToWeeklyPlan(o: JSONObject): WeeklyPlan {
        val daysArr = o.optJSONArray("days") ?: JSONArray()
        val days = (0 until daysArr.length()).mapNotNull { i ->
            val d = daysArr.optJSONObject(i) ?: return@mapNotNull null
            val exArr = d.optJSONArray("exercises") ?: JSONArray()
            val exercises = (0 until exArr.length()).mapNotNull { j ->
                val ex = exArr.optJSONObject(j) ?: return@mapNotNull null
                PlanExercise(
                    exerciseId = ex.optString("exerciseId"),
                    nameEn = ex.optString("nameEn"),
                    nameFa = ex.optString("nameFa"),
                    muscleGroup = ex.optString("muscleGroup"),
                    sets = ex.optInt("sets", 3),
                    reps = ex.optString("reps", "10-12"),
                    restSeconds = ex.optInt("restSeconds", 75)
                )
            }
            PlanDay(
                dayIndex = d.optInt("dayIndex"),
                dayNameEn = d.optString("dayNameEn"),
                dayNameFa = d.optString("dayNameFa"),
                focusEn = d.optString("focusEn"),
                focusFa = d.optString("focusFa"),
                restDay = d.optBoolean("restDay"),
                estimatedCalories = d.optInt("estimatedCalories", 320),
                durationMinutes = d.optInt("durationMinutes", 45),
                exercises = exercises
            )
        }
        return WeeklyPlan(
            id = o.optString("id", "current"),
            userId = o.optString("userId", userId),
            title = o.optString("title"),
            goalSummary = o.optString("goalSummary"),
            days = days,
            generatedByAi = o.optBoolean("generatedByAi")
        )
    }

    private fun mealPlanToJson(plan: MealPlan) = JSONObject().apply {
        put("id", plan.id)
        put("userId", plan.userId)
        put("dietCategory", plan.dietCategory)
        put("dailyCalories", plan.dailyCalories)
        put("proteinG", plan.proteinG)
        put("carbsG", plan.carbsG)
        put("fatG", plan.fatG)
        put("generatedByAi", plan.generatedByAi)
        put("groceryList", JSONArray(plan.groceryList))
        put("meals", JSONArray(plan.meals.map { m ->
            JSONObject().apply {
                put("mealType", m.mealType)
                put("nameEn", m.nameEn)
                put("nameFa", m.nameFa)
                put("calories", m.calories)
                put("proteinG", m.proteinG)
                put("carbsG", m.carbsG)
                put("fatG", m.fatG)
                put("cookingMinutes", m.cookingMinutes)
                put("ingredients", JSONArray(m.ingredients))
                put("steps", JSONArray(m.steps))
                put("substitutions", JSONArray(m.substitutions))
            }
        }))
    }

    private fun jsonToMealPlan(o: JSONObject): MealPlan {
        val mealsArr = o.optJSONArray("meals") ?: JSONArray()
        val meals = (0 until mealsArr.length()).mapNotNull { i ->
            val m = mealsArr.optJSONObject(i) ?: return@mapNotNull null
            PlannedMeal(
                mealType = m.optString("mealType", "breakfast"),
                nameEn = m.optString("nameEn"),
                nameFa = m.optString("nameFa"),
                calories = m.optInt("calories", 400),
                proteinG = m.optInt("proteinG", 30),
                carbsG = m.optInt("carbsG", 40),
                fatG = m.optInt("fatG", 12),
                cookingMinutes = m.optInt("cookingMinutes", 15),
                ingredients = jsonArrayToStringList(m.optJSONArray("ingredients")),
                steps = jsonArrayToStringList(m.optJSONArray("steps")),
                substitutions = jsonArrayToStringList(m.optJSONArray("substitutions"))
            )
        }
        return MealPlan(
            id = o.optString("id", "current"),
            userId = o.optString("userId", userId),
            dietCategory = o.optString("dietCategory", "balanced"),
            dailyCalories = o.optInt("dailyCalories", 2100),
            proteinG = o.optInt("proteinG", 150),
            carbsG = o.optInt("carbsG", 220),
            fatG = o.optInt("fatG", 65),
            meals = meals,
            groceryList = jsonArrayToStringList(o.optJSONArray("groceryList")),
            generatedByAi = o.optBoolean("generatedByAi")
        )
    }

    private fun reminderToJson(r: ReminderConfig) = JSONObject().apply {
        put("id", r.id)
        put("userId", r.userId)
        put("reminderType", r.reminderType)
        put("title", r.title)
        put("hour", r.hour)
        put("minute", r.minute)
        put("enabled", r.enabled)
    }

    private fun jsonToReminder(o: JSONObject) = ReminderConfig(
        id = o.optString("id"),
        userId = o.optString("userId", userId),
        reminderType = o.optString("reminderType", "workout"),
        title = o.optString("title"),
        hour = o.optInt("hour", 8),
        minute = o.optInt("minute", 0),
        enabled = o.optBoolean("enabled", true)
    )

    private fun coachMsgToJson(m: CoachMessage) = JSONObject().apply {
        put("id", m.id)
        put("userId", m.userId)
        put("role", m.role)
        put("text", m.text)
        put("createdAtMs", m.createdAt?.toDate()?.time ?: System.currentTimeMillis())
    }

    private fun jsonToCoachMsg(o: JSONObject) = CoachMessage(
        id = o.optString("id"),
        userId = o.optString("userId", userId),
        role = o.optString("role", "user"),
        text = o.optString("text"),
        createdAt = Timestamp(Date(o.optLong("createdAtMs", System.currentTimeMillis())))
    )

    private fun jsonArrayToStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { idx ->
            arr.optString(idx).takeIf { it.isNotEmpty() }
        }
    }
}
