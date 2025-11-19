package com.natkarock.myapplication.utils

import org.junit.Assert.*
import org.junit.Test
import java.util.*
import java.util.concurrent.TimeUnit

class TimeUtilsTest {
    companion object {
        private const val START_HOUR = 9
        private const val END_HOUR = 20
    }

    private fun setCalendar(hour: Int, minute: Int = 0, second: Int = 0): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }
    }

    // Тестируем dayIntervalByCount на базовых примерах
    @Test
    fun testDayIntervalByCount_basic() {
        // При count=1 весь рабочий диапазон интервала в секундах
        val interval = TimeUtils.dayIntervalByCount(1)
        val expected = TimeUnit.HOURS.toSeconds((END_HOUR - START_HOUR).toLong())
        assertEquals(expected, interval)
    }

    @Test
    fun testDayIntervalByCount_various() {
        val period = TimeUnit.HOURS.toSeconds((END_HOUR - START_HOUR).toLong())
        assertEquals(period / 2, TimeUtils.dayIntervalByCount(2))
        assertEquals(period / 3, TimeUtils.dayIntervalByCount(3))
        assertEquals(period / 4, TimeUtils.dayIntervalByCount(4))
    }

    // Тестируем getStartIntervalTime когда "сейчас" еще внутри рабочей зоны
    @Test
    fun testGetStartIntervalTime_withinDay_returnsTimeInToday() {
        // Мокаем Calendar к 10:00, т.е. после старта, до конца
        val baseCal = setCalendar(10, 0, 0)
        val testMillis = baseCal.timeInMillis
        val origProvider = CalendarProvider.override
        CalendarProvider.override = { baseCal }
        try {
            val count = 3
            val startMillis = TimeUtils.getStartIntervalTime(count)
            // Проверяем что результат >= текущему времени, но <= последнему интервалу дня
            assertTrue(startMillis >= testMillis)
            // Должно быть не после 20:00 сегодняшнего дня
            val dayEndCal = setCalendar(END_HOUR, 0, 0)
            assertTrue(startMillis < dayEndCal.timeInMillis)
        } finally {
            CalendarProvider.override = origProvider
        }
    }

    // Тестируем getStartIntervalTime когда "сейчас" после оконч. дня
    @Test
    fun testGetStartIntervalTime_afterDay_returnsNextMorning() {
        val nowCal = setCalendar(END_HOUR + 1, 20, 0) // например 21:20
        val origProvider = CalendarProvider.override
        CalendarProvider.override = { nowCal }
        try {
            val count = 2
            val resultMillis = TimeUtils.getStartIntervalTime(count)

            // Ожидаем, что это завтрашнее 9:00, сдвинутое на сутки
            val expectedCal = setCalendar(START_HOUR, 0, 0)
            expectedCal.add(Calendar.DATE, 1)
            assertEquals(expectedCal.timeInMillis, resultMillis)
        } finally {
            CalendarProvider.override = origProvider
        }
    }

    @Test
    fun testGetStartIntervalTime_rightBeforeEndDay_returnsToday() {
        val preEndCal = setCalendar(END_HOUR - 1, 59, 59) // 19:59:59
        val origProvider = CalendarProvider.override
        CalendarProvider.override = { preEndCal }
        try {
            val count = 2
            val resultMillis = TimeUtils.getStartIntervalTime(count)
            // Должно быть сегодня, не позже 20:00
            val dayEndCal = setCalendar(END_HOUR, 0, 0)
            assertTrue(resultMillis < dayEndCal.timeInMillis)
        } finally {
            CalendarProvider.override = origProvider
        }
    }
}

// --- Вспомогательный provider: даем TimeUtils возможность подменить instance Calendar (только для тестов)
// Если не используется override, по умолчанию Calendar.getInstance()
object CalendarProvider {
    var override: (() -> Calendar)? = null
}
