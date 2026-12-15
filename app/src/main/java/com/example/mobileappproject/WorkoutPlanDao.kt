package com.example.mobileappproject


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

//Add new imports
import androidx.room.Delete
import androidx.room.Update

// Flow is part of Kotlin Coroutines
import kotlinx.coroutines.flow.Flow


@Dao
interface WorkoutPlanDao {
    @Insert
    suspend fun insert(plan: WorkoutPlan)

    @Query("SELECT * FROM workout_plans ORDER BY name ASC")
    //suspend fun getAllNotes() : List<Note>

    fun getAllPlans(): Flow<List<WorkoutPlan>>

    @Update
    suspend fun update(plan: WorkoutPlan)

    @Delete
    suspend fun delete(plan: WorkoutPlan)

}