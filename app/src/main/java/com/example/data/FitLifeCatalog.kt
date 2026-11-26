package com.example.data

import com.example.R
import com.example.model.CardioActivityItem
import com.example.model.ExerciseItem
import com.example.model.ExercisePoseType
import com.example.model.FatBurningProgramItem
import com.example.model.MealPlan
import com.example.model.MuscleRegionInfo
import com.example.model.PlanDay
import com.example.model.PlanExercise
import com.example.model.PlannedMeal
import com.example.model.UserProfile
import com.example.model.WarmUpCoolDownItem
import com.example.model.WeeklyPlan
import com.example.domain.SmartBodyMetrics

object FitLifeCatalog {

    val muscleCategories = listOf(
        "Chest" to "سینه",
        "Back" to "پشت و زیربغل",
        "Shoulders" to "سرشانه",
        "Biceps" to "جلو بازو",
        "Triceps" to "پشت بازو",
        "Forearms" to "ساعد",
        "Abs" to "شکم",
        "Obliques" to "پهلو",
        "Quadriceps" to "چهارسر ران",
        "Hamstrings" to "پشت ران",
        "Glutes" to "باسن",
        "Calves" to "ساق پا",
        "Full Body" to "کل بدن"
    )

    val allGoalOptions = listOf(
        "fat_loss" to ("Weight loss & fat burning" to "کاهش وزن و چربی‌سوزی"),
        "muscle_building" to ("Muscle building & hypertrophy" to "عضله‌سازی و حجم"),
        "strength" to ("Strength development" to "افزایش قدرت"),
        "toning" to ("Body shaping & toning" to "فرم‌دهی و سفت شدن بدن"),
        "abdominal_fat" to ("Abdominal fat reduction" to "کاهش چربی شکم"),
        "endurance" to ("Improving cardio endurance" to "افزایش استقامت قلبی"),
        "maintenance" to ("Maintaining current weight" to "تثبیت وزن فعلی"),
        "mobility" to ("Improving flexibility & mobility" to "افزایش انعطاف و تحرک")
    )

