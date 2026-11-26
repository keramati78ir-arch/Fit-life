package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FitLifeAiService
import com.example.data.FitLifeDataSource
import com.example.data.FitLifeRepository
import com.example.data.LocalFitLifeDataSource
import com.example.data.PreferencesStore
import com.example.device.VoiceWorkoutCoach
import com.example.firebase.LocalAuthSession
import com.example.firebase.UsernameAuthManager
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutUser
import com.example.localization.LocalAppStrings
import com.example.localization.stringsFor
import com.example.model.UserProfile
import com.example.ui.screens.ActiveWorkoutPlayerScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.NutritionHubScreen
import com.example.ui.screens.OnboardingAndProfileWizard
import com.example.ui.screens.ProfileAndSettingsScreen
import com.example.ui.screens.ProgressHubScreen
import com.example.ui.screens.WorkoutsHubScreen
import com.example.ui.theme.FitLifeTheme
import com.example.viewmodel.FitLifeViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

sealed interface ActiveAuthSession {
    val uid: String
    val email: String
    val displayName: String
    val isCloud: Boolean

    data class CloudGoogle(val user: FirebaseUser) : ActiveAuthSession {
        override val uid: String get() = user.uid
        override val email: String get() = user.email.orEmpty()
        override val displayName: String get() = user.displayName.orEmpty()
        override val isCloud: Boolean get() = true
    }

    data class LocalUsername(val session: LocalAuthSession) : ActiveAuthSession {
        override val uid: String get() = session.userId
        override val email: String get() = "@${session.username}"
        override val displayName: String get() = session.fullName
        override val isCloud: Boolean get() = false
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize App Check before any Firebase AI Logic / Firestore operations
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val appContext = applicationContext
            val preferencesStore = remember { PreferencesStore(appContext) }
            val usernameAuthManager = remember { UsernameAuthManager(appContext) }
            val aiService = remember { FitLifeAiService() }
            val firestore = remember {
                FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
            }
            val voiceCoach = remember { VoiceWorkoutCoach(appContext) }
            DisposableEffect(Unit) {
                onDispose { voiceCoach.shutdown() }
            }

            val languageCode by preferencesStore.languageFlow.collectAsStateWithLifecycle(initialValue = "fa")
            val themeMode by preferencesStore.themeModeFlow.collectAsStateWithLifecycle(initialValue = "dark")
            val firebaseUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
            val localSession by usernameAuthManager.activeSessionFlow.collectAsStateWithLifecycle(initialValue = null)
            val scope = rememberCoroutineScope()
            val strings = stringsFor(languageCode)

            val activeSession: ActiveAuthSession? = when {
                firebaseUser != null -> ActiveAuthSession.CloudGoogle(firebaseUser!!)
                localSession != null -> ActiveAuthSession.LocalUsername(localSession!!)
                else -> null
            }

