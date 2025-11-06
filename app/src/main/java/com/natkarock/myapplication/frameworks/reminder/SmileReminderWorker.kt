package com.natkarock.myapplication.frameworks.reminder

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.natkarock.myapplication.frameworks.notification.NotificationProvider
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

@HiltWorker
class SmileReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val notificationProvider: NotificationProvider,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        Timber.i("SmileReminderWorker triggered!")
        try {
            notificationProvider.show()
        } catch (e: Exception) {
            Timber.e(e, "Notification error")
            return Result.retry()
        }
        return Result.success()
    }
}
