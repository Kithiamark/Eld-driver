package com.example.elddriver.ui.inspection

import android.content.Context
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.eld.EldEventSource
import com.example.elddriver.eld.EldEventType
import com.example.elddriver.session.DriverSession
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

object InspectionExportService {

    suspend fun exportJson(
        context: Context,
        db: EldDatabase,
        session: DriverSession
    ): File = withContext(Dispatchers.IO) {

        val now = System.currentTimeMillis()
        val inspectionStart =
            now - TimeUnit.DAYS.toMillis(8)

        val logs = db.eldLogDao()
            .getForInspection(
                start = inspectionStart,
                end = now
            )

        val exportId = java.util.UUID.randomUUID().toString()
        val deviceId =
            context.getSharedPreferences("eld_device", Context.MODE_PRIVATE)
                .getString("device_id", "unknown")

        val exportPayload = mapOf(
            "format" to "ELD_INSPECTION_JSON_V1",
            "export_id" to exportId,
            "exported_at" to now,
            "timezone" to java.util.TimeZone.getDefault().id,

            "driver" to mapOf(
                "id" to session.driverId,
                "name" to session.fullName,
                "email" to session.email,
                "license_number" to session.licenseNumber
            ),

            "vehicle" to mapOf(
                "vehicle_id" to session.vehicleId,
                "plate_number" to session.plateNumber,
                "vin" to session.vin
            ),

            "device" to mapOf(
                "device_id" to deviceId,
                "eld_provider" to "ELDDriver",
                "eld_version" to "1.0"
            ),

            "events" to logs.mapIndexed { index, log ->
                mapOf(
                    "sequence" to index + 1,
                    "timestamp" to log.timestamp,
                    "state" to log.state.name,
                    "event_type" to log.eventType.name.lowercase(),
                    "event_source" to log.eventSource.name.lowercase(),
                    "speed_kmh" to log.speedKmh,
                    "latitude" to log.latitude,
                    "longitude" to log.longitude,
                    "odometer_km" to null,
                    "engine_hours" to null
                )
            },

            "record_count" to logs.size
        )

        val gson = GsonBuilder()
            .setPrettyPrinting()
            .create()

        val file = File(
            context.cacheDir,
            "eld_inspection_${now}.json"
        )

        file.writeText(gson.toJson(exportPayload))
        file
    }

    suspend fun exportPdf(
        context: Context,
        db: EldDatabase,
        session: DriverSession
    ): File = withContext(Dispatchers.IO) {
        InspectionPdfExporter.exportPdf(
            context = context,
            db = db,
            session = session
        )
    }
}
