package com.example.mobileappproject

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileappproject.data.AppSettings
import com.example.mobileappproject.data.Exercise
import com.example.mobileappproject.data.WorkoutDatabase
import com.example.mobileappproject.data.WorkoutPlan
import com.example.mobileappproject.data.WorkoutSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkoutDatabaseTest {

    private lateinit var db: WorkoutDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, WorkoutDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertPlan_canBeReadBack() = runBlocking {
        db.workoutPlanDao().insert(WorkoutPlan(id = 1, name = "Push Day"))
        val plans = db.workoutPlanDao().getAllPlans().first()
        assertEquals(1, plans.size)
        assertEquals("Push Day", plans[0].name)
    }

    @Test
    fun updatePlan_changesName() = runBlocking {
        db.workoutPlanDao().insert(WorkoutPlan(id = 1, name = "Push Day"))
        db.workoutPlanDao().update(WorkoutPlan(id = 1, name = "Push Day A"))
        val plan = db.workoutPlanDao().getPlanById(1).first()
        assertEquals("Push Day A", plan?.name)
    }

    @Test
    fun deletePlan_alsoDeletesItsExercises() = runBlocking {
        val plan = WorkoutPlan(id = 1, name = "Leg Day")
        db.workoutPlanDao().insert(plan)
        db.exerciseDao().insert(Exercise(planId = 1, name = "Squat", sets = 3, reps = 5))
        db.workoutPlanDao().delete(plan)
        val exercises = db.exerciseDao().getExerciseForPlan(1).first()
        assertTrue(exercises.isEmpty())
    }

    @Test
    fun countSessionsSince_onlyCountsRecentSessions() = runBlocking {
        db.workoutPlanDao().insert(WorkoutPlan(id = 1, name = "Push Day"))
        db.workoutSessionDao().insert(
            WorkoutSession(
                planId = 1,
                date = 1_000L,
                durationSeconds = 60
            )
        )
        db.workoutSessionDao().insert(
            WorkoutSession(
                planId = 1,
                date = 5_000L,
                durationSeconds = 60
            )
        )
        val count = db.workoutSessionDao().countSessionsSince(2_000L)
        assertEquals(1, count)
    }

    @Test
    fun settings_insertThenUpdate_keepsOneRowWithNewValue() = runBlocking {
        db.settingsDao().insert(AppSettings(themeMode = "dark"))
        db.settingsDao().insert(AppSettings(themeMode = "light"))
        db.settingsDao().update(AppSettings(themeMode = "light"))
        val settings = db.settingsDao().getSettings().first()
        assertEquals("light", settings?.themeMode)
    }
}