    val exercises: List<ExerciseItem> = listOf(
        ExerciseItem(
            id = "chest_bench_press",
            nameEn = "Barbell Flat Bench Press",
            nameFa = "پرس سینه هالتر",
            category = "Chest",
            primaryMusclesEn = "Pectoralis Major (Sternal & Clavicular)",
            primaryMusclesFa = "سینه بزرگ (بخش میانی و بالایی)",
            secondaryMusclesEn = "Anterior Deltoids, Triceps Brachii",
            secondaryMusclesFa = "دلتوئید قدامی، پشت بازو",
            stepsEn = listOf(
                "Lie flat on the bench with eyes under the bar and feet planted firmly.",
                "Grip the bar slightly wider than shoulder-width and retract shoulder blades.",
                "Lower the bar under control to mid-chest over 2–3 seconds.",
                "Drive feet into the floor and press the bar back up to lockout."
            ),
            stepsFa = listOf(
                "روی نیمکت صاف دراز بکشید به‌طوری که چشم‌ها زیر هالتر و کف پاها محکم روی زمین باشد.",
                "هالتر را کمی بازتر از عرض شانه بگیرید و کتف‌ها را به هم نزدیک کنید.",
                "میله را با کنترل در ۲ تا ۳ ثانیه تا وسط سینه پایین بیاورید.",
                "با فشار پاها به زمین، هالتر را به سمت بالا پرس کنید."
            ),
            techniqueEn = "Keep wrists stacked directly over elbows at ~45° torso angle; avoid bouncing off the chest.",
            techniqueFa = "مچ‌ها را دقیقاً بالای آرنج و زاویه آرنج با بدن را حدود ۴۵ درجه نگه دارید؛ از کوبیدن هالتر به سینه پرهیز کنید.",
            mistakesEn = listOf("Flaring elbows out to 90°", "Lifting hips off the bench", "Bouncing the bar off sternum"),
            mistakesFa = listOf("باز کردن بیش از حد آرنج‌ها", "بلند شدن باسن از روی میز", "ضربه زدن هالتر به سینه"),
            safetyEn = "Always use safety pins or a spotter on heavy working sets.",
            safetyFa = "در ست‌های سنگین حتماً از گارد ایمنی یا یار تمرینی استفاده کنید.",
            sets = 4, reps = "8-10", restSeconds = 90, difficulty = "Intermediate",
            alternativeIds = listOf("chest_incline_db", "chest_pushup"),
            poseType = ExercisePoseType.PRESS, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "chest_incline_db",
            nameEn = "Incline Dumbbell Press",
            nameFa = "پرس بالا سینه دمبل",
            category = "Chest",
            primaryMusclesEn = "Upper Pectorals",
            primaryMusclesFa = "بالا سینه",
            secondaryMusclesEn = "Front Delts, Triceps",
            secondaryMusclesFa = "سرشانه قدامی، پشت بازو",
            stepsEn = listOf(
                "Set bench to a 30° incline.",
                "Kick dumbbells to shoulder level with palms forward.",
                "Lower slowly until dumbbells graze upper chest level.",
                "Press upward along a slight inward arc."
            ),
            stepsFa = listOf(
                "تکیه‌گاه نیمکت را روی زاویه ۳۰ درجه تنظیم کنید.",
                "دمبل‌ها را در راستای شانه با کف دست رو به جلو نگه دارید.",
                "دمبل‌ها را به آرامی تا سطح بالای سینه پایین بیاورید.",
                "با قوس ملایم رو به داخل به سمت بالا پرس کنید."
            ),
            techniqueEn = "30° bench angle maximizes upper chest fibers while reducing anterior shoulder stress.",
            techniqueFa = "زاویه ۳۰ درجه بیشترین درگیری را در بالا سینه ایجاد کرده و فشار روی مفصل شانه را کم می‌کند.",
            mistakesEn = listOf("Bench set too steep (>45°)", "Clashing dumbbells forcefully at top"),
            mistakesFa = listOf("زاویه بیش از ۴۵ درجه نیمکت", "کوبیدن دمبل‌ها در بالای حرکت"),
            safetyEn = "Lower dumbbells to thighs before sitting up to protect lower back.",
            safetyFa = "پس از پایان ست، دمبل‌ها را روی ران گذاشته و سپس بلند شوید.",
            sets = 3, reps = "10-12", restSeconds = 75, difficulty = "Beginner",
            alternativeIds = listOf("chest_bench_press", "chest_pushup"),
            poseType = ExercisePoseType.PRESS, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "chest_pushup",
            nameEn = "Controlled Athletic Push-Up",
            nameFa = "شنا سوئدی کنترل‌شده",
            category = "Chest",
            primaryMusclesEn = "Pectoralis Major",
            primaryMusclesFa = "عضلات سینه",
            secondaryMusclesEn = "Triceps, Core, Anterior Delts",
            secondaryMusclesFa = "پشت بازو، میان‌تنه، سرشانه قدامی",
            stepsEn = listOf(
                "Place hands slightly wider than shoulders in a rigid plank line.",
                "Brace glutes and abs; lower chest toward floor.",
                "Pause 1 second at bottom, then push explosively."
            ),
            stepsFa = listOf(
                "دست‌ها را کمی بازتر از عرض شانه در حالت پلانک قرار دهید.",
                "شکم و باسن را منقبض کرده و سینه را به سمت زمین پایین ببرید.",
                "یک ثانیه در پایین مکث کرده و با قدرت به بالا برگردید."
            ),
            techniqueEn = "Maintain a straight head-to-heel line without sagging hips.",
            techniqueFa = "بدن را از سر تا پاشنه در یک خط مستقیم نگه دارید و از گود شدن کمر جلوگیری کنید.",
            mistakesEn = listOf("Sagging lower back", "Half-range repetitions"),
            mistakesFa = listOf("افتادگی کمر", "اجرای نیمه‌کاره حرکت"),
            safetyEn = "Use elevated hands on a bench if wrist discomfort occurs.",
            safetyFa = "در صورت درد مچ، دست‌ها را روی نیمکت یا دستگیره شنا قرار دهید.",
            sets = 3, reps = "12-18", restSeconds = 60, difficulty = "Beginner",
            alternativeIds = listOf("chest_incline_db"),
            poseType = ExercisePoseType.PRESS, imageRes = R.drawable.img_workout_cardio
        ),
        ExerciseItem(
            id = "back_lat_pulldown",
            nameEn = "Wide-Grip Lat Pulldown",
            nameFa = "زیربغل سیم‌کش دست باز",
            category = "Back",
            primaryMusclesEn = "Latissimus Dorsi",
            primaryMusclesFa = "عضلات پشتی بزرگ (زیربغل)",
            secondaryMusclesEn = "Biceps, Rhomboids, Rear Delts",
            secondaryMusclesFa = "جلو بازو، متوازی‌الاضلاع، پشت شانه",
            stepsEn = listOf(
                "Secure thighs under pads and grip bar wider than shoulders.",
                "Depress shoulder blades first, then pull bar toward upper chest.",
                "Squeeze lats briefly and return slowly to full stretch."
            ),
            stepsFa = listOf(
                "ران‌ها را زیر پد قفل کرده و میله را بازتر از عرض شانه بگیرید.",
                "ابتدا کتف‌ها را به پایین بکشید و میله را تا بالای سینه پایین بیاورید.",
                "در پایین حرکت مکث کوتاه کرده و با کنترل به بالا برگردانید."
            ),
            techniqueEn = "Drive elbows down toward your hips rather than pulling with your hands.",
            techniqueFa = "آرنج‌ها را به سمت لگن بکشید و کشش را در زیربغل احساس کنید.",
            mistakesEn = listOf("Swinging torso backward excessively", "Pulling behind the neck"),
            mistakesFa = listOf("تاب دادن شدید بالاتنه به عقب", "کشیدن میله به پشت گردن"),
            safetyEn = "Keep pulls strictly in front of the face/collarbone to protect cervical spine.",
            safetyFa = "میله را همیشه به جلوی سینه بکشید تا به گردن آسیب نرسد.",
            sets = 4, reps = "10-12", restSeconds = 75, difficulty = "Beginner",
            alternativeIds = listOf("back_db_row", "back_pullup"),
            poseType = ExercisePoseType.ROW, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "back_db_row",
            nameEn = "Single-Arm Dumbbell Row",
            nameFa = "زیربغل دمبل تک‌خم",
            category = "Back",
            primaryMusclesEn = "Lats, Mid-Traps, Rhomboids",
            primaryMusclesFa = "زیربغل، بخش میانی ذوزنقه",
            secondaryMusclesEn = "Biceps, Forearms, Core",
            secondaryMusclesFa = "جلو بازو، ساعد، میان‌تنه",
            stepsEn = listOf(
                "Support one hand and knee on a flat bench with neutral spine.",
                "Let dumbbell hang straight down for a full lat stretch.",
                "Row dumbbell toward your hip pocket, keeping elbow close."
            ),
            stepsFa = listOf(
                "یک دست و زانو را روی نیمکت بگذارید و کمر را صاف نگه دارید.",
                "دمبل را با دست آزاد به پایین رها کنید تا کشش کامل ایجاد شود.",
                "دمبل را به سمت لگن بالا بکشید و آرنج را نزدیک بدن نگه دارید."
            ),
            techniqueEn = "Think of sweeping the dumbbell back toward your hip rather than straight up.",
            techniqueFa = "مسیر حرکت دمبل باید قوسی به سمت لگن باشد نه عمودی به سمت سینه.",
            mistakesEn = listOf("Rounding lumbar spine", "Twisting torso to heave weight"),
            mistakesFa = listOf("گرد کردن کمر", "چرخاندن تنه برای بالا کشیدن وزنه"),
            safetyEn = "Brace abdominals throughout to stabilize the lower back.",
            safetyFa = "عضلات شکم را منقبض نگه دارید تا ستون فقرات محافظت شود.",
            sets = 3, reps = "10-12", restSeconds = 75, difficulty = "Beginner",
            alternativeIds = listOf("back_lat_pulldown"),
            poseType = ExercisePoseType.ROW, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "back_pullup",
            nameEn = "Assisted / Bodyweight Pull-Up",
            nameFa = "بارفیکس دست باز",
            category = "Back",
            primaryMusclesEn = "Latissimus Dorsi, Teres Major",
            primaryMusclesFa = "زیربغل، گرد بزرگ",
            secondaryMusclesEn = "Biceps, Core, Lower Traps",
            secondaryMusclesFa = "جلو بازو، شکم، ذوزنقه تحتانی",
            stepsEn = listOf(
                "Hang from bar with overhand grip wider than shoulders.",
                "Pull chest toward bar until chin clears bar.",
                "Lower slowly with full control."
            ),
            stepsFa = listOf(
                "با گرفتن میله به صورت پرونیت (کف دست رو به جلو) آویزان شوید.",
                "سینه را به سمت میله بالا بکشید تا چانه از میله عبور کند.",
                "با کنترل کامل به وضعیت شروع برگردید."
            ),
            techniqueEn = "Initiate every rep by pulling shoulders away from your ears.",
            techniqueFa = "شروع هر تکرار با پایین آوردن شانه‌ها و دور کردن آن‌ها از گوش باشد.",
            mistakesEn = listOf("Kipping/swinging legs", "Partial bottom range"),
            mistakesFa = listOf("تاب دادن پاها", "پایین نیامدن کامل"),
            safetyEn = "Use resistance bands or assisted machine if unable to perform 5 clean reps.",
            safetyFa = "در صورت نیاز از کش کمکی یا دستگاه بارفیکس کمکی استفاده کنید.",
            sets = 3, reps = "6-10", restSeconds = 90, difficulty = "Intermediate",
            alternativeIds = listOf("back_lat_pulldown"),
            poseType = ExercisePoseType.ROW, imageRes = R.drawable.img_hero_training
        ),
        ExerciseItem(
            id = "shoulders_ohp",
            nameEn = "Seated Dumbbell Overhead Press",
            nameFa = "پرس سرشانه دمبل نشسته",
            category = "Shoulders",
            primaryMusclesEn = "Anterior & Lateral Deltoids",
            primaryMusclesFa = "دلتوئید قدامی و میانی",
            secondaryMusclesEn = "Triceps, Upper Traps",
            secondaryMusclesFa = "پشت بازو، کول",
            stepsEn = listOf(
                "Sit upright with back supported against a vertical pad.",
                "Hold dumbbells at ear level with elbows slightly forward.",
                "Press overhead without locking out violently; lower slowly."
            ),
            stepsFa = listOf(
                "با تکیه کامل کمر به پشتی عمودی بنشینید.",
                "دمبل‌ها را در سطح گوش با آرنج‌های کمی رو به جلو نگه دارید.",
                "دمبل‌ها را به بالا پرس کرده و با کنترل برگردانید."
            ),
            techniqueEn = "Keep ribs tucked down and core braced so lower back does not arch.",
            techniqueFa = "قفسه سینه را بیش از حد بالا ندهید تا گودی کمر ایجاد نشود.",
            mistakesEn = listOf("Overarching lumbar spine", "Dropping elbows below shoulder line abruptly"),
            mistakesFa = listOf("قوس بیش از حد کمر", "رها کردن سریع وزنه‌ها"),
            safetyEn = "Avoid excessive weight that forces neck strain.",
            safetyFa = "از وزنه‌ای استفاده کنید که فشار اضافی به گردن وارد نکند.",
            sets = 4, reps = "10-12", restSeconds = 75, difficulty = "Beginner",
            alternativeIds = listOf("shoulders_lateral_raise"),
            poseType = ExercisePoseType.PRESS, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "shoulders_lateral_raise",
            nameEn = "Dumbbell Lateral Raise",
            nameFa = "نشر جانب دمبل",
            category = "Shoulders",
            primaryMusclesEn = "Lateral Deltoid",
            primaryMusclesFa = "بخش میانی سرشانه",
            secondaryMusclesEn = "Supraspinatus, Upper Traps",
            secondaryMusclesFa = "فوق خاری، کول",
            stepsEn = listOf(
                "Stand tall with dumbbells at sides and slight elbow bend.",
                "Raise arms out to the sides in the scapular plane up to shoulder height.",
                "Lower slowly over 2 seconds."
            ),
            stepsFa = listOf(
                "صاف بایستید و دمبل‌ها را با خم جزئی آرنج در کنار بدن نگه دارید.",
                "دست‌ها را از طرفین تا سطح شانه بالا بیاورید.",
                "در ۲ ثانیه با کنترل به پایین برگردانید."
            ),
            techniqueEn = "Lead with elbows and keep pinkies level—do not shrug traps upward.",
            techniqueFa = "با هدایت آرنج حرکت را اجرا کنید و از بالا کشیدن شانه (کول) پرهیز کنید.",
            mistakesEn = listOf("Using momentum/swinging", "Raising arms too high above shoulders"),
            mistakesFa = listOf("تاب دادن بدن", "بالا بردن دست‌ها بیشتر از سطح شانه"),
            safetyEn = "Use moderate weights for crisp joint-friendly hypertrophy.",
            safetyFa = "از وزنه‌های سبک تا متوسط برای سلامت مفصل شانه استفاده کنید.",
            sets = 3, reps = "12-15", restSeconds = 60, difficulty = "Beginner",
            alternativeIds = listOf("shoulders_ohp"),
            poseType = ExercisePoseType.RAISE, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "biceps_barbell_curl",
            nameEn = "EZ-Bar / Dumbbell Biceps Curl",
            nameFa = "جلو بازو دمبل ایستاده",
            category = "Biceps",
            primaryMusclesEn = "Biceps Brachii",
            primaryMusclesFa = "عضله دوسر بازویی",
            secondaryMusclesEn = "Brachialis, Forearm Flexors",
            secondaryMusclesFa = "بازویی قدامی، ساعد",
            stepsEn = listOf(
                "Stand with elbows pinned gently to your ribs.",
                "Curl weights upward without swinging hips.",
                "Squeeze biceps at the top and lower smoothly to full extension."
            ),
            stepsFa = listOf(
                "بایستید و آرنج‌ها را در کنار پهلو ثابت نگه دارید.",
                "دمبل‌ها را بدون تکان دادن کمر بالا بیاورید.",
                "در بالا انقباض کامل ایجاد کرده و آرام پایین بیاورید."
            ),
            techniqueEn = "Keep elbows stationary—avoid drifting elbows forward.",
            techniqueFa = "آرنج‌ها را ثابت نگه دارید و از جلو آوردن آن‌ها خودداری کنید.",
            mistakesEn = listOf("Swinging lower back", "Cutting bottom stretch short"),
            mistakesFa = listOf("کمک گرفتن از کمر", "باز نکردن کامل دست در پایین"),
            safetyEn = "Keep wrists neutral throughout the curl.",
            safetyFa = "مچ دست را در راستای ساعد صاف نگه دارید.",
            sets = 3, reps = "10-12", restSeconds = 60, difficulty = "Beginner",
            alternativeIds = listOf("biceps_hammer_curl"),
            poseType = ExercisePoseType.CURL, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "biceps_hammer_curl",
            nameEn = "Dumbbell Hammer Curl",
            nameFa = "جلو بازو چکشی دمبل",
            category = "Biceps",
            primaryMusclesEn = "Brachialis, Brachioradialis",
            primaryMusclesFa = "بازویی، بازویی زنداعلایی",
            secondaryMusclesEn = "Biceps Brachii, Forearms",
            secondaryMusclesFa = "جلو بازو، ساعد",
            stepsEn = listOf(
                "Hold dumbbells with neutral palms facing your thighs.",
                "Curl upward while keeping thumbs pointing forward/up.",
                "Lower with control."
            ),
            stepsFa = listOf(
                "دمبل‌ها را طوری بگیرید که کف دست‌ها رو به ران باشد.",
                "با حفظ حالت خنثی مچ، دمبل‌ها را بالا بیاورید.",
                "با کنترل به پایین برگردانید."
            ),
            techniqueEn = "Controlled eccentric phase builds arm thickness and forearm strength.",
            techniqueFa = "پایین آوردن آهسته وزنه به ضخامت بازو و قدرت ساعد کمک می‌کند.",
            mistakesEn = listOf("Twisting wrists", "Rushing reps"),
            mistakesFa = listOf("چرخاندن مچ دست", "اجرای سریع و بدون کنترل"),
            safetyEn = "Avoid locking elbows aggressively at bottom.",
            safetyFa = "در انتهای پایین حرکت مفصل آرنج را قفل نکنید.",
            sets = 3, reps = "12", restSeconds = 60, difficulty = "Beginner",
            alternativeIds = listOf("biceps_barbell_curl"),
            poseType = ExercisePoseType.CURL, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "triceps_pushdown",
            nameEn = "Cable Rope Triceps Pushdown",
            nameFa = "پشت بازو سیم‌کش طناب",
            category = "Triceps",
            primaryMusclesEn = "Triceps Brachii (Lateral & Long Heads)",
            primaryMusclesFa = "عضله سه‌سر بازویی",
            secondaryMusclesEn = "Anconeus, Forearms",
            secondaryMusclesFa = "ساعد",
            stepsEn = listOf(
                "Grip rope attachment with elbows tucked at sides.",
                "Extend forearms downward and spread rope ends slightly at bottom.",
                "Return smoothly to ~90° elbow flexion."
            ),
            stepsFa = listOf(
                "طناب سیم‌کش را بگیرید و آرنج‌ها را به پهلو بچسبانید.",
                "ساعدها را به سمت پایین باز کرده و در انتها طناب را کمی از هم باز کنید.",
                "به آرامی تا زاویه ۹۰ درجه آرنج بالا برگردید."
            ),
            techniqueEn = "Only the forearm moves; upper arms stay glued to your sides.",
            techniqueFa = "تنها ساعد باید حرکت کند و بازو کاملاً ثابت بماند.",
            mistakesEn = listOf("Flaring elbows out", "Leaning body weight onto rope"),
            mistakesFa = listOf("باز شدن آرنج‌ها به طرفین", "تکیه دادن وزن بدن روی سیم‌کش"),
            safetyEn = "Keep shoulders depressed away from ears.",
            safetyFa = "شانه‌ها را پایین و ثابت نگه دارید.",
            sets = 3, reps = "12-15", restSeconds = 60, difficulty = "Beginner",
            alternativeIds = listOf("triceps_overhead_ext"),
            poseType = ExercisePoseType.CURL, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "triceps_overhead_ext",
            nameEn = "Overhead Dumbbell Triceps Extension",
            nameFa = "پشت بازو دمبل جفت بالای سر",
            category = "Triceps",
            primaryMusclesEn = "Triceps Long Head",
            primaryMusclesFa = "سر دراز پشت بازو",
            secondaryMusclesEn = "Lateral & Medial Triceps Heads",
            secondaryMusclesFa = "سر جانبی و میانی پشت بازو",
            stepsEn = listOf(
                "Hold one dumbbell overhead with both hands cupping the top plate.",
                "Lower behind head while pointing elbows toward ceiling.",
                "Extend back overhead to full contraction."
            ),
            stepsFa = listOf(
                "یک دمبل را با هر دو دست بالای سر نگه دارید.",
                "آرنج‌ها را رو به سقف ثابت کرده و دمبل را پشت سر پایین ببرید.",
                "با انقباض پشت بازو دست‌ها را به بالا باز کنید."
            ),
            techniqueEn = "Keep elbows pointing forward/up rather than flaring wide.",
            techniqueFa = "آرنج‌ها نباید به طرفین باز شوند.",
            mistakesEn = listOf("Arching lower back", "Flaring elbows outward"),
            mistakesFa = listOf("گود کردن کمر", "باز شدن آرنج‌ها"),
            safetyEn = "Use a weight you can control safely behind your head.",
            safetyFa = "از وزنه‌ای استفاده کنید که کنترل کامل آن را پشت سر داشته باشید.",
            sets = 3, reps = "10-12", restSeconds = 60, difficulty = "Intermediate",
            alternativeIds = listOf("triceps_pushdown"),
            poseType = ExercisePoseType.PRESS, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "forearms_wrist_curl",
            nameEn = "Seated Dumbbell Wrist Curl",
            nameFa = "ساعد دمبل نشسته",
            category = "Forearms",
            primaryMusclesEn = "Wrist Flexors",
            primaryMusclesFa = "عضلات خم‌کننده مچ و ساعد",
            secondaryMusclesEn = "Grip Stabilizers",
            secondaryMusclesFa = "عضلات پنجه",
            stepsEn = listOf(
                "Rest forearms on thighs with wrists hanging off knees, palms up.",
                "Lower dumbbells into fingertips, then curl wrists upward.",
                "Repeat smoothly for full burn."
            ),
            stepsFa = listOf(
                "ساعدها را روی ران بگذارید به‌طوری که مچ‌ها از زانو بیرون باشد.",
                "دمبل را تا نوک انگشتان پایین برده و سپس مچ را به بالا خم کنید.",
                "حرکت را با ریتم کنترل‌شده تکرار کنید."
            ),
            techniqueEn = "Keep forearms glued to thighs so only wrists articulate.",
            techniqueFa = "ساعدها را روی ران ثابت نگه دارید.",
            mistakesEn = listOf("Lifting forearms off thighs", "Too heavy weight"),
            mistakesFa = listOf("بلند شدن ساعد از روی ران", "استفاده از وزنه بیش از حد سنگین"),
            safetyEn = "Stop immediately if sharp tendon discomfort occurs.",
            safetyFa = "در صورت درد تاندونی، حرکت را متوقف کنید.",
            sets = 3, reps = "15-20", restSeconds = 45, difficulty = "Beginner",
            alternativeIds = listOf("biceps_hammer_curl"),
            poseType = ExercisePoseType.CURL, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "abs_plank",
            nameEn = "Forearm RKC Plank",
            nameFa = "پلانک قدرتی شکم",
            category = "Abs",
            primaryMusclesEn = "Rectus Abdominis, Transverse Abdominis",
            primaryMusclesFa = "راست شکمی و عضلات عمقی شکم",
            secondaryMusclesEn = "Glutes, Shoulders",
            secondaryMusclesFa = "باسن، شانه‌ها",
            stepsEn = listOf(
                "Place forearms on mat with elbows under shoulders.",
                "Tuck pelvis slightly, squeeze glutes and brace abs hard.",
                "Hold steady breathing calmly for 30–60 seconds."
            ),
            stepsFa = listOf(
                "ساعدها را زیر شانه‌ها روی زیرانداز قرار دهید.",
                "لگن را کمی به داخل جمع کرده و شکم و باسن را محکم منقبض کنید.",
                "با تنفس منظم ۳۰ تا ۶۰ ثانیه در این حالت بمانید."
            ),
            techniqueEn = "Pull elbows gently toward toes isometrically to maximize core tension.",
            techniqueFa = "بدون حرکت فیزیکی، آرنج‌ها را به سمت پنجه پا بکشید تا درگیری شکم چند برابر شود.",
            mistakesEn = listOf("Hips sagging down", "Piking hips too high"),
            mistakesFa = listOf("افتادگی لگن", "بالا بردن بیش از حد باسن"),
            safetyEn = "Drop to knees if lower back begins to fatigue or arch.",
            safetyFa = "در صورت خستگی کمر، زانوها را روی زمین بگذارید.",
            sets = 3, reps = "45 sec", restSeconds = 45, difficulty = "Beginner",
            alternativeIds = listOf("abs_hanging_raise"),
            poseType = ExercisePoseType.CORE, imageRes = R.drawable.img_workout_cardio
        ),
        ExerciseItem(
            id = "abs_hanging_raise",
            nameEn = "Lying / Hanging Leg Raise",
            nameFa = "زیرشکم خوابیده / آویزان",
            category = "Abs",
            primaryMusclesEn = "Lower Rectus Abdominis",
            primaryMusclesFa = "بخش تحتانی شکم",
            secondaryMusclesEn = "Hip Flexors, Obliques",
            secondaryMusclesFa = "خم‌کننده ران، پهلوها",
            stepsEn = listOf(
                "Press lower back flat into floor (or hang cleanly from bar).",
                "Curl pelvis upward raising legs smoothly without swinging.",
                "Lower slowly keeping tension on abs."
            ),
            stepsFa = listOf(
                "گودی کمر را کاملاً به زمین بچسبانید (یا از بارفیکس آویزان شوید).",
                "با چرخاندن لگن، پاها را بدون تاب خوردن بالا بیاورید.",
                "به آرامی و با کنترل پایین بیاورید."
            ),
            techniqueEn = "Focus on curling the pelvis upward rather than just swinging legs.",
            techniqueFa = "تمرکز بر بالا آوردن لگن باشد، نه فقط بالا بردن پاها.",
            mistakesEn = listOf("Arching lower back off floor", "Swinging momentum"),
            mistakesFa = listOf("جدا شدن کمر از زمین", "تاب دادن پاها"),
            safetyEn = "Bend knees slightly if lower back lifts off the mat.",
            safetyFa = "برای فشار کمتر به کمر می‌توانید زانوها را کمی خم نگه دارید.",
            sets = 3, reps = "12-15", restSeconds = 60, difficulty = "Intermediate",
            alternativeIds = listOf("abs_plank"),
            poseType = ExercisePoseType.CORE, imageRes = R.drawable.img_workout_cardio
        ),
        ExerciseItem(
            id = "obliques_russian_twist",
            nameEn = "Bicycle Crunch & Side Plank",
            nameFa = "کرانچ دوچرخه و پلانک پهلو",
            category = "Obliques",
            primaryMusclesEn = "Internal & External Obliques",
            primaryMusclesFa = "عضلات مورب شکمی (پهلو)",
            secondaryMusclesEn = "Rectus Abdominis",
            secondaryMusclesFa = "راست شکمی",
            stepsEn = listOf(
                "Lie supine with hands lightly behind ears—never pull neck.",
                "Rotate shoulder toward opposite knee while extending other leg.",
                "Alternate slowly with 1-second contraction."
            ),
            stepsFa = listOf(
                "به پشت دراز بکشید و دست‌ها را به آرامی کنار گوش بگذارید (گردن را نکشید).",
                "شانه را به سمت زانوی مخالف بچرخانید و پای دیگر را صاف کنید.",
                "با کنترل و مکث یک‌ثانیه‌ای حرکت را به صورت متناوب اجرا کنید."
            ),
            techniqueEn = "Rotate the ribcage, not just the elbows.",
            techniqueFa = "چرخش باید از قفسه سینه انجام شود نه فقط با نزدیک کردن آرنج.",
            mistakesEn = listOf("Pulling on neck", "Moving too fast without control"),
            mistakesFa = listOf("کشیدن گردن با دست‌ها", "اجرای بسیار سریع"),
            safetyEn = "Keep chin slightly tucked with a fist-width space under chin.",
            safetyFa = "گردن را در راستای طبیعی ستون فقرات نگه دارید.",
            sets = 3, reps = "16-20", restSeconds = 45, difficulty = "Beginner",
            alternativeIds = listOf("abs_plank"),
            poseType = ExercisePoseType.CORE, imageRes = R.drawable.img_workout_cardio
        ),
        ExerciseItem(
            id = "quads_squat",
            nameEn = "Goblet / Barbell Back Squat",
            nameFa = "اسکوات پا هالتر / گابلت",
            category = "Quadriceps",
            primaryMusclesEn = "Quadriceps, Gluteus Maximus",
            primaryMusclesFa = "چهارسر ران، سرینی بزرگ",
            secondaryMusclesEn = "Core, Erector Spinae, Adductors",
            secondaryMusclesFa = "میان‌تنه، فیله کمر، نزدیک‌کننده ران",
            stepsEn = listOf(
                "Set feet shoulder-width apart with toes slightly turned out.",
                "Brace core, sit hips back and down until thighs are at least parallel.",
                "Drive knees in line with toes and stand up powerfully."
            ),
            stepsFa = listOf(
                "پاها را به اندازه عرض شانه باز کرده و پنجه‌ها را کمی به بیرون بچرخانید.",
                "شکم را سفت کرده و لگن را به عقب و پایین ببرید تا ران موازی زمین شود.",
                "زانوها را در راستای پنجه نگه داشته و با قدرت به بالا برگردید."
            ),
            techniqueEn = "Maintain a tripod foot (heel, big toe, pinky toe) glued to the floor.",
            techniqueFa = "تمام کف پا به‌ویژه پاشنه باید محکم روی زمین بماند.",
            mistakesEn = listOf("Knees caving inward", "Heels lifting off floor", "Rounding lower back"),
            mistakesFa = listOf("جمع شدن زانوها به داخل", "بلند شدن پاشنه از زمین", "گرد شدن کمر"),
            safetyEn = "Use Goblet Squat if mobility limits barbell depth.",
            safetyFa = "اگر انعطاف‌پذیری کافی ندارید، با اسکوات دمبل گابلت شروع کنید.",
            sets = 4, reps = "8-12", restSeconds = 90, difficulty = "Intermediate",
            alternativeIds = listOf("quads_lunge"),
            poseType = ExercisePoseType.SQUAT, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "quads_lunge",
            nameEn = "Walking / Split Dumbbell Lunge",
            nameFa = "لانگز دمبل متناوب",
            category = "Quadriceps",
            primaryMusclesEn = "Quadriceps, Glutes",
            primaryMusclesFa = "چهارسر ران، باسن",
            secondaryMusclesEn = "Hamstrings, Core Stabilizers",
            secondaryMusclesFa = "پشت ران، میان‌تنه",
            stepsEn = listOf(
                "Step forward into a balanced split stance.",
                "Lower back knee gently toward the floor keeping front shin vertical.",
                "Push through front heel to return or step forward."
            ),
            stepsFa = listOf(
                "یک گام متعادل به جلو بردارید.",
                "زانوی عقب را به آرامی به زمین نزدیک کنید در حالی که ساق پای جلو عمودی است.",
                "با فشار پاشنه پای جلو به وضعیت ایستاده برگردید."
            ),
            techniqueEn = "Keep torso tall with slight natural forward lean.",
            techniqueFa = "بالاتنه را صاف و متعادل نگه دارید.",
            mistakesEn = listOf("Knee slamming onto floor", "Front foot too narrow (tightrope stance)"),
            mistakesFa = listOf("کوبیدن زانو به زمین", "قرار دادن پاها در یک خط باریک"),
            safetyEn = "Perform stationary split squats if balance is challenging.",
            safetyFa = "در صورت مشکل تعادل، حرکت را به صورت ثابت اجرا کنید.",
            sets = 3, reps = "10 / leg", restSeconds = 75, difficulty = "Beginner",
            alternativeIds = listOf("quads_squat"),
            poseType = ExercisePoseType.SQUAT, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "hamstrings_rdl",
            nameEn = "Romanian Deadlift (RDL)",
            nameFa = "ددلیفت رومانیایی دمبل / هالتر",
            category = "Hamstrings",
            primaryMusclesEn = "Hamstrings, Gluteus Maximus",
            primaryMusclesFa = "پشت ران (همسترینگ)، باسن",
            secondaryMusclesEn = "Erector Spinae, Forearms",
            secondaryMusclesFa = "فیله کمر، ساعد",
            stepsEn = listOf(
                "Stand with slight knee bend and weights resting in front of thighs.",
                "Push hips straight backward while keeping weights close to legs.",
                "Stop at mid-shin when hamstrings feel a deep stretch, then drive hips forward."
            ),
            stepsFa = listOf(
                "با زانوی کمی خم بایستید و وزنه را مقابل ران نگه دارید.",
                "لگن را به عقب بدهید و وزنه را چسبیده به پاها پایین ببرید.",
                "با احساس کشش در پشت ران، لگن را به جلو هدایت کرده و صاف بایستید."
            ),
            techniqueEn = "Imagine closing a car door with your hips while keeping your spine neutral.",
            techniqueFa = "ستون فقرات را کاملاً صاف نگه دارید و حرکت فقط از مفصل لگن باشد.",
            mistakesEn = listOf("Bending into a squat", "Rounding lower back", "Letting bar drift away from shins"),
            mistakesFa = listOf("خم کردن بیش از حد زانو مثل اسکوات", "گرد کردن کمر", "دور شدن وزنه از پاها"),
            safetyEn = "Never sacrifice lumbar neutrality for extra depth.",
            safetyFa = "هرگز برای پایین‌تر رفتن، کمر خود را گرد نکنید.",
            sets = 4, reps = "8-10", restSeconds = 90, difficulty = "Intermediate",
            alternativeIds = listOf("glutes_hip_thrust"),
            poseType = ExercisePoseType.HINGE, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "glutes_hip_thrust",
            nameEn = "Glute Bridge / Barbell Hip Thrust",
            nameFa = "هیپ تراست و پل باسن",
            category = "Glutes",
            primaryMusclesEn = "Gluteus Maximus & Medius",
            primaryMusclesFa = "عضلات سرینی بزرگ و میانی",
            secondaryMusclesEn = "Hamstrings, Core",
            secondaryMusclesFa = "پشت ران، میان‌تنه",
            stepsEn = listOf(
                "Rest upper back across bench edge with feet flat and shins vertical at top.",
                "Drive through heels to lift hips until torso is horizontal.",
                "Pause 1 second squeezing glutes, then lower with control."
            ),
            stepsFa = listOf(
                "پشت کتف‌ها را روی لبه نیمکت قرار دهید و کف پاها را روی زمین بگذارید.",
                "با فشار پاشنه‌ها لگن را بالا بیاورید تا تنه افقی شود.",
                "یک ثانیه در اوج انقباض مکث کرده و با کنترل پایین بیاورید."
            ),
            techniqueEn = "Keep chin tucked and ribs down—do not hyperextend lower back.",
            techniqueFa = "چانه را کمی به سینه نزدیک کنید تا از فشار به کمر جلوگیری شود.",
            mistakesEn = listOf("Hyperextending lower back", "Feet placed too far forward"),
            mistakesFa = listOf("قوس بیش از حد کمر", "فاصله زیاد پاها از بدن"),
            safetyEn = "Use a barbell pad across hip crease for comfort.",
            safetyFa = "برای راحتی بیشتر از پد هالتر روی لگن استفاده کنید.",
            sets = 4, reps = "10-12", restSeconds = 75, difficulty = "Beginner",
            alternativeIds = listOf("hamstrings_rdl"),
            poseType = ExercisePoseType.HINGE, imageRes = R.drawable.img_workout_strength
        ),
        ExerciseItem(
            id = "calves_raise",
            nameEn = "Standing / Single-Leg Calf Raise",
            nameFa = "ساق پا ایستاده تک‌پا / جفت",
            category = "Calves",
            primaryMusclesEn = "Gastrocnemius & Soleus",
            primaryMusclesFa = "دوقلو و نعلی ساق پا",
            secondaryMusclesEn = "Foot Intrinsic Stabilizers",
            secondaryMusclesFa = "عضلات پایدارکننده مچ پا",
            stepsEn = listOf(
                "Stand with balls of feet on a step edge.",
                "Lower heels slowly for a 2-second deep stretch.",
                "Press onto toes as high as possible and pause 1 second."
            ),
            stepsFa = listOf(
                "سینه پا را روی لبه پله یا استپ قرار دهید.",
                "پاشنه‌ها را به آرامی پایین ببرید تا کشش ۲ ثانیه‌ای ایجاد شود.",
                "تا حداکثر توان روی پنجه بالا آمده و ۱ ثانیه مکث کنید."
            ),
            techniqueEn = "Avoid bouncing at the bottom; pause at both bottom and top.",
            techniqueFa = "از پرش در پایین حرکت خودداری کرده و در بالا و پایین مکث کنید.",
            mistakesEn = listOf("Fast bouncy reps", "Shortened range of motion"),
            mistakesFa = listOf("اجرای سریع و فنری", "دامنه حرکتی ناقص"),
            safetyEn = "Hold a rail or wall lightly for stability.",
            safetyFa = "برای تعادل بهتر دست خود را به دیوار یا میله بگیرید.",
            sets = 4, reps = "15-20", restSeconds = 45, difficulty = "Beginner",
            alternativeIds = listOf("quads_lunge"),
            poseType = ExercisePoseType.RAISE, imageRes = R.drawable.img_workout_cardio
        ),
        ExerciseItem(
            id = "fullbody_burpee_kb",
            nameEn = "Kettlebell Swing / Athletic Burpee",
            nameFa = "سوئینگ کتل‌بل / برپی ورزشی",
            category = "Full Body",
            primaryMusclesEn = "Full Body Posterior Chain, Core, Quads",
            primaryMusclesFa = "کل بدن، زنجیره خلفی، شکم و پا",
            secondaryMusclesEn = "Shoulders, Cardiovascular System",
            secondaryMusclesFa = "سرشانه و سیستم قلبی‌عروقی",
            stepsEn = listOf(
                "Start in athletic stance with chest tall and core tight.",
                "Execute crisp hip hinge (for swing) or controlled squat-to-plank (for burpee).",
                "Drive explosively and breathe rhythmically."
            ),
            stepsFa = listOf(
                "در وضعیت ورزشی با سینه صاف و شکم منقبض بایستید.",
                "لگن را به عقب داده و با انفجار لگن حرکت را اجرا کنید.",
                "ریتم تنفس را منظم و کنترل‌شده حفظ کنید."
            ),
            techniqueEn = "Maintain crisp posture even as heart rate climbs.",
            techniqueFa = "حتی با بالا رفتن ضربان قلب، فرم صحیح ستون فقرات را حفظ کنید.",
            mistakesEn = listOf("Rounding back when fatigued", "Landing stiff-legged"),
            mistakesFa = listOf("قوز کردن کمر هنگام خستگی", "فرود آمدن با زانوی صاف"),
            safetyEn = "Use step-back burpees for a low-impact joint-friendly option.",
            safetyFa = "برای کاهش فشار به مفاصل می‌توانید برپی بدون پرش انجام دهید.",
            sets = 4, reps = "35 sec work", restSeconds = 45, difficulty = "Intermediate",
            alternativeIds = listOf("quads_squat", "chest_pushup"),
            poseType = ExercisePoseType.CARDIO, imageRes = R.drawable.img_workout_cardio
        )
    )

