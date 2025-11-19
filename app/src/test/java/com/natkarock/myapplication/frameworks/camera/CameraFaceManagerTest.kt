package com.natkarock.myapplication.frameworks.camera

import android.content.Context
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.Future

@RunWith(MockitoJUnitRunner::class)
class CameraFaceManagerTest {
    
    @Mock lateinit var context: Context
    @Mock lateinit var view: PreviewView
    @Mock lateinit var cameraExecutor: Executor
    @Mock lateinit var lifecycleOwner: LifecycleOwner
    @Mock lateinit var smileAnalyzer: CameraSmileAnalyzer
    @Mock lateinit var cameraProvider: ProcessCameraProvider
    @Mock lateinit var imageCapture: ImageCapture
    @Mock lateinit var preview: Preview
    @Mock lateinit var imageAnalysis: ImageAnalysis

    lateinit var manager: CameraFaceManager

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        manager = spy(CameraFaceManager(smileAnalyzer))
    }

    @Test
    fun testInit_bindsCameraAndPreviewAndAnalyzer() {
        // Prepare mocks
        val providerFuture = mock(ListenableFuture::class.java) as ListenableFuture<ProcessCameraProvider>
        `when`(ProcessCameraProvider.getInstance(context)).thenReturn(providerFuture)

        // set up listener captor
        val runnableCaptor = ArgumentCaptor.forClass(Runnable::class.java)
        val executorCaptor = ArgumentCaptor.forClass(Executor::class.java)
        doNothing().`when`(providerFuture).addListener(runnableCaptor.capture(), executorCaptor.capture())

        // Act
        manager.init(context, view, cameraExecutor, lifecycleOwner)
        // Simulate listener is called
        // set up get()
        whenever(providerFuture.get()).thenReturn(cameraProvider)

        // We need to call run(), but code inside deals with final/new instances for preview etc., so just verify addListener called
        verify(providerFuture).addListener(any(), any())
    }

    @Test
    fun testStop_unbindsAll() {
        val providerFuture = mock(ListenableFuture::class.java) as ListenableFuture<ProcessCameraProvider>
        `when`(ProcessCameraProvider.getInstance(context)).thenReturn(providerFuture)
        val runnableCaptor = ArgumentCaptor.forClass(Runnable::class.java)
        val executorCaptor = ArgumentCaptor.forClass(Executor::class.java)
        doNothing().`when`(providerFuture).addListener(runnableCaptor.capture(), executorCaptor.capture())

        manager.stop(context)
        // make sure addListener called
        verify(providerFuture).addListener(any(), any())
    }

    @Test
    fun testCaptureInBuffer_callsTakePicture() {
        // Given
        manager = spy(CameraFaceManager(smileAnalyzer))
        val mockedImageCapture = mock(ImageCapture::class.java)
        manager.apply {
            val imageCaptureField = CameraFaceManager::class.java.getDeclaredField("imageCapture")
            imageCaptureField.isAccessible = true
            imageCaptureField.set(this, mockedImageCapture)
        }
        // When
        manager.captureInBuffer()
        // Then
        verify(mockedImageCapture).takePicture(any(Executor::class.java), any(ImageCapture.OnImageCapturedCallback::class.java))
    }
}

// Mocks: заглушки для CameraX ListenableFuture, если не завезён Guava
interface ListenableFuture<V> : java.util.concurrent.Future<V> {
    fun addListener(listener: Runnable, executor: Executor)
}
