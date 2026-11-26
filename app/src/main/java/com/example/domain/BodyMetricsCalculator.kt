package com.example.domain

import com.example.model.UserProfile
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

data class SmartBodyMetrics(
    val bmi: Double,
    val bmiCategoryEn: String,
    val bmiCategoryFa: String,
    val bmr: Int,
    val tdee: Int,
    val estimatedBodyFatPct: Double?,
    val dailyCalorieTarget: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val estimatedTargetWeightKg: Double,
    val weeksToTarget: Int,
    val progressPercent: Int,
    val safetyNoteEn: String?,
    val safetyNoteFa: String?
)

object BodyMetricsCalculator {

    fun calculate(profile: UserProfile): SmartBodyMetrics {
        val weight = profile.currentWeightKg.coerceIn(30.0, 300.0)
        val heightCm = profile.heightCm.coerceIn(100.0, 240.0)
        val heightM = heightCm / 100.0
        val age = profile.age.coerceIn(14, 100)

        val bmi = (weight / heightM.pow(2.0)).let { (it * 10.0).roundToInt() / 10.0 }
        val (bmiCatEn, bmiCatFa) = when {
            bmi < 18.5 -> "Underweight" to "کمبود وزن"
            bmi < 25.0 -> "Healthy Weight" to "وزن نرمال"
            bmi < 30.0 -> "Overweight" to "اضافه‌وزن"
            else -> "Elevated BMI" to "نیاز به کاهش وزن"
        }

        // Mifflin-St Jeor Equation
        val genderOffset = when (profile.gender) {
            "female" -> -161.0
            "male" -> 5.0
            else -> -78.0
        }
        val bmr = ((10.0 * weight) + (6.25 * heightCm) - (5.0 * age) + genderOffset).roundToInt()

        val activityMultiplier = when (profile.activityLevel.lowercase()) {
            "sedentary" -> 1.2
            "light" -> 1.375
            "moderate" -> 1.55
            "active" -> 1.725
            "athlete" -> 1.9
            else -> 1.55
        }
        val tdee = (bmr * activityMultiplier).roundToInt()

        // U.S. Navy Body Fat Estimate when waist/abdomen & hip are entered
        val waist = if (profile.abdomenCm > 0.0) profile.abdomenCm else profile.waistCm
        val bodyFat = estimateBodyFat(
            gender = profile.gender,
            heightCm = heightCm,
            waistCm = waist,
            hipCm = profile.hipCm
        )

        val goals = profile.goals
        val wantsLoss = goals.any { it.contains("loss") || it.contains("fat") || it.contains("abdominal") }
        val wantsMuscle = goals.any { it.contains("muscle") || it.contains("strength") }

        val minSafeCalories = if (profile.gender == "female") 1250 else 1500
        val rawCalorieTarget = when {
            wantsLoss && !wantsMuscle -> tdee - 450
            wantsLoss && wantsMuscle -> tdee - 250
            wantsMuscle -> tdee + 280
            else -> tdee
        }
        val dailyCalorieTarget = rawCalorieTarget.coerceAtLeast(minSafeCalories)

        val proteinPerKg = when {
            wantsMuscle -> 2.0
            wantsLoss -> 1.8
            else -> 1.5
        }
        val proteinGrams = (weight * proteinPerKg).roundToInt().coerceIn(55, 280)
        val fatGrams = ((dailyCalorieTarget * 0.27) / 9.0).roundToInt().coerceIn(35, 160)
        val remainingCalories = (dailyCalorieTarget - (proteinGrams * 4) - (fatGrams * 9)).coerceAtLeast(200)
        val carbsGrams = (remainingCalories / 4.0).roundToInt()

        val targetWeight = profile.targetWeightKg.coerceIn(35.0, 250.0)
        val weightDiff = abs(weight - targetWeight)
        val safeWeeklyChangeKg = when {
            wantsLoss -> 0.5
            wantsMuscle -> 0.25
            else -> 0.4
        }
        val weeksToTarget = if (weightDiff < 0.3) 0 else (weightDiff / safeWeeklyChangeKg).roundToInt().coerceAtLeast(1)

        // Progress toward target weight (bounded 0..100)
        val startOffset = (weightDiff + 4.0).coerceAtLeast(1.0)
        val progressPct = if (weightDiff <= 0.3) 100 else ((1.0 - (weightDiff / startOffset)) * 100).roundToInt().coerceIn(8, 96)

        val hasMedical = profile.medicalConditions.isNotBlank()
        val safetyNoteEn = buildString {
            if (rawCalorieTarget < minSafeCalories) {
                append("Calorie floor adjusted to $minSafeCalories kcal/day to prevent unsafe restriction. ")
            }
            if (hasMedical) {
                append("Medical conditions noted: consult a physician before starting intense diet or training changes.")
            }
        }.ifBlank { null }

        val safetyNoteFa = buildString {
            if (rawCalorieTarget < minSafeCalories) {
                append("کالری روزانه برای جلوگیری از رژیم غیراصولی در حداقل ایمن $minSafeCalories کیلوکالری تنظیم شد. ")
            }
            if (hasMedical) {
                append("با توجه به شرایط پزشکی ثبت‌شده، پیش از شروع تغییرات شدید با پزشک متخصص مشورت کنید.")
            }
        }.ifBlank { null }

        return SmartBodyMetrics(
            bmi = bmi,
            bmiCategoryEn = bmiCatEn,
            bmiCategoryFa = bmiCatFa,
            bmr = bmr,
            tdee = tdee,
            estimatedBodyFatPct = bodyFat,
            dailyCalorieTarget = dailyCalorieTarget,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            estimatedTargetWeightKg = targetWeight,
            weeksToTarget = weeksToTarget,
            progressPercent = progressPct,
            safetyNoteEn = safetyNoteEn,
            safetyNoteFa = safetyNoteFa
        )
    }

    private fun estimateBodyFat(
        gender: String,
        heightCm: Double,
        waistCm: Double,
        hipCm: Double
    ): Double? {
        if (waistCm <= 40.0 || heightCm <= 100.0) return null
        val estimatedNeckCm = if (gender == "female") 33.0 else 38.0
        return try {
            val pct = if (gender == "female") {
                val effectiveHip = if (hipCm > 50.0) hipCm else waistCm + 18.0
                val logVal = log10((waistCm + effectiveHip - estimatedNeckCm).coerceAtLeast(10.0))
                val logHeight = log10(heightCm)
                (495.0 / (1.29579 - 0.35004 * logVal + 0.22100 * logHeight)) - 450.0
            } else {
                val logVal = log10((waistCm - estimatedNeckCm).coerceAtLeast(10.0))
                val logHeight = log10(heightCm)
                (495.0 / (1.0324 - 0.19077 * logVal + 0.15456 * logHeight)) - 450.0
            }
            ((pct.coerceIn(5.0, 55.0)) * 10.0).roundToInt() / 10.0
        } catch (_: Exception) {
            null
        }
    }

    fun calculateCardioCalories(metValue: Double, weightKg: Double, durationMin: Int): Int {
        return ((metValue * 3.5 * weightKg) / 200.0 * durationMin).roundToInt().coerceAtLeast(1)
    }
}
