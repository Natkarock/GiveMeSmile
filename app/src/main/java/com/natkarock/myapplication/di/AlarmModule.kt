package com.natkarock.myapplication.di

import android.content.Context
import com.natkarock.myapplication.frameworks.notification.NotificationProvider
import com.natkarock.myapplication.frameworks.notification.NotificationManagerImpl
import com.natkarock.myapplication.frameworks.smileAlarm.SmileManager
import com.natkarock.myapplication.frameworks.smileAlarm.SmileWorkManager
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
    fun notificationManager(@ApplicationContext context: Context): NotificationProvider = NotificationManagerImpl(context)

    @Provides
    @Singleton
    fun smileManager(@ApplicationContext context: Context): SmileManager = SmileWorkManager(context)
}
