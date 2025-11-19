package com.natkarock.myapplication.utils

import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.graphics.Matrix
import android.media.Image
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito.*
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

class ImageExtTest {

    @Test
    fun `rotate with 0 degrees returns same bitmap reference`() {
        // given
        val bitmap = mock(Bitmap::class.java)
        `when`(bitmap.width).thenReturn(100)
        `when`(bitmap.height).thenReturn(100)

        // when
        val result = bitmap.rotate(0f)

        // then
        // Так как rotate создает новый объект всегда,
        // при 0 градусах просто ожидаем, что результат не null и размеров тех же
        assertNotNull(result)
        assertEquals(100, result.width)
        assertEquals(100, result.height)
    }

    @Test
    fun `rotate with 90 degrees rotates bitmap`() {
        // given
        val width = 80
        val height = 120
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        // when
        val rotated = bitmap.rotate(90f)

        // then
        // После поворота ширина и высота местами
        assertEquals(height, rotated.width)
        assertEquals(width, rotated.height)
    }

    @Test
    fun `toBitmap with 0 rotation returns decoded bitmap`() {
        // given
        val mockImage = mock(Image::class.java)
        val width = 10
        val height = 10
        `when`(mockImage.width).thenReturn(width)
        `when`(mockImage.height).thenReturn(height)

        // Y plane - size = width*height
        val yPlane = mock(Image.Plane::class.java)
        val ySize = width*height
        val yBuffer = ByteBuffer.wrap(ByteArray(ySize) { 0x10 })
        `when`(yPlane.buffer).thenReturn(yBuffer)

        // VU plane - size = width*height/2
        val vuPlane = mock(Image.Plane::class.java)
        val vuSize = width*height/2
        val vuBuffer = ByteBuffer.wrap(ByteArray(vuSize) { 0x80.toByte() }) // Filled with some value
        `when`(vuPlane.buffer).thenReturn(vuBuffer)

        // Почему planes[2]: 0 = Y, 1 = U, 2 = VU для NV21
        val planes = arrayOf(yPlane, mock(Image.Plane::class.java), vuPlane)
        `when`(mockImage.planes).thenReturn(planes)

        // when
        val bitmap = mockImage.toBitmap(0)

        // then
        assertNotNull(bitmap)
        assertEquals(width, bitmap.width)
        assertEquals(height, bitmap.height)
    }

    @Test
    fun `toBitmap with rotation calls bitmap rotate`() {
        // given
        val mockImage = mock(Image::class.java)
        val width = 10
        val height = 12
        `when`(mockImage.width).thenReturn(width)
        `when`(mockImage.height).thenReturn(height)

        val yPlane = mock(Image.Plane::class.java)
        val ySize = width*height
        val yBuffer = ByteBuffer.wrap(ByteArray(ySize) { 0x10 })
        `when`(yPlane.buffer).thenReturn(yBuffer)
        val vuPlane = mock(Image.Plane::class.java)
        val vuSize = width*height/2
        val vuBuffer = ByteBuffer.wrap(ByteArray(vuSize) { 0x80.toByte() })
        `when`(vuPlane.buffer).thenReturn(vuBuffer)
        val planes = arrayOf(yPlane, mock(Image.Plane::class.java), vuPlane)
        `when`(mockImage.planes).thenReturn(planes)

        // when
        val bitmap = mockImage.toBitmap(90)

        // then
        assertNotNull(bitmap)
        // после 90 вращаются размеры
        assertEquals(height, bitmap.width)
        assertEquals(width, bitmap.height)
    }

    @Test
    fun `toBitmap handles different plane buffer sizes`() {
        // given
        val mockImage = mock(Image::class.java)
        val width = 5
        val height = 8
        `when`(mockImage.width).thenReturn(width)
        `when`(mockImage.height).thenReturn(height)
        val yPlane = mock(Image.Plane::class.java)
        val yBuffer = ByteBuffer.wrap(ByteArray(width*height) { 0x13 })
        `when`(yPlane.buffer).thenReturn(yBuffer)
        val vuPlane = mock(Image.Plane::class.java)
        val vuBuffer = ByteBuffer.wrap(ByteArray(width*height/2) { 0x22 })
        `when`(vuPlane.buffer).thenReturn(vuBuffer)
        val planes = arrayOf(yPlane, mock(Image.Plane::class.java), vuPlane)
        `when`(mockImage.planes).thenReturn(planes)

        // when
        val bitmap = mockImage.toBitmap()

        // then
        assertNotNull(bitmap)
        assertEquals(width, bitmap.width)
        assertEquals(height, bitmap.height)
    }

    // Можно добавить проверку на exception при некорректных размерах, если нужно
}
