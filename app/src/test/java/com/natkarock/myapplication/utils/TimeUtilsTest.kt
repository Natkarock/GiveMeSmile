package com.natkarock.myapplication.utils

import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.Mockito.mockStatic
import org.mockito.junit.MockitoJUnitRunner
import java.util.*
import java.util.concurrent.TimeUnit

@RunWith(MockitoJUnitRunner::class)
class TimeUtilsTest {

    private fun calendarAt(hour: Int, minute: Int = 0, second: Int = 0): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }
    }

    @Test
    fun testDayIntervalByCount() {
        // Для count=1 вернет весь доступный период
        val periodSec = TimeUnit.HOURS.toSeconds((TimeUtils.END_HOUR - TimeUtils.START_HOUR).toLong())
        assertEquals(periodSec, TimeUtils.dayIntervalByCount(1))
        // Для count=2 вернет половину
        assertEquals(periodSec / 2, TimeUtils.dayIntervalByCount(2))
        // Для count=3 вернет треть
        assertEquals(periodSec / 3, TimeUtils.dayIntervalByCount(3))
    }

    @Test
    fun testGetStartIntervalTime_beforeStartHour() {
        // Время 08:00
        val fixed = calendarAt(8, 0, 0)
        mockCalendarNow(fixed) {
            val count = 3
            val millis = TimeUtils.getStartIntervalTime(count)
            // Ожидаем, что выдается ближайший интервал = 9:00:00
            val expected = fixed.clone() as Calendar
            expected.set(Calendar.HOUR_OF_DAY, TimeUtils.START_HOUR)
            expected.set(Calendar.MINUTE, 0)
            expected.set(Calendar.SECOND, 0)
            expected.set(Calendar.MILLISECOND, 0)
            assertEquals(expected.timeInMillis, millis)
        }
    }

    @Test
    fun testGetStartIntervalTime_inTheMiddle() {
        // Время 13:15 – должно выдать следующий интервал
        val fixed = calendarAt(13, 15, 0)
        mockCalendarNow(fixed) {
            val count = 2 // интервалы по 5.5ч = 19800 сек
            val millis = TimeUtils.getStartIntervalTime(count)
            // Интервалы: 9:00 и 14:30
            val expected = fixed.clone() as Calendar
            expected.set(Calendar.HOUR_OF_DAY, 14)
            expected.set(Calendar.MINUTE, 30)
            expected.set(Calendar.SECOND, 0)
            expected.set(Calendar.MILLISECOND, 0)
            assertEquals(expected.timeInMillis, millis)
        }
    }

    @Test
    fun testGetStartIntervalTime_afterEndHour() {
        // Время после END_HOUR (например 20:15)
        val fixed = calendarAt(TimeUtils.END_HOUR, 15, 0) // END_HOUR == 20
        mockCalendarNow(fixed) {
            val count = 5 // любое
            val millis = TimeUtils.getStartIntervalTime(count)
            // Должно отдать время на следующий день в 9:00
            val expected = fixed.clone() as Calendar
            expected.add(Calendar.DATE, 1)
            expected.set(Calendar.HOUR_OF_DAY, TimeUtils.START_HOUR)
            expected.set(Calendar.MINUTE, 0)
            expected.set(Calendar.SECOND, 0)
            expected.set(Calendar.MILLISECOND, 0)
            assertEquals(expected.timeInMillis, millis)
        }
    }

    @Test
    fun testGetStartIntervalTime_exactBorder() {
        // Время ровно в END_HOUR
        val fixed = calendarAt(TimeUtils.END_HOUR, 0, 0)
        mockCalendarNow(fixed) {
            val count = 4
            val millis = TimeUtils.getStartIntervalTime(count)
            val expected = fixed.clone() as Calendar
            expected.add(Calendar.DATE, 1)
            expected.set(Calendar.HOUR_OF_DAY, TimeUtils.START_HOUR)
            expected.set(Calendar.MINUTE, 0)
            expected.set(Calendar.SECOND, 0)
            expected.set(Calendar.MILLISECOND, 0)
            assertEquals(expected.timeInMillis, millis)
        }
    }

    // --------- Вспомогательная мок-функция для Calendar.getInstance() ----------

    private fun mockCalendarNow(fixed: Calendar, block: () -> Unit) {
        // Для статических функций в Kotlin используем mockStatic
        mockStatic(Calendar::class.java).use { mockedStatic ->
            mockedStatic.`when`<Calendar> { Calendar.getInstance() }.thenReturn(fixed)
            block()
        }
    }
}
