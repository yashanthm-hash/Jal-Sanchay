package com.example.raincollector

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.raincollector.data.local.RainDatabase
import com.example.raincollector.data.repository.RainRepository
import com.example.raincollector.ui.navigation.Destination
import com.example.raincollector.ui.navigation.NavGraph
import com.example.raincollector.ui.theme.RainCollectorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = RainDatabase.getDatabase(this)
        val repository = RainRepository(database.rainDao())

        enableEdgeToEdge()
        setContent {
            val userProfile by repository.userProfile.collectAsState(initial = null)
            
            RainCollectorTheme {
                if (userProfile != null || (userProfile == null && isProfileLoadingFinished(userProfile))) {
                    val startDestination = if (userProfile == null) Destination.Setup else Destination.Dashboard
                    NavGraph(
                        repository = repository,
                        startDestination = startDestination
                    )
                }
            }
        }
    }

    private fun isProfileLoadingFinished(profile: Any?): Boolean {
        // Simple helper to decide if we should show Setup screen
        // In a real app, this might be more robust
        return true 
    }
}
