package com.wifianalyzer.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wifianalyzer.database.dao.SignalHistoryDao
import com.wifianalyzer.database.dao.ScanSessionDao
import com.wifianalyzer.database.entity.SignalHistoryEntity
import com.wifianalyzer.database.entity.ScanSessionEntity

@Database(
    entities = [
        SignalHistoryEntity::class,
        ScanSessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun signalHistoryDao(): SignalHistoryDao
    abstract fun scanSessionDao(): ScanSessionDao
}