    val muscleRegions: List<MuscleRegionInfo> = listOf(
        MuscleRegionInfo(
            id = "chest", nameEn = "Chest (Pectorals)", nameFa = "سینه", isFront = true,
            roleEn = "Horizontal pressing, arm adduction, and upper-body pushing power.",
            roleFa = "مسئول حرکات پرس افقی، نزدیک کردن بازوها و قدرت بالاتنه.",
            frequencyEn = "2x / week (10–16 weekly sets)", frequencyFa = "۲ بار در هفته (۱۰ تا ۱۶ ست)",
            recoveryEn = "Allow 48–72 hours between heavy pressing sessions.",
            recoveryFa = "۴۸ تا ۷۲ ساعت فاصله بین جلسات سنگین سینه در نظر بگیرید.",
            beginnerFocusEn = "Push-ups & Incline Dumbbell Press (3x10-12)",
            intermediateFocusEn = "Barbell Bench + Incline DB + Cable Fly",
            advancedFocusEn = "Heavy Bench + Weighted Dips + Mechanical Drop Sets"
        ),
        MuscleRegionInfo(
            id = "shoulders", nameEn = "Shoulders (Deltoids)", nameFa = "سرشانه", isFront = true,
            roleEn = "Overhead pressing, arm elevation, and upper-torso width.",
            roleFa = "مسئول پرس بالای سر، بالا بردن دست‌ها و پهنای بالاتنه.",
            frequencyEn = "2–3x / week (12–18 weekly sets)", frequencyFa = "۲ تا ۳ بار در هفته",
            recoveryEn = "Warm up rotator cuffs thoroughly before overhead pressing.",
            recoveryFa = "پیش از تمرین سرشانه حتماً عضلات چرخاننده شانه را گرم کنید.",
            beginnerFocusEn = "Seated DB Press + Lateral Raise",
            intermediateFocusEn = "Overhead Press + Lateral Raise + Face Pull",
            advancedFocusEn = "Push Press + Cable Lateral + Rear Delt Superset"
        ),
        MuscleRegionInfo(
            id = "biceps", nameEn = "Biceps", nameFa = "جلو بازو", isFront = true,
            roleEn = "Elbow flexion and forearm supination.",
            roleFa = "خم کردن آرنج و چرخش ساعد به بیرون.",
            frequencyEn = "2x / week (8–14 weekly sets)", frequencyFa = "۲ بار در هفته",
            recoveryEn = "Recover quickly; avoid swinging to protect elbow tendons.",
            recoveryFa = "ریکاوری سریع دارند؛ از تاب دادن وزنه برای سلامت تاندون پرهیز کنید.",
            beginnerFocusEn = "DB Curls + Hammer Curls",
            intermediateFocusEn = "EZ-Bar Curl + Incline DB Curl",
            advancedFocusEn = "Preacher Curl + Cable Peak Contraction"
        ),
        MuscleRegionInfo(
            id = "forearms", nameEn = "Forearms", nameFa = "ساعد", isFront = true,
            roleEn = "Grip strength and wrist stabilization across all pulling lifts.",
            roleFa = "قدرت پنجه و ثبات مچ در تمام حرکات کششی و پرسی.",
            frequencyEn = "2x / week after pulling days", frequencyFa = "۲ بار در هفته پس از تمرین پشت",
            recoveryEn = "Stretch wrist flexors gently post-workout.",
            recoveryFa = "پس از تمرین عضلات ساعد را به آرامی بکشید.",
            beginnerFocusEn = "Hammer Curls + Wrist Curls",
            intermediateFocusEn = "Farmer's Carries + Reverse Curls",
            advancedFocusEn = "Dead Hangs + Heavy Wrist Rollers"
        ),
        MuscleRegionInfo(
            id = "abs", nameEn = "Abs (Core)", nameFa = "شکم", isFront = true,
            roleEn = "Spinal stability, force transfer, and posture control.",
            roleFa = "ثبات ستون فقرات، انتقال نیرو و فرم صحیح بدن.",
            frequencyEn = "3x / week (8–12 sets)", frequencyFa = "۳ بار در هفته",
            recoveryEn = "Focus on controlled breathing and posterior pelvic tilt.",
            recoveryFa = "روی تنفس کنترل‌شده و انقباض عمیق شکم تمرکز کنید.",
            beginnerFocusEn = "Forearm Plank + Dead Bug",
            intermediateFocusEn = "Lying Leg Raise + Cable Crunch",
            advancedFocusEn = "Hanging Leg Raise + Ab Wheel Rollout"
        ),
        MuscleRegionInfo(
            id = "obliques", nameEn = "Obliques", nameFa = "پهلو", isFront = true,
            roleEn = "Torso rotation, anti-rotation, and waist stabilization.",
            roleFa = "چرخش تنه و تثبیت کمر در حرکات ورزشی.",
            frequencyEn = "2–3x / week", frequencyFa = "۲ تا ۳ بار در هفته",
            recoveryEn = "Combine rotational crunches with anti-rotation side planks.",
            recoveryFa = "حرکات چرخشی را با پلانک پهلو ترکیب کنید.",
            beginnerFocusEn = "Side Plank + Bicycle Crunch",
            intermediateFocusEn = "Pallof Press + Russian Twist",
            advancedFocusEn = "Cable Woodchoppers + Windshield Wipers"
        ),
        MuscleRegionInfo(
            id = "quadriceps", nameEn = "Quadriceps", nameFa = "چهارسر ران", isFront = true,
            roleEn = "Knee extension, squatting, jumping, and sprinting power.",
            roleFa = "باز کردن زانو، قدرت اسکوات، پرش و دویدن.",
            frequencyEn = "2x / week (12–16 sets)", frequencyFa = "۲ بار در هفته",
            recoveryEn = "Requires 48–72 hours recovery plus hydration and electrolytes.",
            recoveryFa = "نیازمند ۴۸ تا ۷۲ ساعت ریکاوری، آب و خواب کافی.",
            beginnerFocusEn = "Goblet Squat + Bodyweight Lunge",
            intermediateFocusEn = "Barbell Squat + Walking Lunges",
            advancedFocusEn = "Front Squat + Bulgarian Split Squat"
        ),
        MuscleRegionInfo(
            id = "calves", nameEn = "Calves", nameFa = "ساق پا", isFront = true,
            roleEn = "Ankle plantarflexion, walking/running efficiency, and balance.",
            roleFa = "حرکت مچ پا، تعادل و کارایی در دویدن و پرش.",
            frequencyEn = "2–3x / week", frequencyFa = "۲ تا ۳ بار در هفته",
            recoveryEn = "Pause at bottom stretch on every rep to avoid Achilles rebound.",
            recoveryFa = "در پایین حرکت ۲ ثانیه مکث کنید تا عضله واقعاً درگیر شود.",
            beginnerFocusEn = "Standing Calf Raises",
            intermediateFocusEn = "Single-Leg Step Raises",
            advancedFocusEn = "Heavy Standing + Seated Calf Supersets"
        ),
        MuscleRegionInfo(
            id = "back", nameEn = "Back & Lats", nameFa = "پشت و زیربغل", isFront = false,
            roleEn = "Vertical and horizontal pulling, posture alignment, and spinal support.",
            roleFa = "حرکات کششی عمودی و افقی، اصلاح قوز و حمایت از ستون فقرات.",
            frequencyEn = "2x / week (14–20 sets)", frequencyFa = "۲ بار در هفته",
            recoveryEn = "Balance vertical pulls (pulldowns) with horizontal rows.",
            recoveryFa = "تعادل بین حرکات کشش از بالا و پارویی را رعایت کنید.",
            beginnerFocusEn = "Lat Pulldown + Single-Arm DB Row",
            intermediateFocusEn = "Pull-Ups + Barbell Row + Face Pull",
            advancedFocusEn = "Weighted Pull-Ups + Chest-Supported Row"
        ),
        MuscleRegionInfo(
            id = "triceps", nameEn = "Triceps", nameFa = "پشت بازو", isFront = false,
            roleEn = "Elbow extension—comprises ~2/3 of upper arm mass.",
            roleFa = "باز کردن مفصل آرنج و بخش عمده حجم بازو.",
            frequencyEn = "2x / week", frequencyFa = "۲ بار در هفته",
            recoveryEn = "Pair overhead long-head work with cable pushdowns.",
            recoveryFa = "حرکات بالای سر را با سیم‌کش ترکیب کنید.",
            beginnerFocusEn = "Rope Pushdowns",
            intermediateFocusEn = "Rope Pushdown + Overhead DB Extension",
            advancedFocusEn = "Skullcrushers + Weighted Dips"
        ),
        MuscleRegionInfo(
            id = "glutes", nameEn = "Glutes", nameFa = "باسن (سرینی)", isFront = false,
            roleEn = "Hip extension, pelvic stability, and athletic propulsion.",
            roleFa = "باز کردن لگن، ثبات کمر و قدرت انفجاری پایین‌تنه.",
            frequencyEn = "2–3x / week", frequencyFa = "۲ تا ۳ بار در هفته",
            recoveryEn = "Prioritize full hip lockout and glute bridges.",
            recoveryFa = "بر انقباض کامل در بالای حرکت تمرکز کنید.",
            beginnerFocusEn = "Glute Bridges + Split Squats",
            intermediateFocusEn = "Barbell Hip Thrust + Lunges",
            advancedFocusEn = "Heavy Hip Thrust + Deficit Sumo Deadlift"
        ),
        MuscleRegionInfo(
            id = "hamstrings", nameEn = "Hamstrings", nameFa = "پشت ران", isFront = false,
            roleEn = "Hip hinging and knee flexion; protects ACL and sprint speed.",
            roleFa = "خم کردن زانو و لولای لگن؛ محافظت از زانو در دویدن.",
            frequencyEn = "2x / week", frequencyFa = "۲ بار در هفته",
            recoveryEn = "Eccentric hinges (RDLs) need 72 hours recovery if sore.",
            recoveryFa = "پس از حرکات کششی سنگین مثل ددلیفت رومانیایی ۷۲ ساعت استراحت بدهید.",
            beginnerFocusEn = "Dumbbell RDL + Glute Ham Bridge",
            intermediateFocusEn = "Barbell RDL + Seated Leg Curl",
            advancedFocusEn = "Stiff-Legged Deadlift + Nordic Curl"
        )
    )

