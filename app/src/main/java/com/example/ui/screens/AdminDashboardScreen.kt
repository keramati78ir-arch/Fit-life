package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.model.CatalogExercise
import com.example.model.CatalogMeal
import com.example.model.CatalogProgram
import com.example.model.UserProfile
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    adminUsers: List<UserProfile>,
    catalogExercises: List<CatalogExercise>,
    catalogPrograms: List<CatalogProgram>,
    catalogMeals: List<CatalogMeal>,
    onLoadUsers: () -> Unit,
    onSaveExercise: (CatalogExercise) -> Unit,
    onDeleteExercise: (String) -> Unit,
    onSaveProgram: (CatalogProgram) -> Unit,
    onDeleteProgram: (String) -> Unit,
    onSaveMeal: (CatalogMeal) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onLoadUsers()
    }

    val tabs = if (isFa) {
        listOf("نمای کلی و کاربران", "بانک حرکات", "برنامه‌ها", "وعده‌های غذایی")
    } else {
        listOf("Overview & Users", "Exercises CRUD", "Programs CRUD", "Meals CRUD")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.adminDashboard, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab in 1..3) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("admin_add_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminStatTile(if (isFa) "کاربران" else "Users", "${adminUsers.size}", Modifier.weight(1f))
                            AdminStatTile(if (isFa) "تمرین‌ها" else "Exercises", "${catalogExercises.size}", Modifier.weight(1f))
                            AdminStatTile(if (isFa) "برنامه‌ها" else "Programs", "${catalogPrograms.size}", Modifier.weight(1f))
                            AdminStatTile(if (isFa) "وعده‌ها" else "Meals", "${catalogMeals.size}", Modifier.weight(1f))
                        }
                    }
                    items(adminUsers, key = { it.id.ifBlank { it.userId } }) { user ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(user.fullName.ifBlank { "User" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "Goals: ${user.goals.joinToString()} · ${user.xpPoints} XP · ${user.currentStreak}d",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                1 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(catalogExercises, key = { it.id }) { ex ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${ex.nameEn} / ${ex.nameFa}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${ex.muscleGroup} · ${ex.sets}×${ex.reps} · ${ex.difficulty}", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onDeleteExercise(ex.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                2 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(catalogPrograms, key = { it.id }) { prog ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${prog.titleEn} / ${prog.titleFa}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${prog.programType} · ${prog.level} · ${prog.durationMinutes}m", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onDeleteProgram(prog.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                3 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(catalogMeals, key = { it.id }) { meal ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${meal.nameEn} / ${meal.nameFa}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${meal.dietCategory} · ${meal.calories} kcal · P${meal.proteinG}", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onDeleteMeal(meal.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        when (selectedTab) {
            1 -> {
                var nameEn by remember { mutableStateOf("") }
                var nameFa by remember { mutableStateOf("") }
                var muscle by remember { mutableStateOf("Chest") }
                var instructionsEn by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text("Add Exercise") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(nameEn, { nameEn = it }, label = { Text("Name (EN)") }, singleLine = true)
                            OutlinedTextField(nameFa, { nameFa = it }, label = { Text("Name (FA)") }, singleLine = true)
                            OutlinedTextField(muscle, { muscle = it }, label = { Text("Muscle Group") }, singleLine = true)
                            OutlinedTextField(instructionsEn, { instructionsEn = it }, label = { Text("Instructions") })
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            onSaveExercise(
                                CatalogExercise(
                                    nameEn = nameEn,
                                    nameFa = nameFa,
                                    muscleGroup = muscle,
                                    instructionsEn = instructionsEn
                                )
                            )
                            showAddDialog = false
                        }) { Text(strings.save) }
                    },
                    dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) } }
                )
            }
            2 -> {
                var titleEn by remember { mutableStateOf("") }
                var titleFa by remember { mutableStateOf("") }
                var level by remember { mutableStateOf("Intermediate") }
                var mins by remember { mutableStateOf("45") }
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text("Add Program") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(titleEn, { titleEn = it }, label = { Text("Title (EN)") }, singleLine = true)
                            OutlinedTextField(titleFa, { titleFa = it }, label = { Text("Title (FA)") }, singleLine = true)
                            OutlinedTextField(level, { level = it }, label = { Text("Level") }, singleLine = true)
                            OutlinedTextField(mins, { mins = it }, label = { Text("Duration (min)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            onSaveProgram(
                                CatalogProgram(
                                    titleEn = titleEn,
                                    titleFa = titleFa,
                                    level = level,
                                    durationMinutes = mins.toIntOrNull() ?: 45
                                )
                            )
                            showAddDialog = false
                        }) { Text(strings.save) }
                    },
                    dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) } }
                )
            }
            3 -> {
                var nameEn by remember { mutableStateOf("") }
                var nameFa by remember { mutableStateOf("") }
                var cal by remember { mutableStateOf("480") }
                var prot by remember { mutableStateOf("38") }
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text("Add Meal") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(nameEn, { nameEn = it }, label = { Text("Meal Name (EN)") }, singleLine = true)
                            OutlinedTextField(nameFa, { nameFa = it }, label = { Text("Meal Name (FA)") }, singleLine = true)
                            OutlinedTextField(cal, { cal = it }, label = { Text("Calories") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                            OutlinedTextField(prot, { prot = it }, label = { Text("Protein (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            onSaveMeal(
                                CatalogMeal(
                                    nameEn = nameEn,
                                    nameFa = nameFa,
                                    calories = cal.toIntOrNull() ?: 480,
                                    proteinG = prot.toIntOrNull() ?: 38
                                )
                            )
                            showAddDialog = false
                        }) { Text(strings.save) }
                    },
                    dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) } }
                )
            }
        }
    }
}

@Composable
private fun AdminStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}
