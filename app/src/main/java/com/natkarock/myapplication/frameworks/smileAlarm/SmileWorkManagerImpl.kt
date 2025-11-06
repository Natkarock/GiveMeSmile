package com.natkarock.myapplication.frameworks.smileAlarm

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import timber.log.Timber

class SmileWorkManagerImpl @Inject constructor(
    private val context: Context,
    private val reminderScheduler: ReminderScheduler
): SmileManager {

    override fun setAlarmPerDay(count: Int) {
        Timber.d("Scheduling reminders with count=$count")
        migrateCancelLegacyAlarms() // на всякий случай
        reminderScheduler.scheduleOrReschedule(count)
    }

    override fun cancelAlarms() {
        reminderScheduler.cancelAll()
    }

    override fun migrateCancelLegacyAlarms() {
        // удаление устаревших PendingIntent, если нужно
        Timber.d("Migrating: Cancelling legacy AlarmManager PendingIntents (if any)")
        // ничего не делаем, если сторонние ресиверы удалены
    }
}
