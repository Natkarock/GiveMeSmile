package com.natkarock.myapplication.reminder

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito
import timber.log.Timber

class ReminderWorkerTest {
    @Test
    fun testSmileReminderWorkerShowsNotification() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val params = Mockito.mock(WorkerParameters::class.java)
        var called = false
        val notificationHelper = object : NotificationHelper(context) {
            override fun showSmileReminderNotification() { called = true }
        }
        val worker = SmileReminderWorker(context, params, notificationHelper)
        runBlocking {
            val result = worker.doWork()
            assertEquals(ListenableWorker.Result.success(), result)
            assert(called)
        }
    }
}