            CompositionLocalProvider(LocalAppStrings provides strings) {
                FitLifeTheme(
                    themeMode = themeMode,
                    isPersian = languageCode == "fa"
                ) {
                    if (activeSession == null) {
                        AuthScreen(
                            usernameAuthManager = usernameAuthManager,
                            onAuthSuccess = { /* authStateFlow / activeSessionFlow triggers recomposition */ },
                            onToggleLanguage = {
                                scope.launch {
                                    preferencesStore.setLanguage(if (languageCode == "fa") "en" else "fa")
                                }
                            }
                        )
                    } else {
                        key(activeSession.uid) {
                            AuthenticatedFitLifeApp(
                                sessionAuth = activeSession,
                                firestore = firestore,
                                usernameAuthManager = usernameAuthManager,
                                aiService = aiService,
                                preferencesStore = preferencesStore,
                                voiceCoach = voiceCoach
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedFitLifeApp(
    sessionAuth: ActiveAuthSession,
    firestore: FirebaseFirestore,
    usernameAuthManager: UsernameAuthManager,
    aiService: FitLifeAiService,
    preferencesStore: PreferencesStore,
    voiceCoach: VoiceWorkoutCoach
) {
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val dataSource: FitLifeDataSource = remember(sessionAuth.uid, sessionAuth.isCloud) {
        if (sessionAuth.isCloud) {
            FitLifeRepository(firestore)
        } else {
            LocalFitLifeDataSource(context.applicationContext, sessionAuth.uid)
        }
    }

    val vm: FitLifeViewModel = viewModel(
        key = sessionAuth.uid,
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FitLifeViewModel(
                    repository = dataSource,
                    aiService = aiService,
                    preferencesStore = preferencesStore,
                    currentUserId = sessionAuth.uid,
                    currentUserEmail = sessionAuth.email,
                    currentUserDisplayName = sessionAuth.displayName
                ) as T
            }
        }
    )

    val performSignOut: () -> Unit = {
        if (sessionAuth.isCloud) {
            signOutUser(credentialManager, scope)
        } else {
            scope.launch { usernameAuthManager.signOut() }
        }
    }

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val bodyMetrics by vm.bodyMetricsState.collectAsStateWithLifecycle()
    val measurementsState by vm.measurementsState.collectAsStateWithLifecycle()
    val workoutLogsState by vm.workoutLogsState.collectAsStateWithLifecycle()
    val nutritionLogsState by vm.nutritionLogsState.collectAsStateWithLifecycle()
    val weeklyPlan by vm.weeklyPlanState.collectAsStateWithLifecycle()
    val mealPlan by vm.mealPlanState.collectAsStateWithLifecycle()
    val reminders by vm.remindersState.collectAsStateWithLifecycle()
    val coachMessages by vm.coachMessagesState.collectAsStateWithLifecycle()
    val catalogExercises by vm.catalogExercisesState.collectAsStateWithLifecycle()
    val catalogPrograms by vm.catalogProgramsState.collectAsStateWithLifecycle()
    val catalogMeals by vm.catalogMealsState.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val adminUsers by vm.adminUsers.collectAsStateWithLifecycle()
    val aiWeeklyLoading by vm.aiWeeklyLoading.collectAsStateWithLifecycle()
    val aiMealLoading by vm.aiMealLoading.collectAsStateWithLifecycle()
    val aiRecipesState by vm.aiRecipesState.collectAsStateWithLifecycle()
    val coachStreamingText by vm.coachStreamingText.collectAsStateWithLifecycle()
    val coachError by vm.coachError.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()
    val exportedJson by vm.exportedJson.collectAsStateWithLifecycle()
    val activeWorkout by vm.activeWorkout.collectAsStateWithLifecycle()
    val savingProfile by vm.savingProfile.collectAsStateWithLifecycle()

    val language by vm.languageState.collectAsStateWithLifecycle()
    val themeMode by vm.themeModeState.collectAsStateWithLifecycle()
    val voiceCoachEnabled by vm.voiceCoachEnabledState.collectAsStateWithLifecycle()
    val groceryChecked by vm.groceryCheckedState.collectAsStateWithLifecycle()

    var selectedMainTab by remember { mutableIntStateOf(0) }
    var workoutsSubTab by remember { mutableIntStateOf(0) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showAiCoach by remember { mutableStateOf(false) }
    var showAdminDashboard by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearBanner()
        }
    }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${strings.errorPrefix}: ${pState.message}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = performSignOut) {
                        Text(strings.signOut)
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = pState.data
            if (profile == null || !profile.onboardingCompleted) {
                OnboardingAndProfileWizard(
                    initialProfile = profile ?: UserProfile(
                        userId = sessionAuth.uid,
                        email = sessionAuth.email,
                        fullName = sessionAuth.displayName,
                        preferredLanguage = language,
                        themeMode = themeMode
                    ),
                    isEditingExisting = false,
                    isSaving = savingProfile,
                    statusMessage = statusBanner,
                    onClearStatus = { vm.clearBanner() },
                    onToggleLanguage = { vm.setLanguage(if (language == "fa") "en" else "fa") },
                    onSaveProfile = { updated -> vm.saveProfile(updated) }
                )
            } else {
                // Sync DataStore preferences from profile only when needed? Keep user's explicit DataStore choice active.
                val session = activeWorkout
                if (session != null) {
                    BackHandler { vm.discardActiveWorkout() }
                    ActiveWorkoutPlayerScreen(
                        session = session,
                        voiceCoachEnabled = voiceCoachEnabled,
                        onTogglePause = { vm.toggleWorkoutPause() },
                        onSkipRest = { vm.skipRestTimer() },
                        onSelectExercise = { idx ->
                            vm.selectActiveExercise(idx)
                            if (voiceCoachEnabled) {
                                session.exercises.getOrNull(idx)?.let { ex ->
                                    val name = if (isFa) ex.planExercise.nameFa else ex.planExercise.nameEn
                                    voiceCoach.speak("$name, ${ex.planExercise.sets} sets", isFa)
                                }
                            }
                        },
                        onToggleSetComplete = { exIdx, setIdx ->
                            val rest = vm.toggleSetComplete(exIdx, setIdx)
                            if (voiceCoachEnabled && rest > 0) {
                                val msg = if (isFa) "ست ثبت شد. استراحت $rest ثانیه" else "Set complete. Rest $rest seconds."
                                voiceCoach.speak(msg, isFa)
                            }
                        },
                        onUpdateSetWeightReps = { exIdx, setIdx, w, r ->
                            vm.updateSetWeightReps(exIdx, setIdx, w, r)
                        },
                        onFinish = {
                            vm.finishActiveWorkout {
                                if (voiceCoachEnabled) {
                                    voiceCoach.speak(
                                        if (isFa) "تبریک! تمرین با موفقیت ذخیره شد." else "Great work! Session saved to your progress.",
                                        isFa
                                    )
                                }
                            }
                        },
                        onDiscard = { vm.discardActiveWorkout() },
                        onSpeakCue = { cue -> voiceCoach.speak(cue, isFa) }
                    )
                } else if (showEditProfile) {
                    BackHandler { showEditProfile = false }
                    OnboardingAndProfileWizard(
                        initialProfile = profile,
                        isEditingExisting = true,
                        isSaving = savingProfile,
                        statusMessage = statusBanner,
                        onClearStatus = { vm.clearBanner() },
                        onToggleLanguage = { vm.setLanguage(if (language == "fa") "en" else "fa") },
                        onBack = { showEditProfile = false },
                        onSaveProfile = { updated ->
                            vm.saveProfile(updated) { showEditProfile = false }
                        }
                    )
                } else if (showAiCoach) {
                    AiCoachScreen(
                        profile = profile,
                        metrics = bodyMetrics,
                        weeklyPlan = weeklyPlan,
                        messages = coachMessages,
                        streamingText = coachStreamingText,
                        coachError = coachError,
                        onBack = { showAiCoach = false },
                        onSendMessage = { vm.sendCoachMessage(it) },
                        onRetryLastMessage = { vm.retryLastCoachMessage() },
                        onDismissError = { vm.clearCoachError() },
                        onClearChat = { vm.clearCoachHistory() }
                    )
                } else if (showAdminDashboard && isAdmin) {
                    AdminDashboardScreen(
                        adminUsers = adminUsers,
                        catalogExercises = catalogExercises,
                        catalogPrograms = catalogPrograms,
                        catalogMeals = catalogMeals,
                        onLoadUsers = { vm.loadAdminUsers() },
                        onSaveExercise = { vm.adminSaveExercise(it) },
                        onDeleteExercise = { vm.adminDeleteExercise(it) },
                        onSaveProgram = { vm.adminSaveProgram(it) },
                        onDeleteProgram = { vm.adminDeleteProgram(it) },
                        onSaveMeal = { vm.adminSaveMeal(it) },
                        onDeleteMeal = { vm.adminDeleteMeal(it) },
                        onBack = { showAdminDashboard = false }
                    )
                } else {
                    val navItems = listOf(
                        Triple(strings.navHome, Icons.Default.Home, "nav_home"),
                        Triple(strings.navWorkouts, Icons.Default.FitnessCenter, "nav_workouts"),
                        Triple(strings.navNutrition, Icons.Default.Restaurant, "nav_nutrition"),
                        Triple(strings.navProgress, Icons.Default.BarChart, "nav_progress"),
                        Triple(strings.navProfile, Icons.Default.Person, "nav_profile")
                    )

                    val measurements = (measurementsState as? UiState.Success)?.data.orEmpty()
                    val workoutLogs = (workoutLogsState as? UiState.Success)?.data.orEmpty()
                    val nutritionLogs = (nutritionLogsState as? UiState.Success)?.data.orEmpty()

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 600.dp

                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                TopAppBar(
                                    title = {
                                        Text(
                                            text = "${strings.appName} · ${navItems[selectedMainTab].first}",
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = { showAiCoach = true },
                                            modifier = Modifier.testTag("topbar_ai_coach_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Psychology,
                                                contentDescription = strings.aiCoach,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                )
                            },
                            bottomBar = {
                                if (!useRail) {
                                    NavigationBar {
                                        navItems.forEachIndexed { idx, (label, icon, tag) ->
                                            NavigationBarItem(
                                                selected = selectedMainTab == idx,
                                                onClick = { selectedMainTab = idx },
                                                icon = { Icon(icon, contentDescription = label) },
                                                label = { Text(label, maxLines = 1) },
                                                modifier = Modifier.testTag(tag)
                                            )
                                        }
                                    }
                                }
                            },
                            floatingActionButton = {
                                if (selectedMainTab == 0) {
                                    FloatingActionButton(
                                        onClick = { showAiCoach = true },
                                        shape = CircleShape,
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.testTag("fab_ai_coach")
                                    ) {
                                        Icon(Icons.Default.Psychology, contentDescription = strings.aiCoach, modifier = Modifier.size(26.dp))
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                if (useRail) {
                                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        navItems.forEachIndexed { idx, (label, icon, tag) ->
                                            NavigationRailItem(
                                                selected = selectedMainTab == idx,
                                                onClick = { selectedMainTab = idx },
                                                icon = { Icon(icon, contentDescription = label) },
                                                label = { Text(label, maxLines = 1) },
                                                modifier = Modifier.testTag(tag)
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    when (selectedMainTab) {
                                        0 -> HomeDashboardScreen(
                                            profile = profile,
                                            metrics = bodyMetrics,
                                            weeklyPlan = weeklyPlan,
                                            mealPlan = mealPlan,
                                            workoutLogs = workoutLogs,
                                            nutritionLogs = nutritionLogs,
                                            onStartWorkout = { day ->
                                                vm.startDayWorkout(day)
                                                if (voiceCoachEnabled) {
                                                    val focus = if (isFa) day.focusFa else day.focusEn
                                                    voiceCoach.speak(
                                                        if (isFa) "شروع تمرین $focus" else "Starting $focus workout",
                                                        isFa
                                                    )
                                                }
                                            },
                                            onAddWater = { vm.logWater(it) },
                                            onOpenWorkoutsSection = { subTab ->
                                                workoutsSubTab = subTab
                                                selectedMainTab = 1
                                            },
                                            onOpenNutritionTab = { selectedMainTab = 2 },
                                            onOpenAiCoach = { showAiCoach = true }
                                        )

                                        1 -> WorkoutsHubScreen(
                                            selectedSubTab = workoutsSubTab,
                                            onSelectSubTab = { workoutsSubTab = it },
                                            profile = profile,
                                            weeklyPlan = weeklyPlan,
                                            aiWeeklyLoading = aiWeeklyLoading,
                                            catalogExercises = catalogExercises,
                                            voiceCoachEnabled = voiceCoachEnabled,
                                            onToggleVoiceCoach = { vm.setVoiceCoachEnabled(it) },
                                            onGenerateAiPlan = { vm.generateAiWeeklyPlan() },
                                            onSwapExercise = { dayIdx, exPos, replacementId ->
                                                vm.swapPlanExercise(dayIdx, exPos, replacementId)
                                            },
                                            onStartDayWorkout = { day -> vm.startDayWorkout(day) },
                                            onStartCustomWorkout = { title, cat, exList, cal ->
                                                vm.startWorkoutSession(title = title, category = cat, exercises = exList, estimatedCalories = cal)
                                            },
                                            onLogCardio = { title, mins, cal ->
                                                vm.logCardioSession(title, mins, cal)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        if (isFa) "تمرین کاردیو ثبت شد ($cal کیلوکالری)" else "Cardio logged ($cal kcal)"
                                                    )
                                                }
                                            },
                                            onSpeakText = { cue -> voiceCoach.speak(cue, isFa) },
                                            onOpenAiCoach = { showAiCoach = true }
                                        )

                                        2 -> NutritionHubScreen(
                                            profile = profile,
                                            metrics = bodyMetrics,
                                            mealPlan = mealPlan,
                                            nutritionLogs = nutritionLogs,
                                            catalogMeals = catalogMeals,
                                            groceryChecked = groceryChecked,
                                            aiMealLoading = aiMealLoading,
                                            aiRecipesState = aiRecipesState,
                                            onGenerateAiMealPlan = { vm.generateAiMealPlan(it) },
                                            onLogMeal = { type, name, cal, p, c, f ->
                                                vm.logMeal(type, name, cal, p, c, f)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        if (isFa) "وعده غذایی ثبت شد: $name" else "Logged: $name"
                                                    )
                                                }
                                            },
                                            onLogWater = { vm.logWater(it) },
                                            onToggleFavoriteMeal = { id, fav -> vm.toggleFavoriteMeal(id, fav) },
                                            onToggleGroceryItem = { vm.toggleGroceryItem(it) },
                                            onFindRecipes = { vm.findRecipes(it) }
                                        )

                                        3 -> ProgressHubScreen(
                                            profile = profile,
                                            metrics = bodyMetrics,
                                            measurements = measurements,
                                            workoutLogs = workoutLogs,
                                            onLogMeasurement = { vm.logMeasurement(it) },
                                            onShowMessage = { msg ->
                                                scope.launch { snackbarHostState.showSnackbar(msg) }
                                            }
                                        )

                                        4 -> ProfileAndSettingsScreen(
                                            profile = profile,
                                            language = language,
                                            themeMode = themeMode,
                                            voiceCoachEnabled = voiceCoachEnabled,
                                            isAdmin = isAdmin,
                                            isCloudAccount = sessionAuth.isCloud,
                                            reminders = reminders,
                                            exportedJson = exportedJson,
                                            onEditProfile = { showEditProfile = true },
                                            onSetLanguage = { vm.setLanguage(it) },
                                            onSetThemeMode = { vm.setThemeMode(it) },
                                            onToggleVoiceCoach = { vm.setVoiceCoachEnabled(it) },
                                            onSaveReminder = { vm.saveReminder(it) },
                                            onOpenAdminDashboard = { showAdminDashboard = true },
                                            onExportData = { vm.exportUserData() },
                                            onClearExportedJson = { vm.clearExportedJson() },
                                            onDeleteAccountData = {
                                                vm.deleteAccountAndData {
                                                    if (!sessionAuth.isCloud) {
                                                        scope.launch { usernameAuthManager.deleteAccount(sessionAuth.uid) }
                                                    } else {
                                                        performSignOut()
                                                    }
                                                }
                                            },
                                            onSignOut = performSignOut,
                                            onShowMessage = { msg ->
                                                scope.launch { snackbarHostState.showSnackbar(msg) }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
