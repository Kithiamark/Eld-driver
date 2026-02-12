package com.example.elddriver.ui.bluetooth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluetoothConnectionScreen(
    devices: List<BluetoothDeviceUi>,
    bluetoothAvailable: Boolean,
    onConnect: (BluetoothDeviceUi) -> Unit,
    onDisconnect: () -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Bluetooth Devices") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = bluetoothAvailable
                    ) {
                        Text("Refresh")
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (!bluetoothAvailable) {
                item {
                    Text(
                        "Bluetooth is disabled. Please enable Bluetooth.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                return@LazyColumn
            }

            if (devices.isEmpty()) {
                item {
                    Text("No paired Bluetooth devices found.")
                }
            }

            items(devices) { device ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(device.name)
                        Text(
                            device.address,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(Modifier.height(8.dp))

                        if (device.connected) {
                            Button(
                                onClick = onDisconnect,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor =
                                        MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("Disconnect")
                            }
                        } else {
                            Button(onClick = { onConnect(device) }) {
                                Text("Connect")
                            }
                        }
                    }
                }
            }
        }
    }
}
