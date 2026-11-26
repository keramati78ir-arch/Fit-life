package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FitLifeAiService
import com.example.data.FitLifeCatalog
import com.example.data.FitLifeDataSource
import com.example.data.PreferencesStore
import com.example.domain.BodyMetricsCalculator
import com.example.domain.SmartBodyMetrics
import com.example.model.AiRecipeResult
import com.example.model.CatalogExercise
import com.example.model.CatalogMeal
import com.example.model.CatalogProgram
import com.example.model.CoachMessage
import com.example.model.MealPlan
import com.example.model.MeasurementLog
import com.example.model.NutritionLog
import com.example.model.PlanDay
import com.example.model.PlanExercise
import com.example.model.ReminderConfig
import com.example.model.UserProfile
import com.example.model.WeeklyPlan
import com.example.model.WorkoutLog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val VM_TAG = "FitLifeVM"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ActiveSetProgress(
    val setNumber: Int,
    val weightKg: Double = 20.0,
    val repsDone: Int = 10,
    val completed: Boolean = false
)

data class ActiveExerciseState(
    val planExercise: PlanExercise,
    val sets: List<ActiveSetProgress>
)

data class ActiveWorkoutState(
    val title: String,
    val category: String,
    val planDayId: String = "",
    val exercises: List<ActiveExerciseState>,
    val currentExerciseIndex: Int = 0,
    val elapsedSeconds: Int = 0,
    val restSecondsRemaining: Int = 0,
    val isPaused: Boolean = false,
    val estimatedCalories: Int = 320
) {
    val totalSets: Int get() = exercises.sumOf { it.sets.size }
    val completedSets: Int get() = exercises.sumOf { ex -> ex.sets.count { it.completed } }
    val completionPercent: Int get() = if (totalSets == 0) 0 else (completedSets * 100) / totalSets
    val totalVolumeKg: Double get() = exercises.sumOf { ex ->
        ex.sets.filter { it.completed }.sumOf { it.weightKg * it.repsDone }
    }
}

