package com.example.elddriver.ui.bluetooth

data class BluetoothDeviceUi(
    val name: String,
    val address: String,
    val bonded: Boolean,
    val connected: Boolean
)
