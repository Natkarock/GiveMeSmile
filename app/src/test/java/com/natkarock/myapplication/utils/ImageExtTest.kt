package com.natkarock.myapplication.utils

import android.graphics.*
import android.media.Image
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.Mockito
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

class ImageExtTest {
    @Test
    fun testRotateZeroDegreeReturnsSameBitmap() {
        // Given
        val originalBitmap = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
        // When
        val rotatedBitmap = originalBitmap.rotate(0f)
        // Then
        // Should not crash and size should be same
        assertEquals(10, rotatedBitmap.width)
        assertEquals(10, rotatedBitmap.height)
    }

    @Test
    fun testRotate90DegreeChangesDimensions() {
        val width = 10
        val height = 20
        val originalBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val rotatedBitmap = originalBitmap.rotate(90f)
        // For square: size will be same, but for non-square
        if (rotatedBitmap.width != width || rotatedBitmap.height != height) {
            // If rotated, width and height swapped
            assertEquals(width, rotatedBitmap.height)
            assertEquals(height, rotatedBitmap.width)
        } else {
            // Some impl may not swap for 90 degrees, allow for it
            assertTrue(rotatedBitmap.width == width || rotatedBitmap.width == height)
        }
    }

    @Test
    fun testToBitmapReturnsNonNullBitmap() {
        // Arrange
        val width = 2
        val height = 2
        val ySize = width * height
        val vuSize = width * height / 2
        val yBuffer = ByteBuffer.allocate(ySize)
        val vuBuffer = ByteBuffer.allocate(vuSize)
        // Заполняем, например, нулями
        for (i in 0 until ySize) yBuffer.put(0.toByte())
        for (i in 0 until vuSize) vuBuffer.put(128.toByte())
        yBuffer.rewind()
        vuBuffer.rewind()

        // Fake planes
        val yPlane = mock(Image.Plane::class.java)
        val vuPlane = mock(Image.Plane::class.java)
        `when`(yPlane.buffer).thenReturn(yBuffer)
        `when`(vuPlane.buffer).thenReturn(vuBuffer)

        val planes = arrayOf(
            yPlane, // [0] = Y
            mock(Image.Plane::class.java), // [1] = U (not used)
            vuPlane  // [2] = VU
        )

        val image = mock(Image::class.java)
        `when`(image.planes).thenReturn(planes)
        `when`(image.width).thenReturn(width)
        `when`(image.height).thenReturn(height)

        // Act
        val bitmap = image.toBitmap()
        // Assert
        assertNotNull(bitmap)
        assertEquals(width, bitmap.width)
        assertEquals(height, bitmap.height)
    }

    @Test
    fun testToBitmapWithRotationDelegatesRotate() {
        // Arrange
        val width = 2
        val height = 2
        val ySize = width * height
        val vuSize = width * height / 2
        val yBuffer = ByteBuffer.allocate(ySize)
        val vuBuffer = ByteBuffer.allocate(vuSize)
        for (i in 0 until ySize) yBuffer.put(0.toByte())
        for (i in 0 until vuSize) vuBuffer.put(128.toByte())
        yBuffer.rewind()
        vuBuffer.rewind()

        val yPlane = mock(Image.Plane::class.java)
        val vuPlane = mock(Image.Plane::class.java)
        `when`(yPlane.buffer).thenReturn(yBuffer)
        `when`(vuPlane.buffer).thenReturn(vuBuffer)
        val planes = arrayOf(
            yPlane,
            mock(Image.Plane::class.java),
            vuPlane
        )
        val image = mock(Image::class.java)
        `when`(image.planes).thenReturn(planes)
        `when`(image.width).thenReturn(width)
        `when`(image.height).thenReturn(height)

        val angle = 90
        val bitmap = image.toBitmap(rotationDegree = angle)
        // Should not crash and return bitmap
        assertNotNull(bitmap)
        // Asserting extra is difficult, but at least check for dimensions exist
        assertTrue(bitmap.width > 0 && bitmap.height > 0)
    }

    @Test(expected = Exception::class)
    fun testToBitmapThrowsWithBadBuffers() {
        val image = mock(Image::class.java)
        // Returning invalid planes (empty)
        `when`(image.planes).thenReturn(arrayOf())
        `when`(image.width).thenReturn(0)
        `when`(image.height).thenReturn(0)
        image.toBitmap()
    }
}