package com.example.elddriver.ui.bluetooth

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun BluetoothRoute(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences(
            "eld_bluetooth",
            android.content.Context.MODE_PRIVATE
        )
    }

    val vm: BluetoothViewModel =
        viewModel(factory = BluetoothViewModelFactory(prefs))

    val devices by vm.devices.collectAsState()

    BluetoothConnectionScreen(
        devices = devices,
        bluetoothAvailable = vm.bluetoothAvailable,
        onConnect = vm::connect,
        onDisconnect = vm::disconnect,
        onRefresh = vm::refreshDevices,
        onBack = onBack
    )
}

