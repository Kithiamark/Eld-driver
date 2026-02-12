package com.example.elddriver.ui.bluetooth

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.elddriver.ui.theme.ELDDriverTheme

class BluetoothActivity : ComponentActivity() {

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {
            // ViewModel will re-evaluate bonded devices automatically
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ensureBluetoothPermissions()

        val prefs =
            getSharedPreferences(
                "eld_bluetooth",
                Context.MODE_PRIVATE
            )

        setContent {
            ELDDriverTheme {

                val vm: BluetoothViewModel =
                    viewModel(
                        factory = BluetoothViewModelFactory(prefs)
                    )

                val devices by vm.devices.collectAsState()

                BluetoothConnectionScreen(
                    devices = devices,
                    bluetoothAvailable = vm.bluetoothAvailable,
                    onConnect = vm::connect,
                    onDisconnect = vm::disconnect,
                    onRefresh = vm::refreshDevices,
                    onBack = { finish() }   // ✅ THIS IS CORRECT
                )

            }
        }
    }

    private fun ensureBluetoothPermissions() {
        val requiredPermissions =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN
                )
            } else {
                arrayOf(
                    Manifest.permission.BLUETOOTH,
                    Manifest.permission.BLUETOOTH_ADMIN
                )
            }

        val missing =
            requiredPermissions.filter {
                ContextCompat.checkSelfPermission(
                    this,
                    it
                ) != PackageManager.PERMISSION_GRANTED
            }

        if (missing.isNotEmpty()) {
            permissionLauncher.launch(
                missing.toTypedArray()
            )
        }
    }
}
