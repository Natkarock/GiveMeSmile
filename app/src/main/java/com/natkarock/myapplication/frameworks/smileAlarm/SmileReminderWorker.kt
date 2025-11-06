package com.natkarock.myapplication.frameworks.smileAlarm

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.natkarock.myapplication.frameworks.notification.NotificationProvider
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import java.util.concurrent.TimeUnit

@HiltWorker
class SmileReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val notificationProvider: NotificationProvider
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Timber.d("SmileReminderWorker: doWork triggered")
        // Проверка прав на уведомления Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission =
                ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                Timber.w("No POST_NOTIFICATIONS permission; skipping reminder notification")
                return Result.success()
            }
        }
        // Показываем уведомление
        notificationProvider.show()
        Timber.d("Notification shown!")
        // Планируем следующий вызов (имитация period)
        val smileCount = inputData.getInt(KEY_SMILE_COUNT, 1).coerceAtLeast(1)
        val nextDelay = com.natkarock.myapplication.utils.TimeUtils.dayIntervalByCount(smileCount)
        val request = OneTimeWorkRequestBuilder<SmileReminderWorker>()
            .setInitialDelay(nextDelay, TimeUnit.SECONDS) // допускаем отклонение времени ~15 мин по системе
            .addTag(ReminderScheduler.WORK_TAG)
            .setInputData(workDataOf(KEY_SMILE_COUNT to smileCount))
            .build()
        WorkManager.getInstance(applicationContext).enqueueUniqueWork(
            ReminderScheduler.WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
        return Result.success()
    }

    companion object {
        const val KEY_SMILE_COUNT = "SmileReminderWorker.smile_count"
    }
}
