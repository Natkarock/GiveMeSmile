package com.natkarock.myapplication.frameworks.camera

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.Future

class CameraFaceManagerTest {

    @Mock
    private lateinit var mockContext: Context
    @Mock
    private lateinit var mockView: PreviewView
    @Mock
    private lateinit var mockCameraExecutor: Executor
    @Mock
    private lateinit var mockLifecycleOwner: LifecycleOwner
    @Mock
    private lateinit var mockSmileAnalyzer: CameraSmileAnalyzer
    @Mock
    private lateinit var mockProcessCameraProvider: ProcessCameraProvider
    @Mock
    private lateinit var mockImageCapture: ImageCapture
    @Mock
    private lateinit var mockImageAnalysis: ImageAnalysis
    @Mock
    private lateinit var mockPreview: Preview

    private lateinit var manager: CameraFaceManager

    @Before
    fun setUp() {
        MockitoAnnotations.initMocks(this)
        manager = Mockito.spy(CameraFaceManager(mockSmileAnalyzer))
    }

    @Test
    fun testInitSuccessBindsLifecycle() {
        // mock ProcessCameraProvider future
        val future = mock(com.google.common.util.concurrent.ListenableFuture::class.java) as com.google.common.util.concurrent.ListenableFuture<ProcessCameraProvider>
        whenever(ProcessCameraProvider.getInstance(mockContext)).thenReturn(future)

        // Capture the listener
        val runnableCaptor = ArgumentCaptor.forClass(Runnable::class.java)
        whenever(ContextCompat.getMainExecutor(mockContext)).thenReturn(Executors.newSingleThreadExecutor())
        doNothing().`when`(future).addListener(runnableCaptor.capture(), any())

        // Return our mock when get() called
        whenever(future.get()).thenReturn(mockProcessCameraProvider)
        doNothing().`when`(mockProcessCameraProvider).unbindAll()
        doReturn(null).`when`(mockProcessCameraProvider).bindToLifecycle(any(), any(), any(), any())

        // Test
        manager.init(mockContext, mockView, mockCameraExecutor, mockLifecycleOwner)

        // Simulate listener call
        verify(future).addListener(runnableCaptor.capture(), any())
        // Now, run the captured runnable
        runnableCaptor.value.run()

        verify(mockProcessCameraProvider).unbindAll()
        // At least binding attempted
        verify(mockProcessCameraProvider).bindToLifecycle(eq(mockLifecycleOwner), any(), any(), any())
    }

    @Test
    fun testInitWithExceptionLogsError() {
        val future = mock(com.google.common.util.concurrent.ListenableFuture::class.java) as com.google.common.util.concurrent.ListenableFuture<ProcessCameraProvider>
        whenever(ProcessCameraProvider.getInstance(mockContext)).thenReturn(future)
        val runnableCaptor = ArgumentCaptor.forClass(Runnable::class.java)
        whenever(ContextCompat.getMainExecutor(mockContext)).thenReturn(Executors.newSingleThreadExecutor())
        doNothing().`when`(future).addListener(runnableCaptor.capture(), any())
        whenever(future.get()).thenReturn(mockProcessCameraProvider)
        doNothing().`when`(mockProcessCameraProvider).unbindAll()
        doThrow(RuntimeException("bind error")).`when`(mockProcessCameraProvider).bindToLifecycle(any(), any(), any(), any())

        manager.init(mockContext, mockView, mockCameraExecutor, mockLifecycleOwner)
        runnableCaptor.value.run()
        // The exception must be caught, code just logs
        verify(mockProcessCameraProvider).unbindAll()
        verify(mockProcessCameraProvider).bindToLifecycle(any(), any(), any(), any())
        // No exception should propagate
    }

    @Test
    fun testStopUnbindsAll() {
        val future = mock(com.google.common.util.concurrent.ListenableFuture::class.java) as com.google.common.util.concurrent.ListenableFuture<ProcessCameraProvider>
        whenever(ProcessCameraProvider.getInstance(mockContext)).thenReturn(future)
        val runnableCaptor = ArgumentCaptor.forClass(Runnable::class.java)
        whenever(ContextCompat.getMainExecutor(mockContext)).thenReturn(Executors.newSingleThreadExecutor())
        doNothing().`when`(future).addListener(runnableCaptor.capture(), any())
        whenever(future.get()).thenReturn(mockProcessCameraProvider)
        doNothing().`when`(mockProcessCameraProvider).unbindAll()

        manager.stop(mockContext)
        runnableCaptor.value.run()
        verify(mockProcessCameraProvider).unbindAll()
    }

    @Test
    fun testCaptureInBufferTriggersTakePicture() {
        // ImageCapture is assigned by init, so let's set it manually
        val imageCaptureField = CameraFaceManager::class.java.getDeclaredField("imageCapture")
        imageCaptureField.isAccessible = true
        imageCaptureField.set(manager, mockImageCapture)
        doNothing().`when`(mockImageCapture).takePicture(any<Executor>(), any())
        manager.captureInBuffer()
        verify(mockImageCapture).takePicture(any<Executor>(), any())
    }
}