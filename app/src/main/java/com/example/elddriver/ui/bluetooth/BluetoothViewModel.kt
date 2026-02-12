package com.example.elddriver.ui.bluetooth

import android.bluetooth.BluetoothAdapter
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import com.example.elddriver.eld.EldBluetoothPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class BluetoothViewModel(
    private val prefs: SharedPreferences
) : ViewModel() {

    private val adapter: BluetoothAdapter? =
        BluetoothAdapter.getDefaultAdapter()

    val bluetoothAvailable: Boolean
        get() = adapter != null && adapter.isEnabled

    fun getConnectedDevice(): BluetoothDeviceUi? {
        return devices.value.firstOrNull { it.connected }
    }


    private val _devices =
        MutableStateFlow<List<BluetoothDeviceUi>>(emptyList())
    val devices: StateFlow<List<BluetoothDeviceUi>> = _devices

    private val _connectedAddress =
        MutableStateFlow(
            prefs.getString(EldBluetoothPrefs.KEY_OBD_ADDRESS, null)
        )
    val connectedAddress: StateFlow<String?> = _connectedAddress

    init {
        refreshDevices()
    }

    fun refreshDevices() {
        val bonded = adapter?.bondedDevices ?: emptySet()

        _devices.value = bonded.map {
            BluetoothDeviceUi(
                name = it.name ?: "Unknown device",
                address = it.address,
                bonded = true,
                connected = it.address == _connectedAddress.value
            )
        }
    }

    fun connect(device: BluetoothDeviceUi) {
        prefs.edit()
            .putString(EldBluetoothPrefs.KEY_OBD_ADDRESS, device.address)
            .apply()

        _connectedAddress.value = device.address
        refreshDevices()
    }

    fun disconnect() {
        prefs.edit()
            .remove(EldBluetoothPrefs.KEY_OBD_ADDRESS)
            .apply()

        _connectedAddress.value = null
        refreshDevices()
    }
}
