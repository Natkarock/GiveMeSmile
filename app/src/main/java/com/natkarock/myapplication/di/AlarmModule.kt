package com.natkarock.myapplication.di

import android.content.Context
import com.natkarock.myapplication.reminder.NotificationHelper
import com.natkarock.myapplication.reminder.ReminderScheduler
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
    fun provideNotificationHelper(
        @ApplicationContext context: Context
    ): NotificationHelper = NotificationHelper(context)

    @Provides
    @Singleton
    fun provideReminderScheduler(
        @ApplicationContext context: Context,
        notificationHelper: NotificationHelper
    ): ReminderScheduler = ReminderScheduler(context, notificationHelper)
} 