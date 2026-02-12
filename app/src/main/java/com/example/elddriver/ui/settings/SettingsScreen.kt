package com.example.elddriver.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.elddriver.eld.InspectionModeManager
import com.example.elddriver.session.SessionManager
import com.example.elddriver.security.SecurePrefs
import com.example.elddriver.ui.bluetooth.BluetoothActivity
import com.example.elddriver.ui.bluetooth.BluetoothViewModel
import com.example.elddriver.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    context: Context,
    onBack: () -> Unit,
    onForceSync: () -> Unit,
    onDotExport: () -> Unit
) {
    val inspectionActive by InspectionModeManager.inspectionActive.collectAsState()

    val powerManager =
        context.getSystemService(Context.POWER_SERVICE) as PowerManager

    val ignoringBatteryOptimizations =
        powerManager.isIgnoringBatteryOptimizations(context.packageName)

    Scaffold(
        containerColor = OffWhite,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Settings",
                        color = BrownDark,
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back", color = BrownDark)
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            /* ---------- INSPECTION LOCK ---------- */

            if (inspectionActive) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3CD)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Inspection mode active — settings are locked",
                        modifier = Modifier.padding(14.dp),
                        color = Color(0xFF856404),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            SectionHeader("System Health")

            SettingsCard {
                Text("Battery Optimization", style = MaterialTheme.typography.titleSmall)
                Text(
                    if (ignoringBatteryOptimizations)
                        "Background execution enabled. GPS and sync will run reliably."
                    else
                        "Battery optimization may restrict GPS and background sync.",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    },
                    enabled = !inspectionActive && !ignoringBatteryOptimizations,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        if (ignoringBatteryOptimizations) "Enabled"
                        else "Allow Background Execution"
                    )
                }
            }

            SectionHeader("Hardware")

            SettingsCard {
                Text(
                    "Bluetooth OBD",
                    style = MaterialTheme.typography.titleSmall
                )

                val prefs =
                    context.getSharedPreferences("eld_bluetooth", Context.MODE_PRIVATE)

                val vm = remember {
                    BluetoothViewModel(prefs)
                }

                val devices by vm.devices.collectAsState()
                val connectedDevice =
                    devices.firstOrNull { it.connected }

                Spacer(Modifier.height(4.dp))

                /* ---------- STATUS ROW ---------- */

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Status",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        if (connectedDevice != null) "Connected"
                        else "Not connected",
                        color =
                            if (connectedDevice != null)
                                Color(0xFF2E7D32)
                            else
                                Color(0xFFB71C1C),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                /* ---------- DEVICE INFO ---------- */

                if (connectedDevice != null) {
                    Spacer(Modifier.height(6.dp))

                    Text(
                        "Device",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        connectedDevice.name,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        connectedDevice.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = {
                        context.startActivity(
                            Intent(context, BluetoothActivity::class.java)
                        )
                    },
                    enabled = !inspectionActive,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        if (connectedDevice != null)
                            "Manage Device"
                        else
                            "Connect Device"
                    )
                }
            }

            SectionHeader("Data")

            SettingsCard {
                Text("Manual Sync", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Force synchronization with the server.",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = onForceSync,
                    enabled = !inspectionActive,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Sync Now")
                }
            }

            SettingsCard {
                Text("DOT Export", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Export logs for roadside inspection.",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = onDotExport,
                    enabled = !inspectionActive,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Open DOT Export")
                }
            }

            SectionHeader(
                title = "Danger Zone",
                color = MaterialTheme.colorScheme.error
            )

            SettingsCard(
                containerColor = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    "Clear Local Data",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )

                Text(
                    "Clears local cache and session data. Server records are not deleted.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        SessionManager.clear(context)
                        SecurePrefs.clear(context)
                    },
                    enabled = !inspectionActive,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Clear Cache", color = MaterialTheme.colorScheme.onError)
                }
            }
        }
    }
}

/* ---------- HELPERS ---------- */

@Composable
private fun SectionHeader(
    title: String,
    color: Color = BrownDark
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = color
    )
}

@Composable
private fun SettingsCard(
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content
        )
    }
}