    val warmUpMovements: List<WarmUpCoolDownItem> = listOf(
        WarmUpCoolDownItem(
            id = "wu_walk", isWarmUp = true,
            nameEn = "Brisk Marching / Light Walk", nameFa = "راه رفتن سریع و درجا",
            durationSec = 120, targetEn = "Cardiovascular Pulse & Core Temp", targetFa = "افزایش ضربان قلب و دمای بدن",
            instructionsEn = "Walk briskly or march in place swinging arms naturally to elevate heart rate.",
            instructionsFa = "با گام‌های سریع و حرکت طبیعی دست‌ها به مدت ۲ دقیقه راه بروید تا بدن گرم شود.",
            poseType = ExercisePoseType.CARDIO
        ),
        WarmUpCoolDownItem(
            id = "wu_jog", isWarmUp = true,
            nameEn = "Light Jogging / High Knees", nameFa = "نرم‌دوی سبک",
            durationSec = 90, targetEn = "Lower Body Blood Flow", targetFa = "گردش خون پایین‌تنه",
            instructionsEn = "Jog lightly on the balls of your feet keeping shoulders relaxed.",
            instructionsFa = "با گام‌های نرم و شانه‌های آزاد به آرامی درجا بدوید.",
            poseType = ExercisePoseType.CARDIO
        ),
        WarmUpCoolDownItem(
            id = "wu_joints", isWarmUp = true,
            nameEn = "Shoulder, Hip & Ankle Joint Rotations", nameFa = "چرخش مفاصل شانه، لگن و مچ",
            durationSec = 90, targetEn = "Synovial Joint Lubrication", targetFa = "روان‌سازی مفاصل",
            instructionsEn = "Perform 10 slow controlled circles forward and backward for shoulders, hips, and ankles.",
            instructionsFa = "برای شانه‌ها، لگن و مچ پا ۱۰ چرخش آرام به جلو و عقب انجام دهید.",
            poseType = ExercisePoseType.RAISE
        ),
        WarmUpCoolDownItem(
            id = "wu_dynamic", isWarmUp = true,
            nameEn = "World's Greatest Stretch & Leg Swings", nameFa = "کشش پویای کامل و نوسان پا",
            durationSec = 90, targetEn = "Hip Flexors, Thoracic Spine, Hamstrings", targetFa = "لگن، ستون فقرات و پشت ران",
            instructionsEn = "Step into a deep lunge, rotate chest toward front knee, then alternate sides smoothly.",
            instructionsFa = "یک گام لانگز عمیق بردارید، سینه را به سمت زانوی جلو بچرخانید و سمت دیگر را تکرار کنید.",
            poseType = ExercisePoseType.SQUAT
        ),
        WarmUpCoolDownItem(
            id = "wu_activation", isWarmUp = true,
            nameEn = "Scapular Push-Ups & Glute Bridges", nameFa = "فعال‌سازی کتف و باسن",
            durationSec = 90, targetEn = "Muscle Activation & Mind-Muscle Connection", targetFa = "فعال‌سازی عصبی عضلات",
            instructionsEn = "Perform 12 scapular push-ups and 12 bodyweight glute bridges before your first working set.",
            instructionsFa = "۱۲ تکرار شنای کتفی و ۱۲ تکرار پل باسن پیش از ست اصلی انجام دهید.",
            poseType = ExercisePoseType.PRESS
        )
    )

