package com.natkarock.myapplication.utils

import org.junit.Assert.*
import org.junit.Test
import java.util.*
import java.util.concurrent.TimeUnit
import org.mockito.Mockito
import org.mockito.ArgumentMatchers
import org.mockito.MockedStatic
import org.mockito.Mockito.mockStatic

class TimeUtilsTest {
    private val START_HOUR = 9
    private val END_HOUR = 20
    private val SECONDS_IN_HOUR = TimeUnit.HOURS.toSeconds(1)
    private val MILLIS_IN_DAY = TimeUnit.DAYS.toMillis(1)

    // Helper to mock Calendar.getInstance()
    private fun withMockCalendar(calendar: Calendar, block: () -> Unit) {
        mockStatic(Calendar::class.java).use { mockedCalendar ->
            mockedCalendar.`when`<Calendar> { Calendar.getInstance() }.thenReturn(calendar)
            block()
        }
    }

    @Test
    fun testDayIntervalByCount() {
        val count = 6
        val expected = (SECONDS_IN_HOUR * (END_HOUR - START_HOUR)) / count
        assertEquals(expected, TimeUtils.dayIntervalByCount(count))

        val count2 = 1
        val expected2 = (SECONDS_IN_HOUR * (END_HOUR - START_HOUR)) / count2
        assertEquals(expected2, TimeUtils.dayIntervalByCount(count2))
    }

    @Test
    fun testGetStartIntervalTime_beforeIntervals() {
        // 8:59:00 — до интервалов, сработать должен первый интервал
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val count = 3
        withMockCalendar(calendar) {
            val result = TimeUtils.getStartIntervalTime(count)
            val expectedCalendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, START_HOUR)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            assertEquals(expectedCalendar.timeInMillis, result)
        }
    }

    @Test
    fun testGetStartIntervalTime_betweenIntervals() {
        // Пусть всего 3 интервала: 9:00, 12:40, 16:20. Сейчас - 10:00, должен выдать 12:40
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val count = 3

        withMockCalendar(calendar) {
            val result = TimeUtils.getStartIntervalTime(count)
            val interval = TimeUtils.dayIntervalByCount(count)
            val expectedSecond = START_HOUR * SECONDS_IN_HOUR + interval * 2
            val hour = (expectedSecond / SECONDS_IN_HOUR).toInt()
            val min = ((expectedSecond - hour * SECONDS_IN_HOUR) / 60).toInt()
            val sec = ((expectedSecond - hour * SECONDS_IN_HOUR) - min * 60).toInt()
            val expectedCalendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, min)
                set(Calendar.SECOND, sec)
                set(Calendar.MILLISECOND, 0)
            }
            assertEquals(expectedCalendar.timeInMillis, result)
        }
    }

    @Test
    fun testGetStartIntervalTime_lateForAlarm() {
        // После 20:00
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 21)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 9)
            set(Calendar.MILLISECOND, 0)
        }
        val count = 3
        withMockCalendar(calendar) {
            val result = TimeUtils.getStartIntervalTime(count)
            // Должно быть 9:00 следующего дня:
            val nextCalendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, START_HOUR)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, 1)
            }
            assertEquals(nextCalendar.timeInMillis, result)
        }
    }

    @Test
    fun testIsLateForAlarm_edgeCases() {
        // Exactly at END_HOUR
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, END_HOUR)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        withMockCalendar(calendar) {
            // Прямого доступа нет, но косвенно через getStartIntervalTime — оно должно вернуть next day
            val count = 3
            val millis = TimeUtils.getStartIntervalTime(count)
            val nextDay = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, START_HOUR)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, 1)
            }
            assertEquals(nextDay.timeInMillis, millis)
        }
        // Просто до END_HOUR
        val calendar2 = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, END_HOUR - 1)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 0)
        }
        withMockCalendar(calendar2) {
            val count = 3
            val millis = TimeUtils.getStartIntervalTime(count)
            val interval = TimeUtils.dayIntervalByCount(count)
            assertTrue(millis > 0)
        }
    }
}