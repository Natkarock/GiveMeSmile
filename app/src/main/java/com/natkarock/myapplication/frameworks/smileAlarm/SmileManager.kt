package com.natkarock.myapplication.frameworks.smileAlarm

interface SmileManager {
    fun setAlarmPerDay(count: Int)
    fun setAlarmOnce(timeMillis: Long)
    fun cancelAlarms()
}
