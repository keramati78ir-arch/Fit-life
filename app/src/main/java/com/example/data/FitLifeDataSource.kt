package com.example.data

import com.example.model.CatalogExercise
import com.example.model.CatalogMeal
import com.example.model.CatalogProgram
import com.example.model.CoachMessage
import com.example.model.MealPlan
import com.example.model.MeasurementLog
import com.example.model.NutritionLog
import com.example.model.ReminderConfig
import com.example.model.UserProfile
import com.example.model.WeeklyPlan
import com.example.model.WorkoutLog
import kotlinx.coroutines.flow.Flow

interface FitLifeDataSource {
    suspend fun checkIsAdmin(uid: String): Boolean

    fun observeProfile(userId: String): Flow<UserProfile?>
    fun observeMeasurements(userId: String): Flow<List<MeasurementLog>>
    fun observeWorkoutLogs(userId: String): Flow<List<WorkoutLog>>
    fun observeNutritionLogs(userId: String): Flow<List<NutritionLog>>
    fun observeWeeklyPlans(userId: String): Flow<List<WeeklyPlan>>
    fun observeMealPlans(userId: String): Flow<List<MealPlan>>
    fun observeReminders(userId: String): Flow<List<ReminderConfig>>
    fun observeCoachMessages(userId: String): Flow<List<CoachMessage>>

    fun observeCatalogExercises(): Flow<List<CatalogExercise>>
    fun observeCatalogPrograms(): Flow<List<CatalogProgram>>
    fun observeCatalogMeals(): Flow<List<CatalogMeal>>

    suspend fun fetchAllUsersForAdmin(): Result<List<UserProfile>>
    suspend fun saveProfile(profile: UserProfile): Result<Unit>
    suspend fun updateLanguageAndTheme(language: String, themeMode: String): Result<Unit>
    suspend fun addMeasurement(log: MeasurementLog): Result<Unit>
    suspend fun addWorkoutLog(log: WorkoutLog): Result<Unit>
    suspend fun addNutritionLog(log: NutritionLog): Result<Unit>
    suspend fun toggleNutritionFavorite(logId: String, favorite: Boolean): Result<Unit>
    suspend fun saveWeeklyPlan(plan: WeeklyPlan): Result<Unit>
    suspend fun saveMealPlan(plan: MealPlan): Result<Unit>
    suspend fun saveReminder(reminder: ReminderConfig): Result<Unit>
    suspend fun addCoachMessage(role: String, text: String): Result<Unit>
    suspend fun clearCoachMessages(): Result<Unit>

    suspend fun adminSaveExercise(exercise: CatalogExercise): Result<Unit>
    suspend fun adminDeleteExercise(id: String): Result<Unit>
    suspend fun adminSaveProgram(program: CatalogProgram): Result<Unit>
    suspend fun adminDeleteProgram(id: String): Result<Unit>
    suspend fun adminSaveMeal(meal: CatalogMeal): Result<Unit>
    suspend fun adminDeleteMeal(id: String): Result<Unit>

    suspend fun exportUserDataJson(userId: String): Result<String>
    suspend fun deleteAllUserData(userId: String): Result<Unit>
}
