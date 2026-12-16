package com.example.mobileappproject

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WorkoutViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database = WorkoutDatabase.getDatabase(application)
    private val exerciseDao = database.exerciseDao()
    private val sessionDao = database.workoutSessionDao()

    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    private var planId = -1
    private var startTime = 0L

    fun startWorkout(id: Int) {
        if (planId == id) return
        planId = id
        startTime = System.currentTimeMillis()

        viewModelScope.launch {
            val exercises = exerciseDao.getExerciseForPlan(id).first()
            _uiState.update { it.copy(exercises = exercises) }
        }
    }

    fun completeSet() {
        val state = _uiState.value
        val exercise = state.currentExercise ?: return

        when {
            state.currentSet < exercise.sets -> {
                _uiState.update { it.copy(currentSet = it.currentSet + 1) }
            }
            state.exerciseIndex < state.exercises.lastIndex -> {
                _uiState.update { it.copy(exerciseIndex = it.exerciseIndex + 1, currentSet = 1) }
            }
            else -> finishWorkout()
        }
    }

    private fun finishWorkout() {
        val durationSeconds = ((System.currentTimeMillis() - startTime) / 1000).toInt()
        viewModelScope.launch {
            sessionDao.insert(
                WorkoutSession(
                    planId = planId,
                    date = System.currentTimeMillis(),
                    durationSeconds = durationSeconds
                )
            )
        }
        _uiState.update { it.copy(isFinished = true) }
    }
}