    val coolDownMovements: List<WarmUpCoolDownItem> = listOf(
        WarmUpCoolDownItem(
            id = "cd_walk", isWarmUp = false,
            nameEn = "Slow Intensity Taper Walk", nameFa = "راه رفتن آرام برای کاهش ضربان",
            durationSec = 120, targetEn = "Heart Rate Recovery", targetFa = "بازگشت تدریجی ضربان قلب",
            instructionsEn = "Walk slowly around the floor letting breathing settle back to normal.",
            instructionsFa = "آرام راه بروید تا تنفس و ضربان قلب به تدریج به حالت عادی برگردد.",
            poseType = ExercisePoseType.CARDIO
        ),
        WarmUpCoolDownItem(
            id = "cd_chest_back", isWarmUp = false,
            nameEn = "Doorway Chest & Child's Pose Stretch", nameFa = "کشش ایستا سینه و کمر",
            durationSec = 90, targetEn = "Pectorals, Lats, Lower Back", targetFa = "عضلات سینه، زیربغل و کمر",
            instructionsEn = "Hold each static stretch gently for 30 seconds without bouncing.",
            instructionsFa = "هر کشش ایستا را ۳۰ ثانیه بدون فشار ناگهانی نگه دارید.",
            poseType = ExercisePoseType.CORE
        ),
        WarmUpCoolDownItem(
            id = "cd_legs", isWarmUp = false,
            nameEn = "Seated Hamstring & Quad Stretch", nameFa = "کشش ایستا پشت و جلوی ران",
            durationSec = 90, targetEn = "Hamstrings, Quadriceps, Calves", targetFa = "پشت ران، چهارسر و ساق پا",
            instructionsEn = "Hinge gently forward with straight spine; hold 30 seconds per leg.",
            instructionsFa = "با کمر صاف به جلو خم شوید و هر پا را ۳۰ ثانیه بکشید.",
            poseType = ExercisePoseType.HINGE
        ),
        WarmUpCoolDownItem(
            id = "cd_breath", isWarmUp = false,
            nameEn = "4-7-8 Parasympathetic Breathing", nameFa = "تنفس آرام‌بخش ۴-۷-۸",
            durationSec = 120, targetEn = "Nervous System Relaxation", targetFa = "آرام‌سازی سیستم عصبی و کاهش کورتیزول",
            instructionsEn = "Inhale quietly for 4s, hold for 7s, exhale slowly for 8s to activate recovery.",
            instructionsFa = "۴ ثانیه دم عمیق، ۷ ثانیه حبس نفس و ۸ ثانیه بازدم آرام برای ریکاوری سریع‌تر.",
            poseType = ExercisePoseType.CORE
        )
    )

