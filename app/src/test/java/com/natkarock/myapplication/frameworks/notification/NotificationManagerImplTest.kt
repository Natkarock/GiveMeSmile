package com.natkarock.myapplication.frameworks.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.natkarock.myapplication.BuildConfig
import com.natkarock.myapplication.R
import com.natkarock.myapplication.views.MainActivity
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.Shadows
import org.robolectric.shadows.ShadowPendingIntent
import org.robolectric.shadows.ShadowBuild
import org.robolectric.shadows.ShadowNotificationManager
import org.robolectric.RuntimeEnvironment
import android.content.res.Resources
import org.mockito.Answers

@RunWith(RobolectricTestRunner::class)
@Config(manifest=Config.NONE, sdk=[28])
class NotificationManagerImplTest {
    private lateinit var context: Context
    private lateinit var notificationManagerCompat: NotificationManagerCompat
    private lateinit var notificationManager: NotificationManager
    private lateinit var notificationManagerImpl: NotificationManagerImpl
    private lateinit var resources: Resources

    @Before
    fun setUp() {
        context = mock(Context::class.java, RETURNS_DEEP_STUBS)
        resources = mock(Resources::class.java)
        `when`(context.resources).thenReturn(resources)
        `when`(resources.getString(R.string.notification_title)).thenReturn("Test Title")
        `when`(resources.getString(R.string.notification_text)).thenReturn("Test Body")

        // emulate getSystemService
        notificationManager = mock(NotificationManager::class.java)
        `when`(context.getSystemService(Context.NOTIFICATION_SERVICE)).thenReturn(notificationManager)
        // NotificationManagerCompat.from(context) -> mock
        mockStatic(NotificationManagerCompat::class.java).use { mockedCompat ->
            notificationManagerCompat = mock(NotificationManagerCompat::class.java)
            mockedCompat.`when`<NotificationManagerCompat> { NotificationManagerCompat.from(context) }
                .thenReturn(notificationManagerCompat)
            notificationManagerImpl = NotificationManagerImpl(context)
        }
    }

    @Test
    fun `show calls notify on NotificationManagerCompat`() {
        mockStatic(NotificationManagerCompat::class.java).use { mockedCompat ->
            mockedCompat.`when`<NotificationManagerCompat> { NotificationManagerCompat.from(context) }
                .thenReturn(notificationManagerCompat)
            val notificationCaptor = ArgumentCaptor.forClass(Notification::class.java)
            notificationManagerImpl.show()
            verify(notificationManagerCompat, times(1)).notify(eq(123), any(Notification::class.java))
        }
    }

    @Test
    fun `createNotification builds correct notification`() {
        // get private createNotification() via reflection, check output class
        val method = NotificationManagerImpl::class.java.getDeclaredMethod("createNotification")
        method.isAccessible = true
        val notification = method.invoke(notificationManagerImpl) as Notification
        // android.app.Notification does not override equals, just check basics
        assertNotNull(notification)
        assertEquals("Test Title", notification.extras.getCharSequence(Notification.EXTRA_TITLE))
        assertEquals("Test Body", notification.extras.getCharSequence(Notification.EXTRA_TEXT))
        // Check autoCancel and channelId
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            assertEquals(BuildConfig.APPLICATION_ID, notification.channelId)
        }
    }

    @Test
    fun `createNotificationChannel does nothing on old API`() {
        // For API <26, createNotificationChannel не должна обращаться к системному сервису
        `when`(context.getSystemService(Context.NOTIFICATION_SERVICE)).thenReturn(notificationManager)

        val method = NotificationManagerImpl::class.java.getDeclaredMethod("createNotificationChannel")
        method.isAccessible = true
        // simulate android < O
        val currentSdk = Build.VERSION.SDK_INT
        try {
            ShadowBuild.setVersionSdkInt(Build.VERSION_CODES.N)
            method.invoke(notificationManagerImpl)
            verify(notificationManager, never()).createNotificationChannel(any(NotificationChannel::class.java))
        } finally {
            ShadowBuild.setVersionSdkInt(currentSdk)
        }
    }

    @Test
    fun `createNotificationChannel creates channel on API 26+`() {
        // For API >=26 должна регистрировать channel
        `when`(context.getSystemService(Context.NOTIFICATION_SERVICE)).thenReturn(notificationManager)
        val method = NotificationManagerImpl::class.java.getDeclaredMethod("createNotificationChannel")
        method.isAccessible = true
        // simulate android >= O
        val currentSdk = Build.VERSION.SDK_INT
        try {
            ShadowBuild.setVersionSdkInt(Build.VERSION_CODES.O)
            method.invoke(notificationManagerImpl)
            verify(notificationManager).createNotificationChannel(any(NotificationChannel::class.java))
        } finally {
            ShadowBuild.setVersionSdkInt(currentSdk)
        }
    }
}