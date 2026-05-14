package com.example.raincollector.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rain_logs")
data class RainLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val rainfallMm: Double,
    val litersSaved: Double
)
