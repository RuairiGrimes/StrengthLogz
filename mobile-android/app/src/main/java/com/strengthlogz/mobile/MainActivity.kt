package com.strengthlogz.mobile

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.strengthlogz.mobile.data.HealthConnectWeightSource
import com.strengthlogz.mobile.data.WorkoutRepository
import com.strengthlogz.mobile.model.TrainingMode
import com.strengthlogz.mobile.model.Workout
import com.strengthlogz.mobile.ui.BodyWeightScreen
import com.strengthlogz.mobile.ui.ExercisesScreen
import com.strengthlogz.mobile.ui.FourteenDaySummaryDialog
import com.strengthlogz.mobile.ui.GoalsScreen
import com.strengthlogz.mobile.ui.HistoryScreen
import com.strengthlogz.mobile.ui.LogWorkoutScreen
import com.strengthlogz.mobile.ui.ProgramScreen
import com.strengthlogz.mobile.ui.ProgressScreen
import com.strengthlogz.mobile.ui.SettingsScreen
import com.strengthlogz.mobile.ui.SuggestWorkoutScreen
import com.strengthlogz.mobile.ui.SuggestedWorkoutPlan
import com.strengthlogz.mobile.ui.TrainingModePickerDialog
import com.strengthlogz.mobile.ui.WorkoutDetailScreen
import com.strengthlogz.mobile.ui.theme.AccentOrange
import com.strengthlogz.mobile.ui.theme.AnimatedMeshBackground
import com.strengthlogz.mobile.ui.theme.GlassFloatingBottomBar
import com.strengthlogz.mobile.ui.theme.GlassIconPill
import com.strengthlogz.mobile.ui.theme.GlassNavTab
import com.strengthlogz.mobile.ui.theme.GlassTokens
import com.strengthlogz.mobile.ui.theme.GlassUtilityPill
import com.strengthlogz.mobile.ui.theme.StrengthLogzTheme
import com.strengthlogz.mobile.ui.theme.TextPrimary
import kotlinx.coroutines.launch

