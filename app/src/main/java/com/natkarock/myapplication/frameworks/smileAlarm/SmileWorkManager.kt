package com.natkarock.myapplication.frameworks.smileAlarm

import android.content.Context
import androidx.work.*
import com.natkarock.myapplication.frameworks.notification.NotificationProvider
import com.natkarock.myapplication.utils.TimeUtils
import timber.log.Timber
import java.util.concurrent.TimeUnit

class SmileWorkManager(private val context: Context) : SmileManager {

    companion object {
        private const val PERIODIC_TAG = "SmilePeriodicWorker"
        private const val ONESHOT_TAG = "SmileOneShotWorker"
    }

    override fun setAlarmPerDay(count: Int) {
        cancelAlarms()
        val intervalSec = TimeUtils.dayIntervalByCount(count)
        val delayMs = TimeUtils.getStartIntervalTime(count) - System.currentTimeMillis()
        Timber.d("Scheduling periodic alarm. Interval: $intervalSec seconds, initial delay: $delayMs ms.")
        val workRequest = PeriodicWorkRequestBuilder<SmileWorker>(intervalSec, TimeUnit.SECONDS)
            .setInitialDelay(delayMs.coerceAtLeast(0), TimeUnit.MILLISECONDS)
            .addTag(PERIODIC_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(PERIODIC_TAG, ExistingPeriodicWorkPolicy.REPLACE, workRequest)
    }

    override fun setAlarmOnce(timeMillis: Long) {
        cancelAlarms()
        val delay = (timeMillis - System.currentTimeMillis()).coerceAtLeast(0)
        Timber.d("Scheduling one-shot alarm in $delay ms.")
        val workRequest = OneTimeWorkRequestBuilder<SmileWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .addTag(ONESHOT_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(ONESHOT_TAG, ExistingWorkPolicy.REPLACE, workRequest)
    }

    override fun cancelAlarms() {
        Timber.d("Cancelling all smile alarms")
        WorkManager.getInstance(context).cancelAllWorkByTag(PERIODIC_TAG)
        WorkManager.getInstance(context).cancelAllWorkByTag(ONESHOT_TAG)
    }
}

class SmileWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {
    override suspend fun doWork(): Result {
        return try {
            val notificationProvider = getNotificationProvider(applicationContext)
            Timber.d("SmileWorker: Showing notification...")
            notificationProvider.show()
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "SmileWorker: Notification failed")
            Result.retry()
        }
    }

    private fun getNotificationProvider(context: Context): NotificationProvider {
        val app = context.applicationContext
        return (app as? com.natkarock.myapplication.SmileApp)?.let {
            // Hilt-injected or singleton provider
            com.natkarock.myapplication.frameworks.notification.NotificationManagerImpl(context)
        } ?: com.natkarock.myapplication.frameworks.notification.NotificationManagerImpl(context)
    }
}
