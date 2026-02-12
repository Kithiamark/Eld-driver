package com.example.elddriver.sync

import android.content.Context
import androidx.work.*

object EldSyncManager {

    fun enqueue(context: Context, force: Boolean = false) {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request =
            OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    java.util.concurrent.TimeUnit.SECONDS
                )
                .build()

        val policy =
            if (force) ExistingWorkPolicy.REPLACE
            else ExistingWorkPolicy.KEEP

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "eld_sync",
                policy,
                request
            )
    }
}
