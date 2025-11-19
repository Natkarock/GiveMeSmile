package com.natkarock.myapplication.frameworks.camera

import android.content.Context
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Captor
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.Future

@RunWith(MockitoJUnitRunner::class)
class CameraFaceManagerTest {
    @Mock
    lateinit var context: Context
    @Mock
    lateinit var previewView: PreviewView
    @Mock
    lateinit var cameraExecutor: Executor
    @Mock
    lateinit var lifecycleOwner: LifecycleOwner
    @Mock
    lateinit var cameraSmileAnalyzer: CameraSmileAnalyzer
    @Mock
    lateinit var processCameraProvider: ProcessCameraProvider
    @Mock
    lateinit var imageProxy: ImageProxy
    @Mock
    lateinit var log: Log

    lateinit var manager: CameraFaceManager

    @Before
    fun setUp() {
        manager = CameraFaceManager(cameraSmileAnalyzer)
    }

    @Test
    fun `test init binds camera and analyzer successfully`() {
        // Arrange
        val cameraProviderFuture = mock(ProcessCameraProvider::class.java)

        // Static mock для singleton-команды getInstance
        mockStatic(ProcessCameraProvider::class.java).use { processCameraProviderStatic ->
            `when`(ProcessCameraProvider.getInstance(context)).thenReturn(cameraProviderFuture as ListenableFuture<ProcessCameraProvider>)
            val listenerCaptor = ArgumentCaptor.forClass(Runnable::class.java)

            doNothing().`when`(cameraProviderFuture).addListener(listenerCaptor.capture(), any())

            // Эмулируем cameraProviderFuture.get() вернет наш мок
            `when`(cameraProviderFuture.get()).thenReturn(processCameraProvider)
            // Заглушки для cameraProvider методов
            doNothing().`when`(processCameraProvider).unbindAll()
            doReturn(mock(Camera::class.java)).`when`(processCameraProvider).bindToLifecycle(any(), any(), any(), any())
            // Эмулируем вызов addListener
            manager.init(context, previewView, cameraExecutor, lifecycleOwner)
            // Запуск listener (чтобы тело addListener выполнилось)
            verify(cameraProviderFuture).addListener(listenerCaptor.value, any())
            listenerCaptor.value.run()

            verify(processCameraProvider).unbindAll()
            verify(processCameraProvider).bindToLifecycle(eq(lifecycleOwner), any(), any(), any())
        }
    }

    @Test
    fun `test init handles bindToLifecycle exception gracefully`() {
        val cameraProviderFuture = mock(ProcessCameraProvider::class.java)
        val erroringProvider = mock(ProcessCameraProvider::class.java)
        mockStatic(ProcessCameraProvider::class.java).use { processCameraProviderStatic ->
            `when`(ProcessCameraProvider.getInstance(context)).thenReturn(cameraProviderFuture as ListenableFuture<ProcessCameraProvider>)
            val listenerCaptor = ArgumentCaptor.forClass(Runnable::class.java)
            doNothing().`when`(cameraProviderFuture).addListener(listenerCaptor.capture(), any())
            `when`(cameraProviderFuture.get()).thenReturn(erroringProvider)
            doNothing().`when`(erroringProvider).unbindAll()
            doThrow(RuntimeException("fail")).`when`(erroringProvider).bindToLifecycle(any(), any(), any(), any())
            manager.init(context, previewView, cameraExecutor, lifecycleOwner)
            verify(cameraProviderFuture).addListener(listenerCaptor.value, any())
            // Логирование ошибки, код не падает
            listenerCaptor.value.run()
            verify(erroringProvider).unbindAll()
            verify(erroringProvider).bindToLifecycle(any(), any(), any(), any())
        }
    }

    @Test
    fun `test stop unbinds all cameras`() {
        val cameraProviderFuture = mock(ProcessCameraProvider::class.java)
        mockStatic(ProcessCameraProvider::class.java).use { processCameraProviderStatic ->
            `when`(ProcessCameraProvider.getInstance(context)).thenReturn(cameraProviderFuture as ListenableFuture<ProcessCameraProvider>)
            val listenerCaptor = ArgumentCaptor.forClass(Runnable::class.java)
            doNothing().`when`(cameraProviderFuture).addListener(listenerCaptor.capture(), any())
            `when`(cameraProviderFuture.get()).thenReturn(processCameraProvider)

            manager.stop(context)
            verify(cameraProviderFuture).addListener(listenerCaptor.value, any())
            listenerCaptor.value.run()
            verify(processCameraProvider).unbindAll()
        }
    }

    @Test
    fun `test captureInBuffer invokes ImageCapture takePicture`() {
        val imageCaptureMock = mock(ImageCapture::class.java)
        // Подменим imageCapture через reflection
        val field = manager.javaClass.getDeclaredField("imageCapture")
        field.isAccessible = true
        field.set(manager, imageCaptureMock)

        manager.captureInBuffer()

        verify(imageCaptureMock).takePicture(any(Executor::class.java), any(ImageCapture.OnImageCapturedCallback::class.java))
    }
}
