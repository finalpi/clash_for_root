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
 * Unified, Doze-resilient background scheduler that runs through the SAME
 * `ProfileRepository` + `YamlOverrideEngine` pipeline as the UI — keeping
 * subscription traffic quotas, expiry dates, and user YAML overrides intact on every update.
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

        val status = repo.fetchStatus().getOrNull()
        val mihomoRunning = status?.running == true

        val profileRepo = ProfileRepository(applicationContext)
        val overrideRepo = OverrideRepository(applicationContext)
        val store = profileRepo.loadProfiles(settings.subscriptionUrls).getOrNull()
        val active = store?.profiles?.find { it.id == store.activeProfileId }

        var subOk = true
        if (active != null && !active.isLocal && active.url.isNotBlank()) {
            val dl = profileRepo.downloadAndValidateProfile(active, preserveUserName = true)
            if (dl.isSuccess) {
                val fresh = dl.getOrThrow()
                val overrideData = overrideRepo.load().getOrDefault(OverrideStoreData())
                val act = profileRepo.activateProfile(fresh, mihomoRunning, overrideData)
                if (act.isSuccess) {
                    val updatedList = store.profiles.map { if (it.id == fresh.id) fresh else it }
                    profileRepo.saveManifest(updatedList, store.activeProfileId)
                } else {
                    subOk = false
                }
            } else {
                subOk = false
            }
            // Also refresh GeoX rules cleanly
            RootShell.execIsolated("${ModuleRepository.CLASH_TOOL} geox")
        } else {
            val res = RootShell.execIsolated("${ModuleRepository.CLASH_TOOL} geosub")
            subOk = res.isSuccess
        }

        return if (subOk) Result.success() else Result.retry()
    }
}

object AutoUpdateScheduler {
    private const val WORK_NAME = "clash_for_magisk_auto_update"
    private const val PREF_FILE = "clash_auto_update_meta"
    private const val KEY_SIG = "schedule_signature"

    fun sync(context: Context, settings: ModuleSettings) {
        val wm = WorkManager.getInstance(context.applicationContext)
        val prefs = context.applicationContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
        if (settings.runCrontab) {
            val interval = settings.autoUpdateIntervalHours.coerceIn(6, 24).toLong()
            val netType = if (settings.autoUpdateWifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
            val sig = "$interval:$netType"
            val changed = prefs.getString(KEY_SIG, "") != sig

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(netType)
                .build()
            val request = PeriodicWorkRequestBuilder<AutoUpdateWorker>(interval, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            wm.enqueueUniquePeriodicWork(
                WORK_NAME,
                if (changed) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
                request
            )
            if (changed) prefs.edit().putString(KEY_SIG, sig).apply()
        } else {
            wm.cancelUniqueWork(WORK_NAME)
            prefs.edit().remove(KEY_SIG).apply()
        }
    }
}
