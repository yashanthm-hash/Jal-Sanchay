package com.example.raincollector.data.local.dao

import androidx.room.*
import com.example.raincollector.data.local.entities.RainLog
import com.example.raincollector.data.local.entities.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface RainDao {
    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 0")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    // Rain Logs
    @Query("SELECT * FROM rain_logs ORDER BY date DESC")
    fun getAllRainLogs(): Flow<List<RainLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRainLog(log: RainLog)

    @Delete
    suspend fun deleteRainLog(log: RainLog)

    @Query("SELECT SUM(litersSaved) FROM rain_logs")
    fun getTotalLitersSaved(): Flow<Double?>
}
