package com.example.elddriver.security

import android.content.Context
import androidx.core.content.edit
import com.example.elddriver.data.model.DriverSession

object SessionManager {

    private const val PREFS = "eld_session"

    fun saveSession(
        context: Context,
        token: String,
        session: DriverSession
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            putString("token", token)
            putLong("driver_id", session.driverId)
            putString("email", session.email)
            putString("full_name", session.fullName)
            putString("license_number", session.licenseNumber)
            putLong("vehicle_id", session.vehicleId ?: -1)
            putString("plate_number", session.plateNumber)
            putString("vin", session.vin)
        }
    }

    fun getToken(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("token", null)

    fun getDriver(context: Context): DriverSession? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val id = p.getLong("driver_id", -1)
        if (id == -1L) return null

        val vehicleId = p.getLong("vehicle_id", -1)

        return DriverSession(
            driverId = id,
            email = p.getString("email", "") ?: "",
            fullName = p.getString("full_name", null),
            licenseNumber = p.getString("license_number", null),
            vehicleId = vehicleId.takeIf { it != -1L },
            plateNumber = p.getString("plate_number", null),
            vin = p.getString("vin", null)
        )
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            clear()
        }
    }
}
