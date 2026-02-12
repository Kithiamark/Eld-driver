package com.example.elddriver.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eld_system_events")
data class EldSystemEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val event: String,
    val details: String? = null
)