    val fatBurningPrograms: List<FatBurningProgramItem> = listOf(
        FatBurningProgramItem("fb_full_beg", "Full-Body Fat Burning", "چربی‌سوزی کل بدن", "Beginner", "Metabolic Ignition Circuit", "سیرکیت چربی‌سوزی پایه", 22, 210, 45, listOf("quads_squat", "chest_pushup", "abs_plank")),
        FatBurningProgramItem("fb_full_adv", "Full-Body Fat Burning", "چربی‌سوزی کل بدن", "Advanced", "Inferno Full-Body Torch", "چربی‌سوزی پیشرفته کل بدن", 35, 420, 30, listOf("fullbody_burpee_kb", "quads_lunge", "chest_pushup", "abs_hanging_raise")),
        FatBurningProgramItem("fb_abs_int", "Abdominal & Core", "چربی‌سوزی شکم و مرکزی", "Intermediate", "Core Shred Protocol", "پروتکل فرم‌دهی شکم", 20, 180, 30, listOf("abs_plank", "abs_hanging_raise", "obliques_russian_twist")),
        FatBurningProgramItem("fb_waist_beg", "Waist & Oblique", "فرم‌دهی کمر و پهلو", "Beginner", "Sculpted Waist Flow", "تمرین تخصصی پهلو و کمر", 18, 160, 35, listOf("obliques_russian_twist", "abs_plank")),
        FatBurningProgramItem("fb_lower_int", "Lower-Body Fat Burning", "چربی‌سوزی پایین‌تنه", "Intermediate", "Glute & Leg Burner", "سوزاننده چربی ران و باسن", 28, 310, 40, listOf("quads_squat", "quads_lunge", "glutes_hip_thrust", "calves_raise")),
        FatBurningProgramItem("fb_upper_int", "Upper-Body Workouts", "تمرین بالاتنه چربی‌سوز", "Intermediate", "Upper Tone & Burn", "فرم‌دهی بالاتنه", 26, 260, 45, listOf("chest_incline_db", "back_db_row", "shoulders_lateral_raise", "triceps_pushdown")),
        FatBurningProgramItem("fb_hiit_adv", "HIIT Training", "تمرین اینتروال شدید (HIIT)", "Advanced", "20-Min Tabata HIIT", "اینتروال شدید ۲۰ دقیقه‌ای", 20, 320, 20, listOf("fullbody_burpee_kb", "quads_lunge", "abs_hanging_raise")),
        FatBurningProgramItem("fb_lowimpact_beg", "Low-Impact Fat Burning", "چربی‌سوزی کم‌فشار (بدون پرش)", "Beginner", "Joint-Friendly Burn", "چربی‌سوزی ایمن برای مفاصل", 25, 200, 45, listOf("glutes_hip_thrust", "chest_pushup", "abs_plank", "calves_raise")),
        FatBurningProgramItem("fb_home_int", "Home Fat Burning", "چربی‌سوزی در منزل", "Intermediate", "Zero-Equipment Sweat", "چربی‌سوزی خانگی بدون دستگاه", 25, 275, 35, listOf("chest_pushup", "quads_lunge", "obliques_russian_twist", "fullbody_burpee_kb")),
        FatBurningProgramItem("fb_gym_adv", "Gym Fat Burning", "چربی‌سوزی باشگاهی", "Advanced", "Barbell & Cable Complex", "سوپرست چربی‌سوز باشگاهی", 40, 460, 45, listOf("quads_squat", "back_lat_pulldown", "chest_bench_press", "hamstrings_rdl"))
    )

