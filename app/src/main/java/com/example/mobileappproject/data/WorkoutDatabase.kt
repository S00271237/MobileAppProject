package com.example.mobileappproject.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// ROOM DATABASE CLASS

@Database (
    entities = [
        WorkoutPlan::class,
        Exercise::class,
        WorkoutSession::class,
        ProgressPhoto::class,
        AppSettings::class,],

    version = 3,
    exportSchema = false
)

abstract class WorkoutDatabase : RoomDatabase() {

    abstract fun workoutPlanDao(): WorkoutPlanDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun progressPhotoDao(): ProgressPhotoDao

    abstract fun settingsDao(): SettingsDao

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
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }

}