package com.natkarock.myapplication.reminder

import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.*
import timber.log.Timber
import java.util.concurrent.TimeUnit

class ReminderScheduler(
    private val context: Context,
    private val notificationHelper: NotificationHelper
) {
    fun scheduleDaily(count: Int) {
        cancelAll()
        // Интервал не менее 15 минут (WorkManager лимит)
        val intervalSeconds = com.natkarock.myapplication.utils.TimeUtils.dayIntervalByCount(count)
        val repeatInterval = if (intervalSeconds < 15 * 60) 15L else (intervalSeconds/60)
        val workRequest = PeriodicWorkRequestBuilder<SmileReminderWorker>(repeatInterval, TimeUnit.MINUTES)
            .setInitialDelay(initialDelay(count), TimeUnit.MILLISECONDS)
            .addTag(SMILE_REMINDER_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            SMILE_REMINDER_TAG, ExistingPeriodicWorkPolicy.REPLACE, workRequest)
        Timber.d("Scheduled daily smile reminder: every $repeatInterval min")
    }

    fun scheduleOnce(delayMillis: Long) {
        cancelAll()
        val workRequest = OneTimeWorkRequestBuilder<SmileReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .addTag(SMILE_REMINDER_TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            SMILE_REMINDER_TAG, ExistingWorkPolicy.REPLACE, workRequest)
        Timber.d("Scheduled one-shot smile reminder: $delayMillis ms")
    }

    fun cancelAll() {
        WorkManager.getInstance(context).cancelAllWorkByTag(SMILE_REMINDER_TAG)
        Timber.d("Smile reminder cancelled")
    }

    /**
     * Определяет delay до первого срабатывания, по логике TimeUtils.
     */
    private fun initialDelay(count: Int): Long {
        val now = System.currentTimeMillis()
        val start = com.natkarock.myapplication.utils.TimeUtils.getStartIntervalTime(count)
        return if (start > now) start - now else 0L
    }

    companion object {
        const val SMILE_REMINDER_TAG = "smile_reminder_periodic"
    }
}
