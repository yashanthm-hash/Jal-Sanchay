package com.example.raincollector.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.raincollector.data.local.dao.RainDao
import com.example.raincollector.data.local.entities.RainLog
import com.example.raincollector.data.local.entities.UserProfile

@Database(entities = [UserProfile::class, RainLog::class], version = 1, exportSchema = false)
abstract class RainDatabase : RoomDatabase() {
    abstract fun rainDao(): RainDao

    companion object {
        @Volatile
        private var INSTANCE: RainDatabase? = null

        fun getDatabase(context: Context): RainDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RainDatabase::class.java,
                    "rain_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
