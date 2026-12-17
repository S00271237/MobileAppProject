package com.example.mobileappproject.ui.plans

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileappproject.data.WorkoutDatabase
import com.example.mobileappproject.data.WorkoutPlan
import com.example.mobileappproject.data.Exercise
import kotlinx.coroutines.flow.Flow

import kotlinx.coroutines.launch


//USed ti convert Flow into StateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class PlanViewModel(
    application: Application
): AndroidViewModel(application) {
    //Step 1 Connect Database
    private val database = WorkoutDatabase.getDatabase(application)
    private val planDao = database.workoutPlanDao()

    private val exerciseDao = database.exerciseDao()

// Step 2: Create stateFlow
    val plans: StateFlow<List<WorkoutPlan>> =
    planDao.getAllPlans().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )


    //Step 3: Funtion to add notes
    fun addPlan(name: String){
        //Remove spaces from start or end
        val cleantext = name.trim()

        //Dont save empty notes
        if (cleantext.isEmpty()) return

        //start a corutine assoiciated with the ViewModel

        viewModelScope.launch {
            //Create a new note Object
            val newPlan = WorkoutPlan(name = cleantext)

            //call DAO to insert new note into the DB
            planDao.insert(newPlan)

        }
    }

    fun updatePlan(plan: WorkoutPlan){

        //Remove spaces from the edited text
        val cleanText = plan.name.trim()

        if (cleanText.isEmpty()) return

        //Start a coroutinne associated with the viewModel
        viewModelScope.launch {
            // Create a copy of the note with cleaned text

            // The Original id stays the same
            val updatedPlan = plan.copy(name = cleanText)

            //Call the DAO to update the existing note
            planDao.update(updatedPlan)
        }
    }

    fun deletePlan(plan: WorkoutPlan){

        // Start a coroutine assiciated with the viewModel
        viewModelScope.launch {
            // Call the DAO to delete the note
            planDao.delete(plan)
        }
    }

    fun getPlan(id: Int): Flow<WorkoutPlan?> = planDao.getPlanById(id)

    fun getExercises(planId: Int): Flow<List<Exercise>> =
        exerciseDao.getExerciseForPlan(planId)

    fun addExercise(planId: Int, name: String, sets: Int, reps: Int, description: String) {
        val cleanText = name.trim()

        if (cleanText.isEmpty()) return

        if (sets < 1 || reps < 1) return

        val newExercise = Exercise(
            planId = planId,
            name = cleanText,
            sets = sets,
            reps = reps,
            description = description.trim()
        )

        viewModelScope.launch {
            exerciseDao.insert(newExercise)
        }
    }

    fun deleteExercise(exercise: Exercise){
        viewModelScope.launch {
            exerciseDao.delete(exercise)
        }
    }

}