package com.natkarock.myapplication.frameworks.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import timber.log.Timber

class ReminderScheduler @Inject constructor(@ApplicationContext private val context: Context) {

    fun scheduleReminder(delayMinutes: Long, repeat: Boolean) {
        val workManager = WorkManager.getInstance(context)
        val workName = "smile_reminder"
        if (repeat) {
            val periodic = PeriodicWorkRequestBuilder<SmileReminderWorker>(delayMinutes, TimeUnit.MINUTES)
                .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                .addTag(workName)
                .build()
            Timber.i("Scheduling periodic reminder: $delayMinutes min interval")
            workManager.enqueueUniquePeriodicWork(workName, ExistingWorkPolicy.REPLACE, periodic)
        } else {
            val oneOff = OneTimeWorkRequestBuilder<SmileReminderWorker>()
                .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                .addTag(workName)
                .build()
            Timber.i("Scheduling one-off reminder after $delayMinutes min")
            workManager.enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, oneOff)
        }
    }

    fun cancel() {
        Timber.i("Cancel all smile reminders")
        WorkManager.getInstance(context).cancelAllWorkByTag("smile_reminder")
    }
}
