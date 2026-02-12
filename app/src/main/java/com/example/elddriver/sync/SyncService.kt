package com.example.elddriver.sync

import com.example.elddriver.db.EldLogEntity
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

object SyncService {

    private const val SYNC_URL = "http://10.0.2.2:8000/sync"

    fun uploadLogs(
        token: String?,
        deviceId: String,
        logs: List<EldLogEntity>
    ) {
        val payload = JSONObject().apply {
            put("device_id", deviceId)
            put("gps_events", JSONArray().apply {
                logs.forEach { log ->
                    put(JSONObject().apply {
                        put("client_event_id", log.clientEventId)
                        put("latitude", log.latitude)
                        put("longitude", log.longitude)
                        put("speed_kmh", log.speedKmh)
                        put("engine_on", log.speedKmh > 1.0)
                        put("odometer_miles", log.odometerMiles)
                        put("engine_hours", log.engineHours)
                        put("recorded_at", Instant.ofEpochMilli(log.timestamp).toString())
                    })
                }
            })
        }

        val conn = URL(SYNC_URL).openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        if (token != null) {
            conn.setRequestProperty("Authorization", "Bearer $token")
        }
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true

        conn.outputStream.use {
            it.write(payload.toString().toByteArray())
        }

        if (conn.responseCode !in 200..299) {
            val err = conn.errorStream?.bufferedReader()?.readText()
            throw IllegalStateException("Sync failed (${conn.responseCode}): $err")
        }
    }
}
