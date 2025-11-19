package com.natkarock.myapplication.frameworks.faceDetection

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetector
import com.google.android.gms.tasks.OnCanceledListener
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.natkarock.myapplication.frameworks.FaceDetectionManagerImpl
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.*
import org.junit.Before
import org.mockito.ArgumentCaptor
import org.mockito.Captor
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FaceDetectionManagerImplTest {

    @Mock lateinit var faceDetector: FaceDetector
    @Mock lateinit var mockTask: Task<List<Face>>
    @Mock lateinit var inputImage: InputImage
    @Captor lateinit var successCaptor: ArgumentCaptor<OnSuccessListener<List<Face>>>
    @Captor lateinit var failureCaptor: ArgumentCaptor<OnFailureListener>
    @Captor lateinit var canceledCaptor: ArgumentCaptor<OnCanceledListener>
    @Captor lateinit var completeCaptor: ArgumentCaptor<OnCompleteListener<List<Face>>>

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        successCaptor = ArgumentCaptor.forClass(OnSuccessListener::class.java as Class<OnSuccessListener<List<Face>>>)
        failureCaptor = ArgumentCaptor.forClass(OnFailureListener::class.java)
        canceledCaptor = ArgumentCaptor.forClass(OnCanceledListener::class.java)
        completeCaptor = ArgumentCaptor.forClass(OnCompleteListener::class.java as Class<OnCompleteListener<List<Face>>>)
    }

    private fun createManager(): FaceDetectionManagerImpl {
        whenever(faceDetector.process(any())).thenReturn(mockTask)
        return FaceDetectionManagerImpl(faceDetector)
    }

    @Test
    fun `when faces is empty then release is invoked`() {
        val manager = createManager()
        val release = mock<() -> Unit>()
        val success = mock<() -> Unit>()

        manager.processImageForSmile(inputImage, success, release)

        argumentCaptor<OnSuccessListener<List<Face>>>().apply {
            verify(mockTask).addOnSuccessListener(capture())
            // Симулируем успех: faces = пустой список
            firstValue.onSuccess(emptyList())
        }

        verify(release).invoke()
        verify(success, never()).invoke()
    }

    @Test
    fun `when face has smilingProbability over threshold success is invoked`() {
        val manager = createManager()
        val face = mock<Face> {
            on { smilingProbability } doReturn 0.95f
        }
        val release = mock<() -> Unit>()
        val success = mock<() -> Unit>()

        manager.processImageForSmile(inputImage, success, release)

        argumentCaptor<OnSuccessListener<List<Face>>>().apply {
            verify(mockTask).addOnSuccessListener(capture())
            firstValue.onSuccess(listOf(face))
        }

        verify(success).invoke()
        // В оригинальной логике на каждый face вызывается release, если не success. Здесь только success. Release не вызывается.
    }

    @Test
    fun `when face has smilingProbability below threshold release is invoked`() {
        val manager = createManager()
        val face = mock<Face> {
            on { smilingProbability } doReturn 0.5f
        }
        val release = mock<() -> Unit>()
        val success = mock<() -> Unit>()

        manager.processImageForSmile(inputImage, success, release)

        argumentCaptor<OnSuccessListener<List<Face>>>().apply {
            verify(mockTask).addOnSuccessListener(capture())
            firstValue.onSuccess(listOf(face))
        }

        verify(release).invoke()
        verify(success, never()).invoke()
    }

    @Test
    fun `when face has null smilingProbability release is invoked`() {
        val manager = createManager()
        val face = mock<Face> {
            on { smilingProbability } doReturn null
        }
        val release = mock<() -> Unit>()
        val success = mock<() -> Unit>()

        manager.processImageForSmile(inputImage, success, release)

        argumentCaptor<OnSuccessListener<List<Face>>>().apply {
            verify(mockTask).addOnSuccessListener(capture())
            firstValue.onSuccess(listOf(face))
        }

        verify(release).invoke()
        verify(success, never()).invoke()
    }

    @Test
    fun `onFailureListener triggers release`() {
        val manager = createManager()
        val release = mock<() -> Unit>()
        val success = mock<() -> Unit>()

        manager.processImageForSmile(inputImage, success, release)

        argumentCaptor<OnFailureListener>().apply {
            verify(mockTask).addOnFailureListener(capture())
            firstValue.onFailure(Exception("fail"))
        }

        verify(release).invoke()
        verify(success, never()).invoke()
    }

    @Test
    fun `onCanceledListener triggers release`() {
        val manager = createManager()
        val release = mock<() -> Unit>()
        val success = mock<() -> Unit>()

        manager.processImageForSmile(inputImage, success, release)

        argumentCaptor<OnCanceledListener>().apply {
            verify(mockTask).addOnCanceledListener(capture())
            firstValue.onCanceled()
        }

        verify(release).invoke()
        verify(success, never()).invoke()
    }

    @Test
    fun `onCompleteListener triggers release`() {
        val manager = createManager()
        val release = mock<() -> Unit>()
        val success = mock<() -> Unit>()

        manager.processImageForSmile(inputImage, success, release)

        argumentCaptor<OnCompleteListener<List<Face>>>().apply {
            verify(mockTask).addOnCompleteListener(capture())
            // Передаём Task<List<Face>>, можно просто вызвать
            firstValue.onComplete(mockTask)
        }

        verify(release).invoke()
        verify(success, never()).invoke()
    }
}
