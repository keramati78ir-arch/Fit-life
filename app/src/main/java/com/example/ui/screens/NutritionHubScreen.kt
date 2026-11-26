package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FitLifeCatalog
import com.example.domain.SmartBodyMetrics
import com.example.localization.LocalAppStrings
import com.example.model.AiRecipeResult
import com.example.model.CatalogMeal
import com.example.model.MealPlan
import com.example.model.NutritionLog
import com.example.model.PlannedMeal
import com.example.model.UserProfile
import com.example.ui.theme.AmberFlame
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NutritionHubScreen(
    profile: UserProfile,
    metrics: SmartBodyMetrics,
    mealPlan: MealPlan,
    nutritionLogs: List<NutritionLog>,
    catalogMeals: List<CatalogMeal>,
    groceryChecked: Set<String>,
    aiMealLoading: Boolean,
    aiRecipesState: UiState<List<AiRecipeResult>>?,
    onGenerateAiMealPlan: (String) -> Unit,
    onLogMeal: (String, String, Int, Int, Int, Int) -> Unit,
    onLogWater: (Int) -> Unit,
    onToggleFavoriteMeal: (String, Boolean) -> Unit,
    onToggleGroceryItem: (String) -> Unit,
    onFindRecipes: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var selectedDiet by remember(mealPlan.dietCategory) { mutableStateOf(mealPlan.dietCategory) }
    var selectedMealDetail by remember { mutableStateOf<PlannedMeal?>(null) }
    var ingredientsInput by remember { mutableStateOf("") }
    var showOnlyFavorites by remember { mutableStateOf(false) }

    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val todayLogs = nutritionLogs.filter { it.dateKey == todayKey }
    val consumedCalories = todayLogs.sumOf { it.calories }
    val consumedProtein = todayLogs.sumOf { it.proteinG }
    val consumedCarbs = todayLogs.sumOf { it.carbsG }
    val consumedFat = todayLogs.sumOf { it.fatG }
    val consumedWaterMl = todayLogs.sumOf { it.waterMl }

    val tabs = listOf(
        strings.todaysMealPlan,
        strings.groceryList,
        strings.recipeFinder
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedSubTab == idx,
                    onClick = { selectedSubTab = idx },
                    text = { Text(label) },
                    modifier = Modifier.testTag("nutrition_tab_$idx")
                )
            }
        }

        when (selectedSubTab) {
            // 0: Daily Meal Plan, Macros & Water
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Nutrition Card with Image
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column {
                                Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_nutrition_bowl),
                                        contentDescription = strings.todaysMealPlan,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                                                    )
                                                )
                                            )
                                    )
                                    Column(
                                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                                    ) {
                                        Text(
                                            text = "${strings.dailyCalories}: $consumedCalories / ${metrics.dailyCalorieTarget} kcal",
                                            style = if (isFa) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (isFa) "کالری باقیمانده: ${(metrics.dailyCalorieTarget - consumedCalories).coerceAtLeast(0)} کیلوکالری"
                                            else "Remaining today: ${(metrics.dailyCalorieTarget - consumedCalories).coerceAtLeast(0)} kcal",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MacroBar(strings.protein, consumedProtein, metrics.proteinGrams, MaterialTheme.colorScheme.primary)
                                    MacroBar(strings.carbs, consumedCarbs, metrics.carbsGrams, CyanPulse)
                                    MacroBar(strings.fat, consumedFat, metrics.fatGrams, AmberFlame)
                                }
                            }
                        }
                    }

                    // Water Intake Card
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocalDrink, contentDescription = null, tint = CyanPulse)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(strings.waterIntake, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = "$consumedWaterMl / ${profile.dailyWaterGoalMl} ml",
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = CyanPulse,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (consumedWaterMl / profile.dailyWaterGoalMl.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                    color = CyanPulse
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FilledTonalButton(
                                        onClick = { onLogWater(250) },
                                        modifier = Modifier.weight(1f).testTag("nutrition_water_250")
                                    ) { Text(strings.addWater250) }
                                    FilledTonalButton(
                                        onClick = { onLogWater(500) },
                                        modifier = Modifier.weight(1f).testTag("nutrition_water_500")
                                    ) { Text(strings.addWater500) }
                                }
                            }
                        }
                    }

                    // 7 Diet Categories + AI Generate Meal Plan
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (isFa) "انتخاب سبک رژیم غذایی (۷ دسته‌بندی)" else "Diet Plan Style (7 Categories)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(FitLifeCatalog.dietCategories) { (key, labels) ->
                                        FilterChip(
                                            selected = selectedDiet == key,
                                            onClick = { selectedDiet = key },
                                            label = { Text(if (isFa) labels.second else labels.first) },
                                            modifier = Modifier.testTag("diet_chip_$key")
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onGenerateAiMealPlan(selectedDiet) },
                                    enabled = !aiMealLoading,
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_ai_meal_plan_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    if (aiMealLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(strings.generatingWithAi)
                                    } else {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(strings.generateMealPlan, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Safety Note & Nutrition Disclaimer
                    item {
                        val safetyNote = if (isFa) metrics.safetyNoteFa else metrics.safetyNoteEn
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = AmberFlame, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = safetyNote ?: strings.nutritionDisclaimer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Planned 6 Meal Slots
                    items(mealPlan.meals) { meal ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selectedMealDetail = meal },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(localizedMealType(meal.mealType, isFa), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text(if (isFa) meal.nameFa else meal.nameEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${meal.calories} kcal · P ${meal.proteinG}g · C ${meal.carbsG}g · F ${meal.fatG}g · ${meal.cookingMinutes}m",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalButton(
                                    onClick = {
                                        onLogMeal(
                                            meal.mealType,
                                            if (isFa) meal.nameFa else meal.nameEn,
                                            meal.calories,
                                            meal.proteinG,
                                            meal.carbsG,
                                            meal.fatG
                                        )
                                    },
                                    modifier = Modifier.testTag("log_meal_${meal.mealType.lowercase().replace(" ", "_")}")
                                ) {
                                    Text(strings.logMeal)
                                }
                            }
                        }
                    }

                    // Extra Curated Catalog Meals added via Admin CMS
                    if (catalogMeals.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isFa) "وعده‌های ویژه مربی" else "Coach Featured Meals",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(catalogMeals) { meal ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(if (isFa) meal.nameFa else meal.nameEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                        Text("${meal.dietCategory} · ${meal.calories} kcal · P ${meal.proteinG}g", style = MaterialTheme.typography.bodySmall)
                                    }
                                    FilledTonalButton(onClick = {
                                        onLogMeal(meal.mealType, if (isFa) meal.nameFa else meal.nameEn, meal.calories, meal.proteinG, meal.carbsG, meal.fatG)
                                    }) { Text(strings.logMeal) }
                                }
                            }
                        }
                    }

                    // Logged Meals & Favorites
                    val loggedFood = nutritionLogs.filter { it.calories > 0 }
                    if (loggedFood.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isFa) "وعده‌های ثبت‌شده و علاقه‌مندی‌ها" else "Logged Meals & Favorites",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                FilterChip(
                                    selected = showOnlyFavorites,
                                    onClick = { showOnlyFavorites = !showOnlyFavorites },
                                    label = { Text(if (isFa) "فقط منتخب" else "Favorites") }
                                )
                            }
                        }
                        val visibleLogs = if (showOnlyFavorites) loggedFood.filter { it.favorite } else loggedFood.take(12)
                        items(visibleLogs, key = { it.id }) { log ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(log.mealName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                        Text("${log.dateKey} · ${log.calories} kcal · P ${log.proteinG}g", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onToggleFavoriteMeal(log.id, !log.favorite) }) {
                                        Icon(
                                            imageVector = if (log.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorite",
                                            tint = if (log.favorite) CoralBurn else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 1: Checkable Weekly Grocery List
            1 -> {
                val itemsList = mealPlan.groceryList.ifEmpty {
                    mealPlan.meals.flatMap { it.ingredients }.distinct()
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(strings.groceryList, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                                val checkedCount = itemsList.count { it in groceryChecked }
                                Text(
                                    text = "$checkedCount/${itemsList.size}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    items(itemsList) { ingredient ->
                        val checked = ingredient in groceryChecked
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth().clickable { onToggleGroceryItem(ingredient) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = { onToggleGroceryItem(ingredient) })
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = ingredient,
                                    style = MaterialTheme.typography.bodyLarge,
                                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // 2: AI Smart Recipe Finder from Home Ingredients
            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.recipeFinder, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                                OutlinedTextField(
                                    value = ingredientsInput,
                                    onValueChange = { ingredientsInput = it },
                                    label = { Text(strings.enterIngredientsHint) },
                                    modifier = Modifier.fillMaxWidth().testTag("recipe_ingredients_input"),
                                    minLines = 2
                                )
                                Button(
                                    onClick = { onFindRecipes(ingredientsInput) },
                                    enabled = ingredientsInput.isNotBlank() && aiRecipesState !is UiState.Loading,
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("find_recipes_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.findRecipes, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    when (val state = aiRecipesState) {
                        is UiState.Loading -> item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        is UiState.Error -> item {
                            Surface(color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(state.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { onFindRecipes(ingredientsInput) }) { Text(strings.retry) }
                                }
                            }
                        }
                        is UiState.Success -> {
                            items(state.data) { recipe ->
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
                                            Text(recipe.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("${recipe.cookingMinutes}m", style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                        Text(
                                            text = "${recipe.calories} kcal · P ${recipe.proteinG}g · C ${recipe.carbsG}g · F ${recipe.fatG}g",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(recipe.ingredients.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        recipe.steps.forEachIndexed { idx, step ->
                                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onLogMeal("Recipe", recipe.name, recipe.calories, recipe.proteinG, recipe.carbsG, recipe.fatG)
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(strings.logMeal)
                                        }
                                    }
                                }
                            }
                        }
                        null -> Unit
                    }
                }
            }
        }
    }

    // Meal Detail Modal Bottom Sheet
    selectedMealDetail?.let { meal ->
        ModalBottomSheet(onDismissRequest = { selectedMealDetail = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(meal.mealType, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(if (isFa) meal.nameFa else meal.nameEn, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "${meal.calories} kcal · P ${meal.proteinG}g · C ${meal.carbsG}g · F ${meal.fatG}g · ${meal.cookingMinutes} min",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.secondary
                )

                Text(if (isFa) "مواد لازم" else "Ingredients", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                meal.ingredients.forEach { ing ->
                    Text("• $ing", style = MaterialTheme.typography.bodyMedium)
                }

                Text(if (isFa) "طرز تهیه" else "Preparation Steps", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                meal.steps.forEachIndexed { idx, step ->
                    Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                }

                if (meal.substitutions.isNotEmpty()) {
                    Text(strings.substitutions, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        meal.substitutions.forEach { sub ->
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                                Text(sub, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        onLogMeal(meal.mealType, if (isFa) meal.nameFa else meal.nameEn, meal.calories, meal.proteinG, meal.carbsG, meal.fatG)
                        selectedMealDetail = null
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(strings.logMeal, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MacroBar(label: String, current: Int, target: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(
                text = "${current}g / ${target}g",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { (current / target.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = color
        )
    }
}

private fun localizedMealType(mealType: String, isFa: Boolean): String {
    if (!isFa) return mealType
    return when (mealType.lowercase()) {
        "breakfast" -> "صبحانه"
        "morning snack" -> "میان‌وعده صبح"
        "lunch" -> "ناهار"
        "afternoon snack" -> "میان‌وعده عصر"
        "dinner" -> "شام"
        "evening snack (optional)", "evening snack" -> "میان‌وعده شب (اختیاری)"
        else -> mealType
    }
}
