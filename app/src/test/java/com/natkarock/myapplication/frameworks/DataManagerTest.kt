package com.natkarock.myapplication.frameworks

import android.content.SharedPreferences
import androidx.core.content.edit
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.ArgumentCaptor
import org.mockito.MockitoAnnotations
import org.mockito.Captor
import org.mockito.Mock

class DataManagerTest {
    @Mock
    private lateinit var sharedPreferences: SharedPreferences

    @Mock
    private lateinit var editor: SharedPreferences.Editor

    private lateinit var dataManager: DataManager

    @Before
    fun setUp() {
        MockitoAnnotations.initMocks(this)
        // Мокаем editor()
        `when`(sharedPreferences.edit(any())).thenAnswer { invocation ->
            val block = invocation.arguments[0] as (SharedPreferences.Editor.() -> Unit)
            block.invoke(editor)
            editor
        }
        // На случай прямого вызова edit() без lambda
        `when`(sharedPreferences.edit()).thenReturn(editor)
        dataManager = DataManager(sharedPreferences)
    }

    @Test
    fun `when smileCount is get and preference exists, value is returned`() {
        `when`(sharedPreferences.getInt(eq("SMILE_COUNT"), anyInt())).thenReturn(5)
        val count = dataManager.smileCount
        assertEquals(5, count)
        verify(sharedPreferences).getInt("SMILE_COUNT", 0)
    }

    @Test
    fun `when smileCount is get and preference does not exist, default is returned`() {
        `when`(sharedPreferences.getInt(eq("SMILE_COUNT"), anyInt())).thenReturn(0)
        val count = dataManager.smileCount
        assertEquals(0, count)
        verify(sharedPreferences).getInt("SMILE_COUNT", 0)
    }

    @Test
    fun `when smileCount is set, value is saved to preferences`() {
        `when`(editor.putInt(anyString(), anyInt())).thenReturn(editor)
        dataManager.smileCount = 42
        verify(editor).putInt("SMILE_COUNT", 42)
    }
}
