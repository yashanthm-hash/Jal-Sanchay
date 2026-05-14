package com.example.raincollector.ui.screens.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raincollector.data.local.entities.RainLog
import com.example.raincollector.data.local.entities.UserProfile
import com.example.raincollector.data.repository.RainRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: RainRepository) : ViewModel() {

    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val totalLitersSaved: StateFlow<Double> = repository.totalLitersSaved
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val rainLogs: StateFlow<List<RainLog>> = repository.allRainLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var showAddLogDialog by mutableStateOf(false)
    var rainfallInput by mutableStateOf("")

    fun onRainfallInputChange(newValue: String) {
        if (newValue.isEmpty() || newValue.toDoubleOrNull() != null) {
            rainfallInput = newValue
        }
    }

    fun addRainLog() {
        val rainfallMm = rainfallInput.toDoubleOrNull() ?: return
        val profile = userProfile.value ?: return

        // Formula: Area (sq. ft.) * Rainfall (mm) * 0.0929 * Runoff Coefficient
        // Note: 1 sq. ft. * 1 mm = 0.0929 sq. m * 1 mm = 0.0929 liters
        // Liters = Area (sqft) * 0.0929 * Rainfall (mm) * Coefficient
        val liters = profile.roofArea * 0.0929 * rainfallMm * profile.runoffCoefficient

        viewModelScope.launch {
            repository.insertRainLog(
                RainLog(
                    date = System.currentTimeMillis(),
                    rainfallMm = rainfallMm,
                    litersSaved = liters
                )
            )
            showAddLogDialog = false
            rainfallInput = ""
        }
    }

    fun deleteLog(log: RainLog) {
        viewModelScope.launch {
            repository.deleteRainLog(log)
        }
    }
}
