package com.javiervav.librarycatalog.presentation.common

import kotlin.test.Test
import kotlin.test.assertEquals

class CoverImageTest {

    @Test
    fun `fade rule covers all eight combinations`() {
        val booleans = listOf(false, true)
        for (skeletonShown in booleans) {
            for (fromMemoryCache in booleans) {
                for (animationsEnabled in booleans) {
                    val expected = skeletonShown && !fromMemoryCache && animationsEnabled
                    assertEquals(
                        expected,
                        shouldFadeCover(skeletonShown, fromMemoryCache, animationsEnabled),
                        "skeletonShown=$skeletonShown fromMemoryCache=$fromMemoryCache " +
                            "animationsEnabled=$animationsEnabled",
                    )
                }
            }
        }
    }

    @Test
    fun `fades only with a shown skeleton, no memory cache and animations on`() {
        assertEquals(true, shouldFadeCover(true, false, true))
        assertEquals(false, shouldFadeCover(false, false, true))
        assertEquals(false, shouldFadeCover(true, true, true))
        assertEquals(false, shouldFadeCover(true, false, false))
    }
}
