package com.natkarock.myapplication.frameworks

import android.content.SharedPreferences
import android.content.SharedPreferences.Editor
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyString
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DataManagerTest {
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var editor: Editor
    private lateinit var dataManager: DataManager

    @Before
    fun setUp() {
        sharedPreferences = mock()
        editor = mock()
        // AndroidX edit(lambda) вызывает .putInt внутри editor и затем .apply()
        whenever(sharedPreferences.edit(any())).thenAnswer { invocation ->
            val action = invocation.arguments[0] as Editor.() -> Unit
            action.invoke(editor)
            editor
        }
        whenever(sharedPreferences.edit()).thenReturn(editor)
        whenever(editor.putInt(anyString(), anyInt())).thenReturn(editor)
        // .apply() ничего не возвращает
        whenever(editor.apply()).then{}

        dataManager = DataManager(sharedPreferences)
    }

    @Test
    fun `getter returns stored value if present`() {
        whenever(sharedPreferences.getInt("SMILE_COUNT", 0)).thenReturn(42)
        assertEquals(42, dataManager.smileCount)
        verify(sharedPreferences).getInt("SMILE_COUNT", 0)
    }

    @Test
    fun `getter returns default if not present`() {
        whenever(sharedPreferences.getInt("SMILE_COUNT", 0)).thenReturn(0)
        assertEquals(0, dataManager.smileCount)
        verify(sharedPreferences).getInt("SMILE_COUNT", 0)
    }

    @Test
    fun `setter updates value in preferences`() {
        dataManager.smileCount = 10
        verify(editor).putInt(eq("SMILE_COUNT"), eq(10))
        verify(editor).apply()
    }
}
