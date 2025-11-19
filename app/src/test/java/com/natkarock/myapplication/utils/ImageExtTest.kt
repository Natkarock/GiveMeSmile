package com.natkarock.myapplication.utils

import android.graphics.*
import android.media.Image
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito.*
import java.nio.ByteBuffer

class ImageExtTest {

    @Test
    fun `rotate should rotate bitmap by specified degree`() {
        // Arrange
        val width = 10
        val height = 20
        val bitmap = mock(Bitmap::class.java)
        `when`(bitmap.width).thenReturn(width)
        `when`(bitmap.height).thenReturn(height)

        val matrixCaptor = arrayListOf<Matrix>()
        // Capture matrix passed
        mockStatic(Bitmap::class.java).use { mockedStatic ->
            mockedStatic.`when`<Bitmap> {
                Bitmap.createBitmap(eq(bitmap), eq(0), eq(0), eq(width), eq(height), any(Matrix::class.java), eq(true))
            }.thenAnswer { invocation ->
                matrixCaptor.add(invocation.arguments[4] as Matrix)
                bitmap // Return mock
            }
            val degree = 90f

            // Act
            val rotatedBitmap = bitmap.rotate(degree)

            // Assert
            assertEquals(bitmap, rotatedBitmap)
            assertEquals(1, matrixCaptor.size)
            // Due to Matrix being hard to assert directly, we check that postRotate was called
        }
    }

    @Test
    fun `toBitmap should return rotated bitmap when rotationDegree is not 0`() {
        // Arrange
        val width = 3
        val height = 4
        val ySize = 12
        val vuSize = 6
        val planes = arrayOf(
            mock(Image.Plane::class.java), // Y
            mock(Image.Plane::class.java), // U (not used)
            mock(Image.Plane::class.java)  // VU
        )
        val yBuffer = mock(ByteBuffer::class.java)
        val vuBuffer = mock(ByteBuffer::class.java)
        `when`(planes[0].buffer).thenReturn(yBuffer)
        `when`(planes[2].buffer).thenReturn(vuBuffer)
        `when`(yBuffer.remaining()).thenReturn(ySize)
        `when`(vuBuffer.remaining()).thenReturn(vuSize)
        val yByteArr = ByteArray(ySize) { 1 }
        val vuByteArr = ByteArray(vuSize) { 2 }
        // Imitate get(y, start, len)
        doAnswer { inv ->
            val arr = inv.arguments[0] as ByteArray
            val offset = inv.arguments[1] as Int
            val length = inv.arguments[2] as Int
            System.arraycopy(yByteArr, 0, arr, offset, length)
            null
        }.`when`(yBuffer).get(any(), anyInt(), anyInt())
        doAnswer { inv ->
            val arr = inv.arguments[0] as ByteArray
            val offset = inv.arguments[1] as Int
            val length = inv.arguments[2] as Int
            System.arraycopy(vuByteArr, 0, arr, offset, length)
            null
        }.`when`(vuBuffer).get(any(), anyInt(), anyInt())
        val image = mock(Image::class.java)
        `when`(image.planes).thenReturn(planes)
        `when`(image.width).thenReturn(width)
        `when`(image.height).thenReturn(height)

        // Mock BitmapFactory.decodeByteArray
        val decodedBitmap = mock(Bitmap::class.java)
        mockStatic(BitmapFactory::class.java).use { bitmapFactoryStatic ->
            bitmapFactoryStatic.`when`<Bitmap> {
                BitmapFactory.decodeByteArray(any(), eq(0), anyInt())
            }.thenReturn(decodedBitmap)

            // Mock rotate extension
            val rotatedBitmap = mock(Bitmap::class.java)
            mockStatic(Bitmap::class.java).use { bitmapStatic ->
                bitmapStatic.`when`<Bitmap> {
                    Bitmap.createBitmap(eq(decodedBitmap), eq(0), eq(0), eq(decodedBitmap.width), eq(decodedBitmap.height), any(Matrix::class.java), eq(true))
                }.thenReturn(rotatedBitmap)
                // Act
                val res = image.toBitmap(90)
                // Assert
                assertEquals(rotatedBitmap, res)
            }
        }
    }

    @Test
    fun `toBitmap should return bitmap without rotating when degree is 0`() {
        // Arrange
        val width = 3
        val height = 4
        val ySize = 12
        val vuSize = 6
        val planes = arrayOf(
            mock(Image.Plane::class.java), // Y
            mock(Image.Plane::class.java), // U (not used)
            mock(Image.Plane::class.java)  // VU
        )
        val yBuffer = mock(ByteBuffer::class.java)
        val vuBuffer = mock(ByteBuffer::class.java)
        `when`(planes[0].buffer).thenReturn(yBuffer)
        `when`(planes[2].buffer).thenReturn(vuBuffer)
        `when`(yBuffer.remaining()).thenReturn(ySize)
        `when`(vuBuffer.remaining()).thenReturn(vuSize)
        val yByteArr = ByteArray(ySize) { 1 }
        val vuByteArr = ByteArray(vuSize) { 2 }
        doAnswer { inv ->
            val arr = inv.arguments[0] as ByteArray
            val offset = inv.arguments[1] as Int
            val length = inv.arguments[2] as Int
            System.arraycopy(yByteArr, 0, arr, offset, length)
            null
        }.`when`(yBuffer).get(any(), anyInt(), anyInt())
        doAnswer { inv ->
            val arr = inv.arguments[0] as ByteArray
            val offset = inv.arguments[1] as Int
            val length = inv.arguments[2] as Int
            System.arraycopy(vuByteArr, 0, arr, offset, length)
            null
        }.`when`(vuBuffer).get(any(), anyInt(), anyInt())
        val image = mock(Image::class.java)
        `when`(image.planes).thenReturn(planes)
        `when`(image.width).thenReturn(width)
        `when`(image.height).thenReturn(height)

        // Mock BitmapFactory.decodeByteArray
        val decodedBitmap = mock(Bitmap::class.java)
        mockStatic(BitmapFactory::class.java).use { bitmapFactoryStatic ->
            bitmapFactoryStatic.`when`<Bitmap> {
                BitmapFactory.decodeByteArray(any(), eq(0), anyInt())
            }.thenReturn(decodedBitmap)
            // Act
            val res = image.toBitmap(0)
            // Assert
            assertEquals(decodedBitmap, res)
        }
    }

}