enum class Screen(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    LOG("Log", Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline),
    PROGRAM("Program", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    SUGGEST("Suggest", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    HISTORY("History", Icons.Rounded.History, Icons.Outlined.History),
    PROGRESS("Progress", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    GOALS("Goals", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    EXERCISES("Exercises", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    SETTINGS("Settings", Icons.Rounded.Settings, Icons.Outlined.Settings),
    BODY_WEIGHT("Body Weight", Icons.Rounded.MonitorWeight, Icons.Outlined.MonitorWeight)
}

private val PRIMARY_TABS = listOf(Screen.LOG, Screen.PROGRAM, Screen.SUGGEST, Screen.HISTORY, Screen.PROGRESS)

class MainActivity : ComponentActivity() {
    private lateinit var repository: WorkoutRepository

    /** Bumped after Health Connect weights are imported so the UI refreshes. */
    private var healthTick by mutableIntStateOf(0)

    private val healthPermissionLauncher = registerForActivityResult(
        androidx.health.connect.client.PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (HealthConnectWeightSource.weightPermission in granted) {
            lifecycleScope.launch { importHealthConnectWeights() }
        }
    }

    private suspend fun importHealthConnectWeights(): Result<String> {
        return try {
            val entries = HealthConnectWeightSource.readWeights(applicationContext)
            repository.upsertBodyWeights(entries)
            healthTick++
            Result.success(
                if (entries.isEmpty()) "Connected, but no weight records found in Health Connect since May 2026"
                else "Imported ${entries.size} weight reading${if (entries.size == 1) "" else "s"} from Health Connect"
            )
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private suspend fun syncHealthConnectWeights(): Result<String> {
        if (!HealthConnectWeightSource.isAvailable(applicationContext)) {
            return Result.failure(Exception("Health Connect is not available on this device"))
        }
        if (!HealthConnectWeightSource.hasPermission(applicationContext)) {
            healthPermissionLauncher.launch(HealthConnectWeightSource.permissions)
            return Result.success("Grant weight access in the Health Connect dialog - weights import automatically")
        }
        return importHealthConnectWeights()
    }

    override fun onStop() {
        super.onStop()
        // Push local edits (goals, programs, body weight) to Google Sheets when leaving the app.
        if (::repository.isInitialized && repository.isCloudConfigured()) {
            lifecycleScope.launch { repository.syncWithGoogleSheets() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        repository = WorkoutRepository(applicationContext)

        setContent {
            StrengthLogzTheme {
                var currentScreen by remember { mutableStateOf(Screen.LOG) }
                var lastPrimaryScreen by remember { mutableStateOf(Screen.LOG) }
                // Trigger recomposition on database updates
                var dataVersion by remember { mutableIntStateOf(0) }
                var pendingSuggestedPlan by remember { mutableStateOf<SuggestedWorkoutPlan?>(null) }
                var selectedWorkoutForDetail by remember { mutableStateOf<Workout?>(null) }
                var selectedProgressExercise by remember { mutableStateOf<String?>(null) }
                var selectedGoalExercise by remember { mutableStateOf<String?>(null) }
                var bwReturnScreen by remember { mutableStateOf(Screen.SETTINGS) }
                var dotsIsMale by remember { mutableStateOf(repository.getDotsIsMale()) }
                var bwUseLbs by remember { mutableStateOf(repository.getBwUseLbs()) }
                var trainingMode by remember { mutableStateOf(repository.getTrainingMode()) }
                var showModePickerDialog by remember { mutableStateOf(false) }
                var postWorkoutUpdatedGoal by remember { mutableStateOf<com.strengthlogz.mobile.model.ExerciseGoal?>(null) }
                var showSummaryDialog by remember { mutableStateOf(false) }

                val updateTrainingMode: (TrainingMode) -> Unit = { newMode ->
                    repository.setTrainingMode(newMode)
                    trainingMode = newMode
                    dataVersion++
                    lifecycleScope.launch {
                        val res = repository.syncWithGoogleSheets()
                        if (res.isSuccess) {
                            trainingMode = repository.getTrainingMode()
                            dataVersion++
                        }
                    }
                }

                BackHandler(enabled = selectedWorkoutForDetail == null && currentScreen !in PRIMARY_TABS) {
                    currentScreen = lastPrimaryScreen
                }

                // Check if active draft exists to display draft badge
                var activeDraft by remember(dataVersion) { mutableStateOf(repository.getActiveDraft()) }
                val programSelectedDayById = remember { mutableStateMapOf<String, Int>() }
                val hasActiveDraft = remember(activeDraft) {
                    activeDraft?.let { it.exercises.isNotEmpty() || it.title.isNotBlank() } == true
                }
                val isHealthConnectAvailable = remember {
                    HealthConnectWeightSource.isAvailable(applicationContext)
                }

                // Refresh UI after Health Connect import
                LaunchedEffect(healthTick) { if (healthTick > 0) dataVersion++ }

                // Silent Health Connect weight import on startup when permission was already granted
                LaunchedEffect(Unit) {
                    try {
                        if (HealthConnectWeightSource.hasPermission(applicationContext)) importHealthConnectWeights()
                    } catch (e: Exception) { e.printStackTrace() }
                }

                // Automatically sync in background on startup if online
                LaunchedEffect(Unit) {
                    val res = repository.syncWithGoogleSheets()
                    if (res.isSuccess) {
                        trainingMode = repository.getTrainingMode()
                        dataVersion++
                    }
                }

                val navTabs = remember(hasActiveDraft) {
                    PRIMARY_TABS.map { tab ->
                        GlassNavTab(
                            id = tab.name,
                            label = tab.title,
                            selectedIcon = tab.selectedIcon,
                            unselectedIcon = tab.unselectedIcon,
                            hasBadge = tab == Screen.LOG && hasActiveDraft
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    // Single living ambient mesh backdrop mounted at root
                    AnimatedMeshBackground()

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Frosted-glass top chrome bar
                        if (selectedWorkoutForDetail == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                GlassTokens.CanvasDeep.copy(alpha = 0.78f),
                                                GlassTokens.CanvasBase.copy(alpha = 0.42f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                    .statusBarsPadding()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val emblemShape = RoundedCornerShape(10.dp)
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(emblemShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(
                                                            AccentOrange.copy(alpha = 0.24f),
                                                            GlassTokens.SecondaryAccent.copy(alpha = 0.12f)
                                                        )
                                                    ),
                                                    emblemShape
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    brush = Brush.linearGradient(
                                                        listOf(
                                                            AccentOrange.copy(alpha = 0.65f),
                                                            GlassTokens.GlassHighlightBorder.copy(alpha = 0.16f)
                                                        )
                                                    ),
                                                    shape = emblemShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.FitnessCenter,
                                                contentDescription = null,
                                                tint = AccentOrange,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        Text(
                                            text = "StrengthLogz",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        GlassUtilityPill(
                                            text = "14d",
                                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                            horizontalPadding = 9.dp,
                                            verticalPadding = 6.dp,
                                            iconSize = 14.dp,
                                            onClick = { showSummaryDialog = true }
                                        )

                                        val isExercises = currentScreen == Screen.EXERCISES
                                        GlassUtilityPill(
                                            text = "Catalog",
                                            icon = Icons.Rounded.FitnessCenter,
                                            active = isExercises,
                                            horizontalPadding = 9.dp,
                                            verticalPadding = 6.dp,
                                            iconSize = 14.dp,
                                            onClick = {
                                                currentScreen = if (isExercises) lastPrimaryScreen else Screen.EXERCISES
                                            }
                                        )

                                        val isSettings = currentScreen == Screen.SETTINGS
                                        GlassIconPill(
                                            icon = Icons.Rounded.Settings,
                                            contentDescription = "Settings & Body Weight",
                                            active = isSettings,
                                            size = 32.dp,
                                            onClick = {
                                                currentScreen = if (isSettings) lastPrimaryScreen else Screen.SETTINGS
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Primary screen host over transparent canvas
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            key(dataVersion) {
                                AnimatedContent(
                                    targetState = selectedWorkoutForDetail to currentScreen,
                                    transitionSpec = {
                                        (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                                            scaleIn(
                                                initialScale = 0.97f,
                                                animationSpec = tween(260, easing = FastOutSlowInEasing)
                                            )) togetherWith fadeOut(tween(180))
                                    },
                                    label = "screenTransition"
                                ) { (workoutDetail, screen) ->
                                    if (workoutDetail != null) {
                                        WorkoutDetailScreen(
                                            workout = workoutDetail,
                                            allWorkouts = repository.appData.workouts,
                                            getSetsForWorkout = { id -> repository.getSetsForWorkout(id) },
                                            getSetsForExercise = { exName -> repository.getSetsForExercise(exName) },
                                            availableExercises = repository.appData.exercises,
                                            trainingMode = trainingMode,
                                            onBack = { selectedWorkoutForDetail = null },
                                            onNavigateToProgress = { exName ->
                                                selectedProgressExercise = exName
                                                selectedWorkoutForDetail = null
                                                currentScreen = Screen.PROGRESS
                                                lastPrimaryScreen = Screen.PROGRESS
                                            },
                                            onDeleteWorkout = { id ->
                                                repository.deleteWorkout(id)
                                                dataVersion++
                                                selectedWorkoutForDetail = null
                                                lifecycleScope.launch {
                                                    val res = repository.syncWithGoogleSheets()
                                                    if (res.isSuccess) dataVersion++
                                                }
                                            }
                                        )
                                    } else {
                                        when (screen) {
                                            Screen.LOG -> LogWorkoutScreen(
                                                availableExercises = repository.appData.exercises,
                                                getPreviousSets = { exName ->
                                                    repository.getPreviousSetsForExercise(exName)
                                                },
                                                getAllSetsForExercise = { exName -> repository.getSetsForExercise(exName) },
                                                getRecentExercises = {
                                                    repository.getRecentExercises()
                                                },
                                                workouts = repository.appData.workouts,
                                                allSets = repository.appData.sets,
                                                bodyWeights = repository.getBodyWeights(),
                                                getActiveGoalForExercise = { exName ->
                                                    repository.getActiveGoalForExercise(exName)
                                                },
                                                onAddCustomExercise = { newEx ->
                                                    repository.addExercise(newEx)
                                                    dataVersion++
                                                },
                                                onSaveWorkout = { workout, sets ->
                                                    val updatedGoals = repository.saveWorkout(workout, sets)
                                                    repository.clearActiveDraft()
                                                    dataVersion++
                                                    if (updatedGoals.isNotEmpty()) {
                                                        postWorkoutUpdatedGoal = updatedGoals.first()
                                                    }
                                                    lifecycleScope.launch {
                                                        val res = repository.syncWithGoogleSheets()
                                                        if (res.isSuccess) dataVersion++
                                                    }
                                                },
                                                onNavigateHistory = {
                                                    currentScreen = Screen.HISTORY
                                                    lastPrimaryScreen = Screen.HISTORY
                                                },
                                                onNavigateSuggest = {
                                                    currentScreen = Screen.SUGGEST
                                                    lastPrimaryScreen = Screen.SUGGEST
                                                },
                                                onNavigateProgram = {
                                                    currentScreen = Screen.PROGRAM
                                                    lastPrimaryScreen = Screen.PROGRAM
                                                },
                                                onNavigateExercises = {
                                                    currentScreen = Screen.EXERCISES
                                                },
                                                onNavigateGoals = {
                                                    currentScreen = Screen.GOALS
                                                },
                                                pendingSuggestedPlan = pendingSuggestedPlan,
                                                onConsumeSuggestedPlan = {
                                                    pendingSuggestedPlan = null
                                                },
                                                initialDraft = activeDraft,
                                                onDraftChanged = { draft ->
                                                    repository.saveActiveDraft(draft)
                                                    activeDraft = draft
                                                },
                                                onDiscardDraft = {
                                                    repository.clearActiveDraft()
                                                    activeDraft = null
                                                    dataVersion++
                                                },
                                                trainingMode = trainingMode,
                                                onOpenModePicker = { showModePickerDialog = true }
                                            )
                                            Screen.PROGRAM -> ProgramScreen(
                                                programs = repository.getPrograms(),
                                                activeProgramId = repository.getActiveProgram()?.id,
                                                availableExercises = repository.appData.exercises,
                                                workouts = repository.appData.workouts,
                                                allSets = repository.appData.sets,
                                                getPreviousSets = { exName ->
                                                    repository.getPreviousSetsForExercise(exName)
                                                },
                                                onSaveProgram = { updatedProg ->
                                                    repository.saveProgram(updatedProg)
                                                    dataVersion++
                                                },
                                                onCreateProgram = { name ->
                                                    repository.createProgram(name)
                                                    dataVersion++
                                                },
                                                onDeleteProgram = { id ->
                                                    repository.deleteProgram(id)
                                                    dataVersion++
                                                },
                                                onSelectProgram = { id ->
                                                    repository.setActiveProgramId(id)
                                                    dataVersion++
                                                },
                                                onDuplicateProgram = { id ->
                                                    repository.duplicateProgram(id)
                                                    dataVersion++
                                                },
                                                onAddCustomExercise = { newEx ->
                                                    repository.addExercise(newEx)
                                                    dataVersion++
                                                },
                                                onLoadProgramDayToLogger = { plan ->
                                                    pendingSuggestedPlan = plan
                                                    currentScreen = Screen.LOG
                                                    lastPrimaryScreen = Screen.LOG
                                                },
                                                persistedSelectedDayIdx = repository.getActiveProgram()?.id?.let { programSelectedDayById[it] },
                                                onSelectedDayChanged = { progId, idx ->
                                                    programSelectedDayById[progId] = idx
                                                },
                                                trainingMode = trainingMode
                                            )
                                            Screen.SUGGEST -> SuggestWorkoutScreen(
                                                workouts = repository.appData.workouts,
                                                sets = repository.appData.sets,
                                                exercises = repository.appData.exercises,
                                                trainingMode = trainingMode,
                                                onOpenModePicker = { showModePickerDialog = true },
                                                onStartSuggestedWorkout = { plan ->
                                                    pendingSuggestedPlan = plan
                                                    currentScreen = Screen.LOG
                                                    lastPrimaryScreen = Screen.LOG
                                                }
                                            )
                                            Screen.EXERCISES -> ExercisesScreen(
                                                exercises = repository.appData.exercises,
                                                allSets = repository.appData.sets,
                                                onCreateExercise = { newEx ->
                                                    repository.addExercise(newEx)
                                                    dataVersion++
                                                },
                                                onUpdateExercise = { oldName, updated ->
                                                    val res = repository.updateExercise(oldName, updated)
                                                    if (res.isSuccess) dataVersion++
                                                    res
                                                },
                                                onBackupExercises = { oldName, newName ->
                                                    val res = repository.backupExercisesToGoogleSheets(oldName, newName)
                                                    if (res.isSuccess) dataVersion++
                                                    res
                                                },
                                                onBack = { currentScreen = lastPrimaryScreen }
                                            )
                                            Screen.HISTORY -> HistoryScreen(
                                                workouts = repository.getWorkoutsSorted(),
                                                getSetsForWorkout = { id -> repository.getSetsForWorkout(id) },
                                                onDeleteWorkout = { id ->
                                                    repository.deleteWorkout(id)
                                                    dataVersion++
                                                    lifecycleScope.launch {
                                                        val res = repository.syncWithGoogleSheets()
                                                        if (res.isSuccess) dataVersion++
                                                    }
                                                },
                                                onQuickSync = {
                                                    val res = repository.syncWithGoogleSheets()
                                                    if (res.isSuccess) dataVersion++
                                                    res
                                                },
                                                onSelectWorkout = { w ->
                                                    selectedWorkoutForDetail = w
                                                }
                                            )
                                            Screen.PROGRESS -> ProgressScreen(
                                                distinctExercises = repository.getDistinctExercisesByFrequency(),
                                                availableExercises = repository.appData.exercises,
                                                workouts = repository.appData.workouts,
                                                getSetsForExercise = { exName -> repository.getSetsForExercise(exName) },
                                                goals = repository.getGoals(),
                                                bodyWeights = repository.getBodyWeights(),
                                                trainingMode = trainingMode,
                                                onOpenModePicker = { showModePickerDialog = true },
                                                onNavigateGoals = { exName ->
                                                    selectedGoalExercise = exName
                                                    lastPrimaryScreen = Screen.PROGRESS
                                                    currentScreen = Screen.GOALS
                                                },
                                                onNavigateBodyWeight = {
                                                    bwReturnScreen = Screen.PROGRESS
                                                    currentScreen = Screen.BODY_WEIGHT
                                                },
                                                onOpenFourteenDaySummary = {
                                                    showSummaryDialog = true
                                                },
                                                initialExercise = selectedProgressExercise,
                                                onConsumeInitialExercise = { selectedProgressExercise = null }
                                            )
                                            Screen.GOALS -> GoalsScreen(
                                                goals = repository.getGoals(),
                                                workouts = repository.appData.workouts,
                                                allSets = repository.appData.sets,
                                                availableExercises = repository.appData.exercises,
                                                bodyWeights = repository.getBodyWeights(),
                                                getSetsForExercise = { exName -> repository.getSetsForExercise(exName) },
                                                trainingMode = trainingMode,
                                                onOpenModePicker = { showModePickerDialog = true },
                                                initialExerciseForGoal = selectedGoalExercise,
                                                onConsumeInitialExercise = { selectedGoalExercise = null },
                                                onSaveGoal = { goal ->
                                                    repository.saveGoal(goal)
                                                    dataVersion++
                                                },
                                                onDeleteGoal = { goalId ->
                                                    repository.deleteGoal(goalId)
                                                    dataVersion++
                                                },
                                                onToggleGoalEnabled = { goalId ->
                                                    repository.toggleGoalEnabled(goalId)
                                                    dataVersion++
                                                },
                                                onStartGoalSessionInLogger = { plan ->
                                                    pendingSuggestedPlan = plan
                                                    currentScreen = Screen.LOG
                                                    lastPrimaryScreen = Screen.LOG
                                                },
                                                onBack = {
                                                    currentScreen = Screen.PROGRESS
                                                    lastPrimaryScreen = Screen.PROGRESS
                                                }
                                            )
                                            Screen.SETTINGS -> SettingsScreen(
                                                currentSpreadsheetId = repository.getSpreadsheetId(),
                                                currentServiceAccountJson = repository.getServiceAccountJson(),
                                                lastSyncTime = repository.getLastSyncTime(),
                                                trainingMode = trainingMode,
                                                onSelectTrainingMode = updateTrainingMode,
                                                onSaveSpreadsheetId = { repository.setSpreadsheetId(it) },
                                                onSaveServiceAccountJson = { repository.setServiceAccountJson(it) },
                                                onClearCloudCredentials = {
                                                    repository.clearCloudCredentials()
                                                    dataVersion++
                                                },
                                                onTriggerSync = {
                                                    val res = repository.syncWithGoogleSheets()
                                                    if (res.isSuccess) {
                                                        trainingMode = repository.getTrainingMode()
                                                        dataVersion++
                                                    }
                                                    res
                                                },
                                                workoutCount = repository.appData.workouts.size,
                                                setCount = repository.appData.sets.size,
                                                exerciseCount = repository.appData.exercises.size,
                                                bodyWeights = repository.getBodyWeights(),
                                                healthConnectAvailable = isHealthConnectAvailable,
                                                onSyncHealthConnect = { syncHealthConnectWeights() },
                                                onAddManualWeight = { date, kg ->
                                                    repository.addManualBodyWeight(date, kg)
                                                    dataVersion++
                                                },
                                                onNavigateExercises = { currentScreen = Screen.EXERCISES },
                                                onOpenBodyWeightDashboard = {
                                                    bwReturnScreen = Screen.SETTINGS
                                                    currentScreen = Screen.BODY_WEIGHT
                                                }
                                            )
                                            Screen.BODY_WEIGHT -> BodyWeightScreen(
                                                bodyWeights = repository.getBodyWeights(),
                                                workouts = repository.appData.workouts,
                                                allSets = repository.appData.sets,
                                                distinctExercises = repository.getDistinctExercisesByFrequency(),
                                                getSetsForExercise = { exName -> repository.getSetsForExercise(exName) },
                                                isMale = dotsIsMale,
                                                trainingMode = trainingMode,
                                                onOpenModePicker = { showModePickerDialog = true },
                                                onSetMale = {
                                                    dotsIsMale = it
                                                    repository.setDotsIsMale(it)
                                                },
                                                useLbs = bwUseLbs,
                                                onSetUseLbs = {
                                                    bwUseLbs = it
                                                    repository.setBwUseLbs(it)
                                                },
                                                healthConnectAvailable = isHealthConnectAvailable,
                                                onSyncHealthConnect = { syncHealthConnectWeights() },
                                                onAddManualWeight = { date, kg ->
                                                    repository.addManualBodyWeight(date, kg)
                                                    dataVersion++
                                                },
                                                onDeleteWeight = { date ->
                                                    repository.deleteBodyWeight(date)
                                                    dataVersion++
                                                    lifecycleScope.launch {
                                                        val res = repository.syncWithGoogleSheets()
                                                        if (res.isSuccess) dataVersion++
                                                    }
                                                },
                                                onBack = {
                                                    currentScreen = bwReturnScreen
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Floating frosted-glass bottom navigation dock
                    AnimatedVisibility(
                        visible = selectedWorkoutForDetail == null,
                        enter = fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 2 },
                        exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 2 },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        GlassFloatingBottomBar(
                            tabs = navTabs,
                            selectedId = if (currentScreen in PRIMARY_TABS) currentScreen.name else null,
                            onSelect = { tabId ->
                                val target = Screen.valueOf(tabId)
                                currentScreen = target
                                lastPrimaryScreen = target
                                selectedWorkoutForDetail = null
                            }
                        )
                    }

                    // Post-workout Goal Report popup when a session containing a goal exercise is logged
                    postWorkoutUpdatedGoal?.let { updatedGoal ->
                        val report = remember(updatedGoal, dataVersion, trainingMode) {
                            com.strengthlogz.mobile.util.GoalEngine.generateExerciseReport(
                                goal = updatedGoal,
                                workouts = repository.appData.workouts,
                                exerciseSets = repository.getSetsForExercise(updatedGoal.exerciseName),
                                allSets = repository.appData.sets,
                                exercisesCatalog = repository.appData.exercises,
                                bodyWeights = repository.getBodyWeights(),
                                trainingMode = trainingMode
                            )
                        }
                        com.strengthlogz.mobile.ui.ExerciseGoalReportDialog(
                            report = report,
                            onDismiss = { postWorkoutUpdatedGoal = null }
                        )
                    }

                    if (showSummaryDialog) {
                        FourteenDaySummaryDialog(
                            workouts = repository.appData.workouts,
                            sets = repository.appData.sets,
                            exercises = repository.appData.exercises,
                            bodyWeights = repository.getBodyWeights(),
                            goals = repository.getGoals(),
                            activeProgram = repository.getActiveProgram(),
                            isMale = dotsIsMale,
                            trainingMode = trainingMode,
                            onOpenModePicker = { showModePickerDialog = true },
                            savedSummaries = repository.getSavedSummaries(),
                            onSaveSummary = { entry ->
                                repository.saveSummaryEntry(entry)
                                dataVersion++
                            },
                            onDeleteSummary = { id ->
                                repository.deleteSummaryEntry(id)
                                dataVersion++
                            },
                            onDismiss = { showSummaryDialog = false }
                        )
                    }

                    if (showModePickerDialog) {
                        TrainingModePickerDialog(
                            currentMode = trainingMode,
                            onSelectMode = updateTrainingMode,
                            onDismiss = { showModePickerDialog = false }
                        )
                    }
                }
            }
        }
    }
}
