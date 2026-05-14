package com.example.raincollector.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 0,
    val roofArea: Double,
    val tankCapacity: Double,
    val runoffCoefficient: Double = 0.8
)
