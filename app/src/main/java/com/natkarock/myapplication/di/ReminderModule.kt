package com.natkarock.myapplication.di

import android.content.Context
import com.natkarock.myapplication.frameworks.reminder.ReminderScheduler
import com.natkarock.myapplication.frameworks.reminder.NotificationHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ReminderModule {
    @Provides
    @Singleton
    fun provideReminderScheduler(@ApplicationContext context: Context) = ReminderScheduler(context)

    @Provides
    @Singleton
    fun provideNotificationHelper(@ApplicationContext context: Context) = NotificationHelper(context)
}
