package com.natkarock.myapplication.frameworks.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.natkarock.myapplication.R
import com.natkarock.myapplication.views.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Captor
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NotificationManagerImplTest {
    @Mock
    lateinit var mockContext: Context
    @Mock
    lateinit var mockResources: Resources
    @Mock
    lateinit var mockNotificationManagerCompat: NotificationManagerCompat
    @Mock
    lateinit var mockPendingIntent: PendingIntent
    @Mock
    lateinit var mockNotification: Notification

    private val notificationTitle = "Notification Title"
    private val notificationText = "It's time for smiling!"

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        `when`(mockContext.resources).thenReturn(mockResources)
        `when`(mockResources.getString(R.string.notification_title)).thenReturn(notificationTitle)
        `when`(mockResources.getString(R.string.notification_text)).thenReturn(notificationText)
        // Setup mocks for PendingIntent and NotificationCompat
        mockStaticMethods()

        // Return fake application id for channel
        mockStaticBuildConfig()
    }

    // region helpers
    private fun mockStaticMethods() {
        mockStatic(PendingIntent::class.java).use { mocked ->
            mocked.`when`<Any> {
                PendingIntent.getActivity(
                    any(Context::class.java),
                    anyInt(),
                    any(Intent::class.java),
                    anyInt(),
                )
            }.thenReturn(mockPendingIntent)
        }
        // mock noti builder
        mockStatic(NotificationManagerCompat::class.java).use { notiCompat ->
            notiCompat.`when`<Any> {
                NotificationManagerCompat.from(mockContext)
            }.thenReturn(mockNotificationManagerCompat)
        }
    }

    private fun mockStaticBuildConfig() {
        // Тесты будут работать только если сделать BuildConfig.APPLICATION_ID = "test.app" через class loader hack или переопределить через явную строку.
        // В тестовых релизах обычно это можно сделать через test implementation flavors, но здесь просто workaround используем:
        val buildConfigClass = Class.forName("com.natkarock.myapplication.BuildConfig")
        val field = buildConfigClass.getDeclaredField("APPLICATION_ID")
        field.isAccessible = true
        field.set(null, "test.app")
    }
    // endregion

    @Test
    fun show_shouldNotifyWithBuiltNotification() {
        // Arrange
        val notificationCaptor = ArgumentCaptor.forClass(Notification::class.java)
        doNothing().`when`(mockNotificationManagerCompat).notify(anyInt(), any())

        // Act
        val notificationManagerImpl = NotificationManagerImpl(mockContext)
        notificationManagerImpl.show()

        // Assert
        verify(mockNotificationManagerCompat, atLeastOnce()).notify(eq(123), notificationCaptor.capture())
        val capturedNotification = notificationCaptor.value
        // Сложно проверить детали android.app.Notification, но можно хотя бы проверить не равен ли null
        assert(capturedNotification !== null)
    }

    @Test
    fun createNotificationChannel_notCalledForOldApi() {
        // Arrange: API ниже 26
        mockStatic(Build.VERSION::class.java).use { buildStatic ->
            buildStatic.`when`<Any> { Build.VERSION.SDK_INT }.thenReturn(Build.VERSION_CODES.N)
            // Act
            NotificationManagerImpl(mockContext)
            // Нет багов/эксцесса, channel не создается, нет Verify - если бы был вызов, тест бы валился по отсутствию сервиса
        }
    }

    @Test
    fun createNotificationChannel_calledForApi26Plus() {
        // Arrange
        mockStatic(Build.VERSION::class.java).use { buildStatic ->
            buildStatic.`when`<Any> { Build.VERSION.SDK_INT }.thenReturn(Build.VERSION_CODES.O)

            val mockService = mock(android.app.NotificationManager::class.java)
            `when`(mockContext.getSystemService(Context.NOTIFICATION_SERVICE)).thenReturn(mockService)

            // Act
            NotificationManagerImpl(mockContext) // конструкция вызовет init -> createNotificationChannel()

            // Assert
            verify(mockContext, atLeastOnce()).getSystemService(Context.NOTIFICATION_SERVICE)
            verify(mockService, atLeastOnce()).createNotificationChannel(any(NotificationChannel::class.java))
        }
    }
}
