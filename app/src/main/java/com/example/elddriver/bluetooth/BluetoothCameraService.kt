package com.example.elddriver.bluetooth

import android.bluetooth.BluetoothDevice
import android.util.Log

class BluetoothCameraService {

    fun connect(
        device: BluetoothDevice,
        onTrigger: () -> Unit
    ) {
        Log.d("BT_CAM", "Connected to camera: ${device.name}")

        // MVP: simulate camera trigger for demo
        onTrigger()
    }
}
