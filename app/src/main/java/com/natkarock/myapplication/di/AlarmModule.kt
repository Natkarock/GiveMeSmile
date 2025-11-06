package com.natkarock.myapplication.di

import android.content.Context
import com.natkarock.myapplication.frameworks.notification.NotificationHelper
import com.natkarock.myapplication.frameworks.notification.NotificationProvider
import com.natkarock.myapplication.frameworks.smileAlarm.ReminderScheduler
import com.natkarock.myapplication.frameworks.smileAlarm.SmileManager
import com.natkarock.myapplication.frameworks.smileAlarm.SmileWorkManagerImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AlarmModule {
    @Provides
    @Singleton
    fun notificationProvider(@ApplicationContext context: Context): NotificationProvider = NotificationHelper(context)

    @Provides
    @Singleton
    fun smileManager(@ApplicationContext context: Context, reminderScheduler: ReminderScheduler): SmileManager = SmileWorkManagerImpl(context, reminderScheduler)

    @Provides
    @Singleton
    fun reminderScheduler(@ApplicationContext context: Context): ReminderScheduler = ReminderScheduler(context)
}
