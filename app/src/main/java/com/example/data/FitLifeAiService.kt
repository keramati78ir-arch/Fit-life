package com.example.data

import android.util.Log
import com.example.domain.SmartBodyMetrics
import com.example.model.AiRecipeResult
import com.example.model.CoachMessage
import com.example.model.MealPlan
import com.example.model.PlanDay
import com.example.model.PlanExercise
import com.example.model.PlannedMeal
import com.example.model.UserProfile
import com.example.model.WeeklyPlan
import com.example.model.WorkoutLog
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "FitLifeAiService"
private const val AI_TIMEOUT_MS = 60_000L

class FitLifeAiService {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    private val weeklyPlanSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Short plan title"),
                "goalSummary" to Schema.string("One sentence summarizing the weekly plan"),
                "days" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "dayIndex" to Schema.integer("0 for Saturday through 6 for Friday"),
                            "dayNameEn" to Schema.string("English day name"),
                            "dayNameFa" to Schema.string("Persian day name"),
                            "focusEn" to Schema.string("English workout focus e.g. Chest & Triceps or Rest"),
                            "focusFa" to Schema.string("Persian workout focus"),
                            "restDay" to Schema.boolean("True if active recovery or rest day"),
                            "estimatedCalories" to Schema.integer("Estimated calories burned"),
                            "durationMinutes" to Schema.integer("Session duration in minutes"),
                            "exercises" to Schema.array(
                                items = Schema.obj(
                                    properties = mapOf(
                                        "nameEn" to Schema.string("English exercise name"),
                                        "nameFa" to Schema.string("Persian exercise name"),
                                        "muscleGroup" to Schema.string("Muscle group"),
                                        "sets" to Schema.integer("Number of sets"),
                                        "reps" to Schema.string("Repetition range e.g. 10-12"),
                                        "restSeconds" to Schema.integer("Rest interval in seconds")
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    }

    private val weeklyPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = weeklyPlanSchema
            }
        )
    }

    private val mealPlanSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "dailyCalories" to Schema.integer("Safe daily calorie target"),
                "proteinG" to Schema.integer("Daily protein grams"),
                "carbsG" to Schema.integer("Daily carbs grams"),
                "fatG" to Schema.integer("Daily fat grams"),
                "meals" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "mealType" to Schema.string("Breakfast, Morning Snack, Lunch, Afternoon Snack, Dinner, or Evening Snack"),
                            "nameEn" to Schema.string("English meal name"),
                            "nameFa" to Schema.string("Persian meal name"),
                            "calories" to Schema.integer("Meal calories"),
                            "proteinG" to Schema.integer("Protein grams"),
                            "carbsG" to Schema.integer("Carbs grams"),
                            "fatG" to Schema.integer("Fat grams"),
                            "cookingMinutes" to Schema.integer("Prep and cooking time in minutes"),
                            "ingredients" to Schema.array(Schema.string("Ingredient with exact quantity")),
                            "steps" to Schema.array(Schema.string("Preparation step")),
                            "substitutions" to Schema.array(Schema.string("Healthy food substitution"))
                        )
                    )
                ),
                "groceryList" to Schema.array(Schema.string("Grocery item for the week"))
            )
        )
    }

    private val mealPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = mealPlanSchema
            }
        )
    }

    private val recipeFinderSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "recipes" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "name" to Schema.string("Recipe title"),
                            "calories" to Schema.integer("Calories per serving"),
                            "proteinG" to Schema.integer("Protein grams"),
                            "carbsG" to Schema.integer("Carbs grams"),
                            "fatG" to Schema.integer("Fat grams"),
                            "cookingMinutes" to Schema.integer("Cooking minutes"),
                            "ingredients" to Schema.array(Schema.string("Exact ingredient quantities")),
                            "steps" to Schema.array(Schema.string("Step-by-step instructions"))
                        )
                    )
                )
            )
        )
    }

    private val recipeFinderModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = recipeFinderSchema
            }
        )
    }

    fun streamCoachReply(
        profile: UserProfile,
        metrics: SmartBodyMetrics,
        weeklyPlan: WeeklyPlan,
        mealPlan: MealPlan,
        recentWorkouts: List<WorkoutLog>,
        history: List<CoachMessage>,
        userQuestion: String,
        isPersian: Boolean
    ): Flow<String> = flow {
        val questionHasPersian = userQuestion.any { it in '\u0600'..'\u06FF' }
        val targetLang = when {
            questionHasPersian -> "Persian (Farsi)"
            userQuestion.any { it in 'A'..'Z' || it in 'a'..'z' } -> "English"
            isPersian -> "Persian (Farsi)"
            else -> "English"
        }

        val systemContext = buildString {
            appendLine("You are FitLife AI Personal Fitness & Nutrition Coach.")
            appendLine("The athlete may ask questions in either Persian (Farsi) or English.")
            appendLine("Respond in $targetLang clearly, accurately, encouragingly, and concisely.")
            appendLine("Athlete profile: ${profile.fullName.ifBlank { "Athlete" }}, age ${profile.age}, gender ${profile.gender}, height ${profile.heightCm}cm, weight ${profile.currentWeightKg}kg, target ${profile.targetWeightKg}kg.")
            appendLine("Calculated metrics: BMI=${metrics.bmi}, BMR=${metrics.bmr}, TDEE=${metrics.tdee}, Calorie Target=${metrics.dailyCalorieTarget} kcal, Protein=${metrics.proteinGrams}g, Carbs=${metrics.carbsGrams}g, Fat=${metrics.fatGrams}g.")
            appendLine("Fitness level: ${profile.fitnessLevel}, Location: ${profile.trainingLocation}, Training days/week: ${profile.trainingDaysPerWeek}, Duration: ${profile.workoutDurationMin} min, Equipment: ${profile.equipment.joinToString()}.")
            appendLine("Goals: ${profile.goals.joinToString()}.")
            if (profile.injuries.isNotBlank() || profile.physicalLimitations.isNotBlank()) {
                appendLine("Injuries/Limitations: ${profile.injuries} ${profile.physicalLimitations}")
            }
            if (profile.medicalConditions.isNotBlank()) {
                appendLine("Medical conditions: ${profile.medicalConditions}. Include a brief reminder to consult a healthcare professional; never provide medical diagnosis.")
            }
            if (profile.allergies.isNotBlank() || profile.dietaryRestrictions.isNotBlank()) {
                appendLine("Dietary constraints/Allergies: ${profile.allergies} ${profile.dietaryRestrictions}")
            }
            appendLine("--- ACTIVE WEEKLY WORKOUT ROUTINE (${weeklyPlan.title}) ---")
            appendLine("Summary: ${weeklyPlan.goalSummary}")
            weeklyPlan.days.sortedBy { it.dayIndex }.forEach { day ->
                if (day.restDay || day.exercises.isEmpty()) {
                    appendLine("${day.dayNameEn} / ${day.dayNameFa}: Rest & Recovery (${day.focusEn} / ${day.focusFa})")
                } else {
                    val exList = day.exercises.joinToString("; ") { ex ->
                        "${ex.nameEn} (${ex.nameFa}) [${ex.muscleGroup}] ${ex.sets}x${ex.reps} rest ${ex.restSeconds}s"
                    }
                    appendLine("${day.dayNameEn} / ${day.dayNameFa} - ${day.focusEn} (${day.focusFa}, ${day.durationMinutes} min, ~${day.estimatedCalories} kcal): $exList")
                }
            }
            appendLine("--- ACTIVE NUTRITION PLAN (${mealPlan.dietCategory}, ${mealPlan.dailyCalories} kcal) ---")
            if (mealPlan.meals.isNotEmpty()) {
                appendLine("Meals: ${mealPlan.meals.joinToString("; ") { "${it.mealType}: ${it.nameEn} / ${it.nameFa} (${it.calories} kcal, P:${it.proteinG}g)" }}")
            }
            if (recentWorkouts.isNotEmpty()) {
                appendLine("Recent completed sessions: ${recentWorkouts.take(4).joinToString { "${it.title} (${it.completionPercent}%, ${it.caloriesBurned} kcal)" }}")
            }
        }

        val chatHistory = history.takeLast(8).map { msg ->
            content(if (msg.role == "model") "model" else "user") { text(msg.text) }
        }
        val chat = chatModel.startChat(
            history = listOf(
                content("user") { text(systemContext) },
                content("model") { text("Understood. Ready to coach in Persian or English using this athlete's routine and profile.") }
            ) + chatHistory
        )

        val accumulated = StringBuilder()
        try {
            withTimeout(AI_TIMEOUT_MS) {
                chat.sendMessageStream(userQuestion).collect { chunk ->
                    val part = chunk.text.orEmpty()
                    if (part.isNotEmpty()) {
                        accumulated.append(part)
                        emit(accumulated.toString())
                    }
                }
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Coach stream timed out", e)
            throw Exception(
                if (questionHasPersian || isPersian) {
                    "پاسخ مربی هوشمند بیش از ۶۰ ثانیه طول کشید. لطفاً دوباره تلاش کنید."
                } else {
                    "AI Coach request timed out after 60 seconds. Please try again."
                }
            )
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException(
                if (questionHasPersian || isPersian) {
                    "پاسخی از مربی هوشمند دریافت نشد. لطفاً دوباره امتحان کنید."
                } else {
                    "Coach returned an empty response. Please try again."
                }
            )
        }
    }

    suspend fun generateWeeklyPlan(
        profile: UserProfile,
        metrics: SmartBodyMetrics,
        isPersian: Boolean
    ): Result<WeeklyPlan> = try {
        val prompt = """
            Generate a personalized 7-day weekly workout schedule (Saturday dayIndex=0 to Friday dayIndex=6).
            User: ${profile.fitnessLevel} fitness level, ${profile.trainingDaysPerWeek} training days/week, ${profile.workoutDurationMin} min/session.
            Location: ${profile.trainingLocation}. Equipment: ${profile.equipment.joinToString()}.
            Goals: ${profile.goals.joinToString()}.
            Injuries/limitations to avoid aggravating: ${profile.injuries.ifBlank { "None" }} ${profile.physicalLimitations}.
            Include both English and Persian names/focuses. Mark non-training days with restDay=true and empty exercises list.
            Language preference for summary: ${if (isPersian) "Persian" else "English"}.
        """.trimIndent()

        val response = withTimeout(AI_TIMEOUT_MS) {
            weeklyPlanModel.generateContent(prompt)
        }
        val jsonStr = response.text ?: throw IllegalStateException("Empty AI response for weekly plan.")
        val root = JSONObject(jsonStr)
        val daysArr = root.getJSONArray("days")
        val parsedDays = (0 until daysArr.length()).map { i ->
            val d = daysArr.getJSONObject(i)
            val exArr = d.optJSONArray("exercises")
            val exercises = if (exArr != null) {
                (0 until exArr.length()).map { j ->
                    val ex = exArr.getJSONObject(j)
                    val matched = FitLifeCatalog.exercises.firstOrNull {
                        it.nameEn.contains(ex.optString("nameEn").take(10), ignoreCase = true)
                    }
                    PlanExercise(
                        exerciseId = matched?.id ?: "custom_${i}_$j",
                        nameEn = ex.optString("nameEn", "Exercise"),
                        nameFa = ex.optString("nameFa", "تمرین"),
                        muscleGroup = ex.optString("muscleGroup", "Full Body"),
                        sets = ex.optInt("sets", 3).coerceIn(1, 10),
                        reps = ex.optString("reps", "10-12"),
                        restSeconds = ex.optInt("restSeconds", 60).coerceIn(15, 240)
                    )
                }
            } else emptyList()

            PlanDay(
                dayIndex = d.optInt("dayIndex", i).coerceIn(0, 6),
                dayNameEn = d.optString("dayNameEn", "Day ${i + 1}"),
                dayNameFa = d.optString("dayNameFa", "روز ${i + 1}"),
                focusEn = d.optString("focusEn", "Training"),
                focusFa = d.optString("focusFa", "تمرین"),
                restDay = d.optBoolean("restDay", exercises.isEmpty()),
                estimatedCalories = d.optInt("estimatedCalories", 300).coerceIn(50, 1500),
                durationMinutes = d.optInt("durationMinutes", profile.workoutDurationMin).coerceIn(10, 180),
                exercises = exercises
            )
        }

        Result.success(
            WeeklyPlan(
                title = root.optString("title", "AI Personalized Plan"),
                goalSummary = root.optString("goalSummary", "Tailored to ${profile.goals.joinToString()}"),
                days = parsedDays.take(7),
                generatedByAi = true
            )
        )
    } catch (e: TimeoutCancellationException) {
        Log.e(AI_TAG, "Weekly plan generation timed out", e)
        Result.failure(Exception("AI request timed out after 60 seconds. Please try again."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(AI_TAG, "Weekly plan generation failed", e)
        Result.failure(e)
    }

    suspend fun generateMealPlan(
        profile: UserProfile,
        metrics: SmartBodyMetrics,
        dietCategory: String,
        isPersian: Boolean
    ): Result<MealPlan> = try {
        val prompt = """
            Generate a balanced 1-day meal plan (6 meals: Breakfast, Morning Snack, Lunch, Afternoon Snack, Dinner, Evening Snack) and weekly grocery list.
            Diet category: $dietCategory.
            Safe daily calorie target: ${metrics.dailyCalorieTarget} kcal (Protein ${metrics.proteinGrams}g, Carbs ${metrics.carbsGrams}g, Fat ${metrics.fatGrams}g).
            Allergies to strictly exclude: ${profile.allergies.ifBlank { "None" }}.
            Dietary restrictions: ${profile.dietaryRestrictions.ifBlank { "None" }}.
            Food preferences: ${profile.foodPreferences.ifBlank { "Balanced whole foods" }}.
            Avoid extreme calorie restriction. Include English and Persian meal names. Ingredients & steps in ${if (isPersian) "Persian" else "English"}.
        """.trimIndent()

        val response = withTimeout(AI_TIMEOUT_MS) {
            mealPlanModel.generateContent(prompt)
        }
        val jsonStr = response.text ?: throw IllegalStateException("Empty AI response for meal plan.")
        val root = JSONObject(jsonStr)
        val mealsArr = root.getJSONArray("meals")
        val meals = (0 until mealsArr.length()).map { i ->
            val m = mealsArr.getJSONObject(i)
            val ingArr = m.optJSONArray("ingredients")
            val stepArr = m.optJSONArray("steps")
            val subArr = m.optJSONArray("substitutions")
            PlannedMeal(
                mealType = m.optString("mealType", "Meal"),
                nameEn = m.optString("nameEn", "Balanced Meal"),
                nameFa = m.optString("nameFa", "وعده سالم"),
                calories = m.optInt("calories", 350).coerceIn(50, 2500),
                proteinG = m.optInt("proteinG", 25).coerceIn(0, 250),
                carbsG = m.optInt("carbsG", 35).coerceIn(0, 400),
                fatG = m.optInt("fatG", 12).coerceIn(0, 150),
                cookingMinutes = m.optInt("cookingMinutes", 15).coerceIn(1, 180),
                ingredients = ingArr?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList(),
                steps = stepArr?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList(),
                substitutions = subArr?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList()
            )
        }
        val groceryArr = root.optJSONArray("groceryList")
        val grocery = groceryArr?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList()

        Result.success(
            MealPlan(
                dietCategory = dietCategory,
                dailyCalories = root.optInt("dailyCalories", metrics.dailyCalorieTarget).coerceIn(1200, 6000),
                proteinG = root.optInt("proteinG", metrics.proteinGrams).coerceIn(40, 400),
                carbsG = root.optInt("carbsG", metrics.carbsGrams).coerceIn(40, 800),
                fatG = root.optInt("fatG", metrics.fatGrams).coerceIn(25, 300),
                meals = meals,
                groceryList = grocery.take(60),
                generatedByAi = true
            )
        )
    } catch (e: TimeoutCancellationException) {
        Log.e(AI_TAG, "Meal plan generation timed out", e)
        Result.failure(Exception("AI meal generation timed out after 60 seconds."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(AI_TAG, "Meal plan generation failed", e)
        Result.failure(e)
    }

    suspend fun findRecipesFromIngredients(
        ingredientsInput: String,
        profile: UserProfile,
        metrics: SmartBodyMetrics,
        isPersian: Boolean
    ): Result<List<AiRecipeResult>> = try {
        val prompt = """
            Suggest 3 nutritious fitness recipes using these available ingredients at home: "$ingredientsInput".
            Daily target: ${metrics.dailyCalorieTarget} kcal, Protein target: ${metrics.proteinGrams}g.
            Allergies: ${profile.allergies.ifBlank { "None" }}. Restrictions: ${profile.dietaryRestrictions.ifBlank { "None" }}.
            Respond in ${if (isPersian) "Persian (Farsi)" else "English"}.
        """.trimIndent()

        val response = withTimeout(AI_TIMEOUT_MS) {
            recipeFinderModel.generateContent(prompt)
        }
        val jsonStr = response.text ?: throw IllegalStateException("Empty AI recipe response.")
        val root = JSONObject(jsonStr)
        val arr = root.getJSONArray("recipes")
        val list = (0 until arr.length()).map { i ->
            val r = arr.getJSONObject(i)
            val ingArr = r.optJSONArray("ingredients")
            val stepArr = r.optJSONArray("steps")
            AiRecipeResult(
                name = r.optString("name", "Healthy Recipe"),
                calories = r.optInt("calories", 400),
                proteinG = r.optInt("proteinG", 30),
                carbsG = r.optInt("carbsG", 40),
                fatG = r.optInt("fatG", 12),
                cookingMinutes = r.optInt("cookingMinutes", 15),
                ingredients = ingArr?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList(),
                steps = stepArr?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList()
            )
        }
        Result.success(list)
    } catch (e: TimeoutCancellationException) {
        Log.e(AI_TAG, "Recipe finder timed out", e)
        Result.failure(Exception("AI recipe search timed out after 60 seconds."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(AI_TAG, "Recipe finder failed", e)
        Result.failure(e)
    }
}
