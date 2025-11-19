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
import org.mockito.Mockito
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import java.lang.reflect.Field
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@RunWith(MockitoJUnitRunner::class)
class SmileAlarmManagerTest {

    @Mock
    lateinit var mockContext: Context

    @Mock
    lateinit var mockAlarmManager: AlarmManager

    @Mock
    lateinit var mockPendingIntent: PendingIntent

    lateinit var alarmManager: SmileAlarmManager

    @Before
    fun setUp() {
        alarmManager = Mockito.spy(SmileAlarmManager(mockContext, mockAlarmManager))
        // Перехватываем getPending() чтобы возвращать мок
        doReturn(mockPendingIntent).`when`(alarmManager).getPending()
    }

    @Test
    fun `setAlarmPerDay cancels existing alarms and sets a new repeating alarm`() {
        val count = 3
        // Мокаем статические методы TimeUtils
        mockTimeUtils(count, interval = 60L, startTimeInMillis = System.currentTimeMillis() + 60000)

        alarmManager.setAlarmPerDay(count)

        verify(alarmManager).cancelAlarms()
        verify(alarmManager).setRepeatingAlarm(count)
        // setRepeating вызывается c корректными данными
        verify(mockAlarmManager).setRepeating(eq(AlarmManager.RTC_WAKEUP), anyLong(), eq(60L * 1000), eq(mockPendingIntent))
    }

    @Test
    fun `cancelAlarms calls alarmManager cancel`() {
        alarmManager.cancelAlarms()
        verify(mockAlarmManager).cancel(eq(mockPendingIntent))
    }

    @Test
    fun `setRepeatingAlarm uses current time if start time passed`() {
        val count = 2
        val now = System.currentTimeMillis()
        val pastStart = now - 100000
        mockTimeUtils(count, interval = 200L, startTimeInMillis = pastStart)

        alarmManager.setAlarmPerDay(count)
        // Проверяем что setRepeating выставлен близко к текущему времени (now+5000) и правильным интервалом
        verify(mockAlarmManager).setRepeating(eq(AlarmManager.RTC_WAKEUP), gt(now), eq(200L * 1000), eq(mockPendingIntent))
    }

    @Test
    fun `getPending returns correct PendingIntent`() {
        // Протестируем оригинальный метод через реальный экземпляр
        val realManager = SmileAlarmManager(mockContext, mockAlarmManager)
        val spyManager = Mockito.spy(realManager)
        val captor = ArgumentCaptor.forClass(Intent::class.java)
        val actionString = "com.natkarock.myapplication.ActionSetter"
        
        // Мокаем PendingIntent.getBroadcast
        mockStaticPendingIntent()
        val intent = Intent(mockContext, SmileReceiver::class.java)
        intent.action = actionString
        val pi = realManager.javaClass.getDeclaredMethod("getPending").apply { isAccessible = true }.invoke(realManager) as PendingIntent
        // Ожидаем что getBroadcast был вызван с нужным action
        verifyStatic(PendingIntent::class.java)
        PendingIntent.getBroadcast(eq(mockContext), eq(123), argThat { this.action == actionString }, eq(0))
    }

    // Вспомогательные методы для статик-мокинга TimeUtils и PendingIntent

    private fun mockTimeUtils(count: Int, interval: Long, startTimeInMillis: Long) {
        mockStatic(com.natkarock.myapplication.utils.TimeUtils::class.java).use { mockedStatic ->
            mockedStatic.`when`<Long> { com.natkarock.myapplication.utils.TimeUtils.dayIntervalByCount(count) }.thenReturn(interval)
            mockedStatic.`when`<Long> { com.natkarock.myapplication.utils.TimeUtils.getStartIntervalTime(count) }.thenReturn(startTimeInMillis)
        }
    }

    private fun mockStaticPendingIntent() {
        mockStatic(PendingIntent::class.java)
    }

    // Matchers for `anyLong` and `gt`
    companion object {
        fun <T> eq(value: T): T = org.mockito.Mockito.eq(value)
        fun <T> argThat(predicate: (T) -> Boolean): T = org.mockito.ArgumentMatchers.argThat(predicate)
        fun <T> any(): T = org.mockito.ArgumentMatchers.any()
        fun anyLong(): Long = org.mockito.ArgumentMatchers.anyLong()
        fun gt(value: Long): Long = org.mockito.ArgumentMatchers.gt(value)
        fun verifyStatic(clazz: Class<*>) {
            org.mockito.Mockito.verify(clazz, org.mockito.Mockito.times(1))
        }
        fun mockStatic(clazz: Class<*>) = org.mockito.Mockito.mockStatic(clazz)
    }
}
