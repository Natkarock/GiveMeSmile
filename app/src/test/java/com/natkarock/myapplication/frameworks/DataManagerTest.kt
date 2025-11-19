package com.natkarock.myapplication.frameworks

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.*
import androidx.core.content.edit

class DataManagerTest {
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor
    private lateinit var dataManager: DataManager

    @Before
    fun setUp() {
        sharedPreferences = mock(SharedPreferences::class.java)
        editor = mock(SharedPreferences.Editor::class.java)
        // Мокаем editor.edit {} -- реализация через return this
        `when`(sharedPreferences.edit()).thenReturn(editor)
        `when`(editor.putInt(anyString(), anyInt())).thenReturn(editor)
        dataManager = DataManager(sharedPreferences)
    }

    @Test
    fun `smileCount returns stored value`() {
        `when`(sharedPreferences.getInt(eq("SMILE_COUNT"), anyInt())).thenReturn(42)
        val result = dataManager.smileCount
        assertEquals(42, result)
        verify(sharedPreferences).getInt(eq("SMILE_COUNT"), eq(0))
    }

    @Test
    fun `smileCount returns default when not present`() {
        `when`(sharedPreferences.getInt(eq("SMILE_COUNT"), anyInt())).thenReturn(0)
        val result = dataManager.smileCount
        assertEquals(0, result)
        verify(sharedPreferences).getInt(eq("SMILE_COUNT"), eq(0))
    }

    @Test
    fun `smileCount set stores value`() {
        dataManager.smileCount = 7
        verify(editor).putInt(eq("SMILE_COUNT"), eq(7))
        verify(editor).apply()
    }
}
