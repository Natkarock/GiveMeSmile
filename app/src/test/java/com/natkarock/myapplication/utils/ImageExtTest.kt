package com.natkarock.myapplication.utils

import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.media.Image
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

class ImageExtTest {

    @Test
    fun `rotate returns the same bitmap for 0 degrees`() {
        val width = 4
        val height = 4
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val rotated = bitmap.rotate(0f)
        // The content is not guaranteed by equals, but getWidth/getHeight are
        assertEquals(width, rotated.width)
        assertEquals(height, rotated.height)
    }

    @Test
    fun `rotate returns a bitmap with swapped axes for 90 degrees`() {
        val width = 2
        val height = 3
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val rotated = bitmap.rotate(90f)
        // After 90 deg rotation, width and height are swapped
        assertEquals(height, rotated.width)
        assertEquals(width, rotated.height)
    }

    @Test
    fun `toBitmap returns a bitmap from mock Image with 0 rotation`() {
        // Mocks the Android Image with NV21 YUV 2x2 data
        val y = byteArrayOf(0, 0, 0, 0) // 2x2
        val vu = byteArrayOf(-128, -128) // minimal VU, not real values but enough for small YUV
        val mockPlaneY = Mockito.mock(Image.Plane::class.java)
        val mockPlaneVU = Mockito.mock(Image.Plane::class.java)
        Mockito.`when`(mockPlaneY.buffer).thenReturn(ByteBuffer.wrap(y))
        Mockito.`when`(mockPlaneVU.buffer).thenReturn(ByteBuffer.wrap(vu))

        val mockImage = Mockito.mock(Image::class.java)
        Mockito.`when`(mockImage.width).thenReturn(2)
        Mockito.`when`(mockImage.height).thenReturn(2)
        val planes = arrayOfNulls<Image.Plane>(3)
        planes[0] = mockPlaneY
        planes[2] = mockPlaneVU
        Mockito.`when`(mockImage.planes).thenReturn(arrayOf(mockPlaneY, Mockito.mock(Image.Plane::class.java), mockPlaneVU))

        val bitmap = mockImage.toBitmap(0)
        assertNotNull(bitmap)
        assertEquals(2, bitmap.width)
        assertEquals(2, bitmap.height)
    }

    @Test
    fun `toBitmap returns a rotated bitmap for nonzero rotation`() {
        val y = byteArrayOf(10, 20, 30, 40) // Y for 2x2
        val vu = byteArrayOf(-128, -128) // minimal VU
        val mockPlaneY = Mockito.mock(Image.Plane::class.java)
        val mockPlaneVU = Mockito.mock(Image.Plane::class.java)
        Mockito.`when`(mockPlaneY.buffer).thenReturn(ByteBuffer.wrap(y))
        Mockito.`when`(mockPlaneVU.buffer).thenReturn(ByteBuffer.wrap(vu))
        val mockImage = Mockito.mock(Image::class.java)
        Mockito.`when`(mockImage.width).thenReturn(2)
        Mockito.`when`(mockImage.height).thenReturn(2)
        Mockito.`when`(mockImage.planes).thenReturn(arrayOf(mockPlaneY, Mockito.mock(Image.Plane::class.java), mockPlaneVU))
        val bitmap = mockImage.toBitmap(90)
        // After 90 deg rotation 2x2 remains 2x2
        assertNotNull(bitmap)
        assertEquals(2, bitmap.width)
        assertEquals(2, bitmap.height)
    }
}
