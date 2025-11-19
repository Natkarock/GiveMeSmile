package com.natkarock.myapplication.frameworks

import android.content.SharedPreferences
import androidx.core.content.edit
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations

class DataManagerTest {
    @Mock
    private lateinit var preferences: SharedPreferences
    @Mock
    private lateinit var editor: SharedPreferences.Editor

    private lateinit var dataManager: DataManager

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        `when`(preferences.edit()).thenReturn(editor)
        `when`(editor.putInt(anyString(), anyInt())).thenReturn(editor)
        dataManager = DataManager(preferences)
    }

    @Test
    fun `get smileCount returns value from preferences`() {
        `when`(preferences.getInt(eq("SMILE_COUNT"), anyInt())).thenReturn(5)
        val result = dataManager.smileCount
        assertEquals(5, result)
        verify(preferences).getInt("SMILE_COUNT", 0)
    }

    @Test
    fun `get smileCount returns default when key missing`() {
        `when`(preferences.getInt(eq("SMILE_COUNT"), anyInt())).thenReturn(0)
        val result = dataManager.smileCount
        assertEquals(0, result)
    }

    @Test
    fun `set smileCount updates preferences`() {
        dataManager.smileCount = 7
        verify(editor).putInt("SMILE_COUNT", 7)
        verify(editor).apply()
    }
}