    val cardioActivities: List<CardioActivityItem> = listOf(
        CardioActivityItem("c_walking", "Brisk Walking", "پیاده‌روی تند", 4.3, 40, "Low–Moderate", "سبک تا متوسط", "Beginner", "55–65% Max HR", "Great for active recovery and daily fat oxidation.", "عالی برای ریکاوری فعال و چربی‌سوزی پایدار."),
        CardioActivityItem("c_running", "Outdoor Running", "دویدن در فضای باز", 9.8, 30, "Vigorous", "شدید", "Intermediate", "75–85% Max HR", "Maintain upright posture and midfoot strike.", "قامتی صاف داشته باشید و با میانه پا فرود بیایید."),
        CardioActivityItem("c_treadmill", "Incline Treadmill Intervals", "تردمیل شیب‌دار", 8.0, 28, "Moderate–High", "متوسط تا شدید", "Beginner", "65–80% Max HR", "12% incline walk spares knees while burning big calories.", "شیب ۱۲٪ فشار زانو را کم و کالری‌سوزی را بالا می‌برد."),
        CardioActivityItem("c_stat_bike", "Stationary Cycling", "دوچرخه ثابت", 7.0, 35, "Moderate", "متوسط", "Beginner", "65–75% Max HR", "Set saddle height to slight knee bend at bottom.", "ارتفاع زین را طوری تنظیم کنید که زانو در پایین کمی خم بماند."),
        CardioActivityItem("c_out_bike", "Outdoor Cycling", "دوچرخه‌سواری جاده‌ای", 8.5, 45, "Moderate–High", "متوسط تا شدید", "Intermediate", "70–80% Max HR", "Keep cadence 80–90 RPM on flat roads.", "ریتم رکاب زدن را بین ۸۰ تا ۹۰ دور در دقیقه حفظ کنید."),
        CardioActivityItem("c_swim", "Lap Swimming", "شنای ورزشی", 8.3, 35, "Moderate–High", "متوسط تا شدید", "Intermediate", "70–80% Max HR", "Full-body zero-impact cardiovascular conditioning.", "تقویت کامل قلب و عضلات بدون فشار به مفاصل."),
        CardioActivityItem("c_jumprope", "Jump Rope Conditioning", "طناب‌زنی حرفه‌ای", 11.0, 15, "High Intensity", "پرفشار", "Advanced", "80–90% Max HR", "Bounce lightly 2 cm off floor using wrists.", "پرش‌های کوتاه ۲ سانتی‌متری با چرخش مچ دست انجام دهید."),
        CardioActivityItem("c_elliptical", "Elliptical Trainer", "الپتیکال", 6.5, 30, "Moderate", "متوسط", "Beginner", "65–75% Max HR", "Push and pull handles to engage upper body.", "با هل دادن و کشیدن دسته‌ها بالاتنه را هم درگیر کنید."),
        CardioActivityItem("c_stairs", "Stair Climbing", "پله‌نوردی", 9.0, 20, "High Intensity", "شدید", "Intermediate", "75–85% Max HR", "Avoid leaning weight onto handrails.", "وزن بدن را روی دستگیره‌ها نیندازید تا پاها کامل کار کنند."),
        CardioActivityItem("c_home_cardio", "Home Bodyweight Cardio", "کاردیو خانگی بدون وسیله", 7.5, 25, "Moderate–High", "متوسط تا شدید", "Beginner", "70–80% Max HR", "Combine jumping jacks, mountain climbers, and shadow boxing.", "ترکیب پروانه، کوهنوردی و بوکس درجا در خانه.")
    )

    fun buildDefaultWeeklyPlan(profile: UserProfile): WeeklyPlan {
        val daysCount = profile.trainingDaysPerWeek.coerceIn(1, 7)
        val dayNamesEn = listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
        val dayNamesFa = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه")

        val templateSplits = listOf(
            Triple("Chest & Triceps", "سینه و پشت بازو", listOf("chest_bench_press", "chest_incline_db", "triceps_pushdown", "triceps_overhead_ext")),
            Triple("Cardio & Abs", "کاردیو و شکم", listOf("fullbody_burpee_kb", "abs_plank", "abs_hanging_raise", "obliques_russian_twist")),
            Triple("Back & Biceps", "پشت و جلو بازو", listOf("back_lat_pulldown", "back_db_row", "biceps_barbell_curl", "biceps_hammer_curl")),
            Triple("Legs & Glutes", "پا و باسن", listOf("quads_squat", "quads_lunge", "hamstrings_rdl", "glutes_hip_thrust", "calves_raise")),
            Triple("Shoulders & Core", "سرشانه و میان‌تنه", listOf("shoulders_ohp", "shoulders_lateral_raise", "abs_plank", "obliques_russian_twist")),
            Triple("Fat-Burning HIIT", "چربی‌سوزی و استقامت", listOf("fullbody_burpee_kb", "chest_pushup", "quads_lunge", "abs_plank")),
            Triple("Full-Body Strength", "قدرتی کل بدن", listOf("quads_squat", "chest_bench_press", "back_db_row", "shoulders_ohp"))
        )

        var splitIdx = 0
        val days = (0 until 7).map { idx ->
            val shouldTrain = when {
                daysCount == 7 -> true
                daysCount == 1 -> idx == 0
                daysCount == 2 -> idx in listOf(0, 3)
                daysCount == 3 -> idx in listOf(0, 2, 4)
                daysCount == 4 -> idx in listOf(0, 1, 3, 5)
                daysCount == 5 -> idx in listOf(0, 1, 2, 4, 5)
                else -> idx != 6
            }
            if (!shouldTrain) {
                PlanDay(
                    dayIndex = idx,
                    dayNameEn = dayNamesEn[idx],
                    dayNameFa = dayNamesFa[idx],
                    focusEn = "Rest & Active Recovery",
                    focusFa = "استراحت و ریکاوری فعال",
                    restDay = true,
                    estimatedCalories = 120,
                    durationMinutes = 20,
                    exercises = emptyList()
                )
            } else {
                val (focusEn, focusFa, exIds) = templateSplits[splitIdx % templateSplits.size]
                splitIdx++
                val planEx = exIds.mapNotNull { id -> exercises.find { it.id == id } }.map { ex ->
                    PlanExercise(
                        exerciseId = ex.id,
                        nameEn = ex.nameEn,
                        nameFa = ex.nameFa,
                        muscleGroup = ex.category,
                        sets = ex.sets,
                        reps = ex.reps,
                        restSeconds = ex.restSeconds
                    )
                }
                PlanDay(
                    dayIndex = idx,
                    dayNameEn = dayNamesEn[idx],
                    dayNameFa = dayNamesFa[idx],
                    focusEn = focusEn,
                    focusFa = focusFa,
                    restDay = false,
                    estimatedCalories = (profile.workoutDurationMin * 7).coerceIn(180, 600),
                    durationMinutes = profile.workoutDurationMin,
                    exercises = planEx
                )
            }
        }

        val isFa = profile.preferredLanguage == "fa"
        return WeeklyPlan(
            title = if (isFa) "برنامه هفتگی هوشمند و تطبیقی" else "Smart Adaptive Weekly Split",
            goalSummary = if (isFa) "برنامه اختصاصی $daysCount روز در هفته" else "Customized ${daysCount}-day schedule for ${profile.trainingLocation} (${profile.fitnessLevel})",
            days = days,
            generatedByAi = false
        )
    }

