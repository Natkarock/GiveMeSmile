package com.natkarock.myapplication.frameworks.faceDetection

import com.natkarock.myapplication.frameworks.FaceDetectionManagerImpl
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetector
import com.google.android.gms.tasks.Task
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.*
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class FaceDetectionManagerImplTest {

    private lateinit var faceDetector: FaceDetector
    private lateinit var faceDetectionManager: FaceDetectionManagerImpl

    @Before
    fun setUp() {
        faceDetector = mock()
        faceDetectionManager = FaceDetectionManagerImpl(faceDetector)
    }

    @Test
    fun `calls success when smiling face is present`() {
        val image = mock<InputImage>()
        val face = mock<Face>()
        whenever(face.smilingProbability).thenReturn(0.95f)
        val faces = listOf(face)
        val task: Task<List<Face>> = createFakeTaskSuccess(faces)
        whenever(faceDetector.process(image)).thenReturn(task)
        var successCalled = false
        var releaseCalled = false
        faceDetectionManager.processImageForSmile(image, { successCalled = true }, { releaseCalled = true })
        assert(successCalled)
        // releaseCalled идёт после завершения (onComplete). Проверим, что был вызван хотя бы 1 раз
        assert(releaseCalled)
    }

    @Test
    fun `calls release when no faces present`() {
        val image = mock<InputImage>()
        val task: Task<List<Face>> = createFakeTaskSuccess(emptyList())
        whenever(faceDetector.process(image)).thenReturn(task)
        var successCalled = false
        var releaseCalled = false
        faceDetectionManager.processImageForSmile(image, { successCalled = true }, { releaseCalled = true })
        assert(!successCalled)
        assert(releaseCalled)
    }

    @Test
    fun `calls release when face without smile present`() {
        val image = mock<InputImage>()
        val face = mock<Face>()
        whenever(face.smilingProbability).thenReturn(0.5f)
        val faces = listOf(face)
        val task: Task<List<Face>> = createFakeTaskSuccess(faces)
        whenever(faceDetector.process(image)).thenReturn(task)
        var successCalled = false
        var releaseCalled = false
        faceDetectionManager.processImageForSmile(image, { successCalled = true }, { releaseCalled = true })
        assert(!successCalled)
        assert(releaseCalled)
    }

    @Test
    fun `calls release on failure`() {
        val image = mock<InputImage>()
        val task: Task<List<Face>> = createFakeTaskFailure(Exception("failed"))
        whenever(faceDetector.process(image)).thenReturn(task)
        var releaseCalled = false
        faceDetectionManager.processImageForSmile(image, { }, { releaseCalled = true })
        assert(releaseCalled)
    }

    @Test
    fun `calls release on canceled`() {
        val image = mock<InputImage>()
        val task: Task<List<Face>> = createFakeTaskCanceled()
        whenever(faceDetector.process(image)).thenReturn(task)
        var releaseCalled = false
        faceDetectionManager.processImageForSmile(image, { }, { releaseCalled = true })
        assert(releaseCalled)
    }

    @Test
    fun `calls release on complete`() {
        // Even for success, onComplete must be called and release invoked
        val image = mock<InputImage>()
        val face = mock<Face>()
        whenever(face.smilingProbability).thenReturn(1f)
        val faces = listOf(face)
        val task: Task<List<Face>> = createFakeTaskSuccess(faces)
        whenever(faceDetector.process(image)).thenReturn(task)
        var releaseCalled = false
        faceDetectionManager.processImageForSmile(image, { }, { releaseCalled = true })
        assert(releaseCalled)
    }

    // --- helpers to mimic Task chains ---
    private fun <T> createFakeTaskSuccess(result: T): Task<T> {
        return FakeTask(
            isSuccessful = true,
            isCanceled = false,
            result = result,
            exception = null
        )
    }
    private fun <T> createFakeTaskFailure(ex: Exception): Task<T> {
        return FakeTask(
            isSuccessful = false,
            isCanceled = false,
            result = null,
            exception = ex
        )
    }
    private fun <T> createFakeTaskCanceled(): Task<T> {
        return FakeTask(
            isSuccessful = false,
            isCanceled = true,
            result = null,
            exception = null
        )
    }
}

// Простая fake-реализация для Task. Вызывает сразу все listener-ы синхронно.
import com.google.android.gms.tasks.OnCanceledListener
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task

class FakeTask<T>(
    private val isSuccessful: Boolean,
    private val isCanceled: Boolean,
    private val result: T?,
    private val exception: Exception?
) : Task<T>() {
    override fun addOnSuccessListener(listener: OnSuccessListener<in T>): Task<T> {
        if (isSuccessful && result != null) listener.onSuccess(result)
        return this
    }
    override fun addOnFailureListener(listener: OnFailureListener): Task<T> {
        if (!isSuccessful && exception != null) listener.onFailure(exception)
        return this
    }
    override fun addOnCanceledListener(listener: OnCanceledListener): Task<T> {
        if (isCanceled) listener.onCanceled()
        return this
    }
    override fun addOnCompleteListener(listener: OnCompleteListener<T>): Task<T> {
        listener.onComplete(this)
        return this
    }
    override fun isComplete(): Boolean = true
    override fun isSuccessful(): Boolean = isSuccessful
    override fun isCanceled(): Boolean = isCanceled
    override fun getResult(): T = result ?: throw IllegalStateException()
    override fun <X : Throwable?> getResult(p0: Class<X>): T = result ?: throw IllegalStateException()
    override fun getException(): Exception? = exception
    // Остальные override-методы не используются в тестах
}
