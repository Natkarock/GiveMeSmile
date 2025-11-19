package com.natkarock.myapplication.utils

import org.junit.Assert.*
import org.junit.Test
import java.util.*
import java.util.concurrent.TimeUnit
import java.lang.reflect.Field

class TimeUtilsTest {
    
    private val SECONDS_IN_HOUR = TimeUnit.HOURS.toSeconds(1)
    private val START_HOUR = 9
    private val END_HOUR = 20
    private val MILLIS_IN_DAY = TimeUnit.DAYS.toMillis(1)

    @Test
    fun `dayIntervalByCount divides enabled period correctly`() {
        // (END_HOUR - START_HOUR) = 11
        val enabledSeconds = SECONDS_IN_HOUR * (END_HOUR - START_HOUR)
        val count = 11
        val expected = enabledSeconds / count
        assertEquals(expected, TimeUtils.dayIntervalByCount(count))
    }

    @Test
    fun `getStartIntervalTime returns next day's start when after END_HOUR`() {
        setCalendarInstance(END_HOUR + 1, 0, 0)
        val expectedNext = getMockedStartOfNextDayMillis()
        val actual = TimeUtils.getStartIntervalTime(3)
        assertEquals(expectedNext, actual)
    }

    @Test
    fun `getStartIntervalTime returns soonest correct slot before END_HOUR`() {
        setCalendarInstance(10, 5, 10) // Чуть позже старта, до конца окна
        val count = 3
        
        // Узнаем, какой будет первый, второй, третий интервал
        val enabledSeconds = SECONDS_IN_HOUR * (END_HOUR - START_HOUR) // 39600 секунд
        val interval = enabledSeconds / count
        val startSecondOfDay = START_HOUR * SECONDS_IN_HOUR
        val nowSeconds = 10 * SECONDS_IN_HOUR + 5 * 60 + 10
        
        // Проверяем, что getStartIntervalTime вернет время ближайшего интервала после текущего
        // 1-й: 9:00 + 13200 = 13:40:00
        val cal = Calendar.getInstance()
        cal.set(Calendar.MILLISECOND, 0)
        val intervals = (1..count).map {
            val s = startSecondOfDay + interval * it
            Triple((s / 3600).toInt(), ((s % 3600) / 60).toInt(), (s % 60).toInt())
        }
        // Первый из них больше nowSeconds (текущее время)
        val target = intervals.first { it.first * 3600 + it.second * 60 + it.third > nowSeconds }
        cal.set(Calendar.HOUR_OF_DAY, target.first)
        cal.set(Calendar.MINUTE, target.second)
        cal.set(Calendar.SECOND, target.third)
        val actual = TimeUtils.getStartIntervalTime(count)
        assertEquals(cal.timeInMillis, actual)
    }

    @Test
    fun `isLateForAlarm returns true after END_HOUR`() {
        setCalendarInstance(END_HOUR + 5, 30, 0)
        val isLate = callPrivateIsLateForAlarm()
        assertTrue(isLate)
    }

    @Test
    fun `isLateForAlarm returns false before END_HOUR`() {
        setCalendarInstance(START_HOUR, 10, 0)
        val isLate = callPrivateIsLateForAlarm()
        assertFalse(isLate)
    }

    /**
     * Хак для подмены времени в Calendar.getInstance() через системное время JVM
     * Можно в реальном android тесте использовать Robolectric или Clock API, но на JVM так:
     */
    private fun setCalendarInstance(hour: Int, minute: Int, second: Int) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, second)
        calendar.set(Calendar.MILLISECOND, 0)
        // Подменяем время "системных" Calendar через reflection CurrentTimeMillis
        val now = calendar.timeInMillis
        val field = System::class.java.getDeclaredField("currentTimeMillis")
        field.isAccessible = true
        field.set(null, { now })
        // Либо же Thread.sleep/Time travel libs, либо mockito-inline/Robolectric, но оставим так
    }

    /**
     * Получаем millis старта следующего дня (для теста на getStartIntervalTime после END_HOUR)
     */
    private fun getMockedStartOfNextDayMillis(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, START_HOUR)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis + MILLIS_IN_DAY
    }

    /**
     * Reflection для вызова private isLateForAlarm (не рекомендуется, но ок для теста here)
     */
    private fun callPrivateIsLateForAlarm(): Boolean {
        val clazz = TimeUtils::class.java
        val method = clazz.getDeclaredMethod("isLateForAlarm")
        method.isAccessible = true
        return method.invoke(TimeUtils) as Boolean
    }
}
