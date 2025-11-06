package com.natkarock.myapplication.views

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import com.natkarock.myapplication.R
import com.natkarock.myapplication.frameworks.reminder.NotificationHelper
import com.natkarock.myapplication.views.counter.CounterFragment
import com.natkarock.myapplication.views.main.MainScreenState
import com.natkarock.myapplication.views.main.MainViewModel
import com.natkarock.myapplication.views.smilecamera.CameraFragment
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : BaseActivity() {

    val viewmodel: MainViewModel by viewModels()
    @Inject lateinit var notificationHelper: NotificationHelper

    private val POST_NOTIFICATIONS_REQUEST = 10001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        checkAndRequestNotificationPermission()
        initActionBar()
        observeScreenState()
    }

    private fun initActionBar(){
        supportActionBar?.title = ""
        supportActionBar?.elevation = 0f
    }

    private fun observeScreenState(){
        viewmodel.screenState.observe(this){ state ->
            when(state){
                MainScreenState.TO_COUNTER -> initFirstFragment(R.id.fragment_container, CounterFragment.create())
                MainScreenState.TO_CAMERA -> initFirstFragment(R.id.fragment_container, CameraFragment.create())
            }
        }
    }

    private fun checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!notificationHelper.areNotificationsEnabled()) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), POST_NOTIFICATIONS_REQUEST)
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == POST_NOTIFICATIONS_REQUEST) {
            if (grantResults.isEmpty() || grantResults[0] != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, R.string.permission_notification_rationale, Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
    }
}
