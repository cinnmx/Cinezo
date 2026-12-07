package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WatchlistEntity::class,
        ContinueWatchingEntity::class,
        DownloadEntity::class,
        SearchHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CinnmxDatabase : RoomDatabase() {
    abstract fun cinnmxDao(): CinnmxDao

    companion object {
        @Volatile
        private var INSTANCE: CinnmxDatabase? = null

        fun getInstance(context: Context): CinnmxDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CinnmxDatabase::class.java,
                    "cinnmx_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
