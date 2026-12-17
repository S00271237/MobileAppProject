package com.example.mobileappproject

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileappproject.data.Exercise
import com.example.mobileappproject.ui.plans.EditPlanScreen
import com.example.mobileappproject.ui.theme.MobileAppProjectTheme
import com.example.mobileappproject.ui.workout.ActiveWorkoutScreen
import com.example.mobileappproject.ui.workout.WorkoutUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScreensUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val bench = Exercise(id = 1, planId = 1, name = "Bench press", sets = 4, reps = 8)

    @Test
    fun activeWorkout_showsCurrentExerciseAndSet() {
        composeTestRule.setContent {
            MobileAppProjectTheme {
                ActiveWorkoutScreen(
                    uiState = WorkoutUiState(exercises = listOf(bench), currentSet = 2),
                    onCompleteSet = {},
                    onDone = {},
                    onStartRest = {},
                    onSkipRest = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Bench press").assertIsDisplayed()
        composeTestRule.onNodeWithText("Set 2 of 4").assertIsDisplayed()
    }

    @Test
    fun activeWorkout_completeSetButton_callsCallback() {
        var clicked = false
        composeTestRule.setContent {
            MobileAppProjectTheme {
                ActiveWorkoutScreen(
                    uiState = WorkoutUiState(exercises = listOf(bench)),
                    onCompleteSet = { clicked = true },
                    onDone = {},
                    onStartRest = {},
                    onSkipRest = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Complete set").performClick()
        assertTrue(clicked)
    }

    @Test
    fun activeWorkout_whenFinished_showsCompleteMessage() {
        composeTestRule.setContent {
            MobileAppProjectTheme {
                ActiveWorkoutScreen(
                    uiState = WorkoutUiState(exercises = listOf(bench), isFinished = true),
                    onCompleteSet = {},
                    onDone = {},
                    onStartRest = {},
                    onSkipRest = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Workout complete!").assertIsDisplayed()
    }

    @Test
    fun editPlan_typingNameAndSaving_passesNameUp() {
        var savedName = ""
        composeTestRule.setContent {
            MobileAppProjectTheme {
                EditPlanScreen(
                    onSave = { savedName = it },
                    onCancel = {}
                )
            }
        }
        composeTestRule.onNode(hasSetTextAction()).performTextInput("Leg Day")
        composeTestRule.onNodeWithText("Save").performClick()
        assertEquals("Leg Day", savedName)
    }

    @Test
    fun editPlan_newPlan_showsSaveFirstMessage() {
        composeTestRule.setContent {
            MobileAppProjectTheme {
                EditPlanScreen(
                    onSave = {},
                    onCancel = {},
                    isExistingPlan = false
                )
            }
        }
        composeTestRule.onNodeWithText("Save the plan first to add exercises").assertIsDisplayed()
    }
}