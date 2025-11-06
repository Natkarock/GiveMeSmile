package com.natkarock.myapplication.frameworks.smileAlarm

interface SmileManager {
    fun setAlarmPerDay(count: Int)
    fun cancelAlarms()
    fun migrateCancelLegacyAlarms()
}
