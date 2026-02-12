package com.example.elddriver.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.eld.InspectionModeManager
import com.example.elddriver.security.SecurePrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (InspectionModeManager.isInspectionActive()) {
            Log.d("SYNC", "Inspection active — sync paused")
            return Result.retry()
        }

        val token = SecurePrefs.getToken(applicationContext)
        // Removed the null check return

        val dao = EldDatabase.get(applicationContext).eldLogDao()
        val unsynced = dao.getUnsynced()

        if (unsynced.isEmpty()) {
            return Result.success()
        }

        return try {
            withContext(Dispatchers.IO) {
                SyncService.uploadLogs(
                    token = token,
                    deviceId = DeviceIdProvider.get(applicationContext),
                    logs = unsynced
                )
            }
            dao.markSynced(unsynced.map { it.clientEventId })
            Result.success()
        } catch (e: Exception) {
            Log.e("SYNC", "Sync failed", e)
            Result.retry()
        }
    }
}
