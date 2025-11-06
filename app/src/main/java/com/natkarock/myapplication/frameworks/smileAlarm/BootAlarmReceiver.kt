package com.natkarock.myapplication.frameworks.smileAlarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.natkarock.myapplication.frameworks.DataManager
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class BootAlarmReceiver : BroadcastReceiver() {
    @Inject
    lateinit var smileManager: SmileManager
    @Inject
    lateinit var dataManager: DataManager

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == "android.intent.action.BOOT_COMPLETED") {
            val smileCount = dataManager.smileCount
            Timber.d("BOOT_COMPLETED received, restoring smile periodic alarm with count=$smileCount")
            smileManager.setAlarmPerDay(smileCount)
        }
    }
}
