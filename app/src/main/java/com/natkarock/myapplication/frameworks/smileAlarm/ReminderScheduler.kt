package com.natkarock.myapplication.frameworks.smileAlarm

import android.content.Context
import androidx.work.*
import com.natkarock.myapplication.frameworks.DataManager
import timber.log.Timber
import java.util.concurrent.TimeUnit

class ReminderScheduler(private val context: Context) {
    private val workManager = WorkManager.getInstance(context)

    fun scheduleOrReschedule(smileCount: Int) {
        cancelAll()
        val triggerMillis = computeInitialDelayMillis(smileCount)
        val interval = computeIntervalSeconds(smileCount)
        Timber.d("Scheduling SmileWorker: delay=$triggerMillis ms, interval=$interval sec")
        val workRequest = OneTimeWorkRequestBuilder<SmileReminderWorker>()
            .setInitialDelay(triggerMillis, TimeUnit.MILLISECONDS)
            .addTag(WORK_TAG)
            .setInputData(
                workDataOf(
                    SmileReminderWorker.KEY_SMILE_COUNT to smileCount
                )
            )
            .build()
        workManager.enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, workRequest)
    }

    fun scheduleNextReminderFromPreferences() {
        val dataManager = DataManager(context.getSharedPreferences(context.packageName, 0))
        val smileCount = dataManager.smileCount
        if (smileCount > 0) {
            scheduleOrReschedule(smileCount)
        }
    }

    fun cancelAll() {
        workManager.cancelUniqueWork(WORK_NAME)
    }

    private fun computeIntervalSeconds(count: Int): Long {
        return com.natkarock.myapplication.utils.TimeUtils.dayIntervalByCount(count)
    }

    private fun computeInitialDelayMillis(count: Int): Long {
        val now = System.currentTimeMillis()
        val first = com.natkarock.myapplication.utils.TimeUtils.getStartIntervalTime(count)
        val delay = (first - now).coerceAtLeast(0L)
        return delay
    }

    companion object {
        const val WORK_NAME = "smile_reminder_repeat"
        const val WORK_TAG = "smile_reminder_tag"
    }
}
