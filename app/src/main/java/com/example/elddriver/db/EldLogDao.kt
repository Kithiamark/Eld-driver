package com.example.elddriver.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import com.example.elddriver.eld.EldEventType

@Dao
interface EldLogDao {

    /* ---------- INSERT ---------- */

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(log: EldLogEntity)

    /* ---------- CORE QUERIES ---------- */

    @Query("""
        SELECT * FROM eld_logs
        ORDER BY timestamp ASC, id ASC
    """)
    fun observeAll(): Flow<List<EldLogEntity>>

    @Query("""
        SELECT * FROM eld_logs
        ORDER BY timestamp DESC, id DESC
        LIMIT 1
    """)
    fun observeLatest(): Flow<EldLogEntity?>

    @Query("""
        SELECT * FROM eld_logs
        WHERE eventType = :type
        ORDER BY timestamp ASC
    """)
    suspend fun getByType(type: EldEventType): List<EldLogEntity>

    @Query("""
        SELECT * FROM eld_logs
        WHERE synced = 0
        ORDER BY timestamp ASC
    """)
    suspend fun getUnsynced(): List<EldLogEntity>

    @Query("""
        UPDATE eld_logs
        SET synced = 1
        WHERE clientEventId IN (:ids)
    """)
    suspend fun markSynced(ids: List<String>)

    /* ---------- EXPORT / INSPECTION ---------- */

    @Query("""
        SELECT * FROM eld_logs
        WHERE timestamp BETWEEN :start AND :end
        ORDER BY timestamp ASC, id ASC
    """)
    suspend fun getForInspection(
        start: Long,
        end: Long
    ): List<EldLogEntity>
}
