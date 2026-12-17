package com.example.mobileappproject

import com.example.mobileappproject.data.Exercise
import com.example.mobileappproject.ui.workout.WorkoutUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkoutUiStateTest {

    private val bench = Exercise(id = 1, planId = 1, name = "Bench press", sets = 4, reps = 8)
    private val squat = Exercise(id = 2, planId = 1, name = "Squat", sets = 3, reps = 5)

    @Test
    fun currentExercise_atStart_isFirstExercise() {
        val state = WorkoutUiState(exercises = listOf(bench, squat))
        assertEquals(bench, state.currentExercise)
    }

    @Test
    fun currentExercise_afterMovingOn_isSecondExercise() {
        val state = WorkoutUiState(exercises = listOf(bench, squat), exerciseIndex = 1)
        assertEquals(squat, state.currentExercise)
    }

    @Test
    fun currentExercise_withNoExercises_isNull() {
        val state = WorkoutUiState()
        assertNull(state.currentExercise)
    }

    @Test
    fun currentExercise_indexPastEnd_isNullNotCrash() {
        val state = WorkoutUiState(exercises = listOf(bench), exerciseIndex = 5)
        assertNull(state.currentExercise)
    }
}