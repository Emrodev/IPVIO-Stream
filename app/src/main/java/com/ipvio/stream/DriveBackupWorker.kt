package com.ipvio.stream

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class DriveBackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val ctx = applicationContext
        if (!DriveSync.automaticEnabled(ctx)) return@withContext Result.success()
        AppDns.init(ctx)
        val passphrase = if (DriveSync.includePlaylists(ctx)) DriveSync.passphrase(ctx) else null
        val backup = Backup.exportSync(ctx, passphrase) ?: return@withContext Result.failure()
        val result = DriveSync.uploadAutomatic(ctx, backup)
        val error = result.exceptionOrNull()
        when {
            error == null -> Result.success()
            error is DriveSync.DriveException &&
                (error.reason == DriveSync.Reason.NETWORK || error.code == 429 || error.code in 500..599) -> Result.retry()
            else -> Result.failure()
        }
    }

    companion object {
        private const val NAME = "nexotv_drive_backup"

        fun schedule(ctx: Context) {
            val manager = WorkManager.getInstance(ctx.applicationContext)
            if (DriveSync.automaticEnabled(ctx)) {
                val request = PeriodicWorkRequestBuilder<DriveBackupWorker>(48, TimeUnit.HOURS)
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .build()
                manager.enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
            } else manager.cancelUniqueWork(NAME)
        }
    }
}
