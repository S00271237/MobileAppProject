package com.example.mobileappproject.data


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

    fun getAllPlans(): Flow<List<WorkoutPlan>>

    @Query("SELECT * FROM workout_plans WHERE id = :id")

    fun getPlanById(id: Int): Flow<WorkoutPlan?>

    @Update
    suspend fun update(plan: WorkoutPlan)

    @Delete
    suspend fun delete(plan: WorkoutPlan)

}