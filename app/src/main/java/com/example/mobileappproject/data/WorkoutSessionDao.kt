package com.example.mobileappproject.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSessionDao{
    @Insert
    suspend fun insert(workoutSession: WorkoutSession)

    @Query("SELECT * FROM workout_sessions ORDER BY date DESC")

    fun getAllSessions(): Flow<List<WorkoutSession>>


    @Query("SELECT COUNT(*) FROM workout_sessions WHERE date >= :since")

    suspend fun countSessionsSince(since: Long): Int
}