package com.javiervav.librarycatalog.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals

class TestInfrastructureTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `main dispatcher rule replaces Dispatchers Main`() = runTest {
        var value = 0
        launch(Dispatchers.Main) { value = 1 }
        assertEquals(1, value)
    }
}
