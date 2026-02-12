package com.example.elddriver.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import java.io.InputStream
import java.util.UUID

class BluetoothObdService {

    companion object {
        // Standard SPP UUID (used by most OBD devices)
        private val SPP_UUID: UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private var socket: BluetoothSocket? = null
    private var inputStream: InputStream? = null

    @SuppressLint("MissingPermission")
    fun connect(
        device: BluetoothDevice,
        onConnected: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        try {
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket?.connect()
            inputStream = socket?.inputStream

            Log.d("BT", "Connected to ${device.name}")
            onConnected()

        } catch (e: Exception) {
            Log.e("BT", "Connection failed", e)
            onError(e)
        }
    }

    fun readLine(): String? {
        val buffer = ByteArray(1024)
        val bytes = inputStream?.read(buffer) ?: return null
        return String(buffer, 0, bytes).trim()
    }

    fun disconnect() {
        try {
            inputStream?.close()
            socket?.close()
            Log.d("BT", "Disconnected")
        } catch (e: Exception) {
            Log.e("BT", "Disconnect error", e)
        }
    }
}
