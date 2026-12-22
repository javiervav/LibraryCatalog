package com.javiervav.librarycatalog.presentation.detail

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class DetailHeaderLayoutTest {

    @Test
    fun `360 dp at normal font is side by side`() {
        assertEquals(false, shouldStackDetailHeader(360.dp, 1.0f))
    }

    @Test
    fun `339 dp is stacked`() {
        assertEquals(true, shouldStackDetailHeader(339.dp, 1.0f))
    }

    @Test
    fun `340 dp is side by side`() {
        assertEquals(false, shouldStackDetailHeader(340.dp, 1.0f))
    }

    @Test
    fun `font scale 1_15 is side by side`() {
        assertEquals(false, shouldStackDetailHeader(360.dp, 1.15f))
    }

    @Test
    fun `font scale 1_3 is stacked`() {
        assertEquals(true, shouldStackDetailHeader(360.dp, 1.3f))
    }

    @Test
    fun `font scale 2_0 is stacked`() {
        assertEquals(true, shouldStackDetailHeader(360.dp, 2.0f))
    }

    @Test
    fun `font scale just below 1_3 within epsilon is stacked`() {
        assertEquals(true, shouldStackDetailHeader(360.dp, 1.295f))
        assertEquals(true, shouldStackDetailHeader(360.dp, 1.29f))
    }

    @Test
    fun `font scale clearly below the threshold is side by side`() {
        assertEquals(false, shouldStackDetailHeader(360.dp, 1.28f))
    }

    @Test
    fun `wide window at normal font is side by side`() {
        assertEquals(false, shouldStackDetailHeader(840.dp, 1.0f))
    }

    @Test
    fun `narrow window stacks whatever the font scale`() {
        assertEquals(true, shouldStackDetailHeader(300.dp, 1.0f))
    }
}
