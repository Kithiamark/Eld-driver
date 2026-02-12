package com.example.elddriver.sync

import android.content.Context
import java.util.UUID

object DeviceIdProvider {

    private const val PREFS = "eld_device"
    private const val KEY = "device_id"

    fun get(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        return prefs.getString(KEY, null)
            ?: UUID.randomUUID().toString().also { id ->
                prefs.edit().putString(KEY, id).apply()
            }
    }
}
