package com.natkarock.myapplication.frameworks.camera

import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.natkarock.myapplication.frameworks.faceDetection.FaceDetectionManager
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Captor
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import android.media.Image
import androidx.camera.core.ImageInfo

class CameraSmileAnalyzerTest {

    @Mock
    lateinit var faceDetectionManager: FaceDetectionManager

    @Mock
    lateinit var smileListener: SmileListener

    @Mock
    lateinit var imageProxy: ImageProxy

    @Mock
    lateinit var image: Image

    @Mock
    lateinit var imageInfo: ImageInfo

    private lateinit var analyzer: CameraSmileAnalyzer

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        analyzer = CameraSmileAnalyzer(faceDetectionManager, smileListener)
    }

    @Test
    fun `analyze calls faceDetectionManager and smileListener when mediaImage is present`() {
        // given
        whenever(imageProxy.image).thenReturn(image)
        whenever(imageProxy.imageInfo).thenReturn(imageInfo)
        whenever(imageInfo.rotationDegrees).thenReturn(90)

        // We'll intercept the success and release lambdas
        val imageCaptor = argumentCaptor<InputImage>()
        val successCaptor = argumentCaptor<() -> Unit>()
        val releaseCaptor = argumentCaptor<() -> Unit>()

        Mockito.doAnswer { invocation ->
            val success = invocation.getArgument<() -> Unit>(1)
            val release = invocation.getArgument<() -> Unit>(2)
            success.invoke()
            release.invoke()
            null
        }.`when`(faceDetectionManager).processImageForSmile(Mockito.any(), Mockito.any(), Mockito.any())

        // when
        analyzer.analyze(imageProxy)

        // then
        verify(faceDetectionManager).processImageForSmile(Mockito.any(), Mockito.any(), Mockito.any())
        verify(smileListener).smileDetected(image, 90)
        verify(imageProxy).close()
    }

    @Test
    fun `analyze does nothing when mediaImage is null`() {
        whenever(imageProxy.image).thenReturn(null)

        analyzer.analyze(imageProxy)

        // face detection should not be called, nor smile detected nor close
        Mockito.verify(faceDetectionManager, Mockito.never()).processImageForSmile(Mockito.any(), Mockito.any(), Mockito.any())
        Mockito.verify(smileListener, Mockito.never()).smileDetected(Mockito.any(), Mockito.anyInt())
        Mockito.verify(imageProxy, Mockito.never()).close()
    }

}