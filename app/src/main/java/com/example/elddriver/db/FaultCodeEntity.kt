package com.example.elddriver.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fault_codes")
data class FaultCodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val description: String?,
    val engineLoad: Float?,
    val coolantTemp: Float?,
    val timestamp: Long,
    val isSynced: Boolean = false
)
