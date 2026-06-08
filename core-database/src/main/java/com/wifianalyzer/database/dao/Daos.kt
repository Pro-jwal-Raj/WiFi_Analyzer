package com.wifianalyzer.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.wifianalyzer.database.entity.SignalHistoryEntity
import com.wifianalyzer.database.entity.ScanSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SignalHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SignalHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<SignalHistoryEntity>)

    @Query("SELECT * FROM signal_history WHERE bssid = :bssid ORDER BY timestamp DESC LIMIT :limit")
    fun getHistoryForAp(bssid: String, limit: Int = 1000): Flow<List<SignalHistoryEntity>>

    @Query("SELECT * FROM signal_history WHERE timestamp > :since ORDER BY timestamp DESC")
    fun getRecentHistory(since: Long): Flow<List<SignalHistoryEntity>>

    @Query("DELETE FROM signal_history WHERE timestamp < :before")
    suspend fun deleteOlderThan(before: Long)

    @Query("SELECT COUNT(*) FROM signal_history")
    suspend fun getCount(): Int
}

@Dao
interface ScanSessionDao {

    @Insert
    suspend fun insert(session: ScanSessionEntity)

    @Query("SELECT * FROM scan_sessions ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSessions(limit: Int = 100): Flow<List<ScanSessionEntity>>
}
