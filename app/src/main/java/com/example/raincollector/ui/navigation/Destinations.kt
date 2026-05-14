package com.example.raincollector.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface Destination : NavKey {
    @Serializable
    data object Setup : Destination

    @Serializable
    data object Dashboard : Destination

    @Serializable
    data object History : Destination

    @Serializable
    data object Tips : Destination
}
