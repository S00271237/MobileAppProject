package com.example.mobileappproject

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.example.mobileappproject.ui.theme.MobileAppProjectTheme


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
    modifier: Modifier = Modifier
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
    planViewModel: PlanViewModel
) {
    val backStackEntry by navController.currentBackStackEntryAsState()

    val currentScreen = WorkoutScreen.valueOf(
        backStackEntry?.destination?.route?.substringBefore("?")?.substringBefore("/") ?: WorkoutScreen.Home.name    )
    Scaffold(
        topBar ={
            WorkoutAppBar(
                currentScreen =currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() }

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
                    onPhotosClicked = { navController.navigate(WorkoutScreen.Camera.name) }
                )
            }
            composable(route = WorkoutScreen.PlanList.name) {
                val plans by planViewModel.plans.collectAsStateWithLifecycle()
                PlanListScreen(
                    plans = plans,
                    onPlanClicked = {id -> navController.navigate("${WorkoutScreen.EditPlan.name}?planId=$id")},
                    onAddClicked = {navController.navigate(WorkoutScreen.EditPlan.name)},
                    onDeleteClicked = {plan -> planViewModel.deletePlan(plan)},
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

                )
            }
            composable(
                route = "${WorkoutScreen.ActiveWorkout.name}/{planId}",
                arguments = listOf(navArgument("planId") { type = NavType.IntType })
            ) { backStackEntry ->
                val planId = backStackEntry.arguments?.getInt("planId") ?: -1

                val workoutViewModel: WorkoutViewModel = viewModel()
                val uiState by workoutViewModel.uiState.collectAsStateWithLifecycle()

                var lightLevel by remember { mutableStateOf(-1f) }

                WorkoutSensors(
                    onShake = { workoutViewModel.startRest() },
                    onLightChanged = { lux -> lightLevel = lux }
                )

                val isDim = lightLevel in 0f..10f

                LaunchedEffect(planId) {
                    workoutViewModel.startWorkout(planId)
                }

                MobileAppProjectTheme(darkTheme = isDim) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        ActiveWorkoutScreen(
                            uiState = uiState,
                            lightLevel = lightLevel,
                            onCompleteSet = { workoutViewModel.completeSet() },
                            onDone = { navController.navigateUp() },
                            onStartRest = { workoutViewModel.startRest() },
                            onSkipRest = { workoutViewModel.skipRest() }
                        )
                    }
                }
            }
            composable(route = WorkoutScreen.Camera.name) {
                val photoViewModel: PhotoViewModel = viewModel()
                val photos by photoViewModel.photos.collectAsStateWithLifecycle()

                CameraScreen(
                    photos = photos,
                    onPhotoTaken = { bitmap -> photoViewModel.savePhoto(bitmap) },
                    onDeletePhoto = { photo -> photoViewModel.deletePhoto(photo) }
                )
            }
        }
    }
}