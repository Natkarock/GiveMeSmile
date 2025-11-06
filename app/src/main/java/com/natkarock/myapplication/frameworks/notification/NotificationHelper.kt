package com.natkarock.myapplication.frameworks.notification

import android.app.Notification
import android.app.NotificationChannel
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.natkarock.myapplication.BuildConfig
import com.natkarock.myapplication.R
import com.natkarock.myapplication.views.MainActivity
import timber.log.Timber

class NotificationHelper(private val context: Context) : NotificationProvider {
    init {
        createNotificationChannel()
    }

    override fun show() {
        Timber.d("Show notification request")
        val notification = createNotification()
        with(NotificationManagerCompat.from(context)) {
            notify(123, notification)
        }
    }

    private fun createNotification(): Notification {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = android.app.PendingIntent.getActivity(context, 0, intent, getMutableFlag())
        val title = context.getString(R.string.notification_title)
        val text = context.getString(R.string.notification_text)
        return NotificationCompat.Builder(context, BuildConfig.APPLICATION_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setAutoCancel(true)
            .setChannelId(BuildConfig.APPLICATION_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun getMutableFlag(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_MUTABLE
        } else {
            android.app.PendingIntent.FLAG_UPDATE_CURRENT
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = context.getString(R.string.app_name)
            val descriptionText = context.getString(R.string.app_name)
            val importance = android.app.NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(BuildConfig.APPLICATION_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
