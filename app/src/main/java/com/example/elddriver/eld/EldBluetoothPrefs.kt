package com.example.elddriver.eld

/**
 * SharedPreferences keys for Bluetooth / OBD selection
 *
 * Used by:
 * - BluetoothConnection UI
 * - GpsForegroundService
 * - Auto-reconnect logic
 */
object EldBluetoothPrefs {

    const val PREFS_NAME = "eld_bluetooth"

    //** MAC address of the selected OBD device */
    const val KEY_OBD_ADDRESS = "connected_obd_address"
}
