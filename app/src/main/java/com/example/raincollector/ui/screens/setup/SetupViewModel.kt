package com.example.raincollector.ui.screens.setup

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raincollector.data.local.entities.UserProfile
import com.example.raincollector.data.repository.RainRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SetupViewModel(private val repository: RainRepository) : ViewModel() {

    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    var roofArea by mutableStateOf("")
    var tankCapacity by mutableStateOf("")

    fun onRoofAreaChange(newValue: String) {
        if (newValue.isEmpty() || newValue.toDoubleOrNull() != null) {
            roofArea = newValue
        }
    }

    fun onTankCapacityChange(newValue: String) {
        if (newValue.isEmpty() || newValue.toDoubleOrNull() != null) {
            tankCapacity = newValue
        }
    }

    fun saveProfile(onSuccess: () -> Unit) {
        val area = roofArea.toDoubleOrNull() ?: 0.0
        val capacity = tankCapacity.toDoubleOrNull() ?: 0.0
        
        if (area > 0 && capacity > 0) {
            viewModelScope.launch {
                repository.insertUserProfile(
                    UserProfile(
                        roofArea = area,
                        tankCapacity = capacity
                    )
                )
                onSuccess()
            }
        }
    }
}
