package com.example.elddriver.ui.dot

import android.content.Context
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.db.EldLogEntity
import com.example.elddriver.session.DriverSession
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object DotExportService {

    /**
     * DOT-compliant export (last 8 days)
     * MUST be called from a background thread or coroutine
     */
    suspend fun exportLogs(
        context: Context,
        db: EldDatabase,
        session: DriverSession
    ): File {

        val now = System.currentTimeMillis()
        val eightDaysAgo = now - (8L * 24 * 60 * 60 * 1000)

        val logs = db.eldLogDao()
            .getForInspection(
                start = eightDaysAgo,
                end = now
            )

        val root = JSONObject().apply {

            put("driver", JSONObject().apply {
                put("id", session.driverId)
                put("name", session.fullName)
                put("license", session.licenseNumber)
            })

            put("vehicle", JSONObject().apply {
                put("plate", session.plateNumber)
                put("vin", session.vin)
            })

            put("logs", JSONArray().apply {
                logs.forEach { log ->
                    put(logToJson(log))
                }
            })

            put("exportedAt", now)
            put("format", "DOT_ELD_EXPORT_V1")
        }

        val file = File(
            context.cacheDir,
            "dot_export_${System.currentTimeMillis()}.json"
        )

        file.writeText(root.toString(2))
        return file
    }

    private fun logToJson(log: EldLogEntity): JSONObject =
        JSONObject().apply {
            put("timestamp", log.timestamp)
            put("state", log.state.name)
            put("eventType", log.eventType.name)
            put("eventSource", log.eventSource.name)
            put("latitude", log.latitude)
            put("longitude", log.longitude)
            put("speedKmh", log.speedKmh)
            put("eventId", log.clientEventId)
        }
}
