package com.example.mobileappproject

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.mobileappproject.sensors.LightSensor
import com.example.mobileappproject.ui.plans.PlanViewModel
import com.example.mobileappproject.ui.settings.SettingsViewModel
import com.example.mobileappproject.ui.theme.MobileAppProjectTheme
import com.example.mobileappproject.workers.ReminderWorker
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    private val planViewModel: PlanViewModel by viewModels()

    private val settingsViewModel: SettingsViewModel by viewModels()

    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        requestNotificationPermission()
        scheduleReminder()

        setContent {
            val windowSize = calculateWindowSizeClass(this)
            val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
            var lightLevel by remember { mutableStateOf(-1f) }
            var autoDark by remember { mutableStateOf(false) }

            if (themeMode == "auto") {
                LightSensor(
                    onLightChanged = { lux ->
                        lightLevel = lux
                        if (lux < 10f) {
                            autoDark = true
                        } else if (lux > 30f) {
                            autoDark = false
                        }
                    }
                )
            }

            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                "auto" -> autoDark
                else -> isSystemInDarkTheme()
            }

            MobileAppProjectTheme(darkTheme = darkTheme) {
                WorkoutApp(
                    planViewModel = planViewModel,
                    settingsViewModel = settingsViewModel,
                    lightLevel = lightLevel,
                    windowWidth = windowSize.widthSizeClass
                )
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun scheduleReminder() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "workout_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}