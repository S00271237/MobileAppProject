package com.example.mobileappproject.ui.workout

import com.example.mobileappproject.data.Exercise

data class WorkoutUiState(
    val exercises: List<Exercise> = emptyList(),
    val exerciseIndex: Int = 0,
    val currentSet: Int = 1,
    val restSecondsLeft: Int = 0,
    val isFinished: Boolean = false
) {
    val currentExercise: Exercise?
        get() = exercises.getOrNull(exerciseIndex)
}