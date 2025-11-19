package com.natkarock.myapplication.frameworks.faceDetection

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetector
import com.google.android.gms.tasks.Task
import com.natkarock.myapplication.frameworks.FaceDetectionManagerImpl
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals

class FaceDetectionManagerImplTest {
    private lateinit var faceDetector: FaceDetector
    private lateinit var faceDetectionManager: FaceDetectionManagerImpl
    private lateinit var image: InputImage

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        faceDetector = mock()
        faceDetectionManager = FaceDetectionManagerImpl(faceDetector)
        image = mock()
    }

    // Helper for mocking ML Kit Task
    private fun <T> mockFaceTask(
        successResult: T? = null,
        fail: Boolean = false,
        cancelled: Boolean = false
    ): Task<T> {
        // Use com.google.android.gms.tasks.Task<T> mock
        val task = mock<Task<T>>()
        val captorSuccess = argumentCaptor<(T) -> Unit>()
        val captorFailure = argumentCaptor<(Exception) -> Unit>()
        val captorCanceled = argumentCaptor<() -> Unit>()
        val captorComplete = argumentCaptor<() -> Unit>()

        whenever(task.addOnSuccessListener(captorSuccess.capture())).thenReturn(task)
        whenever(task.addOnFailureListener(captorFailure.capture())).thenReturn(task)
        whenever(task.addOnCanceledListener(captorCanceled.capture())).thenReturn(task)
        whenever(task.addOnCompleteListener(captorComplete.capture())).thenReturn(task)

        // Firing event, simulating MLKit callbacks
        if (successResult != null && !fail && !cancelled) {
            // Success path
            doAnswer {
                captorSuccess.lastValue(successResult)
                task
            }.`when`(task).addOnSuccessListener(any())
        }
        if (fail) {
            doAnswer {
                captorFailure.lastValue(Exception("Fail"))
                task
            }.`when`(task).addOnFailureListener(any())
        }
        if (cancelled) {
            doAnswer {
                captorCanceled.lastValue()
                task
            }.`when`(task).addOnCanceledListener(any())
        }
        // Always fire onComplete
        doAnswer {
            captorComplete.lastValue()
            task
        }.`when`(task).addOnCompleteListener(any())

        return task
    }

    @Test
    fun `processImageForSmile - empty faces triggers release`() {
        var successCalled = false
        var releaseCalled = 0
        val task = mockFaceTask(successResult = emptyList<Face>())
        whenever(faceDetector.process(image)).thenReturn(task)

        faceDetectionManager.processImageForSmile(image,
            success = { successCalled = true },
            release = { releaseCalled += 1 }
        )

        assertFalse(successCalled)
        assertEquals(1, releaseCalled)
    }

    @Test
    fun `processImageForSmile - smiling face triggers success and release`() {
        var successCalled = 0
        var releaseCalled = 0
        val face = mock<Face>()
        whenever(face.smilingProbability).thenReturn(0.95f)
        val task = mockFaceTask(successResult = listOf(face))
        whenever(faceDetector.process(image)).thenReturn(task)

        faceDetectionManager.processImageForSmile(image,
            success = { successCalled += 1 },
            release = { releaseCalled += 1 }
        )
        // success только 1 раз (за одну улыбку)
        assertEquals(1, successCalled)
        // release вызывается после success, тк onComplete всегда вызывается
        assertTrue(releaseCalled > 0)
    }

    @Test
    fun `processImageForSmile - face without smile triggers only release`() {
        var successCalled = 0
        var releaseCalled = 0
        val face = mock<Face>()
        whenever(face.smilingProbability).thenReturn(0.1f)
        val task = mockFaceTask(successResult = listOf(face))
        whenever(faceDetector.process(image)).thenReturn(task)

        faceDetectionManager.processImageForSmile(image,
            success = { successCalled += 1 },
            release = { releaseCalled += 1 }
        )
        assertEquals(0, successCalled)
        assertTrue(releaseCalled > 0)
    }

    @Test
    fun `processImageForSmile - smilingProbability is null triggers only release`() {
        var successCalled = 0
        var releaseCalled = 0
        val face = mock<Face>()
        whenever(face.smilingProbability).thenReturn(null)
        val task = mockFaceTask(successResult = listOf(face))
        whenever(faceDetector.process(image)).thenReturn(task)

        faceDetectionManager.processImageForSmile(image,
            success = { successCalled += 1 },
            release = { releaseCalled += 1 }
        )
        assertEquals(0, successCalled)
        assertTrue(releaseCalled > 0)
    }

    @Test
    fun `processImageForSmile - error triggers only release`() {
        var successCalled = 0
        var releaseCalled = 0
        val task = mockFaceTask(fail = true)
        whenever(faceDetector.process(image)).thenReturn(task)

        faceDetectionManager.processImageForSmile(image,
            success = { successCalled += 1 },
            release = { releaseCalled += 1 }
        )
        assertEquals(0, successCalled)
        assertTrue(releaseCalled > 0)
    }

    @Test
    fun `processImageForSmile - canceled triggers only release`() {
        var successCalled = 0
        var releaseCalled = 0
        val task = mockFaceTask(cancelled = true)
        whenever(faceDetector.process(image)).thenReturn(task)

        faceDetectionManager.processImageForSmile(image,
            success = { successCalled += 1 },
            release = { releaseCalled += 1 }
        )
        assertEquals(0, successCalled)
        assertTrue(releaseCalled > 0)
    }
}