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
        private const val MIGRATION_KEY = "smile_alarm_migrated"
    }

    private val sharedPrefs get() = context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE)

    init {
        migrateFromAlarmManagerIfNeeded()
    }

    override fun setAlarmPerDay(count: Int) {
        cancelAlarms()
        val intervalSec = TimeUtils.dayIntervalByCount(count)
        val delayMs = TimeUtils.getStartIntervalTime(count) - System.currentTimeMillis()
        Timber.d("Scheduling periodic alarm. Interval = $intervalSec seconds, initial delay = $delayMs ms.")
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

    private fun migrateFromAlarmManagerIfNeeded() {
        // Переносим настройки в WorkManager при первом запуске после обновления
        if (!sharedPrefs.getBoolean(MIGRATION_KEY, false)) {
            Timber.i("Migrating legacy alarms to WorkManager...")
            // Очищаем старые pending intent/настройки если необходимо
            // (тут можно выполнить специфическую логику удаления, если требуется)
            cancelAlarms() // на всякий случай отменяем всё через WorkManager
            sharedPrefs.edit().putBoolean(MIGRATION_KEY, true).apply()
        }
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
        return com.natkarock.myapplication.frameworks.notification.NotificationManagerImpl(context)
    }
}
