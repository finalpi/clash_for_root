package com.finalpi.clashformagisk.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * Doze-resilient background scheduler that complements busybox crond on Android 12-16
 * where deep Doze can freeze native cron daemons.
 */
class AutoUpdateWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (!RootShell.hasRoot()) return Result.success()
        val repo = ModuleRepository(applicationContext)
        val settings = repo.fetchSettings().getOrNull() ?: return Result.retry()
        if (!settings.runCrontab) return Result.success()

        val res = RootShell.exec("${ModuleRepository.CLASH_TOOL} geosub")
        return if (res.isSuccess) Result.success() else Result.retry()
    }
}

object AutoUpdateScheduler {
    private const val WORK_NAME = "clash_for_magisk_auto_update"

    fun sync(context: Context, settings: ModuleSettings) {
        val wm = WorkManager.getInstance(context.applicationContext)
        if (settings.runCrontab) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<AutoUpdateWorker>(6, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            wm.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        } else {
            wm.cancelUniqueWork(WORK_NAME)
        }
    }
}
