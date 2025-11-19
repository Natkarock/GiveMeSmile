package com.natkarock.myapplication.frameworks.smileAlarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.natkarock.myapplication.utils.TimeUtils
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Captor
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.mockito.kotlin.any

@RunWith(MockitoJUnitRunner::class)
class SmileAlarmManagerTest {
    @Mock
    lateinit var context: Context

    @Mock
    lateinit var alarmManager: AlarmManager

    @Mock
    lateinit var pendingIntent: PendingIntent

    @Captor
    lateinit var intentCaptor: ArgumentCaptor<Intent>

    private lateinit var smileAlarmManager: SmileAlarmManager

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        smileAlarmManager = spy(SmileAlarmManager(context, alarmManager))
        // Мокаем private метод getPending через spy
        doReturn(pendingIntent).`when`(smileAlarmManager).getPending()
    }

    @Test
    fun `setAlarmPerDay cancels previous alarms and sets new repeating alarm`() {
        val count = 3
        val fakeInterval = 2600L
        val fakeStartTime = System.currentTimeMillis() + 10000L

        mockStaticTimeUtils(fakeInterval, fakeStartTime)
        
        smileAlarmManager.setAlarmPerDay(count)

        verify(alarmManager).cancel(pendingIntent)
        // Проверяем, что setRepeating был вызван с ожидаемыми параметрами
        verify(alarmManager).setRepeating(
            eq(AlarmManager.RTC_WAKEUP),
            eq(fakeStartTime),
            eq(fakeInterval * 1000),
            eq(pendingIntent)
        )
    }

    @Test
    fun `cancelAlarms cancels pending alarm`() {
        smileAlarmManager.cancelAlarms()
        verify(alarmManager).cancel(pendingIntent)
    }

    @Test
    fun `getPending returns expected PendingIntent`() {
        // Тестируем реальный getPending, поэтому нужен настоящий объёкт SmileAlarmManager
        val realManager = SmileAlarmManager(context, alarmManager)
        val capturedIntent = ArgumentCaptor.forClass(Intent::class.java)
        // Мокаем PendingIntent.getBroadcast
        mockStaticPendingIntent()
        
        val res = realManager.javaClass.getDeclaredMethod("getPending").apply { isAccessible = true }
            .invoke(realManager) as PendingIntent
        // Проверяем, что возвращается то, что ожидаем
        assert(res === pendingIntent)
    }

    // Хелперы для мокинга статических методов
    private fun mockStaticTimeUtils(interval: Long, startTime: Long) {
        mockStatic(TimeUtils::class.java).use { mockedTimeUtils ->
            whenever(TimeUtils.dayIntervalByCount(any())).thenReturn(interval)
            whenever(TimeUtils.getStartIntervalTime(any())).thenReturn(startTime)
        }
    }

    private fun mockStaticPendingIntent() {
        mockStatic(PendingIntent::class.java).use { mockedPI ->
            whenever(
                PendingIntent.getBroadcast(
                    any(Context::class.java),
                    eq(123),
                    any(Intent::class.java),
                    eq(0)
                )
            ).thenReturn(pendingIntent)
        }
    }
}
