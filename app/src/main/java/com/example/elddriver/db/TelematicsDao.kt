package com.example.elddriver.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TelematicsDao {
    @Insert
    suspend fun insertSafetyEvent(event: SafetyEventEntity)

    @Insert
    suspend fun insertFaultCode(code: FaultCodeEntity)

    @Query("SELECT * FROM safety_events WHERE isSynced = 0")
    suspend fun getUnsyncedSafetyEvents(): List<SafetyEventEntity>

    @Query("SELECT * FROM fault_codes WHERE isSynced = 0")
    suspend fun getUnsyncedFaultCodes(): List<FaultCodeEntity>

    @Query("UPDATE safety_events SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSafetyEventsSynced(ids: List<Long>)

    @Query("UPDATE fault_codes SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markFaultCodesSynced(ids: List<Long>)
}
