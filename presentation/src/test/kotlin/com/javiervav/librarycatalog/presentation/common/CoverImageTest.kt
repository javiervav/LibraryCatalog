package com.javiervav.librarycatalog.presentation.common

import com.javiervav.librarycatalog.domain.model.CoverImageKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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

    @Test
    fun `key is the ISBN when there is only an ISBN`() {
        assertEquals(CoverImageKey.Isbn("9788415628071"), coverImageKeyFor("9788415628071", null))
    }

    @Test
    fun `key is the local record when there is no ISBN`() {
        assertEquals(CoverImageKey.LocalRecord("1567555"), coverImageKeyFor(null, "1567555"))
    }

    @Test
    fun `ISBN wins when both are present`() {
        assertEquals(CoverImageKey.Isbn("9788415628071"), coverImageKeyFor("9788415628071", "1567555"))
    }

    @Test
    fun `no key without ISBN and local record`() {
        assertNull(coverImageKeyFor(null, null))
    }
}
