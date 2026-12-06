package com.github.guidohu.clockshift.autotrack

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.github.guidohu.clockshift.container
import java.util.concurrent.TimeUnit

/**
 * Keeps automatic tracking registered while the app stays closed. Android can drop the Wi-Fi callback,
 * the geofence or the next check's alarm (battery saving, location switched off, …) and nothing in the app
 * would notice until it is opened again. Every few hours this registers again and re-arms the next check;
 * a fresh Wi-Fi registration also reports the current network right away.
 */
class AutoTrackRefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        applicationContext.container.autoTracker.sync()
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "auto_track_refresh"
        private const val INTERVAL_HOURS = 4L

        /** Keeps a running schedule as it is, so frequent calls don't postpone it. */
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<AutoTrackRefreshWorker>(INTERVAL_HOURS, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
