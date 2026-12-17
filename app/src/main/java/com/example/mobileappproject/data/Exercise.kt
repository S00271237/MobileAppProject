package com.example.mobileappproject.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutPlan::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
)
data class Exercise(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val planId: Int,
    val name: String,
    val sets: Int,
    val reps: Int,
    val description: String = "",
)


