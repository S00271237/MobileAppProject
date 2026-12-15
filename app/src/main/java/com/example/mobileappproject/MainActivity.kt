package com.example.mobileappproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.mobileappproject.ui.theme.MobileAppProjectTheme

class MainActivity : ComponentActivity() {
    private val planViewModel: PlanViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
        MobileAppProjectTheme {
            WorkoutApp(planViewModel = planViewModel)
            }
        }
    }
}