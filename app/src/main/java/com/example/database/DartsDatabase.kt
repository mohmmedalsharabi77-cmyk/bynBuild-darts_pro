package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerEntity::class, MatchHistoryEntity::class, AchievementEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DartsDatabase : RoomDatabase() {
    abstract fun dartsDao(): DartsDao

    companion object {
        @Volatile
        private var INSTANCE: DartsDatabase? = null

        fun getInstance(context: Context): DartsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DartsDatabase::class.java,
                    "darts_pro_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
