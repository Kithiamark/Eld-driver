package com.example.elddriver.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.elddriver.eld.DrivingState
import com.example.elddriver.eld.EldEventSource
import com.example.elddriver.eld.EldEventType

@Entity(
    tableName = "eld_logs",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["eventType"]),
        Index(value = ["eventSource"]),
        Index(value = ["synced"]),
        Index(value = ["clientEventId"], unique = true)
    ]
)
data class EldLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Double,
    val state: DrivingState,
    val eventType: EldEventType,
    val eventSource: EldEventSource,
    val clientEventId: String,
    val synced: Boolean = false,
    val odometerMiles: Double = 0.0,
    val engineHours: Double = 0.0,
    val malfunctionCode: String? = null // New Field
)
