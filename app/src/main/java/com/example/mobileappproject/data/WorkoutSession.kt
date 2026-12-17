package com.example.mobileappproject.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions")

data class WorkoutSession(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val planId: Int,
    val date: Long,
    val durationSeconds: Int
)


