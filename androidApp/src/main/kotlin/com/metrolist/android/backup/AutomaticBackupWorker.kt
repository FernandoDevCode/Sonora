package com.metrolist.android.backup

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkManager
import androidx.work.WorkerParameters

// Retire periodic jobs persisted by earlier installations without deleting private backups.
class AutomaticBackupWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        WorkManager.getInstance(applicationContext).cancelUniqueWork("automatic-backup")
        return Result.success()
    }
}
