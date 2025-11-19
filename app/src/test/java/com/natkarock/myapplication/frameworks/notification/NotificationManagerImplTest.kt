package com.natkarock.myapplication.frameworks.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager as AndroidNotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.natkarock.myapplication.R
import com.natkarock.myapplication.views.MainActivity
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Captor
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class NotificationManagerImplTest {

    @Mock
    lateinit var context: Context

    @Mock
    lateinit var resources: Resources

    @Mock
    lateinit var notificationManager: AndroidNotificationManager

    @Mock
    lateinit var notificationManagerCompat: NotificationManagerCompat

    @Captor
    lateinit var stringIdCaptor: ArgumentCaptor<Int>

    private lateinit var notificationManagerImpl: NotificationManagerImpl

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        `when`(context.resources).thenReturn(resources)
        // For NotificationManagerCompat
        mockStatic(NotificationManagerCompat::class.java).use { mockStatic ->
            mockStatic.`when`<NotificationManagerCompat> { NotificationManagerCompat.from(context) }
                .thenReturn(notificationManagerCompat)
            // For getSystemService
            `when`(context.getSystemService(Context.NOTIFICATION_SERVICE)).thenReturn(notificationManager)

            // For resource strings
            `when`(resources.getString(R.string.notification_title)).thenReturn("TestTitle")
            `when`(resources.getString(R.string.notification_text)).thenReturn("TestText")

            notificationManagerImpl = NotificationManagerImpl(context)
        }
    }

    @Test
    fun testShow_sendsNotification() {
        mockStatic(NotificationManagerCompat::class.java).use { mockStatic ->
            mockStatic.`when`<NotificationManagerCompat> { NotificationManagerCompat.from(context) }
                .thenReturn(notificationManagerCompat)

            val notificationCaptor = ArgumentCaptor.forClass(Notification::class.java)

            // Вызов
            notificationManagerImpl.show()

            verify(notificationManagerCompat).notify(eq(123), notificationCaptor.capture())
            val notification = notificationCaptor.value
            assertNotNull(notification)
            // Проверка некоторых полей
            if (Build.VERSION.SDK_INT >= 23) {
                assertEquals(android.R.drawable.ic_dialog_info, notification.smallIcon?.resId ?: 0) // Actually setSmallIcon может быть из R.drawable.ic_notification, зависит от test buildId
            }
        }
    }

    @Test
    fun testCreateNotificationChannel_onOreoAndAbove_createsChannel() {
        // Установить версию
        val oldVersion = Build.VERSION.SDK_INT
        setSdkInt(Build.VERSION_CODES.O)
        try {
            // Вызвали ещё раз (init делает в конструкторе, делаем вручную для теста)
            notificationManagerImpl = NotificationManagerImpl(context)
            // Должен вызывать создание канала у системного менеджера уведомлений
            verify(notificationManager).createNotificationChannel(any(NotificationChannel::class.java))
        } finally {
            setSdkInt(oldVersion)
        }
    }

    @Test
    fun testCreateNotificationChannel_belowOreo_doesNothing() {
        val oldVersion = Build.VERSION.SDK_INT
        setSdkInt(Build.VERSION_CODES.N)
        try {
            notificationManagerImpl = NotificationManagerImpl(context)
            // Не должен ничего вызывать
            verify(notificationManager, never()).createNotificationChannel(any(NotificationChannel::class.java))
        } finally {
            setSdkInt(oldVersion)
        }
    }

    @Test
    fun testCreateNotification_hasCorrectFields() {
        // Методы createNotification private, через show провалидируем
        mockStatic(NotificationManagerCompat::class.java).use { mockStatic ->
            mockStatic.`when`<NotificationManagerCompat> { NotificationManagerCompat.from(context) }
                .thenReturn(notificationManagerCompat)
            val notificationCaptor = ArgumentCaptor.forClass(Notification::class.java)
            notificationManagerImpl.show()
            verify(notificationManagerCompat).notify(eq(123), notificationCaptor.capture())
            val notification = notificationCaptor.value
            // Проверяем основные параметры уведомления
            assertTrue(notification.extras.containsKey(Notification.EXTRA_TITLE))
            assertTrue(notification.extras.containsKey(Notification.EXTRA_TEXT))
            assertEquals("TestTitle", notification.extras.getString(Notification.EXTRA_TITLE))
            assertEquals("TestText", notification.extras.getString(Notification.EXTRA_TEXT))
        }
    }

    // --- Утилита для изменения Build.VERSION.SDK_INT --
    private fun setSdkInt(value: Int) {
        val field = Build.VERSION::class.java.getDeclaredField("SDK_INT")
        field.isAccessible = true
        field.set(null, value)
    }
}
