package com.natkarock.myapplication.frameworks.faceDetection

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetector
import com.google.android.gms.tasks.OnCanceledListener
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import com.natkarock.myapplication.frameworks.FaceDetectionManagerImpl
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

@Suppress("UNCHECKED_CAST")
class FaceDetectionManagerImplTest {
    @Mock
    private lateinit var mockFaceDetector: FaceDetector
    @Mock
    private lateinit var mockImage: InputImage

    private lateinit var manager: FaceDetectionManagerImpl

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        manager = FaceDetectionManagerImpl(mockFaceDetector)
    }

    @Test
    fun `success listener called when face has smile`() {
        val faceWithSmile = Mockito.mock(Face::class.java)
        Mockito.`when`(faceWithSmile.smilingProbability).thenReturn(0.95f)
        val faces = listOf(faceWithSmile)
        val task = FakeTask<List<Face>>()
        Mockito.`when`(mockFaceDetector.process(mockImage)).thenReturn(task)

        var successCalled = false
        var releaseCalled = false
        manager.processImageForSmile(mockImage, { successCalled = true }, { releaseCalled = true })

        // Simulate success
        task.simulateSuccess(faces)
        assertTrue(successCalled)
        assertTrue(releaseCalled) // because addOnCompleteListener also triggers
    }

    @Test
    fun `release called when face does not have smile`() {
        val faceNoSmile = Mockito.mock(Face::class.java)
        Mockito.`when`(faceNoSmile.smilingProbability).thenReturn(0.4f)
        val faces = listOf(faceNoSmile)
        val task = FakeTask<List<Face>>()
        Mockito.`when`(mockFaceDetector.process(mockImage)).thenReturn(task)

        var successCalled = false
        var releaseCalled = false
        manager.processImageForSmile(mockImage, { successCalled = true }, { releaseCalled = true })

        task.simulateSuccess(faces)
        assertFalse(successCalled)
        assertTrue(releaseCalled)
    }

    @Test
    fun `release called when faces is empty`() {
        val faces = emptyList<Face>()
        val task = FakeTask<List<Face>>()
        Mockito.`when`(mockFaceDetector.process(mockImage)).thenReturn(task)

        var successCalled = false
        var releaseCalled = false
        manager.processImageForSmile(mockImage, { successCalled = true }, { releaseCalled = true })

        task.simulateSuccess(faces)
        assertFalse(successCalled)
        assertTrue(releaseCalled)
    }

    @Test
    fun `release called on process failure`() {
        val task = FakeTask<List<Face>>()
        Mockito.`when`(mockFaceDetector.process(mockImage)).thenReturn(task)

        var successCalled = false
        var releaseCalled = false
        manager.processImageForSmile(mockImage, { successCalled = true }, { releaseCalled = true })

        task.simulateFailure(RuntimeException("fail"))
        assertFalse(successCalled)
        assertTrue(releaseCalled)
    }

    @Test
    fun `release called on process canceled`() {
        val task = FakeTask<List<Face>>()
        Mockito.`when`(mockFaceDetector.process(mockImage)).thenReturn(task)

        var successCalled = false
        var releaseCalled = false
        manager.processImageForSmile(mockImage, { successCalled = true }, { releaseCalled = true })

        task.simulateCanceled()
        assertFalse(successCalled)
        assertTrue(releaseCalled)
    }

    @Test
    fun `isFaceHaveSmile returns true if probability is over 0_9`() {
        val face = Mockito.mock(Face::class.java)
        Mockito.`when`(face.smilingProbability).thenReturn(0.95f)
        val method = FaceDetectionManagerImpl::class.java.getDeclaredMethod("isFaceHaveSmile", Face::class.java)
        method.isAccessible = true
        val result = method.invoke(manager, face) as Boolean
        assertTrue(result)
    }

    @Test
    fun `isFaceHaveSmile returns false if probability is null or below`() {
        val face1 = Mockito.mock(Face::class.java)
        Mockito.`when`(face1.smilingProbability).thenReturn(null)
        val face2 = Mockito.mock(Face::class.java)
        Mockito.`when`(face2.smilingProbability).thenReturn(0.2f)
        val method = FaceDetectionManagerImpl::class.java.getDeclaredMethod("isFaceHaveSmile", Face::class.java)
        method.isAccessible = true
        val res1 = method.invoke(manager, face1) as Boolean
        val res2 = method.invoke(manager, face2) as Boolean
        assertFalse(res1)
        assertFalse(res2)
    }
}

/**
 * Simple fake for Task API for callbacks simulation.
 */
class FakeTask<T> : Task<T>() {
    private var successListener: OnSuccessListener<T>? = null
    private var failureListener: OnFailureListener? = null
    private var canceledListener: OnCanceledListener? = null
    private var completeListener: OnCompleteListener<T>? = null
    override fun addOnSuccessListener(listener: OnSuccessListener<T>): Task<T> {
        this.successListener = listener
        return this
    }
    override fun addOnFailureListener(listener: OnFailureListener): Task<T> {
        this.failureListener = listener
        return this
    }
    override fun addOnCanceledListener(listener: OnCanceledListener): Task<T> {
        this.canceledListener = listener
        return this
    }
    override fun addOnCompleteListener(listener: OnCompleteListener<T>): Task<T> {
        this.completeListener = listener
        return this
    }
    // --- Not needed methods are no-op: ---
    override fun isComplete(): Boolean = false
    override fun isSuccessful(): Boolean = false
    override fun isCanceled(): Boolean = false
    override fun getResult(): T { throw NotImplementedError() }
    override fun <X : Throwable?> getResult(p0: Class<X>): T { throw NotImplementedError() }
    override fun getException(): Exception? = null
    override fun addOnSuccessListener(p0: android.os.Handler, p1: OnSuccessListener<T>) = this
    override fun addOnSuccessListener(p0: java.util.concurrent.Executor, p1: OnSuccessListener<T>) = this
    override fun addOnFailureListener(p0: java.util.concurrent.Executor, p1: OnFailureListener) = this
    override fun addOnCanceledListener(p0: java.util.concurrent.Executor, p1: OnCanceledListener) = this
    override fun addOnCompleteListener(p0: java.util.concurrent.Executor, p1: OnCompleteListener<T>) = this

    fun simulateSuccess(value: T) {
        successListener?.onSuccess(value)
        completeListener?.onComplete(this)
    }
    fun simulateFailure(e: Exception) {
        failureListener?.onFailure(e)
        completeListener?.onComplete(this)
    }
    fun simulateCanceled() {
        canceledListener?.onCanceled()
        completeListener?.onComplete(this)
    }
}
