package com.example.data

import com.example.firebase.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class FitLifeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : FitLifeDataSource {
    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    override suspend fun checkIsAdmin(uid: String): Boolean {
        val current = auth.currentUser
        if (current != null && current.email == BOOTSTRAPPED_ADMIN_EMAIL && current.isEmailVerified) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(uid).get().await()
            doc.exists()
        } catch (_: Exception) {
            false
        }
    }

    override fun observeProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .catch { error ->
                unwrapAndLog(error, OperationType.GET, "users/$userId", userId)
            }

    override fun observeMeasurements(userId: String): Flow<List<MeasurementLog>> =
        db.collection("users").document(userId).collection("measurement_logs")
            .orderBy("recordedAtMs", Query.Direction.DESCENDING)
            .snapshots()
            .map { it.toObjects(MeasurementLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                unwrapAndLog(error, OperationType.LIST, "users/$userId/measurement_logs", userId)
            }

    override fun observeWorkoutLogs(userId: String): Flow<List<WorkoutLog>> =
        db.collection("users").document(userId).collection("workout_logs")
            .orderBy("completedAtMs", Query.Direction.DESCENDING)
            .snapshots()
            .map { it.toObjects(WorkoutLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                unwrapAndLog(error, OperationType.LIST, "users/$userId/workout_logs", userId)
            }

    override fun observeNutritionLogs(userId: String): Flow<List<NutritionLog>> =
        db.collection("users").document(userId).collection("nutrition_logs")
            .snapshots()
            .map { it.toObjects(NutritionLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                unwrapAndLog(error, OperationType.LIST, "users/$userId/nutrition_logs", userId)
            }

    override fun observeWeeklyPlans(userId: String): Flow<List<WeeklyPlan>> =
        db.collection("users").document(userId).collection("weekly_plans")
            .snapshots()
            .map { it.toObjects(WeeklyPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                unwrapAndLog(error, OperationType.LIST, "users/$userId/weekly_plans", userId)
            }

    override fun observeMealPlans(userId: String): Flow<List<MealPlan>> =
        db.collection("users").document(userId).collection("meal_plans")
            .snapshots()
            .map { it.toObjects(MealPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                unwrapAndLog(error, OperationType.LIST, "users/$userId/meal_plans", userId)
            }

    override fun observeReminders(userId: String): Flow<List<ReminderConfig>> =
        db.collection("users").document(userId).collection("reminders")
            .snapshots()
            .map { it.toObjects(ReminderConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                unwrapAndLog(error, OperationType.LIST, "users/$userId/reminders", userId)
            }

    override fun observeCoachMessages(userId: String): Flow<List<CoachMessage>> =
        db.collection("users").document(userId).collection("coach_messages")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CoachMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
            }
            .catch { error ->
                unwrapAndLog(error, OperationType.LIST, "users/$userId/coach_messages", userId)
            }

    override fun observeCatalogExercises(): Flow<List<CatalogExercise>> =
        db.collection("catalog_exercises")
            .snapshots()
            .map { it.toObjects(CatalogExercise::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                unwrapAndLog(error, OperationType.LIST, "catalog_exercises", auth.currentUser?.uid)
            }

    override fun observeCatalogPrograms(): Flow<List<CatalogProgram>> =
        db.collection("catalog_programs")
            .snapshots()
            .map { it.toObjects(CatalogProgram::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                unwrapAndLog(error, OperationType.LIST, "catalog_programs", auth.currentUser?.uid)
            }

    override fun observeCatalogMeals(): Flow<List<CatalogMeal>> =
        db.collection("catalog_meals")
            .snapshots()
            .map { it.toObjects(CatalogMeal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                unwrapAndLog(error, OperationType.LIST, "catalog_meals", auth.currentUser?.uid)
            }

    override suspend fun fetchAllUsersForAdmin(): Result<List<UserProfile>> = try {
        requireUserId()
        val snap = db.collection("users").get().await()
        Result.success(snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "users")
        Result.failure(e)
    }

    override suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(profile.toUpdateMap()).await()
            } else {
                ref.set(profile.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateLanguageAndTheme(language: String, themeMode: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "preferredLanguage" to if (language == "fa") "fa" else "en",
                        "themeMode" to if (themeMode in listOf("dark", "light", "system")) themeMode else "dark",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun addMeasurement(log: MeasurementLog): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/measurement_logs"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("measurement_logs").document()
            docPath = ref.path
            ref.set(log.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun addWorkoutLog(log: WorkoutLog): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/workout_logs"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("workout_logs").document()
            docPath = ref.path
            ref.set(log.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun addNutritionLog(log: NutritionLog): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/nutrition_logs"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("nutrition_logs").document()
            docPath = ref.path
            ref.set(log.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun toggleNutritionFavorite(logId: String, favorite: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/nutrition_logs/$logId"
        return try {
            val uid = requireUserId()
            require(logId.isNotBlank())
            val ref = db.collection("users").document(uid).collection("nutrition_logs").document(logId)
            docPath = ref.path
            ref.update(mapOf("favorite" to favorite, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun saveWeeklyPlan(plan: WeeklyPlan): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/weekly_plans/current"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("weekly_plans").document("current")
            docPath = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "title" to plan.title.ifBlank { "Weekly Plan" }.take(160),
                        "goalSummary" to plan.goalSummary.ifBlank { "Personalized split" }.take(500),
                        "days" to plan.days.take(7).map { it.toMap() },
                        "generatedByAi" to plan.generatedByAi,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(plan.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun saveMealPlan(plan: MealPlan): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/meal_plans/current"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("meal_plans").document("current")
            docPath = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "dietCategory" to plan.dietCategory.ifBlank { "balanced" }.take(80),
                        "dailyCalories" to plan.dailyCalories.coerceIn(1000, 8000),
                        "proteinG" to plan.proteinG.coerceIn(20, 600),
                        "carbsG" to plan.carbsG.coerceIn(20, 1200),
                        "fatG" to plan.fatG.coerceIn(15, 500),
                        "meals" to plan.meals.take(14).map { it.toMap() },
                        "groceryList" to plan.groceryList.take(60),
                        "generatedByAi" to plan.generatedByAi,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(plan.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun saveReminder(reminder: ReminderConfig): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reminders"
        return try {
            val uid = requireUserId()
            val docId = reminder.id.ifBlank { reminder.reminderType }
            val ref = db.collection("users").document(uid).collection("reminders").document(docId)
            docPath = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "reminderType" to reminder.reminderType.take(40),
                        "title" to reminder.title.take(120),
                        "hour" to reminder.hour.coerceIn(0, 23),
                        "minute" to reminder.minute.coerceIn(0, 59),
                        "enabled" to reminder.enabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(reminder.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun addCoachMessage(role: String, text: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/coach_messages"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("coach_messages").document()
            docPath = ref.path
            ref.set(CoachMessage(role = role, text = text).toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun clearCoachMessages(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/coach_messages"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("coach_messages")
            docPath = col.path
            val snap = col.get().await()
            snap.documents.forEach { it.reference.delete().await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // Admin CMS CRUD
    override suspend fun adminSaveExercise(exercise: CatalogExercise): Result<Unit> {
        val id = exercise.id.ifBlank { "ex_${System.currentTimeMillis()}" }
        val docPath = "catalog_exercises/$id"
        return try {
            requireUserId()
            db.collection("catalog_exercises").document(id).set(exercise.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun adminDeleteExercise(id: String): Result<Unit> = try {
        requireUserId()
        db.collection("catalog_exercises").document(id).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "catalog_exercises/$id")
        Result.failure(e)
    }

    override suspend fun adminSaveProgram(program: CatalogProgram): Result<Unit> {
        val id = program.id.ifBlank { "prog_${System.currentTimeMillis()}" }
        return try {
            requireUserId()
            db.collection("catalog_programs").document(id).set(program.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "catalog_programs/$id")
            Result.failure(e)
        }
    }

    override suspend fun adminDeleteProgram(id: String): Result<Unit> = try {
        requireUserId()
        db.collection("catalog_programs").document(id).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "catalog_programs/$id")
        Result.failure(e)
    }

    override suspend fun adminSaveMeal(meal: CatalogMeal): Result<Unit> {
        val id = meal.id.ifBlank { "meal_${System.currentTimeMillis()}" }
        return try {
            requireUserId()
            db.collection("catalog_meals").document(id).set(meal.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "catalog_meals/$id")
            Result.failure(e)
        }
    }

    override suspend fun adminDeleteMeal(id: String): Result<Unit> = try {
        requireUserId()
        db.collection("catalog_meals").document(id).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "catalog_meals/$id")
        Result.failure(e)
    }

    override suspend fun exportUserDataJson(userId: String): Result<String> = try {
        val uid = requireUserId()
        check(uid == userId)
        val userRef = db.collection("users").document(uid)
        val profile = userRef.get().await().data ?: emptyMap()
        val measurements = userRef.collection("measurement_logs").get().await().documents.map { it.data }
        val workouts = userRef.collection("workout_logs").get().await().documents.map { it.data }
        val nutrition = userRef.collection("nutrition_logs").get().await().documents.map { it.data }
        val json = JSONObject().apply {
            put("exportedAtMs", System.currentTimeMillis())
            put("profile", JSONObject(profile.mapValues { it.value?.toString() ?: "" }))
            put("measurements", JSONArray(measurements.map { JSONObject(it?.mapValues { e -> e.value?.toString() ?: "" } ?: emptyMap<String, Any>()) }))
            put("workouts", JSONArray(workouts.map { JSONObject(it?.mapValues { e -> e.value?.toString() ?: "" } ?: emptyMap<String, Any>()) }))
            put("nutrition", JSONArray(nutrition.map { JSONObject(it?.mapValues { e -> e.value?.toString() ?: "" } ?: emptyMap<String, Any>()) }))
        }.toString(2)
        Result.success(json)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "users/$userId")
        Result.failure(e)
    }

    override suspend fun deleteAllUserData(userId: String): Result<Unit> = try {
        val uid = requireUserId()
        check(uid == userId)
        val userRef = db.collection("users").document(uid)
        val subcollections = listOf(
            "measurement_logs", "workout_logs", "nutrition_logs",
            "weekly_plans", "meal_plans", "reminders", "coach_messages"
        )
        for (sub in subcollections) {
            val docs = userRef.collection(sub).get().await()
            docs.documents.forEach { it.reference.delete().await() }
        }
        userRef.delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "users/$userId")
        Result.failure(e)
    }

    private fun unwrapAndLog(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String?
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }
}