    val dietCategories = listOf(
        "balanced" to ("Balanced Nutrition" to "تغذیه متعادل"),
        "fat_loss" to ("Fat-Loss Diet" to "رژیم چربی‌سوزی"),
        "muscle_building" to ("Muscle-Building Diet" to "رژیم عضله‌سازی"),
        "high_protein" to ("High-Protein Diet" to "رژیم پرپروتئین"),
        "budget" to ("Budget-Friendly Diet" to "رژیم اقتصادی"),
        "vegetarian" to ("Vegetarian Diet" to "رژیم گیاهخواری"),
        "maintenance" to ("Weight-Maintenance" to "تثبیت وزن")
    )

    fun buildDefaultMealPlan(metrics: SmartBodyMetrics, dietCategory: String): MealPlan {
        val factor = (metrics.dailyCalorieTarget / 2100.0).coerceIn(0.7, 1.5)
        fun scaled(v: Int) = (v * factor).toInt()
        val isVeg = dietCategory == "vegetarian"

        val meals = listOf(
            PlannedMeal(
                mealType = "Breakfast",
                nameEn = if (isVeg) "Greek Yogurt Berry & Chia Oats" else "High-Protein Egg White & Oat Scramble",
                nameFa = if (isVeg) "اوتمیل ماست یونانی و چیا" else "املت سفیده تخم‌مرغ با جو دوسر و آووکادو",
                calories = scaled(440), proteinG = scaled(32), carbsG = scaled(48), fatG = scaled(12),
                cookingMinutes = 10,
                ingredients = if (isVeg) listOf("60g rolled oats", "180g Greek yogurt", "1 tbsp chia seeds", "80g mixed berries")
                else listOf("4 egg whites + 1 whole egg", "50g rolled oats", "50g avocado", "Spinach & cherry tomatoes"),
                steps = listOf("Prep ingredients in a bowl or skillet.", "Cook gently on medium heat for 6–8 minutes.", "Serve warm with fresh herbs."),
                substitutions = listOf("Swap oats for whole-grain sourdough", "Swap Greek yogurt for soy skyr")
            ),
            PlannedMeal(
                mealType = "Morning Snack",
                nameEn = "Apple Slices with Natural Almond Butter",
                nameFa = "سیب تازه با کره بادام طبیعی",
                calories = scaled(210), proteinG = scaled(7), carbsG = scaled(24), fatG = scaled(10),
                cookingMinutes = 3,
                ingredients = listOf("1 medium apple", "1 tbsp almond butter", "Cinnamon pinch"),
                steps = listOf("Slice apple evenly.", "Pair with almond butter and dust with cinnamon."),
                substitutions = listOf("Swap almond butter for peanut butter or 25g walnuts")
            ),
            PlannedMeal(
                mealType = "Lunch",
                nameEn = if (isVeg) "Lentil Quinoa Power Bowl" else "Grilled Herb Chicken, Quinoa & Greens Bowl",
                nameFa = if (isVeg) "کاسه پروتئینی عدس و کینوا" else "کاسه مرغ گریل، کینوا و سبزیجات",
                calories = scaled(610), proteinG = scaled(48), carbsG = scaled(58), fatG = scaled(18),
                cookingMinutes = 20,
                ingredients = if (isVeg) listOf("150g cooked lentils", "140g cooked quinoa", "100g tofu", "Kale, cucumber, olive oil")
                else listOf("170g chicken breast", "150g cooked quinoa", "80g avocado", "Mixed greens, lemon-olive dressing"),
                steps = listOf("Season protein with herbs and grill 6 min per side.", "Assemble over warm quinoa and crisp greens.", "Drizzle lemon-olive oil."),
                substitutions = listOf("Swap quinoa for brown rice or sweet potato", "Swap chicken for wild salmon")
            ),
            PlannedMeal(
                mealType = "Afternoon Snack",
                nameEn = "Whey / Plant Protein Shake & Banana",
                nameFa = "شیک پروتئین با موز",
                calories = scaled(250), proteinG = scaled(26), carbsG = scaled(28), fatG = scaled(3),
                cookingMinutes = 2,
                ingredients = listOf("1 scoop protein powder", "1 small banana", "250ml unsweetened almond milk"),
                steps = listOf("Blend or shake chilled until smooth."),
                substitutions = listOf("Swap for 200g low-fat cottage cheese")
            ),
            PlannedMeal(
                mealType = "Dinner",
                nameEn = if (isVeg) "Chickpea & Roasted Vegetable Curry" else "Baked Salmon, Sweet Potato & Asparagus",
                nameFa = if (isVeg) "خوراک نخود و سبزیجات تنوری" else "سالمون تنوری با سیب‌زمینی شیرین و مارچوبه",
                calories = scaled(540), proteinG = scaled(40), carbsG = scaled(46), fatG = scaled(20),
                cookingMinutes = 25,
                ingredients = if (isVeg) listOf("180g chickpeas", "150g sweet potato", "Broccoli & bell peppers", "1 tbsp olive oil")
                else listOf("160g salmon fillet", "160g roasted sweet potato", "120g asparagus", "Lemon & garlic"),
                steps = listOf("Bake at 200°C for 18–20 minutes until tender.", "Season lightly with sea salt, pepper, and lemon."),
                substitutions = listOf("Swap salmon for white fish or lean sirloin")
            ),
            PlannedMeal(
                mealType = "Evening Snack (Optional)",
                nameEn = "Chamomile Tea & Cottage Cheese",
                nameFa = "پنیر کاتیج کم‌چرب و چای بابونه",
                calories = scaled(140), proteinG = scaled(16), carbsG = scaled(6), fatG = scaled(4),
                cookingMinutes = 3,
                ingredients = listOf("130g low-fat cottage cheese", "1 tsp flaxseeds", "Herbal tea"),
                steps = listOf("Top cottage cheese with flaxseeds for slow-digesting overnight protein."),
                substitutions = listOf("Swap for 150g plain Greek yogurt")
            )
        )

        return MealPlan(
            dietCategory = dietCategory,
            dailyCalories = metrics.dailyCalorieTarget,
            proteinG = metrics.proteinGrams,
            carbsG = metrics.carbsGrams,
            fatG = metrics.fatGrams,
            meals = meals,
            groceryList = meals.flatMap { it.ingredients }.distinct(),
            generatedByAi = false
        )
    }

    fun demoAthleteProfile(uid: String, email: String, name: String): UserProfile = UserProfile(
        userId = uid,
        email = email,
        fullName = name.ifBlank { "Alex Mercer" },
        age = 27,
        birthDate = "1999-04-14",
        gender = "male",
        heightCm = 179.0,
        currentWeightKg = 81.5,
        targetWeightKg = 76.0,
        waistCm = 86.0,
        abdomenCm = 89.0,
        chestCm = 103.0,
        hipCm = 97.0,
        armCm = 36.5,
        thighCm = 57.0,
        activityLevel = "moderate",
        experienceLevel = "intermediate",
        fitnessLevel = "intermediate",
        trainingDaysPerWeek = 4,
        workoutDurationMin = 50,
        trainingLocation = "gym",
        equipment = listOf("Dumbbells", "Barbell", "Bench", "Cables", "Pull-Up Bar"),
        medicalConditions = "",
        injuries = "Mild left shoulder tightness",
        physicalLimitations = "",
        allergies = "Peanuts",
        dietaryRestrictions = "High protein, balanced carbs",
        foodPreferences = "Grilled chicken, salmon, oats, Greek yogurt, rice",
        goals = listOf("fat_loss", "muscle_building", "abdominal_fat"),
        preferredLanguage = "fa",
        themeMode = "dark",
        dailyWaterGoalMl = 3000,
        weeklyCardioGoalMin = 150,
        voiceCoachEnabled = true,
        notificationsEnabled = true,
        onboardingCompleted = true,
        xpPoints = 420,
        currentStreak = 5
    )
}