class FitLifeViewModel(
    private val repository: FitLifeDataSource,
    private val aiService: FitLifeAiService,
    private val preferencesStore: PreferencesStore,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserDisplayName: String
) : ViewModel() {

    val languageState: StateFlow<String> = preferencesStore.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "fa")

    val themeModeState: StateFlow<String> = preferencesStore.themeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "dark")

    val voiceCoachEnabledState: StateFlow<Boolean> = preferencesStore.voiceCoachFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val groceryCheckedState: StateFlow<Set<String>> = preferencesStore.groceryCheckedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { emit(UiState.Error(unwrapFirestoreMessage(it, "Failed to load profile"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bodyMetricsState: StateFlow<SmartBodyMetrics> = profileState
        .map { state ->
            val profile = (state as? UiState.Success)?.data ?: UserProfile(
                userId = currentUserId,
                email = currentUserEmail,
                fullName = currentUserDisplayName
            )
            BodyMetricsCalculator.calculate(profile)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            BodyMetricsCalculator.calculate(UserProfile())
        )

    val measurementsState: StateFlow<UiState<List<MeasurementLog>>> = repository.observeMeasurements(currentUserId)
        .map<List<MeasurementLog>, UiState<List<MeasurementLog>>> { UiState.Success(it) }
        .catch { emit(UiState.Error(unwrapFirestoreMessage(it, "Failed to load measurements"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val workoutLogsState: StateFlow<UiState<List<WorkoutLog>>> = repository.observeWorkoutLogs(currentUserId)
        .map<List<WorkoutLog>, UiState<List<WorkoutLog>>> { UiState.Success(it) }
        .catch { emit(UiState.Error(unwrapFirestoreMessage(it, "Failed to load workout logs"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val nutritionLogsState: StateFlow<UiState<List<NutritionLog>>> = repository.observeNutritionLogs(currentUserId)
        .map<List<NutritionLog>, UiState<List<NutritionLog>>> { UiState.Success(it) }
        .catch { emit(UiState.Error(unwrapFirestoreMessage(it, "Failed to load nutrition logs"))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val weeklyPlanState: StateFlow<WeeklyPlan> = combine(
        repository.observeWeeklyPlans(currentUserId).catch { emit(emptyList()) },
        profileState
    ) { plans, profState ->
        val profile = (profState as? UiState.Success)?.data ?: UserProfile()
        plans.firstOrNull() ?: FitLifeCatalog.buildDefaultWeeklyPlan(profile)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        FitLifeCatalog.buildDefaultWeeklyPlan(UserProfile())
    )

    val mealPlanState: StateFlow<MealPlan> = combine(
        repository.observeMealPlans(currentUserId).catch { emit(emptyList()) },
        bodyMetricsState
    ) { plans, metrics ->
        plans.firstOrNull() ?: FitLifeCatalog.buildDefaultMealPlan(metrics, "balanced")
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        FitLifeCatalog.buildDefaultMealPlan(BodyMetricsCalculator.calculate(UserProfile()), "balanced")
    )

    val remindersState: StateFlow<List<ReminderConfig>> = repository.observeReminders(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val coachMessagesState: StateFlow<List<CoachMessage>> = repository.observeCoachMessages(currentUserId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val catalogExercisesState: StateFlow<List<CatalogExercise>> = repository.observeCatalogExercises()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val catalogProgramsState: StateFlow<List<CatalogProgram>> = repository.observeCatalogPrograms()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val catalogMealsState: StateFlow<List<CatalogMeal>> = repository.observeCatalogMeals()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val adminUsers: StateFlow<List<UserProfile>> = _adminUsers.asStateFlow()

    private val _aiWeeklyLoading = MutableStateFlow(false)
    val aiWeeklyLoading: StateFlow<Boolean> = _aiWeeklyLoading.asStateFlow()

    private val _aiMealLoading = MutableStateFlow(false)
    val aiMealLoading: StateFlow<Boolean> = _aiMealLoading.asStateFlow()

    private val _aiRecipesState = MutableStateFlow<UiState<List<AiRecipeResult>>?>(null)
    val aiRecipesState: StateFlow<UiState<List<AiRecipeResult>>?> = _aiRecipesState.asStateFlow()

    private val _coachStreamingText = MutableStateFlow<String?>(null)
    val coachStreamingText: StateFlow<String?> = _coachStreamingText.asStateFlow()

    private val _coachError = MutableStateFlow<String?>(null)
    val coachError: StateFlow<String?> = _coachError.asStateFlow()

    private var lastCoachQuestion: String? = null

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _exportedJson = MutableStateFlow<String?>(null)
    val exportedJson: StateFlow<String?> = _exportedJson.asStateFlow()

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private val _savingProfile = MutableStateFlow(false)
    val savingProfile: StateFlow<Boolean> = _savingProfile.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            _isAdmin.value = repository.checkIsAdmin(currentUserId)
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun clearExportedJson() {
        _exportedJson.value = null
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            preferencesStore.setLanguage(lang)
            repository.updateLanguageAndTheme(lang, themeModeState.value)
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            preferencesStore.setThemeMode(mode)
            repository.updateLanguageAndTheme(languageState.value, mode)
        }
    }

    fun setVoiceCoachEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setVoiceCoachEnabled(enabled)
        }
    }

    fun toggleGroceryItem(item: String) {
        viewModelScope.launch {
            preferencesStore.toggleGroceryItem(item)
        }
    }

    fun saveProfile(profile: UserProfile, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            _savingProfile.value = true
            try {
                val enriched = profile.copy(
                    userId = currentUserId,
                    email = currentUserEmail.ifBlank { profile.email },
                    preferredLanguage = languageState.value,
                    themeMode = themeModeState.value,
                    onboardingCompleted = true
                )
                repository.saveProfile(enriched)
                    .onSuccess {
                        // Record initial measurement snapshot if measurements list is empty
                        val currMeasurements = (measurementsState.value as? UiState.Success)?.data.orEmpty()
                        if (currMeasurements.isEmpty()) {
                            val metrics = BodyMetricsCalculator.calculate(enriched)
                            repository.addMeasurement(
                                MeasurementLog(
                                    userId = currentUserId,
                                    recordedAtMs = System.currentTimeMillis(),
                                    weightKg = enriched.currentWeightKg,
                                    heightCm = enriched.heightCm,
                                    waistCm = enriched.waistCm,
                                    abdomenCm = enriched.abdomenCm,
                                    chestCm = enriched.chestCm,
                                    armCm = enriched.armCm,
                                    thighCm = enriched.thighCm,
                                    hipCm = enriched.hipCm,
                                    bodyFatPct = metrics.estimatedBodyFatPct ?: 0.0,
                                    notes = "Initial baseline"
                                )
                            )
                        }
                        onSaved()
                    }
                    .onFailure {
                        _statusBanner.value = it.localizedMessage ?: "Failed to save profile"
                    }
            } finally {
                _savingProfile.value = false
            }
        }
    }

    fun generateAiWeeklyPlan() {
        viewModelScope.launch {
            val profile = (profileState.value as? UiState.Success)?.data ?: UserProfile(
                userId = currentUserId,
                email = currentUserEmail,
                fullName = currentUserDisplayName
            )
            val metrics = bodyMetricsState.value
            val isPersian = languageState.value == "fa"
            _aiWeeklyLoading.value = true
            aiService.generateWeeklyPlan(profile, metrics, isPersian)
                .onSuccess { plan ->
                    repository.saveWeeklyPlan(plan)
                        .onFailure { _statusBanner.value = it.localizedMessage }
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "AI plan generation failed"
                }
            _aiWeeklyLoading.value = false
        }
    }

    fun swapPlanExercise(dayIndex: Int, exercisePosition: Int, replacementId: String) {
        viewModelScope.launch {
            val replacement = FitLifeCatalog.exercises.find { it.id == replacementId } ?: return@launch
            val currentPlan = weeklyPlanState.value
            val updatedDays = currentPlan.days.map { day ->
                if (day.dayIndex != dayIndex) day
                else {
                    val updatedExercises = day.exercises.mapIndexed { idx, ex ->
                        if (idx != exercisePosition) ex
                        else PlanExercise(
                            exerciseId = replacement.id,
                            nameEn = replacement.nameEn,
                            nameFa = replacement.nameFa,
                            muscleGroup = replacement.category,
                            sets = replacement.sets,
                            reps = replacement.reps,
                            restSeconds = replacement.restSeconds
                        )
                    }
                    day.copy(exercises = updatedExercises)
                }
            }
            repository.saveWeeklyPlan(currentPlan.copy(days = updatedDays))
        }
    }

    fun generateAiMealPlan(dietCategory: String) {
        viewModelScope.launch {
            val profile = (profileState.value as? UiState.Success)?.data ?: UserProfile(
                userId = currentUserId,
                email = currentUserEmail,
                fullName = currentUserDisplayName
            )
            val metrics = bodyMetricsState.value
            val isPersian = languageState.value == "fa"
            _aiMealLoading.value = true
            aiService.generateMealPlan(profile, metrics, dietCategory, isPersian)
                .onSuccess { plan ->
                    repository.saveMealPlan(plan)
                        .onFailure { _statusBanner.value = it.localizedMessage }
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "AI meal plan generation failed"
                }
            _aiMealLoading.value = false
        }
    }

    fun findRecipes(ingredients: String) {
        if (ingredients.isBlank()) return
        viewModelScope.launch {
            val profile = (profileState.value as? UiState.Success)?.data ?: UserProfile()
            val metrics = bodyMetricsState.value
            val isPersian = languageState.value == "fa"
            _aiRecipesState.value = UiState.Loading
            aiService.findRecipesFromIngredients(ingredients, profile, metrics, isPersian)
                .onSuccess { recipes -> _aiRecipesState.value = UiState.Success(recipes) }
                .onFailure { err -> _aiRecipesState.value = UiState.Error(err.localizedMessage ?: "Recipe search failed") }
        }
    }

    fun logMeal(mealType: String, name: String, calories: Int, protein: Int, carbs: Int, fat: Int) {
        viewModelScope.launch {
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            repository.addNutritionLog(
                NutritionLog(
                    userId = currentUserId,
                    dateKey = todayKey,
                    mealType = mealType,
                    mealName = name,
                    calories = calories,
                    proteinG = protein,
                    carbsG = carbs,
                    fatG = fat,
                    waterMl = 0,
                    favorite = false
                )
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun logWater(amountMl: Int) {
        viewModelScope.launch {
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            repository.addNutritionLog(
                NutritionLog(
                    userId = currentUserId,
                    dateKey = todayKey,
                    mealType = "water",
                    mealName = "Water Intake",
                    calories = 0,
                    proteinG = 0,
                    carbsG = 0,
                    fatG = 0,
                    waterMl = amountMl,
                    favorite = false
                )
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun toggleFavoriteMeal(logId: String, favorite: Boolean) {
        viewModelScope.launch {
            repository.toggleNutritionFavorite(logId, favorite)
        }
    }

    fun logMeasurement(log: MeasurementLog) {
        viewModelScope.launch {
            val profile = (profileState.value as? UiState.Success)?.data
            val bodyFat = if (profile != null) {
                BodyMetricsCalculator.calculate(
                    profile.copy(
                        currentWeightKg = log.weightKg,
                        waistCm = if (log.waistCm > 0) log.waistCm else profile.waistCm,
                        abdomenCm = if (log.abdomenCm > 0) log.abdomenCm else profile.abdomenCm,
                        hipCm = if (log.hipCm > 0) log.hipCm else profile.hipCm
                    )
                ).estimatedBodyFatPct ?: 0.0
            } else 0.0

            repository.addMeasurement(
                log.copy(
                    userId = currentUserId,
                    recordedAtMs = System.currentTimeMillis(),
                    bodyFatPct = bodyFat
                )
            ).onSuccess {
                if (profile != null) {
                    repository.saveProfile(
                        profile.copy(
                            currentWeightKg = log.weightKg,
                            waistCm = if (log.waistCm > 0) log.waistCm else profile.waistCm,
                            abdomenCm = if (log.abdomenCm > 0) log.abdomenCm else profile.abdomenCm,
                            chestCm = if (log.chestCm > 0) log.chestCm else profile.chestCm,
                            armCm = if (log.armCm > 0) log.armCm else profile.armCm,
                            thighCm = if (log.thighCm > 0) log.thighCm else profile.thighCm,
                            hipCm = if (log.hipCm > 0) log.hipCm else profile.hipCm
                        )
                    )
                }
            }.onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun logCardioSession(title: String, durationMin: Int, calories: Int) {
        viewModelScope.launch {
            repository.addWorkoutLog(
                WorkoutLog(
                    userId = currentUserId,
                    title = title,
                    category = "cardio",
                    durationMinutes = durationMin,
                    caloriesBurned = calories,
                    completionPercent = 100,
                    completedSets = 1,
                    totalSets = 1,
                    totalVolumeKg = 0.0,
                    completedAtMs = System.currentTimeMillis()
                )
            ).onSuccess {
                awardXp(45)
            }.onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    // Active Workout Player Controls
    fun startDayWorkout(day: PlanDay) {
        val exercises = day.exercises.ifEmpty {
            listOf(
                PlanExercise("fullbody_burpee_kb", "Active Recovery Mobility", "کشش و ریکاوری فعال", "Full Body", 3, "12", 45)
            )
        }
        startWorkoutSession(
            title = if (languageState.value == "fa") day.focusFa else day.focusEn,
            category = "bodybuilding",
            planDayId = "day_${day.dayIndex}",
            exercises = exercises,
            estimatedCalories = day.estimatedCalories
        )
    }

    fun startWorkoutSession(
        title: String,
        category: String,
        planDayId: String = "",
        exercises: List<PlanExercise>,
        estimatedCalories: Int
    ) {
        val activeExercises = exercises.map { ex ->
            val setCount = ex.sets.coerceIn(1, 8)
            val repNum = ex.reps.filter { it.isDigit() }.take(2).toIntOrNull() ?: 10
            ActiveExerciseState(
                planExercise = ex,
                sets = (1..setCount).map { idx ->
                    ActiveSetProgress(setNumber = idx, weightKg = 20.0, repsDone = repNum, completed = false)
                }
            )
        }
        _activeWorkout.value = ActiveWorkoutState(
            title = title,
            category = category,
            planDayId = planDayId,
            exercises = activeExercises,
            estimatedCalories = estimatedCalories
        )
        startTicker()
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeWorkout.value ?: break
                if (!current.isPaused) {
                    val nextRest = (current.restSecondsRemaining - 1).coerceAtLeast(0)
                    _activeWorkout.value = current.copy(
                        elapsedSeconds = current.elapsedSeconds + 1,
                        restSecondsRemaining = nextRest
                    )
                }
            }
        }
    }

    fun toggleWorkoutPause() {
        _activeWorkout.value = _activeWorkout.value?.let { it.copy(isPaused = !it.isPaused) }
    }

    fun skipRestTimer() {
        _activeWorkout.value = _activeWorkout.value?.let { it.copy(restSecondsRemaining = 0) }
    }

    fun selectActiveExercise(index: Int) {
        _activeWorkout.value = _activeWorkout.value?.let {
            it.copy(currentExerciseIndex = index.coerceIn(0, (it.exercises.size - 1).coerceAtLeast(0)))
        }
    }

    fun updateSetWeightReps(exerciseIdx: Int, setIdx: Int, weightKg: Double, reps: Int) {
        val current = _activeWorkout.value ?: return
        val updated = current.exercises.mapIndexed { eIdx, ex ->
            if (eIdx != exerciseIdx) ex
            else ex.copy(
                sets = ex.sets.mapIndexed { sIdx, s ->
                    if (sIdx != setIdx) s else s.copy(weightKg = weightKg, repsDone = reps)
                }
            )
        }
        _activeWorkout.value = current.copy(exercises = updated)
    }

    fun toggleSetComplete(exerciseIdx: Int, setIdx: Int): Int {
        val current = _activeWorkout.value ?: return 0
        var startedRest = 0
        val updated = current.exercises.mapIndexed { eIdx, ex ->
            if (eIdx != exerciseIdx) ex
            else {
                ex.copy(
                    sets = ex.sets.mapIndexed { sIdx, s ->
                        if (sIdx != setIdx) s
                        else {
                            val nowDone = !s.completed
                            if (nowDone) startedRest = ex.planExercise.restSeconds
                            s.copy(completed = nowDone)
                        }
                    }
                )
            }
        }
        _activeWorkout.value = current.copy(
            exercises = updated,
            restSecondsRemaining = if (startedRest > 0) startedRest else current.restSecondsRemaining
        )
        return startedRest
    }

    fun finishActiveWorkout(onFinished: () -> Unit) {
        val session = _activeWorkout.value ?: return
        timerJob?.cancel()
        _activeWorkout.value = null
        viewModelScope.launch {
            val mins = (session.elapsedSeconds / 60).coerceAtLeast(1)
            val pct = session.completionPercent.coerceAtLeast(10)
            val burned = (session.estimatedCalories * (pct / 100.0)).toInt().coerceAtLeast(30)
            repository.addWorkoutLog(
                WorkoutLog(
                    userId = currentUserId,
                    planDayId = session.planDayId,
                    title = session.title,
                    category = session.category,
                    durationMinutes = mins,
                    caloriesBurned = burned,
                    completionPercent = pct,
                    completedSets = session.completedSets,
                    totalSets = session.totalSets,
                    totalVolumeKg = session.totalVolumeKg,
                    completedAtMs = System.currentTimeMillis()
                )
            ).onSuccess {
                awardXp(60 + (pct / 2))
            }
            onFinished()
        }
    }

    fun discardActiveWorkout() {
        timerJob?.cancel()
        _activeWorkout.value = null
    }

    private suspend fun awardXp(points: Int) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        repository.saveProfile(
            profile.copy(
                xpPoints = profile.xpPoints + points,
                currentStreak = (profile.currentStreak + 1).coerceAtLeast(1)
            )
        )
    }

    // AI Coach Chat
    fun clearCoachError() {
        _coachError.value = null
    }

    fun retryLastCoachMessage() {
        val question = lastCoachQuestion ?: return
        val existing = coachMessagesState.value
        val alreadyPersisted = existing.lastOrNull()?.let { it.role == "user" && it.text == question } == true
        sendCoachMessageInternal(question, persistUserMessage = !alreadyPersisted)
    }

    fun sendCoachMessage(question: String) {
        val clean = question.trim()
        if (clean.isBlank()) return
        sendCoachMessageInternal(clean, persistUserMessage = true)
    }

    private fun sendCoachMessageInternal(clean: String, persistUserMessage: Boolean) {
        viewModelScope.launch {
            _coachError.value = null
            lastCoachQuestion = clean
            if (persistUserMessage) {
                repository.addCoachMessage("user", clean)
            }
            val profile = (profileState.value as? UiState.Success)?.data ?: UserProfile(
                userId = currentUserId,
                email = currentUserEmail,
                fullName = currentUserDisplayName
            )
            val metrics = bodyMetricsState.value
            val weeklyPlan = weeklyPlanState.value
            val mealPlan = mealPlanState.value
            val recentWorkouts = (workoutLogsState.value as? UiState.Success)?.data.orEmpty()
            val history = coachMessagesState.value
            val isPersian = languageState.value == "fa"

            _coachStreamingText.value = ""
            var finalReply = ""
            try {
                aiService.streamCoachReply(
                    profile = profile,
                    metrics = metrics,
                    weeklyPlan = weeklyPlan,
                    mealPlan = mealPlan,
                    recentWorkouts = recentWorkouts,
                    history = history,
                    userQuestion = clean,
                    isPersian = isPersian
                ).collect { chunkText ->
                    finalReply = chunkText
                    _coachStreamingText.value = chunkText
                }
                if (finalReply.isNotBlank()) {
                    repository.addCoachMessage("model", finalReply)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Coach stream error", e)
                val fallback = if (isPersian) {
                    "خطا در دریافت پاسخ از مربی هوشمند. لطفاً اتصال اینترنت را بررسی کرده و دوباره تلاش کنید."
                } else {
                    "AI Coach could not respond right now. Please check your connection and try again."
                }
                _coachError.value = e.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
            } finally {
                _coachStreamingText.value = null
            }
        }
    }

    fun clearCoachHistory() {
        _coachError.value = null
        lastCoachQuestion = null
        viewModelScope.launch { repository.clearCoachMessages() }
    }

    // Reminders
    fun saveReminder(reminder: ReminderConfig) {
        viewModelScope.launch {
            repository.saveReminder(reminder.copy(userId = currentUserId))
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    // Admin CMS
    fun loadAdminUsers() {
        viewModelScope.launch {
            repository.fetchAllUsersForAdmin()
                .onSuccess { _adminUsers.value = it }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun adminSaveExercise(exercise: CatalogExercise) {
        viewModelScope.launch {
            repository.adminSaveExercise(exercise)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun adminDeleteExercise(id: String) {
        viewModelScope.launch { repository.adminDeleteExercise(id) }
    }

    fun adminSaveProgram(program: CatalogProgram) {
        viewModelScope.launch {
            repository.adminSaveProgram(program)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun adminDeleteProgram(id: String) {
        viewModelScope.launch { repository.adminDeleteProgram(id) }
    }

    fun adminSaveMeal(meal: CatalogMeal) {
        viewModelScope.launch {
            repository.adminSaveMeal(meal)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun adminDeleteMeal(id: String) {
        viewModelScope.launch { repository.adminDeleteMeal(id) }
    }

    fun exportUserData() {
        viewModelScope.launch {
            repository.exportUserDataJson(currentUserId)
                .onSuccess { _exportedJson.value = it }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun deleteAccountAndData(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAllUserData(currentUserId)
                .onSuccess { onDeleted() }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    private fun unwrapFirestoreMessage(error: Throwable, fallback: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(VM_TAG, fallback, root)
        return root.message ?: fallback
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
