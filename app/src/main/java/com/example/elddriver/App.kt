package com.example.elddriver

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        createEldNotificationChannel()
    }

    private fun createEldNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "eld_channel",
                "ELD Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "ELD foreground service"
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        lateinit var instance: App
            private set
    }
}
