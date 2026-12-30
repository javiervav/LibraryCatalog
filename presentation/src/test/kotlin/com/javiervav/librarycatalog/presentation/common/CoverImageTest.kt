package com.javiervav.librarycatalog.presentation.common

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize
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

    @Test
    fun `a box that started without a key shows the filler while loading`() {
        assertEquals(CoverLoadingAppearance.PLACEHOLDER, coverLoadingAppearance(startedWithoutKey = true))
    }

    @Test
    fun `a box that started with a key shows the skeleton while loading`() {
        assertEquals(CoverLoadingAppearance.SKELETON, coverLoadingAppearance(startedWithoutKey = false))
    }

    @Test
    fun `a late key fades from the filler whenever animations are on, even from the memory cache`() {
        for (skeletonShown in listOf(false, true)) {
            for (fromMemoryCache in listOf(false, true)) {
                assertEquals(true, shouldFadeCoverOverlay(true, skeletonShown, fromMemoryCache, true))
                assertEquals(false, shouldFadeCoverOverlay(true, skeletonShown, fromMemoryCache, false))
            }
        }
    }

    @Test
    fun `without a late key the overlay fade is the usual rule`() {
        val booleans = listOf(false, true)
        for (skeletonShown in booleans) {
            for (fromMemoryCache in booleans) {
                for (animationsEnabled in booleans) {
                    assertEquals(
                        shouldFadeCover(skeletonShown, fromMemoryCache, animationsEnabled),
                        shouldFadeCoverOverlay(false, skeletonShown, fromMemoryCache, animationsEnabled),
                    )
                }
            }
        }
    }

    @Test
    fun `a narrow image gets a frame as tall as the box`() {
        assertEquals(IntSize(52, 102), fittedCoverFrame(IntSize(72, 102), Size(250f, 500f), 1))
    }

    @Test
    fun `a wide image gets a frame as wide as the box`() {
        assertEquals(IntSize(72, 37), fittedCoverFrame(IntSize(72, 102), Size(500f, 250f), 1))
    }

    @Test
    fun `a 2 to 3 image in a 2 to 3 box keeps its proportion inside the border`() {
        // Inside the border the box is 62 x 94, a little taller than 2:3: the width decides.
        assertEquals(IntSize(64, 95), fittedCoverFrame(IntSize(64, 96), Size(200f, 300f), 1))
    }

    @Test
    fun `the frame fills a box with no room inside its border`() {
        val narrow = IntSize(2, 96)
        val short = IntSize(64, 2)

        assertEquals(narrow, fittedCoverFrame(narrow, Size(200f, 300f), 1))
        assertEquals(short, fittedCoverFrame(short, Size(200f, 300f), 1))
    }

    @Test
    fun `the frame fills the box without a usable image size`() {
        val box = IntSize(72, 96)
        assertEquals(box, fittedCoverFrame(box, Size.Unspecified, 1))
        assertEquals(box, fittedCoverFrame(box, Size.Zero, 1))
    }
}
