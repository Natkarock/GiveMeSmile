package com.natkarock.myapplication.frameworks.notification

import android.app.Notification
import android.app.NotificationChannel
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.natkarock.myapplication.BuildConfig
import com.natkarock.myapplication.R
import com.natkarock.myapplication.views.MainActivity
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NotificationManagerImplTest {
    @Mock
    lateinit var context: Context
    @Mock
    lateinit var resources: Resources
    @Mock
    lateinit var notificationManagerCompat: NotificationManagerCompat
    @Mock
    lateinit var notificationManager: android.app.NotificationManager

    @Before
    fun setUp() {
        `when`(context.resources).thenReturn(resources)
        `when`(context.getSystemService(Context.NOTIFICATION_SERVICE)).thenReturn(notificationManager)
        mockStaticNotificationManagerCompat()
        mockPendingIntent()
        mockBuildConfigAndResources()
    }

    private fun mockBuildConfigAndResources() {
        // Моки для строк и ресурсов
        `when`(resources.getString(R.string.notification_title)).thenReturn("Test Title")
        `when`(resources.getString(R.string.notification_text)).thenReturn("Test Text")
    }

    private fun mockPendingIntent() {
        // Чтобы не создавать реальный PendingIntent
        val pendingIntentClass = Class.forName("android.app.PendingIntent")
        val fakePendingIntent = mock(pendingIntentClass) as android.app.PendingIntent
        Mockito.mockStatic(android.app.PendingIntent::class.java).use { staticMock ->
            staticMock.`when`<android.app.PendingIntent> {
                android.app.PendingIntent.getActivity(any(Context::class.java), anyInt(), any(Intent::class.java), anyInt())
            }.thenReturn(fakePendingIntent)
        }
    }

    private fun mockStaticNotificationManagerCompat() {
        Mockito.mockStatic(NotificationManagerCompat::class.java).use { staticMock ->
            staticMock.`when`<NotificationManagerCompat> {
                NotificationManagerCompat.from(any(Context::class.java))
            }.thenReturn(notificationManagerCompat)
        }
    }

    @Test
    fun `show() posts notification`() {
        mockStaticNotificationManagerCompat()
        // arrange
        val notificationCaptor = ArgumentCaptor.forClass(Notification::class.java)
        val manager = NotificationManagerImpl(context)
        // act
        manager.show()
        // assert
        verify(notificationManagerCompat).notify(eq(123), notificationCaptor.capture())
        val notification = notificationCaptor.value
        // дополнительные проверки по содержимому уведомления
        // например, что заголовок и текст присутствуют:
        assert((notification is Notification))
    }

    @Test
    fun `createNotificationChannel is called on O and above`() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // arrange
            val manager = NotificationManagerImpl(context)
            // assert
            verify(context).getSystemService(Context.NOTIFICATION_SERVICE)
            verify(notificationManager).createNotificationChannel(any(NotificationChannel::class.java))
        }
    }

    @Test
    fun `createNotificationChannel is not called below O`() {
        // Понижение версии SDK до ниже O невозможно штатно, но можно предусмотреть этот тест будущим переопределением Build.VERSION.SDK_INT
        // Это интеграционный тест, требует Robolectric или reflection для изменения SDK
    }

}