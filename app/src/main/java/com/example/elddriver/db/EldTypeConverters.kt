package com.example.elddriver.db

import androidx.room.TypeConverter
import com.example.elddriver.eld.DrivingState
import com.example.elddriver.eld.EldEventSource
import com.example.elddriver.eld.EldEventType

class EldTypeConverters {

    /* ---------- DrivingState ---------- */

    @TypeConverter
    fun fromDrivingState(state: DrivingState): String =
        state.name

    @TypeConverter
    fun toDrivingState(value: String): DrivingState =
        DrivingState.valueOf(value)

    /* ---------- EldEventType ---------- */

    @TypeConverter
    fun fromEventType(type: EldEventType): String =
        type.name

    @TypeConverter
    fun toEventType(value: String): EldEventType =
        EldEventType.valueOf(value)

    /* ---------- EldEventSource ---------- */

    @TypeConverter
    fun fromEventSource(source: EldEventSource): String =
        source.name

    @TypeConverter
    fun toEventSource(value: String): EldEventSource =
        EldEventSource.valueOf(value)
}
