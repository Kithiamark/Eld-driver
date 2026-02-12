package com.example.elddriver.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "safety_events")
data class SafetyEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventType: String, // HARD_BRAKE, RAPID_ACCEL
    val severity: Float,
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Float,
    val timestamp: Long,
    val isSynced: Boolean = false
)
