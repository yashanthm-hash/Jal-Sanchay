package com.example.raincollector.data.repository

import com.example.raincollector.data.local.dao.RainDao
import com.example.raincollector.data.local.entities.RainLog
import com.example.raincollector.data.local.entities.UserProfile
import kotlinx.coroutines.flow.Flow

class RainRepository(private val rainDao: RainDao) {
    val userProfile: Flow<UserProfile?> = rainDao.getUserProfile()
    val allRainLogs: Flow<List<RainLog>> = rainDao.getAllRainLogs()
    val totalLitersSaved: Flow<Double?> = rainDao.getTotalLitersSaved()

    suspend fun insertUserProfile(profile: UserProfile) {
        rainDao.insertUserProfile(profile)
    }

    suspend fun insertRainLog(log: RainLog) {
        rainDao.insertRainLog(log)
    }

    suspend fun deleteRainLog(log: RainLog) {
        rainDao.deleteRainLog(log)
    }
}
