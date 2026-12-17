package com.example.mobileappproject

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.mobileappproject.sensors.WorkoutSensors
import com.example.mobileappproject.ui.camera.CameraScreen
import com.example.mobileappproject.ui.camera.PhotoViewModel
import com.example.mobileappproject.ui.home.HomeScreen
import com.example.mobileappproject.ui.plans.EditPlanScreen
import com.example.mobileappproject.ui.plans.PlanListScreen
import com.example.mobileappproject.ui.plans.PlanViewModel
import com.example.mobileappproject.ui.settings.SettingsScreen
import com.example.mobileappproject.ui.settings.SettingsViewModel
import com.example.mobileappproject.ui.workout.ActiveWorkoutScreen
import com.example.mobileappproject.ui.workout.WorkoutViewModel
import com.example.mobileappproject.workers.ReminderWorker

enum class WorkoutScreen(@StringRes val title: Int) {
    Home(title = R.string.home_title),
    PlanList(title = R.string.plan_list),
    EditPlan(title = R.string.edit_workout_plan),
    ActiveWorkout(title = R.string.begin_workout),
    Camera(title = R.string.camera),
    Setting(title = R.string.settings)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutAppBar(
    currentScreen: WorkoutScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = { Text(stringResource(currentScreen.title)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_button)
                    )
                }
            }
        }
    )
}

@Composable
fun WorkoutApp(
    navController: NavHostController = rememberNavController(),
    planViewModel: PlanViewModel,
    settingsViewModel: SettingsViewModel,
    lightLevel: Float,
    windowWidth: WindowWidthSizeClass,
) {
    val isWide = windowWidth != WindowWidthSizeClass.Compact
    val backStackEntry by navController.currentBackStackEntryAsState()

    val currentScreen = WorkoutScreen.valueOf(
        backStackEntry?.destination?.route?.substringBefore("?")?.substringBefore("/") ?: WorkoutScreen.Home.name    )
    Scaffold(
        topBar ={
            WorkoutAppBar(
                currentScreen =currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() },

            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = WorkoutScreen.Home.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = WorkoutScreen.Home.name) {
                HomeScreen(
                    onSeePlansClicked = { navController.navigate(WorkoutScreen.PlanList.name) },
                    onEditPlanClicked = { navController.navigate(WorkoutScreen.EditPlan.name) },
                    onBeginWorkoutClicked = { navController.navigate(WorkoutScreen.PlanList.name) },
                    onPhotosClicked = { navController.navigate(WorkoutScreen.Camera.name) },
                    onSettingsClicked = { navController.navigate(WorkoutScreen.Setting.name) }
                )
            }
            composable(route = WorkoutScreen.PlanList.name) {
                val plans by planViewModel.plans.collectAsStateWithLifecycle()
                PlanListScreen(
                    plans = plans,
                    onPlanClicked = { id -> navController.navigate("${WorkoutScreen.EditPlan.name}?planId=$id") },
                    onAddClicked = { navController.navigate(WorkoutScreen.EditPlan.name) },
                    onDeleteClicked = { plan -> planViewModel.deletePlan(plan) },
                    onStartClicked = { id -> navController.navigate("${WorkoutScreen.ActiveWorkout.name}/$id") }

                )
            }
            composable(route = "${WorkoutScreen.EditPlan.name}?planId={planId}",
                arguments = listOf(navArgument("planId")    {
                    type = NavType.IntType
                    defaultValue = -1
                })
            ) { backStackEntry ->
                val planId = backStackEntry.arguments?.getInt("planId") ?: -1

                val plan by remember(planId) { planViewModel.getPlan(planId) }
                    .collectAsStateWithLifecycle(initialValue = null)
                val exercises by remember(planId) { planViewModel.getExercises(planId) }
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                EditPlanScreen(
                    initialName = plan?.name ?: "",
                    onSave = { name ->
                        val currentPlan = plan
                        if (currentPlan == null) {
                            planViewModel.addPlan(name)
                        } else {
                            planViewModel.updatePlan(currentPlan.copy(name = name))
                        }
                        navController.navigateUp()
                    },
                    onCancel = {
                        navController.navigateUp()
                    },

                    exercises = exercises,
                    isExistingPlan = planId != -1,
                    onDeleteExercise = { exercise -> planViewModel.deleteExercise(exercise) },
                    onAddExercise = { name, sets, reps, description ->
                        planViewModel.addExercise(planId, name, sets, reps, description)
                    },
                    isWide = isWide,

                    )
            }
            composable(
                route = "${WorkoutScreen.ActiveWorkout.name}/{planId}",
                arguments = listOf(navArgument("planId") { type = NavType.IntType })
            ) { backStackEntry ->
                val planId = backStackEntry.arguments?.getInt("planId") ?: -1

                val workoutViewModel: WorkoutViewModel = viewModel()
                val uiState by workoutViewModel.uiState.collectAsStateWithLifecycle()

                WorkoutSensors(
                    onShake = { workoutViewModel.startRest() }
                )

                LaunchedEffect(planId) {
                    workoutViewModel.startWorkout(planId)
                }

                ActiveWorkoutScreen(
                    uiState = uiState,
                    onCompleteSet = { workoutViewModel.completeSet() },
                    onDone = { navController.navigateUp() },
                    onStartRest = { workoutViewModel.startRest() },
                    onSkipRest = { workoutViewModel.skipRest() }
                )
            }
            composable(route = WorkoutScreen.Camera.name) {
                val photoViewModel: PhotoViewModel = viewModel()
                val photos by photoViewModel.photos.collectAsStateWithLifecycle()

                CameraScreen(
                    photos = photos,
                    onPhotoTaken = { bitmap -> photoViewModel.savePhoto(bitmap) },
                    onDeletePhoto = { photo -> photoViewModel.deletePhoto(photo) },
                    isWide = isWide,
                )
            }
            composable(route = WorkoutScreen.Setting.name) {
                val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
                val context = LocalContext.current

                SettingsScreen(
                    themeMode = themeMode,
                    lightLevel = lightLevel,
                    onThemeSelected = { mode -> settingsViewModel.setThemeMode(mode) },
                    onTestReminder = {
                        WorkManager.getInstance(context)
                            .enqueue(OneTimeWorkRequestBuilder<ReminderWorker>().build())
                    }
                )
            }
        }
    }
}