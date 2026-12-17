package com.example.mobileappproject.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileappproject.data.AppSettings
import com.example.mobileappproject.data.WorkoutDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database = WorkoutDatabase.getDatabase(application)
    private val settingsDao = database.settingsDao()

    val themeMode: StateFlow<String> = settingsDao.getSettings()
        .map { settings -> settings?.themeMode ?: "system" }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = "system"
        )

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            val settings = AppSettings(themeMode = mode)
            settingsDao.insert(settings)
            settingsDao.update(settings)
        }
    }
}