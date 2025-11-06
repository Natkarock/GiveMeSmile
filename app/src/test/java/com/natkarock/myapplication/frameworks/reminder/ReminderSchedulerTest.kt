package com.natkarock.myapplication.frameworks.reminder

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ReminderSchedulerTest {
    private lateinit var context: Context
    private lateinit var scheduler: ReminderScheduler

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        scheduler = ReminderScheduler(context)
    }

    @Test
    fun testScheduleAndCancel() {
        scheduler.scheduleReminder(15, repeat = false)
        scheduler.cancel()
        assertTrue(true) // Just check no exceptions
    }
}
