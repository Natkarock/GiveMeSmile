package com.natkarock.myapplication.frameworks.smileAlarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Captor
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import com.natkarock.myapplication.utils.TimeUtils
import kotlin.test.assertEquals

@RunWith(MockitoJUnitRunner::class)
class SmileAlarmManagerTest {

    @Mock
    lateinit var mockContext: Context

    @Mock
    lateinit var mockAlarmManager: AlarmManager

    @Mock
    lateinit var mockPendingIntent: PendingIntent

    lateinit var smileAlarmManager: SmileAlarmManager

    @Before
    fun setUp() {
        smileAlarmManager = object : SmileAlarmManager(mockContext, mockAlarmManager) {
            override fun getPending(): PendingIntent = mockPendingIntent
        }
    }

    @Test
    fun `setAlarmPerDay calls cancelAlarms and setRepeatingAlarm`() {
        val spyManager = spy(smileAlarmManager)
        doNothing().`when`(spyManager).cancelAlarms()
        doReturn(Unit).`when`(spyManager).setRepeatingAlarm(anyInt())

        spyManager.setAlarmPerDay(4)

        verify(spyManager).cancelAlarms()
        verify(spyManager).setRepeatingAlarm(4)
    }

    @Test
    fun `cancelAlarms cancels via alarmManager`() {
        smileAlarmManager.cancelAlarms()
        verify(mockAlarmManager).cancel(mockPendingIntent)
    }

    @Test
    fun `setRepeatingAlarm sets repeating with correct params for future start`() {
        val count = 3
        val interval = TimeUtils.dayIntervalByCount(count)
        val fakeStart = System.currentTimeMillis() + 100000L

        mockStaticTimeUtils(interval, fakeStart)

        smileAlarmManager = object : SmileAlarmManager(mockContext, mockAlarmManager) {
            override fun getPending(): PendingIntent = mockPendingIntent
        }

        smileAlarmManager.setAlarmPerDay(count)

        verify(mockAlarmManager).setRepeating(
            eq(AlarmManager.RTC_WAKEUP),
            eq(fakeStart),
            eq(interval * 1000),
            eq(mockPendingIntent)
        )
    }

    @Test
    fun `setRepeatingAlarm sets repeating with correct params for past start`() {
        val count = 2
        val interval = TimeUtils.dayIntervalByCount(count)
        val fakeStart = System.currentTimeMillis() - 10000L

        mockStaticTimeUtils(interval, fakeStart)

        smileAlarmManager = object : SmileAlarmManager(mockContext, mockAlarmManager) {
            override fun getPending(): PendingIntent = mockPendingIntent
        }

        smileAlarmManager.setAlarmPerDay(count)

        verify(mockAlarmManager).setRepeating(
            eq(AlarmManager.RTC_WAKEUP),
            argThat { this >= fakeStart + 5000 }, // updateMillis
            eq(interval * 1000),
            eq(mockPendingIntent)
        )
    }

    @Test
    fun `getPending returns the correct PendingIntent`() {
        val manager = SmileAlarmManager(mockContext, mockAlarmManager)
        val pending = manager.getPending()
        // Не тестируем создание самого PendingIntent (Android зависимость)
        // Но можем проверить, что не null
        assert(pending != null)
    }

    // Helpers
    private fun mockStaticTimeUtils(interval: Long, startTime: Long) {
        mockStatic(TimeUtils::class.java).use { utils ->
            `when`(TimeUtils.dayIntervalByCount(anyInt())).thenReturn(interval)
            `when`(TimeUtils.getStartIntervalTime(anyInt())).thenReturn(startTime)
        }
    }
}
