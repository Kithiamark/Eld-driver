package com.example.elddriver.eld

import android.Manifest
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.elddriver.R
import com.example.elddriver.bluetooth.BluetoothObdService
import com.example.elddriver.bluetooth.ObdDataParser
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.db.EldLogEntity
import com.example.elddriver.sync.SyncWorker
import com.google.android.gms.location.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

class GpsForegroundService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var prefs: SharedPreferences
    private lateinit var stateManager: DrivingStateManager

    private val ioScope = CoroutineScope(Dispatchers.IO)
    private val locationFilter = LocationFilter()

    private val bluetoothAdapter: BluetoothAdapter? =
        BluetoothAdapter.getDefaultAdapter()
    private val bluetoothService = BluetoothObdService()

    private var lastBluetoothSpeedKmh: Float? = null
    private var lastEngineOn: Boolean? = null

    private var lastLoggedEngineOn: Boolean? = null
    private var lastLoggedState: DrivingState? = null
    private var lastLocationLogTs: Long = 0L

    override fun onCreate() {
        super.onCreate()

        prefs = getSharedPreferences("eld_state", MODE_PRIVATE)
        stateManager = DrivingStateManager(prefs)
        EldServiceBridge.drivingStateManager = stateManager

        startForeground(1, notification())

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        startLocationUpdates()
        tryBluetoothConnection()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    /* ---------- PERMISSIONS ---------- */

    private fun hasLocationPermission(): Boolean =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED &&
                checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    private fun hasBluetoothPermission(): Boolean =
        checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED

    /* ---------- LOCATION ---------- */

    private fun startLocationUpdates() {
        if (!hasLocationPermission()) {
            Log.e("ELD", "Location permission missing — stopping service")
            stopSelf()
            return
        }

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5_000L
        ).build()

        fusedLocationClient.requestLocationUpdates(
            request,
            locationCallback,
            mainLooper
        )
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {

            for (location in result.locations) {

                if (!locationFilter.shouldLog(location)) continue

                val timestamp = System.currentTimeMillis()
                val gpsSpeedKmh = location.speed * 3.6f
                val finalSpeedKmh = lastBluetoothSpeedKmh ?: gpsSpeedKmh
                val engineOn = lastEngineOn ?: (finalSpeedKmh > 1f)

                /* ---------- ENGINE EVENT ---------- */
                if (engineOn != lastLoggedEngineOn) {
                    lastLoggedEngineOn = engineOn

                    persistLog(
                        state = stateManager.getCurrentState(),
                        eventType = EldEventType.ENGINE,
                        eventSource = EldEventSource.OBD,
                        speedKmh = finalSpeedKmh,
                        location = location,
                        timestamp = timestamp
                    )
                }

                /* ---------- DRIVING STATE ---------- */
                stateManager.onSpeedUpdate(
                    speedKmh = finalSpeedKmh,
                    timestamp = timestamp
                ) { newState ->
                    if (newState != lastLoggedState) {
                        lastLoggedState = newState

                        persistLog(
                            state = newState,
                            eventType = EldEventType.DUTY_STATUS,
                            eventSource = EldEventSource.GPS,
                            speedKmh = finalSpeedKmh,
                            location = location,
                            timestamp = timestamp
                        )
                    }
                }

                /* ---------- LOCATION EVENT (1 min) ---------- */
                if (timestamp - lastLocationLogTs >= 60_000) {
                    lastLocationLogTs = timestamp

                    persistLog(
                        state = stateManager.getCurrentState(),
                        eventType = EldEventType.LOCATION,
                        eventSource = EldEventSource.GPS,
                        speedKmh = finalSpeedKmh,
                        location = location,
                        timestamp = timestamp
                    )
                }
            }
        }
    }

    /* ---------- BLUETOOTH ---------- */

    private fun tryBluetoothConnection() {
        if (!hasBluetoothPermission()) {
            Log.w("ELD", "Bluetooth permission missing")
            return
        }

        val adapter = bluetoothAdapter ?: return
        if (!adapter.isEnabled) {
            Log.w("ELD", "Bluetooth disabled")
            return
        }

        val btPrefs = getSharedPreferences(
            EldBluetoothPrefs.PREFS_NAME,
            MODE_PRIVATE
        )

        val address =
            btPrefs.getString(EldBluetoothPrefs.KEY_OBD_ADDRESS, null)

        if (address == null) {
            Log.w("ELD", "No OBD device selected")
            return
        }

        val device = try {
            adapter.getRemoteDevice(address)
        } catch (e: IllegalArgumentException) {
            Log.e("ELD", "Invalid Bluetooth address", e)
            return
        }

        bluetoothService.connect(
            device = device,
            onConnected = {
                Log.d("ELD", "Connected to OBD device $address")
                startBluetoothReading()
            },
            onError = {
                Log.e("ELD", "Bluetooth OBD error", it)
            }
        )
    }

    private fun startBluetoothReading() {
        ioScope.launch {
            while (true) {
                val raw = bluetoothService.readLine() ?: continue
                val snapshot = ObdDataParser.parse(raw)

                snapshot.speedKmh?.let { lastBluetoothSpeedKmh = it }
                snapshot.engineOn?.let { lastEngineOn = it }
            }
        }
    }

    /* ---------- DATABASE ---------- */

    private fun persistLog(
        state: DrivingState,
        eventType: EldEventType,
        eventSource: EldEventSource,
        speedKmh: Float,
        location: android.location.Location,
        timestamp: Long
    ) {
        ioScope.launch {
            EldDatabase.get(applicationContext)
                .eldLogDao()
                .insert(
                    EldLogEntity(
                        timestamp = timestamp,
                        latitude = location.latitude,
                        longitude = location.longitude,
                        speedKmh = speedKmh.toDouble(),
                        state = state,
                        eventType = eventType,
                        eventSource = eventSource,
                        clientEventId = UUID.randomUUID().toString(),
                        synced = false
                    )
                )

            WorkManager.getInstance(applicationContext)
                .enqueueUniqueWork(
                    "eld_sync",
                    ExistingWorkPolicy.KEEP,
                    OneTimeWorkRequestBuilder<SyncWorker>().build()
                )
        }
    }

    /* ---------- NOTIFICATION ---------- */

    private fun notification() =
        NotificationCompat.Builder(this, "eld_channel")
            .setContentTitle("ELD Active")
            .setContentText("Tracking driving activity")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
}
