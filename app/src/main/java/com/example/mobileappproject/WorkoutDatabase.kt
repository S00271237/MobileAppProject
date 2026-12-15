package com.example.mobileappproject

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// ROOM DATABASE CLASS

@Database (
    entities = [WorkoutPlan::class],
    version = 1,
    exportSchema = false
)

abstract class WorkoutDatabase : RoomDatabase() {

    abstract fun workoutPlanDao(): WorkoutPlanDao

    //New Database Instance

    companion object {
        // We want a single database through app
        @Volatile
        private var INSTANCE: WorkoutDatabase? = null

        //Function to return database
        fun getDatabase(context: Context): WorkoutDatabase {
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    // App context
                    context.applicationContext,
                    // DB class
                    WorkoutDatabase::class.java,
                    //Db name
                    "workout_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }

}